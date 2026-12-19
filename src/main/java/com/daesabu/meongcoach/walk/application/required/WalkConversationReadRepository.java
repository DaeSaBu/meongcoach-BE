package com.daesabu.meongcoach.walk.application.required;

import com.daesabu.meongcoach.walk.domain.WalkConversationRead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/**
 * 산책 대화 참여자별 읽음 위치 저장 리포지토리.
 */
public interface WalkConversationReadRepository extends JpaRepository<WalkConversationRead, Long> {

	/**
	 * 읽음 위치를 저장한다. 이미 더 뒤의 위치가 있으면 그대로 둔다.
	 */
	@Modifying
	@Query(value = """
			INSERT INTO walk_conversation_reads (conversation_id, user_id, last_read_message_id)
			VALUES (:conversationId, :userId, :messageId)
			ON CONFLICT (conversation_id, user_id)
			DO UPDATE SET last_read_message_id = GREATEST(walk_conversation_reads.last_read_message_id,
				EXCLUDED.last_read_message_id)
			""", nativeQuery = true)
	void upsert(Long conversationId, Long userId, Long messageId);
}
