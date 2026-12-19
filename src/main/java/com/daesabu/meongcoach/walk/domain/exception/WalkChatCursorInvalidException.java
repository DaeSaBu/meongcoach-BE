package com.daesabu.meongcoach.walk.domain.exception;

import com.daesabu.meongcoach.shared.exception.DomainException;

public class WalkChatCursorInvalidException extends DomainException {
	public WalkChatCursorInvalidException() {
		super(WalkErrorCode.WALK_CHAT_CURSOR_INVALID);
	}
}
