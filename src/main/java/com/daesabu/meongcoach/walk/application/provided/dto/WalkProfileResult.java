package com.daesabu.meongcoach.walk.application.provided.dto;

import com.daesabu.meongcoach.walk.domain.WalkDog;
import com.daesabu.meongcoach.walk.domain.WalkProfile;

public record WalkProfileResult(WalkProfile profile, WalkDog dog) {
}
