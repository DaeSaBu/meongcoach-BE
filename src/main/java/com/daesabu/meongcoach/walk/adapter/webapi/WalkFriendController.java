package com.daesabu.meongcoach.walk.adapter.webapi;

import com.daesabu.meongcoach.report.application.provided.dto.ReportRegisterRequest;
import com.daesabu.meongcoach.shared.security.CurrentUserId;
import com.daesabu.meongcoach.walk.adapter.webapi.dto.FriendDetailResponse;
import com.daesabu.meongcoach.walk.adapter.webapi.dto.FriendPageResponse;
import com.daesabu.meongcoach.walk.application.provided.WalkFriendFinder;
import com.daesabu.meongcoach.walk.application.provided.WalkFriendRegister;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendDetailResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendPageResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/walk/friends")
@RequiredArgsConstructor
public class WalkFriendController {

	private final WalkFriendFinder finder;
	private final WalkFriendRegister register;

	@GetMapping
	public FriendPageResponse friends(
			@CurrentUserId Long userId,
			@RequestParam(defaultValue = "ALL") String filter,
			@RequestParam(defaultValue = "0") @PositiveOrZero int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
		WalkFriendPageResult result = finder.findFriends(userId, filter, page, size);
		return FriendPageResponse.from(result);
	}

	@GetMapping("/{profileId}")
	public FriendDetailResponse friend(@CurrentUserId Long userId, @PathVariable @Positive Long profileId) {
		WalkFriendDetailResult result = finder.findFriend(userId, profileId);
		return FriendDetailResponse.from(result);
	}

	@PutMapping("/{profileId}/like")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void like(@CurrentUserId Long userId, @PathVariable @Positive Long profileId) {
		register.like(userId, profileId);
	}

	@DeleteMapping("/{profileId}/like")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void unlike(@CurrentUserId Long userId, @PathVariable @Positive Long profileId) {
		register.unlike(userId, profileId);
	}

	@PostMapping("/{profileId}/reports")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void report(
			@CurrentUserId Long userId,
			@PathVariable @Positive Long profileId,
			@Valid @RequestBody ReportRegisterRequest request) {
		register.report(userId, profileId, request);
	}
}
