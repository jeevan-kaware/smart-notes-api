
package com.jeevan.smart_notes_api.ai.controller;

import com.jeevan.smart_notes_api.ai.service.AiService;
import com.jeevan.smart_notes_api.document.extractor.FileExtractor;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/ai")
@SecurityRequirement(name = "bearerAuth")
public class AiController {

    private final AiService service;

    public AiController(AiService service) {
        this.service = service;
    }

    @PostMapping("/summarize")
    public String summarize(@RequestBody String text) {

        return service.summarize(text);
    }

    @PostMapping("/title")
    public String generateTitle(@RequestBody String text) {

        return service.generateTitle(text);
    }

    @PostMapping(
            value = "/file-summary",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public String summarizeFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("prompt") String prompt) {

        try {
            validateFile(file);

            String text = FileExtractor.extractText(file);

            return service.summarizeWithPrompt(text, prompt);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "File summarization failed: " + e.getMessage(), e
            );
        }
    }

    @PostMapping(
            value = "/file-title",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public String generateFileTitle(
            @RequestParam("file") MultipartFile file) {

        try {
            validateFile(file);

            String text = FileExtractor.extractText(file);

            return service.generateTitle(text);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "File title generation failed: " + e.getMessage(), e
            );
        }
    }

    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please upload a valid file"
            );
        }
    }
}
