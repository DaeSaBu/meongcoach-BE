package com.daesabu.meongcoach.walk.domain;

import com.daesabu.meongcoach.dog.domain.shared.Breed;
import com.daesabu.meongcoach.dog.domain.shared.DogSex;
import com.daesabu.meongcoach.dog.domain.shared.RegisteredBreed;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import org.springframework.test.util.ReflectionTestUtils;

public final class WalkFixtures {

	public static final Neighborhood MANGWON = new Neighborhood("서울특별시", "마포구", "망원동");
	public static final Neighborhood HAPJEONG = new Neighborhood("서울특별시", "마포구", "합정동");
	public static final Neighborhood JAMSIL = new Neighborhood("서울특별시", "송파구", "잠실동");

	private WalkFixtures() {
	}

	public static WalkDog dog(long id, long userId, Breed breed, Integer age, String weightKg, String imageUrl) {
		BigDecimal weight = null;
		if (weightKg != null) {
			weight = new BigDecimal(weightKg);
		}
		return new WalkDog(id, userId, "강아지" + id, breed, DogSex.MALE, age, weight, imageUrl, Set.of());
	}

	public static WalkDog poodle(long id, long userId) {
		return dog(id, userId, Breed.of(RegisteredBreed.POODLE), 3, "5.0", "https://media.meongcoach.com/dog.jpg");
	}

	public static WalkProfileCommand command(MeetReaction reaction, WalkWant want, boolean mentor,
			Set<WalkTimeSlot> timeSlots, Neighborhood neighborhood) {
		return new WalkProfileCommand("같이 걸어요", reaction, FightHistory.NONE, true, want, mentor, timeSlots,
				neighborhood, true);
	}

	public static WalkProfileCommand command(Neighborhood neighborhood) {
		return command(MeetReaction.INDIFFERENT, WalkWant.BOTH, false, Set.of(), neighborhood);
	}

	public static WalkProfile profile(long id, WalkDog dog, WalkProfileCommand command, LocalDateTime updatedAt) {
		WalkProfile profile = WalkProfile.register(dog.userId(), dog, command);
		ReflectionTestUtils.setField(profile, "id", id);
		ReflectionTestUtils.setField(profile, "updatedAt", updatedAt);
		return profile;
	}

	public static WalkFriend friend(long id, WalkDog dog, WalkProfileCommand command) {
		return new WalkFriend(profile(id, dog, command, LocalDateTime.parse("2026-12-01T00:00:00")), dog);
	}

	public static WalkFriend friend(long id, WalkDog dog, WalkProfileCommand command, LocalDateTime updatedAt) {
		return new WalkFriend(profile(id, dog, command, updatedAt), dog);
	}
}
