package com.daesabu.meongcoach.walk.application.provided.dto;

import java.time.LocalDateTime;

public record WalkFriendDetailResult(WalkFriendResult friend, LocalDateTime ownerJoinedAt) {
}
