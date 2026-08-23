package com.example.ex3.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Cau hinh cac tham so cho RAG phong thu
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "rag.retrieval")
public class RagProperties {

    /**
     * Nguong do tuong dong toi thieu de chap nhan tai lieu (vi du: 0.75)
     */
    private double similarityThreshold = 0.75;

    /**
     * So luong tai lieu toi da lay ra dua vao context cua LLM (Top K = 3)
     */
    private int topK = 3;

    /**
     * Thong bao mac dinh tra ve khi khong tim thay tai lieu phu hop
     */
    private String defaultNotFoundMessage = "Xin lỗi, thông tin bạn tìm kiếm không nằm trong tài liệu quy chế của chúng tôi.";
}
