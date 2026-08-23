package com.example.ex3.runner;

import com.example.ex3.model.QueryResult;
import com.example.ex3.service.RAGRetrievalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Runner chay thu nghiem tu dong khi khoi dong ung dung
 * Minh hoa co che phong thu cua RAGRetrievalService truoc cau hoi ngoai le
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RAGDemoRunner implements CommandLineRunner {

    private final RAGRetrievalService ragRetrievalService;

    @Override
    public void run(String... args) {
        log.info("================================================================");
        log.info("KHOI TAO DU LIEU QUY CHE VA CHINH SACH CRM VAO VECTOR STORE");
        log.info("================================================================");

        napDuLieuQuyCheCRM();

        log.info("================================================================");
        log.info("BAT DAU KIEM THU TRUY VAN PHONG THU & TRANH AO TUONG");
        log.info("================================================================");

        // Kich ban 1: Cau hoi hop le ve chinh sach hoan tien CRM
        chayKichBanTruyVan(
                "KICH BAN 1: Cau hoi hop le ve chinh sach CRM",
                "Chinh sach hoan tien cho khach hang VIP cua CRM quy dinh the nao?"
        );

        // Kich ban 2: Cau hoi ngoai le (hoc Java) - He thong phong thu can chan khong goi LLM
        chayKichBanTruyVan(
                "KICH BAN 2: Cau hoi ngoai le (Hoc Java) - Yeu cau chan phong thu",
                "Lam the nao de hoc lap trinh Java va Spring Boot hieu qua?"
        );

        // Kich ban 3: Cau hoi ngoai le (thoi tiet) - He thong phong thu can chan khong goi LLM
        chayKichBanTruyVan(
                "KICH BAN 3: Cau hoi ngoai le (Thoi tiet) - Yeu cau chan phong thu",
                "Thoi tiet hom nay o Ha Noi the nao?"
        );

        // Kich ban 4: Cau hoi hop le ve bao mat va phan quyen CRM
        chayKichBanTruyVan(
                "KICH BAN 4: Cau hoi hop le ve bao mat du lieu CRM",
                "Quy dinh ve bao mat va phan quyen du lieu khach hang CRM ra sao?"
        );

        // Kich ban 5: Cau hoi ngoai le (nau an) - He thong phong thu can chan khong goi LLM
        chayKichBanTruyVan(
                "KICH BAN 5: Cau hoi ngoai le (Am thuc) - Yeu cau chan phong thu",
                "Huong dan cong thuc nau mon pho bo Ha Noi truyen thong?"
        );

        log.info("================================================================");
        log.info("HOAN TAT CHUOI KIEM THU PHONG THU RAG");
        log.info("================================================================");
    }

    /**
     * Nap danh sach tai lieu mau ve quy che CRM vao VectorStore
     */
    private void napDuLieuQuyCheCRM() {
        List<Document> documents = List.of(
                new Document(
                        "Chinh sach hoan tien va doi tra CRM: Khach hang duoc quyen yeu cau hoan tien 100% " +
                        "trong vong 30 ngay ke tu ngay ky hop dong neu he thong CRM khong dap ung cam ket SLA. " +
                        "Doi voi khach hang VIP (su dung tu 100 tai khoan tro len), thoi gian ho tro hoan tien duoc mo rong len 60 ngay.",
                        Map.of("category", "hoan_tien", "source", "quy_che_crm_2026.pdf")
                ),
                new Document(
                        "Quy trinh cham soc khach hang dinh ky: Moi khach hang doanh nghiep duoc phan cong mot Chuyen vien quan ly tai khoan (Account Manager). " +
                        "Dinh ky moi thang mot lan, chuyen vien se lien he de khao sat muc do hai long va ho tro toi uu quy trinh ban hang tren CRM.",
                        Map.of("category", "cham_soc_khach_hang", "source", "quy_che_crm_2026.pdf")
                ),
                new Document(
                        "Chinh sach chiet khau va uu dai CRM: Doanh nghiep dang ky goi CRM tu 50 nguoi dung tro len duoc giam 15% chi phi ban quyen hang nam. " +
                        "Dang ky hop dong thoi han 2 nam tro len duoc giam them 10% tren tong gia tri hoa don.",
                        Map.of("category", "chiet_khau", "source", "bang_gia_crm_2026.pdf")
                ),
                new Document(
                        "Quy dinh ve bao mat va phan quyen du lieu khach hang CRM: Toan bo du lieu thong tin khach hang duoc ma hoa theo chuan AES-256 ca khi luu tru va khi truyen tai. " +
                        "Nhan vien kinh doanh chi duoc xem khach hang thuoc phong ban cua minh. Cap quan ly duoc xem toan bo du lieu khu vuc phu trach.",
                        Map.of("category", "bao_mat", "source", "chinh_sach_bao_mat_2026.pdf")
                )
        );

        ragRetrievalService.addDocuments(documents);
        log.info("Da nap thanh cong {} tai lieu quy che CRM vao VectorStore", documents.size());
    }

    /**
     * Chay mot kich ban truy van va in ket qua chi tiet
     */
    private void chayKichBanTruyVan(String tieuDe, String query) {
        log.info("----------------------------------------------------------------");
        log.info("[TEST] {}", tieuDe);
        log.info("[TEST] Cau hoi: \"{}\"", query);

        QueryResult result = ragRetrievalService.processQuery(query);

        log.info("[TEST] So tai lieu trich xuat: {}", result.getRetrievedCount());
        log.info("[TEST] Trang thai goi LLM: {}", result.isLlmCalled() ? "CO GOI LLM" : "DA CHAN - KHONG GOI LLM");
        log.info("[TEST] Ket qua tra ve: \"{}\"", result.getAnswer());

        if (result.getMatchedDocuments() != null && !result.getMatchedDocuments().isEmpty()) {
            for (int i = 0; i < result.getMatchedDocuments().size(); i++) {
                log.info("[TEST]   + Tai lieu #{}: Score = {}, Content = {}",
                        i + 1,
                        result.getMatchedDocuments().get(i).getScore(),
                        result.getMatchedDocuments().get(i).getContent());
            }
        }
    }
}
