
package Devtracker.controller;

import Devtracker.service.PdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pdf")
public class PdfController {

	private final PdfService pdfService;

	public PdfController(PdfService pdfService) {
		this.pdfService = pdfService;
	}

	public record PdfRequest(String html, String filename) {
	}

	@PostMapping(value = "/generate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generatePdf(@RequestBody PdfRequest request) {

		if (request.html() == null || request.html().isBlank()) {
			return ResponseEntity.badRequest().build();
		}

		byte[] pdf = pdfService.generatePdf(request.html());

		String filename = request.filename() == null ? "DevTracker-StudyBook.pdf"
				: request.filename().replaceAll("[^a-zA-Z0-9._-]", "_");

		if (!filename.toLowerCase().endsWith(".pdf")) {
			filename += ".pdf";
		}

		return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"").body(pdf);
	}
}
