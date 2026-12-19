package com.daesabu.meongcoach.walk.domain;

import com.daesabu.meongcoach.dog.domain.shared.Breed;
import com.daesabu.meongcoach.dog.domain.shared.RegisteredBreed;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class RestrictedBreeds {

	private static final Set<RegisteredBreed> REGISTERED = Set.of(RegisteredBreed.TOSA, RegisteredBreed.ROTTWEILER,
			RegisteredBreed.STAFFORDSHIRE_BULL_TERRIER, RegisteredBreed.AMERICAN_STAFFORDSHIRE_TERRIER);

	private static final List<String> KEYWORDS = List.of("도사", "토사", "tosa", "핏불", "피트불", "pitbull", "로트와일러",
			"로트바일러", "rottweiler", "스태퍼드셔", "스테퍼드셔", "스태포드셔", "staffordshire", "스태피", "staffy");

	private RestrictedBreeds() {
	}

	public static boolean isRestricted(Breed breed) {
		boolean registered = RegisteredBreed.find(breed.value())
				.map(REGISTERED::contains)
				.orElse(false);
		if (registered) {
			return true;
		}
		String compact = breed.value().replaceAll("\\s", "").toLowerCase(Locale.ROOT);
		return KEYWORDS.stream().anyMatch(compact::contains);
	}
}
