package com.daesabu.meongcoach.walk.application.provided.dto;

import com.daesabu.meongcoach.walk.domain.FightHistory;
import com.daesabu.meongcoach.walk.domain.MeetReaction;
import com.daesabu.meongcoach.walk.domain.WalkProfile;
import com.daesabu.meongcoach.walk.domain.WalkProfileCommand;
import com.daesabu.meongcoach.walk.domain.WalkTimeSlot;
import com.daesabu.meongcoach.walk.domain.WalkWant;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public record WalkProfileRequest(
		@Size(max = WalkProfile.MAX_INTRO_LENGTH) String intro,
		@NotBlank String meetReaction,
		@NotBlank String fightHistory,
		@NotNull Boolean vaccinated,
		@NotBlank String want,
		@NotNull Boolean mentor,
		List<String> timeSlots,
		@NotNull @Valid WalkNeighborhoodRequest neighborhood,
		@NotNull Boolean safetyAgreed
) {

	public WalkProfileCommand toCommand() {
		Set<WalkTimeSlot> slots = Objects.requireNonNullElse(timeSlots, List.<String>of()).stream()
				.map(WalkTimeSlot::from)
				.collect(Collectors.toSet());
		return new WalkProfileCommand(intro, MeetReaction.from(meetReaction), FightHistory.from(fightHistory),
				vaccinated, WalkWant.from(want), mentor, slots, neighborhood.toNeighborhood(), safetyAgreed);
	}
}
