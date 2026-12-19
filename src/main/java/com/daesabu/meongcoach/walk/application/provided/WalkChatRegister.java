package com.daesabu.meongcoach.walk.application.provided;

import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationOpenRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkMessageRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkReadRequest;
import com.daesabu.meongcoach.walk.domain.WalkMessage;
import jakarta.validation.Valid;

/**
 * 산책 채팅 변경 능력.
 */
public interface WalkChatRegister {

	/**
	 * 산책 친구 프로필의 회원과 대화를 열고, 이미 있으면 그 대화를 반환한다. 회원의 프로필이 없으면 {@code WalkProfileNotFoundException},
	 * 상대 프로필이 없거나 본인이면 {@code WalkFriendNotFoundException}, 어느 쪽이든 차단 관계면 {@code WalkChatBlockedException}을 던진다.
	 */
	WalkConversationResult open(Long userId, @Valid WalkConversationOpenRequest request);

	/**
	 * 대화에 메시지를 저장하고 커밋 뒤 상대에게 푸시를 보낸다. 같은 clientMessageId면 저장하지 않고 기존 메시지를 반환한다.
	 * 참여자가 아니면 {@code WalkChatAccessDeniedException}, 차단 관계면 {@code WalkChatBlockedException},
	 * 본문이 비었거나 1000자를 넘으면 {@code InvalidWalkMessageException}을 던진다.
	 */
	WalkMessage send(Long userId, Long conversationId, @Valid WalkMessageRequest request);

	/**
	 * 대화의 메시지까지 읽었다고 기록한다. 이미 더 뒤까지 읽었으면 바꾸지 않는다. 0이면 아무것도 하지 않는다.
	 * 참여자가 아니면 {@code WalkChatAccessDeniedException}, 대화에 없는 메시지면 {@code WalkChatCursorInvalidException}을 던진다.
	 */
	void read(Long userId, Long conversationId, @Valid WalkReadRequest request);
}
