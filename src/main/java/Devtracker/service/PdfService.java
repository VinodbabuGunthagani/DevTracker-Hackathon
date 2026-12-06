
package Devtracker.service;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.springframework.stereotype.Service;

@Service
public class PdfService {

	public byte[] generatePdf(String html) {

		try (Playwright playwright = Playwright.create()) {

			Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));

			try {
				Page page = browser.newPage();

				page.setContent(html, new Page.SetContentOptions()
						.setWaitUntil(com.microsoft.playwright.options.WaitUntilState.NETWORKIDLE));

				return page
						.pdf(new Page.PdfOptions().setFormat("A4").setPrintBackground(true).setPreferCSSPageSize(true));

			} finally {
				browser.close();
			}

		} catch (Exception e) {
			throw new RuntimeException("PDF generation failed", e);
		}
	}
}
