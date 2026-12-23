# UC 3.16 · Gửi thông báo

| | |
| :--- | :--- |
| Tác nhân | Giảng viên |
| Phạm vi | Ca sử dụng bổ sung, chỉ có trong mô hình ca sử dụng |
| Màn hình | `#workspace/<đề tài>/announcements` |
| Tài khoản mẫu | `gv01` |

## Mô tả

Giảng viên gửi thông báo cho nhóm mình hướng dẫn. Tin hiện trong trang đề tài và trong hộp thông báo của từng thành viên.

## Giao diện

![Giảng viên soạn thông báo.](hinh/uc-3-16-soan-thong-bao.png)

*Giảng viên soạn thông báo.*

![Sinh viên thấy thông báo trong trang đề tài.](hinh/uc-3-16-sinh-vien-nhan.png)

*Sinh viên thấy thông báo trong trang đề tài.*

## Luồng chính

1. Mở đề tài, chọn Thông báo.
2. Bấm Đăng thông báo, nhập tiêu đề và nội dung.
3. Hệ thống gửi tới mọi thành viên đang tham gia.

## Quy tắc và trường hợp ngoại lệ

- Giảng viên không hướng dẫn đề tài bị chặn (403).
- Đề tài chưa có thành viên thì không gửi được (409).

## Cài đặt

- Giao diện: [ResearchWorkspaceView.js](../../nckh-demo/src/main/resources/static/js/views/ResearchWorkspaceView.js), [TopicSupervisionForm.js](../../nckh-demo/src/main/resources/static/js/forms/TopicSupervisionForm.js)
- Xử lý nghiệp vụ: [ResearchWorkspaceManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/ResearchWorkspaceManager.java)
- API:
  - `POST /api/v1/workspaces/{id}/announcements`

## Kiểm thử

Nhóm `workspace` và `DS-07` đạt. Thông báo cho từng người tới sau tối đa 242 ms khi có 150 người dùng (`HN-03`).

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.15](UC-3.15-theo-doi-bao-cao.md) · [Tiếp: UC 3.17](UC-3.17-quan-ly-lich-hen.md)
