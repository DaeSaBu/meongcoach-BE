package com.daesabu.meongcoach.walk.domain;

import static com.daesabu.meongcoach.walk.domain.WalkFixtures.MANGWON;
import static com.daesabu.meongcoach.walk.domain.WalkFixtures.command;
import static com.daesabu.meongcoach.walk.domain.WalkFixtures.poodle;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkProfileException;
import com.daesabu.meongcoach.walk.domain.exception.WalkProfileNotEligibleException;
import java.util.Set;
import org.junit.jupiter.api.Test;

class WalkProfileTest {

	@Test
	void 조건을_모두_갖추면_선택된_강아지로_프로필을_만든다() {
		WalkProfile profile = WalkProfile.register(42L, poodle(7L, 42L), command(MANGWON));

		assertThat(profile.getUserId()).isEqualTo(42L);
		assertThat(profile.getDogId()).isEqualTo(7L);
		assertThat(profile.getNeighborhood()).isEqualTo(MANGWON);
		assertThat(profile.getSafetyAgreedAt()).isNotNull();
		assertThat(profile.getDeletedAt()).isNull();
	}

	@Test
	void 문_적이_있으면_만들_수_없다() {
		var command = new WalkProfileCommand("", MeetReaction.FRIENDLY, FightHistory.BITE, true, WalkWant.BOTH,
				false, Set.of(), MANGWON, true);

		assertThatThrownBy(() -> WalkProfile.register(42L, poodle(7L, 42L), command))
				.isInstanceOf(WalkProfileNotEligibleException.class);
	}

	@Test
	void 예방접종을_마치지_않았으면_만들_수_없다() {
		var command = new WalkProfileCommand("", MeetReaction.FRIENDLY, FightHistory.NONE, false, WalkWant.BOTH,
				false, Set.of(), MANGWON, true);

		assertThatThrownBy(() -> WalkProfile.register(42L, poodle(7L, 42L), command))
				.isInstanceOf(WalkProfileNotEligibleException.class);
	}

	@Test
	void 안전_약속에_동의하지_않으면_만들_수_없다() {
		var command = new WalkProfileCommand("", MeetReaction.FRIENDLY, FightHistory.SCUFFLE, true, WalkWant.BOTH,
				false, Set.of(), MANGWON, false);

		assertThatThrownBy(() -> WalkProfile.register(42L, poodle(7L, 42L), command))
				.isInstanceOf(WalkProfileNotEligibleException.class);
	}

	@Test
	void 맹견_견종이면_만들_수_없다() {
		WalkDog tosa = WalkFixtures.dog(7L, 42L, com.daesabu.meongcoach.dog.domain.shared.Breed.from("도사"), 3,
				"30", null);

		assertThatThrownBy(() -> WalkProfile.register(42L, tosa, command(MANGWON)))
				.isInstanceOf(WalkProfileNotEligibleException.class);
	}

	@Test
	void 수정할_때도_만들_수_없는_조건이면_거절한다() {
		WalkProfile profile = WalkProfile.register(42L, poodle(7L, 42L), command(MANGWON));
		var command = new WalkProfileCommand("", MeetReaction.FRIENDLY, FightHistory.BITE, true, WalkWant.BOTH,
				false, Set.of(), MANGWON, true);

		assertThatThrownBy(() -> profile.update(poodle(7L, 42L), command))
				.isInstanceOf(WalkProfileNotEligibleException.class);
	}

	@Test
	void 수정하면_강아지와_답변을_바꾸고_처음_동의한_시각은_유지한다() {
		WalkProfile profile = WalkProfile.register(42L, poodle(7L, 42L), command(MANGWON));
		var agreedAt = profile.getSafetyAgreedAt();
		var command = command(MeetReaction.NERVOUS, WalkWant.LEARN, false, Set.of(WalkTimeSlot.WEEKEND_MORNING),
				WalkFixtures.HAPJEONG);

		profile.update(poodle(8L, 42L), command);

		assertThat(profile.getDogId()).isEqualTo(8L);
		assertThat(profile.getMeetReaction()).isEqualTo(MeetReaction.NERVOUS);
		assertThat(profile.getWant()).isEqualTo(WalkWant.LEARN);
		assertThat(profile.getTimeSlots()).containsExactly(WalkTimeSlot.WEEKEND_MORNING);
		assertThat(profile.getNeighborhood()).isEqualTo(WalkFixtures.HAPJEONG);
		assertThat(profile.getSafetyAgreedAt()).isEqualTo(agreedAt);
	}

	@Test
	void 한_줄_소개는_비워도_되고_앞뒤_공백을_지운다() {
		var command = new WalkProfileCommand("  안녕하세요  ", MeetReaction.FRIENDLY, FightHistory.NONE, true,
				WalkWant.BOTH, false, null, MANGWON, true);

		WalkProfile profile = WalkProfile.register(42L, poodle(7L, 42L), command);

		assertThat(profile.getIntro()).isEqualTo("안녕하세요");
		assertThat(profile.getTimeSlots()).isEmpty();
	}

	@Test
	void 한_줄_소개가_60자를_넘으면_거절한다() {
		var command = new WalkProfileCommand("가".repeat(61), MeetReaction.FRIENDLY, FightHistory.NONE, true,
				WalkWant.BOTH, false, Set.of(), MANGWON, true);

		assertThatThrownBy(() -> WalkProfile.register(42L, poodle(7L, 42L), command))
				.isInstanceOf(InvalidWalkProfileException.class);
	}

	@Test
	void 그만두면_삭제_시각을_남긴다() {
		WalkProfile profile = WalkProfile.register(42L, poodle(7L, 42L), command(MANGWON));

		profile.delete();

		assertThat(profile.getDeletedAt()).isNotNull();
	}
}
