package com.daesabu.meongcoach.walk.domain;

import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkProfileException;
import java.util.Arrays;

public enum WalkWant {
	LEARN,
	PRACTICE,
	BOTH,
	;

	public static WalkWant from(String value) {
		return Arrays.stream(values())
				.filter(constant -> constant.name().equals(value))
				.findFirst()
				.orElseThrow(InvalidWalkProfileException::new);
	}

	public boolean wantsMentor() {
		return this == LEARN || this == BOTH;
	}
}
