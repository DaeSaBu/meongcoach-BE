package com.daesabu.meongcoach.walk.adapter.webapi.dto;

import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendDetailResult;
import com.daesabu.meongcoach.walk.domain.FriendType;
import com.daesabu.meongcoach.walk.domain.MeetReaction;
import com.daesabu.meongcoach.walk.domain.WalkFriend;
import com.daesabu.meongcoach.walk.domain.WalkProfile;
import com.daesabu.meongcoach.walk.domain.WalkTimeSlot;
import java.time.LocalDateTime;
import java.util.List;

public record FriendDetailResponse(Long profileId, FriendType type, DogSummaryResponse dog, String ownerNickname,
		String dong, boolean sameDong, List<WalkTimeSlot> timeSlots, List<String> reasons, boolean liked,
		long likeCount, String intro, MeetReaction meetReaction, Long ownerUserId, LocalDateTime ownerJoinedAt,
		int neighborhoodVerifiedCount) {

	public static FriendDetailResponse from(WalkFriendDetailResult result) {
		FriendCardResponse card = FriendCardResponse.from(result.friend());
		WalkFriend friend = result.friend().match().friend();
		WalkProfile profile = friend.profile();
		return new FriendDetailResponse(card.profileId(), card.type(), card.dog(), card.ownerNickname(), card.dong(),
				card.sameDong(), card.timeSlots(), card.reasons(), card.liked(), card.likeCount(), profile.getIntro(),
				profile.getMeetReaction(), profile.getUserId(), result.ownerJoinedAt(),
				friend.neighborhood().getVerifiedCount());
	}
}
