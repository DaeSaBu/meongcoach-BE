package com.daesabu.meongcoach.walk.domain;

import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkProfileException;
import java.util.Arrays;

public enum FightHistory {
	NONE,
	SCUFFLE,
	BITE,
	;

	public static FightHistory from(String value) {
		return Arrays.stream(values())
				.filter(constant -> constant.name().equals(value))
				.findFirst()
				.orElseThrow(InvalidWalkProfileException::new);
	}
}
