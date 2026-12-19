package com.daesabu.meongcoach.walk.domain;

import static com.daesabu.meongcoach.walk.domain.WalkFixtures.HAPJEONG;
import static com.daesabu.meongcoach.walk.domain.WalkFixtures.JAMSIL;
import static com.daesabu.meongcoach.walk.domain.WalkFixtures.MANGWON;
import static com.daesabu.meongcoach.walk.domain.WalkFixtures.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.daesabu.meongcoach.walk.domain.exception.WalkNeighborhoodNotVerifiedException;
import org.junit.jupiter.api.Test;

class WalkNeighborhoodTest {

	@Test
	void 처음_인증하면_한_번_인증한_동네가_된다() {
		WalkNeighborhood neighborhood = WalkNeighborhood.verify(42L, MANGWON, NOW);

		assertThat(neighborhood.getUserId()).isEqualTo(42L);
		assertThat(neighborhood.getNeighborhood()).isEqualTo(MANGWON);
		assertThat(neighborhood.getVerifiedAt()).isEqualTo(NOW);
		assertThat(neighborhood.getVerifiedCount()).isEqualTo(1);
	}

	@Test
	void 같은_동에서_다시_인증하면_횟수를_늘리고_인증_시각을_바꾼다() {
		WalkNeighborhood neighborhood = WalkNeighborhood.verify(42L, MANGWON, NOW.minusDays(40));

		neighborhood.reverify(MANGWON, NOW);

		assertThat(neighborhood.getVerifiedCount()).isEqualTo(2);
		assertThat(neighborhood.getVerifiedAt()).isEqualTo(NOW);
	}

	@Test
	void 다른_동에서_인증하면_동네를_바꾸고_횟수를_1로_돌린다() {
		WalkNeighborhood neighborhood = WalkNeighborhood.verify(42L, MANGWON, NOW.minusDays(3));
		neighborhood.reverify(MANGWON, NOW.minusDays(2));

		neighborhood.reverify(HAPJEONG, NOW);

		assertThat(neighborhood.getNeighborhood()).isEqualTo(HAPJEONG);
		assertThat(neighborhood.getVerifiedCount()).isEqualTo(1);
		assertThat(neighborhood.getVerifiedAt()).isEqualTo(NOW);
	}

	@Test
	void 동_이름이_같아도_시군구가_다르면_다른_동네다() {
		WalkNeighborhood neighborhood = WalkNeighborhood.verify(42L, MANGWON, NOW.minusDays(1));

		neighborhood.reverify(new Neighborhood("서울특별시", "송파구", "망원동"), NOW);

		assertThat(neighborhood.getVerifiedCount()).isEqualTo(1);
		assertThat(neighborhood.getNeighborhood()).isNotEqualTo(JAMSIL);
	}

	@Test
	void 인증은_30일_동안_유효하다() {
		WalkNeighborhood neighborhood = WalkNeighborhood.verify(42L, MANGWON, NOW);

		assertThat(neighborhood.expiresAt()).isEqualTo(NOW.plusDays(30));
		assertThat(neighborhood.isExpired(NOW.plusDays(30).minusSeconds(1))).isFalse();
		assertThat(neighborhood.isExpired(NOW.plusDays(30))).isTrue();
	}

	@Test
	void 만료된_인증으로는_프로필을_만들_수_없다() {
		WalkNeighborhood neighborhood = WalkNeighborhood.verify(42L, MANGWON, NOW.minusDays(31));

		assertThatThrownBy(() -> neighborhood.requireVerified(NOW))
				.isInstanceOf(WalkNeighborhoodNotVerifiedException.class);
		assertThatCode(() -> WalkNeighborhood.verify(42L, MANGWON, NOW).requireVerified(NOW))
				.doesNotThrowAnyException();
	}
}
