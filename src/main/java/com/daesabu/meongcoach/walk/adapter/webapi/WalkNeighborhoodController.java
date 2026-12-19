package com.daesabu.meongcoach.walk.adapter.webapi;

import com.daesabu.meongcoach.shared.security.CurrentUserId;
import com.daesabu.meongcoach.walk.adapter.webapi.dto.NeighborhoodResponse;
import com.daesabu.meongcoach.walk.application.provided.WalkNeighborhoodFinder;
import com.daesabu.meongcoach.walk.application.provided.WalkNeighborhoodRegister;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkNeighborhoodRequest;
import com.daesabu.meongcoach.walk.domain.WalkNeighborhood;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/walk/neighborhood")
@RequiredArgsConstructor
public class WalkNeighborhoodController {

	private final WalkNeighborhoodFinder finder;
	private final WalkNeighborhoodRegister register;

	@GetMapping
	public NeighborhoodResponse myNeighborhood(@CurrentUserId Long userId) {
		WalkNeighborhood neighborhood = finder.findMyNeighborhood(userId);
		return NeighborhoodResponse.from(neighborhood);
	}

	@PutMapping
	public NeighborhoodResponse verify(@CurrentUserId Long userId, @Valid @RequestBody WalkNeighborhoodRequest request) {
		WalkNeighborhood neighborhood = register.verify(userId, request);
		return NeighborhoodResponse.from(neighborhood);
	}
}
