package com.daesabu.meongcoach.dog.application.provided;

import com.daesabu.meongcoach.dog.domain.Dog;
import com.daesabu.meongcoach.dog.domain.shared.Breed;
import com.daesabu.meongcoach.dog.domain.shared.DogSex;
import com.daesabu.meongcoach.dog.domain.shared.Personality;
import java.math.BigDecimal;
import java.util.Set;

public record PublicDogProfileResult(Long id, Long userId, String name, Breed breed, DogSex sex, Integer age,
		BigDecimal weightKg, String profileImageUrl, Set<Personality> personalities) {

	public static PublicDogProfileResult from(Dog dog) {
		return new PublicDogProfileResult(dog.getId(), dog.getUserId(), dog.getName(), dog.getBreed(), dog.getSex(),
				dog.getAge(), dog.getWeightKg(), dog.getProfileImageUrl(), Set.copyOf(dog.getPersonalities()));
	}
}
