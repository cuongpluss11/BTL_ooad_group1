# UC 3.5 · Quản lý hồ sơ cá nhân

| | |
| :--- | :--- |
| Tác nhân | Sinh viên |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.3 |
| Màn hình | `#profile` |
| Tài khoản mẫu | `24020196` |

## Mô tả

Sinh viên xem thông tin học vụ lấy từ Nhà trường và tự khai số điện thoại, kỹ năng, hướng nghiên cứu, kinh nghiệm, CV. Hồ sơ này được gửi kèm khi đăng ký đề tài.

## Giao diện

![Phần trên là dữ liệu học vụ chỉ đọc, phần dưới là thông tin tự khai.](hinh/uc-3-05-ho-so.png)

*Phần trên là dữ liệu học vụ chỉ đọc, phần dưới là thông tin tự khai.*

## Luồng chính

1. Mở Hồ sơ cá nhân.
2. Bấm Đồng bộ từ Nhà trường để cập nhật lớp, khóa, GPA, CPA.
3. Sửa thông tin tự khai, chọn CV nếu cần.
4. Bấm Lưu hồ sơ.

## Quy tắc và trường hợp ngoại lệ

- Sinh viên không sửa được dữ liệu học vụ. Đồng bộ không ghi đè phần tự khai.
- CV là PDF, PNG hoặc JPG, tối đa 5 MB.
- Khi API Nhà trường lỗi, hồ sơ cũ được giữ nguyên và trang hiện cảnh báo.
- Chỉ sinh viên và giảng viên của đề tài đã đăng ký xem được hồ sơ.

## Cài đặt

- Giao diện: [StudentProfileForm.js](../../nckh-demo/src/main/resources/static/js/forms/StudentProfileForm.js)
- Xử lý nghiệp vụ: [StudentProfileManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/StudentProfileManager.java)
- API:
  - `GET, PUT /api/v1/profile`
  - `POST /api/v1/profile/sync`
  - `GET /api/v1/profile/cv/{file}`

## Kiểm thử

`DS-02`, `UI-07`, `UI-15` đạt. `FI-02` thiếu một tiêu chí: cảnh báo chưa nói rõ Nhà trường trả thiếu trường nào.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.4](UC-3.04-bao-cao-loi.md) · [Tiếp: UC 3.6](UC-3.06-dang-ky-de-tai.md)
