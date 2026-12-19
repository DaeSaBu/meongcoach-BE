package com.daesabu.meongcoach.walk.application.provided.dto;

import com.daesabu.meongcoach.walk.domain.WalkConversation;
import com.daesabu.meongcoach.walk.domain.WalkMessage;

public record WalkConversationResult(WalkConversation conversation, WalkPartnerResult partner,
		WalkMessage lastMessage, long unreadCount) {
}
