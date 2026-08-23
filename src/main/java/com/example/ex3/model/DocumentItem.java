package com.example.ex3.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Thong tin tai lieu trich xuat duoc tu VectorStore
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentItem {
    private String id;
    private String content;
    private Double score;
    private Map<String, Object> metadata;
}
