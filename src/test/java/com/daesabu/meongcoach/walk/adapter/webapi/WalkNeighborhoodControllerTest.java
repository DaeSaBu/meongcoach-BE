package com.daesabu.meongcoach.walk.adapter.webapi;

import static com.daesabu.meongcoach.walk.adapter.webapi.WalkDocs.neighborhoodFields;
import static com.daesabu.meongcoach.walk.adapter.webapi.WalkDocs.problemFields;
import static com.epages.restdocs.apispec.MockMvcRestDocumentationWrapper.document;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.put;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.daesabu.meongcoach.walk.application.provided.WalkNeighborhoodFinder;
import com.daesabu.meongcoach.walk.application.provided.WalkNeighborhoodRegister;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkNeighborhoodRequest;
import com.daesabu.meongcoach.walk.domain.WalkFixtures;
import com.daesabu.meongcoach.walk.domain.WalkNeighborhood;
import com.daesabu.meongcoach.walk.domain.exception.WalkNeighborhoodNotFoundException;
import java.security.Principal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WalkNeighborhoodController.class)
@AutoConfigureRestDocs
class WalkNeighborhoodControllerTest {

	private static final Principal CURRENT_USER = () -> "42";

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private WalkNeighborhoodFinder finder;

	@MockitoBean
	private WalkNeighborhoodRegister register;

	@Test
	void 현재_위치의_동네로_인증한다() throws Exception {
		var request = new WalkNeighborhoodRequest("서울특별시", "마포구", "망원동");
		given(register.verify(42L, request))
				.willReturn(WalkFixtures.verified(42L, WalkFixtures.MANGWON, LocalDateTime.now()));

		mockMvc.perform(put("/api/walk/neighborhood").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{ "sido": "서울특별시", "sigungu": "마포구", "dong": "망원동" }
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.dong").value("망원동"))
				.andExpect(jsonPath("$.expired").value(false))
				.andExpect(jsonPath("$.verifiedCount").value(1))
				.andDo(document("walk/neighborhood-verify",
						requestFields(
								fieldWithPath("sido").description("필수. 기기에서 현재 위치를 역지오코딩한 시도, 30자 이내. 좌표는 보내지 않는다"),
								fieldWithPath("sigungu").description("필수. 시군구, 30자 이내"),
								fieldWithPath("dong").description("필수. 동, 30자 이내")),
						responseFields(neighborhoodFields(""))));
	}

	@Test
	void 동네_이름이_비어_있으면_400을_반환한다() throws Exception {
		mockMvc.perform(put("/api/walk/neighborhood").principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{ "sido": "서울특별시", "sigungu": "마포구", "dong": " " }
								"""))
				.andExpect(status().isBadRequest());

		then(register).shouldHaveNoInteractions();
	}

	@Test
	void 내_동네_인증을_조회하고_만료_여부를_알려_준다() throws Exception {
		WalkNeighborhood expired = WalkFixtures.verified(42L, WalkFixtures.MANGWON, LocalDateTime.now().minusDays(31));
		given(finder.findMyNeighborhood(42L)).willReturn(expired);

		mockMvc.perform(get("/api/walk/neighborhood").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.expired").value(true))
				.andDo(document("walk/neighborhood-me", responseFields(neighborhoodFields(""))));
	}

	@Test
	void 인증한_적이_없으면_404를_반환한다() throws Exception {
		given(finder.findMyNeighborhood(42L)).willThrow(new WalkNeighborhoodNotFoundException());

		mockMvc.perform(get("/api/walk/neighborhood").principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("WALK_NEIGHBORHOOD_NOT_FOUND"))
				.andDo(document("walk/neighborhood-me-error", responseFields(problemFields())));
	}
}
