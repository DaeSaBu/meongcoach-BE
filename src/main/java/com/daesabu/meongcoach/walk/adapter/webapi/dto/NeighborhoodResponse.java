package com.daesabu.meongcoach.walk.adapter.webapi.dto;

import com.daesabu.meongcoach.walk.domain.Neighborhood;

public record NeighborhoodResponse(String sido, String sigungu, String dong) {

	public static NeighborhoodResponse from(Neighborhood neighborhood) {
		return new NeighborhoodResponse(neighborhood.sido(), neighborhood.sigungu(), neighborhood.dong());
	}
}
