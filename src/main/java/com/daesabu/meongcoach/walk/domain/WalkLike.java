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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "walk_likes",
		uniqueConstraints = @UniqueConstraint(name = "uk_walk_likes_user_profile",
				columnNames = {"user_id", "profile_id"}),
		indexes = @Index(name = "idx_walk_likes_profile", columnList = "profile_id"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WalkLike extends BaseTimeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false)
	private Long profileId;
}
