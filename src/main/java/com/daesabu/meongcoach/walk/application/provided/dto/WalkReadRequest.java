package com.daesabu.meongcoach.walk.application.provided.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record WalkReadRequest(@NotNull @PositiveOrZero Long lastMessageId) {
}
