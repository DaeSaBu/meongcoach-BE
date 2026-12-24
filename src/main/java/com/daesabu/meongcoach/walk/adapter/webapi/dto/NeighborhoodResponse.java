package com.daesabu.meongcoach.walk.adapter.webapi.dto;

import com.daesabu.meongcoach.walk.domain.Neighborhood;
import com.daesabu.meongcoach.walk.domain.WalkNeighborhood;
import java.time.LocalDateTime;

public record NeighborhoodResponse(String sido, String sigungu, String dong, LocalDateTime verifiedAt,
		LocalDateTime expiresAt, boolean expired, int verifiedCount) {

	public static NeighborhoodResponse from(WalkNeighborhood verified) {
		Neighborhood neighborhood = verified.getNeighborhood();
		boolean expired = verified.isExpired(LocalDateTime.now());
		return new NeighborhoodResponse(neighborhood.sido(), neighborhood.sigungu(), neighborhood.dong(),
				verified.getVerifiedAt(), verified.expiresAt(), expired, verified.getVerifiedCount());
	}
}
