package com.daesabu.meongcoach.walk.domain.exception;

import com.daesabu.meongcoach.shared.exception.DomainException;

public class WalkNeighborhoodNotFoundException extends DomainException {
	public WalkNeighborhoodNotFoundException() {
		super(WalkErrorCode.WALK_NEIGHBORHOOD_NOT_FOUND);
	}
}
