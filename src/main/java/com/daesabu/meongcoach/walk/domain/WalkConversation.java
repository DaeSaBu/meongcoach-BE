package com.daesabu.meongcoach.walk.domain;

import com.daesabu.meongcoach.shared.domain.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "walk_conversations",
		uniqueConstraints = @UniqueConstraint(name = "uk_walk_conversations_users",
				columnNames = {"user_a_id", "user_b_id"}),
		indexes = @Index(name = "idx_walk_conversations_user_b", columnList = "user_b_id"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WalkConversation extends BaseTimeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_a_id", nullable = false)
	private Long userAId;

	@Column(name = "user_b_id", nullable = false)
	private Long userBId;

	@Column(nullable = false)
	private LocalDateTime updatedAt;

	private WalkConversation(Long userAId, Long userBId, LocalDateTime now) {
		this.userAId = userAId;
		this.userBId = userBId;
		this.updatedAt = now;
	}

	public static WalkConversation between(Long userId, Long partnerId, LocalDateTime now) {
		if (userId < partnerId) {
			return new WalkConversation(userId, partnerId, now);
		}
		return new WalkConversation(partnerId, userId, now);
	}

	public boolean isParticipant(Long userId) {
		return userAId.equals(userId) || userBId.equals(userId);
	}

	public Long partnerOf(Long userId) {
		if (userAId.equals(userId)) {
			return userBId;
		}
		return userAId;
	}

	public void recordMessage(LocalDateTime sentAt) {
		this.updatedAt = sentAt;
	}
}
