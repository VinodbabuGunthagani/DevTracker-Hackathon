
package Devtracker.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class GeminiConfig {

	@Bean
	public com.fasterxml.jackson.databind.ObjectMapper objectMapper() {
		return new com.fasterxml.jackson.databind.ObjectMapper();
	}

	@Value("${gemini.api.key}")
	private String apiKey;

	@Bean
	public RestClient geminiRestClient() {
		return RestClient.builder().defaultHeader("x-goog-api-key", apiKey)
				.defaultHeader("Content-Type", "application/json").build();
	}
}
