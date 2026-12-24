package com.daesabu.meongcoach.walk.domain.exception;

import com.daesabu.meongcoach.shared.exception.DomainException;

public class InvalidWalkFriendFilterException extends DomainException {
	public InvalidWalkFriendFilterException() {
		super(WalkErrorCode.WALK_FRIEND_FILTER_INVALID);
	}
}
