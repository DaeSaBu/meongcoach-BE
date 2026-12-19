package com.daesabu.meongcoach.walk.adapter.webapi;

import com.daesabu.meongcoach.shared.security.CurrentUserId;
import com.daesabu.meongcoach.walk.adapter.webapi.dto.WalkProfileResponse;
import com.daesabu.meongcoach.walk.application.provided.WalkProfileFinder;
import com.daesabu.meongcoach.walk.application.provided.WalkProfileRegister;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/walk/profiles/me")
@RequiredArgsConstructor
public class WalkProfileController {

	private final WalkProfileFinder finder;
	private final WalkProfileRegister register;

	@GetMapping
	public WalkProfileResponse myProfile(@CurrentUserId Long userId) {
		WalkProfileResult result = finder.findMyProfile(userId);
		return WalkProfileResponse.from(result);
	}

	@PutMapping
	public WalkProfileResponse register(@CurrentUserId Long userId, @Valid @RequestBody WalkProfileRequest request) {
		WalkProfileResult result = register.register(userId, request);
		return WalkProfileResponse.from(result);
	}

	@DeleteMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@CurrentUserId Long userId) {
		register.delete(userId);
	}
}
