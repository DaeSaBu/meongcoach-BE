package com.daesabu.meongcoach.user.application.provided;

import com.daesabu.meongcoach.user.domain.User;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Set;

public interface UserFinder {
	/**
	 * 활성 ADMIN·EXPERT 회원의 ID를 반환한다.
	 */
	Set<Long> findActiveOperatorIds();

	boolean isActiveUser(Long userId);

	User findById(Long userId);

	/**
	 * 회원 ID 목록에 해당하는 회원의 ID와 프로필 닉네임·이미지, 전문가 여부를 반환한다. 프로필이 없는 회원은 결과에서 빠진다.
	 */
	UserProfileSummaries findProfileSummaries(Collection<Long> userIds);

	/**
	 * 회원 ID 목록 중 상태가 활성인 회원의 ID만 반환한다. 없는 회원과 탈퇴 회원은 결과에서 빠진다.
	 */
	Set<Long> findActiveUserIds(Collection<Long> userIds);

	/**
	 * 회원의 가입 시각을 반환한다. 없는 회원이면 {@code UserNotFoundException}을 던진다.
	 */
	LocalDateTime findJoinedAt(Long userId);
}
