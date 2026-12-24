package com.daesabu.meongcoach.walk.application.provided;

import com.daesabu.meongcoach.report.application.provided.dto.ReportRegisterRequest;
import jakarta.validation.Valid;

/**
 * 산책 친구 관심, 신고 능력.
 */
public interface WalkFriendRegister {

	/**
	 * 볼 수 있는 산책 친구에게 관심을 표시한다. 이미 표시했으면 아무것도 하지 않는다. 볼 수 없는 친구면 {@code WalkFriendNotFoundException}을 던진다.
	 */
	void like(Long userId, Long profileId);

	/**
	 * 산책 친구에게 표시한 관심을 지운다. 표시하지 않았으면 아무것도 하지 않는다.
	 */
	void unlike(Long userId, Long profileId);

	/**
	 * 볼 수 있는 산책 친구의 프로필을 신고한다. 볼 수 없는 친구면 {@code WalkFriendNotFoundException},
	 * 이미 신고했으면 {@code ReportAlreadyRegisteredException}을 던진다.
	 */
	void report(Long userId, Long profileId, @Valid ReportRegisterRequest request);
}
