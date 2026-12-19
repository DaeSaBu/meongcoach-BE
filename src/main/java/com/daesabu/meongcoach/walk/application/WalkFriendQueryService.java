package com.daesabu.meongcoach.walk.application;

import com.daesabu.meongcoach.community.application.provided.BlockFinder;
import com.daesabu.meongcoach.user.application.provided.UserFinder;
import com.daesabu.meongcoach.user.application.provided.UserProfileSummaryResult;
import com.daesabu.meongcoach.walk.application.provided.WalkFriendFinder;
import com.daesabu.meongcoach.walk.application.provided.WalkProfileFinder;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendDetailResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendPageResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileResult;
import com.daesabu.meongcoach.walk.application.required.WalkLikeCount;
import com.daesabu.meongcoach.walk.application.required.WalkLikeRepository;
import com.daesabu.meongcoach.walk.application.required.WalkNeighborhoodRepository;
import com.daesabu.meongcoach.walk.application.required.WalkProfileRepository;
import com.daesabu.meongcoach.walk.domain.FriendFilter;
import com.daesabu.meongcoach.walk.domain.Neighborhood;
import com.daesabu.meongcoach.walk.domain.WalkDog;
import com.daesabu.meongcoach.walk.domain.WalkFriend;
import com.daesabu.meongcoach.walk.domain.WalkMatch;
import com.daesabu.meongcoach.walk.domain.WalkMatching;
import com.daesabu.meongcoach.walk.domain.WalkNeighborhood;
import com.daesabu.meongcoach.walk.domain.WalkProfile;
import com.daesabu.meongcoach.walk.domain.exception.WalkFriendNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WalkFriendQueryService implements WalkFriendFinder {

	private final WalkProfileFinder profileFinder;
	private final WalkProfileRepository profiles;
	private final WalkLikeRepository likes;
	private final WalkDogReader dogs;
	private final WalkNeighborhoodRepository neighborhoods;
	private final BlockFinder blockFinder;
	private final UserFinder userFinder;

	@Override
	public WalkFriendPageResult findFriends(Long userId, String filter, int page, int size) {
		FriendFilter friendFilter = FriendFilter.from(filter);
		WalkProfileResult mine = profileFinder.findMyProfile(userId);
		Neighborhood neighborhood = mine.neighborhood().getNeighborhood();
		List<WalkNeighborhood> districtNeighborhoods = neighborhoods.findByDistrict(neighborhood.sido(),
				neighborhood.sigungu());
		List<Long> candidateUserIds = districtNeighborhoods.stream().map(WalkNeighborhood::getUserId).toList();
		List<WalkProfile> candidates = profiles.findByUserIdIn(candidateUserIds);
		VisibleFriends visible = visibleFriends(userId, candidates, districtNeighborhoods);
		List<WalkMatch> matches = matching(userId, mine).match(visible.friends(), friendFilter);
		int from = Math.min(Math.max(page, 0) * size, matches.size());
		int to = Math.min(from + size, matches.size());
		List<WalkMatch> pageMatches = matches.subList(from, to);
		List<WalkFriendResult> items = toResults(pageMatches, visible.nicknames());
		return new WalkFriendPageResult(items, to < matches.size());
	}

	@Override
	public WalkFriendDetailResult findFriend(Long userId, Long profileId) {
		WalkProfileResult mine = profileFinder.findMyProfile(userId);
		WalkProfile profile = profileFinder.findOtherProfile(userId, profileId);
		List<WalkNeighborhood> ownerNeighborhoods = neighborhoods.findByUserIdIn(List.of(profile.getUserId()));
		VisibleFriends visible = visibleFriends(userId, List.of(profile), ownerNeighborhoods);
		WalkMatch match = visible.friends().stream()
				.findFirst()
				.flatMap(friend -> matching(userId, mine).evaluate(friend))
				.orElseThrow(WalkFriendNotFoundException::new);
		WalkFriendResult friend = toResults(List.of(match), visible.nicknames()).getFirst();
		LocalDateTime joinedAt = userFinder.findJoinedAt(profile.getUserId());
		return new WalkFriendDetailResult(friend, joinedAt);
	}

	private WalkMatching matching(Long userId, WalkProfileResult mine) {
		Set<Long> liked = likes.findLikedProfileIds(userId);
		WalkFriend me = new WalkFriend(mine.profile(), mine.dog(), mine.neighborhood());
		return new WalkMatching(me, liked, LocalDateTime.now());
	}

	private VisibleFriends visibleFriends(Long userId, List<WalkProfile> candidates,
			List<WalkNeighborhood> candidateNeighborhoods) {
		Set<Long> blocked = blockFinder.findBlockRelatedUserIds(userId);
		Map<Long, WalkNeighborhood> neighborhoodsByUser = candidateNeighborhoods.stream()
				.collect(Collectors.toMap(WalkNeighborhood::getUserId, Function.identity()));
		List<WalkProfile> unblocked = candidates.stream()
				.filter(profile -> !blocked.contains(profile.getUserId()))
				.filter(profile -> neighborhoodsByUser.containsKey(profile.getUserId()))
				.toList();
		List<Long> ownerIds = unblocked.stream().map(WalkProfile::getUserId).toList();
		Set<Long> activeIds = userFinder.findActiveUserIds(ownerIds);
		Map<Long, String> nicknames = userFinder.findProfileSummaries(activeIds).profiles().stream()
				.collect(Collectors.toMap(UserProfileSummaryResult::userId, UserProfileSummaryResult::nickname));
		List<Long> dogIds = unblocked.stream().map(WalkProfile::getDogId).toList();
		Map<Long, WalkDog> dogsById = dogs.findByIds(dogIds);
		List<WalkFriend> friends = unblocked.stream()
				.filter(profile -> nicknames.containsKey(profile.getUserId()))
				.filter(profile -> isOwnedDog(profile, dogsById.get(profile.getDogId())))
				.map(profile -> new WalkFriend(profile, dogsById.get(profile.getDogId()),
						neighborhoodsByUser.get(profile.getUserId())))
				.toList();
		return new VisibleFriends(friends, nicknames);
	}

	private boolean isOwnedDog(WalkProfile profile, WalkDog dog) {
		return dog != null && profile.getUserId().equals(dog.userId());
	}

	private List<WalkFriendResult> toResults(List<WalkMatch> matches, Map<Long, String> nicknames) {
		List<Long> profileIds = matches.stream().map(match -> match.friend().profile().getId()).toList();
		Map<Long, Long> likeCounts = countLikes(profileIds);
		return matches.stream()
				.map(match -> new WalkFriendResult(match, nicknames.get(match.friend().profile().getUserId()),
						likeCounts.getOrDefault(match.friend().profile().getId(), 0L)))
				.toList();
	}

	private Map<Long, Long> countLikes(List<Long> profileIds) {
		if (profileIds.isEmpty()) {
			return Map.of();
		}
		return likes.countByProfileIds(profileIds).stream()
				.collect(Collectors.toMap(WalkLikeCount::getProfileId, WalkLikeCount::getLikeCount));
	}

	private record VisibleFriends(List<WalkFriend> friends, Map<Long, String> nicknames) {
	}
}
