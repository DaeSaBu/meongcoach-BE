package com.daesabu.meongcoach.walk.domain.exception;

import com.daesabu.meongcoach.shared.exception.DomainException;

public class WalkProfileNotFoundException extends DomainException {
	public WalkProfileNotFoundException() {
		super(WalkErrorCode.WALK_PROFILE_NOT_FOUND);
	}
}
