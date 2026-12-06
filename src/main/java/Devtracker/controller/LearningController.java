
package Devtracker.controller;

import org.springframework.http.MediaType;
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
}
