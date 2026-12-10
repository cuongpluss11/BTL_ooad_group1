# Kịch bản bảo vệ thiết kế kiến trúc trong 15 phút

**Nhóm 1 · Hệ thống quản lý sinh viên nghiên cứu khoa học · Assignment 03**

Kịch bản đi theo một ca đăng ký được dời từ **10:00 sang 11:00**. Đến giờ đóng, danh sách được chốt trong MySQL. Khi máy chủ Khoa mất mạng hoặc mất phản hồi, kết quả đóng ca vẫn có thể tra cứu và việc chuyển dữ liệu vẫn có thể tiếp tục.

## Lịch nói và chuyển hình

| Thời gian | Thời lượng | Người nói | Nội dung cần chốt |
| --- | ---: | --- | --- |
| [00:00–00:45](#mo-dau) | 0:45 | A | Nêu tình huống và bốn câu hỏi kiến trúc. |
| [00:45–03:40](#phan-ide) | 2:55 | B | IDE xác định lớp, hợp đồng, hệ thống con và chiều phụ thuộc. |
| [03:40–07:30](#phan-dm) | 3:50 | C | DM giải thích khóa tranh suất, phiên bản lịch và giao dịch đóng ca. |
| [07:30–11:00](#phan-ra) | 3:30 | D | RA phân bổ sáu loại tiến trình, ba nhóm luồng và áp dụng vào UC 2.15. |
| [11:00–14:10](#phan-da) | 3:10 | E | DA phân bổ các nút, chỉ biên mạng và giải thích tình huống Khoa mất phản hồi. |
| [14:10–15:00](#ket-luan) | 0:50 | A | Chốt mạch liên kết và bằng chứng cần kiểm tra. |
| **Tổng** | **15:00** | | **Gồm thời gian chuyển người và chuyển hình.** |

A–E là vai trò để nhóm tự phân công. Nếu có bốn người nói, người trình bày IDE mở đầu và người trình bày DA kết luận. Khi tập, dùng mốc in đậm để chuyển hình. Bảng ghi cả **số trang in trên tài liệu** và **số trang trong trình xem PDF** của đúng bốn bản dùng để soạn kịch bản.

<a id="mo-dau"></a>

## 00:00–00:45 · Mở đầu

**Chiếu** tên đề tài và ba mốc: quản trị đặt lịch, đến giờ đóng, Khoa nhận kết quả.

> Kính thưa thầy cô, nhóm em trình bày kiến trúc hệ thống quản lý sinh viên nghiên cứu khoa học qua một tình huống. Quản trị viên đặt giờ đóng ca lúc 10 giờ, sau đó dời sang 11 giờ. Đến lúc chốt, hệ thống Khoa lại mất kết nối.
>
> Thiết kế cần trả lời ba việc. Làm sao tránh đóng theo lịch cũ? Khi nào danh sách được xem là đã chốt? Nếu Khoa chưa nhận được thì hệ thống tiếp tục từ đâu?
>
> Nhóm em dùng bốn tài liệu để trả lời theo thứ tự: phần tử nào chịu trách nhiệm, cơ chế nào giữ dữ liệu đúng, luồng nào chạy và dữ liệu đi qua các máy nào. Đầu tiên là phần tử thiết kế.

<a id="phan-ide"></a>

## 00:45–03:40 · Xác định các phần tử thiết kế (IDE)

### 00:45–01:50 · Bốn tầng và cách tách trách nhiệm

**Chiếu** Hình 5.1, trang in 27, PDF 28. Chỉ bốn tầng rồi chỉ cạnh Application đi trực tiếp xuống Middleware. [Mở Hình IDE 5.1](hinh-kien-truc/ide-7.png)

> Khi quản trị viên đổi lịch, biểu mẫu nhận giờ đóng mới và hiển thị kết quả. Lớp điều phối ở Application kiểm tra quyền và điều kiện đổi lịch. Business Services chứa trạng thái ca, hợp đồng lập lịch và lớp truy xuất. Middleware cung cấp phương tiện bảo mật, giao dịch và truy cập dữ liệu. Nếu giao diện còn giữ giờ cũ, máy chủ vẫn đọc thông tin hiện hành để quyết định.
>
> Mũi tên đi trực tiếp từ Application xuống Middleware cho phép áp dụng bảo mật và xác định ranh giới giao dịch ở ca sử dụng. Ví dụ, đổi ca và ghi việc theo giờ mới cần được phối hợp. Nếu chỉ ghi giờ mới rồi thao tác lưu việc thất bại, lịch hiển thị và việc sẽ chạy có thể lệch nhau.
>
> Khi chuyển từ phân tích sang thiết kế, nhóm tách phần có vai trò và vòng đời khác nhau. Quản trị tài khoản tác động quyền và phiên. Quản trị ca tác động cửa sổ đăng ký và việc theo lịch. Vì vậy UserAccountManager và RegistrationShiftManager có trách nhiệm riêng.

### 01:50–03:40 · Đọc một biểu đồ bối cảnh hệ thống con

**Chiếu** Hình 2.5.1, trang in 13, PDF 14. Đi theo **RegistrationShiftManager → IBackgroundJobSchedulerSystem**, rồi chỉ **ScheduledJob** ở bên phải và cạnh tới **IFacultyManagementSystem**. [Mở Hình IDE 2.5.1](hinh-kien-truc/ide-5.png)

> RegistrationShiftManager là lớp điều khiển của thao tác quản trị ca. Khi cần đặt lại giờ, lớp này sử dụng IBackgroundJobSchedulerSystem, tức hợp đồng của dịch vụ lập lịch. Mũi tên tam giác rỗng đi từ lớp đại diện hệ thống con lên giao diện cho biết ai thực hiện hợp đồng.
>
> Bản ghi RegistrationShift giữ lịch và trạng thái nghiệp vụ của ca. ScheduledJob giữ phần việc sẽ chạy, gồm mã đối tượng, giờ thực thi và phiên bản lịch. Một ca còn tồn tại sau khi công việc đóng ca hoàn tất. Hai đối tượng cần được phân biệt để khi tìm một việc cũ, worker có thể đối chiếu lại ca hiện hành.
>
> Hệ thống lập lịch phục vụ cả mốc của đợt nghiên cứu, ca đăng ký và lịch hẹn. Các bên gọi có thể dùng cùng cách lưu, hủy và phục hồi công việc. Khi một công việc đóng ca chạy, đường sang IFacultyManagementSystem dùng để ghi nhận yêu cầu chuyển kết quả đã chốt.
>
> Ở biên ngoài, Nhà trường cung cấp thông tin học vụ để đọc. Khoa nhận kết quả đã chốt và cần lưu trạng thái gửi để thử lại. Hai luồng có nguồn và cách xử lý lỗi khác nhau, nên nhóm tách UniversityDBSystem và FacultyManagementSystem. Bốn hệ thống con còn lại gom phần dùng chung gồm thông báo, an toàn tệp, lập lịch và audit.
>
> Như vậy IDE cho biết ai chịu trách nhiệm. Phần tiếp theo giải thích cơ chế nào giữ cho các lớp đó ra quyết định đúng khi hai thao tác xảy ra gần như đồng thời.

<a id="phan-dm"></a>

## 03:40–07:30 · Xác định các cơ chế thiết kế (DM)

### 03:40–05:00 · Tranh suất cuối trước khi đóng ca

**Chiếu** Hình 2.4.3c, trang in 28, PDF 29. Chỉ đoạn B chờ khóa, rồi chỉ lần B đọc lại sau khi A commit. [Mở Hình DM 2.4.3c](hinh-kien-truc/dm-15.png)

> DM đi từ vấn đề cần giải quyết, qua cách thiết kế, đến công nghệ dự kiến. Ví dụ, vấn đề là hai lượt duyệt có thể tranh một chỗ. Thiết kế dùng một điểm khóa trên tài nguyên chung và ràng buộc dữ liệu. Cài đặt dự kiến dựa trên giao dịch và khóa dòng của MySQL InnoDB.
>
> Giả sử đề tài đã nhận bốn người trên năm suất. Nếu A và B cùng dựa vào số bốn đã đọc, cả hai có thể nhận thêm một người. Hình vẽ A vào trước, giữ khóa, đọc lại chỉ tiêu, ghi quyết định rồi commit. B chờ, sau đó đọc trạng thái mới, thấy đủ năm người và dừng.
>
> Ngoài chỉ tiêu theo đề tài còn có điều kiện theo sinh viên. Hai đề tài khác nhau có thể cùng duyệt một người trong một đợt. StudentPeriodMembership lưu tư cách tham gia và có ràng buộc duy nhất theo cặp sinh viên, đợt. Khóa đề tài bảo vệ số chỗ, còn ràng buộc thành viên bảo vệ điều kiện mỗi sinh viên có tối đa một đề tài trong đợt.

### 05:00–07:30 · Lịch đổi và ranh giới giao dịch đóng ca

**Chiếu** Hình 2.4.5b, trang in 35, PDF 36. Dùng hình trích từ PDF mới. Phóng vào bước **3.2.1 nhận việc**, **3.2.2 kiểm tra dưới khóa**, nhánh **SKIPPED** và mốc **commit**. [Mở Hình DM 2.4.5b đã cập nhật](hinh-kien-truc/dm-2-4-5b-ban-pdf.png)

> Khi quản trị viên lưu lịch, hệ thống ghi công việc theo lịch cùng thay đổi của ca. Sau commit, scheduler mới thấy việc đủ điều kiện để nhận. Vì bản ghi tồn tại trong MySQL, ứng dụng có thể tìm việc bị lỡ hoặc đang dở khi khởi động lại.
>
> Đến 10 giờ, giả sử worker đã nhận công việc cũ. Bước nhận nguyên tử chuyển trạng thái từ chờ sang đang chạy và xác định ai được xử lý. Worker còn phải kiểm tra ca có giữ lịch đó hay không. Ở khung giao dịch nghiệp vụ, worker khóa dòng RegistrationShift, đọc lại trạng thái, giờ đến hạn và phiên bản, rồi quyết định trong khi vẫn giữ khóa.
>
> Nếu lượt đổi giờ sang 11 giờ đã commit trước khi worker lấy được khóa, worker thấy phiên bản mới và đánh dấu việc 10 giờ là SKIPPED. Nếu việc còn hiệu lực, worker mới đóng ca theo phiên bản hiện hành. Điểm cần chỉ trên hình là bước đọc lại và bước ghi đều nằm trong cùng phạm vi giao dịch. Thao tác đổi lịch cũng cập nhật bản ghi ca đó.
>
> Lúc đóng hợp lệ, nhóm ghi trạng thái ca, chốt danh sách và lưu FacultySyncTask trong cùng giao dịch. Audit của thay đổi cũng được ghi theo thiết kế. Nếu có thông báo, ý định phát được lưu qua outbox. Nếu giao dịch hoàn tác, tác vụ chuyển tương ứng chưa được xác nhận và worker tích hợp sẽ chưa lấy được tác vụ đó. Lỗi tạm thời có thể được ghi lại để thử lại sau khi giao dịch lỗi đã hoàn tác.
>
> Sau commit, worker tích hợp mới dùng bản chụp để gọi Khoa. Đây là cách giữ nhất quán trong MySQL và tránh giữ khóa nghiệp vụ trong lúc chờ mạng. Để thấy ai chạy từng đoạn, em chuyển sang kiến trúc thực thi.

<a id="phan-ra"></a>

## 07:30–11:00 · Mô tả kiến trúc thực thi (RA)

### 07:30–08:55 · Từ mô hình tiến trình đến ba nhóm luồng

**Chiếu** Hình 3.1.1, trang in 27, PDF 28. Chỉ **ApplicationServerProcess** và cạnh **dispatches**. [Mở Hình RA 3.1.1](hinh-kien-truc/ra-20.png)

> Hình này tổng hợp các lát cắt ca sử dụng. Sáu loại tiến trình gồm hai ngữ cảnh Web, một tiến trình ứng dụng và ba đơn vị hỗ trợ là MySQL, ClamAV và sao lưu. Hai ngữ cảnh Web giúp phân biệt giao diện người dùng và quản trị. Quyền thao tác vẫn được kiểm tra tại máy chủ.
>
> Nhóm đặt các lớp điều phối và sáu hệ thống con trong cùng ApplicationServerProcess. Chúng cộng tác trên cùng dữ liệu và có thể phối hợp trong giao dịch cục bộ. Một tiến trình có thể chứa nhiều luồng, còn một luồng có thể phục vụ nhiều lượt công việc trong thời gian sống của nó.
>
> Trong khung ứng dụng có ba nguồn kích hoạt. Yêu cầu người dùng đi vào HttpRequestThread. Đồng hồ và lịch đã ghi kích hoạt TaskSchedulerThread. Khi việc đã sẵn sàng, AsyncWorkerThread thực hiện xử lý nền. Cạnh dispatches cho biết scheduler chuyển việc sang worker. Nhờ tách trách nhiệm này, một lần gọi Khoa chậm không cần chiếm luồng đang dò các ca đến hạn.

### 08:55–11:00 · Ba lượt xử lý trong UC 2.15

**Chiếu** Hình 2.15, trang in 22, PDF 23. Chỉ lần lượt **AdminBrowserProcess → HTTP → scheduler → worker**. [Mở Hình RA 2.15](hinh-kien-truc/ra-15.png)

> Lượt thứ nhất bắt đầu khi quản trị viên gửi giờ đóng mới. Luồng HTTP kiểm tra quyền và tính hợp lệ, gọi RegistrationShiftManager, lưu thay đổi và công việc theo lịch rồi trả kết quả. Sau đó luồng quay về pool. Quản trị viên có thể đóng trình duyệt, còn bản ghi lịch vẫn tồn tại.
>
> Lượt thứ hai bắt đầu khi đến hạn. TaskSchedulerThread tìm việc đủ điều kiện. Worker nhận việc, áp dụng kiểm tra phiên bản và thực thi đóng ca nếu hợp lệ. Nếu tiến trình dừng qua giờ đóng, phương án một ứng dụng cho phép quét việc quá hạn và việc dở khi khởi động lại, sau khi xác định tiến trình cũ đã dừng. Lúc nhận lại, worker vẫn phải dùng dữ liệu hiện hành.
>
> Lượt thứ ba là chuyển kết quả. FacultySyncWorker nhận tác vụ đã commit, gửi bản chụp và ghi kết quả hoặc trạng thái cần thử lại. ScheduledJob trả lời cần chạy việc gì vào thời điểm nào. FacultySyncTask giữ nội dung đã chốt và tiến độ chuyển. Nếu đóng ca thành công nhưng gửi chậm, trạng thái của hai bản ghi có thể khác nhau một cách hợp lệ.
>
> UC 2.15 dùng cả ba nhóm luồng. UC tra cứu chủ yếu cần luồng HTTP để đọc và trả kết quả. Nộp báo cáo cần kết quả quét để công nhận tệp, còn thông báo cho giảng viên có thể phát sau. Nhìn mỗi hình theo chỗ phải chờ sẽ hiểu vì sao nhóm dùng chung mô hình mà từng ca xuất hiện các thành phần khác nhau.
>
> Sau đây là nơi những bước vừa nêu thực sự đi qua mạng.

<a id="phan-da"></a>

## 11:00–14:10 · Mô tả kiến trúc phân tán (DA)

### 11:00–12:20 · Đặt các tiến trình lên nút

**Chiếu** Hình 2.1, trang in 5, PDF 6. Đi từ **Administrator Workstation → Application Server → Internal Database**. Sau đó chỉ **Khoa**, **kho tệp** và **kho sao lưu độc lập**. [Mở Hình DA 2.1](hinh-kien-truc/da-1.png)

> Ở trên cùng là các ngữ cảnh trình duyệt. Giao diện chạy tại máy người dùng và gọi Web API qua HTTPS. Tại biên, DTO quy định dữ liệu được truyền. Máy ứng dụng kiểm tra phiên, quyền và điều phối nghiệp vụ. Máy dữ liệu giữ MySQL trong mạng nội bộ.
>
> Nhìn theo triển khai có ba cấp chính là trình duyệt, ứng dụng và dữ liệu. Nhìn theo trách nhiệm phần mềm có bốn tầng đã thấy ở IDE. Trên cùng sơ đồ này, bộ quét có thể chạy cạnh ứng dụng để kiểm tra tệp. Kho tệp giữ nội dung nhị phân. Kho sao lưu đặt ở miền sự cố độc lập theo phương án triển khai để còn bản phục hồi nếu lưu trữ chính mất.
>
> Khi quản trị viên đổi lịch, chỉ đi qua biên trình duyệt–máy chủ rồi tới MySQL. Đường sang Khoa ở bên phải chỉ phát sinh khi có dữ liệu cần chuyển. Giờ em phóng vào đúng lúc kết quả đi qua biên mạng đó.

### 12:20–14:10 · Khoa đã nhận nhưng ứng dụng chưa biết kết quả

**Chiếu** Hình 2.2.3.2, trang in 18, PDF 19. Chỉ đường gọi từ **FacultySyncWorker**, rồi dừng ở nhánh **timeout hoặc thử lại**. [Mở Hình DA 2.2.3.2](hinh-kien-truc/da-6.png)

> Trước đường gọi này, ứng dụng đã commit việc đóng ca và FacultySyncTask. Nếu ứng dụng dừng ngay sau commit, tác vụ vẫn tồn tại. Worker có thể tiếp tục từ bản chụp đã chốt thay vì đóng ca thêm lần nữa.
>
> Giả sử hệ thống Khoa ghi thành công nhưng phản hồi bị mất. Từ phía gửi, timeout chỉ cho biết kết quả chưa rõ. Lần thử lại phải mang đúng bản chụp và cùng mã chống trùng. Nếu phía Khoa nhận diện được cùng mã theo hợp đồng, lần gửi lại không tạo thêm tác động nghiệp vụ. Nếu còn lỗi tạm thời, worker lưu trạng thái và thời điểm thử tiếp. Lỗi dữ liệu hoặc hết số lần thử cần được ghi để xử lý.
>
> Cơ chế này giữ được hai trạng thái cần theo dõi. Ca có thể đã đóng trong hệ thống NCKH, còn kết quả chuyển Khoa đang chờ. Đối với thông báo trên Web, SSE giúp đẩy sự kiện tới trình duyệt đang kết nối. Nếu rớt kết nối, ứng dụng có thể mở lại kênh và đọc bù từ dữ liệu đã lưu khi phiên còn hợp lệ.
>
> Bản thiết kế mô tả hợp đồng giả lập và mục tiêu kiểm chứng. Để đánh giá thời gian đồng bộ hay thời gian khôi phục, nhóm cần đo với tình huống tải và lỗi cụ thể. Ví dụ, khi phục hồi phải kiểm tra cả bản ghi báo cáo và tệp vật lý liên quan.

<a id="ket-luan"></a>

## 14:10–15:00 · Kết luận

**Chiếu** lại ba mốc của tình huống mở đầu. Dừng lời ở 15:00 rồi chuyển sang phần hỏi đáp.

> Trở lại ca dời từ 10 giờ sang 11 giờ. IDE chỉ ra lớp quản lý ca và hợp đồng lập lịch. DM cho thấy worker kiểm tra phiên bản dưới khóa và lưu bản chụp cùng giao dịch đóng ca. RA phân biệt lượt người dùng đặt lịch, lượt đến hạn và lượt worker chuyển kết quả. DA chỉ ra một biên chốt dữ liệu nội bộ và một biên mạng có thể mất phản hồi.
>
> Để kiểm tra lập luận, nhóm có thể diễn lại hai tình huống: việc 10 giờ đã được nhận sau khi ca đổi giờ, và Khoa đã ghi nhưng phía gửi bị timeout. Kết quả cần thấy là ca chạy đúng phiên bản và việc chuyển còn truy vết được. Nhóm em xin hết phần trình bày và xin mời thầy cô đặt câu hỏi.

## Khi tập và khi hội đồng hỏi sâu

- Nếu chậm hơn **20 giây** ở mốc **07:30**, rút phần so sánh ba ca ở cuối RA. Giữ đoạn đóng ca, giao dịch và thử lại vì đây là đường nối qua cả bốn tài liệu.
- Nếu hình phức tạp, trỏ đúng vị trí đã ghi trước khi nói. Hình 2.4.5b chỉ cần phóng vào khung giao dịch và hai nhánh của nó. Hình DA 2.2.3.2 chỉ cần trỏ từ mốc commit tới đường gọi Khoa.
- Nếu được hỏi **nhận việc nguyên tử khác khóa ca thế nào**, nói rõ đối tượng được bảo vệ. Nhận việc kiểm soát hai worker cùng nhận một ScheduledJob. Khóa ca bảo vệ quyết định đóng theo lịch còn hiệu lực.
- Nếu được hỏi **chấm điểm đồng thời**, giải thích hai thành viên cuối có phiếu riêng nhưng cùng tranh bước tổng hợp. Người lấy khóa lượt chấm sau đọc lại tập phiếu hiện hành. [Hình DM 2.4.3d](hinh-kien-truc/dm-16.png)
- Nếu được hỏi **trường hợp thiếu quyền**, phân biệt xác thực phiên với quyền trên từng đối tượng. Ví dụ, có vai trò giảng viên vẫn phải đúng người hướng dẫn thì mới được xử lý đề tài.
- Nếu được hỏi **chỉ tiêu 5 phút, RPO hoặc RTO đã đạt chưa**, nêu chúng là mục tiêu thiết kế. Trình bày cách đo từ lúc đóng ca tới lúc Khoa xác nhận, hoặc từ lúc diễn tập mất dữ liệu tới lúc phục hồi nghiệp vụ và kiểm tra tệp.

## Vị trí đối chiếu trong bốn PDF

| Tài liệu | Vị trí sử dụng |
| --- | --- |
| Xác định các phần tử thiết kế | Hình 5.1, Hình 2.5.1 và Bảng 3.1 về ánh xạ phần tử. |
| Xác định các cơ chế thiết kế | Hình 2.4.3c, Hình 2.4.5b bản cập nhật và Hình 2.4.6d về đồng bộ Khoa. |
| Mô tả kiến trúc thực thi | Hình 3.1.1, Hình 2.15 và mục 3.3.5 về dừng, phục hồi. |
| Mô tả kiến trúc phân tán | Hình 2.1, Hình 2.2.3.2 và Bảng 2.3 về chế độ lỗi. |

[Đọc báo cáo bảo vệ đầy đủ](BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md)
