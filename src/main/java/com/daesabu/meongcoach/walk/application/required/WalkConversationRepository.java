package com.daesabu.meongcoach.walk.application.required;

import com.daesabu.meongcoach.walk.domain.WalkConversation;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/**
 * 산책 대화 저장 리포지토리.
 */
public interface WalkConversationRepository extends JpaRepository<WalkConversation, Long> {

	/**
	 * 두 회원의 대화를 저장한다. 이미 있으면 아무것도 하지 않는다. userAId는 작은 회원 ID다.
	 */
	@Modifying
	@Query(value = """
			INSERT INTO walk_conversations (user_a_id, user_b_id, created_at, updated_at)
			VALUES (:userAId, :userBId, :now, :now)
			ON CONFLICT (user_a_id, user_b_id) DO NOTHING
			""", nativeQuery = true)
	void insertIfAbsent(Long userAId, Long userBId, LocalDateTime now);

	/**
	 * 두 회원의 대화를 조회한다.
	 */
	Optional<WalkConversation> findByUserAIdAndUserBId(Long userAId, Long userBId);

	/**
	 * 대화를 쓰기 잠금으로 조회한다.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select c from WalkConversation c where c.id = :id")
	Optional<WalkConversation> findLockedById(Long id);

	/**
	 * 회원이 참여하고 메시지가 하나 이상 있는 대화를 마지막 메시지 시각과 ID 내림차순으로 조회한다.
	 */
	@Query("""
			select c from WalkConversation c
			where (c.userAId = :userId or c.userBId = :userId)
			and exists (select 1 from WalkMessage m where m.conversationId = c.id)
			order by c.updatedAt desc, c.id desc
			""")
	List<WalkConversation> findMessagedByUserId(Long userId);
}
