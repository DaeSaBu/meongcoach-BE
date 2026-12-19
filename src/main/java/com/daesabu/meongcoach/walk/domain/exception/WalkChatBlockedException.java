package com.daesabu.meongcoach.walk.domain.exception;

import com.daesabu.meongcoach.shared.exception.DomainException;

public class WalkChatBlockedException extends DomainException {
	public WalkChatBlockedException() {
		super(WalkErrorCode.WALK_CHAT_BLOCKED);
	}
}
