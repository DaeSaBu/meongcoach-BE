package com.daesabu.meongcoach.walk.application.provided;

import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendDetailResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendPageResult;

/**
 * 산책 친구 찾기 능력.
 */
public interface WalkFriendFinder {

	/**
	 * 회원과 같은 시도, 시군구의 산책 친구를 필터에 맞춰 추천 순서로 한 페이지 반환한다. 차단한, 차단당한 회원과 탈퇴 회원은 뺀다.
	 * 회원의 프로필이 없으면 {@code WalkProfileNotFoundException}, 필터가 잘못됐으면 {@code InvalidWalkFriendFilterException}을 던진다.
	 */
	WalkFriendPageResult findFriends(Long userId, String filter, int page, int size);

	/**
	 * 회원이 볼 수 있는 산책 친구 한 명의 상세를 반환한다. 회원의 프로필이 없으면 {@code WalkProfileNotFoundException},
	 * 프로필이 없거나 본인이거나 차단 관계이거나 범위 밖이면 {@code WalkFriendNotFoundException}을 던진다.
	 */
	WalkFriendDetailResult findFriend(Long userId, Long profileId);
}
