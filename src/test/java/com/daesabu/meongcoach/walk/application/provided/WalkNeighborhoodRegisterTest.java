package com.daesabu.meongcoach.walk.application.provided;

import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.HAPJEONG;
import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.MANGWON;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.daesabu.meongcoach.support.ApplicationTest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkNeighborhoodRequest;
import com.daesabu.meongcoach.walk.application.required.WalkNeighborhoodRepository;
import com.daesabu.meongcoach.walk.domain.WalkNeighborhood;
import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkProfileException;
import com.daesabu.meongcoach.walk.domain.exception.WalkNeighborhoodNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@ApplicationTest
class WalkNeighborhoodRegisterTest {

	private static final Long USER_ID = 42L;

	@Autowired
	private WalkNeighborhoodRegister register;

	@Autowired
	private WalkNeighborhoodFinder finder;

	@Autowired
	private WalkNeighborhoodRepository neighborhoods;

	@Test
	void 처음_인증하면_지금_시각으로_한_번_인증한다() {
		WalkNeighborhood result = register.verify(USER_ID, MANGWON);

		assertThat(result.getNeighborhood().dong()).isEqualTo("망원동");
		assertThat(result.getVerifiedCount()).isEqualTo(1);
		assertThat(result.getVerifiedAt()).isNotNull();
		assertThat(finder.findMyNeighborhood(USER_ID).getId()).isEqualTo(result.getId());
	}

	@Test
	void 같은_동에서_다시_인증하면_횟수가_늘고_다른_동이면_1로_돌아간다() {
		register.verify(USER_ID, MANGWON);

		assertThat(register.verify(USER_ID, MANGWON).getVerifiedCount()).isEqualTo(2);
		WalkNeighborhood moved = register.verify(USER_ID, HAPJEONG);

		assertThat(moved.getVerifiedCount()).isEqualTo(1);
		assertThat(moved.getNeighborhood().dong()).isEqualTo("합정동");
		assertThat(neighborhoods.findAll()).filteredOn(row -> row.getUserId().equals(USER_ID)).hasSize(1);
	}

	@Test
	void 동네_이름이_비어_있으면_거절한다() {
		assertThatThrownBy(() -> register.verify(USER_ID, new WalkNeighborhoodRequest("서울특별시", "마포구", " ")))
				.isInstanceOf(RuntimeException.class);
		assertThatThrownBy(() -> new WalkNeighborhoodRequest("서울특별시", "마포구", " ").toNeighborhood())
				.isInstanceOf(InvalidWalkProfileException.class);
	}

	@Test
	void 인증한_적이_없으면_찾을_수_없다() {
		assertThatThrownBy(() -> finder.findMyNeighborhood(USER_ID))
				.isInstanceOf(WalkNeighborhoodNotFoundException.class);
	}
}
