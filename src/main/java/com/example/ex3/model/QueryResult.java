package com.example.ex3.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Ket qua tra ve sau khi xu ly truy van RAG
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryResult {
    private String query;
    private String answer;
    private int retrievedCount;
    private double similarityThreshold;
    private int topK;
    private boolean llmCalled;
    private List<DocumentItem> matchedDocuments;
}
