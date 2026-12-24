package com.daesabu.meongcoach.walk.domain;

import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkFriendFilterException;
import java.util.Arrays;

public enum FriendFilter {
	ALL,
	LEARN,
	PRACTICE,
	SAME_BREED,
	LIKED,
	;

	public static FriendFilter from(String value) {
		return Arrays.stream(values())
				.filter(constant -> constant.name().equals(value))
				.findFirst()
				.orElseThrow(InvalidWalkFriendFilterException::new);
	}
}
