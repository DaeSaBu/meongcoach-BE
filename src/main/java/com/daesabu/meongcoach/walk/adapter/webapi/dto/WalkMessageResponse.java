package com.daesabu.meongcoach.walk.adapter.webapi.dto;

import com.daesabu.meongcoach.walk.domain.WalkMessage;
import java.time.LocalDateTime;
import java.util.UUID;

public record WalkMessageResponse(Long id, UUID clientMessageId, Long senderId, boolean mine, String content,
		LocalDateTime sentAt) {

	public static WalkMessageResponse of(WalkMessage message, Long userId) {
		return new WalkMessageResponse(message.getId(), message.getClientMessageId(), message.getSenderId(),
				message.isSentBy(userId), message.getContent(), message.getCreatedAt());
	}
}
