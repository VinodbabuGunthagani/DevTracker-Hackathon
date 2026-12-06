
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

	// Existing method: Used for roadmap generation
	public String generateContent(String prompt) {
		return callGemini(prompt);
	}

	// New method: Used for HTML lesson generation
	public String generateHtmlContent(String prompt) {

		String html = callGemini(prompt).trim();

		// Remove Markdown code fences if Gemini adds them
		if (html.startsWith("```html")) {
			html = html.substring(7);
		} else if (html.startsWith("```")) {
			html = html.substring(3);
		}

		if (html.endsWith("```")) {
			html = html.substring(0, html.length() - 3);
		}

		return html.trim();
	}

	// Common Gemini API request
	private String callGemini(String prompt) {

		try {
			Map<String, Object> request = Map.of("contents",
					new Object[] { Map.of("parts", new Object[] { Map.of("text", prompt) }) });

			String response = restClient.post().uri(GEMINI_URL).body(request).retrieve().body(String.class);

			JsonNode root = objectMapper.readTree(response);

			String generatedText = root.path("candidates").path(0).path("content").path("parts").path(0).path("text")
					.asText();

			if (generatedText == null || generatedText.isBlank()) {
				throw new RuntimeException("Gemini returned an empty response.");
			}

			return generatedText;

		} catch (Exception e) {
			throw new RuntimeException("Gemini API error: " + e.getMessage(), e);
		}
	}
}
