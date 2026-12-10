# Kịch bản bảo vệ thiết kế kiến trúc trong 15 phút

**Nhóm 1 · Hệ thống quản lý sinh viên nghiên cứu khoa học · Assignment 03**

**Một người trình bày toàn bộ.** Trong từng phần, nêu sản phẩm nhóm đã hoàn thành, chỉ vào bảng hoặc hình làm bằng chứng, rồi giải thích một quyết định thiết kế. Phần hỏi đáp bắt đầu sau 15:00.

| Thời gian | Thời lượng | Kết quả cần trình bày |
| --- | ---: | --- |
| [00:00–00:45](#mo-dau) | 0:45 | Giới thiệu phạm vi và bốn tài liệu. |
| [00:45–03:45](#phan-ide) | 3:00 | Ánh xạ lớp phân tích, xác định hệ thống con, phân tầng và đóng gói. |
| [03:45–07:45](#phan-dm) | 4:00 | Đặc tả tám cơ chế, mô hình tĩnh và động, ánh xạ vai trò vào phần tử thiết kế. |
| [07:45–11:15](#phan-ra) | 3:30 | Xây dựng 19 lát cắt, hợp nhất tiến trình và luồng, mô tả các vòng đời. |
| [11:15–14:30](#phan-da) | 3:15 | Xây dựng mô hình triển khai, áp dụng cơ chế phân tán và mô tả cách xử lý lỗi. |
| [14:30–15:00](#ket-luan) | 0:30 | Tóm tắt bốn kết quả bàn giao. |
| **Tổng** | **15:00** | **Gồm thời gian chuyển hình.** |

Số trang dưới đây ghi theo hai cách. **Trang in** là số ở chân trang. **PDF** là thứ tự trang trong trình xem và tính cả bìa. Các liên kết ảnh mở nhanh những hình đã có trên GitHub.

<a id="mo-dau"></a>

## 00:00–00:45 · Mở đầu

**Chiếu** tên đề tài và tên bốn tài liệu.

> Kính thưa thầy cô, em xin trình bày phần thiết kế kiến trúc của hệ thống quản lý sinh viên nghiên cứu khoa học. Trong Assignment 03, nhóm em hoàn thành bốn tài liệu. Tài liệu thứ nhất xác định các lớp và hệ thống con. Tài liệu thứ hai đặc tả những cơ chế dùng chung. Tài liệu thứ ba mô tả cách các phần tử hoạt động trong tiến trình và luồng. Tài liệu thứ tư phân bổ các đơn vị thực thi lên các nút triển khai.
>
> Trong từng phần, em sẽ nêu nhóm đã xây dựng được gì và giải thích các quyết định chính trên một số bảng, hình tiêu biểu.

<a id="phan-ide"></a>

## 00:45–03:45 · Xác định các phần tử thiết kế (IDE)

### 00:45–02:05 · Ánh xạ từ phân tích sang thiết kế

**Mở** Bảng 3.1, trang in 16–20, PDF 17–21. Dừng ở các dòng tài khoản trên trang in 19, PDF 20. Sau đó chỉ Bảng 3.2 ở trang in 20, PDF 21. [Tra bảng trong báo cáo](BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md#ide)

> Kết quả đầu tiên của nhóm là bảng truy vết từ lớp phân tích sang phần tử thiết kế. Mô hình thiết kế có 21 Form hoặc View, 11 lớp điều phối và 20 thực thể miền. Bảng cho biết lớp nào giữ nguyên trách nhiệm, nhóm trách nhiệm nào cần tách và thực thể nào được bổ sung để đáp ứng quy tắc.
>
> Ví dụ, mô hình phân tích phân biệt các loại tài khoản theo vai trò. Khi thiết kế, một người có thể vừa hướng dẫn vừa làm thành viên hội đồng. Nhóm dùng Account để giữ danh tính, Role để biểu diễn vai trò và AccountRole để lưu việc gán. Khi thu hồi vai trò hội đồng, ta chỉ thay quan hệ gán và vẫn giữ được danh tính cùng lịch sử của người đó.
>
> Bảng 3.2 ghi thêm các phần tử phát sinh từ cơ chế thiết kế. StudentPeriodMembership giữ tư cách tham gia theo sinh viên và đợt. NotificationRecipient giữ trạng thái của từng người nhận. Các phần tử này giúp biểu diễn chính xác những điều kiện mà lớp phân tích ban đầu chưa cần mô tả chi tiết.

### 02:05–03:45 · Sáu hệ thống con và bốn tầng logic

**Mở** Hình 5.1, trang in 27, PDF 28. Sau đó mở Hình 2.5.1, trang in 13, PDF 14, để chỉ một giao diện hệ thống con. [Hình bốn tầng](hinh-kien-truc/ide-7.png) · [Hình bối cảnh lập lịch](hinh-kien-truc/ide-5.png)

> Kết quả thứ hai là xác định sáu hệ thống con và hợp đồng của từng hệ thống. Hai hệ thống con bọc tích hợp Nhà trường và Khoa. Nhà trường là nguồn học vụ để đọc. Khoa nhận dữ liệu đã chốt, nên cần lưu tiến độ chuyển và hỗ trợ thử lại. Bốn hệ thống còn lại dùng chung cho thông báo, an toàn tệp, lập lịch và kiểm toán.
>
> Trên hình lập lịch, nhiều lớp điều phối gọi cùng giao diện IBackgroundJobSchedulerSystem. Tam giác rỗng hướng về giao diện, cho biết BackgroundJobSchedulerSystem thực hiện hợp đồng. Manager chỉ cần biết yêu cầu lập lịch nào được cung cấp. Bản ghi ScheduledJob và cách phục hồi thuộc phía dịch vụ lập lịch.
>
> Nhóm sắp các phần tử vào bốn tầng. Presentation nhận thao tác. Application điều phối ca sử dụng. Business Services cung cấp mô hình miền, truy xuất và dịch vụ dùng chung. Middleware cung cấp bảo mật, giao dịch và hạ tầng kỹ thuật. Cạnh Application xuống Middleware giúp lớp điều phối áp dụng phân quyền và đặt ranh giới giao dịch quanh cả ca sử dụng.
>
> Như vậy IDE bàn giao danh sách phần tử, giao diện và cấu trúc phụ thuộc. DM tiếp tục đặc tả cách các phần tử đó cộng tác để giải quyết vấn đề kỹ thuật.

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

### 07:45–09:30 · Hợp nhất 19 lát cắt thành mô hình tiến trình

**Mở** Hình 3.1.1, trang in 27, PDF 28. Chỉ ApplicationServerProcess và ba nhóm luồng nằm dưới. [Hình RA 3.1.1](hinh-kien-truc/ra-20.png)

> Trong RA, nhóm xây dựng 19 biểu đồ, mỗi biểu đồ là một lát cắt theo ca sử dụng. Các lát cắt được hợp nhất thành mô hình có sáu loại tiến trình. Hai ngữ cảnh Web phục vụ người dùng chung và quản trị. Ứng dụng chạy trong một tiến trình ở cấu hình cơ sở. Ba đơn vị hỗ trợ là MySQL, bộ quét ClamAV và tiến trình sao lưu.
>
> Việc gom các phần tử cộng tác vào cùng ứng dụng xuất phát từ thiết kế lớp và giao dịch dùng chung. Việc tách luồng xuất phát từ nguồn kích hoạt. Yêu cầu từ trình duyệt dùng HttpRequestThread. Mốc thời gian được TaskSchedulerThread phát hiện. Công việc đã sẵn sàng được AsyncWorkerThread xử lý. Trên hình, cạnh dispatches thể hiện scheduler giao việc cho worker.
>
> Đây cũng là cách giải thích sự khác nhau giữa các lát cắt. Tra cứu đề tài chủ yếu cần luồng HTTP truy vấn rồi trả dữ liệu. Nộp báo cáo cần chờ kết quả quét trước khi công nhận tệp. Gửi thông báo có thể xử lý sau khi nghiệp vụ đã hoàn thành. Vì vậy trong mỗi hình chỉ xuất hiện những đơn vị cần cho ca đó.
>
> Nhóm còn lập bảng ánh xạ để người đọc tìm được Form, Manager, subsystem và thành phần kỹ thuật nằm trong ngữ cảnh thực thi nào.

### 09:30–11:15 · Mô tả vòng đời và phục hồi

**Mở** Hình 3.3.4 và phần dừng, phục hồi ngay dưới hình, trang in 36, PDF 37. [Hình RA 3.3.4](hinh-kien-truc/ra-24.png)

> RA còn đặc tả trình tự khởi tạo, xử lý yêu cầu, vòng đời công việc nền, dừng và phục hồi, cùng vòng đời của từng lượt sao lưu. Em lấy hình công việc nền để chỉ ba mốc. Đầu tiên scheduler phát hiện công việc đến hạn hoặc worker phát hiện việc sẵn sàng. Tiếp theo worker nhận việc và kiểm tra tính hợp lệ. Cuối cùng worker ghi kết quả, lịch thử lại hoặc trạng thái kết thúc, rồi luồng quay về pool.
>
> Khi dừng có kiểm soát, ứng dụng ngừng nhận yêu cầu và việc mới, cho các lượt đang chạy thời gian hoàn tất trong giới hạn rồi mới giải phóng tài nguyên. Nếu tiến trình dừng đột ngột, bản ghi có thể vẫn ở trạng thái đang chạy. Với cấu hình một ứng dụng, cơ chế khởi động lại tìm việc dở và việc quá hạn để phục hồi sau khi tiến trình cũ đã dừng.
>
> Bảng 3.4 nối các phần tử này với phương án hiện thực. Ví dụ, ứng dụng dùng một JVM Spring Boot, bổ sung bộ lập lịch và bộ thực thi công việc nền, còn MySQL và ClamAV là các dịch vụ hỗ trợ. Từ mô hình thực thi đó, tài liệu phân tán tiếp tục chỉ ra mỗi đơn vị chạy ở nút nào và giao tiếp qua đường nào.

<a id="phan-da"></a>

## 11:15–14:30 · Mô tả kiến trúc phân tán (DA)

### 11:15–12:45 · Mô hình triển khai và phụ thuộc qua biên Web

**Mở** Hình 2.1, trang in 5, PDF 6. Chỉ tuyến **trình duyệt → ứng dụng → CSDL**, rồi chỉ kho tệp, ClamAV và kho sao lưu. [Hình DA 2.1](hinh-kien-truc/da-1.png)

> Trong DA, nhóm hoàn thành mô hình triển khai, bảng kết nối và sơ đồ các gói sau khi áp dụng cơ chế phân tán. Cấu hình cơ sở có ba cấp chính là trình duyệt, máy ứng dụng và máy dữ liệu. Chúng trả lời về nơi chạy. Bốn tầng ở IDE trả lời về trách nhiệm phần mềm.
>
> Trình duyệt trao đổi với máy ứng dụng qua HTTPS. MySQL nằm trong mạng nội bộ. Bộ quét là một tiến trình độc lập và có thể đặt cùng máy ứng dụng. Kho tệp giữ nội dung nhị phân. Kho sao lưu nằm ở miền sự cố độc lập trong phương án triển khai để vẫn còn bản phục hồi khi mất lưu trữ chính.
>
> Ở biên Web, nhóm dùng HTTP API và DTO để mô tả dữ liệu trao đổi. Các lớp giao diện nhận và hiển thị dữ liệu. Máy chủ vẫn kiểm tra quyền và thực hiện các thay đổi trong giao dịch. SSE bổ sung đường đẩy thông báo từ máy chủ, còn các thao tác của người dùng đi qua đường yêu cầu và phản hồi.

### 12:45–14:30 · Ba tương tác phân tán và cách xử lý lỗi

**Mở** Hình 2.2.3.3, trang in 19, PDF 20. Chỉ phần mở SSE và phần đọc bù. Khi nhắc chế độ lỗi, chuyển sang Bảng 2.3, trang in 20, PDF 21. [Hình DA 2.2.3.3](hinh-kien-truc/da-7.png)

> Nhóm mô tả ba tương tác qua mạng bằng sơ đồ tuần tự. Thứ nhất là đăng nhập qua Web API và cấp phiên. Thứ hai là chuyển bản chụp kết quả sang Khoa sau commit. Thứ ba là phát thông báo và khôi phục kết nối SSE.
>
> Em chỉ vào hình thứ ba. Máy chủ kiểm tra phiên khi trình duyệt mở kênh. Khi có thông báo đã được xác nhận, worker mới phát. Nếu mạng rớt, trình duyệt kết nối lại khi phiên còn hiệu lực, rồi truy vấn những thông báo đã lưu để đọc bù và loại trùng theo định danh. Thiết kế dùng kênh đẩy cho phản hồi nhanh và đường truy vấn bền vững để bù lúc kết nối không sẵn sàng.
>
> Trong bảng chế độ lỗi, nhóm nêu ứng xử riêng cho từng biên. Nếu Nhà trường lỗi, thao tác đồng bộ học vụ giữ dữ liệu cục bộ. Nếu Khoa chưa phản hồi, tác vụ chuyển kết quả được giữ để thử lại theo chính sách. Nếu lưu trữ chính bị mất, việc phục hồi phải đối soát cả MySQL và tệp. Thời gian đồng bộ và chỉ tiêu phục hồi là mục tiêu của phương án. Muốn xác nhận mức đạt, nhóm cần đo tải và diễn tập khôi phục theo điều kiện đã nêu.

<a id="ket-luan"></a>

## 14:30–15:00 · Kết luận

**Chiếu** lại tên bốn tài liệu. Dừng ở 15:00.

> Tóm lại, nhóm đã hoàn thành bốn kết quả. IDE xác định phần tử và hợp đồng. DM đặc tả tám cơ chế dùng chung. RA tổng hợp tiến trình, luồng và vòng đời. DA mô tả các nút, đường truyền và ứng xử khi lỗi. Bốn tài liệu cho phép truy từ một phần tử thiết kế tới cách nó thực sự chạy và giao tiếp trong phương án triển khai. Em xin hết phần trình bày và mời thầy cô đặt câu hỏi.

## Cách tập với đồng hồ

- Dùng các mốc **03:45**, **07:45**, **11:15** và **14:30** để chuyển tài liệu. Khi gần hết giờ của một phần, đọc câu nêu kết quả bàn giao rồi chuyển tiếp.
- Nếu chậm khoảng **20 giây**, rút một ví dụ phụ ở phần đang nói. Trong DM có thể rút ví dụ sửa phiếu. Trong RA có thể rút đoạn so sánh tra cứu và nộp báo cáo. Giữ phần nêu những gì đã hoàn thành.
- Phần hỏi đáp dùng các hình và câu trả lời theo từng tài liệu trong [báo cáo bảo vệ đầy đủ](BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md#bao-ve).
