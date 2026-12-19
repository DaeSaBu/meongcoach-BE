package com.daesabu.meongcoach.walk.domain.exception;

import com.daesabu.meongcoach.shared.exception.DomainException;

public class WalkFriendNotFoundException extends DomainException {
	public WalkFriendNotFoundException() {
		super(WalkErrorCode.WALK_FRIEND_NOT_FOUND);
	}
}
