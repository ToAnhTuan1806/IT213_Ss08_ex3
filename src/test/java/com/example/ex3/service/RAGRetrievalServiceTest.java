package com.example.ex3.service;

import com.example.ex3.config.RagProperties;
import com.example.ex3.model.QueryResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RAGRetrievalServiceTest {

    @Mock
    private VectorStore vectorStore;

    @Mock
    private ChatModel chatModel;

    private RagProperties ragProperties;
    private RAGRetrievalService ragRetrievalService;

    @BeforeEach
    void setUp() {
        ragProperties = new RagProperties();
        ragProperties.setSimilarityThreshold(0.75);
        ragProperties.setTopK(3);
        ragProperties.setDefaultNotFoundMessage("Xin lỗi, thông tin bạn tìm kiếm không nằm trong tài liệu quy chế của chúng tôi.");

        ragRetrievalService = new RAGRetrievalService(vectorStore, chatModel, ragProperties);
    }

    @Test
    @DisplayName("Kiem thu truy van ngoai le: VectorStore tra ve rong, he thong chan khong goi LLM va tra ve thong bao mac dinh")
    void testOffTopicQuery_WhenVectorStoreReturnsEmpty_ShouldNotCallLLM() {
        String offTopicQuery = "Làm thế nào để học Java?";

        when(vectorStore.similaritySearch(any(SearchRequest.class)))
                .thenReturn(Collections.emptyList());

        QueryResult result = ragRetrievalService.processQuery(offTopicQuery);

        assertNotNull(result);
        assertEquals(offTopicQuery, result.getQuery());
        assertEquals("Xin lỗi, thông tin bạn tìm kiếm không nằm trong tài liệu quy chế của chúng tôi.", result.getAnswer());
        assertEquals(0, result.getRetrievedCount());
        assertFalse(result.isLlmCalled());
        assertTrue(result.getMatchedDocuments().isEmpty());

        // Xac nhan LLM tuyet doi khong duoc goi
        verify(chatModel, never()).call(any(Prompt.class));
    }

    @Test
    @DisplayName("Kiem thu tai lieu duoi nguong tuong dong: Bi loai bo va chan khong goi LLM")
    void testBelowThresholdQuery_ShouldFilterOutAndNotCallLLM() {
        String query = "Thoi tiet ngay mai the nao?";

        // Tai lieu gia dinh co score 0.40 (thap hon nguong 0.75)
        Document docLowScore = Document.builder()
                .text("Noi dung khong lien quan")
                .score(0.40)
                .build();

        when(vectorStore.similaritySearch(any(SearchRequest.class)))
                .thenReturn(List.of(docLowScore));

        QueryResult result = ragRetrievalService.processQuery(query);

        assertNotNull(result);
        assertEquals(0, result.getRetrievedCount());
        assertFalse(result.isLlmCalled());
        assertEquals("Xin lỗi, thông tin bạn tìm kiếm không nằm trong tài liệu quy chế của chúng tôi.", result.getAnswer());

        // Xac nhan LLM khong duoc goi
        verify(chatModel, never()).call(any(Prompt.class));
    }

    @Test
    @DisplayName("Kiem thu truy van hop le: Tai lieu vuot nguong tuong dong, he thong goi LLM va tra ve cau tra loi")
    void testOnTopicQuery_WhenDocumentsMatch_ShouldCallLLM() {
        String onTopicQuery = "Chính sách hoàn tiền cho khách hàng VIP?";

        Document docMatch = Document.builder()
                .text("Khách hàng VIP được hỗ trợ hoàn tiền trong 60 ngày.")
                .score(0.88)
                .metadata(Map.of("source", "crm_policy.pdf"))
                .build();

        when(vectorStore.similaritySearch(any(SearchRequest.class)))
                .thenReturn(List.of(docMatch));

        String mockLlmAnswer = "Theo quy định, khách hàng VIP được hỗ trợ hoàn tiền trong vòng 60 ngày.";
        Generation generation = new Generation(new AssistantMessage(mockLlmAnswer));
        ChatResponse chatResponse = new ChatResponse(List.of(generation));

        when(chatModel.call(any(Prompt.class))).thenReturn(chatResponse);

        QueryResult result = ragRetrievalService.processQuery(onTopicQuery);

        assertNotNull(result);
        assertEquals(onTopicQuery, result.getQuery());
        assertEquals(mockLlmAnswer, result.getAnswer());
        assertEquals(1, result.getRetrievedCount());
        assertTrue(result.isLlmCalled());
        assertEquals(1, result.getMatchedDocuments().size());
        assertEquals(0.88, result.getMatchedDocuments().get(0).getScore());

        // Xac nhan LLM duoc goi dung 1 lan
        verify(chatModel, times(1)).call(any(Prompt.class));
    }

    @Test
    @DisplayName("Kiem thu gioi han Top K toi da 3 tai lieu")
    void testTopKLimit_ShouldNotExceedLimit() {
        String query = "Quy chế CRM";

        List<Document> docs = List.of(
                Document.builder().text("Doc 1").score(0.95).build(),
                Document.builder().text("Doc 2").score(0.90).build(),
                Document.builder().text("Doc 3").score(0.85).build(),
                Document.builder().text("Doc 4").score(0.80).build(),
                Document.builder().text("Doc 5").score(0.78).build()
        );

        when(vectorStore.similaritySearch(any(SearchRequest.class)))
                .thenReturn(docs);

        Generation generation = new Generation(new AssistantMessage("Tra loi dua tren Top K"));
        when(chatModel.call(any(Prompt.class))).thenReturn(new ChatResponse(List.of(generation)));

        QueryResult result = ragRetrievalService.processQuery(query);

        assertNotNull(result);
        assertEquals(3, result.getRetrievedCount());
        assertEquals(3, result.getMatchedDocuments().size());
    }
}
