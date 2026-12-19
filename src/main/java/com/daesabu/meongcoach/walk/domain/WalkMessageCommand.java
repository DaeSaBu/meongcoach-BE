package com.daesabu.meongcoach.walk.domain;

import java.util.UUID;

public record WalkMessageCommand(Long conversationId, Long senderId, UUID clientMessageId, String content) {
}
