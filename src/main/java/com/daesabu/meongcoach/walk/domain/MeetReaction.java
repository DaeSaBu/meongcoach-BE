package com.daesabu.meongcoach.walk.domain;

import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkProfileException;
import java.util.Arrays;

public enum MeetReaction {
	FRIENDLY,
	INDIFFERENT,
	NERVOUS,
	REACTIVE,
	;

	public static MeetReaction from(String value) {
		return Arrays.stream(values())
				.filter(constant -> constant.name().equals(value))
				.findFirst()
				.orElseThrow(InvalidWalkProfileException::new);
	}

	public boolean isSteady() {
		return this == FRIENDLY || this == INDIFFERENT;
	}

	public boolean isSensitive() {
		return this == NERVOUS || this == REACTIVE;
	}
}
