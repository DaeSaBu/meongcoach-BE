package com.daesabu.meongcoach.walk.adapter.webapi.dto;

import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkPartnerResult;
import com.daesabu.meongcoach.walk.domain.WalkMessage;
import java.time.LocalDateTime;

public record WalkConversationResponse(Long id, PartnerResponse partner, LastMessageResponse lastMessage,
		long unreadCount, LocalDateTime updatedAt) {

	public static WalkConversationResponse from(WalkConversationResult result) {
		return new WalkConversationResponse(result.conversation().getId(), PartnerResponse.from(result.partner()),
				LastMessageResponse.from(result.lastMessage()), result.unreadCount(),
				result.conversation().getUpdatedAt());
	}

	public record PartnerResponse(Long userId, String nickname, Long profileId, String dogName, String dogImageUrl,
			String dong) {

		static PartnerResponse from(WalkPartnerResult partner) {
			return new PartnerResponse(partner.userId(), partner.nickname(), partner.profileId(), partner.dogName(),
					partner.dogImageUrl(), partner.dong());
		}
	}

	public record LastMessageResponse(String content, LocalDateTime sentAt) {

		static LastMessageResponse from(WalkMessage message) {
			if (message == null) {
				return null;
			}
			return new LastMessageResponse(message.getContent(), message.getCreatedAt());
		}
	}
}
