package com.pranita.specrag.controller;

import com.pranita.specrag.service.SpecRagService;
import com.pranita.specrag.service.SpecRagService.IngestResponse;
import com.pranita.specrag.service.SpecRagService.QueryResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SpecRagController {

    private final SpecRagService specRagService;

    public SpecRagController(SpecRagService specRagService) {
        this.specRagService = specRagService;
    }

    public record QueryRequest(String question, Integer topK) {}

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "indexedChunks", specRagService.totalChunks()
        );
    }

    @PostMapping(value = "/ingest", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public IngestResponse ingest(@RequestParam("file") MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "standard.txt";
        return specRagService.ingestDocument(filename, file.getBytes(), file.getContentType());
    }

    @PostMapping("/query")
    public QueryResponse query(@RequestBody QueryRequest request) {
        int topK = (request.topK() != null && request.topK() > 0) ? request.topK() : 3;
        return specRagService.queryStandards(request.question(), topK);
    }
}
