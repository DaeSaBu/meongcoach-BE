package com.daesabu.meongcoach.walk.adapter.webapi;

import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;

import java.util.ArrayList;
import java.util.List;
import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;

final class WalkDocs {

	private WalkDocs() {
	}

	static List<FieldDescriptor> dogFields(String prefix) {
		return List.of(
				fieldWithPath(prefix + "id").description("강아지 ID"),
				fieldWithPath(prefix + "name").description("강아지 이름"),
				fieldWithPath(prefix + "breedName").description("견종 표시 이름"),
				fieldWithPath(prefix + "age").type(JsonFieldType.NUMBER).optional().description("나이(살). 생년월일이 없으면 null"),
				fieldWithPath(prefix + "weightKg").type(JsonFieldType.NUMBER).optional().description("몸무게(kg). 없으면 null"),
				fieldWithPath(prefix + "sex").description("성별. MALE, FEMALE"),
				fieldWithPath(prefix + "profileImageUrl").type(JsonFieldType.STRING).optional()
						.description("강아지 사진 URL. 사진이 없으면 null"),
				fieldWithPath(prefix + "personalities").description("성격 코드 목록"));
	}

	static List<FieldDescriptor> cardFields(String prefix) {
		List<FieldDescriptor> fields = new ArrayList<>(List.of(
				fieldWithPath(prefix + "profileId").description("산책 친구 프로필 ID"),
				fieldWithPath(prefix + "type").description("친구 종류. MENTOR(산책 선배), PEER(같이 연습)"),
				fieldWithPath(prefix + "dog").description("강아지 요약"),
				fieldWithPath(prefix + "ownerNickname").description("보호자 닉네임"),
				fieldWithPath(prefix + "dong").description("동 이름"),
				fieldWithPath(prefix + "sameDong").description("나와 같은 동이면 true(같은 동네), 아니면 근처 동네"),
				fieldWithPath(prefix + "timeSlots").description(
						"산책 시간대. WEEKDAY_MORNING, WEEKDAY_EVENING, WEEKEND_MORNING, WEEKEND_AFTERNOON. 빈 배열이면 모든 시간"),
				fieldWithPath(prefix + "reasons").description("추천 이유. 최대 3개, 앞의 것이 대표 이유"),
				fieldWithPath(prefix + "liked").description("내가 관심(하트)을 표시했는지"),
				fieldWithPath(prefix + "likeCount").description("관심 수")));
		fields.addAll(dogFields(prefix + "dog."));
		return fields;
	}

	static FieldDescriptor[] problemFields() {
		return new FieldDescriptor[] {
				fieldWithPath("title").description("HTTP 상태 이름"),
				fieldWithPath("status").description("HTTP 상태 코드"),
				fieldWithPath("detail").description("사람이 읽을 수 있는 에러 설명"),
				fieldWithPath("instance").description("에러가 발생한 요청 경로"),
				fieldWithPath("code").description("클라이언트 분기용 에러 코드"),
				fieldWithPath("timestamp").description("에러 발생 시각(UTC)")
		};
	}

	static List<FieldDescriptor> neighborhoodFields(String prefix) {
		return List.of(
				fieldWithPath(prefix + "sido").description("시도"),
				fieldWithPath(prefix + "sigungu").description("시군구"),
				fieldWithPath(prefix + "dong").description("동"),
				fieldWithPath(prefix + "verifiedAt").description("마지막으로 인증한 시각(서버 기준)"),
				fieldWithPath(prefix + "expiresAt").description("인증이 만료되는 시각. 인증 시각 + 30일"),
				fieldWithPath(prefix + "expired").description("지금 만료됐는지. 만료되면 다른 사람의 추천 목록에서 빠진다"),
				fieldWithPath(prefix + "verifiedCount").description("같은 동에서 연속으로 인증한 횟수. 동네가 바뀌면 1"));
	}
}
