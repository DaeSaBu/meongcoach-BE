package com.daesabu.meongcoach.walk.application.provided.dto;

import java.util.List;

public record WalkFriendPageResult(List<WalkFriendResult> items, boolean hasNext) {
}
