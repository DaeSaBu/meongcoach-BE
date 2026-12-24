package com.daesabu.meongcoach.walk.application.provided.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record WalkMessageRequest(@NotNull UUID clientMessageId, String content) {
}
