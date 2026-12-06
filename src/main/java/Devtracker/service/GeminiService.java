
package Devtracker.service;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class GeminiService {

	private final RestClient restClient;
	private final ObjectMapper objectMapper;

	private static final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

	public GeminiService(RestClient geminiRestClient, ObjectMapper objectMapper) {
		this.restClient = geminiRestClient;
		this.objectMapper = objectMapper;
	}

	public String generateContent(String prompt) {
		try {
			Map<String, Object> request = Map.of("contents",
					new Object[] { Map.of("parts", new Object[] { Map.of("text", prompt) }) });

			String response = restClient.post().uri(GEMINI_URL).body(request).retrieve().body(String.class);

			JsonNode root = objectMapper.readTree(response);

			return root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText();

		} catch (Exception e) {
			throw new RuntimeException("Gemini API error: " + e.getMessage(), e);
		}
	}
}
