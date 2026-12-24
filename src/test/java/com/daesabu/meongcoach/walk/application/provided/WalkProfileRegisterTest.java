package com.daesabu.meongcoach.walk.application.provided;

import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.MANGWON;
import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.request;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.daesabu.meongcoach.dog.application.required.DogRepository;
import com.daesabu.meongcoach.dog.domain.Dog;
import com.daesabu.meongcoach.dog.domain.shared.Breed;
import com.daesabu.meongcoach.dog.domain.shared.RegisteredBreed;
import com.daesabu.meongcoach.support.ApplicationTest;
import com.daesabu.meongcoach.user.application.required.UserRepository;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileResult;
import com.daesabu.meongcoach.walk.application.required.WalkProfileRepository;
import com.daesabu.meongcoach.walk.domain.MeetReaction;
import com.daesabu.meongcoach.walk.domain.WalkTimeSlot;
import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkProfileException;
import com.daesabu.meongcoach.walk.domain.exception.WalkNeighborhoodNotVerifiedException;
import com.daesabu.meongcoach.walk.domain.exception.WalkProfileNotEligibleException;
import com.daesabu.meongcoach.walk.domain.exception.WalkProfileNotFoundException;
import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@ApplicationTest
class WalkProfileRegisterTest {

	@Autowired
	private WalkProfileRegister register;

	@Autowired
	private WalkProfileFinder finder;

	@Autowired
	private WalkNeighborhoodRegister neighborhoodRegister;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private WalkProfileRepository profiles;

	@Autowired
	private UserRepository users;

	@Autowired
	private DogRepository dogs;

	private WalkMembers members;

	@BeforeEach
	void setUp() {
		members = new WalkMembers(users, dogs, neighborhoodRegister, register);
	}

	@Test
	void 선택된_강아지로_프로필을_만든다() {
		Long userId = members.member("보리맘");
		Dog dog = members.selectedDog(userId, "보리");
		members.verify(userId, MANGWON);

		WalkProfileResult result = register.register(userId, request());

		assertThat(result.profile().getUserId()).isEqualTo(userId);
		assertThat(result.profile().getDogId()).isEqualTo(dog.getId());
		assertThat(result.profile().getTimeSlots()).containsExactly(WalkTimeSlot.WEEKDAY_EVENING);
		assertThat(result.dog().name()).isEqualTo("보리");
		assertThat(finder.findMyProfile(userId).profile().getId()).isEqualTo(result.profile().getId());
	}

	@Test
	void 이미_프로필이_있으면_새로_만들지_않고_수정한다() {
		Long userId = members.memberWithDog("보리맘");
		members.verify(userId, MANGWON);
		Long id = register.register(userId, request()).profile().getId();

		WalkProfileResult result = register.register(userId, request("NERVOUS", "LEARN", false));

		assertThat(result.profile().getId()).isEqualTo(id);
		assertThat(result.profile().getMeetReaction()).isEqualTo(MeetReaction.NERVOUS);
		assertThat(profiles.findAll()).filteredOn(profile -> profile.getUserId().equals(userId)).hasSize(1);
	}

	@Test
	void 선택된_강아지가_없으면_만들_수_없다() {
		Long userId = members.member("보리맘");
		members.verify(userId, MANGWON);

		assertThatThrownBy(() -> register.register(userId, request()))
				.isInstanceOf(WalkProfileNotEligibleException.class);
	}

	@Test
	void 문_적이_있으면_만들_수_없다() {
		Long userId = members.memberWithDog("보리맘");
		members.verify(userId, MANGWON);
		var request = new WalkProfileRequest("", "FRIENDLY", "BITE", true, "BOTH", false, List.of(), true);

		assertThatThrownBy(() -> register.register(userId, request))
				.isInstanceOf(WalkProfileNotEligibleException.class);
	}

	@Test
	void 예방접종을_하지_않았으면_만들_수_없다() {
		Long userId = members.memberWithDog("보리맘");
		members.verify(userId, MANGWON);
		var request = new WalkProfileRequest("", "FRIENDLY", "NONE", false, "BOTH", false, List.of(), true);

		assertThatThrownBy(() -> register.register(userId, request))
				.isInstanceOf(WalkProfileNotEligibleException.class);
	}

	@Test
	void 안전_약속에_동의하지_않으면_만들_수_없다() {
		Long userId = members.memberWithDog("보리맘");
		members.verify(userId, MANGWON);
		var request = new WalkProfileRequest("", "FRIENDLY", "NONE", true, "BOTH", false, List.of(), false);

		assertThatThrownBy(() -> register.register(userId, request))
				.isInstanceOf(WalkProfileNotEligibleException.class);
	}

	@Test
	void 선택된_강아지가_맹견이면_만들_수_없다() {
		Long userId = members.member("로트맘");
		members.selectedDog(userId, "로트", Breed.of(RegisteredBreed.ROTTWEILER), "40", "");
		members.verify(userId, MANGWON);

		assertThatThrownBy(() -> register.register(userId, request()))
				.isInstanceOf(WalkProfileNotEligibleException.class);
	}

	@Test
	void 직접_입력한_견종이_맹견_잡종이면_만들_수_없다() {
		Long userId = members.member("핏불맘");
		members.selectedDog(userId, "핏", Breed.from("아메리칸 핏불테리어 믹스"), "25", "");
		members.verify(userId, MANGWON);

		assertThatThrownBy(() -> register.register(userId, request()))
				.isInstanceOf(WalkProfileNotEligibleException.class);
	}

	@Test
	void 없는_선택지를_보내면_거절한다() {
		Long userId = members.memberWithDog("보리맘");
		members.verify(userId, MANGWON);
		var request = new WalkProfileRequest("", "ANGRY", "NONE", true, "BOTH", false, List.of(), true);

		assertThatThrownBy(() -> register.register(userId, request))
				.isInstanceOf(InvalidWalkProfileException.class);
	}

	@Test
	void 그만두면_내_프로필을_찾을_수_없고_다시_만들_수_있다() {
		Long userId = members.memberWithDog("보리맘");
		members.verify(userId, MANGWON);
		Long first = register.register(userId, request()).profile().getId();

		register.delete(userId);

		assertThatThrownBy(() -> finder.findMyProfile(userId)).isInstanceOf(WalkProfileNotFoundException.class);
		Long second = register.register(userId, request()).profile().getId();
		assertThat(second).isNotEqualTo(first);
	}

	@Test
	void 프로필이_없을_때_그만두어도_아무_일도_하지_않는다() {
		Long userId = members.memberWithDog("보리맘");
		members.verify(userId, MANGWON);

		register.delete(userId);

		assertThatThrownBy(() -> finder.findMyProfile(userId)).isInstanceOf(WalkProfileNotFoundException.class);
	}

	@Test
	void 동네_인증이_없으면_만들_수_없다() {
		Long userId = members.memberWithDog("미인증");

		assertThatThrownBy(() -> register.register(userId, request()))
				.isInstanceOf(WalkNeighborhoodNotVerifiedException.class);
	}

	@Test
	void 동네_인증이_만료됐으면_만들_수_없다() {
		Long userId = members.memberWithDog("만료");
		members.verify(userId, MANGWON);
		entityManager.flush();
		jdbc.update("UPDATE walk_neighborhoods SET verified_at = verified_at - INTERVAL '30 days' WHERE user_id = ?",
				userId);
		entityManager.clear();

		assertThatThrownBy(() -> register.register(userId, request()))
				.isInstanceOf(WalkNeighborhoodNotVerifiedException.class);
	}
}
