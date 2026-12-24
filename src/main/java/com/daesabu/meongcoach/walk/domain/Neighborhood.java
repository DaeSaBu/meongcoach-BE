package com.daesabu.meongcoach.walk.domain;

import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkProfileException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record Neighborhood(
		@Column(name = "sido", nullable = false, length = Neighborhood.MAX_LENGTH) String sido,
		@Column(name = "sigungu", nullable = false, length = Neighborhood.MAX_LENGTH) String sigungu,
		@Column(name = "dong", nullable = false, length = Neighborhood.MAX_LENGTH) String dong) {

	public static final int MAX_LENGTH = 30;

	public Neighborhood {
		sido = normalize(sido);
		sigungu = normalize(sigungu);
		dong = normalize(dong);
	}

	private static String normalize(String value) {
		if (value == null || value.isBlank()) {
			throw new InvalidWalkProfileException();
		}
		String stripped = value.strip();
		if (stripped.length() > MAX_LENGTH) {
			throw new InvalidWalkProfileException();
		}
		return stripped;
	}

	public boolean isSameDistrict(Neighborhood other) {
		return sido.equals(other.sido) && sigungu.equals(other.sigungu);
	}

	public boolean isSameDong(Neighborhood other) {
		return isSameDistrict(other) && dong.equals(other.dong);
	}
}
