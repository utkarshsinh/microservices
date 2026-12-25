package com.in28minutes.microservices.currencyexchangeservice;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = {
		"server.address=127.0.0.1",
		"spring.cloud.config.enabled=false",
		"eureka.client.enabled=false"
})
class CurrencyExchangeServiceApplicationTests {

	@Autowired
	private TestRestTemplate client;

	@Test
	void returnsSeededExchangeRate() {
		var response = client.getForEntity("/currency-exchange/from/USD/to/INR", CurrencyExchange.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		CurrencyExchange rate = response.getBody();
		assertThat(rate).isNotNull();
		assertThat(rate.getFrom()).isEqualTo("USD");
		assertThat(rate.getTo()).isEqualTo("INR");
		assertThat(rate.getConversionMultiple()).isEqualByComparingTo("65");
	}

	@Test
	void returnsNotFoundWhenReverseRateIsMissing() {
		var response = client.getForEntity("/currency-exchange/from/INR/to/USD", String.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
	}
}
