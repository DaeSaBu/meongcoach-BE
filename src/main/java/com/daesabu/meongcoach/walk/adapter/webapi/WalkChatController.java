package com.daesabu.meongcoach.walk.adapter.webapi;

import com.daesabu.meongcoach.shared.security.CurrentUserId;
import com.daesabu.meongcoach.walk.adapter.webapi.dto.UnreadCountResponse;
import com.daesabu.meongcoach.walk.adapter.webapi.dto.WalkConversationResponse;
import com.daesabu.meongcoach.walk.adapter.webapi.dto.WalkMessageResponse;
import com.daesabu.meongcoach.walk.application.provided.WalkChatFinder;
import com.daesabu.meongcoach.walk.application.provided.WalkChatRegister;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationOpenRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkMessageRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkReadRequest;
import com.daesabu.meongcoach.walk.domain.WalkMessage;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/walk/conversations")
@RequiredArgsConstructor
public class WalkChatController {

	private final WalkChatFinder finder;
	private final WalkChatRegister register;

	@PostMapping
	public WalkConversationResponse open(
			@CurrentUserId Long userId, @Valid @RequestBody WalkConversationOpenRequest request) {
		WalkConversationResult result = register.open(userId, request);
		return WalkConversationResponse.from(result);
	}

	@GetMapping
	public List<WalkConversationResponse> conversations(@CurrentUserId Long userId) {
		return finder.findConversations(userId).stream().map(WalkConversationResponse::from).toList();
	}

	@GetMapping("/unread-count")
	public UnreadCountResponse unreadCount(@CurrentUserId Long userId) {
		long count = finder.countUnreadConversations(userId);
		return new UnreadCountResponse(count);
	}

	@GetMapping("/{id}/messages")
	public List<WalkMessageResponse> latestMessages(@CurrentUserId Long userId, @PathVariable @Positive Long id) {
		return toResponses(finder.latestMessages(userId, id), userId);
	}

	@GetMapping("/{id}/messages/new")
	public List<WalkMessageResponse> newMessages(
			@CurrentUserId Long userId, @PathVariable @Positive Long id, @RequestParam @PositiveOrZero long after) {
		return toResponses(finder.newMessages(userId, id, after), userId);
	}

	@GetMapping("/{id}/messages/previous")
	public List<WalkMessageResponse> previousMessages(
			@CurrentUserId Long userId, @PathVariable @Positive Long id, @RequestParam @Positive long before) {
		return toResponses(finder.previousMessages(userId, id, before), userId);
	}

	@PostMapping("/{id}/messages")
	public WalkMessageResponse send(
			@CurrentUserId Long userId, @PathVariable @Positive Long id,
			@Valid @RequestBody WalkMessageRequest request) {
		WalkMessage message = register.send(userId, id, request);
		return WalkMessageResponse.of(message, userId);
	}

	@PutMapping("/{id}/read")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void read(
			@CurrentUserId Long userId, @PathVariable @Positive Long id, @Valid @RequestBody WalkReadRequest request) {
		register.read(userId, id, request);
	}

	private List<WalkMessageResponse> toResponses(List<WalkMessage> messages, Long userId) {
		return messages.stream().map(message -> WalkMessageResponse.of(message, userId)).toList();
	}
}
