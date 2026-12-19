package com.daesabu.meongcoach.walk.application.provided;

import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileResult;
import com.daesabu.meongcoach.walk.domain.WalkProfile;

/**
 * 산책 친구 프로필 조회 능력.
 */
public interface WalkProfileFinder {

	/**
	 * 회원의 산책 친구 프로필과 그 강아지를 반환한다. 프로필이 없거나 프로필의 강아지가 삭제됐으면 {@code WalkProfileNotFoundException}을 던진다.
	 */
	WalkProfileResult findMyProfile(Long userId);

	/**
	 * 다른 회원의 산책 친구 프로필을 반환한다. 없거나 그만뒀거나 회원 본인의 프로필이면 {@code WalkFriendNotFoundException}을 던진다.
	 */
	WalkProfile findOtherProfile(Long userId, Long profileId);
}
