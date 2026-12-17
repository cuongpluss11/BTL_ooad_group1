---
trigger: always_on
description: Quy tắc chuẩn UML 2.5 cho Biểu đồ tuần tự (Sequence Diagram) và VOPC: mũi tên reply không được là lời gọi phương thức; thao tác xử lý trước khi trả về phải vẽ bằng lời gọi phản thân (self-call); đảm bảo tương thích 1-1 giữa Sequence và VOPC.
---

# Nguyên tắc mũi tên Reply, Lời gọi Phản thân và Tương thích Sequence ↔ VOPC

- **Mũi tên Reply (`ActionTypeReturn`, mũi tên nét đứt trả về) KHÔNG ĐƯỢC là lời gọi phương thức:**
  - Nhãn trên mũi tên reply chỉ được mang dữ liệu trả về, trạng thái, đối tượng/DTO hoặc khung nhìn kết quả (ví dụ: `outcomeView`, `resultView`, `downloadedFile`, `sessionContext {accountId, role}`, `userNotFound`) — tuyệt đối không viết tên phương thức dạng `displayOutcome()`, `renderResult()`, `saveFile()`, `redirectDashboard()`, `displayError()` trên mũi tên reply.
- **Thao tác thực hiện trước khi trả về bắt buộc phải vẽ bằng lời gọi phản thân (self-call):**
  - Nếu một đối tượng (đặc biệt là lớp biên `*Form` hoặc lớp điều phối) cần gọi phương thức nội bộ (hiển thị kết quả, kết xuất giao diện, chuyển trang, xử lý cảnh báo/lỗi...) sau khi nhận dữ liệu và trước khi trả về cho Actor hoặc đối tượng gọi, phải vẽ **1 mũi tên gọi nét liền phản thân (`from == to`, `ActionTypeCall`)** ngay trên lifeline đó (ví dụ `SignInForm -> SignInForm : displayResult()`), sau đó mới vẽ mũi tên reply nét đứt mang giá trị/khung nhìn kết quả về đối tượng gọi.
- **Tương thích 1-1 giữa Biểu đồ tuần tự và VOPC ở từng bước tích hợp:**
  - Mọi lớp lifeline không phải Actor trên Sequence đều phải có mặt trên VOPC tương ứng.
  - Mọi phương thức được gọi trên Sequence (bao gồm cả lời gọi phản thân) đều phải tồn tại đúng tên trên lớp đích của VOPC.
  - Mọi chiều gọi `A → B` giữa hai lớp trên Sequence phải có liên kết/phụ thuộc đúng chiều `A → B` tương ứng trên VOPC (không thiếu và không đảo ngược chiều).
