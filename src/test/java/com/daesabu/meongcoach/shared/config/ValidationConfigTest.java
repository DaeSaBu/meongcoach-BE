package com.daesabu.meongcoach.shared.config;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Configuration;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

class ValidationConfigTest {

	@Test
	void 날짜_검증은_한국_시간을_기준으로_한다() {
		Configuration<?> configuration = Validation.byDefaultProvider().configure();

		new ValidationConfig().seoulClockCustomizer().customize(configuration);

		try (ValidatorFactory factory = configuration.buildValidatorFactory()) {
			assertThat(factory.getClockProvider().getClock().getZone()).isEqualTo(ZoneId.of("Asia/Seoul"));
		}
	}
}
