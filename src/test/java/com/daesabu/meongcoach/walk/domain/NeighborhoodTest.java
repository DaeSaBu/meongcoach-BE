package com.daesabu.meongcoach.walk.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkProfileException;
import org.junit.jupiter.api.Test;

class NeighborhoodTest {

	@Test
	void 시도와_시군구가_같으면_같은_범위다() {
		var mangwon = new Neighborhood("서울특별시", "마포구", "망원동");

		assertThat(mangwon.isSameDistrict(new Neighborhood("서울특별시", "마포구", "합정동"))).isTrue();
		assertThat(mangwon.isSameDistrict(new Neighborhood("서울특별시", "송파구", "망원동"))).isFalse();
		assertThat(mangwon.isSameDistrict(new Neighborhood("경기도", "마포구", "망원동"))).isFalse();
	}

	@Test
	void 같은_범위에서_동까지_같으면_같은_동이다() {
		var mangwon = new Neighborhood("서울특별시", "마포구", "망원동");

		assertThat(mangwon.isSameDong(new Neighborhood(" 서울특별시", "마포구 ", "망원동"))).isTrue();
		assertThat(mangwon.isSameDong(new Neighborhood("서울특별시", "마포구", "합정동"))).isFalse();
		assertThat(mangwon.isSameDong(new Neighborhood("서울특별시", "송파구", "망원동"))).isFalse();
	}

	@Test
	void 이름이_비어_있으면_거절한다() {
		assertThatThrownBy(() -> new Neighborhood("서울특별시", " ", "망원동"))
				.isInstanceOf(InvalidWalkProfileException.class);
		assertThatThrownBy(() -> new Neighborhood(null, "마포구", "망원동"))
				.isInstanceOf(InvalidWalkProfileException.class);
	}
}
