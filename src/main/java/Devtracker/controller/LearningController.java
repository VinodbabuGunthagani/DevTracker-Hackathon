
package Devtracker.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import Devtracker.dto.LearningRequest;
import Devtracker.service.LearningService;

@RestController
@RequestMapping("/api/learning")
public class LearningController {

	private final LearningService learningService;

	public LearningController(LearningService learningService) {
		this.learningService = learningService;
	}

	@PostMapping(value = "/generate", produces = MediaType.TEXT_HTML_VALUE)
	public String generateLesson(@RequestBody LearningRequest request) {
		return learningService.generateLesson(request);
	}

	@GetMapping(value = "/retrieve", produces = MediaType.TEXT_HTML_VALUE)
	public ResponseEntity<String> retrieveLesson(@RequestParam String subject, @RequestParam String topic,
			@RequestParam String subtopic, @RequestParam(defaultValue = "Beginner") String currentLevel) {

		LearningRequest request = new LearningRequest();
		request.setSubject(subject);
		request.setTopic(topic);
		request.setSubtopic(subtopic);
		request.setCurrentLevel(currentLevel);

		String lesson = learningService.getCachedLesson(request);

		if (lesson == null) {
			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.ok(lesson);
	}
}
