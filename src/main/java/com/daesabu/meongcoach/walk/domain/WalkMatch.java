package com.daesabu.meongcoach.walk.domain;

import java.util.List;

public record WalkMatch(WalkFriend friend, FriendType type, boolean sameDong, List<String> reasons, boolean liked,
		int score) {
}
