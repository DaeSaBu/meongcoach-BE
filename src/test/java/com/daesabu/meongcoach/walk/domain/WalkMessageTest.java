package com.daesabu.meongcoach.walk.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkMessageException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class WalkMessageTest {

	private static final UUID CLIENT_ID = UUID.fromString("cc23e1d4-c105-435e-9473-1f5e995967c1");

	@Test
	void 앞뒤_공백을_지운_본문으로_만든다() {
		WalkMessage message = WalkMessage.create(new WalkMessageCommand(3L, 42L, CLIENT_ID, "  같이 걸어요  "));

		assertThat(message.getContent()).isEqualTo("같이 걸어요");
		assertThat(message.getConversationId()).isEqualTo(3L);
		assertThat(message.getSenderId()).isEqualTo(42L);
		assertThat(message.getClientMessageId()).isEqualTo(CLIENT_ID);
	}

	@Test
	void 본문이_비었거나_1000자를_넘으면_거절한다() {
		assertThatThrownBy(() -> WalkMessage.create(new WalkMessageCommand(3L, 42L, CLIENT_ID, "  ")))
				.isInstanceOf(InvalidWalkMessageException.class);
		assertThatThrownBy(() -> WalkMessage.create(new WalkMessageCommand(3L, 42L, CLIENT_ID, null)))
				.isInstanceOf(InvalidWalkMessageException.class);
		assertThatThrownBy(() -> WalkMessage.create(new WalkMessageCommand(3L, 42L, CLIENT_ID, "가".repeat(1001))))
				.isInstanceOf(InvalidWalkMessageException.class);
	}

	@Test
	void 받는_사람과_미리보기를_담은_전송_이벤트를_만든다() {
		WalkMessage message = WalkMessage.create(new WalkMessageCommand(3L, 42L, CLIENT_ID, "가".repeat(120)));
		ReflectionTestUtils.setField(message, "id", 9L);

		WalkMessageSentEvent event = message.sentEvent(7L);

		assertThat(event.messageId()).isEqualTo(9L);
		assertThat(event.conversationId()).isEqualTo(3L);
		assertThat(event.senderId()).isEqualTo(42L);
		assertThat(event.recipientId()).isEqualTo(7L);
		assertThat(event.preview()).hasSize(100);
	}
}
