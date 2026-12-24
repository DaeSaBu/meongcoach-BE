package com.daesabu.meongcoach.walk.domain.exception;

import com.daesabu.meongcoach.shared.exception.DomainException;

public class InvalidWalkMessageException extends DomainException {
	public InvalidWalkMessageException() {
		super(WalkErrorCode.WALK_CHAT_MESSAGE_INVALID);
	}
}
