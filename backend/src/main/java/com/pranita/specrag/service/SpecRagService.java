package com.pranita.specrag.service;

import com.pranita.specrag.storage.S3DocumentStorage;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class SpecRagService {

    public record SpecChunk(String document, int page, String text) {}

    public record Citation(String document, int page, String excerpt) {}

    public record QueryResponse(String answer, List<Citation> citations) {}

    public record IngestResponse(String document, String storageLocation, int chunksAdded, int totalChunks) {}

    private final S3DocumentStorage s3DocumentStorage;
    private final List<SpecChunk> indexedChunks = new ArrayList<>();

    public SpecRagService(S3DocumentStorage s3DocumentStorage) {
        this.s3DocumentStorage = s3DocumentStorage;
        indexedChunks.add(new SpecChunk(
                "FMVSS-301-Rear-Impact-Guide.pdf",
                14,
                "Fuel system integrity after an 80 km/h moving deformable barrier rear impact shall not exceed 28 grams of spillage within 5 minutes of vehicle rest."
        ));
        indexedChunks.add(new SpecChunk(
                "EV-Battery-Tray-Validation-Spec.pdf",
                7,
                "Maximum allowable structural intrusion into the high-voltage battery enclosure boundary under side pole impact is limited to 12.0 mm."
        ));
    }

    public IngestResponse ingestDocument(String filename, byte[] fileBytes, String contentType) {
        String storageLocation = s3DocumentStorage.uploadDocument(filename, fileBytes, contentType);
        String rawText = new String(fileBytes, StandardCharsets.UTF_8).replaceAll("\\s+", " ").trim();
        if (rawText.isEmpty()) {
            rawText = "Uploaded specification document " + filename + " (" + fileBytes.length + " bytes).";
        }

        int chunkSize = 500;
        int overlap = 80;
        int added = 0;

        for (int start = 0; start < rawText.length(); ) {
            int end = Math.min(start + chunkSize, rawText.length());
            indexedChunks.add(new SpecChunk(filename, added + 1, rawText.substring(start, end)));
            added++;
            if (end == rawText.length()) {
                break;
            }
            start += Math.max(1, chunkSize - overlap);
        }

        return new IngestResponse(filename, storageLocation, added, indexedChunks.size());
    }

    public QueryResponse queryStandards(String question, int topK) {
        List<String> keywords = Arrays.stream(question.toLowerCase(Locale.ROOT).split("\\W+"))
                .filter(w -> w.length() > 2)
                .toList();

        List<SpecChunk> matched = indexedChunks.stream()
                .filter(chunk -> {
                    String lower = chunk.text().toLowerCase(Locale.ROOT);
                    return keywords.stream().anyMatch(lower::contains);
                })
                .sorted(Comparator.comparingInt((SpecChunk c) -> score(c, keywords)).reversed())
                .limit(Math.max(1, topK))
                .toList();

        if (matched.isEmpty()) {
            return new QueryResponse(
                    "No matching engineering standard sections were found for that query.",
                    List.of()
            );
        }

        List<Citation> citations = matched.stream()
                .map(c -> new Citation(
                        c.document(),
                        c.page(),
                        c.text().length() > 180 ? c.text().substring(0, 180) + "..." : c.text()
                ))
                .toList();

        SpecChunk top = matched.get(0);
        String answer = "Based on " + top.document() + " (Page " + top.page() + "): " + top.text();
        return new QueryResponse(answer, citations);
    }

    private int score(SpecChunk chunk, List<String> keywords) {
        String lower = chunk.text().toLowerCase(Locale.ROOT);
        int count = 0;
        for (String kw : keywords) {
            if (lower.contains(kw)) {
                count++;
            }
        }
        return count;
    }

    public int totalChunks() {
        return indexedChunks.size();
    }
}
