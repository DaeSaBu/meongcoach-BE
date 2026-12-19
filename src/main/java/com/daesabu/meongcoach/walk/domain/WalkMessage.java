package com.daesabu.meongcoach.walk.domain;

import com.daesabu.meongcoach.shared.domain.BaseTimeEntity;
import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkMessageException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "walk_messages",
		uniqueConstraints = @UniqueConstraint(name = "uk_walk_messages_client_message",
				columnNames = "client_message_id"),
		indexes = @Index(name = "idx_walk_messages_conversation_cursor", columnList = "conversation_id, id"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WalkMessage extends BaseTimeEntity {

	public static final int MAX_CONTENT_LENGTH = 1000;
	private static final int PREVIEW_LENGTH = 100;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long conversationId;

	@Column(nullable = false)
	private Long senderId;

	@Column(nullable = false)
	private UUID clientMessageId;

	@Column(nullable = false, length = MAX_CONTENT_LENGTH)
	private String content;

	private WalkMessage(WalkMessageCommand command) {
		String content = Objects.requireNonNullElse(command.content(), "").strip();
		if (content.isEmpty() || content.length() > MAX_CONTENT_LENGTH) {
			throw new InvalidWalkMessageException();
		}
		this.conversationId = command.conversationId();
		this.senderId = command.senderId();
		this.clientMessageId = command.clientMessageId();
		this.content = content;
	}

	public static WalkMessage create(WalkMessageCommand command) {
		return new WalkMessage(command);
	}

	public boolean isSentBy(Long userId) {
		return senderId.equals(userId);
	}

	public WalkMessageSentEvent sentEvent(Long recipientId) {
		String preview = content.substring(0, Math.min(PREVIEW_LENGTH, content.length()));
		return new WalkMessageSentEvent(id, conversationId, senderId, recipientId, preview);
	}
}
