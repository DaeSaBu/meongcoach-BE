package com.daesabu.meongcoach.walk.application.required;

import com.daesabu.meongcoach.walk.domain.WalkLike;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/**
 * 산책 친구 관심 저장 리포지토리.
 */
public interface WalkLikeRepository extends JpaRepository<WalkLike, Long> {

	/**
	 * 관심을 저장한다. 이미 있으면 아무것도 하지 않는다.
	 */
	@Modifying
	@Query(value = """
			INSERT INTO walk_likes (user_id, profile_id, created_at)
			VALUES (:userId, :profileId, :now)
			ON CONFLICT (user_id, profile_id) DO NOTHING
			""", nativeQuery = true)
	void insertIfAbsent(Long userId, Long profileId, LocalDateTime now);

	/**
	 * 관심을 지운다. 없으면 아무것도 하지 않는다.
	 */
	@Modifying
	@Query("delete from WalkLike l where l.userId = :userId and l.profileId = :profileId")
	void deleteByUserIdAndProfileId(Long userId, Long profileId);

	/**
	 * 회원이 관심을 표시한 프로필 ID를 반환한다.
	 */
	@Query("select l.profileId from WalkLike l where l.userId = :userId")
	Set<Long> findLikedProfileIds(Long userId);

	/**
	 * 프로필별 관심 수를 반환한다. 관심이 없는 프로필은 결과에서 빠진다.
	 */
	@Query("""
			select l.profileId as profileId, count(l) as likeCount
			from WalkLike l
			where l.profileId in :profileIds
			group by l.profileId
			""")
	List<WalkLikeCount> countByProfileIds(Collection<Long> profileIds);
}
