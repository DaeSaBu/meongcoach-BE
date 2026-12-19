package com.daesabu.meongcoach.walk.domain;

import com.daesabu.meongcoach.dog.domain.shared.Breed;
import com.daesabu.meongcoach.dog.domain.shared.DogSex;
import com.daesabu.meongcoach.dog.domain.shared.Personality;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.Set;

public record WalkDog(Long id, Long userId, String name, Breed breed, DogSex sex, Integer age, BigDecimal weightKg,
		String profileImageUrl, Set<Personality> personalities) {

	private static final BigDecimal MAX_WEIGHT_RATIO = BigDecimal.valueOf(3);

	public WalkDog {
		if (profileImageUrl != null && profileImageUrl.isBlank()) {
			profileImageUrl = null;
		}
		personalities = Set.copyOf(Objects.requireNonNullElse(personalities, Set.of()));
	}

	public boolean hasPhoto() {
		return profileImageUrl != null;
	}

	public boolean isRestrictedBreed() {
		return RestrictedBreeds.isRestricted(breed);
	}

	public boolean isSameBreed(WalkDog other) {
		return breed.equals(other.breed);
	}

	public boolean isSimilarAge(WalkDog other) {
		if (age == null || other.age == null) {
			return false;
		}
		return Math.abs(age - other.age) <= 2;
	}

	public boolean isWeightCompatible(WalkDog other) {
		if (weightKg == null || other.weightKg == null) {
			return true;
		}
		if (weightKg.signum() <= 0 || other.weightKg.signum() <= 0) {
			return true;
		}
		BigDecimal heavier = weightKg.max(other.weightKg);
		BigDecimal lighter = weightKg.min(other.weightKg);
		return heavier.compareTo(lighter.multiply(MAX_WEIGHT_RATIO)) <= 0;
	}
}
