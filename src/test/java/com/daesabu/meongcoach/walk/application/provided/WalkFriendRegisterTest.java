package com.daesabu.meongcoach.walk.application.provided;

import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.MANGWON;
import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.request;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.daesabu.meongcoach.community.application.required.UserBlockRepository;
import com.daesabu.meongcoach.community.domain.UserBlock;
import com.daesabu.meongcoach.dog.application.required.DogRepository;
import com.daesabu.meongcoach.report.application.provided.dto.ReportRegisterRequest;
import com.daesabu.meongcoach.report.application.required.ReportRepository;
import com.daesabu.meongcoach.report.domain.shared.ReportTargetType;
import com.daesabu.meongcoach.support.ApplicationTest;
import com.daesabu.meongcoach.user.application.required.UserRepository;
import com.daesabu.meongcoach.walk.application.required.WalkLikeRepository;
import com.daesabu.meongcoach.walk.domain.exception.WalkFriendNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@ApplicationTest
class WalkFriendRegisterTest {

	@Autowired
	private WalkFriendRegister register;

	@Autowired
	private WalkProfileRegister profileRegister;

	@Autowired
	private WalkLikeRepository likes;

	@Autowired
	private ReportRepository reports;

	@Autowired
	private UserBlockRepository blocks;

	@Autowired
	private UserRepository users;

	@Autowired
	private DogRepository dogs;

	private Long me;

	private Long friendUser;

	private Long friend;

	@BeforeEach
	void setUp() {
		WalkMembers members = new WalkMembers(users, dogs);
		me = members.memberWithDog("나");
		profileRegister.register(me, request(MANGWON));
		friendUser = members.memberWithDog("친구");
		friend = profileRegister.register(friendUser, request(MANGWON)).profile().getId();
	}

	@Test
	void 관심은_여러_번_눌러도_한_번만_남는다() {
		register.like(me, friend);
		register.like(me, friend);

		assertThat(likes.findLikedProfileIds(me)).containsExactly(friend);
	}

	@Test
	void 관심_해제는_여러_번_해도_된다() {
		register.like(me, friend);

		register.unlike(me, friend);
		register.unlike(me, friend);

		assertThat(likes.findLikedProfileIds(me)).isEmpty();
	}

	@Test
	void 볼_수_없는_친구에게는_관심을_줄_수_없다() {
		blocks.save(UserBlock.register(friendUser, me));

		assertThatThrownBy(() -> register.like(me, friend)).isInstanceOf(WalkFriendNotFoundException.class);
	}

	@Test
	void 친구_프로필을_신고하면_산책_프로필_대상으로_저장한다() {
		register.report(me, friend, new ReportRegisterRequest("SPAM", "광고만 해요"));

		assertThat(reports.findAll()).anySatisfy(report -> {
			assertThat(report.getReporterId()).isEqualTo(me);
			assertThat(report.getTargetType()).isEqualTo(ReportTargetType.WALK_PROFILE);
			assertThat(report.getTargetId()).isEqualTo(friend);
		});
	}

	@Test
	void 내_프로필은_신고할_수_없다() {
		Long mine = profileRegister.register(me, request(MANGWON)).profile().getId();

		assertThatThrownBy(() -> register.report(me, mine, new ReportRegisterRequest("SPAM", null)))
				.isInstanceOf(WalkFriendNotFoundException.class);
	}
}
