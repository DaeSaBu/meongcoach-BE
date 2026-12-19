package com.daesabu.meongcoach.walk.application.provided.dto;

import com.daesabu.meongcoach.walk.domain.WalkMatch;

public record WalkFriendResult(WalkMatch match, String ownerNickname, long likeCount) {
}
