package com.daesabu.meongcoach.walk.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "walk_conversation_reads",
		uniqueConstraints = @UniqueConstraint(name = "uk_walk_conversation_reads",
				columnNames = {"conversation_id", "user_id"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WalkConversationRead {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long conversationId;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false)
	private Long lastReadMessageId;
}
