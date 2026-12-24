package com.daesabu.meongcoach.walk.application.provided;

import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileResult;
import jakarta.validation.Valid;

/**
 * 산책 친구 프로필 변경 능력.
 */
public interface WalkProfileRegister {

	/**
	 * 회원의 선택된 강아지로 산책 친구 프로필을 만들고, 이미 있으면 선택된 강아지와 답변으로 수정한다.
	 * 선택된 강아지가 없거나 맹견이거나, 문 적이 있거나 예방접종을 하지 않았거나 안전 약속에 동의하지 않았으면 {@code WalkProfileNotEligibleException},
	 * 선택지가 잘못됐으면 {@code InvalidWalkProfileException}을 던진다.
	 */
	WalkProfileResult register(Long userId, @Valid WalkProfileRequest request);

	/**
	 * 회원의 산책 친구 프로필을 그만둔다. 프로필이 없으면 아무것도 하지 않는다.
	 */
	void delete(Long userId);
}
