package com.example.ex3.service;

import com.example.ex3.config.RagProperties;
import com.example.ex3.model.DocumentItem;
import com.example.ex3.model.QueryResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Dich vu tim kiem tai lieu va xu ly truy van RAG phong thu
 * Ngan chan ao tuong bang cach kiem soat nguong tuong dong va chan goi LLM khi khong co du lieu
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RAGRetrievalService {

    private final VectorStore vectorStore;
    private final ChatModel chatModel;
    private final RagProperties ragProperties;

    /**
     * Tim kiem tai lieu tuong dong tu VectorStore voi nguong cau hinh mac dinh
     *
     * @param query Cau hoi cua nguoi dung
     * @return Danh sach tai lieu thoa man nguong tuong dong va gioi han Top K
     */
    public List<Document> retrieveDocuments(String query) {
        return retrieveDocuments(query, ragProperties.getSimilarityThreshold(), ragProperties.getTopK());
    }

    /**
     * Tim kiem tai lieu tuong dong tu VectorStore voi nguong tuy chinh dong
     *
     * @param query Cau hoi cua nguoi dung
     * @param similarityThreshold Nguong do tuong dong (vi du: 0.75)
     * @param topK So luong tai lieu toi da lay ra (vi du: 3)
     * @return Danh sach tai lieu da duoc loc phong thu
     */
    public List<Document> retrieveDocuments(String query, double similarityThreshold, int topK) {
        if (query == null || query.trim().isEmpty()) {
            log.warn("[RAG] Truy van rong, huy tim kiem vector");
            return Collections.emptyList();
        }

        log.info("[RAG] Bat dau tim kiem vector cho truy van: '{}' (Nguong: {}, Top K: {})",
                query, similarityThreshold, topK);

        // Tao yeu cau tim kiem voi nguong tuong dong va topK
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(similarityThreshold)
                .build();

        List<Document> rawResults = vectorStore.similaritySearch(searchRequest);

        if (rawResults == null || rawResults.isEmpty()) {
            log.info("[RAG] VectorStore khong tra ve tai lieu nao");
            return Collections.emptyList();
        }

        // Kiem tra phong thu bo sung: Loc chinh xac theo nguong score va gioi han Top K
        List<Document> filteredResults = rawResults.stream()
                .filter(doc -> doc.getScore() == null || doc.getScore() >= similarityThreshold)
                .limit(topK)
                .collect(Collectors.toList());

        log.info("[RAG] Ket qua sau khi loc: {} tai lieu thoa man dieu kien", filteredResults.size());
        for (int i = 0; i < filteredResults.size(); i++) {
            Document doc = filteredResults.get(i);
            log.debug("[RAG] Tai lieu #{}: Score = {}, Content = {}",
                    i + 1, doc.getScore(), truncateText(doc.getText(), 80));
        }

        return filteredResults;
    }

    /**
     * Xu ly toan trinh truy van RAG voi co che phong thu
     *
     * @param query Cau hoi cua nguoi dung
     * @return Doi tuong QueryResult chua cau tra loi va trang thai goi LLM
     */
    public QueryResult processQuery(String query) {
        return processQuery(query, ragProperties.getSimilarityThreshold(), ragProperties.getTopK());
    }

    /**
     * Xu ly toan trinh truy van RAG voi tham so tuy chinh dong
     *
     * @param query Cau hoi cua nguoi dung
     * @param customThreshold Nguong tuong dong tuy chinh (null se dung mac dinh)
     * @param customTopK So luong Top K tuy chinh (null se dung mac dinh)
     * @return Doi tuong QueryResult
     */
    public QueryResult processQuery(String query, Double customThreshold, Integer customTopK) {
        double threshold = (customThreshold != null) ? customThreshold : ragProperties.getSimilarityThreshold();
        int topK = (customTopK != null) ? customTopK : ragProperties.getTopK();

        log.info("[RAG Pipeline] Tiep nhan truy van: '{}'", query);

        // 1. Tim kiem tai lieu theo co che phong thu
        List<Document> matchedDocs = retrieveDocuments(query, threshold, topK);

        // 2. Co che phong thu: Neu khong co tai lieu thoa man nguong, chan ngay khong goi LLM
        if (matchedDocs.isEmpty()) {
            log.warn("[RAG Defense] Kich hoat co che phong thu: Khong tim thay tai lieu phu hop tren nguong {}. CHAN GOI LLM.", threshold);
            return QueryResult.builder()
                    .query(query)
                    .answer(ragProperties.getDefaultNotFoundMessage())
                    .retrievedCount(0)
                    .similarityThreshold(threshold)
                    .topK(topK)
                    .llmCalled(false)
                    .matchedDocuments(Collections.emptyList())
                    .build();
        }

        // 3. Chuyen doi tai lieu sang DocumentItem DTO
        List<DocumentItem> documentItems = matchedDocs.stream()
                .map(doc -> DocumentItem.builder()
                        .id(doc.getId())
                        .content(doc.getText())
                        .score(doc.getScore())
                        .metadata(doc.getMetadata())
                        .build())
                .collect(Collectors.toList());

        // 4. Gop context tu cac tai lieu da loc
        String context = matchedDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n---\n"));

        // 5. Xay dung prompt gui cho LLM
        String promptText = buildPrompt(context, query);
        log.info("[RAG LLM] Phat hien {} tai lieu hop le. Tien hanh goi LLM de tao cau tra loi...", matchedDocs.size());

        // 6. Goi LLM
        String llmResponse;
        try {
            Prompt prompt = new Prompt(promptText);
            llmResponse = chatModel.call(prompt).getResult().getOutput().getText();
            log.info("[RAG LLM] Nhan phan hoi thanh cong tu LLM");
        } catch (Exception e) {
            log.error("[RAG LLM] Loi khi goi LLM: {}", e.getMessage());
            llmResponse = "Loi khi tao cau tra loi tu mo hinh ngon ngu: " + e.getMessage();
        }

        return QueryResult.builder()
                .query(query)
                .answer(llmResponse)
                .retrievedCount(matchedDocs.size())
                .similarityThreshold(threshold)
                .topK(topK)
                .llmCalled(true)
                .matchedDocuments(documentItems)
                .build();
    }

    /**
     * Phuong thuc tien ich tra ve truc tiep chuoi ket qua
     *
     * @param query Cau hoi cua nguoi dung
     * @return Cau tra loi hoac thong bao mac dinh
     */
    public String answerQuery(String query) {
        return processQuery(query).getAnswer();
    }

    /**
     * Them tai lieu vao VectorStore
     *
     * @param documents Danh sach tai lieu can nap
     */
    public void addDocuments(List<Document> documents) {
        if (documents != null && !documents.isEmpty()) {
            vectorStore.add(documents);
            log.info("[RAG] Da nap {} tai lieu vao VectorStore", documents.size());
        }
    }

    /**
     * Them mot tai lieu don le vao VectorStore
     *
     * @param content Noi dung van ban
     * @param metadata Metadata di kem
     */
    public void addDocument(String content, Map<String, Object> metadata) {
        Document doc = new Document(content, metadata != null ? metadata : Map.of());
        vectorStore.add(List.of(doc));
        log.info("[RAG] Da nap tai lieu vao VectorStore: {}", truncateText(content, 60));
    }

    /**
     * Xay dung prompt bao gom context trich xuat va cau hoi nguoi dung
     */
    private String buildPrompt(String context, String userQuery) {
        return String.format(
                "Bạn là trợ lý AI chuyên về quy chế và thông tin doanh nghiệp CRM.\n" +
                "Chỉ sử dụng thông tin trong phần CONTEXT dưới đây để trả lời câu hỏi của người dùng.\n" +
                "Nếu thông tin không đủ để trả lời, hãy thông báo rõ ràng, tuyệt đối không tự bịa đặt thông tin.\n\n" +
                "--- CONTEXT ---\n%s\n--- HẾT CONTEXT ---\n\n" +
                "Câu hỏi: %s\n" +
                "Câu trả lời:",
                context, userQuery
        );
    }

    private String truncateText(String text, int maxLength) {
        if (text == null) return "";
        return text.length() <= maxLength ? text : text.substring(0, maxLength) + "...";
    }
}
