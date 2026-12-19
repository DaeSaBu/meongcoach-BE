package com.daesabu.meongcoach.walk.domain.exception;

import com.daesabu.meongcoach.shared.exception.DomainException;

public class WalkNeighborhoodNotVerifiedException extends DomainException {
	public WalkNeighborhoodNotVerifiedException() {
		super(WalkErrorCode.WALK_NEIGHBORHOOD_NOT_VERIFIED);
	}
}
