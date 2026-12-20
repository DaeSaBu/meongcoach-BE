package com.daesabu.meongcoach.walk.adapter.webapi;

import static com.daesabu.meongcoach.walk.adapter.webapi.WalkDocs.cardFields;
import static com.daesabu.meongcoach.walk.adapter.webapi.WalkDocs.problemFields;
import static com.epages.restdocs.apispec.MockMvcRestDocumentationWrapper.document;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.delete;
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

import com.daesabu.meongcoach.dog.domain.shared.Breed;
import com.daesabu.meongcoach.dog.domain.shared.DogSex;
import com.daesabu.meongcoach.dog.domain.shared.Personality;
import com.daesabu.meongcoach.dog.domain.shared.RegisteredBreed;
import com.daesabu.meongcoach.report.application.provided.dto.ReportRegisterRequest;
import com.daesabu.meongcoach.walk.application.provided.WalkFriendFinder;
import com.daesabu.meongcoach.walk.application.provided.WalkFriendRegister;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendDetailResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendPageResult;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkFriendResult;
import com.daesabu.meongcoach.walk.domain.FriendType;
import com.daesabu.meongcoach.walk.domain.MeetReaction;
import com.daesabu.meongcoach.walk.domain.WalkDog;
import com.daesabu.meongcoach.walk.domain.WalkFixtures;
import com.daesabu.meongcoach.walk.domain.WalkFriend;
import com.daesabu.meongcoach.walk.domain.WalkMatch;
import com.daesabu.meongcoach.walk.domain.WalkTimeSlot;
import com.daesabu.meongcoach.walk.domain.WalkWant;
import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkFriendFilterException;
import com.daesabu.meongcoach.walk.domain.exception.WalkFriendNotFoundException;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WalkFriendController.class)
@AutoConfigureRestDocs
class WalkFriendControllerTest {

	private static final Principal CURRENT_USER = () -> "42";

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private WalkFriendFinder finder;

	@MockitoBean
	private WalkFriendRegister register;

	private static WalkFriendResult friendResult() {
		WalkDog dog = new WalkDog(8L, 43L, "초코", Breed.of(RegisteredBreed.POODLE), DogSex.MALE, 4,
				new BigDecimal("6.10"), "https://media.meongcoach.com/images/dog-profile/43/choco.jpg",
				Set.of(Personality.FRIENDLY));
		var command = WalkFixtures.command(MeetReaction.FRIENDLY, WalkWant.BOTH, true,
				Set.of(WalkTimeSlot.WEEKDAY_EVENING, WalkTimeSlot.WEEKEND_MORNING));
		var profile = WalkFixtures.profile(5L, dog, command, LocalDateTime.parse("2026-12-18T09:00:00"));
		var neighborhood = WalkFixtures.verified(43L, WalkFixtures.MANGWON, LocalDateTime.now().minusDays(3));
		neighborhood.reverify(WalkFixtures.MANGWON, LocalDateTime.now().minusDays(1));
		var match = new WalkMatch(new WalkFriend(profile, dog, neighborhood), FriendType.MENTOR, true,
				List.of("같은 푸들이에요", "같은 동네에 살아요", "다른 개를 반가워해요"), true, 9);
		return new WalkFriendResult(match, "초코아빠", 3);
	}

	@Test
	void 친구_목록을_필터와_페이지로_조회한다() throws Exception {
		given(finder.findFriends(42L, "ALL", 0, 20)).willReturn(new WalkFriendPageResult(List.of(friendResult()), false));

		mockMvc.perform(get("/api/walk/friends").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.param("filter", "ALL").param("page", "0").param("size", "20"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items[0].reasons[0]").value("같은 푸들이에요"))
				.andExpect(jsonPath("$.items[0].timeSlots[0]").value("WEEKDAY_EVENING"))
				.andDo(document("walk/friend-list",
						queryParameters(
								parameterWithName("filter").optional().description(
										"ALL(전체, 기본값), LEARN(배울 친구), PRACTICE(같이 연습할 친구), SAME_BREED(같은 견종), LIKED(관심)"),
								parameterWithName("page").optional().description("0부터 시작하는 페이지 번호. 기본값 0"),
								parameterWithName("size").optional().description("페이지 크기. 1~50, 기본값 20")),
						responseFields(listFields())));
	}

	private static List<FieldDescriptor> listFields() {
		List<FieldDescriptor> fields = new ArrayList<>();
		fields.add(fieldWithPath("items[]").description("추천 순서의 친구 카드 목록"));
		fields.addAll(cardFields("items[]."));
		fields.add(fieldWithPath("hasNext").description("다음 페이지가 있는지"));
		return fields;
	}

	@Test
	void 없는_필터면_400을_반환한다() throws Exception {
		given(finder.findFriends(42L, "NEARBY", 0, 20)).willThrow(new InvalidWalkFriendFilterException());

		mockMvc.perform(get("/api/walk/friends").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.param("filter", "NEARBY"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("WALK_FRIEND_FILTER_INVALID"))
				.andDo(document("walk/friend-list-error", responseFields(problemFields())));
	}

	@Test
	void 페이지_크기가_범위를_벗어나면_400을_반환한다() throws Exception {
		mockMvc.perform(get("/api/walk/friends").principal(CURRENT_USER).param("size", "51"))
				.andExpect(status().isBadRequest());

		then(finder).shouldHaveNoInteractions();
	}

	@Test
	void 친구_상세를_조회한다() throws Exception {
		given(finder.findFriend(42L, 5L))
				.willReturn(new WalkFriendDetailResult(friendResult(), LocalDateTime.parse("2026-03-02T10:00:00")));

		List<FieldDescriptor> fields = new ArrayList<>(cardFields(""));
		fields.add(fieldWithPath("intro").description("한 줄 소개. 없으면 빈 문자열"));
		fields.add(fieldWithPath("meetReaction").description("다른 강아지를 만나면. FRIENDLY, INDIFFERENT, NERVOUS, REACTIVE"));
		fields.add(fieldWithPath("ownerUserId").description("보호자 회원 ID. 커뮤니티 차단 API에 쓴다"));
		fields.add(fieldWithPath("ownerJoinedAt").description("보호자 가입 시각"));
		fields.add(fieldWithPath("neighborhoodVerifiedCount").description("보호자가 지금 동네에서 인증한 횟수(동네 인증 N회)"));

		mockMvc.perform(get("/api/walk/friends/{profileId}", 5L).principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ownerUserId").value(43))
				.andExpect(jsonPath("$.neighborhoodVerifiedCount").value(2))
				.andExpect(jsonPath("$.type").value("MENTOR"))
				.andDo(document("walk/friend-detail",
						pathParameters(parameterWithName("profileId").description("산책 친구 프로필 ID")),
						responseFields(fields)));
	}

	@Test
	void 볼_수_없는_친구면_404를_반환한다() throws Exception {
		given(finder.findFriend(42L, 5L)).willThrow(new WalkFriendNotFoundException());

		mockMvc.perform(get("/api/walk/friends/{profileId}", 5L).principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("WALK_FRIEND_NOT_FOUND"))
				.andDo(document("walk/friend-detail-error",
						pathParameters(parameterWithName("profileId").description("산책 친구 프로필 ID")),
						responseFields(problemFields())));
	}

	@Test
	void 관심을_표시한다() throws Exception {
		mockMvc.perform(put("/api/walk/friends/{profileId}/like", 5L).principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isNoContent())
				.andDo(document("walk/friend-like",
						pathParameters(parameterWithName("profileId").description("산책 친구 프로필 ID"))));

		then(register).should().like(42L, 5L);
	}

	@Test
	void 관심을_해제한다() throws Exception {
		mockMvc.perform(delete("/api/walk/friends/{profileId}/like", 5L).principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isNoContent())
				.andDo(document("walk/friend-unlike",
						pathParameters(parameterWithName("profileId").description("산책 친구 프로필 ID"))));

		then(register).should().unlike(42L, 5L);
	}

	@Test
	void 친구_프로필을_신고한다() throws Exception {
		mockMvc.perform(post("/api/walk/friends/{profileId}/reports", 5L).principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{ "reason": "ABUSE", "detail": "채팅에서 욕을 했어요" }
								"""))
				.andExpect(status().isNoContent())
				.andDo(document("walk/friend-report",
						pathParameters(parameterWithName("profileId").description("신고할 산책 친구 프로필 ID")),
						requestFields(
								fieldWithPath("reason").description("필수 입력. 신고 사유. SPAM(스팸, 광고), ABUSE(욕설, 비방, 혐오), "
										+ "SEXUAL(음란, 선정), ANIMAL_CRUELTY(동물 학대), PRIVACY(개인정보 노출), "
										+ "MISINFORMATION(잘못된 정보), OTHER(기타)"),
								fieldWithPath("detail").optional().description("선택 입력. 신고 상세 내용. 500자 이내"))));

		then(register).should().report(42L, 5L, new ReportRegisterRequest("ABUSE", "채팅에서 욕을 했어요"));
	}

	@Test
	void 볼_수_없는_친구는_신고할_수_없다() throws Exception {
		willThrow(new WalkFriendNotFoundException()).given(register)
				.report(42L, 5L, new ReportRegisterRequest("SPAM", null));

		mockMvc.perform(post("/api/walk/friends/{profileId}/reports", 5L).principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{ "reason": "SPAM" }
								"""))
				.andExpect(status().isNotFound());
	}
}
