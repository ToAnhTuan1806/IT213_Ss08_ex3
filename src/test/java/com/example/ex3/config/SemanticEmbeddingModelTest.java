package com.example.ex3.config;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;

import java.util.List;

public class SemanticEmbeddingModelTest {

    @Test
    void testEmbeddingSimilarity() {
        SemanticEmbeddingModel model = new SemanticEmbeddingModel();
        SimpleVectorStore store = SimpleVectorStore.builder(model).build();

        Document doc1 = new Document("Chính sách hoàn tiền và đổi trả CRM: Khách hàng được quyền yêu cầu hoàn tiền 100% trong vòng 30 ngày kể từ ngày ký hợp đồng nếu hệ thống CRM không đáp ứng cam kết SLA. Đối với khách hàng VIP (sử dụng từ 100 tài khoản trở lên), thời gian hỗ trợ hoàn tiền được mở rộng lên 60 ngày.");
        store.add(List.of(doc1));

        String queryOnTopic = "Chính sách hoàn tiền cho khách hàng VIP của CRM quy định thế nào?";
        List<Document> resOnTopic = store.similaritySearch(SearchRequest.builder().query(queryOnTopic).topK(3).similarityThreshold(0.0).build());
        System.out.println("ON TOPIC RESULTS COUNT: " + resOnTopic.size());
        for (Document d : resOnTopic) {
            System.out.println("ON TOPIC SCORE: " + d.getScore());
        }

        String queryOffTopic = "Làm thế nào để học lập trình Java và Spring Boot?";
        List<Document> resOffTopic = store.similaritySearch(SearchRequest.builder().query(queryOffTopic).topK(3).similarityThreshold(0.0).build());
        System.out.println("OFF TOPIC RESULTS COUNT: " + resOffTopic.size());
        for (Document d : resOffTopic) {
            System.out.println("OFF TOPIC SCORE: " + d.getScore());
        }
    }
}
