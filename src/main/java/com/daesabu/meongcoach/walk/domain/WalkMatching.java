package com.daesabu.meongcoach.walk.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

public class WalkMatching {

	private static final int MAX_REASONS = 3;
	private static final int SAME_DONG_SCORE = 3;
	private static final int SAME_BREED_SCORE = 2;
	private static final int SIMILAR_AGE_SCORE = 1;
	private static final int TIME_SLOT_SCORE = 1;
	private static final int MENTOR_SCORE = 2;
	private static final char HANGUL_FIRST = '가';
	private static final char HANGUL_LAST = '힣';
	private static final int HANGUL_FINAL_CONSONANTS = 28;

	private final WalkFriend me;
	private final Set<Long> likedProfileIds;
	private final LocalDateTime now;

	public WalkMatching(WalkFriend me, Set<Long> likedProfileIds, LocalDateTime now) {
		this.me = me;
		this.likedProfileIds = Set.copyOf(likedProfileIds);
		this.now = now;
	}

	public List<WalkMatch> match(List<WalkFriend> candidates, FriendFilter filter) {
		Predicate<WalkMatch> filterRule = filterRule(filter);
		return candidates.stream()
				.map(this::evaluate)
				.flatMap(Optional::stream)
				.filter(filterRule)
				.sorted(order(filter))
				.toList();
	}

	public Optional<WalkMatch> evaluate(WalkFriend candidate) {
		WalkProfile profile = candidate.profile();
		if (profile.isOwnedBy(me.profile().getUserId())) {
			return Optional.empty();
		}
		if (candidate.neighborhood().isExpired(now)) {
			return Optional.empty();
		}
		Neighborhood mine = me.neighborhood().getNeighborhood();
		Neighborhood theirs = candidate.neighborhood().getNeighborhood();
		if (!mine.isSameDistrict(theirs)) {
			return Optional.empty();
		}
		if (!me.dog().isWeightCompatible(candidate.dog())) {
			return Optional.empty();
		}
		FriendType type = profile.friendType();
		boolean sameDong = mine.isSameDong(theirs);
		List<String> reasons = reasons(candidate, sameDong);
		boolean liked = likedProfileIds.contains(profile.getId());
		int score = score(candidate, type, sameDong);
		return Optional.of(new WalkMatch(candidate, type, sameDong, reasons, liked, score));
	}

	private Predicate<WalkMatch> filterRule(FriendFilter filter) {
		Map<FriendFilter, Predicate<WalkMatch>> rules = Map.of(
				FriendFilter.ALL, match -> true,
				FriendFilter.LEARN, match -> match.type() == FriendType.MENTOR,
				FriendFilter.PRACTICE, match -> match.type() == FriendType.PEER && !bothSensitive(match),
				FriendFilter.SAME_BREED, match -> me.dog().isSameBreed(match.friend().dog()),
				FriendFilter.LIKED, WalkMatch::liked);
		return rules.get(filter);
	}

	private boolean bothSensitive(WalkMatch match) {
		return me.profile().getMeetReaction().isSensitive()
				&& match.friend().profile().getMeetReaction().isSensitive();
	}

	private Comparator<WalkMatch> order(FriendFilter filter) {
		Comparator<WalkMatch> byScore = Comparator.comparingInt(WalkMatch::score).reversed()
				.thenComparing(match -> match.friend().dog().hasPhoto(), Comparator.reverseOrder())
				.thenComparing(match -> match.friend().profile().getUpdatedAt(),
						Comparator.nullsLast(Comparator.<LocalDateTime>reverseOrder()))
				.thenComparing(match -> match.friend().profile().getId(),
						Comparator.nullsLast(Comparator.<Long>reverseOrder()));
		if (filter != FriendFilter.ALL) {
			return byScore;
		}
		return Comparator.comparingInt(this::typeRank).thenComparing(byScore);
	}

	private int typeRank(WalkMatch match) {
		WalkWant want = me.profile().getWant();
		if (want == WalkWant.LEARN && match.type() != FriendType.MENTOR) {
			return 1;
		}
		if (want == WalkWant.PRACTICE && match.type() != FriendType.PEER) {
			return 1;
		}
		return 0;
	}

	private int score(WalkFriend candidate, FriendType type, boolean sameDong) {
		int score = 0;
		if (sameDong) {
			score += SAME_DONG_SCORE;
		}
		if (me.dog().isSameBreed(candidate.dog())) {
			score += SAME_BREED_SCORE;
		}
		if (me.dog().isSimilarAge(candidate.dog())) {
			score += SIMILAR_AGE_SCORE;
		}
		if (me.profile().sharesTimeSlotWith(candidate.profile())) {
			score += TIME_SLOT_SCORE;
		}
		if (type == FriendType.MENTOR && me.profile().getWant().wantsMentor()) {
			score += MENTOR_SCORE;
		}
		return score;
	}

	private List<String> reasons(WalkFriend candidate, boolean sameDong) {
		List<String> reasons = new ArrayList<>();
		if (me.dog().isSameBreed(candidate.dog())) {
			reasons.add(sameBreedReason(candidate.dog().breed().label()));
		}
		if (sameDong) {
			reasons.add("같은 동네에 살아요");
		}
		MeetReaction reaction = candidate.profile().getMeetReaction();
		if (reaction == MeetReaction.INDIFFERENT) {
			reasons.add("다른 개 앞에서 차분해요");
		}
		if (reaction == MeetReaction.FRIENDLY) {
			reasons.add("다른 개를 반가워해요");
		}
		if (me.dog().isSimilarAge(candidate.dog())) {
			reasons.add("나이가 비슷해요");
		}
		if (me.profile().sharesTimeSlotWith(candidate.profile())) {
			reasons.add("산책 시간대가 겹쳐요");
		}
		return List.copyOf(reasons.subList(0, Math.min(MAX_REASONS, reasons.size())));
	}

	private String sameBreedReason(String breedLabel) {
		char last = breedLabel.charAt(breedLabel.length() - 1);
		boolean hangul = last >= HANGUL_FIRST && last <= HANGUL_LAST;
		if (hangul && (last - HANGUL_FIRST) % HANGUL_FINAL_CONSONANTS == 0) {
			return "같은 " + breedLabel + "예요";
		}
		return "같은 " + breedLabel + "이에요";
	}
}
