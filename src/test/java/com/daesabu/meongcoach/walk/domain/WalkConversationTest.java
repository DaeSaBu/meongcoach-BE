package com.daesabu.meongcoach.walk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class WalkConversationTest {

	@Test
	void 두_회원_중_작은_ID를_a에_둔다() {
		WalkConversation conversation = WalkConversation.between(42L, 7L, LocalDateTime.now());

		assertThat(conversation.getUserAId()).isEqualTo(7L);
		assertThat(conversation.getUserBId()).isEqualTo(42L);
	}

	@Test
	void 참여자만_참여자로_판단하고_상대를_찾는다() {
		WalkConversation conversation = WalkConversation.between(7L, 42L, LocalDateTime.now());

		assertThat(conversation.isParticipant(7L)).isTrue();
		assertThat(conversation.isParticipant(42L)).isTrue();
		assertThat(conversation.isParticipant(99L)).isFalse();
		assertThat(conversation.partnerOf(7L)).isEqualTo(42L);
		assertThat(conversation.partnerOf(42L)).isEqualTo(7L);
	}

	@Test
	void 메시지를_기록하면_마지막_메시지_시각을_바꾼다() {
		WalkConversation conversation = WalkConversation.between(7L, 42L, LocalDateTime.parse("2026-12-01T00:00:00"));
		LocalDateTime sentAt = LocalDateTime.parse("2026-12-19T10:00:00");

		conversation.recordMessage(sentAt);

		assertThat(conversation.getUpdatedAt()).isEqualTo(sentAt);
	}
}
