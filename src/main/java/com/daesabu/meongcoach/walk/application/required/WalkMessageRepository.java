package com.daesabu.meongcoach.walk.application.required;

import com.daesabu.meongcoach.walk.domain.WalkMessage;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * 산책 메시지 저장 리포지토리.
 */
public interface WalkMessageRepository extends JpaRepository<WalkMessage, Long> {

	Optional<WalkMessage> findByClientMessageId(UUID clientMessageId);

	boolean existsByIdAndConversationId(Long id, Long conversationId);

	List<WalkMessage> findByConversationIdOrderByIdDesc(Long conversationId, Pageable pageable);

	List<WalkMessage> findByConversationIdAndIdGreaterThanOrderByIdAsc(Long conversationId, long after,
			Pageable pageable);

	List<WalkMessage> findByConversationIdAndIdLessThanOrderByIdDesc(Long conversationId, long before,
			Pageable pageable);

	/**
	 * 대화마다 가장 최근 메시지를 반환한다.
	 */
	@Query("""
			select m from WalkMessage m
			where m.id in (
				select max(latest.id) from WalkMessage latest
				where latest.conversationId in :conversationIds
				group by latest.conversationId
			)
			""")
	List<WalkMessage> findLatestByConversationIds(Collection<Long> conversationIds);

	/**
	 * 대화마다 상대가 보낸 메시지 중 회원이 읽은 위치 뒤의 메시지 수를 반환한다. 없는 대화는 결과에서 빠진다.
	 */
	@Query("""
			select m.conversationId as conversationId, count(m) as unreadCount
			from WalkMessage m
			where m.conversationId in :conversationIds and m.senderId <> :userId
			and m.id > coalesce((
				select r.lastReadMessageId from WalkConversationRead r
				where r.conversationId = m.conversationId and r.userId = :userId
			), 0)
			group by m.conversationId
			""")
	List<WalkUnreadCount> countUnreadByConversationIds(Long userId, Collection<Long> conversationIds);

	/**
	 * 회원이 참여한 대화 중 상대가 보낸 메시지를 읽지 않은 대화의 수를 반환한다.
	 */
	@Query("""
			select count(distinct m.conversationId)
			from WalkMessage m, WalkConversation c
			where c.id = m.conversationId and (c.userAId = :userId or c.userBId = :userId)
			and m.senderId <> :userId
			and m.id > coalesce((
				select r.lastReadMessageId from WalkConversationRead r
				where r.conversationId = m.conversationId and r.userId = :userId
			), 0)
			""")
	long countUnreadConversations(Long userId);
}
