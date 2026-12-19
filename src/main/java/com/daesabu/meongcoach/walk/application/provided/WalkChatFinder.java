package com.daesabu.meongcoach.walk.application.provided;

import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationResult;
import com.daesabu.meongcoach.walk.domain.WalkConversation;
import com.daesabu.meongcoach.walk.domain.WalkMessage;
import java.util.List;

/**
 * 산책 채팅 조회 능력. 대화 참여자가 아니면 상담원을 포함해 {@code WalkChatAccessDeniedException}을 던진다.
 */
public interface WalkChatFinder {

	/**
	 * 메시지가 있는 회원의 대화를 마지막 메시지 시각 내림차순으로 상대 정보, 마지막 메시지, 안 읽은 메시지 수와 함께 반환한다.
	 */
	List<WalkConversationResult> findConversations(Long userId);

	/**
	 * 참여 중인 대화 하나를 상대 정보, 마지막 메시지, 안 읽은 메시지 수와 함께 반환한다.
	 */
	WalkConversationResult findConversation(Long userId, Long conversationId);

	/**
	 * 대화의 최신 메시지 50개를 오래된 것부터 반환한다.
	 */
	List<WalkMessage> latestMessages(Long userId, Long conversationId);

	/**
	 * 커서 뒤의 메시지를 오래된 것부터 최대 50개 반환한다. 커서가 음수면 {@code WalkChatCursorInvalidException}을 던진다.
	 */
	List<WalkMessage> newMessages(Long userId, Long conversationId, long after);

	/**
	 * 커서 앞의 메시지 50개를 오래된 것부터 반환한다. 커서가 양수가 아니면 {@code WalkChatCursorInvalidException}을 던진다.
	 */
	List<WalkMessage> previousMessages(Long userId, Long conversationId, long before);

	/**
	 * 상대가 보낸 메시지 중 읽지 않은 것이 있는 대화의 수를 반환한다.
	 */
	long countUnreadConversations(Long userId);

	/**
	 * 회원이 참여한 대화를 반환한다.
	 */
	WalkConversation findParticipatingConversation(Long userId, Long conversationId);

	/**
	 * 회원이 참여한 대화를 쓰기 잠금으로 반환한다.
	 */
	WalkConversation findLockedConversation(Long userId, Long conversationId);
}
