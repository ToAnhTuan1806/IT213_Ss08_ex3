package com.example.ex3.config;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.AbstractEmbeddingModel;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.embedding.EmbeddingResponseMetadata;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Mo hinh Embedding cuc bo mo phong vector khong gian ngu nghia (Semantic Space)
 * Tao vector dac trung co do tuong dong Cosine cao doi voi van ban cung chu de CRM
 * va Cosine thap doi voi cac cau hoi ngoai le (off-topic)
 */
public class SemanticEmbeddingModel extends AbstractEmbeddingModel {

    private static final int DIMENSIONS = 512;

    // Cac chu de ngu nghia CRM chinh va toa do dac trung
    private static final Map<String, Integer> TOPIC_ANCHORS = new HashMap<>();

    static {
        // Chu de Hoan tien & SLA
        registerKeywords(0, "hoan tien", "doi tra", "sla", "hop dong", "vip", "30 ngay", "60 ngay", "tai khoan");
        // Chu de Cham soc khach hang
        registerKeywords(64, "cham soc", "dinh ky", "account manager", "chuyen vien", "hai long", "khao sat", "ban hang");
        // Chu de Chiet khau & Gia
        registerKeywords(128, "chiet khau", "uu dai", "bang gia", "giam gia", "15%", "10%", "nguoi dung", "hoa don");
        // Chu de Bao mat & Phan quyen
        registerKeywords(192, "bao mat", "phan quyen", "ma hoa", "aes 256", "truyen tai", "phong ban", "quan ly", "khu vuc");
    }

    private static void registerKeywords(int baseIdx, String... keywords) {
        for (String kw : keywords) {
            TOPIC_ANCHORS.put(kw, baseIdx);
        }
    }

    @Override
    public EmbeddingResponse call(EmbeddingRequest request) {
        List<Embedding> embeddings = new ArrayList<>();
        List<String> instructions = request.getInstructions();
        for (int i = 0; i < instructions.size(); i++) {
            float[] vector = computeVector(instructions.get(i));
            embeddings.add(new Embedding(vector, i));
        }
        return new EmbeddingResponse(embeddings, new EmbeddingResponseMetadata());
    }

    @Override
    public float[] embed(Document document) {
        return computeVector(document.getText());
    }

    @Override
    public float[] embed(String text) {
        return computeVector(text);
    }

    @Override
    public int dimensions() {
        return DIMENSIONS;
    }

    /**
     * Tinh toan vector dac trung ngu nghia va chuan hoa ve Unit Vector
     */
    private float[] computeVector(String text) {
        float[] vector = new float[DIMENSIONS];
        if (text == null || text.isBlank()) {
            return vector;
        }

        String normalized = text.toLowerCase().trim();
        String unaccented = stripAccents(normalized);

        // 1. Chieu vao toa do chu de ngu nghia (Topic Projection)
        for (Map.Entry<String, Integer> entry : TOPIC_ANCHORS.entrySet()) {
            String kw = entry.getKey();
            int baseIdx = entry.getValue();
            if (normalized.contains(kw) || unaccented.contains(kw)) {
                for (int offset = 0; offset < 32; offset++) {
                    vector[baseIdx + offset] += 3.0f;
                }
            }
        }

        // 2. Trich xuat cac tu va ma hoa dac trung vung chung (256-511)
        String[] words = unaccented.replaceAll("[^a-z0-9\\s]", " ").split("\\s+");
        for (String word : words) {
            if (word.length() < 2) continue;
            int hash = Math.abs(word.hashCode());
            int idx = 256 + (hash % 256);
            vector[idx] += 1.0f;
        }

        // 3. Chuan hoa vector ve do dai don vi (Unit Vector: ||v|| = 1.0)
        double sumSq = 0.0;
        for (float val : vector) {
            sumSq += val * val;
        }
        if (sumSq > 0.0) {
            float norm = (float) Math.sqrt(sumSq);
            for (int i = 0; i < DIMENSIONS; i++) {
                vector[i] /= norm;
            }
        }

        return vector;
    }

    private String stripAccents(String s) {
        String nfd = Normalizer.normalize(s, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        return pattern.matcher(nfd).replaceAll("").replace("đ", "d").replace("Đ", "D");
    }
}
