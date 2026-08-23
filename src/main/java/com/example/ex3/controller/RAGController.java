package com.example.ex3.controller;

import com.example.ex3.model.QueryRequest;
import com.example.ex3.model.QueryResult;
import com.example.ex3.service.RAGRetrievalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST Controller tiep nhan yeu cau truy van va quan ly tai lieu RAG
 */
@Slf4j
@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
public class RAGController {

    private final RAGRetrievalService ragRetrievalService;

    /**
     * Endpoint GET truy van nhanh qua query param
     */
    @GetMapping("/ask")
    public ResponseEntity<QueryResult> askGet(
            @RequestParam("query") String query,
            @RequestParam(value = "threshold", required = false) Double threshold,
            @RequestParam(value = "topK", required = false) Integer topK) {
        log.info("[API GET /ask] Query: {}", query);
        QueryResult result = ragRetrievalService.processQuery(query, threshold, topK);
        return ResponseEntity.ok(result);
    }

    /**
     * Endpoint POST truy van voi day du cau truc JSON
     */
    @PostMapping("/ask")
    public ResponseEntity<QueryResult> askPost(@RequestBody QueryRequest request) {
        log.info("[API POST /ask] Query: {}, Threshold: {}, TopK: {}",
                request.getQuery(), request.getSimilarityThreshold(), request.getTopK());
        QueryResult result = ragRetrievalService.processQuery(
                request.getQuery(),
                request.getSimilarityThreshold(),
                request.getTopK()
        );
        return ResponseEntity.ok(result);
    }

    /**
     * Endpoint POST nap them tai lieu vao VectorStore
     */
    @PostMapping("/documents")
    public ResponseEntity<Map<String, String>> addDocument(@RequestBody Map<String, Object> payload) {
        String content = (String) payload.get("content");
        if (content == null || content.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Noi dung khong duoc de trong"));
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> metadata = (Map<String, Object>) payload.getOrDefault("metadata", Map.of());
        ragRetrievalService.addDocument(content, metadata);
        return ResponseEntity.ok(Map.of("message", "Da nap tai lieu thanh cong vao VectorStore"));
    }

    /**
     * Endpoint kiem tra trang thai he thong
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "RAG Retrieval Defensive Service"));
    }
}
