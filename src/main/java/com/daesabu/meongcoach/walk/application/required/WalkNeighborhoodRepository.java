package com.daesabu.meongcoach.walk.application.required;

import com.daesabu.meongcoach.walk.domain.WalkNeighborhood;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * 산책 동네 인증 저장 리포지토리.
 */
public interface WalkNeighborhoodRepository extends JpaRepository<WalkNeighborhood, Long> {

	/**
	 * 회원의 동네 인증을 조회한다.
	 */
	Optional<WalkNeighborhood> findByUserId(Long userId);

	/**
	 * 회원 ID 목록에 해당하는 동네 인증을 조회한다.
	 */
	List<WalkNeighborhood> findByUserIdIn(Collection<Long> userIds);

	/**
	 * 같은 시도, 시군구에서 인증한 동네 인증을 조회한다. 만료 여부는 보지 않는다.
	 */
	@Query("""
			select n from WalkNeighborhood n
			where n.neighborhood.sido = :sido and n.neighborhood.sigungu = :sigungu
			""")
	List<WalkNeighborhood> findByDistrict(String sido, String sigungu);
}
