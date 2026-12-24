package com.daesabu.meongcoach.walk.application.provided.dto;

import com.daesabu.meongcoach.walk.domain.Neighborhood;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WalkNeighborhoodRequest(
		@NotBlank @Size(max = Neighborhood.MAX_LENGTH) String sido,
		@NotBlank @Size(max = Neighborhood.MAX_LENGTH) String sigungu,
		@NotBlank @Size(max = Neighborhood.MAX_LENGTH) String dong
) {

	public Neighborhood toNeighborhood() {
		return new Neighborhood(sido, sigungu, dong);
	}
}
