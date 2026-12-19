package com.daesabu.meongcoach.walk.application;

import com.daesabu.meongcoach.dog.application.provided.DogProfileFinder;
import com.daesabu.meongcoach.dog.application.provided.PublicDogProfileResult;
import com.daesabu.meongcoach.walk.domain.WalkDog;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WalkDogReader {

	private final DogProfileFinder dogProfileFinder;

	public Optional<WalkDog> findSelected(Long userId) {
		return dogProfileFinder.findSelectedPublicDogProfile(userId)
				.map(WalkDogReader::toWalkDog);
	}

	public Map<Long, WalkDog> findByIds(Collection<Long> dogIds) {
		return dogProfileFinder.findPublicDogProfiles(dogIds).stream()
				.map(WalkDogReader::toWalkDog)
				.collect(Collectors.toMap(WalkDog::id, Function.identity()));
	}

	private static WalkDog toWalkDog(PublicDogProfileResult dog) {
		return new WalkDog(dog.id(), dog.userId(), dog.name(), dog.breed(), dog.sex(), dog.age(), dog.weightKg(),
				dog.profileImageUrl(), dog.personalities());
	}
}
