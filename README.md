# Minh Chung Log Console Chay Thuc Te

```text
2026-08-23T20:39:08.127+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : ================================================================
2026-08-23T20:39:08.127+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : KHOI TAO DU LIEU QUY CHE VA CHINH SACH CRM VAO VECTOR STORE
2026-08-23T20:39:08.127+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : ================================================================
2026-08-23T20:39:08.134+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG] Da nap 4 tai lieu vao VectorStore
2026-08-23T20:39:08.135+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : Da nap thanh cong 4 tai lieu quy che CRM vao VectorStore
2026-08-23T20:39:08.135+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : ================================================================
2026-08-23T20:39:08.135+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : BAT DAU KIEM THU TRUY VAN PHONG THU & TRANH AO TUONG
2026-08-23T20:39:08.135+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : ================================================================
2026-08-23T20:39:08.135+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : ----------------------------------------------------------------
2026-08-23T20:39:08.135+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] KICH BAN 1: Cau hoi hop le ve chinh sach CRM
2026-08-23T20:39:08.135+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] Cau hoi: "Chinh sach hoan tien cho khach hang VIP cua CRM quy dinh the nao?"
2026-08-23T20:39:08.135+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG Pipeline] Tiep nhan truy van: 'Chinh sach hoan tien cho khach hang VIP cua CRM quy dinh the nao?'
2026-08-23T20:39:08.135+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG] Bat dau tim kiem vector cho truy van: 'Chinh sach hoan tien cho khach hang VIP cua CRM quy dinh the nao?' (Nguong: 0.75, Top K: 3)
2026-08-23T20:39:08.137+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG] Ket qua sau khi loc: 1 tai lieu thoa man dieu kien
2026-08-23T20:39:08.138+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG LLM] Phat hien 1 tai lieu hop le. Tien hanh goi LLM de tao cau tra loi...
2026-08-23T20:39:08.140+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG LLM] Nhan phan hoi thanh cong tu LLM
2026-08-23T20:39:08.141+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] So tai lieu trich xuat: 1
2026-08-23T20:39:08.141+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] Trang thai goi LLM: CO GOI LLM
2026-08-23T20:39:08.141+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST]   + Tai lieu #1: Score = 0.9940457365349917, Content = Chinh sach hoan tien va doi tra CRM: Khach hang duoc quyen yeu cau hoan tien 100% trong vong 30 ngay ke tu ngay ky hop dong neu he thong CRM khong dap ung cam ket SLA. Doi voi khach hang VIP (su dung tu 100 tai khoan tro len), thoi gian ho tro hoan tien duoc mo rong len 60 ngay.
2026-08-23T20:39:08.141+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : ----------------------------------------------------------------
2026-08-23T20:39:08.141+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] KICH BAN 2: Cau hoi ngoai le (Hoc Java) - Yeu cau chan phong thu
2026-08-23T20:39:08.141+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] Cau hoi: "Lam the nao de hoc lap trinh Java va Spring Boot hieu qua?"
2026-08-23T20:39:08.141+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG Pipeline] Tiep nhan truy van: 'Lam the nao de hoc lap trinh Java va Spring Boot hieu qua?'
2026-08-23T20:39:08.141+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG] Bat dau tim kiem vector cho truy van: 'Lam the nao de hoc lap trinh Java va Spring Boot hieu qua?' (Nguong: 0.75, Top K: 3)
2026-08-23T20:39:08.141+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG] VectorStore khong tra ve tai lieu nao
2026-08-23T20:39:08.142+07:00  WARN [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG Defense] Kich hoat co che phong thu: Khong tim thay tai lieu phu hop tren nguong 0.75. CHAN GOI LLM.
2026-08-23T20:39:08.142+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] So tai lieu trich xuat: 0
2026-08-23T20:39:08.142+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] Trang thai goi LLM: DA CHAN - KHONG GOI LLM
2026-08-23T20:39:08.142+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] Ket qua tra ve: "Xin lỗi, thông tin bạn tìm kiếm không nằm trong tài liệu quy chế của chúng tôi."
2026-08-23T20:39:08.142+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : ----------------------------------------------------------------
2026-08-23T20:39:08.142+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] KICH BAN 3: Cau hoi ngoai le (Thoi tiet) - Yeu cau chan phong thu
2026-08-23T20:39:08.142+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] Cau hoi: "Thoi tiet hom nay o Ha Noi the nao?"
2026-08-23T20:39:08.142+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG Pipeline] Tiep nhan truy van: 'Thoi tiet hom nay o Ha Noi the nao?'
2026-08-23T20:39:08.142+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG] Bat dau tim kiem vector cho truy van: 'Thoi tiet hom nay o Ha Noi the nao?' (Nguong: 0.75, Top K: 3)
2026-08-23T20:39:08.142+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG] VectorStore khong tra ve tai lieu nao
2026-08-23T20:39:08.142+07:00  WARN [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG Defense] Kich hoat co che phong thu: Khong tim thay tai lieu phu hop tren nguong 0.75. CHAN GOI LLM.
2026-08-23T20:39:08.142+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] So tai lieu trich xuat: 0
2026-08-23T20:39:08.142+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] Trang thai goi LLM: DA CHAN - KHONG GOI LLM
2026-08-23T20:39:08.142+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] Ket qua tra ve: "Xin lỗi, thông tin bạn tìm kiếm không nằm trong tài liệu quy chế của chúng tôi."
2026-08-23T20:39:08.143+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : ----------------------------------------------------------------
2026-08-23T20:39:08.143+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] KICH BAN 4: Cau hoi hop le ve bao mat du lieu CRM
2026-08-23T20:39:08.143+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] Cau hoi: "Quy dinh ve bao mat va phan quyen du lieu khach hang CRM ra sao?"
2026-08-23T20:39:08.143+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG Pipeline] Tiep nhan truy van: 'Quy dinh ve bao mat va phan quyen du lieu khach hang CRM ra sao?'
2026-08-23T20:39:08.143+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG] Bat dau tim kiem vector cho truy van: 'Quy dinh ve bao mat va phan quyen du lieu khach hang CRM ra sao?' (Nguong: 0.75, Top K: 3)
2026-08-23T20:39:08.143+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG] Ket qua sau khi loc: 1 tai lieu thoa man dieu kien
2026-08-23T20:39:08.143+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG LLM] Phat hien 1 tai lieu hop le. Tien hanh goi LLM de tao cau tra loi...
2026-08-23T20:39:08.143+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG LLM] Nhan phan hoi thanh cong tu LLM
2026-08-23T20:39:08.143+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] So tai lieu trich xuat: 1
2026-08-23T20:39:08.143+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] Trang thai goi LLM: CO GOI LLM
2026-08-23T20:39:08.143+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST]   + Tai lieu #1: Score = 0.9959807965629838, Content = Quy dinh ve bao mat va phan quyen du lieu khach hang CRM: Toan bo du lieu thong tin khach hang duoc ma hoa theo chuan AES-256 ca khi luu tru va khi truyen tai. Nhan vien kinh doanh chi duoc xem khach hang thuoc phong ban cua minh. Cap quan ly duoc xem toan bo du lieu khu vuc phu trach.
2026-08-23T20:39:08.143+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : ----------------------------------------------------------------
2026-08-23T20:39:08.143+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] KICH BAN 5: Cau hoi ngoai le (Am thuc) - Yeu cau chan phong thu
2026-08-23T20:39:08.143+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] Cau hoi: "Huong dan cong thuc nau mon pho bo Ha Noi truyen thong?"
2026-08-23T20:39:08.143+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG Pipeline] Tiep nhan truy van: 'Huong dan cong thuc nau mon pho bo Ha Noi truyen thong?'
2026-08-23T20:39:08.143+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG] Bat dau tim kiem vector cho truy van: 'Huong dan cong thuc nau mon pho bo Ha Noi truyen thong?' (Nguong: 0.75, Top K: 3)
2026-08-23T20:39:08.144+07:00  INFO [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG] VectorStore khong tra ve tai lieu nao
2026-08-23T20:39:08.145+07:00  WARN [ex3] c.e.ex3.service.RAGRetrievalService      : [RAG Defense] Kich hoat co che phong thu: Khong tim thay tai lieu phu hop tren nguong 0.75. CHAN GOI LLM.
2026-08-23T20:39:08.145+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] So tai lieu trich xuat: 0
2026-08-23T20:39:08.145+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] Trang thai goi LLM: DA CHAN - KHONG GOI LLM
2026-08-23T20:39:08.145+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : [TEST] Ket qua tra ve: "Xin lỗi, thông tin bạn tìm kiếm không nằm trong tài liệu quy chế của chúng tôi."
2026-08-23T20:39:08.145+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : ================================================================
2026-08-23T20:39:08.145+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : HOAN TAT CHUOI KIEM THU PHONG THU RAG
2026-08-23T20:39:08.145+07:00  INFO [ex3] com.example.ex3.runner.RAGDemoRunner     : ================================================================
```
