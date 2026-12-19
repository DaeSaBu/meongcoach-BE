package com.daesabu.meongcoach.walk.application.provided;

import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.MANGWON;
import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.request;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.daesabu.meongcoach.community.application.required.UserBlockRepository;
import com.daesabu.meongcoach.community.domain.UserBlock;
import com.daesabu.meongcoach.dog.application.required.DogRepository;
import com.daesabu.meongcoach.support.ApplicationTest;
import com.daesabu.meongcoach.user.application.required.UserRepository;
import com.daesabu.meongcoach.user.domain.User;
import com.daesabu.meongcoach.user.domain.UserRole;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationOpenRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkMessageRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkReadRequest;
import com.daesabu.meongcoach.walk.domain.WalkMessage;
import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkMessageException;
import com.daesabu.meongcoach.walk.domain.exception.WalkChatAccessDeniedException;
import com.daesabu.meongcoach.walk.domain.exception.WalkChatBlockedException;
import com.daesabu.meongcoach.walk.domain.exception.WalkChatCursorInvalidException;
import com.daesabu.meongcoach.walk.domain.exception.WalkFriendNotFoundException;
import com.daesabu.meongcoach.walk.domain.exception.WalkProfileNotFoundException;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.util.ReflectionTestUtils;

@ApplicationTest
class WalkChatRegisterTest {

	@Autowired
	private WalkChatRegister register;

	@Autowired
	private WalkChatFinder finder;

	@Autowired
	private WalkProfileRegister profileRegister;

	@Autowired
	private UserBlockRepository blocks;

	@Autowired
	private UserRepository users;

	@Autowired
	private DogRepository dogs;

	private WalkMembers members;

	private Long me;

	private Long partner;

	private Long partnerProfile;

	@BeforeEach
	void setUp() {
		members = new WalkMembers(users, dogs);
		me = members.memberWithDog("나");
		profileRegister.register(me, request(MANGWON));
		partner = members.memberWithDog("친구");
		partnerProfile = profileRegister.register(partner, request(MANGWON)).profile().getId();
	}

	private Long open() {
		return register.open(me, new WalkConversationOpenRequest(partnerProfile)).conversation().getId();
	}

	@Test
	void 친구_프로필로_대화를_열고_다시_열면_같은_대화를_돌려준다() {
		WalkConversationResult first = register.open(me, new WalkConversationOpenRequest(partnerProfile));
		WalkConversationResult second = register.open(me, new WalkConversationOpenRequest(partnerProfile));

		assertThat(second.conversation().getId()).isEqualTo(first.conversation().getId());
		assertThat(first.partner().userId()).isEqualTo(partner);
		assertThat(first.partner().nickname()).isEqualTo("친구");
		assertThat(first.partner().profileId()).isEqualTo(partnerProfile);
		assertThat(first.lastMessage()).isNull();
		assertThat(first.unreadCount()).isZero();
	}

	@Test
	void 상대가_먼저_열어도_같은_대화다() {
		Long mine = open();
		Long myProfile = profileRegister.register(me, request(MANGWON)).profile().getId();

		Long theirs = register.open(partner, new WalkConversationOpenRequest(myProfile)).conversation().getId();

		assertThat(theirs).isEqualTo(mine);
	}

	@Test
	void 내_프로필이_없으면_대화를_열_수_없다() {
		Long stranger = members.memberWithDog("프로필없음");

		assertThatThrownBy(() -> register.open(stranger, new WalkConversationOpenRequest(partnerProfile)))
				.isInstanceOf(WalkProfileNotFoundException.class);
	}

	@Test
	void 없는_프로필이나_내_프로필로는_대화를_열_수_없다() {
		Long myProfile = profileRegister.register(me, request(MANGWON)).profile().getId();

		assertThatThrownBy(() -> register.open(me, new WalkConversationOpenRequest(Long.MAX_VALUE)))
				.isInstanceOf(WalkFriendNotFoundException.class);
		assertThatThrownBy(() -> register.open(me, new WalkConversationOpenRequest(myProfile)))
				.isInstanceOf(WalkFriendNotFoundException.class);
	}

	@Test
	void 차단_관계면_어느_방향이든_대화를_열_수_없다() {
		blocks.save(UserBlock.register(partner, me));

		assertThatThrownBy(() -> register.open(me, new WalkConversationOpenRequest(partnerProfile)))
				.isInstanceOf(WalkChatBlockedException.class);
	}

	@Test
	void 메시지를_보내면_대화의_마지막_메시지_시각을_바꾼다() {
		Long conversationId = open();
		var before = finder.findConversation(me, conversationId).conversation().getUpdatedAt();

		WalkMessage message = register.send(me, conversationId, new WalkMessageRequest(UUID.randomUUID(), "안녕하세요"));

		assertThat(message.getContent()).isEqualTo("안녕하세요");
		assertThat(message.getSenderId()).isEqualTo(me);
		assertThat(finder.findConversation(me, conversationId).conversation().getUpdatedAt())
				.isAfterOrEqualTo(before);
	}

	@Test
	void 같은_clientMessageId로_다시_보내면_기존_메시지를_돌려준다() {
		Long conversationId = open();
		var request = new WalkMessageRequest(UUID.randomUUID(), "안녕하세요");

		WalkMessage first = register.send(me, conversationId, request);
		WalkMessage second = register.send(me, conversationId, request);

		assertThat(second.getId()).isEqualTo(first.getId());
		assertThat(finder.latestMessages(me, conversationId)).hasSize(1);
	}

	@Test
	void 빈_메시지는_보낼_수_없다() {
		Long conversationId = open();

		assertThatThrownBy(() -> register.send(me, conversationId, new WalkMessageRequest(UUID.randomUUID(), " ")))
				.isInstanceOf(InvalidWalkMessageException.class);
	}

	@Test
	void 참여자가_아니면_남의_대화에_보낼_수_없다() {
		Long conversationId = open();
		Long stranger = members.memberWithDog("남");

		assertThatThrownBy(() -> register.send(stranger, conversationId,
				new WalkMessageRequest(UUID.randomUUID(), "끼어들기")))
				.isInstanceOf(WalkChatAccessDeniedException.class);
		assertThatThrownBy(() -> register.send(me, -1L, new WalkMessageRequest(UUID.randomUUID(), "없는 대화")))
				.isInstanceOf(WalkChatAccessDeniedException.class);
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void 상담원도_산책_대화에는_접근할_수_없다() {
		Long conversationId = open();
		User admin = User.registerUser();
		ReflectionTestUtils.setField(admin, "role", UserRole.ADMIN);
		Long adminId = users.save(admin).getId();

		assertThatThrownBy(() -> register.send(adminId, conversationId,
				new WalkMessageRequest(UUID.randomUUID(), "상담원입니다")))
				.isInstanceOf(WalkChatAccessDeniedException.class);
		assertThatThrownBy(() -> finder.latestMessages(adminId, conversationId))
				.isInstanceOf(WalkChatAccessDeniedException.class);
	}

	@Test
	void 차단한_뒤에는_조회는_되고_전송은_거절한다() {
		Long conversationId = open();
		register.send(me, conversationId, new WalkMessageRequest(UUID.randomUUID(), "안녕하세요"));
		blocks.save(UserBlock.register(me, partner));

		assertThat(finder.latestMessages(partner, conversationId)).hasSize(1);
		assertThatThrownBy(() -> register.send(partner, conversationId,
				new WalkMessageRequest(UUID.randomUUID(), "답장")))
				.isInstanceOf(WalkChatBlockedException.class);
		assertThatThrownBy(() -> register.send(me, conversationId,
				new WalkMessageRequest(UUID.randomUUID(), "다시")))
				.isInstanceOf(WalkChatBlockedException.class);
	}

	@Test
	void 읽은_위치까지_읽음으로_표시하고_뒤로_돌아가지_않는다() {
		Long conversationId = open();
		WalkMessage first = register.send(me, conversationId, new WalkMessageRequest(UUID.randomUUID(), "하나"));
		WalkMessage second = register.send(me, conversationId, new WalkMessageRequest(UUID.randomUUID(), "둘"));
		assertThat(finder.countUnreadConversations(partner)).isEqualTo(1);

		register.read(partner, conversationId, new WalkReadRequest(second.getId()));
		register.read(partner, conversationId, new WalkReadRequest(first.getId()));

		assertThat(finder.countUnreadConversations(partner)).isZero();
		assertThat(finder.findConversation(partner, conversationId).unreadCount()).isZero();
	}

	@Test
	void 대화에_없는_메시지로는_읽음_표시를_할_수_없다() {
		Long conversationId = open();

		assertThatThrownBy(() -> register.read(partner, conversationId, new WalkReadRequest(Long.MAX_VALUE)))
				.isInstanceOf(WalkChatCursorInvalidException.class);
	}

	@Test
	void 참여자가_아니면_읽음_표시를_할_수_없다() {
		Long conversationId = open();
		Long stranger = members.memberWithDog("남");

		assertThatThrownBy(() -> register.read(stranger, conversationId, new WalkReadRequest(0L)))
				.isInstanceOf(WalkChatAccessDeniedException.class);
	}
}
