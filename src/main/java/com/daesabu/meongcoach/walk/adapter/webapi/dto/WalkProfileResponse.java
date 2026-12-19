package com.daesabu.meongcoach.walk.adapter.webapi.dto;

import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileResult;
import com.daesabu.meongcoach.walk.domain.FightHistory;
import com.daesabu.meongcoach.walk.domain.MeetReaction;
import com.daesabu.meongcoach.walk.domain.WalkProfile;
import com.daesabu.meongcoach.walk.domain.WalkTimeSlot;
import com.daesabu.meongcoach.walk.domain.WalkWant;
import java.util.List;

public record WalkProfileResponse(Long id, DogSummaryResponse dog, String intro, MeetReaction meetReaction,
		FightHistory fightHistory, boolean vaccinated, WalkWant want, boolean mentor, List<WalkTimeSlot> timeSlots,
		NeighborhoodResponse neighborhood) {

	public static WalkProfileResponse from(WalkProfileResult result) {
		WalkProfile profile = result.profile();
		return new WalkProfileResponse(profile.getId(), DogSummaryResponse.from(result.dog()), profile.getIntro(),
				profile.getMeetReaction(), profile.getFightHistory(), profile.isVaccinated(), profile.getWant(),
				profile.isMentor(), sorted(profile), NeighborhoodResponse.from(profile.getNeighborhood()));
	}

	static List<WalkTimeSlot> sorted(WalkProfile profile) {
		return profile.getTimeSlots().stream().sorted().toList();
	}
}
