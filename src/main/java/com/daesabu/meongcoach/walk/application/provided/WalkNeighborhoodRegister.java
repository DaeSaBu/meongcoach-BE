package com.daesabu.meongcoach.walk.application.provided;

import com.daesabu.meongcoach.walk.application.provided.dto.WalkNeighborhoodRequest;
import com.daesabu.meongcoach.walk.domain.WalkNeighborhood;
import jakarta.validation.Valid;

/**
 * 산책 동네 인증 능력.
 */
public interface WalkNeighborhoodRegister {

	/**
	 * 회원이 지금 그 동네에 있다고 서버 시각으로 인증한다. 같은 시도, 시군구, 동이면 인증 횟수를 1 늘리고, 다른 동네면 동네를 바꾸고 횟수를 1로 돌린다.
	 * 동네 이름이 비었거나 30자를 넘으면 {@code InvalidWalkProfileException}을 던진다.
	 */
	WalkNeighborhood verify(Long userId, @Valid WalkNeighborhoodRequest request);
}
