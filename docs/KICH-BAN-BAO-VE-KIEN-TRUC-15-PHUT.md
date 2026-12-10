# Kịch bản bảo vệ thiết kế kiến trúc trong 15 phút

**Nhóm 1 · Hệ thống quản lý sinh viên nghiên cứu khoa học · Assignment 03**

**Một người trình bày toàn bộ.** Trong từng phần, nêu sản phẩm nhóm đã hoàn thành, chỉ vào bảng hoặc hình làm bằng chứng, rồi giải thích một quyết định thiết kế. Phần hỏi đáp bắt đầu sau 15:00.

| Thời gian | Thời lượng | Kết quả cần trình bày |
| --- | ---: | --- |
| [00:00–00:45](#mo-dau) | 0:45 | Giới thiệu phạm vi và bốn tài liệu. |
| [00:45–03:45](#phan-ide) | 3:00 | Sáu hệ thống con → ánh xạ lớp → phân bổ gói và tầng. |
| [03:45–07:45](#phan-dm) | 4:00 | Nêu tám cơ chế. Giải thích hai cơ chế tiêu biểu là đồng thời và lập lịch. |
| [07:45–11:15](#phan-ra) | 3:30 | Sáu loại tiến trình, ba nhóm luồng và phân bổ phần tử khi chạy. |
| [11:15–14:30](#phan-da) | 3:15 | Phân bổ nút. Minh họa Web API, SSE và chuyển dữ liệu sang Khoa. |
| [14:30–15:00](#ket-luan) | 0:30 | Tóm tắt bốn kết quả bàn giao. |
| **Tổng** | **15:00** | **Gồm thời gian chuyển hình.** |

Số trang dưới đây ghi theo hai cách. **Trang in** là số ở chân trang. **PDF** là thứ tự trang trong trình xem và tính cả bìa. Các liên kết ảnh mở nhanh những hình đã có trên GitHub.

<a id="mo-dau"></a>

## 00:00–00:45 · Mở đầu

**Chiếu** tên đề tài và tên bốn tài liệu.

> Kính thưa thầy cô, em xin trình bày phần thiết kế kiến trúc của hệ thống quản lý sinh viên nghiên cứu khoa học. Trong Assignment 03, nhóm em hoàn thành bốn tài liệu. Tài liệu thứ nhất xác định hệ thống con, ánh xạ lớp và phân bổ vào gói, tầng. Tài liệu thứ hai đặc tả những cơ chế dùng chung. Tài liệu thứ ba mô tả cách các phần tử hoạt động trong tiến trình và luồng. Tài liệu thứ tư phân bổ các đơn vị thực thi lên các nút triển khai.
>
> Trong từng phần, em sẽ nêu nhóm đã xây dựng được gì và giải thích các quyết định chính trên một số bảng, hình tiêu biểu.

<a id="phan-ide"></a>

## 00:45–03:45 · Xác định các phần tử thiết kế (IDE)

### 00:45–01:45 · Sáu hệ thống con và giao diện

**Mở** Hình 2.5.1, trang in 13, PDF 14. Chỉ các lớp gọi ở phía trên, giao diện ở giữa và lớp thực hiện ở dưới. [Hình bối cảnh hệ thống con lập lịch](hinh-kien-truc/ide-5.png)

> Trước hết, nhóm đã xác định sáu hệ thống con và giao diện của chúng. UniversityDBSystem đọc học vụ từ Nhà trường. FacultyManagementSystem chuyển dữ liệu đã chốt sang Khoa. Bốn hệ thống con dùng chung phục vụ thông báo, kiểm tra và lưu tệp, lập lịch, và ghi nhật ký kiểm toán.
>
> Em chọn hệ thống con lập lịch để minh họa cách tách trách nhiệm. Ba lớp điều phối có thể yêu cầu đặt lịch cho đợt nghiên cứu, ca đăng ký hoặc cuộc hẹn qua cùng một giao diện. Tam giác rỗng hướng về giao diện biểu diễn việc hệ thống con thực hiện hợp đồng. Chi tiết lưu ScheduledJob và phục hồi công việc nằm bên trong dịch vụ. Nhờ vậy mỗi lớp điều phối có thể tập trung vào việc cần lập lịch của ca sử dụng mình phụ trách.

### 01:45–02:40 · Ánh xạ lớp phân tích sang phần tử thiết kế

**Mở** Bảng 3.1 ở nhóm tài khoản, trang in 19, PDF 20. [Tra bảng ánh xạ trong báo cáo](BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md#ide)

> Tiếp theo, nhóm lập bảng ánh xạ từ lớp phân tích sang phần tử thiết kế. Kết quả có 21 Form hoặc View, 11 lớp điều phối và 20 thực thể miền. Bảng cho biết trách nhiệm nào giữ nguyên, chỗ nào cần tách và phần tử nào phát sinh để đáp ứng quy tắc.
>
> Ví dụ, một người có thể vừa hướng dẫn sinh viên vừa là thành viên hội đồng. Nhóm dùng Account giữ danh tính, Role biểu diễn vai trò và AccountRole ghi một lần gán. Khi thu hồi vai trò hội đồng, ta sửa quan hệ gán và giữ được danh tính cùng lịch sử. Đây là một ví dụ về việc tinh chỉnh lớp phân tích để mô hình thiết kế phản ánh đúng nhiệm vụ thực tế.

### 02:40–03:45 · Phân bổ các phần tử vào gói và tầng

**Mở** Hình 6.1, trang in 29, PDF 30. Đi từ Presentation xuống các nhóm hoạt động, rồi chỉ Domain, Persistence và ExternalSystemInterfaces. [Hình phân bổ gói và tầng IDE 6.1](hinh-kien-truc/ide-8.png)

> Sau khi xác định phần tử, nhóm phân bổ chúng vào bốn tầng. Form và View nằm ở Presentation. Các lớp điều phối được gom vào sáu nhóm hoạt động ở Application. Business Services chứa Domain, Persistence, giao diện và sáu hệ thống con. Middleware chứa hạ tầng kỹ thuật.
>
> Trên hình, Application dùng Domain để làm việc với dữ liệu nghiệp vụ, dùng Persistence để truy xuất và gọi hệ thống con qua ExternalSystemInterfaces. Các lớp điều phối đi qua hợp đồng, nên khi thay cách triển khai một dịch vụ, phạm vi ảnh hưởng được giới hạn. Application cũng có phụ thuộc kỹ thuật xuống Middleware để áp dụng bảo mật và quản lý giao dịch ở phạm vi ca sử dụng.
>
> IDE đã xác định ai chịu trách nhiệm và thuộc gói nào. Em chuyển sang hai cơ chế tiêu biểu mà các phần tử này áp dụng.

<a id="phan-dm"></a>

## 03:45–07:45 · Xác định các cơ chế thiết kế (DM)

### 03:45–04:55 · Đặc tả tám cơ chế theo ba mức

**Mở** Bảng 2.3, trang in 7, PDF 8. Chỉ lần lượt ba cột **phân tích → thiết kế → cài đặt**. [Tra phần DM](BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md#dm)

> Trong tài liệu này, nhóm xác định tám cơ chế gồm bảo mật, lưu trữ bền vững, giao dịch và đồng thời, giao tiếp, tiến trình chạy ngầm, tích hợp ngoài, ghi nhật ký và phân tán.
>
> Bảng 2.3 cho thấy ba mức ra quyết định. Mức phân tích hỏi hệ thống cần tính chất gì. Mức thiết kế chọn cách đáp ứng. Mức cài đặt chọn công nghệ dự kiến. Ví dụ, nhu cầu giữ dữ liệu nhất quán dẫn đến mô hình lưu trữ quan hệ và lớp truy xuất, rồi được ánh xạ sang MySQL InnoDB, JPA và JDBC. Nhóm có khung nhìn tĩnh để chỉ các thành phần, khung nhìn động để chỉ lúc chúng tương tác và bảng Pattern Binding để gắn các vai trò mẫu vào lớp của dự án.
>
> Em chọn hai hình để giải thích kỹ hơn. Một hình xử lý tranh chấp chỉ tiêu. Hình còn lại xử lý việc chạy theo lịch khi ứng dụng hoặc dữ liệu đã thay đổi.

### 04:55–06:15 · Giao dịch và đồng thời

**Mở** Hình 2.4.3c, trang in 28, PDF 29. Chỉ dòng B chờ khóa và dòng B đọc lại chỉ tiêu sau commit của A. [Hình DM 2.4.3c](hinh-kien-truc/dm-15.png)

> Ở hình này, nhóm đã đặc tả hai lượt xét duyệt tranh vị trí cuối. Giả sử đề tài đã có bốn sinh viên trên năm suất. A lấy khóa, kiểm tra chỉ tiêu hiện hành rồi duyệt người thứ năm. B đang chờ khóa. Khi A commit, B được tiếp tục, đọc lại trạng thái đủ năm người và từ chối yêu cầu của mình.
>
> Có hai quy tắc cần bảo vệ. Một đề tài có giới hạn số thành viên. Một sinh viên cũng chỉ được tham gia một đề tài trong cùng đợt. Khóa đề tài giải quyết tranh suất ở cùng một đề tài. Ràng buộc duy nhất theo cặp sinh viên–đợt trong StudentPeriodMembership giải quyết trường hợp hai đề tài cùng nhận một người.
>
> Với chấm điểm, nhóm đặc tả phối hợp theo lượt chấm để tổng hợp khi đủ các thành viên được phân công. Nếu hai lượt sửa cùng một phiếu, kiểm tra phiên bản phát hiện bản sửa dựa trên dữ liệu cũ. Việc chọn khóa và phiên bản đi theo loại dữ liệu đang tranh chấp.

### 06:15–07:45 · Lập lịch và công việc bền vững

**Mở** Hình 2.4.5b bản cập nhật, trang in 35, PDF 36. Chỉ hai bước **nhận việc** và **kiểm tra ca dưới khóa**. [Hình DM 2.4.5b](hinh-kien-truc/dm-2-4-5b-ban-pdf.png)

> Nhóm đã đặc tả cách lưu công việc theo lịch để ứng dụng có thể tiếp tục sau sự cố. Hình chia rõ bước nhận việc và bước xác nhận việc còn hợp lệ. Nhận nguyên tử giúp chỉ một worker nhận được công việc trong cùng lượt. Sau đó worker khóa bản ghi ca và kiểm tra giờ, trạng thái, phiên bản trong giao dịch cập nhật. Nếu ca đã đổi lịch, công việc mang phiên bản cũ được bỏ qua.
>
> Nhóm cũng mô tả hai loại việc khác cần giữ qua sự cố. OutboxEvent giữ ý định phát thông báo và được ghi trong cùng giao dịch với thay đổi nghiệp vụ. FacultySyncTask giữ bản chụp kết quả cần chuyển sang Khoa và được ghi trong giao dịch đóng ca. Worker xử lý các bản ghi đã commit. Cách đặt ranh giới này giúp dữ liệu, dấu vết và công việc cần làm tiếp đều có điểm khôi phục.
>
> Sau khi đã xác định các cơ chế, nhóm dùng tài liệu thực thi để chỉ ra phần việc thuộc luồng nào và thời điểm bắt đầu, kết thúc của chúng.

<a id="phan-ra"></a>

## 07:45–11:15 · Mô tả kiến trúc thực thi (RA)

### 07:45–09:10 · Sáu loại tiến trình và ba nhóm luồng

**Mở** Hình 3.1.1, trang in 27, PDF 28. Chỉ ApplicationServerProcess, ba nhóm luồng và đường dispatches. [Hình tổng quan RA 3.1.1](hinh-kien-truc/ra-20.png)

> Trong RA, nhóm xây dựng 19 lát cắt ca sử dụng và hợp nhất thành một mô hình thực thi. Mô hình có sáu loại tiến trình. Hai ngữ cảnh Web phục vụ người dùng chung và quản trị. Ứng dụng có một tiến trình trong cấu hình cơ sở. MySQL, ClamAV và sao lưu là ba đơn vị hỗ trợ.
>
> Bên trong tiến trình ứng dụng, nhóm phân ba loại luồng theo nguồn kích hoạt. HttpRequestThread xử lý yêu cầu đến từ trình duyệt. TaskSchedulerThread phát hiện công việc đến hạn. AsyncWorkerThread thực thi việc nền. Cạnh dispatches cho biết bộ lập lịch giao việc cho worker. Khi cuộc gọi Khoa chậm, phần chờ thuộc lượt xử lý nền, nên luồng lập lịch vẫn có thể phát hiện các việc khác.
>
> Ví dụ, tra cứu đề tài chủ yếu đọc và trả kết quả bằng luồng HTTP. Nộp báo cáo phải chờ kết quả quét để công nhận tệp. Email thông báo có thể do worker gửi sau. Các lát cắt sử dụng cùng mô hình tiến trình với những nhóm tham gia khác nhau.

### 09:10–10:30 · Phân bổ Form, Manager và subsystem khi chạy

**Mở** Hình 3.1.2, trang in 28, PDF 29. Chỉ hai Form trong hai ngữ cảnh Web, rồi chỉ các lớp nằm trong ApplicationServerProcess. [Hình phân bổ phần tử RA 3.1.2](hinh-kien-truc/ra-21.png)

> Kết quả tiếp theo là bảng phân bổ phần tử thiết kế vào tiến trình và luồng. Hình 3.1.2 lấy các phần tử tiêu biểu. TopicSearchForm thuộc ngữ cảnh trình duyệt người dùng. UserAccountManagementForm thuộc ngữ cảnh quản trị. TopicCatalogManager và UserAccountManager đều chạy trong tiến trình ứng dụng, cùng với NotificationSystem và BackgroundJobSchedulerSystem.
>
> Hình thoi đen ở phía tiến trình cho biết nơi chứa thể hiện của phần tử trong mô hình. Mũi tên invokes chỉ đường gọi logic từ Form tới Manager. Lời gọi thực tế đi qua biên HTTPS và Web API. Nhìn qua hai hình, em có thể giải thích cả lớp chạy ở đâu lẫn luồng nào thực hiện công việc. Ví dụ, nhận yêu cầu và lưu trạng thái dùng luồng HTTP, còn worker chuyển thông báo sau khi bản ghi đã được xác nhận.

### 10:30–11:15 · Vòng đời và bảng ánh xạ cài đặt

**Mở khi cần** Hình 3.3.4, trang in 36, PDF 37 và Bảng 3.4, trang in 38, PDF 39. [Hình vòng đời việc nền](hinh-kien-truc/ra-24.png)

> RA còn đặc tả khởi tạo, xử lý yêu cầu, công việc nền, dừng, phục hồi và sao lưu. Với việc nền, worker nhận một bản ghi đã lưu, xử lý, ghi kết quả rồi quay về pool. Nếu tiến trình cũ đã dừng hẳn, ứng dụng có thể phục hồi những việc còn dở khi khởi động lại.
>
> Bảng 3.4 ánh xạ các đơn vị này sang cấu trúc cài đặt dự kiến như ứng dụng Spring Boot, bộ lập lịch, bộ thực thi nền và MySQL. Phần tiếp theo đặt chúng lên các nút triển khai và xác định cách giao tiếp qua mạng.

<a id="phan-da"></a>

## 11:15–14:30 · Mô tả kiến trúc phân tán (DA)

### 11:15–12:25 · Các nút triển khai và đường kết nối

**Mở** Hình 2.1, trang in 5, PDF 6. Chỉ tuyến **trình duyệt → máy ứng dụng → MySQL**, rồi chỉ kho tệp, ClamAV và kho sao lưu. [Hình triển khai DA 2.1](hinh-kien-truc/da-1.png)

> Trong DA, nhóm hoàn thành mô hình triển khai và bảng kết nối. Ba cấp chính là trình duyệt, máy ứng dụng và máy dữ liệu. Bốn tầng ở IDE mô tả trách nhiệm phần mềm. Ba cấp ở đây mô tả vị trí thực thi.
>
> Trình duyệt gọi máy ứng dụng qua HTTPS. MySQL nằm trong mạng nội bộ. Bộ quét là một tiến trình hỗ trợ và có thể đặt cùng máy ứng dụng. Kho tệp giữ nội dung nhị phân. Theo phương án triển khai, kho sao lưu nằm ở miền sự cố độc lập để vẫn còn bản phục hồi nếu mất lưu trữ chính.
>
> Khi chỉ đường nối, em nêu cả hai đầu và cơ chế giao tiếp. Em sẽ lấy đường Web API, đường đẩy thông báo và đường chuyển dữ liệu sang Khoa làm ví dụ.

### 12:25–13:15 · Qua biên trình duyệt bằng Web API và DTO

**Mở** Hình 2.3a, chỉ **Presentation → Web API → nhóm hoạt động**. [Hình phân bổ gói Web API](hinh-kien-truc/da-3.png)

> Trước hết, nhóm áp dụng cơ chế phân tán vào cấu trúc gói. Presentation gửi yêu cầu qua Web API. Web API nhận dữ liệu, chuyển theo hợp đồng DTO và gọi nhóm hoạt động phù hợp. Ví dụ khi đăng nhập, trình duyệt gửi thông tin qua HTTPS. Phía máy chủ kiểm tra xác thực, cấp phiên khi hợp lệ và trả kết quả qua hợp đồng mạng. DTO giới hạn trường dữ liệu được trao đổi. Quyết định xác thực và nghiệp vụ vẫn thuộc các thành phần máy chủ.

### 13:15–14:30 · SSE và chuyển dữ liệu sang Khoa

**Mở** Hình 2.2.3.3, trang in 19, PDF 20. Chỉ lúc SSE kết nối lại và bước đọc bù. [Hình khôi phục SSE](hinh-kien-truc/da-7.png) · [Hình chuyển dữ liệu Khoa](hinh-kien-truc/da-6.png)

> Với thông báo, nhóm mô tả cơ chế SSE và đọc bù. Máy chủ kiểm tra phiên khi mở kênh. Worker phát thông báo sau khi dữ liệu được xác nhận. Nếu mất kết nối, trình duyệt kết nối lại khi phiên còn hiệu lực và đọc bù từ thông báo đã lưu. Định danh thông báo giúp loại mục trùng trên giao diện.
>
> Với Khoa, nhóm đặc tả chuyển bản chụp sau commit qua REST. Nếu hết thời gian chờ, lần thử lại dùng cùng bản chụp và mã chống trùng. Mức chống trùng đầu cuối phụ thuộc cách phía Khoa thực hiện hợp đồng.
>
> Bảng chế độ lỗi của DA ghi cách xử lý khi mất mạng, khi dịch vụ phụ trợ lỗi hoặc mất dữ liệu chính. Các mức độ trễ và thời gian phục hồi là mục tiêu thiết kế cần được kiểm chứng bằng đo tải và diễn tập phục hồi.

<a id="ket-luan"></a>

## 14:30–15:00 · Kết luận

**Chiếu** lại tên bốn tài liệu. Dừng ở 15:00.

> Tóm lại, nhóm đã hoàn thành bốn kết quả. IDE xác định subsystem, ánh xạ lớp và phân bổ gói. DM đặc tả tám cơ chế dùng chung. RA tổng hợp tiến trình, luồng và vòng đời. DA mô tả các nút, đường truyền và ứng xử khi lỗi. Bốn tài liệu cho phép truy từ một phần tử thiết kế tới cách nó thực sự chạy và giao tiếp trong phương án triển khai. Em xin hết phần trình bày và mời thầy cô đặt câu hỏi.

## Cách tập với đồng hồ

- Dùng các mốc **03:45**, **07:45**, **11:15** và **14:30** để chuyển tài liệu. Khi gần hết giờ của một phần, đọc câu nêu kết quả bàn giao rồi chuyển tiếp.
- Nếu chậm khoảng **20 giây**, rút một ví dụ phụ ở phần đang nói. Trong DM có thể rút ví dụ sửa phiếu. Trong RA có thể rút đoạn so sánh tra cứu và nộp báo cáo. Giữ phần nêu những gì đã hoàn thành.
- Phần hỏi đáp dùng các hình và câu trả lời theo từng tài liệu trong [báo cáo bảo vệ đầy đủ](BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md#bao-ve).
