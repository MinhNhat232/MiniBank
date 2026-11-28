# Design decisions

Ghi lại các quyết định thiết kế quan trọng và lý do. Đây cũng là tài liệu ôn phỏng vấn: mỗi mục trả lời được một câu hỏi hay gặp.

## M1 — Domain model

### D1. Tiền dùng `BigDecimal`, không dùng `double`
- `double` là số nhị phân, không biểu diễn chính xác 0.1: `new BigDecimal(0.1)` = `0.1000000000000000055511...`.
- Luôn tạo `BigDecimal` từ `String`. `Money` cố ý không có factory nhận `double`.
- **Câu phỏng vấn:** "Vì sao không dùng double cho tiền?"

### D2. `Money` chuẩn hóa scale theo loại tiền, từ chối nếu phải làm tròn
- Scale lấy từ `Currency.getDefaultFractionDigits()` (VND = 0, USD = 2).
- `setScale(scale, RoundingMode.UNNECESSARY)`: `10000` USD thành `10000.00`; `10000.5` VND ném lỗi.
- Làm tròn ngầm lúc tạo object sẽ làm mất tiền mà không ai biết. Làm tròn chỉ được phép ở điểm tính toán (phí, lãi) với `RoundingMode` ghi rõ (M3, M4).

### D3. `BigDecimal.equals` so sánh cả scale
- `new BigDecimal("1.0").equals(new BigDecimal("1.00"))` là `false`; `compareTo` trả `0`.
- Vì `Money` là record (equals tự sinh dùng `BigDecimal.equals`), ta chuẩn hóa scale trong constructor để equals/hashCode đúng, và `Money` dùng được làm key của `HashMap`.
- **Câu phỏng vấn:** "So sánh BigDecimal thế nào cho đúng?"

### D4. `Money` là record (value object), `Account` là class (entity)
- **Value object:** không có định danh, bằng nhau khi giá trị bằng nhau, bất biến. Phép toán trả object mới.
- **Entity:** có định danh (số tài khoản) và vòng đời. Chỉ `status` thay đổi, qua method nghiệp vụ, không có setter.
- `Account.equals/hashCode` chỉ dựa trên số tài khoản. Nếu dựa trên cả `status`, hashCode đổi khi đổi trạng thái và object bị "lạc" trong `HashSet` (có test `hashCodeStaysStableWhenStatusChanges`).
- **Câu phỏng vấn:** "Khi nào dùng record? Entity nên cài equals/hashCode thế nào?"

### D5. Luật chuyển trạng thái đặt trong enum
- `ACTIVE ↔ FROZEN`, `ACTIVE → CLOSED`, `CLOSED` là trạng thái cuối, `FROZEN` không đóng trực tiếp được.
- Đặt trong `AccountStatus.canTransitionTo` để luật nằm một chỗ, test được bằng bảng (`@CsvSource`). `switch` expression trên enum buộc xử lý đủ mọi case.
- `FROZEN` chặn ghi Nợ (tiền ra) nhưng vẫn cho ghi Có (tiền vào), đúng với cách phong tỏa thường hoạt động.

### D6. Ledger: số dương + `DEBIT`/`CREDIT`, chỉ ghi thêm
- Khớp cách kế toán và sao kê thể hiện; tránh nhầm dấu vì "+" là tăng hay giảm phụ thuộc loại tài khoản.
- `LedgerEntry` bất biến. Sai thì tạo giao dịch đảo, không sửa/xóa (yêu cầu audit).

### D7. Tài khoản nội bộ (`AccountType.INTERNAL`)
- Bút toán kép cần bên đối ứng: nạp tiền mặt ghi Nợ "quỹ tiền mặt" và ghi Có tài khoản khách; phí ghi Có "thu phí".
- CUSTOMER bắt buộc có owner; INTERNAL không có owner. Dùng factory method (`openCustomerAccount`, `openInternalAccount`) để luật này rõ ràng thay vì một constructor nhận owner có thể null.

### D8. `Transaction` kiểm tra cân bằng ngay trong constructor
- Ít nhất 2 entries, cùng một loại tiền, tổng Nợ = tổng Có. Không thỏa thì không tạo được object: *make illegal states unrepresentable*.
- Nếu đặt kiểm tra ở service, chỉ cần một chỗ quên gọi là có giao dịch lệch.
- `List.copyOf` tạo bản sao không sửa được: record chỉ bất biến "bề mặt", nếu giữ list gốc thì bên ngoài vẫn sửa được.

### D9. ID và thời gian
- `Transaction`, `Customer` dùng `UUID` do ứng dụng sinh: có ID trước khi lưu, không cần database, hữu ích cho idempotency (M3). Lưu ý: UUID ngẫu nhiên (v4) làm phân mảnh index DB; nhiều hệ thống dùng UUIDv7 (theo thời gian).
- Account dùng `AccountNumber` (kiểu riêng) để compiler chặn truyền nhầm String.
- `createdAt` được truyền vào, không gọi `Instant.now()` trong constructor, để test cho kết quả cố định. Từ M2 sẽ inject `Clock`.

### D10. Exception ở M1
- Dữ liệu đầu vào sai: `IllegalArgumentException`. Null: `NullPointerException` (qua `Objects.requireNonNull`).
- Thao tác không hợp lệ với trạng thái hiện tại: `IllegalStateException`.
- Đây là lỗi lập trình/invariant. Lỗi nghiệp vụ có mã lỗi (không đủ số dư, vượt hạn mức) là việc của M3.

### D11. Chưa lưu số dư trong `Account`
- Lưu số dư riêng hay tính từ ledger (hoặc cả hai) là trade-off giữa hiệu năng, tính nhất quán và audit. Quyết định ở M2.
