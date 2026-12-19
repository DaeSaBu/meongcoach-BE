package com.daesabu.meongcoach.walk.application;

import com.daesabu.meongcoach.community.application.provided.BlockFinder;
import com.daesabu.meongcoach.walk.application.provided.WalkChatFinder;
import com.daesabu.meongcoach.walk.application.provided.WalkChatRegister;
import com.daesabu.meongcoach.walk.application.provided.WalkProfileFinder;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationOpenRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkMessageRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkReadRequest;
import com.daesabu.meongcoach.walk.application.required.WalkConversationReadRepository;
import com.daesabu.meongcoach.walk.application.required.WalkConversationRepository;
import com.daesabu.meongcoach.walk.application.required.WalkMessageRepository;
import com.daesabu.meongcoach.walk.domain.WalkConversation;
import com.daesabu.meongcoach.walk.domain.WalkMessage;
import com.daesabu.meongcoach.walk.domain.WalkMessageCommand;
import com.daesabu.meongcoach.walk.domain.WalkProfile;
import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkMessageException;
import com.daesabu.meongcoach.walk.domain.exception.WalkChatBlockedException;
import com.daesabu.meongcoach.walk.domain.exception.WalkChatCursorInvalidException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WalkChatModifyService implements WalkChatRegister {

	private final WalkProfileFinder profileFinder;
	private final WalkChatFinder chatFinder;
	private final WalkConversationRepository conversations;
	private final WalkMessageRepository messages;
	private final WalkConversationReadRepository reads;
	private final BlockFinder blockFinder;
	private final ApplicationEventPublisher events;

	@Override
	@Transactional
	public WalkConversationResult open(Long userId, WalkConversationOpenRequest request) {
		profileFinder.findMyProfile(userId);
		WalkProfile target = profileFinder.findOtherProfile(userId, request.profileId());
		if (blockFinder.isBlockedEitherWay(userId, target.getUserId())) {
			throw new WalkChatBlockedException();
		}
		LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
		WalkConversation pair = WalkConversation.between(userId, target.getUserId(), now);
		conversations.insertIfAbsent(pair.getUserAId(), pair.getUserBId(), now);
		WalkConversation conversation = conversations.findByUserAIdAndUserBId(pair.getUserAId(), pair.getUserBId())
				.orElseThrow();
		return chatFinder.findConversation(userId, conversation.getId());
	}

	@Override
	@Transactional
	public WalkMessage send(Long userId, Long conversationId, WalkMessageRequest request) {
		WalkConversation conversation = chatFinder.findLockedConversation(userId, conversationId);
		Optional<WalkMessage> previous = messages.findByClientMessageId(request.clientMessageId());
		if (previous.isPresent()) {
			return verifySameMessage(previous.get(), userId, conversationId);
		}
		Long partnerId = conversation.partnerOf(userId);
		if (blockFinder.isBlockedEitherWay(userId, partnerId)) {
			throw new WalkChatBlockedException();
		}
		var command = new WalkMessageCommand(conversationId, userId, request.clientMessageId(), request.content());
		WalkMessage message = messages.save(WalkMessage.create(command));
		conversation.recordMessage(message.getCreatedAt().truncatedTo(ChronoUnit.MICROS));
		events.publishEvent(message.sentEvent(partnerId));
		return message;
	}

	@Override
	@Transactional
	public void read(Long userId, Long conversationId, WalkReadRequest request) {
		chatFinder.findParticipatingConversation(userId, conversationId);
		Long lastMessageId = request.lastMessageId();
		if (lastMessageId == 0) {
			return;
		}
		if (!messages.existsByIdAndConversationId(lastMessageId, conversationId)) {
			throw new WalkChatCursorInvalidException();
		}
		reads.upsert(conversationId, userId, lastMessageId);
	}

	private WalkMessage verifySameMessage(WalkMessage message, Long userId, Long conversationId) {
		if (!message.isSentBy(userId) || !message.getConversationId().equals(conversationId)) {
			throw new InvalidWalkMessageException();
		}
		return message;
	}
}
