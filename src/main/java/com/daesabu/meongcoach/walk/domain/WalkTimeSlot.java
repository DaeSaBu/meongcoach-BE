package com.daesabu.meongcoach.walk.domain;

import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkProfileException;
import java.util.Arrays;

public enum WalkTimeSlot {
	WEEKDAY_MORNING,
	WEEKDAY_EVENING,
	WEEKEND_MORNING,
	WEEKEND_AFTERNOON,
	;

	public static WalkTimeSlot from(String value) {
		return Arrays.stream(values())
				.filter(constant -> constant.name().equals(value))
				.findFirst()
				.orElseThrow(InvalidWalkProfileException::new);
	}
}
