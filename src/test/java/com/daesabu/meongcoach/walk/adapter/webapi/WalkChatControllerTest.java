package com.daesabu.meongcoach.walk.adapter.webapi;

import static com.daesabu.meongcoach.walk.adapter.webapi.WalkDocs.problemFields;
import static com.epages.restdocs.apispec.MockMvcRestDocumentationWrapper.document;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.put;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.pathParameters;
import static org.springframework.restdocs.request.RequestDocumentation.queryParameters;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.daesabu.meongcoach.walk.application.provided.WalkChatFinder;
import com.daesabu.meongcoach.walk.application.provided.WalkChatRegister;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationOpenRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkPartnerResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkReadRequest;
import com.daesabu.meongcoach.walk.domain.WalkConversation;
import com.daesabu.meongcoach.walk.domain.WalkMessage;
import com.daesabu.meongcoach.walk.domain.WalkMessageCommand;
import com.daesabu.meongcoach.walk.domain.exception.WalkChatAccessDeniedException;
import com.daesabu.meongcoach.walk.domain.exception.WalkChatBlockedException;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WalkChatController.class)
@AutoConfigureRestDocs
class WalkChatControllerTest {

	private static final Principal CURRENT_USER = () -> "42";
	private static final UUID CLIENT_ID = UUID.fromString("cc23e1d4-c105-435e-9473-1f5e995967c1");

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private WalkChatFinder finder;

	@MockitoBean
	private WalkChatRegister register;

	private static WalkMessage message(long id, long senderId, String content) {
		WalkMessage message = WalkMessage.create(new WalkMessageCommand(17L, senderId, CLIENT_ID, content));
		ReflectionTestUtils.setField(message, "id", id);
		ReflectionTestUtils.setField(message, "createdAt", LocalDateTime.parse("2026-12-19T10:00:00"));
		return message;
	}

	private static WalkConversationResult conversation(WalkMessage lastMessage, long unread) {
		WalkConversation conversation = WalkConversation.between(42L, 43L, LocalDateTime.parse("2026-12-19T10:00:00"));
		ReflectionTestUtils.setField(conversation, "id", 17L);
		var partner = new WalkPartnerResult(43L, "초코아빠", 5L, "초코", null, "망원동");
		return new WalkConversationResult(conversation, partner, lastMessage, unread);
	}

	private static FieldDescriptor[] conversationFields(String prefix) {
		return new FieldDescriptor[] {
				fieldWithPath(prefix + "id").description("대화 ID"),
				fieldWithPath(prefix + "partner").description("상대"),
				fieldWithPath(prefix + "partner.userId").description("상대 회원 ID"),
				fieldWithPath(prefix + "partner.nickname").type(JsonFieldType.STRING).optional()
						.description("상대 닉네임. 탈퇴했으면 null"),
				fieldWithPath(prefix + "partner.profileId").type(JsonFieldType.NUMBER).optional()
						.description("상대 산책 친구 프로필 ID. 프로필을 그만뒀으면 null"),
				fieldWithPath(prefix + "partner.dogName").type(JsonFieldType.STRING).optional()
						.description("상대 강아지 이름. 프로필이 없으면 null"),
				fieldWithPath(prefix + "partner.dogImageUrl").type(JsonFieldType.STRING).optional()
						.description("상대 강아지 사진 URL. 사진이나 프로필이 없으면 null"),
				fieldWithPath(prefix + "partner.dong").type(JsonFieldType.STRING).optional()
						.description("상대 동 이름. 프로필이 없으면 null"),
				fieldWithPath(prefix + "lastMessage").type(JsonFieldType.OBJECT).optional()
						.description("마지막 메시지. 메시지가 없으면 null"),
				fieldWithPath(prefix + "lastMessage.content").type(JsonFieldType.STRING).optional()
						.description("마지막 메시지 본문"),
				fieldWithPath(prefix + "lastMessage.sentAt").type(JsonFieldType.STRING).optional()
						.description("마지막 메시지 시각"),
				fieldWithPath(prefix + "unreadCount").description("상대가 보낸 메시지 중 안 읽은 수"),
				fieldWithPath(prefix + "updatedAt").description("마지막 메시지 시각. 메시지가 없으면 대화를 연 시각")
		};
	}

	private static FieldDescriptor[] messageFields(String prefix) {
		return new FieldDescriptor[] {
				fieldWithPath(prefix + "id").description("메시지 ID. 커서로 쓴다"),
				fieldWithPath(prefix + "clientMessageId").description("앱이 만든 중복 방지 UUID"),
				fieldWithPath(prefix + "senderId").description("보낸 회원 ID"),
				fieldWithPath(prefix + "mine").description("내가 보낸 메시지인지"),
				fieldWithPath(prefix + "content").description("본문"),
				fieldWithPath(prefix + "sentAt").description("보낸 시각")
		};
	}

	@Test
	void 친구_프로필로_대화를_연다() throws Exception {
		given(register.open(42L, new WalkConversationOpenRequest(5L))).willReturn(conversation(null, 0));

		mockMvc.perform(post("/api/walk/conversations").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{ "profileId": 5 }
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.lastMessage").doesNotExist())
				.andDo(document("walk/conversation-open",
						requestFields(fieldWithPath("profileId").description("대화할 산책 친구 프로필 ID")),
						responseFields(conversationFields(""))));
	}

	@Test
	void 차단_관계면_대화를_열_수_없다() throws Exception {
		given(register.open(42L, new WalkConversationOpenRequest(5L))).willThrow(new WalkChatBlockedException());

		mockMvc.perform(post("/api/walk/conversations").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{ "profileId": 5 }
								"""))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("WALK_CHAT_BLOCKED"))
				.andDo(document("walk/conversation-open-error", responseFields(problemFields())));
	}

	@Test
	void 대화_목록을_조회한다() throws Exception {
		given(finder.findConversations(42L)).willReturn(List.of(conversation(message(30L, 43L, "토요일 어때요?"), 1)));

		mockMvc.perform(get("/api/walk/conversations").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].lastMessage.content").value("토요일 어때요?"))
				.andDo(document("walk/conversation-list", responseFields(conversationFields("[]."))));
	}

	@Test
	void 안_읽은_대화_수를_조회한다() throws Exception {
		given(finder.countUnreadConversations(42L)).willReturn(2L);

		mockMvc.perform(get("/api/walk/conversations/unread-count").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.count").value(2))
				.andDo(document("walk/conversation-unread-count",
						responseFields(fieldWithPath("count").description("안 읽은 메시지가 있는 대화 수"))));
	}

	@Test
	void 최신_메시지를_조회한다() throws Exception {
		given(finder.latestMessages(42L, 17L)).willReturn(List.of(message(30L, 43L, "안녕하세요"), message(31L, 42L, "반가워요")));

		mockMvc.perform(get("/api/walk/conversations/{id}/messages", 17L).principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].mine").value(false))
				.andExpect(jsonPath("$[1].mine").value(true))
				.andDo(document("walk/messages",
						pathParameters(parameterWithName("id").description("대화 ID")),
						responseFields(messageFields("[]."))));
	}

	@Test
	void 새_메시지를_조회한다() throws Exception {
		given(finder.newMessages(42L, 17L, 30L)).willReturn(List.of(message(31L, 43L, "도착했어요")));

		mockMvc.perform(get("/api/walk/conversations/{id}/messages/new", 17L).param("after", "30")
						.principal(CURRENT_USER).header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isOk())
				.andDo(document("walk/messages-new",
						pathParameters(parameterWithName("id").description("대화 ID")),
						queryParameters(parameterWithName("after").description("마지막으로 받은 메시지 ID. 0 이상")),
						responseFields(messageFields("[]."))));
	}

	@Test
	void 이전_메시지를_조회한다() throws Exception {
		given(finder.previousMessages(42L, 17L, 31L)).willReturn(List.of(message(30L, 43L, "안녕하세요")));

		mockMvc.perform(get("/api/walk/conversations/{id}/messages/previous", 17L).param("before", "31")
						.principal(CURRENT_USER).header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isOk())
				.andDo(document("walk/messages-previous",
						pathParameters(parameterWithName("id").description("대화 ID")),
						queryParameters(parameterWithName("before").description("가장 오래된 받은 메시지 ID. 양수")),
						responseFields(messageFields("[]."))));
	}

	@Test
	void 참여자가_아니면_403을_반환한다() throws Exception {
		given(finder.latestMessages(42L, 17L)).willThrow(new WalkChatAccessDeniedException());

		mockMvc.perform(get("/api/walk/conversations/{id}/messages", 17L).principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("WALK_CHAT_ACCESS_DENIED"))
				.andDo(document("walk/messages-error", responseFields(problemFields())));
	}

	@Test
	void 메시지를_보낸다() throws Exception {
		given(register.send(eq(42L), eq(17L), any())).willReturn(message(31L, 42L, "토요일 아침 어때요?"));

		mockMvc.perform(post("/api/walk/conversations/{id}/messages", 17L).principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{ "clientMessageId": "cc23e1d4-c105-435e-9473-1f5e995967c1", "content": "토요일 아침 어때요?" }
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.mine").value(true))
				.andDo(document("walk/message-send",
						pathParameters(parameterWithName("id").description("대화 ID")),
						requestFields(
								fieldWithPath("clientMessageId").description("앱이 만든 UUID. 같은 값으로 다시 보내면 기존 메시지를 돌려준다"),
								fieldWithPath("content").description("본문. 앞뒤 공백을 빼고 1~1000자")),
						responseFields(messageFields(""))));
	}

	@Test
	void 차단_뒤에는_메시지를_보낼_수_없다() throws Exception {
		given(register.send(eq(42L), eq(17L), any())).willThrow(new WalkChatBlockedException());

		mockMvc.perform(post("/api/walk/conversations/{id}/messages", 17L).principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{ "clientMessageId": "cc23e1d4-c105-435e-9473-1f5e995967c1", "content": "안녕" }
								"""))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("WALK_CHAT_BLOCKED"))
				.andDo(document("walk/message-send-error", responseFields(problemFields())));
	}

	@Test
	void 읽음_위치를_기록한다() throws Exception {
		mockMvc.perform(put("/api/walk/conversations/{id}/read", 17L).principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{ "lastMessageId": 31 }
								"""))
				.andExpect(status().isNoContent())
				.andDo(document("walk/conversation-read",
						pathParameters(parameterWithName("id").description("대화 ID")),
						requestFields(fieldWithPath("lastMessageId").description("화면에서 마지막으로 본 메시지 ID. 0 이상"))));

		then(register).should().read(42L, 17L, new WalkReadRequest(31L));
	}

	@Test
	void 음수_커서는_400을_반환한다() throws Exception {
		mockMvc.perform(get("/api/walk/conversations/{id}/messages/new", 17L).param("after", "-1")
						.principal(CURRENT_USER))
				.andExpect(status().isBadRequest());

		then(finder).shouldHaveNoInteractions();
	}
}
