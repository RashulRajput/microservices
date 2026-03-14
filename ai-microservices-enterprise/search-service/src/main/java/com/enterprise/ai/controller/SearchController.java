package com.enterprise.ai.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Search endpoint — full-text via Elasticsearch, semantic via embedding cosine similarity.
 *
 * <p>Paper §3.2: The Search Service uses Spring Data Elasticsearch to expose
 * keyword and vector-based product search. Semantic search uses pre-computed
 * product embeddings stored in the Product Catalog Service.</p>
 */
@Slf4j
@RestController
@RequestMapping("/search")
public class SearchController {

    /**
     * Keyword search across product name, description, and tags.
     * @param q      search query string
     * @param page   page number (0-indexed)
     * @param size   page size (default 20)
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.info("Search query='{}' page={} size={}", q, page, size);

        // In production: inject ElasticsearchOperations and run a multi-match query
        // across fields: name^3, description^1, tags^2
        Map<String, Object> result = Map.of(
            "query", q,
            "page", page,
            "size", size,
            "totalHits", 0,
            "results", List.of()
        );
        return ResponseEntity.ok(result);
    }

    /**
     * Semantic / vector search — returns products whose embedding is closest
     * to the query embedding (cosine similarity via kNN Elasticsearch query).
     */
    @PostMapping("/semantic")
    public ResponseEntity<Map<String, Object>> semanticSearch(
            @RequestBody Map<String, Object> request) {

        log.info("Semantic search request received");
        // In production: extract query embedding from request, run ES kNN query
        return ResponseEntity.ok(Map.of("results", List.of(), "type", "semantic"));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Search service is UP");
    }
}
