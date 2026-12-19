package com.daesabu.meongcoach.walk.application;

import com.daesabu.meongcoach.walk.application.provided.WalkProfileRegister;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileResult;
import com.daesabu.meongcoach.walk.application.required.WalkNeighborhoodRepository;
import com.daesabu.meongcoach.walk.application.required.WalkProfileRepository;
import com.daesabu.meongcoach.walk.domain.WalkDog;
import com.daesabu.meongcoach.walk.domain.WalkNeighborhood;
import com.daesabu.meongcoach.walk.domain.WalkProfile;
import com.daesabu.meongcoach.walk.domain.WalkProfileCommand;
import com.daesabu.meongcoach.walk.domain.exception.WalkNeighborhoodNotVerifiedException;
import com.daesabu.meongcoach.walk.domain.exception.WalkProfileNotEligibleException;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WalkProfileModifyService implements WalkProfileRegister {

	private final WalkProfileRepository profiles;
	private final WalkDogReader dogs;
	private final WalkNeighborhoodRepository neighborhoods;

	@Override
	@Transactional
	public WalkProfileResult register(Long userId, WalkProfileRequest request) {
		WalkProfileCommand command = request.toCommand();
		WalkDog dog = dogs.findSelected(userId).orElseThrow(WalkProfileNotEligibleException::new);
		profiles.lockByUserId(userId);
		WalkNeighborhood neighborhood = neighborhoods.findByUserId(userId)
				.orElseThrow(WalkNeighborhoodNotVerifiedException::new);
		neighborhood.requireVerified(LocalDateTime.now());
		Optional<WalkProfile> existing = profiles.findByUserId(userId);
		if (existing.isPresent()) {
			WalkProfile profile = existing.get();
			profile.update(dog, command);
			return new WalkProfileResult(profile, dog, neighborhood);
		}
		WalkProfile profile = profiles.save(WalkProfile.register(userId, dog, command));
		return new WalkProfileResult(profile, dog, neighborhood);
	}

	@Override
	@Transactional
	public void delete(Long userId) {
		profiles.findByUserId(userId).ifPresent(WalkProfile::delete);
	}
}
