package com.daesabu.meongcoach.walk.application.provided;

import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.HAPJEONG;
import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.JAMSIL;
import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.MANGWON;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.daesabu.meongcoach.community.application.required.UserBlockRepository;
import com.daesabu.meongcoach.community.domain.UserBlock;
import com.daesabu.meongcoach.dog.application.required.DogRepository;
import com.daesabu.meongcoach.support.ApplicationTest;
import com.daesabu.meongcoach.user.application.required.UserRepository;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendDetailResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendPageResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendResult;
import com.daesabu.meongcoach.walk.domain.FriendType;
import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkFriendFilterException;
import com.daesabu.meongcoach.walk.domain.exception.WalkFriendNotFoundException;
import com.daesabu.meongcoach.walk.domain.exception.WalkProfileNotFoundException;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@ApplicationTest
class WalkFriendFinderTest {

	@Autowired
	private WalkFriendFinder finder;

	@Autowired
	private WalkProfileRegister profileRegister;

	@Autowired
	private WalkNeighborhoodRegister neighborhoodRegister;

	@Autowired
	private WalkFriendRegister friendRegister;

	@Autowired
	private UserBlockRepository blocks;

	@Autowired
	private UserRepository users;

	@Autowired
	private DogRepository dogs;

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private JdbcTemplate jdbc;

	private WalkMembers members;

	private Long me;

	@BeforeEach
	void setUp() {
		members = new WalkMembers(users, dogs, neighborhoodRegister, profileRegister);
		me = members.memberWithDog("나");
		members.profile(me, MANGWON);
	}

	private Long profileOf(String nickname, com.daesabu.meongcoach.walk.application.provided.dto.WalkNeighborhoodRequest neighborhood) {
		Long userId = members.memberWithDog(nickname);
		return members.profile(userId, neighborhood).profile().getId();
	}

	@Test
	void 같은_시군구의_친구만_같은_동을_먼저_보여_준다() {
		Long near = profileOf("합정", HAPJEONG);
		Long same = profileOf("망원", MANGWON);
		profileOf("잠실", JAMSIL);

		WalkFriendPageResult result = finder.findFriends(me, "ALL", 0, 20);

		assertThat(result.items()).extracting(item -> item.match().friend().profile().getId())
				.containsExactly(same, near);
		assertThat(result.items().getFirst().ownerNickname()).isEqualTo("망원");
		assertThat(result.items().getFirst().match().sameDong()).isTrue();
		assertThat(result.hasNext()).isFalse();
	}

	@Test
	void 내가_차단했거나_나를_차단한_회원은_목록과_상세에서_뺀다() {
		Long blockedByMe = profileOf("차단당함", MANGWON);
		Long blockingMe = profileOf("나를차단", MANGWON);
		Long visible = profileOf("보임", MANGWON);
		blocks.save(UserBlock.register(me, ownerOf(blockedByMe)));
		blocks.save(UserBlock.register(ownerOf(blockingMe), me));

		WalkFriendPageResult result = finder.findFriends(me, "ALL", 0, 20);

		assertThat(result.items()).extracting(item -> item.match().friend().profile().getId())
				.containsExactly(visible);
		assertThatThrownBy(() -> finder.findFriend(me, blockedByMe)).isInstanceOf(WalkFriendNotFoundException.class);
		assertThatThrownBy(() -> finder.findFriend(me, blockingMe)).isInstanceOf(WalkFriendNotFoundException.class);
	}

	@Test
	void 내_프로필이_없으면_친구를_찾을_수_없다() {
		Long stranger = members.memberWithDog("프로필없음");

		assertThatThrownBy(() -> finder.findFriends(stranger, "ALL", 0, 20))
				.isInstanceOf(WalkProfileNotFoundException.class);
	}

	@Test
	void 탈퇴한_회원의_프로필은_보여_주지_않는다() {
		Long withdrawn = profileOf("탈퇴", MANGWON);
		users.findById(ownerOf(withdrawn)).orElseThrow().withdraw();

		assertThat(finder.findFriends(me, "ALL", 0, 20).items()).isEmpty();
		assertThatThrownBy(() -> finder.findFriend(me, withdrawn)).isInstanceOf(WalkFriendNotFoundException.class);
	}

	@Test
	void 산책_선배와_같이_연습할_친구를_필터로_나눈다() {
		Long mentorUser = members.memberWithDog("선배");
		Long mentor = members.profile(mentorUser, "FRIENDLY", "BOTH", true, MANGWON)
				.profile().getId();
		Long peer = profileOf("친구", MANGWON);

		assertThat(finder.findFriends(me, "LEARN", 0, 20).items())
				.extracting(item -> item.match().friend().profile().getId()).containsExactly(mentor);
		assertThat(finder.findFriends(me, "PRACTICE", 0, 20).items())
				.extracting(item -> item.match().friend().profile().getId()).containsExactly(peer);
		assertThat(finder.findFriend(me, mentor).friend().match().type()).isEqualTo(FriendType.MENTOR);
	}

	@Test
	void 관심_표시와_관심_수를_함께_보여_주고_관심_필터로_모은다() {
		Long liked = profileOf("관심", MANGWON);
		profileOf("무관심", MANGWON);
		Long other = members.memberWithDog("다른사람");
		members.profile(other, HAPJEONG);
		friendRegister.like(me, liked);
		friendRegister.like(other, liked);

		WalkFriendPageResult result = finder.findFriends(me, "LIKED", 0, 20);

		assertThat(result.items()).hasSize(1);
		WalkFriendResult item = result.items().getFirst();
		assertThat(item.match().friend().profile().getId()).isEqualTo(liked);
		assertThat(item.match().liked()).isTrue();
		assertThat(item.likeCount()).isEqualTo(2);
	}

	@Test
	void 페이지_크기보다_많으면_다음_페이지가_있다() {
		profileOf("하나", MANGWON);
		profileOf("둘", MANGWON);
		profileOf("셋", MANGWON);

		WalkFriendPageResult first = finder.findFriends(me, "ALL", 0, 2);
		WalkFriendPageResult second = finder.findFriends(me, "ALL", 1, 2);

		assertThat(first.items()).hasSize(2);
		assertThat(first.hasNext()).isTrue();
		assertThat(second.items()).hasSize(1);
		assertThat(second.hasNext()).isFalse();
	}

	@Test
	void 없는_필터는_거절한다() {
		assertThatThrownBy(() -> finder.findFriends(me, "NEARBY", 0, 20))
				.isInstanceOf(InvalidWalkFriendFilterException.class);
	}

	@Test
	void 친구_상세에_소개와_보호자_가입_시각을_담는다() {
		Long friend = profileOf("망원", MANGWON);
		entityManager.flush();
		entityManager.clear();

		WalkFriendDetailResult result = finder.findFriend(me, friend);

		assertThat(result.friend().match().friend().profile().getIntro()).isEqualTo("같이 걸어요");
		assertThat(result.ownerJoinedAt()).isNotNull();
		assertThat(result.friend().match().friend().dog().name()).isEqualTo("망원네 강아지");
	}

	@Test
	void 범위_밖이거나_그만둔_프로필이거나_내_프로필이면_상세를_찾을_수_없다() {
		Long far = profileOf("잠실", JAMSIL);
		Long quitter = members.memberWithDog("그만둠");
		Long quit = members.profile(quitter, MANGWON).profile().getId();
		profileRegister.delete(quitter);
		Long mine = members.profile(me, MANGWON).profile().getId();

		assertThatThrownBy(() -> finder.findFriend(me, far)).isInstanceOf(WalkFriendNotFoundException.class);
		assertThatThrownBy(() -> finder.findFriend(me, quit)).isInstanceOf(WalkFriendNotFoundException.class);
		assertThatThrownBy(() -> finder.findFriend(me, mine)).isInstanceOf(WalkFriendNotFoundException.class);
		assertThatThrownBy(() -> finder.findFriend(me, -1L)).isInstanceOf(WalkFriendNotFoundException.class);
	}

	private Long ownerOf(Long profileId) {
		return entityManager.find(com.daesabu.meongcoach.walk.domain.WalkProfile.class, profileId).getUserId();
	}

	@Test
	void 동네_인증이_만료된_친구는_추천_목록에서만_빼고_상세는_보여_준다() {
		Long expired = profileOf("만료", MANGWON);
		Long verified = profileOf("인증", MANGWON);
		expire(ownerOf(expired));

		assertThat(finder.findFriends(me, "ALL", 0, 20).items())
				.extracting(item -> item.match().friend().profile().getId()).containsExactly(verified);
		assertThat(finder.findFriend(me, expired).friend().match().friend().profile().getId()).isEqualTo(expired);
	}

	@Test
	void 내_동네_인증이_만료돼도_친구를_찾을_수_있다() {
		Long friend = profileOf("친구", MANGWON);
		expire(me);

		assertThat(finder.findFriends(me, "ALL", 0, 20).items())
				.extracting(item -> item.match().friend().profile().getId()).containsExactly(friend);
	}

	@Test
	void 친구_상세에_동네_인증_횟수를_담는다() {
		Long userId = members.memberWithDog("세번");
		members.verify(userId, MANGWON);
		members.verify(userId, MANGWON);
		Long friend = members.profile(userId, MANGWON).profile().getId();

		WalkFriendDetailResult result = finder.findFriend(me, friend);

		assertThat(result.friend().match().friend().neighborhood().getVerifiedCount()).isEqualTo(3);
	}

	private void expire(Long userId) {
		entityManager.flush();
		jdbc.update("UPDATE walk_neighborhoods SET verified_at = verified_at - INTERVAL '31 days' WHERE user_id = ?",
				userId);
		entityManager.clear();
	}
}
