package com.daesabu.meongcoach.walk.domain;

import static com.daesabu.meongcoach.walk.domain.WalkFixtures.HAPJEONG;
import static com.daesabu.meongcoach.walk.domain.WalkFixtures.JAMSIL;
import static com.daesabu.meongcoach.walk.domain.WalkFixtures.MANGWON;
import static com.daesabu.meongcoach.walk.domain.WalkFixtures.NOW;
import static com.daesabu.meongcoach.walk.domain.WalkFixtures.dog;
import static com.daesabu.meongcoach.walk.domain.WalkFixtures.friend;
import static com.daesabu.meongcoach.walk.domain.WalkFixtures.setup;
import static org.assertj.core.api.Assertions.assertThat;

import com.daesabu.meongcoach.dog.domain.shared.Breed;
import com.daesabu.meongcoach.dog.domain.shared.RegisteredBreed;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class WalkMatchingTest {

	private static final Breed POODLE = Breed.of(RegisteredBreed.POODLE);
	private static final Breed MALTESE = Breed.of(RegisteredBreed.MALTESE);
	private static final Breed JINDO = Breed.of(RegisteredBreed.JINDO);
	private static final String PHOTO = "https://media.meongcoach.com/dog.jpg";

	private WalkFriend me(MeetReaction reaction, WalkWant want) {
		return friend(1L, dog(100L, 42L, POODLE, 3, "5", PHOTO),
				setup(reaction, want, false, Set.of(WalkTimeSlot.WEEKDAY_EVENING), MANGWON));
	}

	private WalkFriend other(long id, Breed breed, Integer age, String weight, MeetReaction reaction,
			boolean mentor, Neighborhood neighborhood) {
		return friend(id, dog(100L + id, 42L + id, breed, age, weight, PHOTO),
				setup(reaction, WalkWant.BOTH, mentor, Set.of(WalkTimeSlot.WEEKEND_MORNING), neighborhood));
	}

	@Test
	void 같은_시도_시군구의_프로필만_후보로_삼는다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.BOTH), Set.of(), NOW);
		var sameDong = other(2L, MALTESE, 9, "5", MeetReaction.INDIFFERENT, false, MANGWON);
		var nearDong = other(3L, MALTESE, 9, "5", MeetReaction.INDIFFERENT, false, HAPJEONG);
		var farAway = other(4L, MALTESE, 9, "5", MeetReaction.INDIFFERENT, false, JAMSIL);

		List<WalkMatch> result = matching.match(List.of(farAway, nearDong, sameDong), FriendFilter.ALL);

		assertThat(result).extracting(match -> match.friend().profile().getId()).containsExactly(2L, 3L);
		assertThat(result).extracting(WalkMatch::sameDong).containsExactly(true, false);
	}

	@Test
	void 본인_프로필은_후보에서_뺀다() {
		WalkFriend me = me(MeetReaction.INDIFFERENT, WalkWant.BOTH);
		var matching = new WalkMatching(me, Set.of(), NOW);

		assertThat(matching.match(List.of(me), FriendFilter.ALL)).isEmpty();
	}

	@Test
	void 몸무게가_3배_넘게_차이나면_뺀다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.BOTH), Set.of(), NOW);
		var exactlyTriple = other(2L, MALTESE, 9, "15", MeetReaction.INDIFFERENT, false, MANGWON);
		var overTriple = other(3L, MALTESE, 9, "15.1", MeetReaction.INDIFFERENT, false, MANGWON);
		var tooLight = other(4L, MALTESE, 9, "1.6", MeetReaction.INDIFFERENT, false, MANGWON);
		var unknownWeight = other(5L, MALTESE, 9, null, MeetReaction.INDIFFERENT, false, MANGWON);

		List<WalkMatch> result = matching.match(List.of(exactlyTriple, overTriple, tooLight, unknownWeight),
				FriendFilter.ALL);

		assertThat(result).extracting(match -> match.friend().profile().getId())
				.containsExactlyInAnyOrder(2L, 5L);
	}

	@Test
	void 선배_표시를_했고_반갑거나_무관심한_강아지만_산책_선배다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.BOTH), Set.of(), NOW);
		var friendlyMentor = other(2L, MALTESE, 9, "5", MeetReaction.FRIENDLY, true, MANGWON);
		var calmMentor = other(3L, MALTESE, 9, "5", MeetReaction.INDIFFERENT, true, MANGWON);
		var nervousMentor = other(4L, MALTESE, 9, "5", MeetReaction.NERVOUS, true, MANGWON);
		var friendlyPeer = other(5L, MALTESE, 9, "5", MeetReaction.FRIENDLY, false, MANGWON);

		List<WalkMatch> result = matching.match(List.of(friendlyMentor, calmMentor, nervousMentor, friendlyPeer),
				FriendFilter.ALL);

		assertThat(result).filteredOn(match -> match.type() == FriendType.MENTOR)
				.extracting(match -> match.friend().profile().getId()).containsExactlyInAnyOrder(2L, 3L);
		assertThat(result).filteredOn(match -> match.type() == FriendType.PEER)
				.extracting(match -> match.friend().profile().getId()).containsExactlyInAnyOrder(4L, 5L);
	}

	@Test
	void 배울_친구_필터는_산책_선배만_남긴다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.BOTH), Set.of(), NOW);
		var mentor = other(2L, MALTESE, 9, "5", MeetReaction.FRIENDLY, true, MANGWON);
		var peer = other(3L, MALTESE, 9, "5", MeetReaction.FRIENDLY, false, MANGWON);

		assertThat(matching.match(List.of(mentor, peer), FriendFilter.LEARN))
				.extracting(match -> match.friend().profile().getId()).containsExactly(2L);
	}

	@Test
	void 같이_연습할_친구_필터는_같이_연습하는_친구만_남긴다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.BOTH), Set.of(), NOW);
		var mentor = other(2L, MALTESE, 9, "5", MeetReaction.FRIENDLY, true, MANGWON);
		var nervousPeer = other(3L, MALTESE, 9, "5", MeetReaction.NERVOUS, false, MANGWON);

		assertThat(matching.match(List.of(mentor, nervousPeer), FriendFilter.PRACTICE))
				.extracting(match -> match.friend().profile().getId()).containsExactly(3L);
	}

	@Test
	void 나와_상대가_모두_예민하면_같이_연습할_친구에서_뺀다() {
		var matching = new WalkMatching(me(MeetReaction.REACTIVE, WalkWant.PRACTICE), Set.of(), NOW);
		var nervous = other(2L, MALTESE, 9, "5", MeetReaction.NERVOUS, false, MANGWON);
		var reactive = other(3L, MALTESE, 9, "5", MeetReaction.REACTIVE, false, MANGWON);
		var friendly = other(4L, MALTESE, 9, "5", MeetReaction.FRIENDLY, false, MANGWON);

		assertThat(matching.match(List.of(nervous, reactive, friendly), FriendFilter.PRACTICE))
				.extracting(match -> match.friend().profile().getId()).containsExactly(4L);
		assertThat(matching.match(List.of(nervous, reactive, friendly), FriendFilter.ALL)).hasSize(3);
	}

	@Test
	void 같은_견종_필터는_견종이_같은_친구만_남긴다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.BOTH), Set.of(), NOW);
		var poodle = other(2L, POODLE, 9, "5", MeetReaction.FRIENDLY, false, MANGWON);
		var maltese = other(3L, MALTESE, 9, "5", MeetReaction.FRIENDLY, false, MANGWON);

		assertThat(matching.match(List.of(poodle, maltese), FriendFilter.SAME_BREED))
				.extracting(match -> match.friend().profile().getId()).containsExactly(2L);
	}

	@Test
	void 관심_필터는_내가_하트한_친구만_남긴다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.BOTH), Set.of(3L), NOW);
		var notLiked = other(2L, POODLE, 9, "5", MeetReaction.FRIENDLY, false, MANGWON);
		var liked = other(3L, MALTESE, 9, "5", MeetReaction.FRIENDLY, false, MANGWON);

		List<WalkMatch> result = matching.match(List.of(notLiked, liked), FriendFilter.LIKED);

		assertThat(result).extracting(match -> match.friend().profile().getId()).containsExactly(3L);
		assertThat(result.getFirst().liked()).isTrue();
	}

	@Test
	void 점수가_높은_친구부터_보여_준다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.BOTH), Set.of(), NOW);
		var nearDongSameBreed = other(2L, POODLE, 9, "5", MeetReaction.FRIENDLY, false, HAPJEONG);
		var sameDong = other(3L, MALTESE, 9, "5", MeetReaction.FRIENDLY, false, MANGWON);
		var sameDongSameBreed = other(4L, POODLE, 9, "5", MeetReaction.FRIENDLY, false, MANGWON);
		var nearDong = other(5L, MALTESE, 9, "5", MeetReaction.FRIENDLY, false, HAPJEONG);

		List<WalkMatch> result = matching.match(List.of(nearDong, nearDongSameBreed, sameDong, sameDongSameBreed),
				FriendFilter.ALL);

		assertThat(result).extracting(match -> match.friend().profile().getId()).containsExactly(4L, 3L, 2L, 5L);
	}

	@Test
	void 배우고_싶으면_산책_선배에게_점수를_더하고_먼저_보여_준다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.LEARN), Set.of(), NOW);
		var sameDongPeer = other(2L, POODLE, 3, "5", MeetReaction.FRIENDLY, false, MANGWON);
		var nearDongMentor = other(3L, MALTESE, 9, "5", MeetReaction.FRIENDLY, true, HAPJEONG);

		assertThat(matching.match(List.of(sameDongPeer, nearDongMentor), FriendFilter.ALL))
				.extracting(match -> match.friend().profile().getId()).containsExactly(3L, 2L);
	}

	@Test
	void 같이_연습하고_싶으면_같이_연습할_친구를_먼저_보여_준다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.PRACTICE), Set.of(), NOW);
		var sameDongMentor = other(2L, POODLE, 3, "5", MeetReaction.FRIENDLY, true, MANGWON);
		var nearDongPeer = other(3L, MALTESE, 9, "5", MeetReaction.FRIENDLY, false, HAPJEONG);

		assertThat(matching.match(List.of(sameDongMentor, nearDongPeer), FriendFilter.ALL))
				.extracting(match -> match.friend().profile().getId()).containsExactly(3L, 2L);
	}

	@Test
	void 점수가_같으면_사진이_있는_프로필을_먼저_그다음_최근_활동_순으로_보여_준다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.BOTH), Set.of(), NOW);
		var withoutPhoto = friend(2L, dog(102L, 44L, MALTESE, 9, "5", ""),
				setup(MeetReaction.FRIENDLY, WalkWant.BOTH, false, Set.of(WalkTimeSlot.WEEKEND_MORNING), HAPJEONG),
				LocalDateTime.parse("2026-12-18T00:00:00"));
		var oldWithPhoto = friend(3L, dog(103L, 45L, MALTESE, 9, "5", PHOTO),
				setup(MeetReaction.FRIENDLY, WalkWant.BOTH, false, Set.of(WalkTimeSlot.WEEKEND_MORNING), HAPJEONG),
				LocalDateTime.parse("2026-12-01T00:00:00"));
		var recentWithPhoto = friend(4L, dog(104L, 46L, MALTESE, 9, "5", PHOTO),
				setup(MeetReaction.FRIENDLY, WalkWant.BOTH, false, Set.of(WalkTimeSlot.WEEKEND_MORNING), HAPJEONG),
				LocalDateTime.parse("2026-12-10T00:00:00"));

		assertThat(matching.match(List.of(withoutPhoto, oldWithPhoto, recentWithPhoto), FriendFilter.ALL))
				.extracting(match -> match.friend().profile().getId()).containsExactly(4L, 3L, 2L);
	}

	@Test
	void 추천_이유는_정해진_순서대로_최대_3개다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.BOTH), Set.of(), NOW);
		var friend = friend(2L, dog(102L, 44L, POODLE, 4, "5", PHOTO),
				setup(MeetReaction.INDIFFERENT, WalkWant.BOTH, false, Set.of(WalkTimeSlot.WEEKDAY_EVENING), MANGWON));

		WalkMatch result = matching.match(List.of(friend), FriendFilter.ALL).getFirst();

		assertThat(result.reasons()).containsExactly("같은 푸들이에요", "같은 동네에 살아요", "다른 개 앞에서 차분해요");
	}

	@Test
	void 해당하는_추천_이유만_순서대로_담는다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.BOTH), Set.of(), NOW);
		var friend = friend(2L, dog(102L, 44L, MALTESE, 5, "5", PHOTO),
				setup(MeetReaction.FRIENDLY, WalkWant.BOTH, false, Set.of(), HAPJEONG));

		WalkMatch result = matching.match(List.of(friend), FriendFilter.ALL).getFirst();

		assertThat(result.reasons()).containsExactly("다른 개를 반가워해요", "나이가 비슷해요", "산책 시간대가 겹쳐요");
	}

	@Test
	void 받침이_없는_견종은_예요로_끝낸다() {
		var maltese = friend(1L, dog(100L, 42L, MALTESE, 3, "5", PHOTO), setup(HAPJEONG));
		var matching = new WalkMatching(maltese, Set.of(), NOW);
		var other = friend(2L, dog(102L, 44L, MALTESE, 9, "5", PHOTO),
				setup(MeetReaction.NERVOUS, WalkWant.BOTH, false, Set.of(WalkTimeSlot.WEEKDAY_MORNING), MANGWON));

		assertThat(matching.match(List.of(other), FriendFilter.ALL).getFirst().reasons())
				.startsWith("같은 말티즈예요");
	}

	@Test
	void 범위_밖이거나_본인이면_상세_평가에서도_뺀다() {
		WalkFriend me = me(MeetReaction.INDIFFERENT, WalkWant.BOTH);
		var matching = new WalkMatching(me, Set.of(), NOW);
		var farAway = other(4L, JINDO, 9, "5", MeetReaction.INDIFFERENT, false, JAMSIL);
		var near = other(5L, JINDO, 9, "5", MeetReaction.INDIFFERENT, false, HAPJEONG);

		assertThat(matching.evaluate(me)).isEmpty();
		assertThat(matching.evaluate(farAway)).isEmpty();
		assertThat(matching.evaluate(near)).isPresent();
	}

	@Test
	void 동네_인증이_만료된_후보는_추천_목록에서만_빼고_상세_평가는_한다() {
		var matching = new WalkMatching(me(MeetReaction.INDIFFERENT, WalkWant.BOTH), Set.of(), NOW);
		var verified = other(2L, MALTESE, 9, "5", MeetReaction.INDIFFERENT, false, MANGWON);
		var expired = friend(3L, dog(103L, 45L, MALTESE, 9, "5", PHOTO), setup(MANGWON),
				WalkFixtures.verified(45L, MANGWON, NOW.minusDays(30)));

		assertThat(matching.match(List.of(verified, expired), FriendFilter.ALL))
				.extracting(match -> match.friend().profile().getId()).containsExactly(2L);
		assertThat(matching.evaluate(expired)).isPresent();
	}

	@Test
	void 내_동네_인증이_만료돼도_후보를_찾는다() {
		WalkFriend me = friend(1L, dog(100L, 42L, POODLE, 3, "5", PHOTO), setup(MANGWON),
				WalkFixtures.verified(42L, MANGWON, NOW.minusDays(40)));
		var matching = new WalkMatching(me, Set.of(), NOW);
		var near = other(2L, MALTESE, 9, "5", MeetReaction.INDIFFERENT, false, HAPJEONG);

		assertThat(matching.match(List.of(near), FriendFilter.ALL)).hasSize(1);
	}
}
