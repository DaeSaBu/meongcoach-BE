package com.daesabu.meongcoach.walk.application;

import com.daesabu.meongcoach.walk.application.provided.WalkNeighborhoodFinder;
import com.daesabu.meongcoach.walk.application.provided.WalkProfileFinder;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileResult;
import com.daesabu.meongcoach.walk.application.required.WalkProfileRepository;
import com.daesabu.meongcoach.walk.domain.WalkDog;
import com.daesabu.meongcoach.walk.domain.WalkNeighborhood;
import com.daesabu.meongcoach.walk.domain.WalkProfile;
import com.daesabu.meongcoach.walk.domain.exception.WalkFriendNotFoundException;
import com.daesabu.meongcoach.walk.domain.exception.WalkProfileNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WalkProfileQueryService implements WalkProfileFinder {

	private final WalkProfileRepository profiles;
	private final WalkDogReader dogs;
	private final WalkNeighborhoodFinder neighborhoodFinder;

	@Override
	public WalkProfileResult findMyProfile(Long userId) {
		WalkProfile profile = profiles.findByUserId(userId).orElseThrow(WalkProfileNotFoundException::new);
		WalkDog dog = dogs.findByIds(List.of(profile.getDogId())).get(profile.getDogId());
		if (dog == null) {
			throw new WalkProfileNotFoundException();
		}
		WalkNeighborhood neighborhood = neighborhoodFinder.findMyNeighborhood(userId);
		return new WalkProfileResult(profile, dog, neighborhood);
	}

	@Override
	public WalkProfile findOtherProfile(Long userId, Long profileId) {
		WalkProfile profile = profiles.findById(profileId).orElseThrow(WalkFriendNotFoundException::new);
		if (profile.isDeleted() || profile.isOwnedBy(userId)) {
			throw new WalkFriendNotFoundException();
		}
		return profile;
	}
}
