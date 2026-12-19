package com.daesabu.meongcoach.walk.application.provided;

import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.HAPJEONG;
import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.MANGWON;
import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.request;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.daesabu.meongcoach.dog.application.required.DogRepository;
import com.daesabu.meongcoach.support.ApplicationTest;
import com.daesabu.meongcoach.user.application.required.UserRepository;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationOpenRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkMessageRequest;
import com.daesabu.meongcoach.walk.domain.WalkMessage;
import com.daesabu.meongcoach.walk.domain.exception.WalkChatAccessDeniedException;
import com.daesabu.meongcoach.walk.domain.exception.WalkChatCursorInvalidException;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@ApplicationTest
class WalkChatFinderTest {

	@Autowired
	private WalkChatFinder finder;

	@Autowired
	private WalkChatRegister register;

	@Autowired
	private WalkProfileRegister profileRegister;

	@Autowired
	private UserRepository users;

	@Autowired
	private DogRepository dogs;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private EntityManager entityManager;

	private WalkMembers members;

	private Long me;

	@BeforeEach
	void setUp() {
		members = new WalkMembers(users, dogs);
		me = members.memberWithDog("나");
		profileRegister.register(me, request(MANGWON));
	}

	private Long partnerProfile(String nickname) {
		Long partner = members.memberWithDog(nickname);
		return profileRegister.register(partner, request(HAPJEONG)).profile().getId();
	}

	private Long open(Long profileId) {
		return register.open(me, new WalkConversationOpenRequest(profileId)).conversation().getId();
	}

	private WalkMessage send(Long userId, Long conversationId, String content) {
		return register.send(userId, conversationId, new WalkMessageRequest(UUID.randomUUID(), content));
	}

	@Test
	void 메시지가_있는_대화만_최근_메시지_순으로_보여_준다() {
		Long older = open(partnerProfile("오래된"));
		Long empty = open(partnerProfile("빈대화"));
		Long recent = open(partnerProfile("최근"));
		send(me, older, "먼저");
		send(me, recent, "나중");
		entityManager.flush();
		jdbc.update("UPDATE walk_conversations SET updated_at = updated_at - INTERVAL '1 hour' WHERE id = ?", older);
		entityManager.clear();

		List<WalkConversationResult> result = finder.findConversations(me);

		assertThat(result).extracting(item -> item.conversation().getId()).containsExactly(recent, older);
		assertThat(result).extracting(item -> item.conversation().getId()).doesNotContain(empty);
		assertThat(result.getFirst().lastMessage().getContent()).isEqualTo("나중");
		assertThat(result.getFirst().partner().nickname()).isEqualTo("최근");
		assertThat(result.getFirst().partner().dogName()).isEqualTo("최근네 강아지");
		assertThat(result.getFirst().partner().dong()).isEqualTo("합정동");
	}

	@Test
	void 상대가_보낸_안_읽은_메시지_수를_대화마다_센다() {
		Long partnerProfile = partnerProfile("친구");
		Long conversationId = open(partnerProfile);
		WalkConversationResult opened = finder.findConversation(me, conversationId);
		Long partner = opened.partner().userId();
		send(me, conversationId, "안녕");
		send(partner, conversationId, "반가워요");
		send(partner, conversationId, "언제 걸을까요");

		assertThat(finder.findConversations(me).getFirst().unreadCount()).isEqualTo(2);
		assertThat(finder.findConversations(partner).getFirst().unreadCount()).isEqualTo(1);
		assertThat(finder.countUnreadConversations(me)).isEqualTo(1);
	}

	@Test
	void 프로필을_그만둔_상대는_프로필_정보_없이_보여_준다() {
		Long partnerProfile = partnerProfile("그만둠");
		Long conversationId = open(partnerProfile);
		Long partner = finder.findConversation(me, conversationId).partner().userId();
		send(me, conversationId, "안녕");
		profileRegister.delete(partner);

		WalkConversationResult result = finder.findConversations(me).getFirst();

		assertThat(result.partner().nickname()).isEqualTo("그만둠");
		assertThat(result.partner().profileId()).isNull();
		assertThat(result.partner().dogName()).isNull();
		assertThat(result.partner().dong()).isNull();
	}

	@Test
	void 최신_메시지는_오래된_것부터_새_메시지와_이전_메시지는_커서로_조회한다() {
		Long conversationId = open(partnerProfile("친구"));
		WalkMessage first = send(me, conversationId, "하나");
		WalkMessage second = send(me, conversationId, "둘");
		WalkMessage third = send(me, conversationId, "셋");

		assertThat(finder.latestMessages(me, conversationId)).extracting(WalkMessage::getId)
				.containsExactly(first.getId(), second.getId(), third.getId());
		assertThat(finder.newMessages(me, conversationId, first.getId())).extracting(WalkMessage::getId)
				.containsExactly(second.getId(), third.getId());
		assertThat(finder.previousMessages(me, conversationId, third.getId())).extracting(WalkMessage::getId)
				.containsExactly(first.getId(), second.getId());
	}

	@Test
	void 잘못된_커서는_거절한다() {
		Long conversationId = open(partnerProfile("친구"));

		assertThatThrownBy(() -> finder.newMessages(me, conversationId, -1))
				.isInstanceOf(WalkChatCursorInvalidException.class);
		assertThatThrownBy(() -> finder.previousMessages(me, conversationId, 0))
				.isInstanceOf(WalkChatCursorInvalidException.class);
	}

	@Test
	void 참여자가_아니면_대화와_메시지를_조회할_수_없다() {
		Long conversationId = open(partnerProfile("친구"));
		Long stranger = members.memberWithDog("남");

		assertThatThrownBy(() -> finder.findConversation(stranger, conversationId))
				.isInstanceOf(WalkChatAccessDeniedException.class);
		assertThatThrownBy(() -> finder.latestMessages(stranger, conversationId))
				.isInstanceOf(WalkChatAccessDeniedException.class);
		assertThatThrownBy(() -> finder.newMessages(stranger, conversationId, 0))
				.isInstanceOf(WalkChatAccessDeniedException.class);
		assertThatThrownBy(() -> finder.previousMessages(stranger, conversationId, 1))
				.isInstanceOf(WalkChatAccessDeniedException.class);
	}
}
