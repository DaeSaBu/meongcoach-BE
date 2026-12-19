package com.daesabu.meongcoach.walk.application;

import com.daesabu.meongcoach.notification.application.provided.EventNotificationDispatcher;
import com.daesabu.meongcoach.notification.application.provided.dto.EventNotificationDispatchRequest;
import com.daesabu.meongcoach.user.application.provided.UserFinder;
import com.daesabu.meongcoach.user.application.provided.UserProfileSummaryResult;
import com.daesabu.meongcoach.walk.domain.WalkMessageSentEvent;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class WalkChatNotificationService {

	private static final String DEFAULT_NICKNAME = "산책 친구";
	private static final String DEEP_LINK_PREFIX = "meongcoach://walk-chat/";

	private final EventNotificationDispatcher notifications;
	private final UserFinder userFinder;

	@TransactionalEventListener
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public void notifyMessage(WalkMessageSentEvent event) {
		try {
			String nickname = userFinder.findProfileSummaries(List.of(event.senderId())).profiles().stream()
					.findFirst()
					.map(UserProfileSummaryResult::nickname)
					.orElse(DEFAULT_NICKNAME);
			var request = new EventNotificationDispatchRequest("WALK_CHAT", "USERS", List.of(event.recipientId()),
					nickname + "님의 산책 메시지", event.preview(), DEEP_LINK_PREFIX + event.conversationId());
			notifications.dispatch(request);
		} catch (RuntimeException exception) {
			log.warn("산책 채팅 푸시 발송 실패: messageId={}, error={}",
					event.messageId(), exception.getClass().getSimpleName());
		}
	}
}
