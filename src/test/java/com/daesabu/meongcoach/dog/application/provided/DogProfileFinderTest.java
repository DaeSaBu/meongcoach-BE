package com.daesabu.meongcoach.dog.application.provided;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.daesabu.meongcoach.dog.application.provided.dto.DogProfileResult;
import com.daesabu.meongcoach.dog.application.required.DogRepository;
import com.daesabu.meongcoach.dog.domain.Dog;
import com.daesabu.meongcoach.dog.domain.DogRegisterCommand;
import com.daesabu.meongcoach.dog.domain.exception.DogNotFoundException;
import com.daesabu.meongcoach.dog.domain.shared.Breed;
import com.daesabu.meongcoach.dog.domain.shared.DogSex;
import com.daesabu.meongcoach.dog.domain.shared.Personality;
import com.daesabu.meongcoach.dog.domain.shared.RegisteredBreed;
import com.daesabu.meongcoach.support.ApplicationTest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@ApplicationTest
class DogProfileFinderTest {

	@Autowired
	private DogProfileFinder finder;

	@Autowired
	private DogRepository dogRepository;

	@Test
	void 대표_상태와_무관하게_요청한_강아지의_프로필을_반환한다() {
		Dog dog = dogRepository.save(newDog(42L, "보리"));

		DogProfileResult result = finder.findDogProfile(42L, dog.getId());

		assertThat(result.id()).isEqualTo(dog.getId());
		assertThat(result.name()).isEqualTo("보리");
	}

	@Test
	void 다른_사용자의_강아지_프로필은_조회할_수_없다() {
		Dog dog = dogRepository.save(newDog(99L, "보리"));

		assertThatThrownBy(() -> finder.findDogProfile(42L, dog.getId()))
				.isInstanceOf(DogNotFoundException.class);
	}

	@Test
	void 본인의_선택된_강아지_프로필을_저장된_값으로_반환한다() {
		dogRepository.save(newDog(42L, "보리"));
		Dog selected = newDog(42L, "초코");
		selected.select();
		dogRepository.save(selected);
		Dog other = newDog(99L, "다른 강아지");
		other.select();
		dogRepository.save(other);

		DogProfileResult result = finder.findSelectedDogProfile(42L);

		assertThat(result.id()).isEqualTo(selected.getId());
		assertThat(result.name()).isEqualTo("초코");
		assertThat(result.breed()).isEqualTo(Breed.of(RegisteredBreed.POODLE));
		assertThat(result.birthDate()).isEqualTo(LocalDate.of(2024, 3, 1));
		assertThat(result.weightKg()).isEqualByComparingTo("4.50");
	}

	@Test
	void 직접_입력한_품종도_그대로_반환한다() {
		DogRegisterCommand command = new DogRegisterCommand(42L, "초코", Breed.from("우리집 믹스"),
				DogSex.MALE, LocalDate.of(2024, 3, 1), new BigDecimal("4.50"), null, null);
		Dog selected = Dog.register(command);
		selected.select();
		dogRepository.save(selected);

		DogProfileResult result = finder.findSelectedDogProfile(42L);

		assertThat(result.breed().label()).isEqualTo("우리집 믹스");
	}

	@Test
	void 본인의_미선택_강아지와_다른_사용자의_선택된_강아지는_프로필에_반환하지_않는다() {
		dogRepository.save(newDog(42L, "초코"));
		Dog other = newDog(99L, "보리");
		other.select();
		dogRepository.save(other);

		assertThatThrownBy(() -> finder.findSelectedDogProfile(42L))
				.isInstanceOf(DogNotFoundException.class);
	}

	@Test
	void 강아지가_없으면_프로필_조회도_거절한다() {
		assertThatThrownBy(() -> finder.findSelectedDogProfile(42L))
				.isInstanceOf(DogNotFoundException.class);
	}

	@Test
	void dogId를_지정하면_선택_상태와_무관하게_그_강아지의_프로필을_반환한다() {
		Dog selected = newDog(42L, "초코");
		selected.select();
		dogRepository.save(selected);
		Dog dog = dogRepository.save(newDog(42L, "보리"));

		DogProfileResult result = finder.findDogProfileOrSelected(42L, dog.getId());

		assertThat(result.id()).isEqualTo(dog.getId());
		assertThat(result.name()).isEqualTo("보리");
	}

	@Test
	void dogId가_없으면_선택된_강아지의_프로필을_반환한다() {
		dogRepository.save(newDog(42L, "보리"));
		Dog selected = newDog(42L, "초코");
		selected.select();
		dogRepository.save(selected);

		DogProfileResult result = finder.findDogProfileOrSelected(42L, null);

		assertThat(result.id()).isEqualTo(selected.getId());
		assertThat(result.name()).isEqualTo("초코");
	}

	@Test
	void 지정한_dogId가_다른_사용자의_강아지면_선택된_강아지로_대체하지_않고_거절한다() {
		Dog selected = newDog(42L, "초코");
		selected.select();
		dogRepository.save(selected);
		Dog other = dogRepository.save(newDog(99L, "보리"));

		assertThatThrownBy(() -> finder.findDogProfileOrSelected(42L, other.getId()))
				.isInstanceOf(DogNotFoundException.class);
	}

	@Test
	void dogId도_없고_선택된_강아지도_없으면_거절한다() {
		dogRepository.save(newDog(42L, "보리"));

		assertThatThrownBy(() -> finder.findDogProfileOrSelected(42L, null))
				.isInstanceOf(DogNotFoundException.class);
	}

	@Test
	void dogId를_지정하면_그_강아지를_반환한다() {
		Dog selected = newDog(42L, "초코");
		selected.select();
		dogRepository.save(selected);
		Dog dog = dogRepository.save(newDog(42L, "보리"));

		Dog result = finder.findDogOrSelected(42L, dog.getId());

		assertThat(result.getId()).isEqualTo(dog.getId());
	}

	@Test
	void dogId가_없으면_선택된_강아지를_반환한다() {
		dogRepository.save(newDog(42L, "보리"));
		Dog selected = newDog(42L, "초코");
		selected.select();
		dogRepository.save(selected);

		Dog result = finder.findDogOrSelected(42L, null);

		assertThat(result.getId()).isEqualTo(selected.getId());
	}

	@Test
	void 선택된_강아지의_공개_프로필을_ID와_몸무게_성격까지_반환한다() {
		dogRepository.save(newDog(42L, "보리"));
		Dog selected = newDog(42L, "초코");
		selected.select();
		selected.changePersonalities(Set.of(Personality.CALM, Personality.FRIENDLY));
		dogRepository.save(selected);

		Optional<PublicDogProfileResult> result = finder.findSelectedPublicDogProfile(42L);

		assertThat(result).hasValueSatisfying(dog -> {
			assertThat(dog.id()).isEqualTo(selected.getId());
			assertThat(dog.userId()).isEqualTo(42L);
			assertThat(dog.name()).isEqualTo("초코");
			assertThat(dog.weightKg()).isEqualByComparingTo("4.50");
			assertThat(dog.personalities()).containsExactlyInAnyOrder(Personality.CALM, Personality.FRIENDLY);
		});
	}

	@Test
	void 선택된_강아지가_없으면_공개_프로필은_빈_값이다() {
		dogRepository.save(newDog(42L, "보리"));

		assertThat(finder.findSelectedPublicDogProfile(42L)).isEmpty();
	}

	@Test
	void 강아지_ID_목록으로_공개_프로필을_한_번에_조회한다() {
		Dog bori = dogRepository.save(newDog(42L, "보리"));
		Dog choco = dogRepository.save(newDog(99L, "초코"));
		dogRepository.save(newDog(77L, "콩이"));

		List<PublicDogProfileResult> result = finder.findPublicDogProfiles(List.of(bori.getId(), choco.getId()));

		assertThat(result).extracting(PublicDogProfileResult::id, PublicDogProfileResult::userId)
				.containsExactlyInAnyOrder(tuple(bori.getId(), 42L), tuple(choco.getId(), 99L));
	}

	@Test
	void 빈_강아지_ID_목록이면_빈_목록을_반환한다() {
		assertThat(finder.findPublicDogProfiles(List.of())).isEmpty();
	}

	private Dog newDog(Long userId, String name) {
		DogRegisterCommand command = new DogRegisterCommand(userId, name, Breed.of(RegisteredBreed.POODLE),
				DogSex.MALE, LocalDate.of(2024, 3, 1), new BigDecimal("4.50"), null, null);
		return Dog.register(command);
	}
}
