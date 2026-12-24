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
	public static final LocalDateTime NOW = LocalDateTime.parse("2026-12-19T12:00:00");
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
			Set<WalkTimeSlot> timeSlots) {
		return new WalkProfileCommand("같이 걸어요", reaction, FightHistory.NONE, true, want, mentor, timeSlots, true);
	}

	public static WalkProfileCommand command() {
		return command(MeetReaction.INDIFFERENT, WalkWant.BOTH, false, Set.of());
	}

	public static Setup setup(MeetReaction reaction, WalkWant want, boolean mentor, Set<WalkTimeSlot> timeSlots,
			Neighborhood neighborhood) {
		return new Setup(command(reaction, want, mentor, timeSlots), neighborhood);
	}

	public static Setup setup(Neighborhood neighborhood) {
		return new Setup(command(), neighborhood);
	}

	public static WalkNeighborhood verified(long userId, Neighborhood neighborhood, LocalDateTime verifiedAt) {
		return WalkNeighborhood.verify(userId, neighborhood, verifiedAt);
	}

	public static WalkProfile profile(long id, WalkDog dog, WalkProfileCommand command, LocalDateTime updatedAt) {
		WalkProfile profile = WalkProfile.register(dog.userId(), dog, command);
		ReflectionTestUtils.setField(profile, "id", id);
		ReflectionTestUtils.setField(profile, "updatedAt", updatedAt);
		return profile;
	}

	public static WalkFriend friend(long id, WalkDog dog, Setup setup) {
		return friend(id, dog, setup, LocalDateTime.parse("2026-12-01T00:00:00"));
	}

	public static WalkFriend friend(long id, WalkDog dog, Setup setup, LocalDateTime updatedAt) {
		WalkNeighborhood neighborhood = verified(dog.userId(), setup.neighborhood(), NOW.minusDays(1));
		return new WalkFriend(profile(id, dog, setup.command(), updatedAt), dog, neighborhood);
	}

	public static WalkFriend friend(long id, WalkDog dog, Setup setup, WalkNeighborhood neighborhood) {
		return new WalkFriend(profile(id, dog, setup.command(), LocalDateTime.parse("2026-12-01T00:00:00")), dog,
				neighborhood);
	}

	public record Setup(WalkProfileCommand command, Neighborhood neighborhood) {
	}
}
