package com.daesabu.meongcoach.walk.application.provided;

import com.daesabu.meongcoach.dog.application.required.DogRepository;
import com.daesabu.meongcoach.dog.domain.Dog;
import com.daesabu.meongcoach.dog.domain.DogRegisterCommand;
import com.daesabu.meongcoach.dog.domain.shared.Breed;
import com.daesabu.meongcoach.dog.domain.shared.DogSex;
import com.daesabu.meongcoach.dog.domain.shared.RegisteredBreed;
import com.daesabu.meongcoach.user.application.required.UserRepository;
import com.daesabu.meongcoach.user.domain.User;
import com.daesabu.meongcoach.user.domain.UserProfileCreateCommand;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkNeighborhoodRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class WalkMembers {

	public static final WalkNeighborhoodRequest MANGWON = new WalkNeighborhoodRequest("서울특별시", "마포구", "망원동");
	public static final WalkNeighborhoodRequest HAPJEONG = new WalkNeighborhoodRequest("서울특별시", "마포구", "합정동");
	public static final WalkNeighborhoodRequest JAMSIL = new WalkNeighborhoodRequest("서울특별시", "송파구", "잠실동");

	private final UserRepository users;
	private final DogRepository dogs;

	public WalkMembers(UserRepository users, DogRepository dogs) {
		this.users = users;
		this.dogs = dogs;
	}

	public static WalkProfileRequest request(WalkNeighborhoodRequest neighborhood) {
		return request("INDIFFERENT", "BOTH", false, neighborhood);
	}

	public static WalkProfileRequest request(String reaction, String want, boolean mentor,
			WalkNeighborhoodRequest neighborhood) {
		return new WalkProfileRequest("같이 걸어요", reaction, "NONE", true, want, mentor, List.of("WEEKDAY_EVENING"),
				neighborhood, true);
	}

	public Long member(String nickname) {
		User user = User.registerUser();
		user.completeOnboarding(new UserProfileCreateCommand(nickname, null, "INFP", Set.of(), Set.of()));
		return users.save(user).getId();
	}

	public Dog selectedDog(Long userId, String name, Breed breed, String weightKg, String imageUrl) {
		Dog dog = Dog.register(new DogRegisterCommand(userId, name, breed, DogSex.FEMALE, LocalDate.of(2023, 1, 1),
				new BigDecimal(weightKg), imageUrl, null));
		dog.select();
		return dogs.save(dog);
	}

	public Dog selectedDog(Long userId, String name) {
		return selectedDog(userId, name, Breed.of(RegisteredBreed.POODLE), "5", "https://media.meongcoach.com/dog.jpg");
	}

	public Long memberWithDog(String nickname) {
		Long userId = member(nickname);
		selectedDog(userId, nickname + "네 강아지");
		return userId;
	}
}
