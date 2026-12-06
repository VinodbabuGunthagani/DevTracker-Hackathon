
package Devtracker.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.*;

import Devtracker.dto.RoadmapRequest;
import Devtracker.model.RoadmapDAO;
import Devtracker.service.RoadmapService;

@RestController
@RequestMapping("/api/roadmaps")
public class RoadmapController {

	private final RoadmapService roadmapService;
	private final RoadmapDAO roadmapDAO;

	public RoadmapController(RoadmapService roadmapService, RoadmapDAO roadmapDAO) {

		this.roadmapService = roadmapService;
		this.roadmapDAO = roadmapDAO;
	}

	@PostMapping("/generate")
	public String generateRoadmap(@RequestBody RoadmapRequest request) {
		return roadmapService.generateRoadmap(request);
	}

	@GetMapping
	public List<Map<String, Object>> getAllRoadmaps() {
		return roadmapDAO.getAllRoadmaps();
	}
}
