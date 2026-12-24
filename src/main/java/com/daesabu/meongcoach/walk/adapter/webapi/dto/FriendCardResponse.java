package com.daesabu.meongcoach.walk.adapter.webapi.dto;

import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendResult;
import com.daesabu.meongcoach.walk.domain.FriendType;
import com.daesabu.meongcoach.walk.domain.WalkMatch;
import com.daesabu.meongcoach.walk.domain.WalkProfile;
import com.daesabu.meongcoach.walk.domain.WalkTimeSlot;
import java.util.List;

public record FriendCardResponse(Long profileId, FriendType type, DogSummaryResponse dog, String ownerNickname,
		String dong, boolean sameDong, List<WalkTimeSlot> timeSlots, List<String> reasons, boolean liked,
		long likeCount) {

	public static FriendCardResponse from(WalkFriendResult result) {
		WalkMatch match = result.match();
		WalkProfile profile = match.friend().profile();
		return new FriendCardResponse(profile.getId(), match.type(), DogSummaryResponse.from(match.friend().dog()),
				result.ownerNickname(), match.friend().neighborhood().getNeighborhood().dong(), match.sameDong(),
				WalkProfileResponse.sorted(profile), match.reasons(), match.liked(), result.likeCount());
	}
}
