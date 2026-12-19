package com.daesabu.meongcoach.walk.domain;

public record WalkMessageSentEvent(Long messageId, Long conversationId, Long senderId, Long recipientId,
		String preview) {
}
