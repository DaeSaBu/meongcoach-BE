package com.daesabu.meongcoach.walk.application.provided.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record WalkConversationOpenRequest(@NotNull @Positive Long profileId) {
}
