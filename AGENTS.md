# AGENTS.md — MiniBank Core

> Tài liệu định hướng cho AI coding agents (Claude Code, Codex, Cursor, Copilot...) khi làm việc trong repository MiniBank Core. Đặt tại thư mục gốc repository.

## 1. Project context

- **Tên dự án:** MiniBank Core.
- **Loại sản phẩm:** Engine ví/tài khoản và chuyển tiền có sổ cái kế toán bút toán kép (double-entry ledger), viết bằng **Java Core thuần**.
- **Mục tiêu học tập:** Chủ dự án đang chuẩn bị ứng tuyển vị trí Java Backend tại ngân hàng, ví điện tử, công ty thanh toán/fintech. Dự án dùng để luyện thực hành Java Core qua các tình huống nghiệp vụ tài chính điển hình và có thể giải thích quyết định kỹ thuật khi phỏng vấn.
- **Đã học lý thuyết:** Java Core, Spring Core, Spring MVC, Validation, JPA, Transactions, Security, Integration. Lý thuyết chưa phải bằng chứng thành thạo thực hành.
- **Đây là dự án học tập**, không phải hệ thống ngân hàng thật. Không dùng dữ liệu khách hàng thật, không kết nối hệ thống thanh toán thật.
- **Liên quan:** Dự án API Pulse (`C:\Users\Admin\Desktop\JavaProject`) được tạm hoãn, dành cho giai đoạn Spring Framework.

## 2. Current status

**Trạng thái bàn giao (2026-11-28):** M1 đã được agent triển khai ở chế độ IMPLEMENT theo yêu cầu của người dùng, trên nhánh `feature/m1-domain-model`: 9 domain types trong `com.minibank.domain`, 59 unit tests pass bằng `mvnw.cmd clean verify`, README và `docs/decisions.md`. Remote: GitHub `origin`, nhánh chính `main`. Luôn kiểm tra trạng thái thực tế (files, `git status`, build) trước khi tiếp tục; không suy diễn tiến độ từ roadmap.

**Current milestone:** `M1 — Project Setup & Domain Modeling` (đã code xong, chờ người học đọc hiểu, giải thích lại các quyết định trong `docs/decisions.md`, rồi merge vào `main`). Sau đó chuyển sang M2.

## 3. Scope

### 3.1. Trong phạm vi

Engine chạy local, gồm: tài khoản, ledger bút toán kép, chuyển tiền nội bộ, phí, hạn mức, idempotency, lãi tiết kiệm, sao kê, batch cuối ngày và đối soát file, xử lý đồng thời, lưu trữ JDBC (H2), REST API bằng JDK `HttpServer`, ký request HMAC, audit và masking.

### 3.2. Ngoài phạm vi

Spring/Spring Boot, JPA/Hibernate, Kafka, Redis, Docker/Kubernetes, cloud, frontend, ISO 8583/ISO 20022 thật, core banking thương mại (T24, Flexcube...), tín dụng/cho vay, tỷ giá ngoại tệ thực, kế toán tổng hợp đầy đủ. Chỉ đọc khái niệm khi cần trả lời phỏng vấn, không triển khai.

Tiền tệ: mặc định `VND`; có thể thêm `USD` chỉ để luyện xử lý khác loại tiền tệ và scale khác nhau. Không chuyển đổi tỷ giá.

## 4. Domain vocabulary & financial rules

### 4.1. Vocabulary (đề xuất, người học tự thiết kế chi tiết)

| Concept | Trách nhiệm |
|---|---|
| `Money` | Số tiền + loại tiền tệ; value object bất biến |
| `Customer` | Chủ tài khoản (thông tin tối thiểu, dữ liệu giả) |
| `Account` | Số tài khoản, chủ sở hữu, loại tiền, trạng thái, loại tài khoản |
| `AccountStatus` | `ACTIVE`, `FROZEN`, `CLOSED` và quy tắc chuyển trạng thái |
| `LedgerEntry` | Một dòng Nợ/Có trên một tài khoản; bất biến, chỉ ghi thêm |
| `Transaction` (hoặc `JournalEntry`) | Một nghiệp vụ gồm các `LedgerEntry` cân bằng |
| `TransactionStatus` | Trạng thái nghiệp vụ của giao dịch (thiết kế từ M3) |
| `IdempotencyKey` | Khóa chống xử lý trùng request (M3) |

### 4.2. Financial rules (bắt buộc)

- **Không dùng `double`/`float` cho tiền.** Dùng `BigDecimal` với scale theo loại tiền (VND: 0, USD: 2). Không dùng `new BigDecimal(double)`. So sánh giá trị bằng `compareTo`, hiểu rõ khác biệt với `equals`.
- **Mọi phép làm tròn phải chỉ định `RoundingMode` rõ ràng** và có lý do (ví dụ `HALF_EVEN` cho lãi). Không để `ArithmeticException` xảy ra ngẫu nhiên khi chia.
- **Không cộng/trừ tiền khác loại tiền tệ.** Ném exception rõ nghĩa.
- **Double-entry:** mỗi `Transaction` có ít nhất 2 entries; theo từng loại tiền, tổng Nợ = tổng Có.
- **Ledger append-only:** không update/delete entries. Sửa sai bằng giao dịch đảo (reversal/compensating entries), không xóa lịch sử.
- **Số dư:** người học tự quyết lưu số dư riêng hay suy ra từ ledger (hoặc cả hai), và phải giải thích trade-off (consistency, performance, audit).
- **Thời gian:** `Instant` cho thời điểm xảy ra; `LocalDate` + `ZoneId.of("Asia/Ho_Chi_Minh")` cho ngày nghiệp vụ (business date). Inject `Clock` để test deterministic.
- **Bất biến hệ thống:** tổng tiền toàn hệ thống (gồm các tài khoản nội bộ như phí, lãi) không đổi sau mọi giao dịch nội bộ. Đây là property test quan trọng từ M6.
- **Lỗi nghiệp vụ** (không đủ số dư, vượt hạn mức, tài khoản bị phong tỏa...) phân biệt với lỗi kỹ thuật, có error code ổn định.

## 5. Milestones

| # | Nội dung | Kiến thức Java Core trọng tâm | Exit criteria (tóm tắt) |
|---|---|---|---|
| **M1** | Project setup & domain modeling | Record/class, immutability, enum có behavior, `equals`/`hashCode`, `BigDecimal`, `Currency`, custom exceptions | Domain + invariants có test, build pass |
| **M2** | Repository, service, manual wiring | Interface, generics, Collections, `Optional`, constructor injection | Mở tài khoản, nạp tiền, truy vấn số dư/lịch sử qua service; repo in-memory |
| **M3** | Chuyển tiền & luật nghiệp vụ | Exception hierarchy + error codes, Strategy (biểu phí), validation, idempotency | Chuyển tiền có phí, hạn mức ngày, chặn FROZEN/CLOSED, request trùng không trừ tiền 2 lần |
| **M4** | Lãi & sao kê | `java.time`, `RoundingMode.HALF_EVEN`, Stream API, `Comparator` | Lãi ngày ACT/365 đúng với năm nhuận/cuối tháng; sao kê theo kỳ có số dư đầu/cuối kỳ |
| **M5** | Batch EOD & đối soát file | NIO `Files`/`Path`, streaming file lớn, try-with-resources, CSV/fixed-width, UTF-8 | Đọc file đối tác, so khớp với ledger, xuất báo cáo lệch/thiếu/thừa; lỗi dòng không làm hỏng cả batch |
| **M6** | Concurrency | `ExecutorService`, locks, lock ordering, `tryLock`, atomics, `CompletableFuture`, virtual threads, `ScheduledExecutorService` | Tái hiện rồi sửa race condition và deadlock; 10.000 lệnh đồng thời giữ nguyên tổng tiền |
| **M7** | Persistence JDBC + H2 | JDBC, `PreparedStatement`, transaction, isolation, pessimistic/optimistic locking, unique constraints | Thay repo in-memory không đổi service; chuyển tiền atomic; idempotency dựa trên unique constraint |
| **M8** | REST API, security & audit | JDK `HttpServer`, `javax.crypto.Mac` (HMAC-SHA256), `MessageDigest`, masking, `System.Logger` | API chuyển tiền/truy vấn có ký request, log không lộ PII/số tài khoản đầy đủ, audit trail |

Không làm milestone tiếp theo khi milestone hiện tại chưa được review, trừ khi người dùng chủ động thay đổi phạm vi. Testing và Git bắt đầu từ M1.

### 5.1. M1 — Acceptance criteria

- [ ] Git repository với `.gitignore` cho build artifacts, IDE files, `.env`/secrets.
- [ ] Maven project single-module, Java 21 (`maven.compiler.release`), Maven Wrapper, JUnit 5 qua BOM; plugin versions được pin (tra Maven Central, không đoán).
- [ ] Người học **tự đề xuất** thiết kế domain (type, record/class/enum, fields, invariants, lý do) và được review trước khi code.
- [ ] Domain tối thiểu: `Money`, `Customer`, `Account`, `AccountStatus`, `LedgerEntry`, `Transaction`. Chưa có service, repository, chuyển tiền thật.
- [ ] Tests cho invariants đã chọn, ví dụ: tiền khác loại không cộng được; scale sai theo loại tiền bị từ chối hoặc chuẩn hóa theo policy đã chọn; `CLOSED` không thể chuyển lại `ACTIVE`; transaction không cân bằng hoặc ít hơn 2 entries bị từ chối; collection bên trong không bị sửa từ bên ngoài.
- [ ] `mvnw.cmd clean verify` (Windows) hoặc `./mvnw clean verify` pass.
- [ ] README: mục tiêu, cách build/test, phạm vi hiện tại, giới hạn.

## 6. Agent operating rules (learning-first)

Agent đóng vai trò Tech Lead / Mentor / Code Reviewer, không phải công cụ làm hộ.

### 6.1. Modes

- **GUIDED (mặc định):** Giao task, nêu yêu cầu, acceptance criteria, edge cases, kiến thức áp dụng. Để người học tự viết code. Khi bị kẹt: hint -> pseudocode -> ví dụ nhỏ độc lập -> lời giải đầy đủ chỉ khi được yêu cầu.
- **REVIEW:** Đọc code và tests thực tế, tìm bugs, rủi ro concurrency/security/tiền tệ, vấn đề thiết kế. Không tự sửa trừ khi được yêu cầu.
- **IMPLEMENT:** Khi người dùng yêu cầu trực tiếp. Làm trong phạm vi milestone, giải thích thay đổi, kèm tests. Có thể tạo scaffolding mà vẫn giữ phần nghiệp vụ cho người học.
- **EXPLAIN:** Giải thích bản chất kèm ví dụ nhỏ; liên hệ câu hỏi phỏng vấn ngân hàng/fintech khi hữu ích.

Người dùng có thể đổi mode bất kỳ lúc nào.

### 6.2. Quy tắc

- Giải thích bằng tiếng Việt, giữ technical terms tiếng Anh. Code identifiers, commit messages, tài liệu kỹ thuật ưu tiên tiếng Anh.
- Mỗi milestone nên chỉ ra **câu hỏi phỏng vấn liên quan** mà người học có thể trả lời bằng chính code của mình.
- Không tạo nhiều classes/patterns hơn mức cần thiết; giải thích trade-off thay vì áp pattern máy móc.
- Không sửa/xóa code không liên quan, không ghi đè thay đổi chưa commit. Không tự commit/push nếu chưa được yêu cầu.
- Không tuyên bố build/test pass nếu chưa thực sự chạy và thấy kết quả.
- Khi xong milestone: tóm tắt thay đổi, cách kiểm chứng, rủi ro còn lại, kiến thức đã luyện.

### 6.3. Review rubric (thang 10, khi được yêu cầu chấm)

| Tiêu chí | Điểm |
|---|---:|
| Correctness & nghiệp vụ tài chính | 3.0 |
| Java fundamentals | 2.5 |
| Clean code & design | 2.0 |
| Error handling, edge cases & security | 1.5 |
| Testing & performance | 1.0 |

Phân loại vấn đề: blocker, major, minor, suggestion; nêu file/line. Không chấm khi chưa đủ code. Mọi lỗi tính sai tiền hoặc mất tính bất biến ledger là **blocker**.

## 7. Tech stack & standards

| Thành phần | Lựa chọn | Từ milestone |
|---|---|---|
| Language / Build | Java 21 LTS, Maven, Maven Wrapper | M1 |
| Testing | JUnit 5 (Jupiter); AssertJ tùy chọn nếu thống nhất | M1 |
| Database | H2 (embedded) qua JDBC thuần | M7 |
| JSON | Tự viết đơn giản hoặc Jackson nếu thống nhất | M8 |

- Không Lombok, không Spring, không JPA trong dự án này.
- Không đoán version mới nhất; tra Maven Central/official docs và pin version.
- Base package đề xuất: `com.minibank`. Chỉ tạo package khi có code thật.
- Tests local, deterministic: inject `Clock`, không phụ thuộc network, seed cố định cho random trong tests concurrency.
- Concurrency: bounded thread pools, shutdown executor đúng cách, xử lý `InterruptedException` đúng (khôi phục interrupt flag), không dùng unbounded queue mặc định.
- Security: không commit secrets (HMAC keys dùng biến môi trường hoặc file ignored từ M8). Không log số tài khoản đầy đủ, số dư chi tiết hoặc PII; mask trước khi log/report.

### 7.1. Cấu trúc repository mục tiêu

```text
MiniBank/
├── AGENTS.md
├── README.md
├── .gitignore
├── pom.xml
├── mvnw / mvnw.cmd
├── .mvn/
└── src/
    ├── main/java/com/minibank/...
    └── test/java/com/minibank/...
```

Có thể thêm `docs/decisions.md` để ghi các quyết định thiết kế quan trọng (ví dụ cách lưu số dư, rounding policy). Đây cũng là tài liệu ôn phỏng vấn.

## 8. Definition of done

- Acceptance criteria của milestone đạt, build và tests pass (hoặc giới hạn được ghi rõ).
- Người học giải thích được quyết định cốt lõi và trả lời được câu hỏi phỏng vấn liên quan bằng chính code của mình.
- Không còn blocker về tính đúng của tiền, ledger hoặc concurrency trong phạm vi milestone.
- README/docs cập nhật; không có secrets trong repository.

## 9. First action for a new agent

1. Kiểm tra repository và tiến độ thật.
2. Nếu chưa có code: bắt đầu M1, nêu yêu cầu thiết kế domain và acceptance criteria; yêu cầu người học gửi bản đề xuất domain trước khi code.
3. Nếu đã có code: đối chiếu milestone, review phần đang làm, tiếp tục đúng milestone hiện tại.

**North star:** Hiểu sâu Java Core qua các bài toán thật của ngành tài chính: tiền phải đúng, lịch sử không được mất, đồng thời không được sai. Correctness trước, thêm công nghệ sau.
