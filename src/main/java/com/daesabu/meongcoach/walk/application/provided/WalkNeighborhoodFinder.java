package com.daesabu.meongcoach.walk.application.provided;

import com.daesabu.meongcoach.walk.domain.WalkNeighborhood;

/**
 * 산책 동네 인증 조회 능력.
 */
public interface WalkNeighborhoodFinder {

	/**
	 * 회원의 동네 인증을 만료 여부와 관계없이 반환한다. 인증한 적이 없으면 {@code WalkNeighborhoodNotFoundException}을 던진다.
	 */
	WalkNeighborhood findMyNeighborhood(Long userId);
}
