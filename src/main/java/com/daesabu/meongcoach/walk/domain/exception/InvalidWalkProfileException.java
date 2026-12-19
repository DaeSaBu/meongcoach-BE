package com.daesabu.meongcoach.walk.domain.exception;

import com.daesabu.meongcoach.shared.exception.DomainException;

public class InvalidWalkProfileException extends DomainException {
	public InvalidWalkProfileException() {
		super(WalkErrorCode.WALK_PROFILE_INVALID);
	}
}
