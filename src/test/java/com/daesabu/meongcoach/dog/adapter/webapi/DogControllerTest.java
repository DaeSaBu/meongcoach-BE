package com.daesabu.meongcoach.dog.adapter.webapi;

import static com.epages.restdocs.apispec.MockMvcRestDocumentationWrapper.document;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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

import com.daesabu.meongcoach.dog.application.provided.DogProfileDeleter;
import com.daesabu.meongcoach.dog.application.provided.DogProfileFinder;
import com.daesabu.meongcoach.dog.application.provided.DogProfileImageUploadUrlIssuer;
import com.daesabu.meongcoach.dog.application.provided.DogRegister;
import com.daesabu.meongcoach.dog.application.provided.dto.DogProfileUpdateRequest;
import com.daesabu.meongcoach.dog.application.provided.dto.DogRegisterRequest;
import com.daesabu.meongcoach.dog.domain.Dog;
import com.daesabu.meongcoach.dog.domain.DogRegisterCommand;
import com.daesabu.meongcoach.dog.domain.exception.DogLimitExceededException;
import com.daesabu.meongcoach.dog.domain.exception.DogNotFoundException;
import com.daesabu.meongcoach.dog.domain.exception.LastDogNotDeletableException;
import com.daesabu.meongcoach.dog.domain.exception.SelectedDogNotDeletableException;
import com.daesabu.meongcoach.dog.domain.shared.Breed;
import com.daesabu.meongcoach.dog.domain.shared.DogSex;
import com.daesabu.meongcoach.dog.domain.shared.Personality;
import com.daesabu.meongcoach.dog.domain.shared.RegisteredBreed;
import com.daesabu.meongcoach.media.application.provided.dto.MediaUploadUrlResult;
import com.daesabu.meongcoach.media.domain.exception.UnsupportedImageTypeException;
import com.daesabu.meongcoach.shared.config.ValidationConfig;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DogController.class)
@Import(ValidationConfig.class)
@AutoConfigureRestDocs
class DogControllerTest {

	private static final Principal CURRENT_USER = () -> "42";
	private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

	private static final String IMAGE_URL = "https://images.test.meongcoach.com/images/dog-profile/42/a.jpg";
	private static final String EXPECTATION = "보호자와 즐겁게 교육받고 싶어요.";

	private static final String NEW_IMAGE_URL = "https://images.test.meongcoach.com/images/dog-profile/42/b.jpg";
	private static final String UPLOAD_URL = "https://upload.test.meongcoach.com/images/dog-profile/42/b.jpg?signature=x";
	private static final String IMAGE_UPLOAD_URL_BODY = """
			{
			  "contentType": "image/jpeg"
			}
			""";
	private static final String NEW_EXPECTATION = "산책 예절을 배우고 싶어요.";
	private static final String REGISTER_BODY = """
			{
			  "name": "초코",
			  "breed": "POODLE",
			  "sex": "MALE",
			  "birthDate": "2024-03-01",
			  "weightKg": 4.5,
			  "personalities": ["TIMID", "FRIENDLY"],
			  "profileImageUrl": "%s",
			  "expectation": "%s"
			}
			""".formatted(IMAGE_URL, EXPECTATION);
	private static final String UPDATE_BODY = """
			{
			  "name": "보리",
			  "breed": "MALTESE",
			  "sex": "FEMALE",
			  "birthDate": "2023-01-15",
			  "weightKg": 3.2,
			  "personalities": ["TIMID", "LIVELY"],
			  "profileImageUrl": "%s",
			  "expectation": "%s"
			}
			""".formatted(NEW_IMAGE_URL, NEW_EXPECTATION);

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private DogRegister dogRegister;

	@MockitoBean
	private DogProfileFinder dogProfileFinder;

	@MockitoBean
	private DogProfileDeleter dogProfileDeleter;

	@MockitoBean
	private DogProfileImageUploadUrlIssuer dogProfileImageUploadUrlIssuer;

	@Test
	void 강아지를_등록하면_201과_등록된_프로필을_반환한다() throws Exception {
		given(dogRegister.register(eq(42L), any(DogRegisterRequest.class))).willReturn(10L);
		given(dogProfileFinder.findDog(42L, 10L)).willReturn(selectedDog(10L));

		mockMvc.perform(post("/api/dogs")
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content(REGISTER_BODY))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.dogId").value(10))
				.andExpect(jsonPath("$.name").value("초코"))
				.andExpect(jsonPath("$.breed.code").value("POODLE"))
				.andExpect(jsonPath("$.breed.label").value("푸들"))
				.andExpect(jsonPath("$.sex").value("MALE"))
				.andExpect(jsonPath("$.birthDate").value("2024-03-01"))
				.andExpect(jsonPath("$.age").isNumber())
				.andExpect(jsonPath("$.weightKg").value(4.5))
				.andExpect(jsonPath("$.status").value("SELECTED"))
				.andExpect(jsonPath("$.profileImageUrl").value(IMAGE_URL))
				.andExpect(jsonPath("$.expectation").value(EXPECTATION))
				.andExpect(jsonPath("$.personalities[0].code").value("TIMID"))
				.andExpect(jsonPath("$.personalities[1].code").value("FRIENDLY"))
				.andDo(document("dog/register",
						requestFields(
								fieldWithPath("name").description("필수 입력. 강아지 이름(최대 12자)"),
								fieldWithPath("breed").description(
										"필수 입력. 견종 코드(온보딩 메타데이터 breeds의 code). 목록에 없는 견종은 견종 이름을 직접 입력(최대 30자)"),
								fieldWithPath("sex").description("필수 입력. 성별(MALE, FEMALE)"),
								fieldWithPath("birthDate").optional()
										.description("생년월일(yyyy-MM-dd, 한국 시간 기준 오늘까지). 나이 미상이면 생략하거나 null"),
								fieldWithPath("weightKg").description("필수 입력. 몸무게(kg, 양수)"),
								fieldWithPath("personalities").optional()
										.description("성격 코드 목록(온보딩 메타데이터 personalities의 code). 생략하거나 null이면 빈 목록으로 저장"),
								fieldWithPath("profileImageUrl").optional()
										.description("프로필 이미지 공개 URL(최대 550자). 생략하거나 null이면 빈 문자열로 저장"),
								fieldWithPath("expectation").optional()
										.description("교육 기대 사항(최대 500자). 생략하거나 null이면 빈 문자열로 저장")
						),
						responseFields(
								fieldWithPath("dogId").description("등록된 강아지 ID"),
								fieldWithPath("name").description("강아지 이름"),
								fieldWithPath("breed").description("견종"),
								fieldWithPath("breed.code").description("견종 코드. 직접 입력한 견종이면 입력한 이름"),
								fieldWithPath("breed.label").description("견종 표시명. 직접 입력한 견종이면 입력한 이름"),
								fieldWithPath("sex").description("성별(MALE, FEMALE)"),
								fieldWithPath("birthDate").optional()
										.description("생년월일(yyyy-MM-dd). 나이 미상이면 null"),
								fieldWithPath("age").optional()
										.description("생년월일로 계산한 만 나이. 나이 미상이면 null"),
								fieldWithPath("weightKg").description("몸무게(kg)"),
								fieldWithPath("status").description(
										"선택 상태(SELECTED, UNSELECTED). 선택된 강아지가 없을 때 등록하면 SELECTED"),
								fieldWithPath("profileImageUrl")
										.description("프로필 이미지 공개 URL. 등록하지 않았으면 빈 문자열"),
								fieldWithPath("expectation").description("교육 기대 사항. 입력하지 않았으면 빈 문자열"),
								fieldWithPath("personalities[]").description("성격 목록. 선언 순 정렬, 없으면 빈 배열"),
								fieldWithPath("personalities[].code").description("성격 코드"),
								fieldWithPath("personalities[].label").description("성격 표시명")
						)
				));
	}

	@Test
	void 인증_주체에서_읽은_사용자와_요청_본문으로_등록을_위임하고_등록된_강아지를_재조회한다() throws Exception {
		given(dogRegister.register(eq(42L), any(DogRegisterRequest.class))).willReturn(10L);
		given(dogProfileFinder.findDog(42L, 10L)).willReturn(selectedDog(10L));

		mockMvc.perform(post("/api/dogs")
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(REGISTER_BODY))
				.andExpect(status().isCreated());

		ArgumentCaptor<DogRegisterRequest> captor = ArgumentCaptor.forClass(DogRegisterRequest.class);
		then(dogRegister).should().register(eq(42L), captor.capture());
		assertThat(captor.getValue()).isEqualTo(new DogRegisterRequest("초코", "POODLE", "MALE",
				LocalDate.of(2024, 3, 1), new BigDecimal("4.5"), Set.of("TIMID", "FRIENDLY"), IMAGE_URL, EXPECTATION));
		then(dogProfileFinder).should().findDog(42L, 10L);
	}

	@Test
	void 성격을_생략하면_성격_없이_등록을_위임한다() throws Exception {
		given(dogRegister.register(eq(42L), any(DogRegisterRequest.class))).willReturn(10L);
		given(dogProfileFinder.findDog(42L, 10L)).willReturn(selectedDog(10L));

		mockMvc.perform(post("/api/dogs")
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(REGISTER_BODY.replace("\"personalities\": [\"TIMID\", \"FRIENDLY\"],", "")))
				.andExpect(status().isCreated());

		ArgumentCaptor<DogRegisterRequest> captor = ArgumentCaptor.forClass(DogRegisterRequest.class);
		then(dogRegister).should().register(eq(42L), captor.capture());
		assertThat(captor.getValue().personalities()).isNull();
	}

	@Test
	void 이름이_12자이면_강아지를_등록할_수_있다() throws Exception {
		String request = REGISTER_BODY.replace(
				"\"name\": \"초코\"",
				"\"name\": \"" + "가".repeat(12) + "\"");
		given(dogRegister.register(eq(42L), any(DogRegisterRequest.class)))
				.willReturn(10L);
		given(dogProfileFinder.findDog(42L, 10L))
				.willReturn(selectedDog(10L));

		mockMvc.perform(post("/api/dogs")
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(request))
				.andExpect(status().isCreated());
	}

	@Test
	void 이름이_12자를_넘으면_등록은_검증에_실패한다() throws Exception {
		String request = REGISTER_BODY.replace(
				"\"name\": \"초코\"",
				"\"name\": \"" + "가".repeat(13) + "\"");

		mockMvc.perform(post("/api/dogs")
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(request))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.errors[0].field").value("name"));

		then(dogRegister).shouldHaveNoInteractions();
	}

	@Test
	void 이름이_비어_있으면_등록은_검증에_실패한다() throws Exception {
		mockMvc.perform(post("/api/dogs")
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(REGISTER_BODY.replace("\"초코\"", "\" \"")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.errors[0].field").value("name"));

		then(dogRegister).shouldHaveNoInteractions();
	}

	@Test
	void 목록에_없는_견종_이름으로_등록하면_입력한_이름을_코드와_표시명으로_반환한다() throws Exception {
		given(dogRegister.register(eq(42L), any(DogRegisterRequest.class))).willReturn(10L);
		given(dogProfileFinder.findDog(42L, 10L)).willReturn(customBreedDog(10L));

		mockMvc.perform(post("/api/dogs")
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(REGISTER_BODY.replace("\"POODLE\"", "\"삽살개\"")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.breed.code").value("삽살개"))
				.andExpect(jsonPath("$.breed.label").value("삽살개"));

		ArgumentCaptor<DogRegisterRequest> captor = ArgumentCaptor.forClass(DogRegisterRequest.class);
		then(dogRegister).should().register(eq(42L), captor.capture());
		assertThat(captor.getValue().breed()).isEqualTo("삽살개");
	}

	@Test
	void 견종이_30자를_넘으면_등록은_검증에_실패한다() throws Exception {
		String longBreed = "가".repeat(31);

		mockMvc.perform(post("/api/dogs")
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(REGISTER_BODY.replace("\"POODLE\"", "\"" + longBreed + "\"")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.errors[0].field").value("breed"));

		then(dogRegister).shouldHaveNoInteractions();
	}

	@Test
	void 생년월일이_오늘이면_등록할_수_있다() throws Exception {
		String today = LocalDate.now(SEOUL).toString();
		given(dogRegister.register(eq(42L), any(DogRegisterRequest.class))).willReturn(10L);
		given(dogProfileFinder.findDog(42L, 10L)).willReturn(selectedDog(10L));

		mockMvc.perform(post("/api/dogs")
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(REGISTER_BODY.replace("2024-03-01", today)))
				.andExpect(status().isCreated());
	}

	@Test
	void 생년월일이_내일이면_등록은_검증에_실패한다() throws Exception {
		String tomorrow = LocalDate.now(SEOUL).plusDays(1).toString();

		mockMvc.perform(post("/api/dogs")
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(REGISTER_BODY.replace("2024-03-01", tomorrow)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.errors[0].field").value("birthDate"));

		then(dogRegister).shouldHaveNoInteractions();
	}

	@Test
	void 강아지가_5마리면_등록은_409와_에러_코드를_반환한다() throws Exception {
		given(dogRegister.register(eq(42L), any(DogRegisterRequest.class))).willThrow(new DogLimitExceededException());

		mockMvc.perform(post("/api/dogs")
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content(REGISTER_BODY))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.code").value("DOG_LIMIT_EXCEEDED"))
				.andExpect(jsonPath("$.detail").value("강아지는 최대 5마리까지 등록할 수 있습니다."))
				.andDo(document("dog/register-error",
						responseFields(
								fieldWithPath("title").description("HTTP 상태 이름"),
								fieldWithPath("status").description("HTTP 상태 코드"),
								fieldWithPath("detail").description("사람이 읽을 수 있는 에러 설명"),
								fieldWithPath("instance").description("에러가 발생한 요청 경로"),
								fieldWithPath("code").description("클라이언트 분기용 에러 코드"),
								fieldWithPath("timestamp").description("에러 발생 시각(UTC)")
						)
				));

		then(dogProfileFinder).shouldHaveNoInteractions();
	}

	@Test
	void 인증_정보가_없으면_등록은_401을_반환한다() throws Exception {
		mockMvc.perform(post("/api/dogs")
						.contentType(MediaType.APPLICATION_JSON)
						.content(REGISTER_BODY))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

		then(dogRegister).shouldHaveNoInteractions();
	}

	@Test
	void 보유_강아지_목록을_등록_순으로_반환한다() throws Exception {
		Dog selected = selectedDog(10L);
		Dog unselected = unselectedDog(11L);
		given(dogProfileFinder.findDogs(42L)).willReturn(List.of(selected, unselected));

		mockMvc.perform(get("/api/dogs")
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.dogs[0].dogId").value(10))
				.andExpect(jsonPath("$.dogs[0].name").value("초코"))
				.andExpect(jsonPath("$.dogs[0].breed.code").value("POODLE"))
				.andExpect(jsonPath("$.dogs[0].breed.label").value("푸들"))
				.andExpect(jsonPath("$.dogs[0].sex").value("MALE"))
				.andExpect(jsonPath("$.dogs[0].birthDate").value("2024-03-01"))
				.andExpect(jsonPath("$.dogs[0].age").isNumber())
				.andExpect(jsonPath("$.dogs[0].weightKg").value(4.5))
				.andExpect(jsonPath("$.dogs[0].status").value("SELECTED"))
				.andExpect(jsonPath("$.dogs[0].profileImageUrl").value(IMAGE_URL))
				.andExpect(jsonPath("$.dogs[0].expectation").value(EXPECTATION))
				.andExpect(jsonPath("$.dogs[0].personalities[0].code").value("TIMID"))
				.andExpect(jsonPath("$.dogs[0].personalities[0].label").value("소심함"))
				.andExpect(jsonPath("$.dogs[0].personalities[1].code").value("FRIENDLY"))
				.andExpect(jsonPath("$.dogs[1].dogId").value(11))
				.andExpect(jsonPath("$.dogs[1].status").value("UNSELECTED"))
				.andExpect(jsonPath("$.dogs[1].birthDate").value(nullValue()))
				.andExpect(jsonPath("$.dogs[1].age").value(nullValue()))
				.andExpect(jsonPath("$.dogs[1].personalities").isEmpty())
				.andDo(document("dog/list",
						responseFields(
								fieldWithPath("dogs[]").description("보유 강아지 목록. 등록 순"),
								fieldWithPath("dogs[].dogId").description("강아지 ID"),
								fieldWithPath("dogs[].name").description("강아지 이름"),
								fieldWithPath("dogs[].breed").description("견종"),
								fieldWithPath("dogs[].breed.code").description("견종 코드. 직접 입력한 견종이면 입력한 이름"),
								fieldWithPath("dogs[].breed.label").description("견종 표시명. 직접 입력한 견종이면 입력한 이름"),
								fieldWithPath("dogs[].sex").description("성별(MALE, FEMALE)"),
								fieldWithPath("dogs[].birthDate").optional()
										.description("생년월일(yyyy-MM-dd). 나이 미상이면 null"),
								fieldWithPath("dogs[].age").optional()
										.description("생년월일로 계산한 만 나이. 나이 미상이면 null"),
								fieldWithPath("dogs[].weightKg").description("몸무게(kg)"),
								fieldWithPath("dogs[].status").description("선택 상태(SELECTED, UNSELECTED). 사용자당 SELECTED는 한 마리"),
								fieldWithPath("dogs[].profileImageUrl")
										.description("프로필 이미지 공개 URL. 등록하지 않았으면 빈 문자열"),
								fieldWithPath("dogs[].expectation").description("교육 기대 사항. 입력하지 않았으면 빈 문자열"),
								fieldWithPath("dogs[].personalities[]").description("성격 목록. 선언 순 정렬, 없으면 빈 배열"),
								fieldWithPath("dogs[].personalities[].code").description("성격 코드"),
								fieldWithPath("dogs[].personalities[].label").description("성격 표시명")
						)
				));
	}

	@Test
	void 강아지가_없으면_빈_배열과_200을_반환한다() throws Exception {
		given(dogProfileFinder.findDogs(42L)).willReturn(List.of());

		mockMvc.perform(get("/api/dogs").principal(CURRENT_USER))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.dogs").isArray())
				.andExpect(jsonPath("$.dogs").isEmpty());
	}

	@Test
	void 인증_주체에서_읽은_사용자로_목록_조회를_위임한다() throws Exception {
		given(dogProfileFinder.findDogs(42L)).willReturn(List.of());

		mockMvc.perform(get("/api/dogs").principal(CURRENT_USER))
				.andExpect(status().isOk());

		then(dogProfileFinder).should().findDogs(42L);
	}

	@Test
	void 인증_정보가_없으면_목록_조회는_401을_반환한다() throws Exception {
		mockMvc.perform(get("/api/dogs"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	@Test
	void 강아지_한_마리의_프로필을_반환한다() throws Exception {
		given(dogProfileFinder.findDog(42L, 10L)).willReturn(selectedDog(10L));

		mockMvc.perform(get("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.dogId").value(10))
				.andExpect(jsonPath("$.name").value("초코"))
				.andExpect(jsonPath("$.breed.code").value("POODLE"))
				.andExpect(jsonPath("$.breed.label").value("푸들"))
				.andExpect(jsonPath("$.sex").value("MALE"))
				.andExpect(jsonPath("$.birthDate").value("2024-03-01"))
				.andExpect(jsonPath("$.age").isNumber())
				.andExpect(jsonPath("$.weightKg").value(4.5))
				.andExpect(jsonPath("$.status").value("SELECTED"))
				.andExpect(jsonPath("$.profileImageUrl").value(IMAGE_URL))
				.andExpect(jsonPath("$.expectation").value(EXPECTATION))
				.andExpect(jsonPath("$.personalities[0].code").value("TIMID"))
				.andExpect(jsonPath("$.personalities[1].code").value("FRIENDLY"))
				.andDo(document("dog/detail",
						pathParameters(
								parameterWithName("dogId").description("조회할 강아지 ID")
						),
						responseFields(
								fieldWithPath("dogId").description("강아지 ID"),
								fieldWithPath("name").description("강아지 이름"),
								fieldWithPath("breed").description("견종"),
								fieldWithPath("breed.code").description("견종 코드. 직접 입력한 견종이면 입력한 이름"),
								fieldWithPath("breed.label").description("견종 표시명. 직접 입력한 견종이면 입력한 이름"),
								fieldWithPath("sex").description("성별(MALE, FEMALE)"),
								fieldWithPath("birthDate").optional()
										.description("생년월일(yyyy-MM-dd). 나이 미상이면 null"),
								fieldWithPath("age").optional()
										.description("생년월일로 계산한 만 나이. 나이 미상이면 null"),
								fieldWithPath("weightKg").description("몸무게(kg)"),
								fieldWithPath("status").description("선택 상태(SELECTED, UNSELECTED). 사용자당 SELECTED는 한 마리"),
								fieldWithPath("profileImageUrl")
										.description("프로필 이미지 공개 URL. 등록하지 않았으면 빈 문자열"),
								fieldWithPath("expectation").description("교육 기대 사항. 입력하지 않았으면 빈 문자열"),
								fieldWithPath("personalities[]").description("성격 목록. 선언 순 정렬, 없으면 빈 배열"),
								fieldWithPath("personalities[].code").description("성격 코드"),
								fieldWithPath("personalities[].label").description("성격 표시명")
						)
				));
	}

	@Test
	void 인증_주체에서_읽은_사용자와_경로의_강아지_ID로_단건_조회를_위임한다() throws Exception {
		given(dogProfileFinder.findDog(42L, 10L)).willReturn(selectedDog(10L));

		mockMvc.perform(get("/api/dogs/{dogId}", 10L).principal(CURRENT_USER))
				.andExpect(status().isOk());

		then(dogProfileFinder).should().findDog(42L, 10L);
	}

	@Test
	void 없거나_본인_소유가_아닌_강아지면_404와_에러_코드를_반환한다() throws Exception {
		given(dogProfileFinder.findDog(42L, 999L)).willThrow(new DogNotFoundException(999L));

		mockMvc.perform(get("/api/dogs/{dogId}", 999L)
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.code").value("DOG_NOT_FOUND"))
				.andExpect(jsonPath("$.detail").value("id가 999인 강아지를 찾을 수 없습니다."))
				.andDo(document("dog/detail-error",
						pathParameters(
								parameterWithName("dogId").description("조회할 강아지 ID")
						),
						responseFields(
								fieldWithPath("title").description("HTTP 상태 이름"),
								fieldWithPath("status").description("HTTP 상태 코드"),
								fieldWithPath("detail").description("사람이 읽을 수 있는 에러 설명"),
								fieldWithPath("instance").description("에러가 발생한 요청 경로"),
								fieldWithPath("code").description("클라이언트 분기용 에러 코드"),
								fieldWithPath("timestamp").description("에러 발생 시각(UTC)")
						)
				));
	}

	@Test
	void 인증_정보가_없으면_단건_조회는_401을_반환한다() throws Exception {
		mockMvc.perform(get("/api/dogs/{dogId}", 10L))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	@Test
	void 지정한_강아지의_id와_프로필_이미지_URL을_반환한다() throws Exception {
		given(dogProfileFinder.findDogOrSelected(42L, 10L)).willReturn(selectedDog(10L));

		mockMvc.perform(get("/api/dogs/profile/image")
						.queryParam("dogId", "10")
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.dogId").value(10))
				.andExpect(jsonPath("$.profileImageUrl").value(IMAGE_URL))
				.andDo(document("dog/profile-image",
						queryParameters(
								parameterWithName("dogId").optional()
										.description("조회할 강아지 ID. 생략하면 선택된 강아지")
						),
						responseFields(
								fieldWithPath("dogId").description("강아지 ID"),
								fieldWithPath("profileImageUrl")
										.description("강아지 프로필 이미지 공개 URL. 등록하지 않았으면 빈 문자열")
						)
				));
	}

	@Test
	void dogId를_생략하면_선택된_강아지의_프로필_이미지_조회를_위임한다() throws Exception {
		given(dogProfileFinder.findDogOrSelected(42L, null)).willReturn(selectedDog(10L));

		mockMvc.perform(get("/api/dogs/profile/image").principal(CURRENT_USER))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.dogId").value(10));

		then(dogProfileFinder).should().findDogOrSelected(42L, null);
	}

	@Test
	void 프로필_이미지가_없는_강아지는_빈_문자열과_200을_반환한다() throws Exception {
		given(dogProfileFinder.findDogOrSelected(42L, null)).willReturn(selectedDogWithoutImage(10L));

		mockMvc.perform(get("/api/dogs/profile/image").principal(CURRENT_USER))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.dogId").value(10))
				.andExpect(jsonPath("$.profileImageUrl").value(""));
	}

	@Test
	void 선택된_강아지가_없으면_404와_에러_코드를_반환한다() throws Exception {
		given(dogProfileFinder.findDogOrSelected(42L, null)).willThrow(new DogNotFoundException());

		mockMvc.perform(get("/api/dogs/profile/image")
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.code").value("DOG_NOT_FOUND"))
				.andExpect(jsonPath("$.detail").value("선택된 강아지를 찾을 수 없습니다."))
				.andDo(document("dog/profile-image-error",
						responseFields(
								fieldWithPath("title").description("HTTP 상태 이름"),
								fieldWithPath("status").description("HTTP 상태 코드"),
								fieldWithPath("detail").description("사람이 읽을 수 있는 에러 설명"),
								fieldWithPath("instance").description("에러가 발생한 요청 경로"),
								fieldWithPath("code").description("클라이언트 분기용 에러 코드"),
								fieldWithPath("timestamp").description("에러 발생 시각(UTC)")
						)
				));
	}

	@Test
	void 인증_정보가_없으면_프로필_이미지_조회는_401을_반환한다() throws Exception {
		mockMvc.perform(get("/api/dogs/profile/image"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	@Test
	void 강아지_프로필_이미지_업로드_URL을_발급한다() throws Exception {
		given(dogProfileImageUploadUrlIssuer.issue(42L, "image/jpeg"))
				.willReturn(new MediaUploadUrlResult(UPLOAD_URL, NEW_IMAGE_URL, "images/dog-profile/42/b.jpg", 600L));

		mockMvc.perform(post("/api/dogs/profile/image/presigned-urls")
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content(IMAGE_UPLOAD_URL_BODY))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.uploadUrl").value(UPLOAD_URL))
				.andExpect(jsonPath("$.publicUrl").value(NEW_IMAGE_URL))
				.andExpect(jsonPath("$.expiresInSeconds").value(600))
				.andExpect(jsonPath("$.objectKey").doesNotExist())
				.andDo(document("dog/profile-image-upload-url",
						requestFields(
								fieldWithPath("contentType").description(
										"필수 입력. 업로드할 이미지의 Content-Type. `image/jpeg`, `image/png`, `image/webp`만 지원")
						),
						responseFields(
								fieldWithPath("uploadUrl").description(
										"이미지를 PUT할 presigned URL. 요청한 Content-Type과 동일하게 업로드해야 한다"),
								fieldWithPath("publicUrl").description(
										"업로드 완료 후 이미지가 공개되는 URL. 강아지 등록·수정, 온보딩 완료 요청에 이 값을 담는다"),
								fieldWithPath("expiresInSeconds").description("uploadUrl의 유효 시간(초)")
						)
				));
	}

	@Test
	void 지원하지_않는_이미지_형식이면_업로드_URL_발급은_400을_반환한다() throws Exception {
		given(dogProfileImageUploadUrlIssuer.issue(42L, "image/gif")).willThrow(new UnsupportedImageTypeException("image/gif"));

		mockMvc.perform(post("/api/dogs/profile/image/presigned-urls")
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content(IMAGE_UPLOAD_URL_BODY.replace("image/jpeg", "image/gif")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("MEDIA_UNSUPPORTED_IMAGE_TYPE"))
				.andDo(document("dog/profile-image-upload-url-error",
						responseFields(
								fieldWithPath("title").description("HTTP 상태 이름"),
								fieldWithPath("status").description("HTTP 상태 코드"),
								fieldWithPath("detail").description("사람이 읽을 수 있는 에러 설명"),
								fieldWithPath("instance").description("에러가 발생한 요청 경로"),
								fieldWithPath("code").description("클라이언트 분기용 에러 코드"),
								fieldWithPath("timestamp").description("에러 발생 시각(UTC)")
						)
				));
	}

	@Test
	void 이미지_contentType이_비어_있으면_업로드_URL_발급은_검증에_실패한다() throws Exception {
		mockMvc.perform(post("/api/dogs/profile/image/presigned-urls")
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(IMAGE_UPLOAD_URL_BODY.replace("image/jpeg", "")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.errors[0].field").value("contentType"));
	}

	@Test
	void 소유_강아지의_프로필을_전체_교체하고_수정된_프로필을_반환한다() throws Exception {
		given(dogRegister.update(eq(42L), eq(10L), any(DogProfileUpdateRequest.class))).willReturn(updatedDog(10L));

		mockMvc.perform(put("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content(UPDATE_BODY))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.dogId").value(10))
				.andExpect(jsonPath("$.name").value("보리"))
				.andExpect(jsonPath("$.breed.code").value("MALTESE"))
				.andExpect(jsonPath("$.breed.label").value("말티즈"))
				.andExpect(jsonPath("$.sex").value("FEMALE"))
				.andExpect(jsonPath("$.birthDate").value("2023-01-15"))
				.andExpect(jsonPath("$.age").isNumber())
				.andExpect(jsonPath("$.weightKg").value(3.2))
				.andExpect(jsonPath("$.status").value("SELECTED"))
				.andExpect(jsonPath("$.profileImageUrl").value(NEW_IMAGE_URL))
				.andExpect(jsonPath("$.expectation").value(NEW_EXPECTATION))
				.andExpect(jsonPath("$.personalities[0].code").value("TIMID"))
				.andExpect(jsonPath("$.personalities[1].code").value("LIVELY"))
				.andDo(document("dog/update",
						pathParameters(
								parameterWithName("dogId").description("수정할 강아지 ID")
						),
						requestFields(
								fieldWithPath("name").description("필수 입력. 강아지 이름(최대 12자)"),
								fieldWithPath("breed").description(
										"필수 입력. 견종 코드(온보딩 메타데이터 breeds의 code). 목록에 없는 견종은 견종 이름을 직접 입력(최대 30자)"),
								fieldWithPath("sex").description("필수 입력. 성별(MALE, FEMALE)"),
								fieldWithPath("birthDate").optional()
										.description("생년월일(yyyy-MM-dd, 한국 시간 기준 오늘까지). 나이 미상이면 생략하거나 null"),
								fieldWithPath("weightKg").description("필수 입력. 몸무게(kg, 양수)"),
								fieldWithPath("personalities").optional()
										.description("성격 코드 목록(온보딩 메타데이터 personalities의 code). 생략하거나 null이면 빈 목록으로 저장"),
								fieldWithPath("profileImageUrl").optional()
										.description("프로필 이미지 공개 URL(최대 550자). 생략하거나 null이면 빈 문자열로 저장"),
								fieldWithPath("expectation").optional()
										.description("교육 기대 사항(최대 500자). 생략하거나 null이면 빈 문자열로 저장")
						),
						responseFields(
								fieldWithPath("dogId").description("강아지 ID"),
								fieldWithPath("name").description("강아지 이름"),
								fieldWithPath("breed").description("견종"),
								fieldWithPath("breed.code").description("견종 코드. 직접 입력한 견종이면 입력한 이름"),
								fieldWithPath("breed.label").description("견종 표시명. 직접 입력한 견종이면 입력한 이름"),
								fieldWithPath("sex").description("성별(MALE, FEMALE)"),
								fieldWithPath("birthDate").optional()
										.description("생년월일(yyyy-MM-dd). 나이 미상이면 null"),
								fieldWithPath("age").optional()
										.description("생년월일로 계산한 만 나이. 나이 미상이면 null"),
								fieldWithPath("weightKg").description("몸무게(kg)"),
								fieldWithPath("status").description("선택 상태(SELECTED, UNSELECTED). 수정으로 바뀌지 않음"),
								fieldWithPath("profileImageUrl")
										.description("프로필 이미지 공개 URL. 등록하지 않았으면 빈 문자열"),
								fieldWithPath("expectation").description("교육 기대 사항. 입력하지 않았으면 빈 문자열"),
								fieldWithPath("personalities[]").description("성격 목록. 선언 순 정렬, 없으면 빈 배열"),
								fieldWithPath("personalities[].code").description("성격 코드"),
								fieldWithPath("personalities[].label").description("성격 표시명")
						)
				));
	}

	@Test
	void 인증_주체와_경로의_강아지_ID_요청_본문으로_수정을_위임한다() throws Exception {
		given(dogRegister.update(eq(42L), eq(10L), any(DogProfileUpdateRequest.class))).willReturn(updatedDog(10L));

		mockMvc.perform(put("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(UPDATE_BODY))
				.andExpect(status().isOk());

		then(dogRegister).should().update(42L, 10L, new DogProfileUpdateRequest("보리",
				"MALTESE", "FEMALE", LocalDate.of(2023, 1, 15), new BigDecimal("3.2"),
				Set.of("TIMID", "LIVELY"), NEW_IMAGE_URL, NEW_EXPECTATION));
	}

	@Test
	void 성격을_생략하면_빈_성격으로_수정을_위임한다() throws Exception {
		given(dogRegister.update(eq(42L), eq(10L), any(DogProfileUpdateRequest.class))).willReturn(updatedDog(10L));

		mockMvc.perform(put("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(UPDATE_BODY.replace("\"personalities\": [\"TIMID\", \"LIVELY\"],", "")))
				.andExpect(status().isOk());

		then(dogRegister).should().update(42L, 10L, new DogProfileUpdateRequest("보리",
				"MALTESE", "FEMALE", LocalDate.of(2023, 1, 15), new BigDecimal("3.2"),
				null, NEW_IMAGE_URL, NEW_EXPECTATION));
	}

	@Test
	void 목록에_없는_견종_이름으로_수정하면_직접_입력한_견종으로_수정을_위임한다() throws Exception {
		given(dogRegister.update(eq(42L), eq(10L), any(DogProfileUpdateRequest.class)))
				.willReturn(customBreedDog(10L));

		mockMvc.perform(put("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(UPDATE_BODY.replace("\"MALTESE\"", "\"삽살개\"")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.breed.code").value("삽살개"))
				.andExpect(jsonPath("$.breed.label").value("삽살개"));

		ArgumentCaptor<DogProfileUpdateRequest> captor = ArgumentCaptor.forClass(DogProfileUpdateRequest.class);
		then(dogRegister).should().update(eq(42L), eq(10L), captor.capture());
		assertThat(captor.getValue().breed()).isEqualTo("삽살개");
	}

	@Test
	void 견종이_30자를_넘으면_수정은_검증에_실패한다() throws Exception {
		String longBreed = "가".repeat(31);

		mockMvc.perform(put("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(UPDATE_BODY.replace("\"MALTESE\"", "\"" + longBreed + "\"")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.errors[0].field").value("breed"));

		then(dogRegister).shouldHaveNoInteractions();
	}

	@Test
	void 이름이_12자이면_강아지_프로필을_수정할_수_있다() throws Exception {
		String request = UPDATE_BODY.replace(
				"\"name\": \"보리\"",
				"\"name\": \"" + "가".repeat(12) + "\"");
		given(dogRegister.update(eq(42L), eq(10L),
				any(DogProfileUpdateRequest.class)))
				.willReturn(updatedDog(10L));

		mockMvc.perform(put("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(request))
				.andExpect(status().isOk());
	}

	@Test
	void 이름이_12자를_넘으면_수정은_검증에_실패한다() throws Exception {
		String request = UPDATE_BODY.replace(
				"\"name\": \"보리\"",
				"\"name\": \"" + "가".repeat(13) + "\"");

		mockMvc.perform(put("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(request))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.errors[0].field").value("name"));

		then(dogRegister).shouldHaveNoInteractions();
	}

	@Test
	void 이름이_비어_있으면_수정은_검증에_실패한다() throws Exception {
		mockMvc.perform(put("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(UPDATE_BODY.replace("\"보리\"", "\" \"")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.errors[0].field").value("name"));

		then(dogRegister).shouldHaveNoInteractions();
	}

	@Test
	void 생년월일이_오늘이면_수정할_수_있다() throws Exception {
		String today = LocalDate.now(SEOUL).toString();
		given(dogRegister.update(eq(42L), eq(10L), any(DogProfileUpdateRequest.class))).willReturn(updatedDog(10L));

		mockMvc.perform(put("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(UPDATE_BODY.replace("2023-01-15", today)))
				.andExpect(status().isOk());
	}

	@Test
	void 생년월일이_내일이면_수정은_검증에_실패한다() throws Exception {
		String tomorrow = LocalDate.now(SEOUL).plusDays(1).toString();

		mockMvc.perform(put("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.contentType(MediaType.APPLICATION_JSON)
						.content(UPDATE_BODY.replace("2023-01-15", tomorrow)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.errors[0].field").value("birthDate"));

		then(dogRegister).shouldHaveNoInteractions();
	}

	@Test
	void 없거나_본인_소유가_아닌_강아지를_수정하면_404와_에러_코드를_반환한다() throws Exception {
		given(dogRegister.update(eq(42L), eq(999L), any(DogProfileUpdateRequest.class)))
				.willThrow(new DogNotFoundException(999L));

		mockMvc.perform(put("/api/dogs/{dogId}", 999L)
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content(UPDATE_BODY))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.code").value("DOG_NOT_FOUND"))
				.andExpect(jsonPath("$.detail").value("id가 999인 강아지를 찾을 수 없습니다."))
				.andDo(document("dog/update-error",
						pathParameters(
								parameterWithName("dogId").description("수정할 강아지 ID")
						),
						responseFields(
								fieldWithPath("title").description("HTTP 상태 이름"),
								fieldWithPath("status").description("HTTP 상태 코드"),
								fieldWithPath("detail").description("사람이 읽을 수 있는 에러 설명"),
								fieldWithPath("instance").description("에러가 발생한 요청 경로"),
								fieldWithPath("code").description("클라이언트 분기용 에러 코드"),
								fieldWithPath("timestamp").description("에러 발생 시각(UTC)")
						)
				));
	}

	@Test
	void 인증_정보가_없으면_수정은_401을_반환한다() throws Exception {
		mockMvc.perform(put("/api/dogs/{dogId}", 10L)
						.contentType(MediaType.APPLICATION_JSON)
						.content(UPDATE_BODY))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	@Test
	void 소유_강아지를_삭제하면_204를_반환한다() throws Exception {
		mockMvc.perform(delete("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isNoContent())
				.andDo(document("dog/delete",
						pathParameters(
								parameterWithName("dogId").description("삭제할 강아지 ID")
						)
				));
	}

	@Test
	void 인증_주체와_경로의_강아지_ID로_삭제를_위임한다() throws Exception {
		mockMvc.perform(delete("/api/dogs/{dogId}", 10L).principal(CURRENT_USER))
				.andExpect(status().isNoContent());

		then(dogProfileDeleter).should().delete(42L, 10L);
	}

	@Test
	void 없거나_본인_소유가_아닌_강아지를_삭제하면_404와_에러_코드를_반환한다() throws Exception {
		willThrow(new DogNotFoundException(999L)).given(dogProfileDeleter).delete(42L, 999L);

		mockMvc.perform(delete("/api/dogs/{dogId}", 999L)
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.code").value("DOG_NOT_FOUND"))
				.andExpect(jsonPath("$.detail").value("id가 999인 강아지를 찾을 수 없습니다."))
				.andDo(document("dog/delete-error",
						pathParameters(
								parameterWithName("dogId").description("삭제할 강아지 ID")
						),
						responseFields(
								fieldWithPath("title").description("HTTP 상태 이름"),
								fieldWithPath("status").description("HTTP 상태 코드"),
								fieldWithPath("detail").description("사람이 읽을 수 있는 에러 설명"),
								fieldWithPath("instance").description("에러가 발생한 요청 경로"),
								fieldWithPath("code").description("클라이언트 분기용 에러 코드"),
								fieldWithPath("timestamp").description("에러 발생 시각(UTC)")
						)
				));
	}

	@Test
	void 마지막_강아지를_삭제하면_409와_에러_코드를_반환한다() throws Exception {
		willThrow(new LastDogNotDeletableException()).given(dogProfileDeleter).delete(42L, 10L);

		mockMvc.perform(delete("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.code").value("DOG_LAST_DOG_NOT_DELETABLE"))
				.andExpect(jsonPath("$.detail").value("마지막 강아지는 삭제할 수 없습니다."))
				.andDo(document("dog/delete-last-dog-error",
						pathParameters(
								parameterWithName("dogId").description("삭제할 강아지 ID")
						),
						responseFields(
								fieldWithPath("title").description("HTTP 상태 이름"),
								fieldWithPath("status").description("HTTP 상태 코드"),
								fieldWithPath("detail").description("사람이 읽을 수 있는 에러 설명"),
								fieldWithPath("instance").description("에러가 발생한 요청 경로"),
								fieldWithPath("code").description("클라이언트 분기용 에러 코드"),
								fieldWithPath("timestamp").description("에러 발생 시각(UTC)")
						)
				));
	}

	@Test
	void 선택된_강아지를_삭제하면_409와_에러_코드를_반환한다() throws Exception {
		willThrow(new SelectedDogNotDeletableException()).given(dogProfileDeleter).delete(42L, 10L);

		mockMvc.perform(delete("/api/dogs/{dogId}", 10L)
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.code").value("DOG_SELECTED_DOG_NOT_DELETABLE"))
				.andExpect(jsonPath("$.detail").value("선택된 강아지는 삭제할 수 없습니다."))
				.andDo(document("dog/delete-selected-dog-error",
						pathParameters(
								parameterWithName("dogId").description("삭제할 강아지 ID")
						),
						responseFields(
								fieldWithPath("title").description("HTTP 상태 이름"),
								fieldWithPath("status").description("HTTP 상태 코드"),
								fieldWithPath("detail").description("사람이 읽을 수 있는 에러 설명"),
								fieldWithPath("instance").description("에러가 발생한 요청 경로"),
								fieldWithPath("code").description("클라이언트 분기용 에러 코드"),
								fieldWithPath("timestamp").description("에러 발생 시각(UTC)")
						)
				));
	}

	@Test
	void 인증_정보가_없으면_삭제는_401을_반환한다() throws Exception {
		mockMvc.perform(delete("/api/dogs/{dogId}", 10L))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

		then(dogProfileDeleter).shouldHaveNoInteractions();
	}

	@Test
	void 소유_강아지를_선택하면_204를_반환한다() throws Exception {
		mockMvc.perform(put("/api/dogs/{dogId}/selection", 10L)
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isNoContent())
				.andDo(document("dog/select",
						pathParameters(
								parameterWithName("dogId").description("선택할 강아지 ID")
						)
				));
	}

	@Test
	void 인증_주체와_경로의_강아지_ID로_선택을_위임한다() throws Exception {
		mockMvc.perform(put("/api/dogs/{dogId}/selection", 10L).principal(CURRENT_USER))
				.andExpect(status().isNoContent());

		then(dogRegister).should().select(42L, 10L);
	}

	@Test
	void 없거나_본인_소유가_아닌_강아지를_선택하면_404와_에러_코드를_반환한다() throws Exception {
		willThrow(new DogNotFoundException(999L)).given(dogRegister).select(42L, 999L);

		mockMvc.perform(put("/api/dogs/{dogId}/selection", 999L)
						.principal(CURRENT_USER)
						.header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.code").value("DOG_NOT_FOUND"))
				.andExpect(jsonPath("$.detail").value("id가 999인 강아지를 찾을 수 없습니다."))
				.andDo(document("dog/select-error",
						pathParameters(
								parameterWithName("dogId").description("선택할 강아지 ID")
						),
						responseFields(
								fieldWithPath("title").description("HTTP 상태 이름"),
								fieldWithPath("status").description("HTTP 상태 코드"),
								fieldWithPath("detail").description("사람이 읽을 수 있는 에러 설명"),
								fieldWithPath("instance").description("에러가 발생한 요청 경로"),
								fieldWithPath("code").description("클라이언트 분기용 에러 코드"),
								fieldWithPath("timestamp").description("에러 발생 시각(UTC)")
						)
				));
	}

	@Test
	void 인증_정보가_없으면_선택은_401을_반환한다() throws Exception {
		mockMvc.perform(put("/api/dogs/{dogId}/selection", 10L))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

		then(dogRegister).shouldHaveNoInteractions();
	}

	private Dog selectedDog(Long id) {
		Dog dog = Dog.register(new DogRegisterCommand(42L, "초코", Breed.of(RegisteredBreed.POODLE), DogSex.MALE,
				LocalDate.of(2024, 3, 1), new BigDecimal("4.50"), IMAGE_URL, EXPECTATION));
		dog.select();
		dog.changePersonalities(Set.of(Personality.FRIENDLY, Personality.TIMID));
		ReflectionTestUtils.setField(dog, "id", id);
		return dog;
	}

	private Dog selectedDogWithoutImage(Long id) {
		Dog dog = Dog.register(new DogRegisterCommand(42L, "초코", Breed.of(RegisteredBreed.POODLE), DogSex.MALE,
				LocalDate.of(2024, 3, 1), new BigDecimal("4.50"), null, EXPECTATION));
		dog.select();
		ReflectionTestUtils.setField(dog, "id", id);
		return dog;
	}

	private Dog updatedDog(Long id) {
		Dog dog = Dog.register(new DogRegisterCommand(42L, "보리", Breed.of(RegisteredBreed.MALTESE), DogSex.FEMALE,
				LocalDate.of(2023, 1, 15), new BigDecimal("3.20"), NEW_IMAGE_URL, NEW_EXPECTATION));
		dog.select();
		dog.changePersonalities(Set.of(Personality.TIMID, Personality.LIVELY));
		ReflectionTestUtils.setField(dog, "id", id);
		return dog;
	}

	private Dog customBreedDog(Long id) {
		Dog dog = Dog.register(new DogRegisterCommand(42L, "초코", Breed.from("삽살개"), DogSex.MALE,
				LocalDate.of(2024, 3, 1), new BigDecimal("4.50"), IMAGE_URL, EXPECTATION));
		dog.select();
		ReflectionTestUtils.setField(dog, "id", id);
		return dog;
	}

	private Dog unselectedDog(Long id) {
		Dog dog = Dog.register(new DogRegisterCommand(42L, "보리", Breed.of(RegisteredBreed.MALTESE), DogSex.FEMALE,
				null, new BigDecimal("3.20"), "", null));
		ReflectionTestUtils.setField(dog, "id", id);
		return dog;
	}
}
