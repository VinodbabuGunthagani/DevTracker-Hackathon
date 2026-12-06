
package Devtracker.controller;

import org.springframework.web.bind.annotation.*;

import Devtracker.dto.RoadmapRequest;
import Devtracker.service.RoadmapService;

@RestController
@RequestMapping("/api/roadmaps")
@CrossOrigin
public class RoadmapController {

	private final RoadmapService roadmapService;

	public RoadmapController(RoadmapService roadmapService) {
		this.roadmapService = roadmapService;
	}

	@PostMapping("/generate")
	public String generateRoadmap(@RequestBody RoadmapRequest request) {
		return roadmapService.generateRoadmap(request);
	}
}
