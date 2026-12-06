
package Devtracker.service;

import org.springframework.stereotype.Service;
import Devtracker.dto.RoadmapRequest;

@Service
public class RoadmapService {

	private final GeminiService geminiService;

	public RoadmapService(GeminiService geminiService) {
		this.geminiService = geminiService;
	}

	public String generateRoadmap(RoadmapRequest request) {

		String prompt = """
				You are an expert AI learning path designer.

				Create a personalized learning roadmap using these details:

				Learning Goal: %s
				Current Skill Level: %s
				Available Duration: %s
				Daily Study Hours: %s

				Requirements:
				1. Divide the roadmap into logical subjects or phases.
				2. Each subject must contain multiple topics.
				3. Each topic must contain multiple subtopics.
				4. Arrange everything in prerequisite order.
				5. Make the roadmap realistic for the available duration.
				6. Include practical projects and exercises where appropriate.

				Return ONLY valid JSON in this structure:

				{
				  "title": "Roadmap title",
				  "description": "Short description",
				  "duration": "Estimated duration",
				  "subjects": [
				    {
				      "name": "Subject name",
				      "description": "Subject description",
				      "topics": [
				        {
				          "name": "Topic name",
				          "subtopics": [
				            "Subtopic 1",
				            "Subtopic 2"
				          ]
				        }
				      ]
				    }
				  ]
				}

				Do not use Markdown code fences.
				""".formatted(request.getGoal(), request.getCurrentLevel(), request.getDuration(),
				request.getDailyHours());

		return geminiService.generateContent(prompt);
	}
}
