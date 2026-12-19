package com.daesabu.meongcoach.walk.domain.exception;

import com.daesabu.meongcoach.shared.exception.ErrorCode;

public enum WalkErrorCode implements ErrorCode {
	WALK_PROFILE_INVALID(400, "산책 프로필 입력값이 올바르지 않습니다."),
	WALK_FRIEND_FILTER_INVALID(400, "친구 찾기 필터가 올바르지 않습니다."),
	WALK_CHAT_MESSAGE_INVALID(400, "메시지는 1자 이상 1000자 이하로 보내 주세요."),
	WALK_CHAT_CURSOR_INVALID(400, "산책 메시지 커서가 올바르지 않습니다."),
	WALK_CHAT_ACCESS_DENIED(403, "산책 대화에 접근할 수 없습니다."),
	WALK_CHAT_BLOCKED(403, "차단 관계인 회원과는 대화할 수 없습니다."),
	WALK_PROFILE_NOT_FOUND(404, "산책 친구 프로필이 없습니다."),
	WALK_FRIEND_NOT_FOUND(404, "산책 친구를 찾을 수 없습니다."),
	WALK_NEIGHBORHOOD_NOT_FOUND(404, "동네 인증 기록이 없습니다."),
	WALK_PROFILE_NOT_ELIGIBLE(422, "산책 친구 프로필을 만들 수 없는 조건입니다."),
	WALK_NEIGHBORHOOD_NOT_VERIFIED(422, "동네 인증이 없거나 만료됐습니다.");

	private final int status;
	private final String message;

	WalkErrorCode(int status, String message) {
		this.status = status;
		this.message = message;
	}

	@Override
	public String code() {
		return name();
	}

	@Override
	public String message() {
		return message;
	}

	@Override
	public int status() {
		return status;
	}
}
