package com.daesabu.meongcoach.walk.application.required;

import com.daesabu.meongcoach.walk.domain.WalkProfile;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * 산책 친구 프로필 저장 리포지토리. 그만둔 프로필은 조회하지 않는다.
 */
public interface WalkProfileRepository extends JpaRepository<WalkProfile, Long> {

	/**
	 * 회원의 프로필을 조회한다.
	 */
	Optional<WalkProfile> findByUserId(Long userId);

	/**
	 * 회원 ID 목록에 해당하는 프로필을 조회한다.
	 */
	List<WalkProfile> findByUserIdIn(Collection<Long> userIds);

	/**
	 * 같은 시도·시군구의 프로필을 조회한다.
	 */
	@Query("""
			select p from WalkProfile p
			where p.neighborhood.sido = :sido and p.neighborhood.sigungu = :sigungu
			""")
	List<WalkProfile> findByDistrict(String sido, String sigungu);

	/**
	 * 회원 ID를 키로 PostgreSQL 트랜잭션 advisory lock을 잡는다. 잡은 락은 현재 트랜잭션이 끝날 때 풀린다.
	 */
	@Query(value = "SELECT 1 FROM pg_advisory_xact_lock(:userId)", nativeQuery = true)
	void lockByUserId(Long userId);
}
