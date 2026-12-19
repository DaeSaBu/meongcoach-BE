package com.daesabu.meongcoach.walk.application;

import com.daesabu.meongcoach.user.application.provided.UserFinder;
import com.daesabu.meongcoach.user.application.provided.UserProfileSummaryResult;
import com.daesabu.meongcoach.walk.application.provided.WalkChatFinder;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkPartnerResult;
import com.daesabu.meongcoach.walk.application.required.WalkConversationRepository;
import com.daesabu.meongcoach.walk.application.required.WalkMessageRepository;
import com.daesabu.meongcoach.walk.application.required.WalkNeighborhoodRepository;
import com.daesabu.meongcoach.walk.application.required.WalkProfileRepository;
import com.daesabu.meongcoach.walk.application.required.WalkUnreadCount;
import com.daesabu.meongcoach.walk.domain.WalkConversation;
import com.daesabu.meongcoach.walk.domain.WalkDog;
import com.daesabu.meongcoach.walk.domain.WalkMessage;
import com.daesabu.meongcoach.walk.domain.WalkNeighborhood;
import com.daesabu.meongcoach.walk.domain.WalkProfile;
import com.daesabu.meongcoach.walk.domain.exception.WalkChatAccessDeniedException;
import com.daesabu.meongcoach.walk.domain.exception.WalkChatCursorInvalidException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WalkChatQueryService implements WalkChatFinder {

	private static final int PAGE_SIZE = 50;

	private final WalkConversationRepository conversations;
	private final WalkMessageRepository messages;
	private final WalkProfileRepository profiles;
	private final WalkDogReader dogs;
	private final WalkNeighborhoodRepository neighborhoods;
	private final UserFinder userFinder;

	@Override
	public List<WalkConversationResult> findConversations(Long userId) {
		List<WalkConversation> found = conversations.findMessagedByUserId(userId);
		return toResults(userId, found);
	}

	@Override
	public WalkConversationResult findConversation(Long userId, Long conversationId) {
		WalkConversation conversation = findParticipatingConversation(userId, conversationId);
		return toResults(userId, List.of(conversation)).getFirst();
	}

	@Override
	public WalkConversation findParticipatingConversation(Long userId, Long conversationId) {
		WalkConversation conversation = conversations.findById(conversationId)
				.orElseThrow(WalkChatAccessDeniedException::new);
		verifyParticipant(conversation, userId);
		return conversation;
	}

	@Override
	@Transactional
	public WalkConversation findLockedConversation(Long userId, Long conversationId) {
		WalkConversation conversation = conversations.findLockedById(conversationId)
				.orElseThrow(WalkChatAccessDeniedException::new);
		verifyParticipant(conversation, userId);
		return conversation;
	}

	@Override
	public List<WalkMessage> latestMessages(Long userId, Long conversationId) {
		findParticipatingConversation(userId, conversationId);
		return messages.findByConversationIdOrderByIdDesc(conversationId, PageRequest.of(0, PAGE_SIZE)).reversed();
	}

	@Override
	public List<WalkMessage> newMessages(Long userId, Long conversationId, long after) {
		if (after < 0) {
			throw new WalkChatCursorInvalidException();
		}
		findParticipatingConversation(userId, conversationId);
		return messages.findByConversationIdAndIdGreaterThanOrderByIdAsc(conversationId, after,
				PageRequest.of(0, PAGE_SIZE));
	}

	@Override
	public List<WalkMessage> previousMessages(Long userId, Long conversationId, long before) {
		if (before <= 0) {
			throw new WalkChatCursorInvalidException();
		}
		findParticipatingConversation(userId, conversationId);
		return messages.findByConversationIdAndIdLessThanOrderByIdDesc(conversationId, before,
				PageRequest.of(0, PAGE_SIZE)).reversed();
	}

	@Override
	public long countUnreadConversations(Long userId) {
		return messages.countUnreadConversations(userId);
	}

	private void verifyParticipant(WalkConversation conversation, Long userId) {
		if (!conversation.isParticipant(userId)) {
			throw new WalkChatAccessDeniedException();
		}
	}

	private List<WalkConversationResult> toResults(Long userId, List<WalkConversation> found) {
		if (found.isEmpty()) {
			return List.of();
		}
		List<Long> conversationIds = found.stream().map(WalkConversation::getId).toList();
		List<Long> partnerIds = found.stream().map(conversation -> conversation.partnerOf(userId)).toList();
		Map<Long, String> nicknames = userFinder.findProfileSummaries(partnerIds).profiles().stream()
				.collect(Collectors.toMap(UserProfileSummaryResult::userId, UserProfileSummaryResult::nickname));
		Map<Long, WalkProfile> partnerProfiles = profiles.findByUserIdIn(partnerIds).stream()
				.collect(Collectors.toMap(WalkProfile::getUserId, Function.identity()));
		Map<Long, String> partnerDongs = neighborhoods.findByUserIdIn(partnerIds).stream()
				.collect(Collectors.toMap(WalkNeighborhood::getUserId,
						neighborhood -> neighborhood.getNeighborhood().dong()));
		List<Long> dogIds = partnerProfiles.values().stream().map(WalkProfile::getDogId).toList();
		Map<Long, WalkDog> partnerDogs = dogs.findByIds(dogIds);
		Map<Long, WalkMessage> lastMessages = messages.findLatestByConversationIds(conversationIds).stream()
				.collect(Collectors.toMap(WalkMessage::getConversationId, Function.identity()));
		Map<Long, Long> unreadCounts = messages.countUnreadByConversationIds(userId, conversationIds).stream()
				.collect(Collectors.toMap(WalkUnreadCount::getConversationId, WalkUnreadCount::getUnreadCount));
		return found.stream()
				.map(conversation -> {
					Long partnerId = conversation.partnerOf(userId);
					WalkPartnerResult partner = partner(partnerId, nicknames.get(partnerId),
							partnerProfiles.get(partnerId), partnerDogs, partnerDongs.get(partnerId));
					return new WalkConversationResult(conversation, partner, lastMessages.get(conversation.getId()),
							unreadCounts.getOrDefault(conversation.getId(), 0L));
				})
				.toList();
	}

	private WalkPartnerResult partner(Long partnerId, String nickname, WalkProfile profile,
			Map<Long, WalkDog> partnerDogs, String dong) {
		if (profile == null) {
			return new WalkPartnerResult(partnerId, nickname, null, null, null, null);
		}
		WalkDog dog = partnerDogs.get(profile.getDogId());
		if (dog == null) {
			return new WalkPartnerResult(partnerId, nickname, profile.getId(), null, null, dong);
		}
		return new WalkPartnerResult(partnerId, nickname, profile.getId(), dog.name(), dog.profileImageUrl(), dong);
	}
}
