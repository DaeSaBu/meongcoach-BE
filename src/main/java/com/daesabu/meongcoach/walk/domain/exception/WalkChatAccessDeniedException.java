package com.daesabu.meongcoach.walk.domain.exception;

import com.daesabu.meongcoach.shared.exception.DomainException;

public class WalkChatAccessDeniedException extends DomainException {
	public WalkChatAccessDeniedException() {
		super(WalkErrorCode.WALK_CHAT_ACCESS_DENIED);
	}
}
