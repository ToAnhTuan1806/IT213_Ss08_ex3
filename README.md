# Bai Tap 3: Toi Uu Truy Van RAG Phong Thu & Tranh Ao Tuong

## 1. Tong Quan Va Muc Tieu
Khi nguoi dung dat cac cau hoi ngoai le khong nam trong tai lieu quy che doanh nghiep (vi du: "Lam the nao de hoc Java?"), he thong RAG mac dinh van tim kiem cac vector gan nhat va dua vao prompt. Dieu nay khien LLM co nguy co ao tuong thong tin (hallucination) hoac tra loi sai lech.

Du an nay trien khai lop xu ly truy van phong thu (Defensive RAG Retrieval) voi cac co che:
1. Loc chat che theo nguong do tuong dong dong (`similarityThreshold >= 0.75`).
2. Gioi han so luong tai lieu toi da lay ra (`Top K = 3`) nham toi uu Context Window va chi phi token.
3. Kich hoat co che chan phong thu (Defensive Guard): Neu khong co tai lieu vuot qua nguong, he thong lap tuc tra ve thong bao mac dinh ma khong thuc hien goi LLM:
   `"Xin lỗi, thông tin bạn tìm kiếm không nằm trong tài liệu quy chế của chúng tôi."`

---

## 2. Cau Truc Ma Nguon
- `com.example.ex3.config.RagProperties`: Cau hinh dong tham so nguong similarity, topK va thong bao mac dinh.
- `com.example.ex3.config.VectorStoreConfig`: Cau hinh VectorStore, EmbeddingModel va ChatModel.
- `com.example.ex3.service.RAGRetrievalService`: Dich vu loi thuc hien tim kiem vector phong thu va chan goi LLM khi can thiet.
- `com.example.ex3.controller.RAGController`: REST API cung cap endpoint GET/POST truy van va nap tai lieu.
- `com.example.ex3.runner.RAGDemoRunner`: Khoi chay tu dong chuoi kiem thu minh hoa tren console log.
- `com.example.ex3.service.RAGRetrievalServiceTest`: Bo unit test bao phu cac truong hop phong thu voi Mockito.

---

## 3. Phan Tich Cac Phep Do Khoang Cach Vector Trong PostgreSQL pgvector

PostgreSQL extension `pgvector` cung cap 3 toan tu phep do khoang cach vector chinh:

### 3.1. Cosine Distance (`<=>`)
- **Cong thuc toan hoc**:
  $$\text{Cosine Similarity}(u, v) = \frac{u \cdot v}{\|u\|_2 \|v\|_2} = \frac{\sum_{i=1}^n u_i v_i}{\sqrt{\sum_{i=1}^n u_i^2} \sqrt{\sum_{i=1}^n v_i^2}}$$
  $$\text{Cosine Distance}(u, v) = 1 - \text{Cosine Similarity}(u, v)$$
- **Toan tu trong pgvector**: `<=>`
- **Y nghia hinh hoc**: Do goc hop boi giua hai vector trong khong gian da chieu, hoan toan doc lap voi do dai (magnitude) cua vector.
- **Mien gia tri**: Khoang cach nam trong khoang `[0, 2]`. Gia tri 0 dai dien cho hai vector cung huong hoan toan.

### 3.2. L2 Distance / Khoang Cach Euclidean (`<->`)
- **Cong thuc toan hoc**:
  $$\text{L2 Distance}(u, v) = \|u - v\|_2 = \sqrt{\sum_{i=1}^n (u_i - v_i)^2}$$
- **Toan tu trong pgvector**: `<->`
- **Y nghia hinh hoc**: Do khoang cach duong thang vat ly giua hai diem mut cua vector trong khong gian Euclid.
- **Mien gia tri**: `[0, +\infty)`. Gia tri phu thuoc lon vao ca huong va do dai tuyet doi cua tung vector.

### 3.3. Dot Product / Inner Product (`<#>`)
- **Cong thuc toan hoc**:
  $$\text{Dot Product}(u, v) = u \cdot v = \sum_{i=1}^n u_i v_i$$
- **Toan tu trong pgvector**: `<#>` (pgvector tra ve gia tri Negative Inner Product: `- (u . v)` de ho tro sap xep tang dan qua index).
- **Y nghia hinh hoc**: Tich vo huong phan anh dong thoi ca goc va do dai cua hai vector.
- **Mien gia tri**: `(-\infty, +\infty)`.

### 3.4. Bang So Sanh Chi Tiet

| Tieu chi | Cosine Similarity / Distance (`<=>`) | L2 Distance (`<->`) | Dot Product (`<#>`) |
| :--- | :--- | :--- | :--- |
| **Toan tu pgvector** | `<=>` | `<->` | `<#>` |
| **Yeu to do luong** | Chi do huong vector (goc $\theta$) | Do ca huong va do dai vat ly | Do goc ket hop do dai tuyet doi |
| **Do nhay voi do dai van ban** | Khong bi anh huong (Invariant to length) | Bi anh huong manh boi do dai | Bi anh huong manh boi do dai |
| **Yeu cau chuan hoa vector** | Khong bat buoc (tu chia cho chuan L2) | Can vector chuan hoa neu muon so sanh huong | Can vector chuan hoa ve do dai don vi |
| **Hieu nang tinh toan** | Can phep chia can bac hai (hoac nhanh neu vector da normalize) | Tinh can bac hai tong binh phuong | Nhanh nhat ve mat phep tinh so hoc |
| **Ung dung toi uu nhat** | Tim kiem ngu nghia van ban (Semantic Search, NLP) | Phan cum hinh hoc, he thong thi giac may tinh (CV) | He thong goi y dua tren diem so/tan suat (Recommendation) |

---

### 3.5. Tai Sao Cosine Similarity La Phu Hop Nhat Cho Tim Kiem Ngu Nghia Van Ban?
Trong he thong RAG va NLP, cac mo hinh Embedding (nhu OpenAI `text-embedding-3-small`, BERT, Cohere) ma hoa y nghia ngu nghia cua van ban vao **huong di** cua vector trong khong gian nhieu chieu:
1. **Tinh bat bien voi do dai van ban (Length Invariance)**:
   Mot cau hoi ngan gon (10 tu) va mot doan quy che chi tiet (100 tu) co the mang cung mot chu de ngu nghia. Neu dung L2 Distance, doan van dai se tao ra vector co do dai lon, khien khoang cach Euclid giua chung rat xa du noi dung hoan toan lien quan. Cosine Similarity triet tieu anh huong cua do dai bang cach chuan hoa qua do lon vector, tap trung 100% vao su tuong dong ve huong ngu nghia.
2. **Kha nang phan tach cau hoi ngoai le ro rang**:
   Khi nguoi dung dat cau hoi ngoai le (vi du: "Lam the nao de hoc Java?"), vector cua cau hoi se co huong lech hoan toan so voi vector quy che CRM. Do tuong dong Cosine se rat thap (gan ve 0), giup he thong de dang thiet lap nguong chan `similarityThreshold = 0.75` de kich hoat co che phong thu.

---

## 4. Huong Dan Chay Va Kiem Thu

### 4.1. Lenh Chay Ung Dung
```powershell
./gradlew bootRun
```

### 4.2. Lenh Chay Unit Test
```powershell
./gradlew test
```

### 4.3. Test REST API qua cURL
- Truy van hop le:
```powershell
curl -X GET "http://localhost:8080/api/rag/ask?query=Chinh+sach+hoan+tien+VIP"
```
- Truy van ngoai le bi chan:
```powershell
curl -X GET "http://localhost:8080/api/rag/ask?query=Lam+the+nao+de+hoc+Java"
```

---

## 5. Minh Chung Log Console Chay Thuc Te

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
```
