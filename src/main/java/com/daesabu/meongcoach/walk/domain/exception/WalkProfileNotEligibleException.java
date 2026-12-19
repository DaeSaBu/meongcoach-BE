package com.daesabu.meongcoach.walk.domain.exception;

import com.daesabu.meongcoach.shared.exception.DomainException;

public class WalkProfileNotEligibleException extends DomainException {
	public WalkProfileNotEligibleException() {
		super(WalkErrorCode.WALK_PROFILE_NOT_ELIGIBLE);
	}
}
