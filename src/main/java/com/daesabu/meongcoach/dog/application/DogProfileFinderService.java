package com.daesabu.meongcoach.dog.application;

import com.daesabu.meongcoach.dog.application.provided.DogProfileFinder;
import com.daesabu.meongcoach.dog.application.provided.PublicDogProfileResult;
import com.daesabu.meongcoach.dog.application.provided.PublicDogResult;
import com.daesabu.meongcoach.dog.application.provided.SelectedDogResult;
import com.daesabu.meongcoach.dog.application.provided.dto.DogProfileResult;
import com.daesabu.meongcoach.dog.application.required.DogRepository;
import com.daesabu.meongcoach.dog.domain.Dog;
import com.daesabu.meongcoach.dog.domain.DogStatus;
import com.daesabu.meongcoach.dog.domain.exception.DogNotFoundException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DogProfileFinderService implements DogProfileFinder {

	private final DogRepository dogRepository;

	@Override
	public DogProfileResult findDogProfile(Long userId, Long dogId) {
		Dog dog = findDog(userId, dogId);
		return DogProfileResult.from(dog);
	}

	@Override
	public List<Dog> findDogs(Long userId) {
		return dogRepository.findAllByUserIdOrderByIdAsc(userId);
	}

	@Override
	public Dog findDog(Long userId, Long dogId) {
		return dogRepository.findByIdAndUserId(dogId, userId)
				.orElseThrow(() -> new DogNotFoundException(dogId));
	}

	@Override
	public Dog findSelectedDog(Long userId) {
		return dogRepository.findFirstByUserIdAndStatusOrderByIdAsc(userId, DogStatus.SELECTED)
				.orElseThrow(DogNotFoundException::new);
	}

	@Override
	public Dog findDogOrSelected(Long userId, Long dogId) {
		if (dogId == null) {
			return findSelectedDog(userId);
		}
		return findDog(userId, dogId);
	}

	@Override
	public DogProfileResult findDogProfileOrSelected(Long userId, Long dogId) {
		Dog dog = findDogOrSelected(userId, dogId);
		return DogProfileResult.from(dog);
	}

	@Override
	public DogProfileResult findSelectedDogProfile(Long userId) {
		Dog dog = findSelectedDog(userId);
		return DogProfileResult.from(dog);
	}

	@Override
	public Optional<PublicDogResult> findSelectedPublicDog(Long userId) {
		return dogRepository.findFirstByUserIdAndStatusOrderByIdAsc(userId, DogStatus.SELECTED)
				.map(PublicDogResult::from);
	}

	@Override
	public List<SelectedDogResult> findSelectedDogs(Collection<Long> userIds) {
		if (userIds.isEmpty()) {
			return List.of();
		}
		List<Dog> dogs = dogRepository.findAllByUserIdInAndStatusOrderByIdAsc(userIds, DogStatus.SELECTED);
		Map<Long, Dog> selectedDogs = dogs.stream()
				.collect(Collectors.toMap(Dog::getUserId, Function.identity(), (first, later) -> first,
						LinkedHashMap::new));
		return selectedDogs.values().stream()
				.map(SelectedDogResult::from)
				.toList();
	}

	@Override
	public Optional<PublicDogProfileResult> findSelectedPublicDogProfile(Long userId) {
		return dogRepository.findFirstByUserIdAndStatusOrderByIdAsc(userId, DogStatus.SELECTED)
				.map(PublicDogProfileResult::from);
	}

	@Override
	public List<PublicDogProfileResult> findPublicDogProfiles(Collection<Long> dogIds) {
		if (dogIds.isEmpty()) {
			return List.of();
		}
		return dogRepository.findAllById(dogIds).stream()
				.map(PublicDogProfileResult::from)
				.toList();
	}
}
