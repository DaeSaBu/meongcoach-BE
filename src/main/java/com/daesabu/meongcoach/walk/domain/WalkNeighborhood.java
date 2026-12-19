package com.daesabu.meongcoach.walk.domain;

import com.daesabu.meongcoach.shared.domain.BaseEntity;
import com.daesabu.meongcoach.walk.domain.exception.WalkNeighborhoodNotVerifiedException;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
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
@Table(name = "walk_neighborhoods",
		uniqueConstraints = @UniqueConstraint(name = "uk_walk_neighborhoods_user", columnNames = "user_id"),
		indexes = @Index(name = "idx_walk_neighborhoods_district", columnList = "sido, sigungu"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WalkNeighborhood extends BaseEntity {

	public static final int VALID_DAYS = 30;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Embedded
	private Neighborhood neighborhood;

	@Column(nullable = false)
	private LocalDateTime verifiedAt;

	@Column(nullable = false)
	private int verifiedCount;

	private WalkNeighborhood(Long userId, Neighborhood neighborhood, LocalDateTime verifiedAt) {
		this.userId = userId;
		this.neighborhood = neighborhood;
		this.verifiedAt = verifiedAt;
		this.verifiedCount = 1;
	}

	public static WalkNeighborhood verify(Long userId, Neighborhood neighborhood, LocalDateTime now) {
		return new WalkNeighborhood(userId, neighborhood, now);
	}

	public void reverify(Neighborhood neighborhood, LocalDateTime now) {
		this.verifiedAt = now;
		if (this.neighborhood.isSameDong(neighborhood)) {
			this.verifiedCount++;
			return;
		}
		this.neighborhood = neighborhood;
		this.verifiedCount = 1;
	}

	public LocalDateTime expiresAt() {
		return verifiedAt.plusDays(VALID_DAYS);
	}

	public boolean isExpired(LocalDateTime now) {
		return !now.isBefore(expiresAt());
	}

	public void requireVerified(LocalDateTime now) {
		if (isExpired(now)) {
			throw new WalkNeighborhoodNotVerifiedException();
		}
	}
}
