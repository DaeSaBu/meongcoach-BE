package com.daesabu.meongcoach.walk.domain;

import com.daesabu.meongcoach.shared.domain.BaseEntity;
import com.daesabu.meongcoach.walk.domain.exception.InvalidWalkProfileException;
import com.daesabu.meongcoach.walk.domain.exception.WalkProfileNotEligibleException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLRestriction;

@Getter
@Entity
@Table(name = "walk_profiles", indexes = {
		@Index(name = "uk_walk_profiles_active_user", columnList = "(user_id)", unique = true,
				options = "WHERE deleted_at IS NULL"),
		@Index(name = "idx_walk_profiles_district", columnList = "sido, sigungu")
})
@SQLRestriction("deleted_at IS NULL")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WalkProfile extends BaseEntity {

	public static final int MAX_INTRO_LENGTH = 60;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false)
	private Long dogId;

	@Column(nullable = false, length = MAX_INTRO_LENGTH)
	private String intro;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private MeetReaction meetReaction;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private FightHistory fightHistory;

	@Column(nullable = false)
	private boolean vaccinated;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private WalkWant want;

	@Column(nullable = false)
	private boolean mentor;

	@ElementCollection(fetch = FetchType.LAZY)
	@CollectionTable(
			name = "walk_profile_time_slots",
			joinColumns = @JoinColumn(name = "profile_id"),
			uniqueConstraints = @UniqueConstraint(name = "uk_walk_profile_time_slots",
					columnNames = {"profile_id", "time_slot"}))
	@Enumerated(EnumType.STRING)
	@Column(name = "time_slot", nullable = false, length = 20)
	private Set<WalkTimeSlot> timeSlots = new HashSet<>();

	@Embedded
	private Neighborhood neighborhood;

	@Column(nullable = false)
	private LocalDateTime safetyAgreedAt;

	private LocalDateTime deletedAt;

	private WalkProfile(Long userId) {
		this.userId = userId;
	}

	public static WalkProfile register(Long userId, WalkDog dog, WalkProfileCommand command) {
		WalkProfile profile = new WalkProfile(userId);
		profile.apply(dog, command);
		profile.safetyAgreedAt = LocalDateTime.now();
		return profile;
	}

	public void update(WalkDog dog, WalkProfileCommand command) {
		apply(dog, command);
	}

	public void delete() {
		this.deletedAt = LocalDateTime.now();
	}

	public boolean isDeleted() {
		return deletedAt != null;
	}

	public boolean isOwnedBy(Long userId) {
		return this.userId.equals(userId);
	}

	public FriendType friendType() {
		if (mentor && meetReaction.isSteady()) {
			return FriendType.MENTOR;
		}
		return FriendType.PEER;
	}

	public boolean sharesTimeSlotWith(WalkProfile other) {
		if (timeSlots.isEmpty() || other.timeSlots.isEmpty()) {
			return true;
		}
		return timeSlots.stream().anyMatch(other.timeSlots::contains);
	}

	private void apply(WalkDog dog, WalkProfileCommand command) {
		verifyEligible(dog, command);
		String intro = Objects.requireNonNullElse(command.intro(), "").strip();
		if (intro.length() > MAX_INTRO_LENGTH) {
			throw new InvalidWalkProfileException();
		}
		this.dogId = dog.id();
		this.intro = intro;
		this.meetReaction = command.meetReaction();
		this.fightHistory = command.fightHistory();
		this.vaccinated = command.vaccinated();
		this.want = command.want();
		this.mentor = command.mentor();
		this.timeSlots = copyOf(command.timeSlots());
		this.neighborhood = command.neighborhood();
	}

	private static void verifyEligible(WalkDog dog, WalkProfileCommand command) {
		if (command.fightHistory() == FightHistory.BITE || !command.vaccinated() || !command.safetyAgreed()
				|| dog.isRestrictedBreed()) {
			throw new WalkProfileNotEligibleException();
		}
	}

	private static Set<WalkTimeSlot> copyOf(Set<WalkTimeSlot> timeSlots) {
		if (timeSlots == null || timeSlots.isEmpty()) {
			return new HashSet<>();
		}
		return new HashSet<>(EnumSet.copyOf(timeSlots));
	}
}
