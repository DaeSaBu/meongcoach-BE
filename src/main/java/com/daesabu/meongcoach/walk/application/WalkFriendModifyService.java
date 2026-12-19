package com.daesabu.meongcoach.walk.application;

import com.daesabu.meongcoach.report.application.provided.ReportRegister;
import com.daesabu.meongcoach.report.application.provided.dto.ReportRegisterRequest;
import com.daesabu.meongcoach.report.domain.shared.ReportTargetType;
import com.daesabu.meongcoach.walk.application.provided.WalkFriendFinder;
import com.daesabu.meongcoach.walk.application.provided.WalkFriendRegister;
import com.daesabu.meongcoach.walk.application.required.WalkLikeRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WalkFriendModifyService implements WalkFriendRegister {

	private final WalkFriendFinder friendFinder;
	private final WalkLikeRepository likes;
	private final ReportRegister reportRegister;

	@Override
	@Transactional
	public void like(Long userId, Long profileId) {
		friendFinder.findFriend(userId, profileId);
		likes.insertIfAbsent(userId, profileId, LocalDateTime.now());
	}

	@Override
	@Transactional
	public void unlike(Long userId, Long profileId) {
		likes.deleteByUserIdAndProfileId(userId, profileId);
	}

	@Override
	@Transactional
	public void report(Long userId, Long profileId, ReportRegisterRequest request) {
		friendFinder.findFriend(userId, profileId);
		reportRegister.register(userId, ReportTargetType.WALK_PROFILE, profileId, request);
	}
}
