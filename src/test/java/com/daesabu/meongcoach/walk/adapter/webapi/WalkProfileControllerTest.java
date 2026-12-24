package com.daesabu.meongcoach.walk.adapter.webapi;

import static com.daesabu.meongcoach.walk.adapter.webapi.WalkDocs.dogFields;
import static com.daesabu.meongcoach.walk.adapter.webapi.WalkDocs.neighborhoodFields;
import static com.daesabu.meongcoach.walk.adapter.webapi.WalkDocs.problemFields;
import static com.epages.restdocs.apispec.MockMvcRestDocumentationWrapper.document;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.delete;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.put;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.daesabu.meongcoach.dog.domain.shared.Breed;
import com.daesabu.meongcoach.dog.domain.shared.DogSex;
import com.daesabu.meongcoach.dog.domain.shared.Personality;
import com.daesabu.meongcoach.dog.domain.shared.RegisteredBreed;
import com.daesabu.meongcoach.walk.application.provided.WalkProfileFinder;
import com.daesabu.meongcoach.walk.application.provided.WalkProfileRegister;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkProfileResult;
import com.daesabu.meongcoach.walk.domain.MeetReaction;
import com.daesabu.meongcoach.walk.domain.WalkDog;
import com.daesabu.meongcoach.walk.domain.WalkFixtures;
import com.daesabu.meongcoach.walk.domain.WalkTimeSlot;
import com.daesabu.meongcoach.walk.domain.WalkWant;
import com.daesabu.meongcoach.walk.domain.exception.WalkNeighborhoodNotVerifiedException;
import com.daesabu.meongcoach.walk.domain.exception.WalkProfileNotEligibleException;
import com.daesabu.meongcoach.walk.domain.exception.WalkProfileNotFoundException;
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
import org.springframework.restdocs.payload.JsonFieldType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WalkProfileController.class)
@AutoConfigureRestDocs
class WalkProfileControllerTest {

	private static final Principal CURRENT_USER = () -> "42";

	private static final String REQUEST = """
			{
			  "intro": "저녁에 망원한강공원 걸어요",
			  "meetReaction": "INDIFFERENT",
			  "fightHistory": "NONE",
			  "vaccinated": true,
			  "want": "BOTH",
			  "mentor": false,
			  "timeSlots": ["WEEKDAY_EVENING"],
			  "safetyAgreed": true
			}
			""";

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private WalkProfileFinder finder;

	@MockitoBean
	private WalkProfileRegister register;

	static WalkProfileResult profileResult() {
		WalkDog dog = new WalkDog(7L, 42L, "보리", Breed.of(RegisteredBreed.POODLE), DogSex.FEMALE, 3,
				new BigDecimal("5.20"), "", Set.of(Personality.CALM));
		var command = WalkFixtures.command(MeetReaction.INDIFFERENT, WalkWant.BOTH, false,
				Set.of(WalkTimeSlot.WEEKDAY_EVENING));
		var profile = WalkFixtures.profile(3L, dog, command, LocalDateTime.parse("2026-12-19T10:00:00"));
		var neighborhood = WalkFixtures.verified(42L, WalkFixtures.MANGWON, LocalDateTime.now().minusDays(2));
		return new WalkProfileResult(profile, dog, neighborhood);
	}

	private static List<FieldDescriptor> profileFields() {
		List<FieldDescriptor> fields = new ArrayList<>(List.of(
				fieldWithPath("id").description("산책 친구 프로필 ID"),
				fieldWithPath("dog").description("프로필을 만든 강아지(만들 때 선택된 강아지)"),
				fieldWithPath("intro").description("한 줄 소개. 없으면 빈 문자열"),
				fieldWithPath("meetReaction").description("다른 강아지를 만나면. FRIENDLY, INDIFFERENT, NERVOUS, REACTIVE"),
				fieldWithPath("fightHistory").description("다툰 적. NONE, SCUFFLE"),
				fieldWithPath("vaccinated").description("기본 예방접종 완료 여부"),
				fieldWithPath("want").description("찾는 친구. LEARN, PRACTICE, BOTH"),
				fieldWithPath("mentor").description("산책 선배로 도와줄지"),
				fieldWithPath("timeSlots").description("산책 시간대. 빈 배열이면 모든 시간"),
				fieldWithPath("neighborhood").description("인증한 동네")));
		fields.addAll(dogFields("dog."));
		fields.addAll(neighborhoodFields("neighborhood."));
		return fields;
	}

	@Test
	void 내_산책_친구_프로필을_조회한다() throws Exception {
		given(finder.findMyProfile(42L)).willReturn(profileResult());

		mockMvc.perform(get("/api/walk/profiles/me").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.dog.profileImageUrl").doesNotExist())
				.andExpect(jsonPath("$.dog.breedName").value("푸들"))
				.andExpect(jsonPath("$.neighborhood.expired").value(false))
				.andExpect(jsonPath("$.neighborhood.verifiedCount").value(1))
				.andDo(document("walk/profile-me", responseFields(profileFields())));
	}

	@Test
	void 프로필이_없으면_404를_반환한다() throws Exception {
		given(finder.findMyProfile(42L)).willThrow(new WalkProfileNotFoundException());

		mockMvc.perform(get("/api/walk/profiles/me").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("WALK_PROFILE_NOT_FOUND"))
				.andDo(document("walk/profile-me-error", responseFields(problemFields())));
	}

	@Test
	void 산책_친구_프로필을_만들거나_수정한다() throws Exception {
		given(register.register(eq(42L), any())).willReturn(profileResult());

		mockMvc.perform(put("/api/walk/profiles/me").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content(REQUEST))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(3))
				.andDo(document("walk/profile-register",
						requestFields(
								fieldWithPath("intro").type(JsonFieldType.STRING).optional()
										.description("한 줄 소개. 60자 이내, 생략하거나 빈 문자열 가능"),
								fieldWithPath("meetReaction").description(
										"필수. 다른 강아지를 만나면. FRIENDLY(반갑게 다가가요), INDIFFERENT(관심이 없어요), "
												+ "NERVOUS(긴장하거나 피해요), REACTIVE(짖거나 달려들어요)"),
								fieldWithPath("fightHistory").description(
										"필수. 다툰 적. NONE(없어요), SCUFFLE(물지는 않았지만 있어요), BITE(문 적이 있어요). BITE면 만들 수 없음"),
								fieldWithPath("vaccinated").description("필수. 기본 예방접종 완료. false면 만들 수 없음"),
								fieldWithPath("want").description("필수. 찾는 친구. LEARN(배울 친구), PRACTICE(같이 연습할 친구), BOTH"),
								fieldWithPath("mentor").description("필수. 산책 선배로 도와줄지"),
								fieldWithPath("timeSlots").type(JsonFieldType.ARRAY).optional().description(
										"산책 시간대. WEEKDAY_MORNING, WEEKDAY_EVENING, WEEKEND_MORNING, WEEKEND_AFTERNOON. 비우면 모든 시간"),
								fieldWithPath("safetyAgreed").description("필수. 안전 약속 4개 동의. false면 만들 수 없음")),
						responseFields(profileFields())));
	}

	@Test
	void 만들_수_없는_조건이면_422를_반환한다() throws Exception {
		given(register.register(eq(42L), any())).willThrow(new WalkProfileNotEligibleException());

		mockMvc.perform(put("/api/walk/profiles/me").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content(REQUEST))
				.andExpect(status().is(422))
				.andExpect(jsonPath("$.code").value("WALK_PROFILE_NOT_ELIGIBLE"))
				.andDo(document("walk/profile-register-error", responseFields(problemFields())));
	}

	@Test
	void 동네_인증이_없거나_만료됐으면_422를_반환한다() throws Exception {
		given(register.register(eq(42L), any())).willThrow(new WalkNeighborhoodNotVerifiedException());

		mockMvc.perform(put("/api/walk/profiles/me").principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(REQUEST))
				.andExpect(status().is(422))
				.andExpect(jsonPath("$.code").value("WALK_NEIGHBORHOOD_NOT_VERIFIED"));
	}

	@Test
	void 필수_값이_없으면_400을_반환한다() throws Exception {
		mockMvc.perform(put("/api/walk/profiles/me").principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{ "meetReaction": "FRIENDLY" }
								"""))
				.andExpect(status().isBadRequest());

		then(register).shouldHaveNoInteractions();
	}

	@Test
	void 산책_친구_프로필을_그만둔다() throws Exception {
		mockMvc.perform(delete("/api/walk/profiles/me").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isNoContent())
				.andDo(document("walk/profile-delete"));

		then(register).should().delete(42L);
	}
}
