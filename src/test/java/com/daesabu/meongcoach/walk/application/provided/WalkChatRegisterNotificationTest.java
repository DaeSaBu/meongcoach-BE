package com.daesabu.meongcoach.walk.application.provided;

import static com.daesabu.meongcoach.walk.application.provided.WalkMembers.MANGWON;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.daesabu.meongcoach.dog.application.required.DogRepository;
import com.daesabu.meongcoach.notification.application.required.DeviceInstallationRepository;
import com.daesabu.meongcoach.notification.application.required.NotificationEventSettingRepository;
import com.daesabu.meongcoach.notification.application.required.NotificationSender;
import com.daesabu.meongcoach.notification.domain.DeviceInstallation;
import com.daesabu.meongcoach.notification.domain.DeviceInstallationRegisterCommand;
import com.daesabu.meongcoach.notification.domain.DevicePlatform;
import com.daesabu.meongcoach.notification.domain.NotificationDelivery;
import com.daesabu.meongcoach.notification.domain.NotificationEventSetting;
import com.daesabu.meongcoach.notification.domain.NotificationEventType;
import com.daesabu.meongcoach.support.NonTransactionalApplicationTest;
import com.daesabu.meongcoach.user.application.required.UserRepository;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkConversationOpenRequest;
import com.daesabu.meongcoach.walk.application.provided.dto.WalkMessageRequest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@NonTransactionalApplicationTest
class WalkChatRegisterNotificationTest {

	@Autowired
	private WalkChatRegister register;

	@Autowired
	private WalkProfileRegister profileRegister;

	@Autowired
	private WalkNeighborhoodRegister neighborhoodRegister;

	@Autowired
	private UserRepository users;

	@Autowired
	private DogRepository dogs;

	@Autowired
	private DeviceInstallationRepository installations;

	@Autowired
	private NotificationEventSettingRepository settings;

	@Autowired
	private NotificationSender sender;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private PlatformTransactionManager transactions;

	private final List<Long> userIds = new ArrayList<>();

	private Long me;

	private Long partner;

	private Long conversationId;

	@BeforeEach
	void setUp() {
		when(sender.send(anyList())).thenReturn(new NotificationDelivery(1, 0, List.of()));
		new TransactionTemplate(transactions).executeWithoutResult(status -> {
			WalkMembers members = new WalkMembers(users, dogs, neighborhoodRegister, profileRegister);
			me = members.memberWithDog("보리맘");
			partner = members.memberWithDog("초코맘");
			userIds.add(me);
			userIds.add(partner);
			members.profile(me, MANGWON);
			Long partnerProfile = members.profile(partner, MANGWON).profile().getId();
			settings.save(NotificationEventSetting.create(partner, NotificationEventType.WALK_CHAT, true));
			installations.save(DeviceInstallation.register(partner,
					new DeviceInstallationRegisterCommand(UUID.randomUUID().toString(), DevicePlatform.IOS),
					Instant.now()));
			conversationId = register.open(me, new WalkConversationOpenRequest(partnerProfile)).conversation()
					.getId();
		});
	}

	@AfterEach
	void tearDown() {
		jdbc.update("DELETE FROM walk_conversation_reads");
		jdbc.update("DELETE FROM walk_messages");
		jdbc.update("DELETE FROM walk_conversations");
		jdbc.update("DELETE FROM walk_profile_time_slots");
		jdbc.update("DELETE FROM walk_profiles");
		jdbc.update("DELETE FROM walk_neighborhoods");
		new TransactionTemplate(transactions).executeWithoutResult(status -> userIds.forEach(id -> {
			installations.deleteAllByUserId(id);
			settings.deleteAllByUserId(id);
			dogs.deleteAll(dogs.findAllByUserIdOrderByIdAsc(id));
			users.deleteById(id);
		}));
	}

	@Test
	void 메시지가_커밋되면_상대에게_닉네임과_미리보기로_한_번_보낸다() {
		new TransactionTemplate(transactions).executeWithoutResult(status -> {
			register.send(me, conversationId, new WalkMessageRequest(UUID.randomUUID(), "토요일 아침에 걸을까요?"));
			verifyNoInteractions(sender);
		});

		verify(sender).send(argThat(messages -> messages.size() == 1
				&& messages.getFirst().type() == NotificationEventType.WALK_CHAT
				&& messages.getFirst().title().equals("보리맘님의 산책 메시지")
				&& messages.getFirst().body().equals("토요일 아침에 걸을까요?")
				&& messages.getFirst().deepLink().value().equals("meongcoach://walk-chat/" + conversationId)));
	}

	@Test
	void 롤백된_메시지는_보내지_않는다() {
		new TransactionTemplate(transactions).executeWithoutResult(status -> {
			register.send(me, conversationId, new WalkMessageRequest(UUID.randomUUID(), "롤백"));
			status.setRollbackOnly();
		});

		verifyNoInteractions(sender);
	}

	@Test
	void 같은_clientMessageId로_다시_보내면_다시_발송하지_않는다() {
		var request = new WalkMessageRequest(UUID.randomUUID(), "한 번만");

		register.send(me, conversationId, request);
		register.send(me, conversationId, request);

		verify(sender).send(anyList());
	}
}
