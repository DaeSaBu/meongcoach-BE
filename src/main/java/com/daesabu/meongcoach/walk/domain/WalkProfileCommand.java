package com.daesabu.meongcoach.walk.domain;

import java.util.Set;

public record WalkProfileCommand(String intro, MeetReaction meetReaction, FightHistory fightHistory,
		boolean vaccinated, WalkWant want, boolean mentor, Set<WalkTimeSlot> timeSlots, Neighborhood neighborhood,
		boolean safetyAgreed) {
}
