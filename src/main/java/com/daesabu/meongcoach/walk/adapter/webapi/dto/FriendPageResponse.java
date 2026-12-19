package com.daesabu.meongcoach.walk.adapter.webapi.dto;

import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendPageResult;
import java.util.List;

public record FriendPageResponse(List<FriendCardResponse> items, boolean hasNext) {

	public static FriendPageResponse from(WalkFriendPageResult result) {
		List<FriendCardResponse> items = result.items().stream().map(FriendCardResponse::from).toList();
		return new FriendPageResponse(items, result.hasNext());
	}
}
