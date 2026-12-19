package com.daesabu.meongcoach.walk.adapter.webapi.dto;

import com.daesabu.meongcoach.dog.domain.shared.DogSex;
import com.daesabu.meongcoach.walk.domain.WalkDog;
import java.math.BigDecimal;
import java.util.List;

public record DogSummaryResponse(Long id, String name, String breedName, Integer age, BigDecimal weightKg,
		DogSex sex, String profileImageUrl, List<String> personalities) {

	public static DogSummaryResponse from(WalkDog dog) {
		List<String> personalities = dog.personalities().stream().map(Enum::name).sorted().toList();
		return new DogSummaryResponse(dog.id(), dog.name(), dog.breed().label(), dog.age(), dog.weightKg(),
				dog.sex(), dog.profileImageUrl(), personalities);
	}
}
