package com.daesabu.meongcoach.walk.application;

import com.daesabu.meongcoach.walk.application.provided.WalkNeighborhoodRegister;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkNeighborhoodRequest;
import com.daesabu.meongcoach.walk.application.required.WalkNeighborhoodRepository;
import com.daesabu.meongcoach.walk.application.required.WalkProfileRepository;
import com.daesabu.meongcoach.walk.domain.Neighborhood;
import com.daesabu.meongcoach.walk.domain.WalkNeighborhood;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WalkNeighborhoodModifyService implements WalkNeighborhoodRegister {

	private final WalkNeighborhoodRepository neighborhoods;
	private final WalkProfileRepository profiles;

	@Override
	@Transactional
	public WalkNeighborhood verify(Long userId, WalkNeighborhoodRequest request) {
		Neighborhood neighborhood = request.toNeighborhood();
		LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
		profiles.lockByUserId(userId);
		Optional<WalkNeighborhood> existing = neighborhoods.findByUserId(userId);
		if (existing.isPresent()) {
			WalkNeighborhood verified = existing.get();
			verified.reverify(neighborhood, now);
			return verified;
		}
		return neighborhoods.save(WalkNeighborhood.verify(userId, neighborhood, now));
	}
}
