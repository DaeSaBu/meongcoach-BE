package com.daesabu.meongcoach.walk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.daesabu.meongcoach.dog.domain.shared.Breed;
import com.daesabu.meongcoach.dog.domain.shared.RegisteredBreed;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class RestrictedBreedsTest {

	@ParameterizedTest
	@EnumSource(value = RegisteredBreed.class,
			names = {"TOSA", "ROTTWEILER", "STAFFORDSHIRE_BULL_TERRIER", "AMERICAN_STAFFORDSHIRE_TERRIER"})
	void 견종_목록의_맹견이면_제한한다(RegisteredBreed breed) {
		assertThat(RestrictedBreeds.isRestricted(Breed.of(breed))).isTrue();
	}

	@ParameterizedTest
	@ValueSource(strings = {"도사견", "토사견 믹스", "아메리칸 핏불테리어", "핏불", "Pit Bull", "AMERICAN PITBULL TERRIER",
			"로트와일러 잡종", "rottweiler mix", "스태퍼드셔 믹스", "Staffordshire mix", "tosa inu"})
	void 직접_입력한_견종에_맹견_이름이_들어_있으면_잡종도_제한한다(String value) {
		assertThat(RestrictedBreeds.isRestricted(Breed.from(value))).isTrue();
	}

	@ParameterizedTest
	@EnumSource(value = RegisteredBreed.class, names = {"POODLE", "MIXED", "BULL_TERRIER", "MALTESE"})
	void 그_밖의_견종은_제한하지_않는다(RegisteredBreed breed) {
		assertThat(RestrictedBreeds.isRestricted(Breed.of(breed))).isFalse();
	}

	@ParameterizedTest
	@ValueSource(strings = {"우리집 믹스", "진도 믹스", "말티푸"})
	void 맹견_이름이_없는_직접_입력_견종은_제한하지_않는다(String value) {
		assertThat(RestrictedBreeds.isRestricted(Breed.from(value))).isFalse();
	}
}
