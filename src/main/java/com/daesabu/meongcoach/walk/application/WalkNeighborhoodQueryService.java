package com.daesabu.meongcoach.walk.application;

import com.daesabu.meongcoach.walk.application.provided.WalkNeighborhoodFinder;
import com.daesabu.meongcoach.walk.application.required.WalkNeighborhoodRepository;
import com.daesabu.meongcoach.walk.domain.WalkNeighborhood;
import com.daesabu.meongcoach.walk.domain.exception.WalkNeighborhoodNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WalkNeighborhoodQueryService implements WalkNeighborhoodFinder {

	private final WalkNeighborhoodRepository neighborhoods;

	@Override
	public WalkNeighborhood findMyNeighborhood(Long userId) {
		return neighborhoods.findByUserId(userId).orElseThrow(WalkNeighborhoodNotFoundException::new);
	}
}
