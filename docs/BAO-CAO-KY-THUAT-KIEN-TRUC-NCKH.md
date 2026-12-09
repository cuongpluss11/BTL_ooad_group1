# Bảo vệ thiết kế kiến trúc hệ thống quản lý sinh viên nghiên cứu khoa học

**Nhóm 1 · UET · Assignment 03**

Một giảng viên mở hai đơn khi đề tài còn đúng một suất. Cả hai màn hình đều hiển thị “còn chỗ”. Nếu hai lượt duyệt cùng thành công, dữ liệu sai dù từng màn hình đều làm đúng việc của nó. Ví dụ này giải thích ba quyết định xuyên suốt thiết kế. Giao diện thể hiện ý định. Máy chủ kiểm tra quy tắc trên trạng thái mới nhất. Kho dữ liệu bảo vệ thay đổi dùng chung đến khi giao dịch kết thúc.

Sau khi duyệt, sinh viên cần nhận thông báo. Nếu hệ thống thư ngừng hoạt động, quyết định hợp lệ vẫn phải được lưu và có thể tra cứu. Vì thế thiết kế còn phân biệt **việc phải cùng thành công** với **việc được phép hoàn thành sau**. Hai ranh giới này giải thích phần lớn các lớp, luồng và liên kết trong báo cáo.

| Khi được hỏi | Mở phần |
|---|---|
| Vì sao chia tầng, gói, hệ thống con và nút? | [1. Lập luận kiến trúc](#kien-truc) |
| Từng lớp giữ trách nhiệm gì, vì sao tách? | [2. Phân biệt các lớp](#lop) |
| Cách đọc ký hiệu, mũi tên và bội số? | [3. Đọc UML](#uml) |
| Từ lớp phân tích đến phần tử thiết kế | [4. IDE · 8 hình](#ide) |
| Bảo mật, lưu trữ, giao dịch, giao tiếp, việc nền, tích hợp, nhật ký và phân tán | [5. DM · 32 hình](#dm) |
| Tiến trình nào chạy từng ca sử dụng? | [6. RA · 25 hình](#ra) |
| Thành phần đặt ở đâu, lỗi mạng xử lý thế nào? | [7. DA · 7 hình](#da) |
| Trình bày xuyên bốn tài liệu, phản biện và kiểm chứng | [8. Bảo vệ](#bao-ve) |

**Quy ước nguồn.** Bốn phần hình theo bộ *Thiết kế kiến trúc* ngày 09/12/2026. Mỗi hình giữ số của tài liệu gốc và có tiền tố để tránh nhầm số trùng. Bấm vào ảnh để phóng lớn. Phần diễn giải sử dụng các giả định của mô hình. Tình huống phản ví dụ và phép thử dùng để đánh giá thiết kế. Các con số năng lực, thời hạn phục hồi và độ trễ là mục tiêu cần đo. [Thư mục tài liệu của nhóm](https://drive.google.com/drive/folders/1H4vd_T3erZU_Dc7h0-4Fq-0Hkn3Y8OLy)

<a id="kien-truc"></a>

## 1. Từ yêu cầu đến quyết định kiến trúc

### 1.1. Vì sao cần bốn tài liệu?

| Tài liệu | Câu hỏi cần chứng minh | Cùng xét một lần đóng ca |
|---|---|---|
| IDE · Xác định phần tử | Ai chịu trách nhiệm và hợp đồng nào được dùng chung? | Ca thuộc miền nghiên cứu. Dịch vụ lập lịch và dịch vụ tích hợp Khoa có hai trách nhiệm riêng. |
| DM · Xác định cơ chế | Nhiều ca sử dụng cùng giải quyết một vấn đề kỹ thuật thế nào? | Lưu lịch bền vững, kiểm tra phiên bản, chốt dữ liệu cùng yêu cầu chuyển và thử lại khi cần. |
| RA · Kiến trúc thực thi | Ai kích hoạt, ai chờ, ai có thể chạy đồng thời? | Luồng lập lịch phát hiện đến hạn. Luồng xử lý nhận việc. Một lượt khác chuyển kết quả. |
| DA · Kiến trúc phân tán | Dữ liệu đi qua nút nào và ở đâu có thể mất liên lạc? | Máy ứng dụng ghi MySQL nội bộ rồi gọi dịch vụ Khoa qua mạng. Hai phía có thể biết kết quả ở hai thời điểm khác nhau. |

Một lớp xuất hiện ở nhiều hình vì mỗi hình giữ lại một loại thông tin. Ví dụ, ở IDE có thể thấy hợp đồng lập lịch, ở DM thấy cách lưu việc, ở RA thấy luồng thực hiện, ở DA thấy máy nào phải còn hoạt động. Đếm các lần xuất hiện thành nhiều bản sao của lớp sẽ dẫn tới suy luận sai về triển khai.

### 1.2. Bốn tầng logic, ba cấp triển khai, sáu hệ thống con

| Tầng | Quyết định thuộc tầng | Vì sao đặt ở đây? | Chi phí phải chấp nhận |
|---|---|---|---|
| Presentation | Trình bày, nhận thao tác, báo lỗi, làm mới dữ liệu | Giao diện thay đổi theo vai trò và thiết bị. Kiểm tra sớm giúp phản hồi nhanh. | Dữ liệu trên trang có thể cũ. Điều kiện quan trọng phải kiểm tra lại ở máy chủ. |
| Application | Tiếp nhận qua Web API, điều phối ca sử dụng, xác định phạm vi giao dịch và quyền trên đối tượng | Một quyết định có thể cần hồ sơ, đề tài, đơn và thông báo. Chỉ nhìn từng thực thể sẽ thiếu ngữ cảnh. | Manager dễ quá lớn nếu chứa cả định dạng mạng, truy vấn và thuật toán tích hợp. |
| Business Services | Mô hình miền, truy xuất dữ liệu và sáu dịch vụ dùng chung | Quy tắc và hợp đồng có thể phục vụ cả yêu cầu trực tiếp lẫn việc nền. | Cần quy định rõ ai được thay đổi trạng thái và ai chỉ lưu kết quả. |
| Middleware | Truyền tin, phiên, giao dịch, kết nối, lập lịch và I/O | Nhiều nghiệp vụ dùng chung một cách quản lý tài nguyên. | Phải quản lý cấu hình, giới hạn tài nguyên và lỗi hạ tầng. |

Ba cấp chính là trình duyệt, máy ứng dụng và máy dữ liệu. Bộ quét, lưu tệp, sao lưu, dịch vụ thư và hai đối tác bổ sung các nút hoặc tài nguyên hỗ trợ. Một tầng có thể dùng nhiều tài nguyên vật lý. Một máy cũng có thể chứa nhiều tầng. Ví dụ, tệp giao diện được phân phối từ máy chủ nhưng logic tương tác chạy trong trình duyệt.

**Vì sao cho Application dùng Middleware trực tiếp?** Khi duyệt đơn, giao dịch phải bao quanh cập nhật đơn, thành viên và chỉ tiêu. Đặt ranh giới ở từng thao tác lưu khiến thao tác đầu có thể hoàn tất trước khi thao tác sau thất bại. Application biết điểm bắt đầu và kết thúc của quyết định. Middleware cung cấp phương tiện thực hiện. Chiều phụ thuộc này cần được giới hạn để chi tiết kỹ thuật không chi phối quy tắc tuyển chọn.

**Vì sao sáu subsystem cùng tồn tại trong một máy ứng dụng?** Mỗi subsystem đóng gói một nguồn thay đổi độc lập như hợp đồng Nhà trường, giao thức Khoa, kênh thông báo, chính sách tệp, lịch hoặc kiểm toán. Triển khai chung giữ lời gọi nội bộ đơn giản và cho phép nhiều thay đổi dùng cùng giao dịch. Đổi lại, một sự cố tiến trình có thể ảnh hưởng nhiều chức năng. Tách thành dịch vụ mạng chỉ đáng cân nhắc khi có nhu cầu cách ly, vận hành hoặc mở rộng độc lập đủ lớn để bù chi phí đồng bộ và phục hồi.

**Vì sao tám cơ chế nhưng sáu subsystem?** Cơ chế là lời giải lặp lại cho một vấn đề. Subsystem là nhóm phần tử có hợp đồng cung cấp dịch vụ. Một cơ chế tích hợp phục vụ hai đối tác có chiều dữ liệu và cách xử lý lỗi khác nhau. Ngược lại, dịch vụ tệp dùng đồng thời bảo mật và lưu trữ. Giao dịch cắt qua nhiều lớp. Hai cách đếm phản ánh hai câu hỏi thiết kế khác nhau.

<a id="lop"></a>

## 2. Phân biệt các lớp theo trách nhiệm

### 2.1. Một yêu cầu đi qua những loại phần tử nào?

Lấy việc nộp báo cáo. **Boundary** nhận tệp và ý định nộp. **Web API Controller** tiếp nhận biểu diễn mạng, chuyển dữ liệu và trả kết quả. **Manager** biết sinh viên có thuộc nhóm, đề tài có nhận bài và cần phối hợp dịch vụ nào. **Entity** giữ danh tính, trạng thái và ý nghĩa nghiệp vụ của lần nộp. **Persistence** tìm và lưu dữ liệu. **Subsystem** xử lý năng lực dùng chung như kiểm tra tệp. **Middleware** cung cấp cơ chế truyền, giao dịch và truy cập tài nguyên.

Nếu đưa kiểm tra tư cách vào Form, một yêu cầu gửi trực tiếp có thể bỏ qua kiểm tra. Nếu đưa hết vào Controller, công việc nền muốn dùng lại quy tắc sẽ phải phụ thuộc hợp đồng mạng. Nếu đưa vào lớp lưu tệp, mọi loại tệp sẽ phải hiểu quan hệ sinh viên–đề tài. Phân công tốt giúp thay một quy tắc ở nơi có đủ thông tin để quyết định.

**Phân tích sang thiết kế.** Mô hình phân tích có thể gộp thao tác theo tác nhân để nhận diện nhu cầu. Thiết kế tách khi quyền, thời điểm hoặc vòng đời khác nhau. Một lớp phân tích có thể sinh nhiều màn hình. Nhiều kiểu tài khoản có thể quy về một danh tính và nhiều vai trò. Những phần tử như hàng đợi bền vững xuất hiện khi phải trả lời câu hỏi về sự cố.

### 2.2. Hai mươi Form và một View

| Phần tử | Ý định và lý do có ranh giới riêng |
|---|---|
| SignInForm | Tạo phiên khi người dùng còn chưa xác thực. Khác các màn hình cần phiên có sẵn. |
| TopicSearchForm | Lọc và đọc danh mục. Người tra cứu có thể chưa đủ tư cách đăng ký. |
| StudentProfileForm | Phân biệt thông tin tự khai, tệp CV và dữ liệu học vụ có nguồn chính thức. |
| TopicRegistrationForm | Xác nhận ý định gửi đơn cho một đề tài cụ thể khi điều kiện có thể vừa thay đổi. |
| ReportSubmissionForm | Sinh viên chọn lần nộp và tệp. Cần phản hồi tiếp nhận và thời điểm nộp. |
| ReportTrackingForm | Giảng viên so sánh tiến độ, đọc bài và nhận xét. Phạm vi dữ liệu theo đề tài hướng dẫn. |
| AppointmentBookingForm | Đề nghị khoảng giờ và nội dung trao đổi. Kết quả ban đầu là yêu cầu chờ. |
| AppointmentManagementForm | Xử lý yêu cầu đã có danh tính. Quyết định phụ thuộc người phản hồi và trạng thái hiện hành. |
| TopicProposalForm | Soạn nội dung đề xuất, xác định người hướng dẫn và dữ liệu cần xét. |
| ApplicantApprovalForm | Xét sinh viên cho một đề tài, chịu ràng buộc chỉ tiêu. Đối tượng quyết định là đơn. |
| TopicSupervisionForm | Theo dõi đề tài thuộc trách nhiệm hướng dẫn, có quy tắc sửa sau duyệt. |
| TopicApprovalForm | Xét chính đề xuất nghiên cứu. Quyết định này có thể mở đường cho nhiều đơn sinh viên. |
| DefenseEvaluationForm | Ghi phiếu cá nhân theo phân công và vòng chấm. |
| GradeAppealSubmissionForm | Sinh viên nêu căn cứ xét lại trong thời hạn cho phép. |
| AppealResolutionForm | Người có thẩm quyền xử lý đơn đã tiếp nhận, đối chiếu vòng gốc và vòng mới. |
| PeriodScheduleForm | Điều phối các mốc của cả đợt. Một thay đổi có thể ảnh hưởng nhiều công việc tương lai. |
| CouncilAssignmentForm | Gắn thành viên với đề tài và loại hội đồng để xác lập phạm vi chấm. |
| PeriodReportStatisticalView | Tổng hợp số liệu theo đợt để đọc. Tách góc nhìn tổng hợp giúp tránh trao quyền sửa bản ghi chi tiết. |
| UserAccountManagementForm | Quản lý danh tính, vai trò và khóa tài khoản. Đây là thao tác có ảnh hưởng tới phiên. |
| RegistrationShiftManagementForm | Quản lý cửa sổ đăng ký cụ thể và thay đổi lịch mở, đóng. |
| SystemConfigAndErrorForm | Tập trung công việc vận hành. Thay đổi chính sách và xem sự cố vẫn cần quyền và dấu vết tương ứng. |

### 2.3. Mười một lớp điều phối

| Lớp | Vì sao giao trách nhiệm này? |
|---|---|
| AuthenticationManager | Kết hợp xác thực, trạng thái khóa và cấp phiên. Tách khỏi quản trị tài khoản vì đăng nhập có tác nhân và đường thất bại riêng. |
| TopicCatalogManager | Điều phối danh mục và thông tin đề tài. Thay đổi cách tìm kiếm có thể diễn ra độc lập với quy tắc nhận sinh viên. |
| StudentProfileManager | Hợp nhất nguồn học vụ với phần tự khai, quản lý cập nhật hồ sơ. Hồ sơ tồn tại qua nhiều lần đăng ký. |
| TopicRegistrationManager | Hai phía nộp và xét cùng tác động vòng đời đơn. Dùng chung đầu mối để nhất quán về tư cách, chỉ tiêu và thành viên. |
| ReportTrackingManager | Nộp và nhận xét cùng dựa trên một lịch sử tiến độ. Tách hai màn hình, dùng chung điều phối để thống nhất cách nhận diện bài. |
| AppointmentCoordinator | Phối hợp hai người, khoảng thời gian, trạng thái và việc nhắc. Tên Coordinator nhấn mạnh phối hợp. Nó vẫn thuộc nhóm Control như Manager. |
| CouncilEvaluationManager | Điều phối quyết định học thuật và phiếu nghiệm thu theo phân công. Phân quyền trên đề tài khác quyền quản lý hội đồng. |
| GradeAppealManager | Giữ điều kiện tiếp nhận, thời hạn và phạm vi xét lại theo đơn. Gộp vào chấm thường dễ trộn phiếu hai vòng. |
| ScheduleAndCouncilManager | Lập kế hoạch đợt và phân công để các mốc, đề tài và hội đồng phù hợp nhau. Cơ chế đánh thức đúng giờ được ủy quyền cho dịch vụ lập lịch. |
| UserAccountManager | Thay đổi danh tính, quyền và hiệu lực tài khoản theo thẩm quyền quản trị. Hệ quả có thể lan tới nhiều phiên. |
| RegistrationShiftManager | Mở, đổi, hủy hoặc đóng ca theo lịch đợt. Biên hẹp này giữ quy tắc phiên bản ca tách khỏi quản trị người dùng. |

### 2.4. Hai mươi thực thể miền và những cặp dễ nhầm

| Nhóm | Từng lớp giữ điều gì? | Phản ví dụ nếu gộp |
|---|---|---|
| Danh tính | **Account** giữ danh tính và trạng thái truy cập. **Role** định nghĩa vai trò dùng chung. **AccountRole** biểu diễn một lần gán. **StudentProfile** chứa dữ liệu học vụ và năng lực. | Một giảng viên đồng thời là thành viên hội đồng. Kế thừa thành hai loại tài khoản riêng dễ nhân đôi danh tính. Bỏ một vai trò phải giữ được vai trò còn lại. Hồ sơ học vụ chỉ có nghĩa với sinh viên. |
| Thời gian | **ResearchPeriod** là toàn bộ đợt từ đề xuất tới công bố. **RegistrationShift** là cửa sổ đăng ký có thể đổi hoặc hủy riêng. | Đóng một ca vẫn có thể còn các giai đoạn báo cáo, nghiệm thu và phúc khảo. Một cờ mở chung sẽ làm mất phân biệt này. |
| Tuyển chọn | **ResearchTopic** giữ chỉ tiêu và trạng thái đề tài. **TopicRegistration** lưu ý định cùng quyết định cho từng ứng viên. **StudentPeriodMembership** ghi nhận tư cách tham gia theo đợt để ràng buộc một đề tài trong phạm vi đó. | Nhiều đơn chờ có thể cùng tồn tại. Đếm đơn thành thành viên làm hết suất giả. Chỉ khóa đề tài cũng bỏ sót một sinh viên được duyệt ở hai đề tài khác nhau. |
| Tiến độ và tệp | **ProgressReport** giữ ngữ nghĩa của bài, mốc, thời điểm và đánh giá. **AttachmentMetadata** giữ mô tả tệp và tham chiếu tới nội dung. | CV và báo cáo đều có tệp, nhưng CV không có điểm tiến độ. Một bài còn có thể cần biểu diễn tình trạng chưa nộp. |
| Đánh giá | **CouncilAssignment** xác định ai phải chấm trong phạm vi nào. **EvaluationRecord** là phiếu thực tế. **GradeAppeal** giữ yêu cầu xét lại, căn cứ và kết quả xử lý. | Có ba phân công và hai phiếu. Chỉ nhìn phiếu sẽ không biết còn thiếu một người. Ghi đè phiếu gốc khi phúc khảo làm mất căn cứ so sánh. |
| Tương tác | **Appointment** giữ cam kết về thời gian và trạng thái hẹn. **Notification** là nội dung chung. **NotificationRecipient** gắn nội dung với từng người và trạng thái riêng. | Một cuộc hẹn có thể sinh nhiều thông báo. Đọc lời mời không đồng nghĩa xác nhận hẹn. Một người đọc không làm người kia đã đọc. |
| Quản trị | **SystemConfig** giữ chính sách có thể cấu hình. **SystemErrorReport** mô tả sự cố cần xử lý. **AuditLog** lưu bằng chứng về hành động. | Lỗi chuyển thư cần khắc phục. Thay đổi cấu hình thành công vẫn cần dấu vết dù không hề có lỗi. Đóng sự cố phải giữ được lịch sử. |

### 2.5. Hợp đồng, bản ghi kỹ thuật và lớp truy xuất

Tên bắt đầu bằng **I** trong sáu hợp đồng ở phần IDE chỉ giao diện cung cấp dịch vụ. Ví dụ, INotificationSystem cho bên gọi biết có thể yêu cầu gì. NotificationSystem chịu trách nhiệm tổ chức thực hiện. Notification biểu diễn đối tượng được quản lý. NotificationWorker là thành phần thực hiện công việc chuyển tin. AsyncWorkerThread là tài nguyên thực thi mà worker sử dụng. Năm tên này lần lượt trả lời năm câu hỏi về hợp đồng, dịch vụ, dữ liệu, hành vi và nơi chạy.

| Phần tử | Ranh giới cần nhớ |
|---|---|
| FileData, AttachmentType, AttachmentMetadata | Dữ liệu chuyển tệp, loại dùng để chọn chính sách, mô tả có định danh được lưu lại. Kiểm tra loại vẫn cần đối chiếu nội dung thực tế. |
| AuditEvent, AuditLog, AuditLogFilter | Thông tin đầu vào của lần ghi, bằng chứng bền vững và điều kiện đọc. Tách bộ lọc để truy vấn không làm thay đổi bằng chứng. |
| RequestDTO, ResponseDTO, Entity | Hai hợp đồng qua mạng giới hạn trường được gửi và được thấy. Thực thể có danh tính và vòng đời nội bộ. Ví dụ, yêu cầu chấm mang điểm đề nghị, còn người chấm phải được xác định từ phiên và phân công. |
| ScheduledJob, OutboxEvent, FacultySyncTask | Lần lượt lưu việc theo thời điểm, ý định phát tin và việc chuyển kết quả cho Khoa. Cùng cần phục hồi nhưng có điều kiện hoàn tất, khóa chống lặp và chính sách thử lại khác nhau. |
| TaskSchedulerThread, ScheduledJobHandler, AsyncWorkerThread | Luồng phát hiện đến hạn, thành phần hiểu loại việc và luồng chạy xử lý. Việc dài chiếm luồng phát hiện có thể làm trễ các mốc khác. |
| SecurityFilterChain, AuthenticationProvider, SessionTokenStore | Kiểm tra đường vào, xác thực bằng chứng đăng nhập và quản lý ngữ cảnh phiên. Thu hồi phiên vì vậy có thể thực hiện độc lập với đổi mật khẩu. |
| Proxy, Adapter, Mapper | Proxy đại diện điểm truy cập dịch vụ. Adapter chuyển hợp đồng bên ngoài sang cách gọi nội bộ. Mapper chuyển trường dữ liệu. Các vai trò này có thể cùng nằm trong một thành phần nếu mức biến đổi đơn giản. |

Các lớp có hậu tố **DB** gom thao tác theo dữ liệu được quản lý. Chúng có thể dùng chung một máy chủ MySQL. **DBManager** hỗ trợ truy xuất chung. **Repository** tập trung thao tác trên loại thực thể. **EntityManager** quản lý ngữ cảnh các thực thể đang làm việc. **DataSource** cấp kết nối. Nếu nhiều lớp DB tham gia một quyết định, lớp điều phối xác định phạm vi nhất quán bao trùm chúng.

| Thành phần | Dữ liệu quản lý |
| --- | --- |
| UserDB | Account, Role, AccountRole, StudentProfile |
| ResearchTopicDB | ResearchPeriod, RegistrationShift, ResearchTopic, TopicRegistration, ProgressReport, StudentPeriodMembership |
| EvaluationDB | CouncilAssignment, EvaluationRecord, GradeAppeal |
| InteractionDB | Appointment, Notification, NotificationRecipient |
| AdminDB | SystemErrorReport, AuditLog, SystemConfig |
| AttachmentDB | AttachmentMetadata |
| DBManager | Hỗ trợ truy cập dữ liệu thông qua các abstraction Persistence |

### 2.6. Vì sao cùng một lớp có nhiều tên vai trò trên hình?

Trong cơ chế mẫu, ký hiệu «role» là một vị trí tham gia tương tác. Trong phân quyền, Role là dữ liệu nghiệp vụ. Ví dụ, ReportTrackingManager có thể là FileClient lúc lưu tệp và AuditClient lúc ghi dấu vết. Việc đổi vai trò trên hai hình không đòi hỏi tạo thêm hai lớp. Bảng sau giữ cách gán vai trò của tài liệu cơ chế. Khi một sơ đồ chỉ vẽ bên gọi mẫu, dùng bảng để tìm đối tượng cụ thể.

| Vai trò mẫu (&lt;&lt;role&gt;&gt;) | Cơ chế áp dụng | Lớp/thành phần thiết kế cụ thể ánh xạ |
| --- | --- | --- |
| SecureClient, WebSecurity, SecuredOperation | Bảo mật | 21 lớp Form/View; SecurityFilterChain; 11 lớp Manager/Coordinator có chính sách phân quyền trước thao tác và kiểm tra quyền đối tượng |
| FileClient | Bảo mật | StudentProfileManager, ReportTrackingManager, TopicCatalogManager, GradeAppealManager |
| PersistencyClient, DBClass, PersistentClass | Lưu trữ bền vững | 11 lớp Manager và worker; 6 lớp *DB (UserDB, ResearchTopicDB, EvaluationDB, InteractionDB, AdminDB, AttachmentDB); 20 Entity + 3 bảng kỹ thuật |
| RecoveryOperator | Sao lưu &amp; phục hồi | Quy trình vận hành khôi phục và tác vụ đối soát toàn vẹn sau restore |
| TransactionClient | Giao dịch &amp; đồng thời | TopicRegistrationManager, CouncilEvaluationManager, GradeAppealManager, RegistrationShiftManager, ScheduledJobHandler |
| NotificationClient, NotificationDelivery | Giao tiếp | Các lớp Manager và ScheduledJobHandler, AuditLogSystem; SSE Publisher (SseEmitter) và thành phần gửi thư |
| JobClient, ScheduledJobHandler | Tiến trình chạy ngầm | ScheduleAndCouncilManager, RegistrationShiftManager, AppointmentCoordinator, dịch vụ nghiệp vụ dùng chung tầng Business Services |
| UniversityClient, FacultyClient | Hệ thống ngoài | StudentProfileManager (UC 2.3); ScheduledJobHandler và RegistrationShiftManager |
| AuditClient | Ghi nhật ký | 10/11 Manager (trừ AppointmentCoordinator), thành phần bảo mật và worker nền |
| WebClient, WebApiEndpoint, RequestDTO, ResponseDTO, ApplicationManager | Phân tán | 21 Form/View (HTML5/CSS3/JS), các Controller thuộc Application::Web API, DTO đầu vào/phản hồi JSON tại biên và 11 lớp Manager/Coordinator. |

<a id="uml"></a>

## 3. Đọc hình trước hội đồng

| Ký hiệu hoặc góc nhìn | Cách giải thích chính xác |
|---|---|
| Đường liên kết và bội số | Đọc số ở đầu B theo một đối tượng A. Nếu đầu B là 0..*, một A có thể liên hệ với không hoặc nhiều B. Đọc chiều ngược lại bằng số ở đầu A. Bội số trên liên kết dịch vụ mô tả cấu hình đối tượng, còn số dòng dữ liệu cần xét mô hình miền. |
| Phụ thuộc nét đứt có mũi tên | Đầu xuất phát sử dụng định nghĩa hoặc dịch vụ của đầu đích. Thay đổi hợp đồng ở đích có thể lan về nguồn. Dữ liệu phản hồi có thể đi ngược chiều này. |
| Tam giác rỗng | Đường liền biểu thị khái quát hóa, đường đứt biểu thị hiện thực giao diện. Đỉnh hướng về kiểu tổng quát hoặc hợp đồng được thực hiện. |
| Hình thoi | Đầu có hình thoi là phía toàn thể. Hình thoi đặc biểu diễn sở hữu hợp thành. Trong hình thực thi, luồng thuộc tiến trình chứa nó và kết thúc khi tiến trình dừng. |
| Đường sống và thông điệp | Đọc từ trên xuống theo thứ tự tương tác. Thanh hoạt động biểu diễn khoảng đang xử lý. Lời gọi đồng bộ cần kết quả trước khi tiếp tục. Nét đứt trả về trong hình tuần tự có nghĩa riêng theo loại hình. |
| alt, opt, loop, par | Đọc điều kiện trong ngoặc trước khi đi theo nhánh. Lần lượt là chọn nhánh, thực hiện khi thỏa, lặp và các đoạn có thể đan xen. Hai đường sống đứng cạnh nhau chưa đủ để kết luận chạy song song. |
| Nút, môi trường thực thi, tiến trình | Nút cung cấp tài nguyên. Môi trường chạy phần mềm trên nút. Tiến trình là một lần thực thi. Đường nối nút cho biết khả năng giao tiếp, cần xem hình động để biết thứ tự và thời điểm chờ. |

Khi chỉ hình, bắt đầu từ tác nhân hoặc sự kiện thời gian, lần theo một đường thành công, dừng ở nơi trạng thái trở nên bền vững rồi thay một giả định bằng sự cố. Với hình tĩnh, chọn một liên kết và giải thích hệ quả nếu bỏ nó. Với hình động, chỉ rõ ai còn phải chờ và ai có thể tiếp tục.

<a id="ide"></a>

## 4. Phần tử thiết kế và hợp đồng hệ thống con

**IDE** · Tài liệu về xác định các phần tử thiết kế. Phần “Chi tiết trên hình và trong thuyết minh gốc” trích và biên tập thuyết minh hoặc bảng liên quan của nhóm. Phần “Lập luận khi bảo vệ” giải thích quyết định và tình huống cần xét.

### Lớp nào cần hợp đồng nào?

| Lớp điều khiển | Interface sử dụng |
| --- | --- |
| AuthenticationManager | IAuditLogSystem |
| TopicCatalogManager | IFileSecurityAndStorageSystem, IAuditLogSystem, INotificationSystem |
| StudentProfileManager | IUniversityDBSystem, IFileSecurityAndStorageSystem, IAuditLogSystem |
| TopicRegistrationManager | INotificationSystem, IAuditLogSystem |
| ReportTrackingManager | IFileSecurityAndStorageSystem, INotificationSystem, IAuditLogSystem |
| AppointmentCoordinator | INotificationSystem, IBackgroundJobSchedulerSystem |
| CouncilEvaluationManager | INotificationSystem, IAuditLogSystem |
| GradeAppealManager | INotificationSystem, IAuditLogSystem, IFileSecurityAndStorageSystem |
| ScheduleAndCouncilManager | IBackgroundJobSchedulerSystem, INotificationSystem, IAuditLogSystem |
| UserAccountManager | IAuditLogSystem, INotificationSystem |
| RegistrationShiftManager | IFacultyManagementSystem, IBackgroundJobSchedulerSystem, INotificationSystem, IAuditLogSystem |

Đọc theo hàng để thấy phạm vi phối hợp của một lớp. Đọc theo cột giao diện để tìm các bên bị ảnh hưởng khi hợp đồng thay đổi. Bảng mô tả phụ thuộc trực tiếp. Một thao tác vẫn có thể dùng gián tiếp dịch vụ khác qua thành phần trung gian.

- [Hình 2.1.1: Hệ thống con UniversityDBSystem](#ide-1)
- [Hình 2.2.1: Hệ thống con FacultyManagementSystem](#ide-2)
- [Hình 2.3.1: Biểu đồ hệ thống con NotificationSystem](#ide-3)
- [Hình 2.4.1: Hệ thống con FileSecurityAndStorageSystem](#ide-4)
- [Hình 2.5.1: Hệ thống con BackgroundJobSchedulerSystem](#ide-5)
- [Hình 2.6.1: Hệ thống con AuditLogSystem](#ide-6)
- [Hình 5.1: Biểu đồ quan hệ phụ thuộc giữa các lớp kiến trúc](#ide-7)
- [Hình 6.1: Biểu đồ quan hệ phụ thuộc giữa các gói](#ide-8)

<a id="ide-1"></a>

### IDE · Hình 2.1.1: Hệ thống con UniversityDBSystem

[![Hình 2.1.1: Hệ thống con UniversityDBSystem](hinh-kien-truc/ide-1.png)](hinh-kien-truc/ide-1.png)

Bắt đầu ở đường queries từ StudentProfileManager tới IUniversityDBSystem. Tam giác rỗng hướng lên từ proxy cho biết ai thực hiện hợp đồng. Hai phụ thuộc tới StudentProfile xuất hiện vì kiểu kết quả được nhắc cả ở hợp đồng và phần thực hiện. Bội số 0..1 ở mỗi đầu liên kết queries cho phép vắng liên kết hoặc có tối đa một đối tác tương ứng trong mô hình này. Một dịch vụ vẫn có thể được gọi nhiều lần và phục vụ nhiều hồ sơ. Nếu hội đồng hỏi về nhiều thể hiện cùng dùng một proxy, cần nói rõ phải xem lại bội số phía bên gọi khi mô hình hóa cấu hình đó.

**Lập luận khi bảo vệ**

Đọc từ StudentProfileManager qua hợp đồng học vụ. Tên UniversityDBSystem dễ gây nhầm với UserDB. Bên thứ nhất thích nghi nguồn bên ngoài chỉ đọc. Bên thứ hai quản lý bản ghi nội bộ. Khi nguồn học vụ gián đoạn, xác thực nội bộ vẫn có căn cứ riêng.

**Chi tiết trên hình và trong thuyết minh gốc**

IUniversityDBSystem: Đóng gói toàn bộ giao tiếp kết nối thông qua REST API chỉ đọc với Hệ thống quản lý đào tạo của Nhà trường nhằm truy xuất dữ liệu học vụ chính thức của sinh viên. Hệ thống con không thực hiện bất kỳ thao tác ghi nào vào cơ sở dữ liệu của Nhà trường và không đảm nhận trách nhiệm xác thực người dùng.

syncStudentAcademicInfo(studentCode: String): StudentProfile: Trích xuất dữ liệu học tập chính thức của sinh viên, bao gồm điểm trung bình GPA/CPA, lớp và khóa học, để phục vụ đồng bộ hồ sơ năng lực nghiên cứu khoa học. Thao tác được StudentProfileManager sử dụng khi sinh viên khởi tạo hoặc cập nhật hồ sơ. Khi nhận được dữ liệu hợp lệ, hệ thống cập nhật các trường học vụ tương ứng thông qua cơ chế Persistence mà không ghi đè các thông tin tự khai báo. Nếu API Nhà trường gặp sự cố timeout, không tìm thấy mã sinh viên hoặc trả về dữ liệu không hợp lệ, hệ thống thông báo lỗi và giữ nguyên dữ liệu hiện có.

Việc xác thực người dùng được thực hiện độc lập thông qua cơ chế bảo mật nội bộ, sử dụng thông tin tài khoản đã được cấp phát và lưu trữ trong UserDB, được đặc tả tại Mục 2.4.1 của Tài liệu xác định các cơ chế thiết kế.

[Danh sách hình IDE](#ide) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ide-2"></a>

### IDE · Hình 2.2.1: Hệ thống con FacultyManagementSystem

[![Hình 2.2.1: Hệ thống con FacultyManagementSystem](hinh-kien-truc/ide-2.png)](hinh-kien-truc/ide-2.png)

Có hai nguồn kích hoạt ở phía trên. Quản lý ca có thể yêu cầu xuất khi đóng chủ động, còn bộ lập lịch dùng cùng hợp đồng khi đến hạn. Đường persists dẫn tới FacultySyncTask. shiftId cho biết ca nào, approvedPayload giữ nội dung đã chốt, retryCount và nextRetryAt phục vụ thử lại, idempotencyKey nhận diện lần chuyển. Đọc lại danh sách đang thay đổi ở mỗi lần thử có thể tạo hai nội dung khác nhau cho cùng một lần chốt.

**Lập luận khi bảo vệ**

Nhìn chiều dữ liệu từ kết quả đã chốt sang Khoa. Interface che giao thức, nhiệm vụ bền vững giữ tiến độ chuyển. Nếu gộp vào thao tác đóng ca, sự cố mạng có thể giữ khóa lâu hoặc buộc người dùng chốt lại một ca đã đóng.

**Chi tiết trên hình và trong thuyết minh gốc**

IFacultyManagementSystem: Đóng gói giao tiếp tích hợp với Hệ thống Quản lý Khoa để kết xuất và đồng bộ danh sách đề tài, giảng viên hướng dẫn và nhóm sinh viên đã chốt sau khi đóng ca đăng ký. Hệ thống hướng tới mục tiêu đồng bộ trong vòng ≤ 05 phút khi kết nối khả dụng, cơ chế chống trùng dữ liệu phía đầu nhận dựa trên idempotencyKey và phụ thuộc vào hợp đồng API được Khoa hỗ trợ.

exportApprovedTopicsAndGroups(shift: RegistrationShift, topics: List&lt;ResearchTopic&gt;): String : Cố định dữ liệu đề tài, giảng viên hướng dẫn và nhóm sinh viên đã phê duyệt thành approvedPayload, sinh idempotencyKey và lưu trữ bền vững bản ghi FacultySyncTask (taskId, shiftId, approvedPayload, status, retryCount, nextRetryAt, idempotencyKey) xuống Persistence trong cùng giao dịch đóng ca đăng ký, trả về taskId định danh tác vụ. Bản ghi tác vụ và taskId chỉ có hiệu lực để worker xử lý bất đồng bộ sau khi giao dịch đóng ca commit (nếu rollback thì không có tác vụ nào được phát đi).

retrySync(taskId: String): void: Kiểm tra tác vụ FacultySyncTask theo taskId đủ điều kiện thử lại và đưa tác vụ trở lại hàng đợi bền vững (chuyển trạng thái sẵn sàng) với nguyên approvedPayload và idempotencyKey ban đầu để FacultySyncWorker gửi bất đồng bộ sang Hệ thống Khoa (không thực hiện lời gọi mạng đồng bộ bên trong luồng HTTP và không tạo lại payload từ dữ liệu thay đổi về sau).

[Danh sách hình IDE](#ide) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ide-3"></a>

### IDE · Hình 2.3.1: Biểu đồ hệ thống con NotificationSystem

[![Hình 2.3.1: Biểu đồ hệ thống con NotificationSystem](hinh-kien-truc/ide-3.png)](hinh-kien-truc/ide-3.png)

Nhìn từ tâm ra ngoài. Các đường notifies gom nhiều nguồn phát về một hợp đồng. Các phụ thuộc uses phía trên cho thấy cả dịch vụ nền, nhật ký và an toàn tệp cũng có thể cần cảnh báo. Account định danh người nhận. NotificationRecipient giữ cặp thông báo–tài khoản cùng thời gian đọc và tình trạng chuyển. Bội số cạnh dịch vụ và số người trong một lần phát nhóm đo hai quan hệ khác nhau.

**Lập luận khi bảo vệ**

Nhiều lớp có lý do phát tin nhưng cùng cần chọn người nhận, kênh và xử lý gián đoạn. Đưa phần chung vào subsystem để lớp duyệt chỉ xác định sự kiện và đối tượng nhận. Notification là nội dung có danh tính, NotificationSystem tổ chức việc phân phối.

**Chi tiết trên hình và trong thuyết minh gốc**

INotificationSystem: Đóng gói cơ chế định tuyến và phát thông báo đa kênh gồm đẩy thông báo thời gian thực trên Web với mục tiêu độ trễ dưới 1,0 giây ở tải chuẩn và gửi Email bất đồng bộ thông qua cơ chế hàng đợi bền vững (OutboxEvent và tiến trình worker). Trạng thái gửi và trạng thái đọc của từng người nhận được tách riêng qua thực thể NotificationRecipient với ràng buộc duy nhất (notificationId, accountId).TopicCatalogManager chỉ sử dụng giao diện này cho nghiệp vụ đề xuất/cập nhật đề tài, không phát sinh thông báo khi tra cứu danh mục thuần túy.

sendUserNotification(recipient: Account, notification: Notification): void: Gửi thông báo Web và xếp hàng gửi Email cho một tài khoản cụ thể, đồng thời tạo bản ghi NotificationRecipient tương ứng (áp dụng cho đơn đăng ký mới, kết quả xét duyệt, nhắc lịch hẹn, kết quả phúc khảo).

broadcastNotification(recipients: List&lt;Account&gt;, notification: Notification): void: Phát thông báo hàng loạt tới một danh sách tài khoản thuộc nhóm đề tài, Hội đồng khoa hoặc toàn Khoa, khởi tạo từng bản ghi NotificationRecipient độc lập cho mỗi người nhận.

revokeNotification(notification: Notification): boolean: Thu hồi thông báo đã phát hành theo yêu cầu Quản trị viên bằng cách ẩn khỏi giao diện Web và hủy các lượt gửi Email chưa thực hiện trong hàng đợi/outbox. Thao tác này không cam kết thu hồi các Email đã được máy chủ thư gửi thành công tới hộp thư người nhận.

markAsRead(recipient: Account, notification: Notification): void: Đánh dấu thời điểm đọc (readAt) trên bản ghi NotificationRecipient của đúng recipient. Hệ thống xác minh recipient khớp với tài khoản đang đăng nhập trong ngữ cảnh bảo mật để bảo đảm hai người nhận có trạng thái đọc độc lập và người dùng A không thể đánh dấu thông báo của người dùng B.

[Danh sách hình IDE](#ide) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ide-4"></a>

### IDE · Hình 2.4.1: Hệ thống con FileSecurityAndStorageSystem

[![Hình 2.4.1: Hệ thống con FileSecurityAndStorageSystem](hinh-kien-truc/ide-4.png)](hinh-kien-truc/ide-4.png)

Bốn bên gọi phía trên minh họa thuyết minh, CV, báo cáo và minh chứng. FileData mang nội dung qua biên, AttachmentType chọn nhóm chính sách, SystemConfig cung cấp giới hạn, AttachmentMetadata giữ kết quả. Dấu cộng là thao tác công khai. Dấu trừ trước kiểm tra, quét và lưu cho thấy bước nội bộ. Bên gọi dùng một hợp đồng thống nhất, tránh đường tắt bỏ qua quét. Hai cạnh sang nhật ký và thông báo giải thích đường cảnh báo.

**Lập luận khi bảo vệ**

CV và báo cáo dùng chung kiểm tra tệp nhưng có quy tắc sở hữu khác nhau. Manager xác nhận quan hệ với hồ sơ hoặc đề tài. Subsystem chịu trách nhiệm an toàn và lưu trữ. Nếu mỗi Form tự kiểm tra, hai đường tải có thể áp dụng chính sách khác nhau.

**Chi tiết trên hình và trong thuyết minh gốc**

IFileSecurityAndStorageSystem: Đóng gói khép kín toàn bộ quy trình kiểm tra tệp, quét mã độc, lưu trữ vật lý tại kho tệp học vụ và lưu thông tin mô tả AttachmentMetadata tại CSDL (gói Domain::Attachment). Các thao tác verifyFileExtensionAndSize, scanMalware và storeAttachment được đóng gói nội bộ bên trong hệ thống con để bảo đảm không có đường gọi nào từ tầng Application bỏ qua bước quét mã độc.

uploadSecureAttachment(file: FileData, attachmentType: AttachmentType): AttachmentMetadata: Thực thi bắt buộc theo đúng trình tự nội bộ:

Kiểm tra định dạng thực, chặn 100% các định dạng thực thi nguy hiểm (.exe, .bat, .sh, .vbs, .cmd, .msi) và đối chiếu ngưỡng dung lượng theo từng AttachmentType, đọc từ SystemConfig (mặc định tối đa 50MB cho PROGRESS_REPORT, GUIDANCE_DOC, APPEAL_EVIDENCE, tối đa 5MB cho CV).

Quét mã độc trên luồng dữ liệu bằng cơ sở dữ liệu định nghĩa cập nhật hàng ngày, nếu phát hiện mã độc thì từ chối tệp và kích hoạt cảnh báo, nếu dịch vụ quét gặp lỗi thì tệp không được phát hành và bị đánh dấu chưa khả dụng.

Lưu tệp hợp lệ với khóa storageKey duy nhất vào File Storage, đồng thời tạo và trả về AttachmentMetadata (fileId, storageKey, size, contentType, checksum, scanStatus, storageStatus, uploadedAt).

retrieveAttachment(fileId: String): FileData: Truy xuất tệp theo fileId thông qua máy chủ ứng dụng (không cung cấp đường dẫn công khai trực tiếp). Hệ thống xác minh quyền truy cập ở mức đối tượng trước khi trả nội dung tệp, nếu phát hiện tệp vật lý bị thiếu sau quá trình khôi phục dữ liệu, cập nhật storageStatus thành không khả dụng và từ chối tải xuống.

[Danh sách hình IDE](#ide) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ide-5"></a>

### IDE · Hình 2.5.1: Hệ thống con BackgroundJobSchedulerSystem

[![Hình 2.5.1: Hệ thống con BackgroundJobSchedulerSystem](hinh-kien-truc/ide-5.png)](hinh-kien-truc/ide-5.png)

Ba đường schedules ứng với lịch hẹn, mốc đợt và ca. Nhìn xuống dưới để thấy Appointment, ResearchPeriod và RegistrationShift là đối tượng đích. ScheduledJob chỉ giữ thông tin đủ để tìm lại việc, thời điểm và phiên bản. Đường sang dịch vụ Khoa xuất hiện vì đóng ca có thể sinh nhiệm vụ xuất. Đường sang thông báo phục vụ nhắc hoặc báo kết quả. Đường sang nhật ký giữ dấu vết tác nhân hệ thống.

**Lập luận khi bảo vệ**

Người lập lịch cung cấp loại việc, đối tượng và mốc. Thành phần chạy sau phải nạp lại trạng thái vì người dùng có thể đã đổi lịch. Tách hợp đồng lập lịch khỏi logic thực thi cho phép dùng cùng cơ chế cho đóng ca và nhắc hẹn.

**Chi tiết trên hình và trong thuyết minh gốc**

IBackgroundJobSchedulerSystem: Đóng gói bộ lập lịch và thực thi các tiến trình chạy ngầm dựa trên dữ liệu bền vững ScheduledJob lưu tại Persistence (jobId, jobType, targetId, scheduledAt, status, retryCount, nextRetryAt, scheduleVersion). Mọi thao tác đặt lịch chỉ lưu mã định danh đối tượng (targetId) và thời điểm thực thi, khi đến hạn, worker gọi các dịch vụ nghiệp vụ dùng chung trong tầng Business Services để truy vấn lại dữ liệu hiện hành thay vì giữ danh sách đối tượng lỗi thời và không gọi ngược lên tầng Application.

schedulePhaseGateJobs(period: ResearchPeriod): void: Lưu lịch các tác vụ tự động đóng/mở cổng nghiệp vụ (đề xuất đề tài, đăng ký đề tài, nộp báo cáo, phúc khảo điểm) theo periodId trong vòng ≤ 01 phút ngay khi chạm mốc thời gian tương ứng.

scheduleShiftJobs(shift: RegistrationShift): void: Lưu lịch tự động mở và đóng ca đăng ký theo shiftId. Khi chỉnh sửa ca đăng ký, hệ thống tăng scheduleVersion, vô hiệu hóa các job cũ và lập lịch mới. Khi hủy ca đăng ký, hệ thống vô hiệu hóa các job liên quan và không tạo job mở/đóng ca mới. Khi ca kết thúc hợp lệ, worker kích hoạt dịch vụ kết xuất dữ liệu sang Hệ thống Quản lý Khoa.

scheduleAppointmentReminder(appointment: Appointment): void: Lưu lịch tác vụ tự động phát thông báo nhắc lịch hẹn trước 30 phút cho Sinh viên và Giảng viên hướng dẫn theo appointmentId của cuộc hẹn đã xác nhận.

cancelAppointmentReminder(appointment: Appointment): void: Hủy tác vụ nhắc lịch đã đặt (chuyển trạng thái hủy hoặc tăng scheduleVersion) khi cuộc hẹn bị từ chối, hủy bỏ hoặc thay đổi thời gian nhằm bảo đảm không chạy lại lời nhắc cũ.

scheduleReportDeadlineJob(period: ResearchPeriod): void: Được ScheduleAndCouncilManager sử dụng khi thiết lập hoặc cập nhật lịch trình đợt nghiên cứu khoa học. Thao tác đăng ký tác vụ bền vững kiểm tra quá hạn nộp báo cáo theo periodId. Khi đến hạn, worker nội bộ markOverdueReports(periodId) truy vấn lại dữ liệu hiện hành để cập nhật trạng thái báo cáo. Việc xác định nộp trễ hạn luôn dựa trên đồng hồ máy chủ, không phụ thuộc thời điểm job thực thi.

executeFallbackRecovery(): void: Quét các bản ghi ScheduledJob quá hạn chưa hoàn tất ngay khi hệ thống khởi động lại sau sự cố hạ tầng để xử lý bù 100% các mốc đóng/mở cổng, cập nhật quá hạn và gửi thông báo bị lỡ, đồng thời bảo đảm chạy lại không làm sai lệch trạng thái.

[Danh sách hình IDE](#ide) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ide-6"></a>

### IDE · Hình 2.6.1: Hệ thống con AuditLogSystem

[![Hình 2.6.1: Hệ thống con AuditLogSystem](hinh-kien-truc/ide-6.png)](hinh-kien-truc/ide-6.png)

Theo một đường logs to từ lớp chấm điểm. Khi ghi, AuditEvent mang tác nhân, hành động, đích và giá trị trước/sau. Khi đọc, AuditLogFilter giới hạn khoảng tra cứu. Thao tác che điểm nằm phía trong proxy. Đường security alerts sang dịch vụ thông báo chỉ phục vụ trường hợp cần cảnh báo. Nếu hai dịch vụ có thể gọi lại nhau khi gặp lỗi, cần quy định điểm dừng để tránh tạo chuỗi cảnh báo lặp.

**Lập luận khi bảo vệ**

Nhiều nguồn ghi cùng cấu trúc bằng chứng để truy vết xuyên ca sử dụng. Một thông báo có thể bị đánh dấu đã đọc, còn bằng chứng cần giữ tác nhân và thay đổi gốc. Vì thế nhật ký có hợp đồng ghi, quyền đọc và chính sách lưu riêng.

**Chi tiết trên hình và trong thuyết minh gốc**

IAuditLogSystem: Đóng gói cơ chế ghi vết và tra cứu nhật ký an ninh bất biến cho toàn bộ sự kiện quan trọng trên hệ thống, đảm bảo lưu trữ tối thiểu 24 tháng phục vụ thanh tra và chặn mọi thao tác chỉnh sửa hoặc xóa bỏ qua ứng dụng. Hệ thống tuyệt đối không ghi mật khẩu hoặc mã phiên vào dữ liệu nhật ký, và có thể gọi INotificationSystem khi phát hiện sự kiện an ninh cần cảnh báo.

recordImmutableLog(event: AuditEvent): AuditLog: Ghi nhận bản ghi nhật ký mới thông qua đối tượng AuditEvent gồm các trường sau: actorType nhận một trong ba giá trị: USER, SYSTEM cho tiến trình nền, hoặc UNAUTHENTICATED cho đăng nhập sai với tên tài khoản không tồn tại. Tiếp theo là actorId, username nếu có, activeRole là vai trò đang dùng tại thời điểm thao tác, action, targetType, targetId, oldValue và newValue. Cuối cùng là outcome ghi thành công hoặc thất bại, ipAddress có thể để trống với công việc nội bộ, và timestamp.

retrieveAuditLogs(filter: AuditLogFilter): List&lt;AuditLog&gt;: Cho phép Quản trị viên tra cứu lịch sử nhật ký ở chế độ chỉ đọc theo các tiêu chí lọc trong AuditLogFilter (khoảng thời gian, tác nhân, hành động, loại đối tượng, kết quả). Hệ thống thực hiện che các giá trị điểm số nhạy cảm trong dữ liệu trả về từ phía máy chủ để bảo đảm quy định Quản trị viên không được xem điểm. Giá trị điểm gốc vẫn được lưu trong AuditLog nhằm bảo toàn lịch sử kiểm toán. Trong phạm vi hệ thống, không cung cấp chức năng truy xuất trực tiếp các giá trị điểm gốc từ nhật ký kiểm toán.

[Danh sách hình IDE](#ide) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ide-7"></a>

### IDE · Hình 5.1: Biểu đồ quan hệ phụ thuộc giữa các lớp kiến trúc

[![Hình 5.1: Biểu đồ quan hệ phụ thuộc giữa các lớp kiến trúc](hinh-kien-truc/ide-7.png)](hinh-kien-truc/ide-7.png)

Hình có đường đi qua ba bậc liên tiếp và một đường vòng bên phải. Khi được hỏi có phân tầng nghiêm ngặt không, hãy chỉ cạnh Application xuống Middleware. Đây là phân tầng cho phép bỏ qua tầng trung gian ở phụ thuộc kỹ thuật xác định. Trình duyệt vẫn đi qua biên ứng dụng để yêu cầu thao tác.

**Lập luận khi bảo vệ**

Đếm tầng theo trách nhiệm. Presentation nhận ý định, Application điều phối một mục tiêu, Business Services cung cấp đối tượng và dịch vụ dùng chung, Middleware cung cấp năng lực kỹ thuật. Cạnh Application xuống Middleware cho phép áp dụng giao dịch tại đúng biên ca sử dụng.

**Chi tiết trên hình và trong thuyết minh gốc**

Kiến trúc logic của Hệ thống quản lý sinh viên nghiên cứu khoa học được tổ chức thành 4 tầng kiến trúc (&lt;&lt;layer&gt;&gt;) từ đặc thù ứng dụng ở phía trên xuống các dịch vụ hạ tầng dùng chung ở phía dưới:

Presentation là tầng giao diện người dùng, chứa toàn bộ 21 lớp biểu mẫu và màn hình (*Form, *View) phục vụ tương tác cho 6 nhóm tác nhân thông qua trình duyệt Web.

Application là tầng ứng dụng, chứa 11 lớp điều khiển (*Manager, *Coordinator) đặc thù của hệ thống, đảm nhận điều phối kịch bản ca sử dụng, kiểm tra phân quyền RBAC và kiểm soát giao dịch nguyên tử.

Business Services là tầng dịch vụ nghiệp vụ, chứa các thành phần nghiệp vụ cốt lõi và dịch vụ dùng chung cho nhiều ca sử dụng, gồm gói miền Domain với 6 gói con, gói lưu trữ nhất quán Persistence, gói giao diện và hợp đồng hệ thống con ExternalSystemInterfaces phục vụ cả hệ thống ngoài lẫn dịch vụ dùng chung nội bộ, và 6 hệ thống con.

Middleware là tầng phần mềm trung gian, cung cấp 5 nhóm thư viện và thành phần hạ tầng dùng chung: Security Framework, ORM &amp; RDBMS Driver, Scheduler &amp; Async Execution Engine, HTTP &amp; Mail Client và File Storage &amp; Malware Scanner Engine.

Các tầng phụ thuộc theo chiều từ trên xuống như thể hiện ở Hình 5.1: Presentation phụ thuộc Application, Application phụ thuộc Business Services, Business Services phụ thuộc Middleware.

Ngoại lệ: tầng Application được phép phụ thuộc trực tiếp vào hai gói Middleware là Security Framework (khai báo phân quyền chính sách phân quyền trước thao tác) và ORM &amp; RDBMS Driver (khai báo giao dịch trong phạm vi giao dịch), mọi thao tác nghiệp vụ và dữ liệu vẫn đi qua tầng Business Services.

[Danh sách hình IDE](#ide) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ide-8"></a>

### IDE · Hình 6.1: Biểu đồ quan hệ phụ thuộc giữa các gói

[![Hình 6.1: Biểu đồ quan hệ phụ thuộc giữa các gói](hinh-kien-truc/ide-8.png)](hinh-kien-truc/ide-8.png)

Đọc từ sáu nhóm hoạt động ở trên xuống Domain ở giữa. ExternalSystemInterfaces tập trung hợp đồng. Các đường hiện thực từ subsystem đi tới hợp đồng, còn Persistence phụ thuộc kiểu dữ liệu miền cần lưu. Ở đáy, lần theo đúng đầu mũi tên tới gói kỹ thuật tương ứng. Hình này ở bước xác định phần tử. Khi chuyển sang DA 2.3a, biên Web API được thể hiện rõ hơn vì đã xét vị trí chạy của trình duyệt.

**Lập luận khi bảo vệ**

Phóng to từng tầng thành gói. Hai nhóm hoạt động có thể dùng chung một gói miền vì cùng thao tác trên một đề tài. Nhân đôi ResearchTopic theo từng vai trò sẽ tạo hai nơi định nghĩa chỉ tiêu. Gói dùng chung phải giữ quy tắc ổn định để tránh lan truyền thay đổi.

**Chi tiết trên hình và trong thuyết minh gốc**

Presentation (thuộc tầng Presentation): Chứa toàn bộ 21 lớp biểu mẫu giao diện (*Form, *View) phục vụ tương tác cho 6 nhóm tác nhân, gói này phụ thuộc một chiều xuống các gói hoạt động thuộc tầng Application.

User Activities (từ Application): Chứa AuthenticationManager và TopicCatalogManager hỗ trợ các chức năng dùng chung của mọi người dùng như đăng nhập, quản lý phiên và tra cứu/lọc danh mục đề tài.

Student Activities (từ Application): Chứa StudentProfileManager hỗ trợ Sinh viên khởi tạo, cập nhật hồ sơ năng lực cá nhân (GPA/CPA, kỹ năng, lĩnh vực quan tâm) và tải lên tệp minh chứng CV.

Student &amp; Lecturer Activities (từ Application): Chứa TopicRegistrationManager, ReportTrackingManager và AppointmentCoordinator phục vụ các nghiệp vụ tương tác trực tiếp giữa Sinh viên và Giảng viên hướng dẫn, gồm đăng ký và xét duyệt chỉ tiêu 1–5 SV, nộp, theo dõi và chấm điểm báo cáo tiến độ, đặt và phản hồi lịch hẹn.

Council Activities (từ Application): Chứa CouncilEvaluationManager và GradeAppealManager hỗ trợ Thành viên Hội đồng khoa thẩm định phê duyệt đề tài, chấm điểm nghiệm thu đồng thời và xử lý đơn phúc khảo điểm.

Dean Activities (từ Application): Chứa ScheduleAndCouncilManager hỗ trợ Trưởng khoa thiết lập lịch trình đợt NCKH và phân công hội đồng độc lập (kiểm tra xung đột lợi ích).

Admin Activities (từ Application): Chứa UserAccountManager và RegistrationShiftManager hỗ trợ Quản trị viên quản lý tài khoản, phân quyền RBAC và khởi tạo/hủy ca đăng ký.

Domain (từ Business Services): Chứa 6 gói con biểu diễn 20 lớp thực thể thiết kế:

[Danh sách hình IDE](#ide) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm"></a>

## 5. Tám cơ chế và các góc nhìn tổng hợp

**DM** · Tài liệu về xác định các cơ chế thiết kế. Phần “Chi tiết trên hình và trong thuyết minh gốc” trích và biên tập thuyết minh hoặc bảng liên quan của nhóm. Phần “Lập luận khi bảo vệ” giải thích quyết định và tình huống cần xét.

- [Hình 2.4.1a: Khung nhìn tĩnh cơ chế bảo mật](#dm-1)
- [Hình 2.4.1b: Khung nhìn động xác thực người dùng](#dm-2)
- [Hình 2.4.1c: Khung nhìn động truy cập dữ liệu an toàn](#dm-3)
- [Hình 2.4.1d: Khung nhìn tĩnh bảo mật và lưu trữ tệp đính kèm](#dm-4)
- [Hình 2.4.1e: Khung nhìn động bảo mật và lưu trữ tệp đính kèm](#dm-5)
- [Hình 2.4.2a: Khung nhìn tĩnh cơ chế lưu trữ bền vững](#dm-6)
- [Hình 2.4.2b: Khung nhìn động đọc dữ liệu](#dm-7)
- [Hình 2.4.2c: Khung nhìn động tạo dữ liệu](#dm-8)
- [Hình 2.4.2d: Khung nhìn động cập nhật dữ liệu](#dm-9)
- [Hình 2.4.2e: Khung nhìn động xóa dữ liệu](#dm-10)
- [Hình 2.4.2f: Khung nhìn động khởi tạo hạ tầng lưu trữ](#dm-11)
- [Hình 2.4.2g: Khung nhìn động sao lưu và phục hồi](#dm-12)
- [Hình 2.4.3a: Khung nhìn tĩnh giao dịch và đồng thời](#dm-13)
- [Hình 2.4.3b: Khung nhìn động kích hoạt giao dịch](#dm-14)
- [Hình 2.4.3c: Khung nhìn động xét duyệt hai sinh viên cho vị trí cuối](#dm-15)
- [Hình 2.4.3d: Nhập điểm nghiệm thu đồng thời](#dm-16)
- [Hình 2.4.4a: Khung nhìn tĩnh cơ chế giao tiếp](#dm-17)
- [Hình 2.4.4b: Khung nhìn động gửi thông báo](#dm-18)
- [Hình 2.4.5a: Khung nhìn tĩnh tiến trình chạy ngầm](#dm-19)
- [Hình 2.4.5b: Khung nhìn động thực thi công việc theo lịch](#dm-20)
- [Hình 2.4.6a: Khung nhìn tĩnh giao tiếp với hệ thống của trường](#dm-21)
- [Hình 2.4.6b: Khung nhìn tĩnh giao tiếp với hệ thống của khoa](#dm-22)
- [Hình 2.4.6c: Khung nhìn động truy xuất dữ liệu sinh viên](#dm-23)
- [Hình 2.4.6d: Khung nhìn động đồng bộ dữ liệu sang khoa](#dm-24)
- [Hình 2.4.7a: Khung nhìn tĩnh cơ chế ghi nhật ký](#dm-25)
- [Hình 2.4.7b: Khung nhìn động cơ chế ghi nhật ký](#dm-26)
- [Hình 2.4.8a: Khung nhìn tĩnh cơ chế phân tán](#dm-27)
- [Hình 2.4.8b: Khung nhìn động cơ chế phân tán](#dm-28)
- [Hình 3.1: Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc](#dm-29)
- [Hình 3.2: Biểu đồ phụ thuộc giữa các gói (Package Dependencies Diagram)](#dm-30)
- [Hình 4.1. Khung nhìn tiến trình](#dm-31)
- [Hình 5.1. Khung nhìn triển khai](#dm-32)

<a id="dm-1"></a>

### DM · Hình 2.4.1a: Khung nhìn tĩnh cơ chế bảo mật

[![Hình 2.4.1a: Khung nhìn tĩnh cơ chế bảo mật](hinh-kien-truc/dm-1.png)](hinh-kien-truc/dm-1.png)

**Lập luận khi bảo vệ**

Tách ba câu hỏi. Ai đang gọi do phiên xác định. Người đó được làm nhóm thao tác nào do vai trò xác định. Có được làm trên đề tài cụ thể này còn phụ thuộc quan hệ hướng dẫn hoặc phân công. Các vai trò mẫu giúp dùng cùng lập luận cho nhiều ca sử dụng.

**Chi tiết trên hình và trong thuyết minh gốc**

Hệ thống đảm bảo toàn bộ thông tin tài khoản (Account, AccountRole, Role) đã được khởi tạo sẵn trong UserDB trước khi người dùng đăng nhập. AuthenticationManager sử dụng AuthenticationProvider của Spring Security để truy xuất UserDB qua findByUsername(username), đối chiếu passwordHash và kiểm tra trạng thái tài khoản, đồng thời gọi UserDB.saveLoginAttemptState(account) để cập nhật số lần đăng nhập sai hoặc trạng thái khóa tạm thời.

WebSecurity là vai trò đại diện cho cơ chế xử lý yêu cầu HTTP (SecurityFilterChain), kiểm tra phiên và quản lý SecurityContext của Spring Security. SessionTokenStore là thành phần quản lý phiên phía máy chủ do hệ thống định nghĩa (lưu trạng thái phiên trên bảng phiên trong MySQL cho cấu hình đơn tiến trình nhằm duy trì phiên khi ứng dụng khởi động lại, kèm lastAccessedAt để hiện thực chính sách hết hạn sau 30 phút không hoạt động - sliding idle timeout, thay vì chỉ đặt TTL tuyệt đối) với các thao tác tạo phiên (createToken), kiểm tra và gia hạn phiên hoạt động (validate), đăng xuất (revoke) và thu hồi toàn bộ phiên theo tài khoản (revokeByAccountId). Khi Quản trị viên khóa tài khoản hoặc thay đổi vai trò, sau khi giao dịch cập nhật UserDB đã commit, UserAccountManager kích hoạt SessionTokenStore.revokeByAccountId(accountId) đồng thời thông báo SSE Publisher đóng ngay mọi kết nối SseEmitter đang mở của tài khoản đó: mọi yêu cầu HTTP mới sẽ bị từ chối tức thời (401), còn yêu cầu đang xử lý dở sẽ không thể mở rộng phiên hoặc tái kết nối SSE. Trước mỗi lần đẩy sự kiện SSE, máy chủ kiểm tra phiên còn hiệu lực, gói tin giữ kết nối (heartbeat) của SSE không làm mới lastAccessedAt để không vô hiệu hóa chính sách 30 phút không hoạt động.

SecuredOperation đại diện cho các lớp điều khiển hoặc dịch vụ nghiệp vụ sử dụng chính sách phân quyền trước thao tác để kiểm tra quyền chức năng theo vai trò, đồng thời kiểm tra quyền truy cập ở mức đối tượng và trạng thái nghiệp vụ.

Account, Role và AccountRole hiện thực cơ chế RBAC đa vai trò với ràng buộc UNIQUE(accountId, roleId), cho phép một giảng viên đồng thời giữ nhiều vai trò. Lớp Account lưu thông tin xác thực và kiểm soát truy cập gồm passwordHash, status (kiểu AccountStatusEnum), failedLoginAttempts, failedWindowStart (mốc bắt đầu cửa sổ 05 phút) và lockedUntil. Đối với các lần đăng nhập thất bại theo địa chỉ IP hoặc tên tài khoản không tồn tại, hệ thống duy trì bộ đếm cửa sổ 05 phút theo cặp (username/IP, windowStart) tách biệt khỏi thực thể Account. Các thuộc tính học vụ của Sinh viên (studentCode, className, academicYear) được lưu trong StudentProfile, các thuộc tính hồ sơ nhân sự của Giảng viên, Hội đồng, Trưởng khoa và Quản trị viên (lecturerCode, academicTitle, specialization, generalScheduleNote, expertiseArea, facultyName, termPeriod, adminLevel) được quản lý tại hồ sơ mở rộng gắn theo accountId. Mọi sự kiện bảo mật được ghi nhận thông qua IAuditLogSystem theo cơ chế tại Mục 2.4.7.

Trong cơ chế này, SecureClient, WebSecurity và SecuredOperation là các vai trò kiến trúc ánh xạ vào các lớp giao diện, lớp điều khiển và thành phần Spring Security tương ứng.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-2"></a>

### DM · Hình 2.4.1b: Khung nhìn động xác thực người dùng

[![Hình 2.4.1b: Khung nhìn động xác thực người dùng](hinh-kien-truc/dm-2.jpg)](hinh-kien-truc/dm-2.jpg)

**Lập luận khi bảo vệ**

Điểm rẽ quan trọng là có tìm thấy tài khoản hay chưa. Chỉ tài khoản tồn tại mới có bộ đếm riêng để cập nhật. Theo dõi lần thử theo nguồn bổ sung cho trường hợp còn lại. Phản hồi ra ngoài có thể giống nhau dù xử lý nội bộ khác nhau.

**Chi tiết trên hình và trong thuyết minh gốc**

SignInForm tiếp nhận thông tin đăng nhập và chuyển yêu cầu đến AuthenticationManager thông qua HTTPS. AuthenticationManager kiểm tra trạng thái khóa tạm thời theo tài khoản/địa chỉ IP và ủy quyền cho AuthenticationProvider của Spring Security thực hiện xác thực trực tiếp trên UserDB.

AuthenticationProvider gọi UserDB.findByUsername(username) để nạp Account cùng danh sách vai trò (Role) đã được khởi tạo sẵn, đối chiếu mật khẩu nhập vào với passwordHash (BCrypt) và kiểm tra trạng thái tài khoản. Khi xác thực không thành công, hệ thống phân tách hai trường hợp: (1) nếu tài khoản tồn tại nhưng sai mật khẩu, AuthenticationManager cập nhật nguyên tử bộ đếm thất bại trong cửa sổ 05 phút (failedLoginAttempts, failedWindowStart, và đặt lockedUntil = now + 30 phút khi đạt ngưỡng 05 lần) qua UserDB.saveLoginAttemptState(account) trong giao dịch độc lập (Propagation.REQUIRES_NEW) để bảo đảm trạng thái được commit dù lời gọi đăng nhập ném ngoại lệ; (2) nếu không tìm thấy tài khoản, không gọi saveLoginAttemptState(account) mà chỉ tăng bộ đếm thất bại theo địa chỉ IP/username trong cửa sổ 05 phút để phòng brute-force và ghi AuditEvent với actorType = UNAUTHENTICATED (Propagation.REQUIRES_NEW). Cả hai trường hợp đều trả về thông báo lỗi xác thực chung, không tiết lộ tài khoản có tồn tại hay không. Nếu xác thực thành công và tài khoản đủ điều kiện truy cập, hệ thống đặt lại bộ đếm thất bại qua UserDB, tạo phiên mới và ghi nhật ký đăng nhập thành công.

SessionTokenStore tạo opaque token và lưu ngữ cảnh phiên phía máy chủ, truyền tới trình duyệt qua cookie có thuộc tính Secure, HttpOnly và SameSite phù hợp. Phiên đăng nhập hết hạn sau 30 phút không hoạt động và bị thu hồi ngay khi người dùng đăng xuất (revoke) hoặc khi Quản trị viên khóa tài khoản/thay đổi vai trò (revokeByAccountId).

Hình 2.4.1b vẽ ở mức khái quát nên gộp chung nhánh xác thực thất bại (thực tế chỉ gọi UserDB.saveLoginAttemptState(account) khi tài khoản tồn tại, chi tiết tách nhánh xem Hình 2.2.3.1 Tài liệu mô tả kiến trúc phân tán), và nhãn TTL 30 min biểu thị thời hạn sống trượt (sliding idle timeout) 30 phút theo lastAccessedAt.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-3"></a>

### DM · Hình 2.4.1c: Khung nhìn động truy cập dữ liệu an toàn

[![Hình 2.4.1c: Khung nhìn động truy cập dữ liệu an toàn](hinh-kien-truc/dm-3.jpg)](hinh-kien-truc/dm-3.jpg)

**Lập luận khi bảo vệ**

Đi từ kiểm tra phiên đến quyền thao tác rồi quyền trên dữ liệu. Thử thay mã báo cáo bằng mã thuộc nhóm khác. Phiên vẫn hợp lệ nhưng điều kiện sở hữu thất bại. Kiểm tra ở máy chủ chặn được cả yêu cầu gửi ngoài giao diện.

**Chi tiết trên hình và trong thuyết minh gốc**

SecureClient gửi yêu cầu truy cập tới WebSecurity qua HTTPS. WebSecurity sử dụng SessionTokenStore.validate(opaqueToken) để kiểm tra tính hợp lệ của phiên và thiết lập SecurityContext cho luồng xử lý hiện tại.

SecuredOperation đại diện cho lời gọi nghiệp vụ được bảo vệ. Thao tác authorize kết hợp kiểm tra quyền chức năng qua chính sách phân quyền trước thao tác trước khi thực thi phương thức nghiệp vụ và kiểm tra quyền mức đối tượng tại lớp điều khiển hoặc dịch vụ tương ứng. Nếu phiên không hợp lệ (401 Unauthorized) hoặc người dùng không đủ quyền (403 Forbidden), hệ thống từ chối yêu cầu trước khi thay đổi dữ liệu và ghi nhận AuditEvent độc lập (Propagation.REQUIRES_NEW) qua IAuditLogSystem. SecurityContext luôn được giải phóng trong khối finally khi kết thúc yêu cầu, kể cả khi phát sinh ngoại lệ.

Hệ thống theo dõi số lần đăng nhập thất bại liên tiếp trong cửa sổ 05 phút theo địa chỉ IP và tài khoản liên quan. Khi đạt ngưỡng 05 lần thất bại, hệ thống khóa tạm thời tài khoản trong 30 phút, đồng thời ghi nhận AuditEvent qua IAuditLogSystem và kích hoạt cảnh báo an ninh cho Quản trị viên qua INotificationSystem trong vòng 01 phút theo cơ chế tại Mục 2.4.7. Các hành vi vượt quyền bị chặn ngay trước khi thay đổi dữ liệu và phát cảnh báo an ninh theo chính sách.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-4"></a>

### DM · Hình 2.4.1d: Khung nhìn tĩnh bảo mật và lưu trữ tệp đính kèm

[![Hình 2.4.1d: Khung nhìn tĩnh bảo mật và lưu trữ tệp đính kèm](hinh-kien-truc/dm-4.png)](hinh-kien-truc/dm-4.png)

**Lập luận khi bảo vệ**

Tách người quyết định quyền truy cập khỏi thành phần hiểu định dạng, bộ quét và kho tệp. Metadata giữ liên kết nghiệp vụ và khóa lưu trữ. Đổi tên hiển thị vì vậy không buộc đổi định danh vật lý.

**Chi tiết trên hình và trong thuyết minh gốc**

Các lớp điều khiển có nghiệp vụ đính kèm tệp (StudentProfileManager, ReportTrackingManager, TopicCatalogManager và GradeAppealManager) đều sử dụng IFileSecurityAndStorageSystem thông qua hai operation uploadSecureAttachment(file, attachmentType) và retrieveAttachment(fileId).

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-5"></a>

### DM · Hình 2.4.1e: Khung nhìn động bảo mật và lưu trữ tệp đính kèm

[![Hình 2.4.1e: Khung nhìn động bảo mật và lưu trữ tệp đính kèm](hinh-kien-truc/dm-5.jpg)](hinh-kien-truc/dm-5.jpg)

**Lập luận khi bảo vệ**

Đọc theo ba mốc nhận, kiểm tra và công nhận. Tệp quá lớn có thể dừng sớm. Kết quả quét chưa xác định phải được xử lý riêng. Nếu ghi tệp thành công rồi giao dịch dữ liệu thất bại, cần bù hoặc đối soát tệp mồ côi.

**Chi tiết trên hình và trong thuyết minh gốc**

Tệp tải lên được tiếp nhận qua Spring MultipartFile, kiểm tra định dạng và dung lượng theo SystemConfig, sau đó quét mã độc đồng bộ trong luồng HttpRequestThread bằng dịch vụ ClamAV (clamd) với cơ sở định nghĩa cập nhật hằng ngày. Tệp không hợp lệ, chứa mã độc hoặc chưa quét thành công không được phép lưu hay phát hành, trường hợp phát hiện mã độc hoặc lỗi quét được ghi AuditEvent độc lập (Propagation.REQUIRES_NEW) và gửi cảnh báo an ninh cho Quản trị viên qua INotificationSystem.

Tệp sạch được lưu tại kho tệp độc lập (FileStorage) theo mã lưu trữ nội bộ storageKey, còn siêu dữ liệu AttachmentMetadata (fileId, storageKey, size, contentType, checksum, scanStatus, storageStatus, uploadedAt) được lưu qua AttachmentDB trong cùng giao dịch nghiệp vụ. Hệ thống chỉ xác nhận thành công sau khi tệp được lưu an toàn và giao dịch CSDL đã commit, các tệp mồ côi phát sinh nếu giao dịch rollback được dọn dẹp bằng tác vụ nền. Khi tải xuống, retrieveAttachment(fileId) kiểm tra quyền truy cập ở mức đối tượng và trạng thái khả dụng vật lý của tệp, không cung cấp URL công khai trực tiếp tới kho lưu trữ.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-6"></a>

### DM · Hình 2.4.2a: Khung nhìn tĩnh cơ chế lưu trữ bền vững

[![Hình 2.4.2a: Khung nhìn tĩnh cơ chế lưu trữ bền vững](hinh-kien-truc/dm-6.png)](hinh-kien-truc/dm-6.png)

**Lập luận khi bảo vệ**

DBClass biểu diễn điểm truy xuất theo nhóm dữ liệu. Repository cung cấp thao tác trên thực thể, bộ ánh xạ chuyển trạng thái đối tượng thành thao tác quan hệ, pool cấp kết nối. Gộp các vai trò này vào Manager sẽ buộc mỗi ca sử dụng tự xử lý vòng đời kết nối.

**Chi tiết trên hình và trong thuyết minh gốc**

PersistencyClient là vai trò đại diện cho các lớp điều khiển hoặc dịch vụ cần truy xuất dữ liệu. TransactionInterceptor và PlatformTransactionManager của Spring điều phối ranh giới giao dịch và thời điểm flush của EntityManager. DBClass đại diện cho các lớp Persistence gồm UserDB, ResearchTopicDB, EvaluationDB, InteractionDB, AdminDB và AttachmentDB; DBManager hỗ trợ truy cập dữ liệu thông qua các abstraction Persistence. PersistentClass đại diện cho thực thể cần lưu trữ bền vững. Các operation đọc, tạo, cập nhật và xóa trong DBClass mô tả cơ chế truy xuất dữ liệu dùng chung cho các lớp Persistence.

Các lớp Persistence sử dụng giao diện Spring Data JPA Repository và EntityManager để ánh xạ, truy xuất và cập nhật thực thể. Hibernate chuyển thao tác ORM thành SQL qua MySQL Connector/J; DataSource (HikariCP) quản lý pool kết nối đến MySQL InnoDB. Persistence Context được quản lý theo ngữ cảnh giao dịch thích hợp, không chia sẻ một EntityManager vật lý giữa nhiều luồng. Riêng AttachmentDB quản lý siêu dữ liệu AttachmentMetadata trên MySQL và tham chiếu nội dung tệp vật lý trên kho tệp độc lập (FileStorage) thông qua storageKey. Hình 2.4.2a cũng thể hiện cụm khởi tạo tầng lưu trữ (SpringBoot, EntityManagerFactory) và cụm sao lưu, phục hồi dữ liệu độc lập (BackupProcess, BackupStorage, RecoveryOperator).

Các thực thể kỹ thuật ScheduledJob, FacultySyncTask và OutboxEvent cũng được lưu bền vững trên MySQL bằng JPA/Hibernate để bảo đảm khả năng phục hồi công việc nền và chống mất thông điệp. Các kiểu FileData, AttachmentType, AuditEvent và AuditLogFilter là hợp đồng dữ liệu (DTO/enum), không ánh xạ thành bảng riêng. Tệp đính kèm của hồ sơ sinh viên, báo cáo tiến độ, tài liệu đề tài và minh chứng khiếu nại điểm được tham chiếu tới thực thể AttachmentMetadata (fileId, storageKey) quản lý qua AttachmentDB, bảo đảm kiểm soát phân quyền tải xuống và không để lộ URL trực tiếp của kho tệp.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-7"></a>

### DM · Hình 2.4.2b: Khung nhìn động đọc dữ liệu

[![Hình 2.4.2b: Khung nhìn động đọc dữ liệu](hinh-kien-truc/dm-7.png)](hinh-kien-truc/dm-7.png)

**Lập luận khi bảo vệ**

Theo mã định danh đi xuống và dữ liệu đi lên. Trường hợp không có bản ghi cần được diễn giải theo ca sử dụng. Danh sách rỗng có thể hợp lệ, còn thiếu đề tài khi xét đơn khiến thao tác phải dừng.

**Chi tiết trên hình và trong thuyết minh gốc**

PersistencyClient gọi read(id) thông qua DBClass. DBClass sử dụng JpaRepository.findById(), được hỗ trợ bởi EntityManager.find() để tìm thực thể. Khi cần đọc từ CSDL, Hibernate thực hiện SELECT qua JDBC và ánh xạ kết quả thành PersistentClass, nếu không tồn tại thì trả kết quả rỗng. Nếu thực thể đã nằm trong Persistence Context của giao dịch hiện tại, Hibernate trả về chính thể hiện (instance) đang được quản lý mà không phát sinh thêm câu lệnh SELECT.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-8"></a>

### DM · Hình 2.4.2c: Khung nhìn động tạo dữ liệu

[![Hình 2.4.2c: Khung nhìn động tạo dữ liệu](hinh-kien-truc/dm-8.png)](hinh-kien-truc/dm-8.png)

**Lập luận khi bảo vệ**

Phân biệt tạo đối tượng trong bộ nhớ, phát lệnh ghi và xác nhận giao dịch. Ràng buộc duy nhất có thể phát hiện xung đột muộn. Chỉ báo thành công khi đơn vị công việc đã được xác nhận.

**Chi tiết trên hình và trong thuyết minh gốc**

Khi tạo dữ liệu mới, PersistencyClient gọi thao tác create(entity) trong phạm vi giao dịch. TransactionInterceptor ủy quyền cho PlatformTransactionManager mở giao dịch (BEGIN), sau đó DBClass sử dụng JpaRepository.save() và EntityManager.persist() để đưa thực thể mới vào Persistence Context. Khi giao dịch chuẩn bị kết thúc, PlatformTransactionManager kích hoạt EntityManager.flush() để Hibernate sinh câu lệnh INSERT xuống MySQL InnoDB trước khi gọi COMMIT. Trường hợp khóa chính sinh theo GenerationType.IDENTITY, Hibernate thực hiện INSERT ngay tại persist() để lấy giá trị khóa, câu lệnh vẫn nằm trong giao dịch nên chỉ có hiệu lực sau COMMIT. Chỉ khi COMMIT thành công, hệ thống mới xác nhận kết quả tạo dữ liệu, nếu thao tác nghiệp vụ, quá trình flush hoặc ràng buộc CSDL gặp lỗi, PlatformTransactionManager thực hiện ROLLBACK.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-9"></a>

### DM · Hình 2.4.2d: Khung nhìn động cập nhật dữ liệu

[![Hình 2.4.2d: Khung nhìn động cập nhật dữ liệu](hinh-kien-truc/dm-9.png)](hinh-kien-truc/dm-9.png)

**Lập luận khi bảo vệ**

Đối chiếu dữ liệu lúc mở màn hình với trạng thái lúc ghi. Cơ chế theo dõi thay đổi giúp phát hiện thuộc tính sửa trong phiên làm việc. Phát hiện một người khác đã sửa cần điều kiện phiên bản hoặc chiến lược khóa thích hợp.

**Chi tiết trên hình và trong thuyết minh gốc**

PersistencyClient yêu cầu cập nhật thực thể trong giao dịch do TransactionInterceptor và PlatformTransactionManager quản lý. DBClass truy xuất thực thể hiện có qua JpaRepository.findById(), kiểm tra điều kiện nghiệp vụ và áp dụng các thay đổi hợp lệ lên thực thể đang được quản lý. Trước khi COMMIT, PlatformTransactionManager gọi EntityManager.flush() để Hibernate thực hiện dirty checking và phát sinh câu lệnh UPDATE (kèm kiểm tra phiên bản nếu áp dụng). Giao dịch chỉ được xác nhận sau COMMIT, lỗi kiểm tra, vi phạm ràng buộc hoặc xung đột phiên bản kích hoạt ROLLBACK theo cơ chế tại Mục 2.4.3.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-10"></a>

### DM · Hình 2.4.2e: Khung nhìn động xóa dữ liệu

[![Hình 2.4.2e: Khung nhìn động xóa dữ liệu](hinh-kien-truc/dm-10.png)](hinh-kien-truc/dm-10.png)

**Lập luận khi bảo vệ**

Trước khi đi theo mũi tên xóa, xét thời hạn lưu và tham chiếu từ đối tượng khác. Một đơn đã xét có giá trị giải trình. Chuyển trạng thái hủy giữ được lịch sử. Xóa vật lý phù hợp khi chính sách cho phép và ràng buộc tham chiếu được thỏa.

**Chi tiết trên hình và trong thuyết minh gốc**

Trước khi xóa, PersistencyClient kiểm tra quyền truy cập và chính sách lưu giữ dữ liệu. Chỉ với dữ liệu không thuộc diện bảo toàn lịch sử mới được phép xóa vật lý trong giao dịch trong phạm vi giao dịch thông qua DBClass, JpaRepository.delete() và EntityManager.remove(); PlatformTransactionManager kích hoạt EntityManager.flush() sinh DELETE và chỉ xác nhận sau khi COMMIT thành công. Nếu vi phạm ràng buộc khóa ngoại, flush thất bại và giao dịch được ROLLBACK. Dữ liệu nghiên cứu, điểm số lịch sử và AuditLog không được xóa vật lý qua CRUD thông thường mà áp dụng chính sách từ chối hoặc chuyển trạng thái nghiệp vụ.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-11"></a>

### DM · Hình 2.4.2f: Khung nhìn động khởi tạo hạ tầng lưu trữ

[![Hình 2.4.2f: Khung nhìn động khởi tạo hạ tầng lưu trữ](hinh-kien-truc/dm-11.png)](hinh-kien-truc/dm-11.png)

**Lập luận khi bảo vệ**

Pool quản lý kết nối dùng lại, bộ quản lý thực thể gắn với ngữ cảnh làm việc. Khởi tạo hạ tầng một lần giúp tránh dựng lại cấu hình cho từng yêu cầu. Pool hữu hạn cũng giải thích vì sao giữ giao dịch lúc chờ dịch vụ ngoài dễ gây nghẽn.

**Chi tiết trên hình và trong thuyết minh gốc**

Khi Spring Boot khởi động, hệ thống khởi tạo DataSource và pool kết nối HikariCP theo cấu hình, thiết lập EntityManagerFactory cho JPA/Hibernate và tạo các Repository proxy liên kết với hạ tầng Persistence. Các lớp điều khiển sử dụng những thành phần đã được cấu hình thay vì tự mở hoặc đóng kết nối JDBC. Bước createEntityManager() minh họa việc liên kết proxy EntityManager theo ngữ cảnh giao dịch cho các Repository, không chia sẻ một thể hiện vật lý giữa nhiều luồng.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-12"></a>

### DM · Hình 2.4.2g: Khung nhìn động sao lưu và phục hồi

[![Hình 2.4.2g: Khung nhìn động sao lưu và phục hồi](hinh-kien-truc/dm-12.png)](hinh-kien-truc/dm-12.png)

**Lập luận khi bảo vệ**

Phân biệt khôi phục sau dừng tiến trình với mất cả thiết bị. Nhật ký giao dịch hỗ trợ trường hợp đầu. Trường hợp sau cần bản sao ở miền sự cố độc lập. RPO đo khoảng dữ liệu có thể mất, RTO đo thời gian gián đoạn cho phép. Đây là mục tiêu cần diễn tập.

**Chi tiết trên hình và trong thuyết minh gốc**

BackupProcess hoạt động theo lịch độc lập với vòng đời xử lý nghiệp vụ: thực hiện full backup CSDL lúc 02:00 hằng ngày ở chế độ nhất quán (mysqldump --single-transaction) và ghi nhận vị trí binary log tại thời điểm sao lưu, chuyển bản sao binary log đến kho dự phòng (BackupStorage) với chu kỳ không quá 15 phút và sao lưu kho tệp đính kèm với chu kỳ không quá 24 giờ. BackupStorage đặt tại miền sự cố độc lập với dữ liệu chính. Để bảo đảm mọi giao dịch đã xác nhận đều bền vững trước khi trả phản hồi thành công, cấu hình đề xuất cho MySQL InnoDB là innodb_flush_log_at_trx_commit = 1 và sync_binlog = 1.

Khi ứng dụng hoặc tiến trình gặp sự cố nhưng lưu trữ chính còn nguyên vẹn (sự cố Loại 1), hệ thống xác nhận InnoDB crash recovery đã bảo toàn các giao dịch đã commit, khởi động lại ứng dụng và kích hoạt phục hồi công việc nền (Mục 2.4.5). Khi mất lưu trữ chính (sự cố Loại 2), RecoveryOperator khôi phục CSDL từ bản full backup mới nhất kết hợp phát lại binary log từ vị trí binary log được ghi nhận cùng bản full backup đến thời điểm phù hợp, đồng thời khôi phục kho tệp từ bản sao khả dụng gần nhất.

Khung loop biểu diễn khái quát ba lịch sao lưu chạy độc lập nhau (full backup 02:00 hằng ngày, binary log ≤ 15 phút và kho tệp ≤ 24 giờ).

| Phạm vi sự cố | Chính sách |
| --- | --- |
| Loại 1: ứng dụng/tiến trình, lưu trữ còn nguyên | RPO = 0 đối với giao dịch đã xác nhận. Khởi động lại, InnoDB tự phục hồi, tiếp tục công việc chờ. |
| Loại 2: mất dữ liệu lưu trữ chính | CSDL RPO ≤ 15 phút, tệp RPO ≤ 24 giờ. Khôi phục full backup và phát lại binary log đến thời điểm phù hợp, khôi phục kho tệp. |
| RTO | ≤ 02 giờ cho dịch vụ nghiệp vụ cốt lõi trong phạm vi sự cố đã xác định và có dữ liệu dự phòng khả dụng. |

Sau phục hồi, hệ thống đối soát tính toàn vẹn nghiệp vụ gồm chỉ tiêu đề tài, StudentPeriodMembership và trạng thái đơn, tính đầy đủ của các đầu điểm, các công việc nền chưa hoàn tất và liên kết giữa AttachmentMetadata với tệp vật lý. Tệp bị thiếu hoặc sai checksum được đánh dấu unavailable, hồ sơ liên quan không được xem là đầy đủ cho đến khi được xử lý. Việc phục hồi ScheduledJob, OutboxEvent và FacultySyncTask phải kiểm soát chống xử lý trùng kể cả khi CSDL được khôi phục về thời điểm trước khi gửi.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-13"></a>

### DM · Hình 2.4.3a: Khung nhìn tĩnh giao dịch và đồng thời

[![Hình 2.4.3a: Khung nhìn tĩnh giao dịch và đồng thời](hinh-kien-truc/dm-13.png)](hinh-kien-truc/dm-13.png)

**Lập luận khi bảo vệ**

Đặt biên giao dịch quanh quyết định nghiệp vụ gồm nhiều lần ghi. Thành phần chặn lời gọi quản lý bắt đầu và kết thúc. Lớp điều phối xác định việc gì phải cùng thành công. Nếu từng lớp lưu tự xác nhận riêng, có thể có đơn đã duyệt nhưng thiếu thành viên.

**Chi tiết trên hình và trong thuyết minh gốc**

TransactionClient đại diện cho các lớp điều khiển và dịch vụ thực hiện nghiệp vụ trong giao dịch. Spring TransactionInterceptor phối hợp với PlatformTransactionManager quản lý ranh giới giao dịch, các lớp Persistence sử dụng JPA/Hibernate và MySQL InnoDB để truy xuất, khóa bản ghi và cập nhật dữ liệu.

ResearchTopicDB hỗ trợ khóa bi quan (SELECT ... FOR UPDATE) khi xét duyệt sinh viên và duy trì ràng buộc duy nhất UNIQUE(studentId, periodId) trên StudentPeriodMembership. EvaluationDB hỗ trợ lưu đầu điểm độc lập, khóa bản ghi điều phối lượt đánh giá, bảo đảm ràng buộc duy nhất theo lượt chấm/đề tài/người chấm và kiểm tra phiên bản (version với phiên bản) trên EvaluationRecord khi sửa điểm. Cơ chế idempotency và các ràng buộc duy nhất được áp dụng theo từng nghiệp vụ nhằm ngăn xử lý lặp và bảo toàn tính toàn vẹn dữ liệu.

| Nghiệp vụ | Giải pháp thiết kế |
| --- | --- |
| Đăng ký, nộp báo cáo | Idempotency key theo thao tác kết hợp ràng buộc UNIQUE phù hợp. Gửi lại cùng khóa trả kết quả cũ, không chặn các lần nộp mới hợp lệ. |
| Xét duyệt sinh viên | Khóa điều phối ổn định theo sinh viên/đợt (Account) và khóa ResearchTopic (SELECT ... FOR UPDATE) theo thứ tự nhất quán, ràng buộc UNIQUE(studentId, periodId) trên StudentPeriodMembership. |
| Đủ chỉ tiêu / tham gia chính thức | Trong cùng transaction: tạo membership, cập nhật số thành viên, chuyển trạng thái đề tài sang FULL_QUOTA, từ chối các đơn chờ còn lại của đề tài và hủy các đơn chờ khác của sinh viên trong cùng đợt. |
| Hủy phân công | Khóa bản ghi và kiểm tra điều kiện chưa phát sinh báo cáo tiến độ hoặc điểm quá trình, cập nhật lại số thành viên và giải phóng StudentPeriodMembership trong cùng giao dịch nếu hợp lệ. |
| Chấm nghiệm thu | Ràng buộc UNIQUE theo (lượt đánh giá, topicId, evaluatorId), mỗi thành viên hội đồng lưu đầu điểm độc lập, khóa bản ghi điều phối tổng hợp để chỉ tính điểm trung bình khi đủ 100% thành viên đã chấm. |
| Sửa điểm chưa chốt | Sử dụng thuộc tính kỹ thuật version trên EvaluationRecord để từ chối cập nhật lỗi thời đối với điểm quá trình hoặc phiếu điểm chưa chốt (isFinalized = false), khi xử lý phúc khảo, hệ thống tạo EvaluationRecord mới để bảo toàn lịch sử điểm gốc. |
| Phúc khảo / phân công | Kiểm tra xung đột lợi ích (độc lập hội đồng theo accountId) trong transaction, kiểm soát hạn 07 ngày làm việc tính từ resultPublishDate theo đồng hồ máy chủ. |
| Đóng/mở ca, đổi trạng thái | Khóa bi quan hoặc kiểm tra trạng thái/scheduleVersion, chỉ cho phép chuyển trạng thái hợp lệ, không thực thi trùng gây sai lệch. |

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-14"></a>

### DM · Hình 2.4.3b: Khung nhìn động kích hoạt giao dịch

[![Hình 2.4.3b: Khung nhìn động kích hoạt giao dịch](hinh-kien-truc/dm-14.png)](hinh-kien-truc/dm-14.png)

**Lập luận khi bảo vệ**

Dò hai lối ra khỏi cùng phạm vi xử lý. Lỗi thuộc diện hoàn tác phải đến được cơ chế quản lý giao dịch. Nếu tầng trong nuốt lỗi rồi trả thành công, tầng ngoài có thể xác nhận dữ liệu dở dang. Email đã rời hệ thống cũng nằm ngoài khả năng hoàn tác của MySQL.

**Chi tiết trên hình và trong thuyết minh gốc**

TransactionClient gọi phương thức nghiệp vụ có ranh giới giao dịch. TransactionInterceptor ủy quyền cho PlatformTransactionManager mở hoặc tham gia giao dịch phù hợp (BEGIN); DBClass đại diện cho lớp Persistence thực hiện đọc, khóa và ghi dữ liệu trên MySQL InnoDB. Khi mọi kiểm tra và cập nhật thành công, PlatformTransactionManager thực hiện COMMIT. Nếu phát sinh lỗi nghiệp vụ, vi phạm ràng buộc hoặc deadlock thuộc chính sách rollback, giao dịch được ROLLBACK. Với các lỗi có thể thử lại như InnoDB deadlock, TransactionClient chỉ thực hiện retry có giới hạn trong một giao dịch mới. Kết quả thành công chỉ được trả về sau khi COMMIT hoàn tất.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-15"></a>

### DM · Hình 2.4.3c: Khung nhìn động xét duyệt hai sinh viên cho vị trí cuối

[![Hình 2.4.3c: Khung nhìn động xét duyệt hai sinh viên cho vị trí cuối](hinh-kien-truc/dm-15.png)](hinh-kien-truc/dm-15.png)

**Lập luận khi bảo vệ**

Giả sử chỉ tiêu 3 và đã nhận 2. A giữ khóa đề tài, đọc 2, duyệt rồi xác nhận 3. B chờ, sau đó đọc lại 3 và dừng. Nếu A hoàn tác, B có thể nhận suất. Khóa trên hai đơn riêng biệt sẽ bỏ sót tài nguyên chung. Thứ tự lấy khóa nhất quán giúp giảm nguy cơ bế tắc.

**Chi tiết trên hình và trong thuyết minh gốc**

Biểu đồ minh họa hai yêu cầu đồng thời xét duyệt hai sinh viên khác nhau cùng tranh vị trí chỉ tiêu cuối cùng của một đề tài. Giao dịch A lấy khóa điều phối trên bản ghi ổn định đã tồn tại rồi lấy khóa trên ResearchTopic, đọc lại trạng thái, thời hạn và chỉ tiêu còn lại, giao dịch B phải chờ khóa dòng ResearchTopic.

Giao dịch A tạo StudentPeriodMembership, phê duyệt đơn, cập nhật số thành viên, hủy các đơn chờ khác của sinh viên A trong cùng đợt, khi đề tài đạt đủ chỉ tiêu nên chuyển trạng thái sang FULL_QUOTA và từ chối các đơn chờ còn lại của đề tài. AuditLog và OutboxEvent liên quan được lưu trong cùng giao dịch trước khi COMMIT. Sau khi A commit và giải phóng khóa, giao dịch B nhận khóa, đọc lại trạng thái mới thấy đề tài đã đầy (remainingQuota = 0) nên ném QuotaExceededException và rollback hoàn toàn.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-16"></a>

### DM · Hình 2.4.3d: Nhập điểm nghiệm thu đồng thời

[![Hình 2.4.3d: Nhập điểm nghiệm thu đồng thời](hinh-kien-truc/dm-16.png)](hinh-kien-truc/dm-16.png)

**Lập luận khi bảo vệ**

Trên hình, A và B là hai thành viên khác nhau. Khóa chung trên lượt đánh giá buộc người vào sau thấy phiếu vừa xác nhận và kiểm tra đủ hội đồng. Nếu chỉ khóa từng phiếu, cả hai có thể cùng thấy thiếu một người. Một tình huống khác là sửa cùng phiếu. Hai tab đọc phiếu phiên bản 4. Lần ghi đầu đưa phiên bản lên 5. Lần sau mang 4 phải nhận xung đột và tải lại. Khóa ngắn khi tổng hợp bảo vệ kết quả chung, còn phiên bản phát hiện dữ liệu cũ trong thời gian người chấm suy nghĩ ngoài giao dịch.

**Chi tiết trên hình và trong thuyết minh gốc**

Biểu đồ minh họa hai thành viên hội đồng cuối cùng được phân công nộp điểm nghiệm thu đồng thời. Cả hai sử dụng EvaluationDB để lấy khóa bi quan trên bản ghi điều phối lượt đánh giá. Giao dịch A nhận khóa trước, xác minh phân công, lưu EvaluationRecord của thành viên A cùng AuditLog, và đếm số thành viên đã chấm, do chưa đạt 100% nên chưa tổng hợp điểm, sau đó commit và nhả khóa.

Giao dịch B nhận khóa kế tiếp, đọc trạng thái mới nhất, xác minh điều kiện nghiệp vụ và lưu EvaluationRecord của thành viên B cùng AuditLog. Khi toàn bộ 100% thành viên được phân công đã chấm, hệ thống tính điểm trung bình và lưu vào thuộc tính finalDefenseScore, chuyển trạng thái đề tài sang EVALUATED và có thể tạo OutboxEvent nội bộ báo hoàn tất chấm điểm cho Trưởng khoa trong cùng giao dịch. Hệ thống không công bố hay gửi thông báo điểm nghiệm thu cho Sinh viên trước mốc resultPublishDate do Trưởng khoa cấu hình. Ràng buộc UNIQUE theo lượt đánh giá, đề tài và accountId người chấm ngăn trùng đầu điểm, phiên bản trên EvaluationRecord chống ghi đè lỗi thời khi cập nhật điểm quá trình hoặc phiếu điểm chưa chốt (isFinalized = false), còn xử lý phúc khảo vẫn tạo EvaluationRecord mới để bảo toàn lịch sử kiểm toán. Các lỗi nghiệp vụ hoặc ràng buộc được rollback theo Hình 2.4.3b.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-17"></a>

### DM · Hình 2.4.4a: Khung nhìn tĩnh cơ chế giao tiếp

[![Hình 2.4.4a: Khung nhìn tĩnh cơ chế giao tiếp](hinh-kien-truc/dm-17.png)](hinh-kien-truc/dm-17.png)

**Lập luận khi bảo vệ**

Phân biệt nội dung chung, trạng thái của từng người nhận và ý định chuyển tin. Một thông báo cho ba sinh viên có thể có ba thời điểm đọc. Một cờ chung sẽ khiến lần mở đầu tiên đánh dấu thay cả nhóm.

**Chi tiết trên hình và trong thuyết minh gốc**

NotificationClient đại diện cho các lớp điều khiển hoặc dịch vụ phát sinh thông báo, giao tiếp qua giao diện INotificationSystem được hiện thực bởi subsystem NotificationSystem. Giao diện cung cấp bốn operation: sendUserNotification(recipient : Account, notification : Notification) : void, broadcastNotification(recipients : List&lt;Account&gt;, notification : Notification) : void, revokeNotification(notification : Notification) : boolean, và markAsRead(recipient : Account, notification : Notification) : void. Khi đề xuất đề tài mới, TopicCatalogManager phát thông báo chờ duyệt tới Hội đồng khoa, kết quả duyệt hoặc từ chối đề tài được thông báo qua CouncilEvaluationManager

InteractionDB quản lý Notification và NotificationRecipient. NotificationSystem đồng thời ghi OutboxEvent bền vững trên MySQL trong cùng giao dịch nghiệp vụ. NotificationWorker nhận việc nguyên tử từ OutboxEvent và phân phối thông qua vai trò NotificationDelivery. NotificationClient và NotificationDelivery là hai vai trò đại diện cho thành phần phát sinh và kênh phân phối thông báo.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-18"></a>

### DM · Hình 2.4.4b: Khung nhìn động gửi thông báo

[![Hình 2.4.4b: Khung nhìn động gửi thông báo](hinh-kien-truc/dm-18.png)](hinh-kien-truc/dm-18.png)

**Lập luận khi bảo vệ**

Tìm thời điểm ý định gửi đã bền vững, rồi theo worker ra từng kênh. Nếu gửi trước khi xác nhận, người dùng có thể nhận tin về thay đổi bị hủy. Nếu chỉ gọi gửi sau xác nhận mà thiếu bản ghi chờ, sự cố giữa hai bước có thể làm mất tin.

**Chi tiết trên hình và trong thuyết minh gốc**

NotificationClient gọi sendUserNotification() (hoặc broadcastNotification()) qua INotificationSystem. NotificationSystem lưu Notification, NotificationRecipient và OutboxEvent trong cùng giao dịch với thay đổi nghiệp vụ rồi trả về. Nếu giao dịch nghiệp vụ rollback thì không tồn tại OutboxEvent đã commit nào để phát đi.

Sau khi giao dịch nghiệp vụ commit, NotificationWorker trên AsyncWorkerThread nhận sự kiện bằng thao tác nguyên tử, kiểm tra trạng thái thu hồi (isRevoked) và trạng thái xử lý hiện tại trước khi phân phối qua NotificationDelivery bằng SSE hoặc Email. Worker ghi kết quả giao nhận theo từng kênh và người nhận, nếu gặp lỗi tạm thời, lưu retryCount và nextRetryAt để thử lại có giới hạn, các sự kiện đã thu hồi hoặc đã hoàn tất được bỏ qua theo trạng thái bền vững.Khi ứng dụng khởi động lại sau sự cố (khi tiến trình JVM cũ đã dừng hẳn), cơ chế phục hồi khởi động của NotificationSystem đặt lại các bản ghi OutboxEvent đang dở dang (RUNNING) về trạng thái sẵn sàng để tiếp tục phân phối kèm kiểm soát chống trùng.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-19"></a>

### DM · Hình 2.4.5a: Khung nhìn tĩnh tiến trình chạy ngầm

[![Hình 2.4.5a: Khung nhìn tĩnh tiến trình chạy ngầm](hinh-kien-truc/dm-19.png)](hinh-kien-truc/dm-19.png)

**Lập luận khi bảo vệ**

Bộ lập lịch biết khi nào đến hạn. Bản ghi việc giữ ý định qua lần khởi động lại. Handler biết điều kiện nghiệp vụ. Tách ba vai trò cho phép thêm loại việc mà vẫn dùng chung cách nhận, theo dõi và phục hồi.

**Chi tiết trên hình và trong thuyết minh gốc**

JobClient đại diện cho các lớp điều khiển hoặc dịch vụ đăng ký, cập nhật và hủy công việc theo lịch thông qua giao diện IBackgroundJobSchedulerSystem, được hiện thực bởi BackgroundJobSchedulerSystem. Subsystem lưu thực thể kỹ thuật ScheduledJob bền vững trên MySQL gồm đúng tám thuộc tính: jobId, jobType, targetId, scheduledAt, status, retryCount, nextRetryAt và scheduleVersion nhằm hỗ trợ thực thi đúng phiên bản lịch và phục hồi khi gián đoạn. Khi ứng dụng khởi động lại, SpringBoot gọi executeFallbackRecovery() qua giao diện này để phục hồi các công việc đến hạn bị gián đoạn.

Spring TaskScheduler định kỳ truy vấn các ScheduledJob đến hạn và điều phối sang ScheduledJobHandler thực thi trên AsyncWorkerThread. ScheduledJobHandler là vai trò đại diện cho các dịch vụ nghiệp vụ dùng chung thuộc tầng Business Services: nhận việc nguyên tử trên ScheduledJob, đọc/cập nhật dữ liệu qua Persistence và gọi INotificationSystem, IFacultyManagementSystem hoặc IAuditLogSystem tùy loại công việc, không gọi ngược lên các lớp Manager thuộc tầng Application. TaskScheduler và các AsyncWorkerThread cùng vận hành bên trong ApplicationServerProcess.

| Operation công khai | Lớp gọi chính | Trách nhiệm &amp; quy tắc xử lý |
| --- | --- | --- |
| schedulePhaseGateJobs(period : ResearchPeriod) : void | ScheduleAndCouncilManager | Lập lịch đóng/mở cổng các giai đoạn của đợt trong ≤ 01 phút, bao gồm cổng tiếp nhận đơn phúc khảo (GradeAppeal) theo hạn 07 ngày làm việc tính từ resultPublishDate kết hợp đồng hồ máy chủ. |
| scheduleShiftJobs(shift : RegistrationShift) : void | RegistrationShiftManager | Lập lịch mở và đóng ca đăng ký theo shiftId. Khi chỉnh sửa thời gian ca, tăng scheduleVersion để vô hiệu hóa các job cũ và tạo cặp job mở/đóng mới theo khung giờ mới. Khi hủy ca, chuyển trạng thái ca sang CANCELLED, tăng scheduleVersion để các job cũ tự chuyển SKIPPED và không tạo job mở/đóng mới |
| scheduleAppointmentReminder(appointment : Appointment) : void | AppointmentCoordinator | Lập lịch gửi thông báo nhắc lịch hẹn trước 30 phút cho Sinh viên và GVHD. |
| cancelAppointmentReminder(appointment : Appointment) : void | AppointmentCoordinator | Hủy hoặc vô hiệu hóa job nhắc lịch hẹn cũ thông qua scheduleVersion khi lịch hẹn bị hủy/đổi giờ. |
| scheduleReportDeadlineJob(period : ResearchPeriod) : void | ScheduleAndCouncilManager | Lập lịch kiểm tra hạn nộp báo cáo tiến độ của đợt, khi đến hạn, thao tác nội bộ -markOverdueReports(periodId) đọc lại trạng thái nộp mới nhất. |
| executeFallbackRecovery() : void | SpringBoot startup lifecycle | Quét và phục hồi 100% công việc đến hạn bị lỡ hoặc bị gián đoạn khi ứng dụng khởi động lại. |

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-20"></a>

### DM · Hình 2.4.5b: Khung nhìn động thực thi công việc theo lịch

[![Hình 2.4.5b: Khung nhìn động thực thi công việc theo lịch](hinh-kien-truc/dm-20.png)](hinh-kien-truc/dm-20.png)

**Lập luận khi bảo vệ**

Thử dừng máy qua giờ đóng ca. Khi chạy lại, cần tìm việc quá hạn, nhận quyền xử lý và kiểm tra phiên bản ca. Nếu lịch đã đổi, thực hiện theo thời điểm cũ sẽ đóng nhầm. Đọc lại trạng thái cũng giúp xử lý khi lượt trước đã hoàn tất một phần.

**Chi tiết trên hình và trong thuyết minh gốc**

Biểu đồ sử dụng scheduleShiftJobs(shift) làm ví dụ đại diện cho vòng đời lập lịch, phục hồi và thực thi công việc nền. Khi JobClient đăng ký, chỉnh sửa hoặc hủy lịch trong luồng HttpRequestThread, BackgroundJobSchedulerSystem lưu ScheduledJob cùng scheduleVersion mới trong giao dịch nghiệp vụ, công việc chỉ khả dụng để nhận xử lý sau khi giao dịch commit.

Khi ứng dụng khởi động lại sau sự cố, SpringBoot kích hoạt executeFallbackRecovery() để quét các ScheduledJob đã đến hạn nhưng chưa hoàn tất và đưa các job hợp lệ về trạng thái sẵn sàng thực thi lại. Trong hoạt động bình thường, TaskScheduler định kỳ truy vấn các job đến hạn (findDueJobs) và điều phối tới ScheduledJobHandler trên AsyncWorkerThread. Handler nhận việc nguyên tử, đồng thời việc đọc lại trạng thái thực thể mục tiêu, kiểm tra scheduleVersion và áp dụng chuyển trạng thái nghiệp vụ phải thực hiện trong cùng một giao thức khóa bi quan hoặc câu lệnh cập nhật có điều kiện (WHERE id = ? AND schedule_version = ?) nhằm loại trừ tranh chấp (race condition) với thao tác hủy hoặc đổi lịch diễn ra đồng thời, nếu công việc đã bị hủy hoặc scheduleVersion không khớp thì đánh dấu bỏ qua (SKIPPED).executeFallbackRecovery() chạy khi khởi động lại sau khi tiến trình cũ đã chấm dứt, đặt lại các job bị gián đoạn ở trạng thái RUNNING về PENDING để thực thi bù.

Với công việc hợp lệ, ScheduledJobHandler thực thi dịch vụ nghiệp vụ theo dữ liệu mới nhất, các cập nhật nghiệp vụ, AuditLog, OutboxEvent và trạng thái hoàn tất (DONE) của job được commit cùng nhau khi phù hợp. Nếu thực thi thất bại, giao dịch nghiệp vụ được rollback và trạng thái thử lại (retryCount, nextRetryAt) được lưu trong giao dịch độc lập (Propagation.REQUIRES_NEW). Các lời gọi mạng ra ngoài luôn thực hiện ngoài giao dịch giữ khóa nghiệp vụ. Cơ chế nhận việc nguyên tử theo trạng thái, scheduleVersion, retryCount/nextRetryAt và kiểm tra idempotency bảo đảm phục hồi không gây cập nhật trùng. Mọi quy tắc thời hạn nghiệp vụ luôn đối chiếu theo đồng hồ máy chủ kể cả khi scheduler chạy trễ.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-21"></a>

### DM · Hình 2.4.6a: Khung nhìn tĩnh giao tiếp với hệ thống của trường

[![Hình 2.4.6a: Khung nhìn tĩnh giao tiếp với hệ thống của trường](hinh-kien-truc/dm-21.png)](hinh-kien-truc/dm-21.png)

**Lập luận khi bảo vệ**

Nhà trường là nguồn có thẩm quyền cho dữ liệu học vụ. Proxy cung cấp điểm gọi ổn định, adapter hiểu định dạng bên ngoài, bộ ánh xạ chọn trường được phép cập nhật. Tách chúng để thay cấu trúc phản hồi mà vẫn bảo toàn phần tự khai.

**Chi tiết trên hình và trong thuyết minh gốc**

Cụm tích hợp chỉ đọc với Hệ thống Nhà trường gồm vai trò UniversityClient giao tiếp qua IUniversityDBSystem. Subsystem UniversityDBSystem hiện thực giao diện này với operation syncStudentAcademicInfo(studentCode : String) : StudentProfile qua Spring RestClient (REST/HTTPS chỉ đọc). Việc xác thực đăng nhập thuộc trách nhiệm của AuthenticationProvider tại Mục 2.4.1, không nằm trong IUniversityDBSystem. Sau khi nhận dữ liệu hợp lệ từ IUniversityDBSystem, UniversityClient cập nhật các trường học vụ chỉ đọc của hồ sơ sinh viên cục bộ thông qua UserDB.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-22"></a>

### DM · Hình 2.4.6b: Khung nhìn tĩnh giao tiếp với hệ thống của khoa

[![Hình 2.4.6b: Khung nhìn tĩnh giao tiếp với hệ thống của khoa](hinh-kien-truc/dm-22.png)](hinh-kien-truc/dm-22.png)

**Lập luận khi bảo vệ**

Khoa là đích nhận kết quả. Cần biểu diễn yêu cầu chuyển, trạng thái thử và người thực hiện nền. Nếu dùng chung quy trình đọc học vụ đồng bộ, thời gian đóng ca sẽ phụ thuộc trực tiếp vào độ sẵn sàng của Khoa.

**Chi tiết trên hình và trong thuyết minh gốc**

Cụm tích hợp bất đồng bộ với Hệ thống Quản lý Khoa gồm vai trò FacultyClient sử dụng giao diện IFacultyManagementSystem. Subsystem FacultyManagementSystem hiện thực exportApprovedTopicsAndGroups(shift : RegistrationShift, topics : List&lt;ResearchTopic&gt;) : String và retrySync(taskId : String) : void, lưu bền vững thực thể kỹ thuật FacultySyncTask (taskId, shiftId, approvedPayload, status, retryCount, nextRetryAt, idempotencyKey). FacultySyncWorker tiếp nhận tác vụ đã commit và gửi sang FacultyAPI qua Spring RestClient (REST/HTTPS).

Hai giao diện proxy giúp các lớp nghiệp vụ không phụ thuộc trực tiếp vào URL hay chi tiết HTTP client; UniversityAPI và FacultyAPI là các nhãn đại diện dịch vụ ngoài.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-23"></a>

### DM · Hình 2.4.6c: Khung nhìn động truy xuất dữ liệu sinh viên

[![Hình 2.4.6c: Khung nhìn động truy xuất dữ liệu sinh viên](hinh-kien-truc/dm-23.png)](hinh-kien-truc/dm-23.png)

**Lập luận khi bảo vệ**

Theo mã sinh viên ra ngoài rồi theo dữ liệu chính thức trở về hồ sơ. Mất kết nối, không tìm thấy và giá trị học vụ bằng 0 có ý nghĩa khác nhau. Ghi số 0 khi truy vấn lỗi có thể làm sai xét điều kiện.

**Chi tiết trên hình và trong thuyết minh gốc**

Khi đồng bộ hồ sơ sinh viên, StudentProfileManager gọi syncStudentAcademicInfo(studentCode) qua IUniversityDBSystem. Nếu dữ liệu học vụ trả về hợp lệ, hệ thống chỉ cập nhật các trường học vụ chỉ đọc của StudentProfile qua UserDB trong một giao dịch cục bộ mà không ghi đè các thông tin tự khai báo. Nếu timeout, không tìm thấy sinh viên (404) hoặc payload không hợp lệ, hệ thống giữ nguyên hồ sơ hiện có và thông báo lỗi. Quá trình đồng bộ không thực hiện thao tác ghi nào sang UniversityAPI.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-24"></a>

### DM · Hình 2.4.6d: Khung nhìn động đồng bộ dữ liệu sang khoa

[![Hình 2.4.6d: Khung nhìn động đồng bộ dữ liệu sang khoa](hinh-kien-truc/dm-24.png)](hinh-kien-truc/dm-24.png)

**Lập luận khi bảo vệ**

Chốt danh sách và tạo nhiệm vụ trong cùng giao dịch. Worker nhận việc ngắn, gọi mạng và lưu kết quả. Khoảng trống giữa phía Khoa ghi xong và phía gửi biết kết quả giải thích nhu cầu chống trùng xuyên hệ thống.

**Chi tiết trên hình và trong thuyết minh gốc**

Biểu đồ minh họa phương án chốt ca đăng ký và tạo tác vụ đồng bộ bền vững trong cùng giao dịch. Khi đóng ca, FacultyClient gọi exportApprovedTopicsAndGroups(shift, topics). FacultyManagementSystem cố định danh sách đã duyệt thành approvedPayload, sinh idempotencyKey và lưu FacultySyncTask trong cùng giao dịch đóng ca. Mã taskId trả về nội bộ chỉ có hiệu lực sau khi giao dịch đóng ca commit, nếu rollback thì không tồn tại tác vụ đã commit nào được gửi đi.

Sau khi giao dịch đóng ca commit, FacultySyncWorker trên AsyncWorkerThread nhận tác vụ nguyên tử và gửi POST HTTPS mang approvedPayload cùng idempotencyKey sang FacultyAPI ngoài mọi giao dịch đang giữ khóa nghiệp vụ.Mọi lời gọi Spring RestClient tới FacultyAPI đều cấu hình connect/read timeout hữu hạn. Nếu API Khoa trả 200 OK, worker đánh dấu hoàn tất (COMPLETED), nếu gặp lỗi tạm thời (lỗi mạng, timeout, 5xx, hoặc 408 Request Timeout / 429 Too Many Requests tôn trọng header Retry-After), worker tăng retryCount và tính nextRetryAt theo chính sách exponential backoff có giới hạn số lần thử, chỉ với các lỗi hợp đồng/dữ liệu không thể tự phục hồi (như 400/404/422 hoặc vượt ngưỡng retry), worker mới chuyển trạng thái FAILED_INTERVENTION_REQUIRED để Quản trị viên kiểm tra và kích hoạt retrySync(taskId).Tại thời điểm sau đó, Quản trị viên có thể kích hoạt retrySync(taskId) qua RegistrationShiftManager để đưa lại tác vụ đủ điều kiện vào hàng đợi xử lý với nguyên approvedPayload và idempotencyKey ban đầu. Khi ứng dụng khởi động lại sau sự cố (khi tiến trình JVM cũ đã dừng hẳn), cơ chế phục hồi khởi động của FacultyManagementSystem đặt lại các bản ghi FacultySyncTask đang dở dang (RUNNING) về trạng thái sẵn sàng để gửi lại với cùng idempotencyKey ban đầu.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-25"></a>

### DM · Hình 2.4.7a: Khung nhìn tĩnh cơ chế ghi nhật ký

[![Hình 2.4.7a: Khung nhìn tĩnh cơ chế ghi nhật ký](hinh-kien-truc/dm-25.png)](hinh-kien-truc/dm-25.png)

**Lập luận khi bảo vệ**

AuditEvent mô tả điều vừa xảy ra, AuditLog là bằng chứng đã lưu, AuditLogFilter giới hạn truy vấn. Che điểm trên bản trả về giữ nguyên bằng chứng gốc. Quyền đọc nhật ký và quyền sửa dữ liệu nghiệp vụ có mục đích riêng.

**Chi tiết trên hình và trong thuyết minh gốc**

AuditLogSystem hiện thực IAuditLogSystem, cung cấp recordImmutableLog(event : AuditEvent) : AuditLog và retrieveAuditLogs(filter : AuditLogFilter) : List&lt;AuditLog&gt;. DTO AuditEvent và thực thể AuditLog lưu đầy đủ ngữ cảnh kiểm toán gồm actorType (USER, SYSTEM, UNAUTHENTICATED), actorId, username, activeRole, action, targetType, targetId, oldValue, newValue, outcome, ipAddress và timestamp. AdminDB chỉ thực hiện thêm mới (INSERT) và truy vấn đọc (SELECT) trên MySQL. Hệ thống không lưu mật khẩu hoặc opaque session token vào nhật ký.

Hệ thống ghi nhận đầy đủ các sự kiện bảo mật và thay đổi dữ liệu trọng yếu, bao gồm đăng nhập thành công/thất bại, đề xuất, sửa, duyệt/từ chối đề tài, duyệt/hủy phân công sinh viên, tải tệp và cảnh báo mã độc, nộp/đánh giá báo cáo, nhập/sửa điểm và phúc khảo, thay đổi trạng thái do job nền, tạo/sửa/hủy ca đăng ký, thu hồi thông báo, cấu hình hệ thống và khóa/mở khóa tài khoản. Nhật ký được lưu giữ tối thiểu 24 tháng. Giao diện IAuditLogSystem không cung cấp thao tác sửa/xóa, quyền CSDL (DB grants) của tài khoản ứng dụng bị giới hạn chỉ gồm INSERT và SELECT trên bảng AuditLog.

Chỉ Quản trị viên có quyền tra cứu nhật ký theo AuditLogFilter ở chế độ chỉ đọc. Các giá trị điểm số nhạy cảm được che phía máy chủ trên bản sao tách khỏi Persistence Context (detached copy / DTO) thông qua thao tác nội bộ -maskScoreForAdmin(logs : List&lt;AuditLog&gt;) : List&lt;AuditLog&gt; trước khi trả kết quả, bảo đảm Hibernate không phát sinh câu lệnh UPDATE làm thay đổi thực thể AuditLog gốc. Giá trị điểm gốc vẫn được bảo toàn nguyên vẹn trong CSDL để phục vụ đối chiếu kiểm toán chính thức, nhưng ứng dụng không cung cấp chức năng truy xuất trực tiếp giá trị điểm gốc từ nhật ký. Các sự kiện an ninh bất thường kích hoạt cảnh báo cho Quản trị viên qua INotificationSystem.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-26"></a>

### DM · Hình 2.4.7b: Khung nhìn động cơ chế ghi nhật ký

[![Hình 2.4.7b: Khung nhìn động cơ chế ghi nhật ký](hinh-kien-truc/dm-26.png)](hinh-kien-truc/dm-26.png)

**Lập luận khi bảo vệ**

Đặt hai tình huống cạnh nhau. Nếu sửa điểm thất bại, bản ghi khẳng định sửa thành công cũng phải hoàn tác. Nếu truy cập bị từ chối, dấu vết từ chối vẫn cần tồn tại. Đó là lý do chọn hai phạm vi giao dịch. Đường đọc thứ ba áp dụng quyền và che trường.

**Chi tiết trên hình và trong thuyết minh gốc**

AuditClient là vai trò đại diện cho các thành phần sử dụng cơ chế ghi nhật ký, bao gồm các lớp điều khiển nghiệp vụ, thành phần bảo mật và dịch vụ xử lý nền. AuditClient gọi recordImmutableLog(event) qua IAuditLogSystem; AuditLogSystem chuyển đổi AuditEvent thành thực thể AuditLog và gọi AdminDB.insertAuditLog() để lưu vào MySQL.

Trong Kịch bản 1, nhật ký được ghi trong cùng giao dịch với dữ liệu nghiệp vụ theo Propagation.REQUIRED. Hệ thống chỉ xác nhận thành công sau khi giao dịch commit, nếu thao tác nghiệp vụ hoặc thao tác ghi nhật ký bắt buộc thất bại, toàn bộ giao dịch phải rollback để không tồn tại thay đổi dữ liệu thiếu dấu vết.

Trong Kịch bản 2, nhật ký được lưu trong một giao dịch độc lập theo Propagation.REQUIRES_NEW để bảo đảm dấu vết vi phạm không bị cuốn trôi khi giao dịch chính bị hủy. Nếu giao dịch ghi nhật ký độc lập gặp lỗi hạ tầng, hệ thống vẫn từ chối yêu cầu không hợp lệ và xử lý sự cố ghi nhật ký theo chính sách vận hành. Với các sự kiện an ninh nghiêm trọng, AuditLogSystem đồng thời gửi cảnh báo tới Quản trị viên qua INotificationSystem.Thao tác REQUIRES_NEW phải được gọi xuyên qua ranh giới Spring proxy (bean tách biệt giữa lớp nghiệp vụ và AuditLogSystem) hoặc sử dụng TransactionTemplate để tránh lỗi self-invocation, mọi cảnh báo an ninh phát sinh tới INotificationSystem trong kịch bản từ chối cũng phải được lưu OutboxEvent trong giao dịch độc lập để không bị rollback cùng giao dịch chính.

Trong Kịch bản 3, AuditClient gọi retrieveAuditLogs(filter) qua IAuditLogSystem. AuditLogSystem truy vấn danh sách bản ghi từ AdminDB.findAuditLogs(filter) ở chế độ chỉ đọc (SELECT) và che các giá trị điểm số nhạy cảm phía máy chủ bằng thao tác nội bộ -maskScoreForAdmin(logs) trước khi trả kết quả về cho Quản trị viên.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-27"></a>

### DM · Hình 2.4.8a: Khung nhìn tĩnh cơ chế phân tán

[![Hình 2.4.8a: Khung nhìn tĩnh cơ chế phân tán](hinh-kien-truc/dm-27.png)](hinh-kien-truc/dm-27.png)

**Lập luận khi bảo vệ**

WebClient là vai trò của nhiều màn hình. Fetch phục vụ yêu cầu có phản hồi, EventSource nhận đẩy một chiều. DTO giới hạn dữ liệu qua mạng và tránh kéo cả đồ thị thực thể sang trình duyệt. Đổi cấu trúc nội bộ vì thế ít ảnh hưởng màn hình.

**Chi tiết trên hình và trong thuyết minh gốc**

Hệ thống áp dụng kiến trúc ứng dụng Web (Thin Client, Fat Server): các tài nguyên HTML5, CSS3 và JavaScript được đóng gói cùng ứng dụng Spring Boot và thực thi trên trình duyệt ở cùng nguồn gốc.

WebClient đại diện cho 21 Form/View trên trình duyệt; FetchAPI và EventSource là các thành phần hạ tầng trình duyệt dùng để gửi yêu cầu đồng bộ (JSON hoặc multipart/form-data) và duy trì kênh nhận thông báo một chiều (SSE) qua HTTPS/TLS 1.3. Ở phía máy chủ, mọi yêu cầu đi qua WebSecurity (SecurityFilterChain và SessionTokenStore theo Mục 2.4.1) trước khi SpringWebMVC định tuyến tới WebApiEndpoint. JacksonSerializer chịu trách nhiệm chuyển đổi giữa chuỗi JSON trên đường truyền và các đối tượng RequestDTO, ResponseDTO tại biên. WebApiEndpoint kiểm tra cấu trúc đầu vào, ủy quyền xử lý nghiệp vụ cho ApplicationManager tương ứng rồi ánh xạ kết quả miền sang ResponseDTO, không tuần tự hóa trực tiếp thực thể JPA của tầng Domain.

Các khía cạnh phân tán liên quan đến tích hợp hệ thống ngoài , phân phối sự kiện bất đồng bộ và thực thi nền đã được đặc tả chi tiết ở các Mục 2.4.4, 2.4.5 và 2.4.6.Mục này tập trung chuẩn hóa mẫu giao tiếp qua biên mạng giữa Client và Server làm cơ sở cho hoạt động áp dụng phân tán trong Tài liệu mô tả kiến trúc phân tán.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-28"></a>

### DM · Hình 2.4.8b: Khung nhìn động cơ chế phân tán

[![Hình 2.4.8b: Khung nhìn động cơ chế phân tán](hinh-kien-truc/dm-28.png)](hinh-kien-truc/dm-28.png)

**Lập luận khi bảo vệ**

Theo riêng đường yêu cầu và đường sự kiện. Một lần ghi có thể được xác nhận trước khi thông báo tới. Sau mất mạng, tải lại trạng thái bền vững giúp khép khoảng trống. Nếu mất phản hồi của lệnh ghi, cần tra kết quả hoặc gửi lại có kiểm soát.

**Chi tiết trên hình và trong thuyết minh gốc**

Trong Kịch bản 1 (yêu cầu đồng bộ Request/Response), WebClient dùng FetchAPI gửi yêu cầu HTTPS/TLS 1.3 kèm cookie phiên và dữ liệu JSON. WebSecurity xác thực phiên và kiểm tra bảo vệ CSRF theo Mục 2.4.1, phiên không hợp lệ bị từ chối bằng mã HTTP 401 ngay tại bộ lọc bảo mật. Khi hợp lệ, SpringWebMVC giải mã chuỗi JSON thành RequestDTO thông qua JacksonSerializer rồi điều phối tới WebApiEndpoint. WebApiEndpoint chuyển lời gọi sang ApplicationManager để thực thi nghiệp vụ dưới cơ chế kiểm tra quyền (chính sách phân quyền trước thao tác) và ranh giới giao dịch (@Transactional). Nếu thành công, WebApiEndpoint ánh xạ kết quả miền sang ResponseDTO, SpringWebMVC dùng JacksonSerializer tuần tự hóa thành JSON và trả về mã 200 OK. Nếu phát sinh lỗi đầu vào, lỗi phân quyền, vi phạm quy tắc miền hoặc lỗi hệ thống (400, 403, 409, 500), SpringWebMVC chuẩn hóa phản hồi lỗi JSON qua handleError(ex) mà không lộ thông tin nội bộ, trường hợp mất kết nối hoặc quá thời gian chờ được xử lý tại phía trình duyệt. Với các thao tác tải tệp đính kèm, trình duyệt gửi multipart/form-data tới WebApiEndpoint để chuyển đổi sang FileData và gọi IFileSecurityAndStorageSystem theo Mục 2.4.1.

Trong Kịch bản 2 (kênh đẩy sự kiện SSE và khôi phục kết nối), sau khi đăng nhập thành công, WebClient mở kết nối qua EventSource tới endpoint sự kiện. WebSecurity kiểm tra phiên hợp lệ, SpringWebMVC định tuyến tới WebApiEndpoint.openEventStream(sessionContext) để tạo và đăng ký SseEmitter theo accountId. Khi có sự kiện mới đã commit, NotificationWorker đẩy thông báo qua SseEmitter đang hoạt động theo Mục 2.4.4. Nếu kết nối mạng gián đoạn trong khi phiên vẫn còn hiệu lực, EventSource tự động kết nối lại và WebClient gọi FetchAPI truy vấn bù danh sách thông báo bền vững từ máy chủ, loại trùng theo định danh thông báo. Khi phiên hết hạn hoặc bị thu hồi, kết nối SSE bị đóng và mọi yêu cầu kết nối lại trả về mã 401.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-29"></a>

### DM · Hình 3.1: Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc

[![Hình 3.1: Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc](hinh-kien-truc/dm-29.png)](hinh-kien-truc/dm-29.png)

Dùng cùng thao tác chấm để đi qua bốn tầng. Màn hình thu điểm, lớp điều phối xác minh phân công, miền biểu diễn phiếu, hạ tầng quản lý ghi và xác nhận. Nếu thay cách truyền dữ liệu, quy tắc đủ phiếu của hội đồng vẫn có cùng ý nghĩa.

**Lập luận khi bảo vệ**

Mỗi tầng gom phần có cùng lý do thay đổi. Đổi bố cục tác động giao diện. Đổi tiêu chí xét duyệt tác động nghiệp vụ. Đổi thư viện kết nối tác động hạ tầng. Chi phí là phải định nghĩa và duy trì hợp đồng giữa các tầng.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-30"></a>

### DM · Hình 3.2: Biểu đồ phụ thuộc giữa các gói (Package Dependencies Diagram)

[![Hình 3.2: Biểu đồ phụ thuộc giữa các gói (Package Dependencies Diagram)](hinh-kien-truc/dm-30.png)](hinh-kien-truc/dm-30.png)

Điểm cần nối với DA là mức chi tiết của biên mạng. Ở mức gói, một phụ thuộc từ giao diện tới hoạt động người dùng có thể tóm tắt nhiều lời gọi. Khi đặt hai đầu lên hai nút, phải làm rõ hợp đồng dữ liệu, xác thực và lỗi truyền.

**Lập luận khi bảo vệ**

Chọn một đường từ gói hoạt động sinh viên đến giao diện tệp. Mũi tên cho biết bên nào cần biết hợp đồng bên kia. Dữ liệu trả ngược về bên gọi vẫn tương thích với phụ thuộc một chiều. Vòng phụ thuộc sẽ làm hai gói khó thay đổi độc lập.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-31"></a>

### DM · Hình 4.1. Khung nhìn tiến trình

[![Hình 4.1. Khung nhìn tiến trình](hinh-kien-truc/dm-31.png)](hinh-kien-truc/dm-31.png)

Hai ngữ cảnh trình duyệt phân biệt nhóm người dùng. Máy ứng dụng tiếp nhận yêu cầu và điều phối việc đến hạn. Dịch vụ dữ liệu giữ trạng thái qua lần dừng ứng dụng. Bộ quét có vòng đời riêng. Sao lưu chạy theo lịch độc lập. Xem RA 3.1.1 để đọc bội số và quan hệ chứa.

**Lập luận khi bảo vệ**

Chuyển từ câu hỏi ai phụ thuộc ai sang ai chạy khi nào. Một tiến trình ứng dụng chứa nhiều luồng và phục vụ nhiều người. Đặt dữ liệu bền vững ra ngoài bộ nhớ luồng cho phép công việc được tiếp tục sau khi luồng kết thúc.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="dm-32"></a>

### DM · Hình 5.1. Khung nhìn triển khai

[![Hình 5.1. Khung nhìn triển khai](hinh-kien-truc/dm-32.png)](hinh-kien-truc/dm-32.png)

Trình duyệt thường và trình duyệt quản trị đi vào máy ứng dụng. Từ đây tách đường tới dữ liệu, tệp, bộ quét và các đối tác. Kho tệp và kho sao lưu là tài nguyên lưu trữ. Việc vẽ một nút lưu trữ không đòi hỏi phải có thêm một tiến trình nghiệp vụ riêng trên đó.

**Lập luận khi bảo vệ**

Đặt từng tiến trình lên nút chứa nó rồi đánh dấu đường vượt mạng. Mỗi đường như vậy có chi phí trễ và khả năng mất phản hồi. Hai thành phần cùng tầng logic vẫn có thể ở các nút khác nhau. Dùng hình phân tán 2.1 để giải thích miền sự cố.

[Danh sách hình DM](#dm) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra"></a>

## 6. Tiến trình, luồng và vòng đời

**RA** · Tài liệu mô tả kiến trúc thực thi. Phần “Chi tiết trên hình và trong thuyết minh gốc” trích và biên tập thuyết minh hoặc bảng liên quan của nhóm. Phần “Lập luận khi bảo vệ” giải thích quyết định và tình huống cần xét.

Mười chín hình đầu là các lát cắt của cùng kiến trúc. ClientBrowserProcess và AdminBrowserProcess biểu diễn hai ngữ cảnh sử dụng. ApplicationServerProcess chứa ba nhóm luồng. MySQLServerProcess, ClamAVProcess và BackupProcess có vòng đời riêng. Một thành phần vắng mặt trong lát cắt có thể vẫn tồn tại trong toàn hệ thống.

- [Hình 2.1. Mô hình tiến trình - đăng nhập](#ra-1)
- [Hình 2.2. Mô hình tiến trình - Tra cứu đề tài](#ra-2)
- [Hình 2.3. Mô hình tiến trình - Quản lý hồ sơ cá nhân](#ra-3)
- [Hình 2.4. Mô hình tiến trình - Đăng ký đề tài](#ra-4)
- [Hình 2.5. Mô hình tiến trình - Nộp báo cáo](#ra-5)
- [Hình 2.6. Mô hình tiến trình - Khiếu nại điểm](#ra-6)
- [Hình 2.7. Mô hình tiến trình - Đề xuất đề tài nghiên cứu](#ra-7)
- [Hình 2.8. Mô hình tiến trình - Phê duyệt sinh viên](#ra-8)
- [Hình 2.9. Mô hình tiến trình - Theo dõi báo cáo](#ra-9)
- [Hình 2.10. Mô hình tiến trình - Phê duyệt đề tài](#ra-10)
- [Hình 2.11. Mô hình tiến trình - Đánh giá đề tài](#ra-11)
- [Hình 2.12. Mô hình tiến trình - Phúc khảo](#ra-12)
- [Hình 2.13. Mô hình tiến trình - Lên lịch trình các đợt NCKH](#ra-13)
- [Hình 2.14. Mô hình tiến trình - Phân công hội đồng](#ra-14)
- [Hình 2.15. Mô hình tiến trình - Quản lý ca đăng ký](#ra-15)
- [Hình 2.16. Mô hình tiến trình - Đặt lịch hẹn](#ra-16)
- [Hình 2.17. Mô hình tiến trình - Quản lý đề tài hướng dẫn](#ra-17)
- [Hình 2.18. Mô hình tiến trình - Quản lý lịch hẹn](#ra-18)
- [Hình 2.19. Mô hình tiến trình - Quản lý người dùng](#ra-19)
- [Hình 3.1.1: Tổng quan tiến trình và luồng](#ra-20)
- [Hình 3.1.2: Phân bổ các phần tử thiết kế tiêu biểu](#ra-21)
- [Hình 3.3.2. Trình tự khởi tạo kiến trúc](#ra-22)
- [Hình 3.3.3: Biểu đồ vòng đời ngữ cảnh web và xử lý request](#ra-23)
- [Hình 3.3.4. Vòng đời công việc nền](#ra-24)
- [Hình 3.3.6. Vòng đời tác vụ sao lưu](#ra-25)

<a id="ra-1"></a>

### RA · Hình 2.1. Mô hình tiến trình - đăng nhập

[![Hình 2.1. Mô hình tiến trình - đăng nhập](hinh-kien-truc/ra-1.png)](hinh-kien-truc/ra-1.png)

**Lập luận khi bảo vệ**

Điểm kết thúc của yêu cầu là quyết định cấp phiên. Kiểm tra mật khẩu cần kết quả ngay. Cảnh báo bảo mật có thể chuyển cho worker. Nếu chờ máy chủ thư trước khi trả lời, một sự cố thư sẽ kéo dài cả đăng nhập.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển SignInForm phục vụ người dùng của hệ thống. Đối với Quản trị viên, SignInForm được thực thi trong AdminBrowserProcess với cơ chế xác thực tương tự. Có thể có nhiều thể hiện của các ngữ cảnh trình duyệt tương ứng.

Tiến trình ApplicationServerProcess: Chứa AuthenticationManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Điều phối xác thực qua AuthenticationProvider (Spring Security + UserDetailsService + BCrypt) truy vấn trực tiếp các tài khoản đã khởi tạo sẵn trên UserDB, kiểm tra trạng thái khóa tạm thời, cập nhật bộ đếm thất bại qua UserDB, cấp opaque token và ghi audit. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng AsyncWorkerThread: Khi có cảnh báo bảo mật, xử lý thông báo bền vững sau commit. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

Thành phần hỗ trợ: Xác thực đăng nhập được thực hiện hoàn toàn nội bộ trên UserDB (MySQLServerProcess) thông qua AuthenticationProvider và SessionTokenStore

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-2"></a>

### RA · Hình 2.2. Mô hình tiến trình - Tra cứu đề tài

[![Hình 2.2. Mô hình tiến trình - Tra cứu đề tài](hinh-kien-truc/ra-2.png)](hinh-kien-truc/ra-2.png)

**Lập luận khi bảo vệ**

Theo đường đọc từ bộ lọc đến danh sách. Nhiều lượt tìm kiếm dùng chung dịch vụ dữ liệu. Giữ luồng trong lúc người dùng đọc kết quả sẽ lãng phí tài nguyên. Chỉ tiêu hiển thị là ảnh chụp lúc đọc, cần kiểm tra lại lúc ghi đơn.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển TopicSearchForm dành cho người dùng. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa TopicCatalogManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Tiếp nhận từ khóa, bộ lọc và yêu cầu xem chi tiết, truy xuất đề tài/đợt NCKH qua JPA/Persistence. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-3"></a>

### RA · Hình 2.3. Mô hình tiến trình - Quản lý hồ sơ cá nhân

[![Hình 2.3. Mô hình tiến trình - Quản lý hồ sơ cá nhân](hinh-kien-truc/ra-3.png)](hinh-kien-truc/ra-3.png)

**Lập luận khi bảo vệ**

Phân biệt mở hồ sơ, đồng bộ học vụ và thay CV. Chỉ thao tác cần dữ liệu chính thức mới phụ thuộc Nhà trường. Nhánh CV cần kiểm tra tệp. Tách ba đường giúp giải thích vì sao lỗi nguồn học vụ có thể ảnh hưởng riêng thao tác đồng bộ.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển StudentProfileForm dành cho sinh viên. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa StudentProfileManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Đọc và cập nhật hồ sơ, kiểm tra dữ liệu, đồng bộ thông tin học vụ chính thức, xử lý CV tối đa 5 MB nếu người dùng tải lên. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Thành phần hỗ trợ: UniversityDBSystem truy xuất học vụ qua IUniversityDBSystem. FileSecurityAndStorageSystem gọi ClamAVProcess để quét tệp đồng bộ, scanner có một dịch vụ cơ sở.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-4"></a>

### RA · Hình 2.4. Mô hình tiến trình - Đăng ký đề tài

[![Hình 2.4. Mô hình tiến trình - Đăng ký đề tài](hinh-kien-truc/ra-4.png)](hinh-kien-truc/ra-4.png)

**Lập luận khi bảo vệ**

Hai lần bấm có thể tạo hai yêu cầu HTTP độc lập. Máy chủ cần gắn lần gửi lại với cùng ý định và kiểm tra điều kiện đăng ký trong giao dịch. Một đơn đang chờ và một suất đã duyệt là hai sự kiện khác nhau.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển TopicRegistrationForm dành cho sinh viên. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa TopicRegistrationManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Kiểm tra ca đăng ký, hồ sơ, chỉ tiêu và điều kiện tham gia, chống gửi trùng, tạo đơn chờ phê duyệt và ghi audit trong cùng một giao dịch. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng AsyncWorkerThread: Phân phối thông báo cho giảng viên từ OutboxEvent đã commit. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-5"></a>

### RA · Hình 2.5. Mô hình tiến trình - Nộp báo cáo

[![Hình 2.5. Mô hình tiến trình - Nộp báo cáo](hinh-kien-truc/ra-5.png)](hinh-kien-truc/ra-5.png)

**Lập luận khi bảo vệ**

Dừng lại ở chỗ chuyển tệp sang bộ quét. Phán quyết an toàn quyết định tệp có được gắn vào báo cáo. Thông báo cho giảng viên có thể đến sau. Nếu bộ quét quá hạn, hệ thống thiếu căn cứ để công nhận tệp sạch.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển ReportSubmissionForm dành cho sinh viên. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa ReportTrackingManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Kiểm tra hạn nộp theo đồng hồ máy chủ, xử lý báo cáo đúng hạn hoặc trễ hạn, lưu ProgressReport, liên kết tệp an toàn và ghi audit trong cùng một giao dịch. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng AsyncWorkerThread: Phân phối thông báo nộp báo cáo cho giảng viên từ OutboxEvent sau commit. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

Thành phần hỗ trợ: FileSecurityAndStorageSystem kiểm tra định dạng/dung lượng tối đa 50 MB, gọi ClamAVProcess đồng bộ rồi lưu tệp an toàn. ClamAV là một dịch vụ cơ sở.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-6"></a>

### RA · Hình 2.6. Mô hình tiến trình - Khiếu nại điểm

[![Hình 2.6. Mô hình tiến trình - Khiếu nại điểm](hinh-kien-truc/ra-6.png)](hinh-kien-truc/ra-6.png)

**Lập luận khi bảo vệ**

Khi tiếp nhận đơn, cần biết tư cách, thời hạn và kết quả bị khiếu nại. Lưu đơn cho phép trả biên nhận ngay, còn hội đồng xử lý sau trong yêu cầu khác. Giữ kết nối mở suốt thời gian chờ xét sẽ buộc vòng đời HTTP phụ thuộc con người.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển GradeAppealSubmissionForm dành cho sinh viên. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa GradeAppealManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Kiểm tra quyền và thời hạn 7 ngày làm việc, ghi GradeAppeal, cập nhật trạng thái liên quan, ghi audit và tạo thông báo. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng AsyncWorkerThread: Gửi thông báo tiếp nhận khiếu nại tới các bên liên quan sau commit. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

Thành phần hỗ trợ: Nếu có minh chứng, FileSecurityAndStorageSystem gọi ClamAVProcess đồng bộ trước khi phát hành tệp. Có một dịch vụ clamd cơ sở.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-7"></a>

### RA · Hình 2.7. Mô hình tiến trình - Đề xuất đề tài nghiên cứu

[![Hình 2.7. Mô hình tiến trình - Đề xuất đề tài nghiên cứu](hinh-kien-truc/ra-7.png)](hinh-kien-truc/ra-7.png)

**Lập luận khi bảo vệ**

Đề xuất tạo một đối tượng có chủ sở hữu và trạng thái chờ. Bản thuyết minh đi qua cơ chế tệp. Quyết định duyệt đến từ tác nhân khác trong lượt xử lý sau. Tách hai lượt giữ được dấu vết ai đề xuất và ai quyết định.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển TopicProposalForm dành cho giảng viên hướng dẫn. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa TopicCatalogManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Kiểm tra cổng đề xuất, dữ liệu và giới hạn 1–5 sinh viên, lưu ResearchTopic ở trạng thái chờ phê duyệt và ghi audit. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng AsyncWorkerThread: Gửi thông báo đề tài cần thẩm định sau commit. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

Thành phần hỗ trợ: FileSecurityAndStorageSystem kiểm tra và quét tài liệu hướng dẫn đính kèm thông qua ClamAVProcess nếu có, một dịch vụ clamd cơ sở.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-8"></a>

### RA · Hình 2.8. Mô hình tiến trình - Phê duyệt sinh viên

[![Hình 2.8. Mô hình tiến trình - Phê duyệt sinh viên](hinh-kien-truc/ra-8.png)](hinh-kien-truc/ra-8.png)

**Lập luận khi bảo vệ**

Hai luồng có thể duyệt hai đơn khác nhau cùng tranh suất cuối. Khóa riêng từng đơn vẫn cho cả hai đọc cùng số chỗ. Phải tuần tự hóa tại tài nguyên chung và đọc lại chỉ tiêu trước khi xác nhận. Xem thêm hình giao dịch 2.4.3c.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển ApplicantApprovalForm dành cho giảng viên hướng dẫn. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa TopicRegistrationManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Xét duyệt hoặc từ chối đơn, khóa dòng điều phối theo thứ tự cố định, kiểm tra lại chỉ tiêu, dùng StudentPeriodMembership với ràng buộc duy nhất theo cặp sinh viên và đợt, cập nhật các đơn liên quan và ghi audit trong cùng một giao dịch.

Luồng AsyncWorkerThread: Phân phối thông báo kết quả xét duyệt, kể cả các đơn bị từ chối/hủy theo quy tắc nghiệp vụ, sau commit. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-9"></a>

### RA · Hình 2.9. Mô hình tiến trình - Theo dõi báo cáo

[![Hình 2.9. Mô hình tiến trình - Theo dõi báo cáo](hinh-kien-truc/ra-9.png)](hinh-kien-truc/ra-9.png)

**Lập luận khi bảo vệ**

Phân biệt truy vấn danh sách, lấy nội dung tệp và ghi nhận xét. Danh sách chỉ cần siêu dữ liệu. Khi tải phải đối chiếu cả người hướng dẫn lẫn liên kết tệp với báo cáo. Việc đã xem được danh sách trước đó chưa đủ để cấp quyền cho yêu cầu mới.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển ReportTrackingForm dành cho giảng viên hướng dẫn. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa ReportTrackingManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Truy xuất báo cáo, kiểm tra quyền tải tệp, lưu nhận xét và điểm quá trình, ghi audit khi cập nhật điểm. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng AsyncWorkerThread: Gửi thông báo nhắc nộp hoặc kết quả điểm quá trình khi nghiệp vụ phát sinh, sau commit. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-10"></a>

### RA · Hình 2.10. Mô hình tiến trình - Phê duyệt đề tài

[![Hình 2.10. Mô hình tiến trình - Phê duyệt đề tài](hinh-kien-truc/ra-10.png)](hinh-kien-truc/ra-10.png)

**Lập luận khi bảo vệ**

Kiểm tra tư cách người duyệt và trạng thái chờ ngay lúc ra quyết định. Một tab cũ có thể còn hiện nút duyệt sau khi người khác xử lý. Kết quả và dấu vết thay đổi cần nhất quán trước khi báo cho người đề xuất.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển TopicApprovalForm dành cho thành viên hội đồng. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa CouncilEvaluationManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Kiểm tra quyền và trạng thái đề tài, phê duyệt/từ chối, bảo vệ các trường cốt lõi khi đã phê duyệt, ghi audit. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng AsyncWorkerThread: Gửi thông báo kết quả thẩm định tới giảng viên sau commit. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-11"></a>

### RA · Hình 2.11. Mô hình tiến trình - Đánh giá đề tài

[![Hình 2.11. Mô hình tiến trình - Đánh giá đề tài](hinh-kien-truc/ra-11.png)](hinh-kien-truc/ra-11.png)

**Lập luận khi bảo vệ**

Mỗi thành viên có phiếu riêng. Hai cửa sổ của cùng thành viên lại có thể sửa cùng phiếu. Phiên bản giải quyết trường hợp thứ hai. Khi tổng hợp phải xét đủ phân công của đúng vòng để tránh công bố điểm từ tập phiếu thiếu.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển DefenseEvaluationForm dành cho thành viên hội đồng. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa CouncilEvaluationManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Kiểm tra phân công, lưu đầu điểm độc lập của từng thành viên, dùng cơ chế khóa điều phối và kiểm tra phiên bản, đọc lại danh sách đầu điểm hiện hành dưới khóa điều phối (tránh snapshot cũ) và chỉ tổng hợp khi đủ 100% thành viên phân công đã chấm, ghi audit. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng AsyncWorkerThread: Xử lý thông báo hoặc công việc nền nếu nghiệp vụ phát sinh, không thực hiện thay giao dịch nhập điểm. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-12"></a>

### RA · Hình 2.12. Mô hình tiến trình - Phúc khảo

[![Hình 2.12. Mô hình tiến trình - Phúc khảo](hinh-kien-truc/ra-12.png)](hinh-kien-truc/ra-12.png)

**Lập luận khi bảo vệ**

Theo mã đơn từ khâu xét đến tập phiếu phúc khảo. Cùng một đề tài có thể xuất hiện ở vòng gốc và vòng xét lại. Lọc riêng theo đề tài sẽ trộn hai tập. Lưu kết quả theo phạm vi giúp giải trình vì sao điểm đổi hoặc được giữ.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển AppealResolutionForm dành cho thành viên hội đồng phúc khảo. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa GradeAppealManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Kiểm tra quyền, điểm mới và giải trình, lưu kết quả phúc khảo, bảo toàn lịch sử điểm và cập nhật trạng thái đơn, ghi audit trong transaction. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng AsyncWorkerThread: Phân phối thông báo kết quả phúc khảo tới sinh viên sau commit. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-13"></a>

### RA · Hình 2.13. Mô hình tiến trình - Lên lịch trình các đợt NCKH

[![Hình 2.13. Mô hình tiến trình - Lên lịch trình các đợt NCKH](hinh-kien-truc/ra-13.png)](hinh-kien-truc/ra-13.png)

**Lập luận khi bảo vệ**

Người điều phối công bố các mốc trong một yêu cầu ngắn. Bộ lập lịch tiếp tục thực hiện khi đến hạn dù người đó đã đóng trình duyệt. Nếu đổi mốc, công việc cũ phải được đối chiếu với lịch hiện hành trước khi tác động.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển PeriodScheduleForm dành cho trưởng khoa. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa ScheduleAndCouncilManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Kiểm tra thứ tự các mốc, lưu ResearchPeriod và đăng ký ScheduledJob tương ứng, tạo thông báo công bố lịch. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng TaskSchedulerThread: Kiểm tra ScheduledJob đến hạn, kích hoạt worker và phối hợp chạy bù. Nhóm luồng có giới hạn, dùng chung trong ứng dụng.

Luồng AsyncWorkerThread: Thực thi job đến hạn qua dịch vụ nghiệp vụ dùng chung, cập nhật trạng thái cổng và phân phối thông báo sau commit. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-14"></a>

### RA · Hình 2.14. Mô hình tiến trình - Phân công hội đồng

[![Hình 2.14. Mô hình tiến trình - Phân công hội đồng](hinh-kien-truc/ra-14.png)](hinh-kien-truc/ra-14.png)

**Lập luận khi bảo vệ**

Phân công tạo căn cứ cấp quyền chấm theo đề tài và vòng. Vai trò hội đồng là điều kiện rộng hơn. Nếu chỉ kiểm tra vai trò, một thành viên có thể thấy phiếu ngoài phạm vi được giao. Thông báo mời tham gia chỉ truyền kết quả phân công.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển CouncilAssignmentForm dành cho trưởng khoa. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa ScheduleAndCouncilManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Kiểm tra xung đột lợi ích (giảng viên hướng dẫn và thành viên hội đồng cũ), lưu CouncilAssignment và các thông tin phân công, dùng Account/Role thay lớp tài khoản cũ. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng AsyncWorkerThread: Gửi thông báo phân công cho thành viên liên quan sau commit. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-15"></a>

### RA · Hình 2.15. Mô hình tiến trình - Quản lý ca đăng ký

[![Hình 2.15. Mô hình tiến trình - Quản lý ca đăng ký](hinh-kien-truc/ra-15.png)](hinh-kien-truc/ra-15.png)

**Lập luận khi bảo vệ**

Vẽ hai thời điểm mở và đóng ca trên trục thời gian. Lúc đóng, chốt dữ liệu nội bộ rồi giao việc đồng bộ cho worker. Nếu Khoa chậm, trạng thái đóng vẫn có ý nghĩa độc lập với tình trạng chuyển dữ liệu.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình AdminBrowserProcess: Điều khiển RegistrationShiftManagementForm dành cho quản trị viên. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa RegistrationShiftManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Kiểm tra lịch đã công bố, tạo/hủy RegistrationShift, đăng ký hoặc hủy ScheduledJob, ghi audit và tạo thông báo. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng TaskSchedulerThread: Kiểm tra job đến hạn và kích hoạt worker, phục hồi job bị bỏ lỡ. Nhóm luồng có giới hạn, dùng chung trong ứng dụng.

Luồng AsyncWorkerThread: Đóng ca theo lịch, chốt danh sách, lưu FacultySyncTask theo ranh giới giao dịch đã xác định, gửi dữ liệu đã chốt và thông báo sau commit, retry nếu lỗi. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

Thành phần hỗ trợ: FacultyManagementSystem giao tiếp API Khoa qua IFacultyManagementSystem, sử dụng payload đã chốt và idempotencyKey.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-16"></a>

### RA · Hình 2.16. Mô hình tiến trình - Đặt lịch hẹn

[![Hình 2.16. Mô hình tiến trình - Đặt lịch hẹn](hinh-kien-truc/ra-16.png)](hinh-kien-truc/ra-16.png)

**Lập luận khi bảo vệ**

Khung rảnh là thông tin tham khảo. Hai sinh viên có thể cùng xem một khung trước khi ai gửi yêu cầu. Kiểm tra quan hệ hướng dẫn và khoảng giờ khi đặt, sau đó kiểm tra lại khi xác nhận. Yêu cầu chờ có vòng đời riêng.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển AppointmentBookingForm dành cho sinh viên. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa AppointmentCoordinator và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Kiểm tra thông tin và quyền đặt lịch, tạo Appointment ở trạng thái chờ phản hồi. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng AsyncWorkerThread: Gửi thông báo yêu cầu hẹn mới tới giảng viên từ OutboxEvent sau commit. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-17"></a>

### RA · Hình 2.17. Mô hình tiến trình - Quản lý đề tài hướng dẫn

[![Hình 2.17. Mô hình tiến trình - Quản lý đề tài hướng dẫn](hinh-kien-truc/ra-17.png)](hinh-kien-truc/ra-17.png)

**Lập luận khi bảo vệ**

Giảng viên xem và cập nhật đề tài mình hướng dẫn qua nhiều lượt HTTP. Cần đọc lại quyền sở hữu và trạng thái khóa trường cốt lõi khi lưu. Nếu đề tài vừa được duyệt, màn hình sửa mở từ trước có thể chứa quyền đã hết hiệu lực.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển TopicSupervisionForm dành cho giảng viên hướng dẫn. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa TopicCatalogManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Kiểm tra quyền sở hữu và trạng thái đề tài, bảo vệ các trường cốt lõi khi đã duyệt, cập nhật thông tin phụ trợ và tài liệu hướng dẫn, ghi audit. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Thành phần hỗ trợ: FileSecurityAndStorageSystem gọi ClamAVProcess đồng bộ nếu tải tài liệu (tối đa 50 MB), một dịch vụ clamd cơ sở.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-18"></a>

### RA · Hình 2.18. Mô hình tiến trình - Quản lý lịch hẹn

[![Hình 2.18. Mô hình tiến trình - Quản lý lịch hẹn](hinh-kien-truc/ra-18.png)](hinh-kien-truc/ra-18.png)

**Lập luận khi bảo vệ**

Đặt cạnh nhau luồng phản hồi ngay và luồng nhắc sau. Hủy hẹn có thể diễn ra khi worker đã nhận việc. Đối chiếu trạng thái cùng phiên bản lịch sát lúc xử lý giúp loại việc cũ. Một thông báo đã chuyển ra ngoài có thể cần thông báo đính chính.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình ClientBrowserProcess: Điều khiển AppointmentManagementForm dành cho giảng viên hướng dẫn. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa AppointmentCoordinator và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Xác nhận hoặc từ chối Appointment, đăng ký/hủy tác vụ nhắc lịch phù hợp khi trạng thái thay đổi, tạo thông báo. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng TaskSchedulerThread: Kiểm tra job nhắc hẹn đến hạn và kích hoạt worker. Nhóm luồng có giới hạn, dùng chung trong ứng dụng.

Luồng AsyncWorkerThread: Gửi phản hồi lịch hẹn, khi job nhắc đến hạn, kiểm tra trạng thái hiện tại và phân phối nhắc lịch cho sinh viên/giảng viên. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-19"></a>

### RA · Hình 2.19. Mô hình tiến trình - Quản lý người dùng

[![Hình 2.19. Mô hình tiến trình - Quản lý người dùng](hinh-kien-truc/ra-19.png)](hinh-kien-truc/ra-19.png)

**Lập luận khi bảo vệ**

Theo tác động từ thay đổi tài khoản đến phiên đang mở ở trình duyệt khác. Khóa tài khoản phải ảnh hưởng lần kiểm tra quyền tiếp theo. Chỉ ẩn nút ở màn hình quản trị sẽ bỏ sót phiên cũ. Nhật ký cần phân biệt người thao tác và tài khoản đích.

**Chi tiết trên hình và trong thuyết minh gốc**

Tiến trình AdminBrowserProcess: Điều khiển UserAccountManagementForm dành cho quản trị viên. Có thể có nhiều thể hiện tương ứng với các ngữ cảnh trình duyệt đang sử dụng hệ thống.

Tiến trình ApplicationServerProcess: Chứa UserAccountManager và các thành phần nghiệp vụ/Persistence dùng chung. Có một thể hiện trong cấu hình cơ sở, không khởi tạo tiến trình mới theo yêu cầu.

Luồng HttpRequestThread: Kiểm tra quyền, cập nhật Account, Role, AccountRole hoặc trạng thái khóa/mở khóa, thu hồi toàn bộ phiên qua SessionTokenStore và đóng kết nối SSE đang mở ngay sau khi commit cập nhật tài khoản/vai trò , ghi audit và bảo toàn lịch sử nghiệp vụ. Có nhiều thể hiện trong HTTP pool, được tái sử dụng.

Luồng AsyncWorkerThread: Gửi thông báo thay đổi quyền hoặc trạng thái tài khoản sau commit. Có thể có nhiều worker thuộc cùng pool, không tạo tiến trình riêng.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-20"></a>

### RA · Hình 3.1.1: Tổng quan tiến trình và luồng

[![Hình 3.1.1: Tổng quan tiến trình và luồng](hinh-kien-truc/ra-20.png)](hinh-kien-truc/ra-20.png)

Đếm sáu vai trò tiến trình trong phạm vi quản lý gồm hai ngữ cảnh trình duyệt, ứng dụng, cơ sở dữ liệu, bộ quét và sao lưu. Các dịch vụ đối tác được mô tả tại biên tích hợp. Trong máy ứng dụng, yêu cầu HTTP do người dùng kích hoạt, bộ lập lịch do đồng hồ kích hoạt, worker do việc sẵn sàng kích hoạt. Một job có thể tồn tại qua nhiều lần chạy, còn một luồng có thể xử lý lần lượt nhiều job.

**Lập luận khi bảo vệ**

Đọc từ khung chứa lớn đến các luồng bên trong. Nhiều ngữ cảnh trình duyệt chia sẻ dịch vụ máy chủ. Luồng yêu cầu, lập lịch và xử lý nền khác nhau ở tác nhân kích hoạt. Bội số thể hiện số thể hiện theo cấu hình mô hình, không suy ra số lõi CPU hay thông lượng.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-21"></a>

### RA · Hình 3.1.2: Phân bổ các phần tử thiết kế tiêu biểu

[![Hình 3.1.2: Phân bổ các phần tử thiết kế tiêu biểu](hinh-kien-truc/ra-21.png)](hinh-kien-truc/ra-21.png)

**Lập luận khi bảo vệ**

Chọn một lớp điều phối rồi tìm ngữ cảnh gọi nó. Cùng dịch vụ có thể phục vụ nhiều lượt yêu cầu nên dữ liệu người gọi phải theo từng lượt. Đặt người dùng hiện tại trong trạng thái dùng chung sẽ khiến hai yêu cầu ảnh hưởng lẫn nhau.

**Chi tiết trên hình và trong thuyết minh gốc**

| Phần tử thiết kế | Tiến trình / luồng |
| --- | --- |
| SignInForm | ClientBrowserProcess hoặc AdminBrowserProcess (các instance riêng theo ngữ cảnh). |
| TopicSearchForm, StudentProfileForm, TopicRegistrationForm, ReportSubmissionForm, ReportTrackingForm, AppointmentBookingForm, AppointmentManagementForm, TopicProposalForm, ApplicantApprovalForm, TopicSupervisionForm, TopicApprovalForm, DefenseEvaluationForm, GradeAppealSubmissionForm, AppealResolutionForm, PeriodScheduleForm, CouncilAssignmentForm, PeriodReportStatisticalView | ClientBrowserProcess |
| UserAccountManagementForm, RegistrationShiftManagementForm, SystemConfigAndErrorForm | AdminBrowserProcess |
| AuthenticationManager, TopicCatalogManager, StudentProfileManager, TopicRegistrationManager, ReportTrackingManager, AppointmentCoordinator, CouncilEvaluationManager, GradeAppealManager, ScheduleAndCouncilManager, UserAccountManager, RegistrationShiftManager | ApplicationServerProcess; HttpRequestThread |
| UniversityDBSystem | ApplicationServerProcess; HttpRequestThread |
| FileSecurityAndStorageSystem | ApplicationServerProcess; HttpRequestThread, đối soát tệp nền khi cần |
| NotificationSystem, FacultyManagementSystem, AuditLogSystem | ApplicationServerProcess; HttpRequestThread, AsyncWorkerThread |
| BackgroundJobSchedulerSystem | ApplicationServerProcess; HttpRequestThread, TaskSchedulerThread, AsyncWorkerThread |
| Role, AccountRole, StudentProfile, CouncilAssignment, EvaluationRecord | ApplicationServerProcess; HttpRequestThread |
| Account, ResearchPeriod, RegistrationShift, ResearchTopic, TopicRegistration, ProgressReport, Appointment, Notification, NotificationRecipient, AuditLog | ApplicationServerProcess; HttpRequestThread, AsyncWorkerThread |
| StudentPeriodMembership, GradeAppeal, AttachmentMetadata | ApplicationServerProcess; HttpRequestThread; AsyncWorkerThread khi nghiệp vụ/đối soát cần |
| SystemConfig, SystemErrorReport | ApplicationServerProcess; HttpRequestThread/TaskSchedulerThread/AsyncWorkerThread theo trách nhiệm |

| Phần tử kỹ thuật | Tiến trình / luồng |
| --- | --- |
| DBManager, UserDB, ResearchTopicDB, EvaluationDB, InteractionDB, AdminDB, AttachmentDB | ApplicationServerProcess; HttpRequestThread/TaskSchedulerThread/AsyncWorkerThread theo nghiệp vụ, mỗi transaction có Persistence Context phù hợp. |
| OutboxEvent, FacultySyncTask | ApplicationServerProcess; HttpRequestThread/AsyncWorkerThread. Bản ghi bền vững trên MySQL. |
| ScheduledJob | ApplicationServerProcess; HttpRequestThread/TaskSchedulerThread/AsyncWorkerThread Bản ghi bền vững tại MySQL. |
| SecurityFilterChain, AuthenticationProvider, UserDetailsService, Method Security, SecurityContextHolder | ApplicationServerProcess; HttpRequestThread, ngữ cảnh request. |
| SessionTokenStore | ApplicationServerProcess, cơ chế quản lý phiên dùng chung. |
| Spring TaskScheduler | ApplicationServerProcess; TaskSchedulerThread |
| ScheduledJobHandler, NotificationWorker, FacultySyncWorker | ApplicationServerProcess; AsyncWorkerThread |
| Transaction Management, JPA Repository, EntityManager, Hibernate, DataSource (HikariCP), JDBC (MySQL Connector/J) | ApplicationServerProcess, các nhóm luồng truy cập Persistence, không chia sẻ EntityManager đang hoạt động. |
| SSE Publisher, thành phần gửi thư, Spring RestClient | ApplicationServerProcess; SSE quản lý kết nối bất đồng bộ; Email ở AsyncWorkerThread; RestClient ở HttpRequestThread/AsyncWorkerThread |
| MySQL InnoDB, clamd, công cụ sao lưu | MySQLServerProcess, ClamAVProcess, BackupProcess tương ứng. |

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-22"></a>

### RA · Hình 3.3.2. Trình tự khởi tạo kiến trúc

[![Hình 3.3.2. Trình tự khởi tạo kiến trúc](hinh-kien-truc/ra-22.png)](hinh-kien-truc/ra-22.png)

**Lập luận khi bảo vệ**

Đọc thứ tự theo điều kiện sẵn sàng. Tiến trình đã khởi động vẫn cần kết nối dữ liệu và hạ tầng xử lý trước khi nhận việc. Khi khởi động lại, cần nhận diện việc tồn đọng để khoảng thời gian máy dừng không làm mất mốc nghiệp vụ.

**Chi tiết trên hình và trong thuyết minh gốc**

Khi khởi động môi trường thực thi, runtime khởi tạo MySQLServerProcess và ClamAVProcess, kiểm tra trạng thái sẵn sàng, sau đó khởi chạy ApplicationServerProcess theo phương án cơ sở. Spring Boot khởi tạo các thành phần dùng chung, Persistence và các pool. Các thread có thể được tạo sớm hoặc khi cần, sơ đồ minh họa lần tạo đầu tiên của từng loại. Scheduler kiểm tra công việc đến hạn và công việc bị gián đoạn trước khi đưa chúng vào chu trình xử lý nền. Ứng dụng công bố sẵn sàng sau khi hoàn tất khởi tạo các thành phần bắt buộc, không cần đợi mọi job chạy bù hoàn tất.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-23"></a>

### RA · Hình 3.3.3: Biểu đồ vòng đời ngữ cảnh web và xử lý request

[![Hình 3.3.3: Biểu đồ vòng đời ngữ cảnh web và xử lý request](hinh-kien-truc/ra-23.png)](hinh-kien-truc/ra-23.png)

**Lập luận khi bảo vệ**

Phân biệt tuổi thọ trang, phiên và lượt xử lý. Một trang gửi nhiều yêu cầu, một luồng được tái sử dụng, một phiên có thể hết hạn khi trang còn mở. Vì thế lần gọi tiếp theo phải xác minh lại ngữ cảnh.

**Chi tiết trên hình và trong thuyết minh gốc**

Khi người dùng mở ứng dụng Web, ngữ cảnh ClientBrowserProcess hoặc AdminBrowserProcess được thiết lập. Request được giao cho một HttpRequestThread đang rảnh hoặc luồng được pool tạo thêm. Luồng thực hiện cơ chế bảo mật và nghiệp vụ, ghi dữ liệu và công việc bền vững khi cần, sau đó trả kết quả. Các thay đổi chỉ được xác nhận thành công sau commit, luồng được trả lại pool và SecurityContext được dọn dẹp. Phiên có thể bị thu hồi mà ngữ cảnh Web vẫn tồn tại. Kết thúc ngữ cảnh Web không làm dừng ApplicationServerProcess.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-24"></a>

### RA · Hình 3.3.4. Vòng đời công việc nền

[![Hình 3.3.4. Vòng đời công việc nền](hinh-kien-truc/ra-24.png)](hinh-kien-truc/ra-24.png)

**Lập luận khi bảo vệ**

Chỉ ra khoảng nguy hiểm giữa nhận việc và ghi kết quả. Nếu tiến trình dừng tại đây, bản ghi đang xử lý cần đường phục hồi. Nhận nguyên tử hạn chế hai worker cùng lấy việc. Xử lý lặp an toàn giải quyết lần chạy lại sau kết quả chưa rõ.

**Chi tiết trên hình và trong thuyết minh gốc**

Công việc bất đồng bộ được lưu bền vững dưới dạng OutboxEvent, FacultySyncTask hoặc ScheduledJob. TaskSchedulerThread kiểm tra ScheduledJob đến hạn và kích hoạt worker, worker cũng kiểm tra các bản ghi thông báo và đồng bộ đã commit. Khi nhận công việc, AsyncWorkerThread thực hiện nhận việc nguyên tử và kiểm tra trạng thái, phiên bản lịch nếu có. Công việc lỗi thời hoặc đã hủy không được thực hiện. Sau xử lý, worker cập nhật trạng thái, lỗi tạm thời được thử lại theo chính sách. Worker trở về pool, không bị hủy sau mỗi job.

Khi dừng có kiểm soát, ApplicationServerProcess ngừng tiếp nhận yêu cầu mới, ngừng lập lịch và nhận việc mới, cho các yêu cầu/tác vụ đang chạy thời gian hoàn tất trong giới hạn cấu hình. Sau khi ngừng các pool, ứng dụng giải phóng kết nối và kết thúc JVM. Nếu tiến trình gặp sự cố đột ngột, không giả định các bước dọn dẹp được thực hiện.Khi khởi động lại sau khi tiến trình ứng dụng cũ đã dừng hẳn, cơ chế phục hồi khởi động kích hoạt đồng bộ việc quét và đặt lại các bản ghi đang dở dang (RUNNING) hoặc quá hạn chưa chạy (PENDING) về trạng thái sẵn sàng thực thi kết hợp kiểm soát idempotency cho từng hệ thống con: BackgroundJobSchedulerSystem.executeFallbackRecovery() xử lý ScheduledJob, còn cơ chế phục hồi của NotificationSystem và FacultyManagementSystem lần lượt xử lý OutboxEvent và FacultySyncTask. (Lưu ý: cơ chế lease có thời hạn chỉ cần bổ sung nếu mở rộng sang nhiều instance hoặc yêu cầu tự thu hồi worker bị treo khi JVM vẫn đang chạy.) MySQL và ClamAV có vòng đời độc lập, chỉ dừng khi runtime quản lý dịch vụ yêu cầu.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="ra-25"></a>

### RA · Hình 3.3.6. Vòng đời tác vụ sao lưu

[![Hình 3.3.6. Vòng đời tác vụ sao lưu](hinh-kien-truc/ra-25.png)](hinh-kien-truc/ra-25.png)

**Lập luận khi bảo vệ**

Đọc cả đường thành công lẫn lỗi lưu bản sao. Tác vụ hoàn tất cần để lại bản có thể phục hồi. Thử khôi phục phải kiểm tra cả liên kết giữa bản ghi và tệp. Thời gian chạy sao lưu khác thời gian đưa hệ thống trở lại phục vụ.

**Chi tiết trên hình và trong thuyết minh gốc**

BackupProcess được khởi tạo theo lịch sao lưu độc lập với ApplicationServerProcess. CSDL được sao lưu toàn phần lúc 02:00 hằng ngày, binary log được chuyển sang kho dự phòng với chu kỳ không quá 15 phút và nội dung tệp được sao lưu với chu kỳ không quá 24 giờ theo Mục 2.4.2 tài liệu cơ chế thiết kế. Mỗi lần thực thi kết thúc sau khi ghi nhận kết quả sao lưu. Nếu xảy ra lỗi, kết quả lỗi được ghi nhận để xử lý hoặc chạy lại theo chính sách vận hành. Tiến trình ứng dụng không cần dừng để bắt đầu một lượt sao lưu nếu công cụ được chọn hỗ trợ sao lưu nhất quán trong khi vận hành.

[Danh sách hình RA](#ra) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="da"></a>

## 7. Phân bố phần mềm, dữ liệu và biên mạng

**DA** · Tài liệu mô tả kiến trúc phân tán. Phần “Chi tiết trên hình và trong thuyết minh gốc” trích và biên tập thuyết minh hoặc bảng liên quan của nhóm. Phần “Lập luận khi bảo vệ” giải thích quyết định và tình huống cần xét.

- [Hình 2.1. Biểu đồ mô hình triển khai](#da-1)
- [Hình 2.2: Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc](#da-2)
- [Hình 2.3a: Các gói chính và điểm giao tiếp Web API](#da-3)
- [Hình 2.3b: Phụ thuộc gói hỗ trợ cơ chế phân tán](#da-4)
- [Hình 2.2.3.1: Xác thực đăng nhập qua Web API](#da-5)
- [Hình 2.2.3.2: Đồng bộ dữ liệu sang Khoa sau khi đóng ca](#da-6)
- [Hình 2.2.3.3: Phân phối thông báo và khôi phục kết nối SSE](#da-7)

<a id="da-1"></a>

### DA · Hình 2.1. Biểu đồ mô hình triển khai

[![Hình 2.1. Biểu đồ mô hình triển khai](hinh-kien-truc/da-1.png)](hinh-kien-truc/da-1.png)

Khi đếm nút, tách máy vật lý, môi trường thực thi và volume. Máy ứng dụng và bộ quét có thể dùng chung máy vật lý. Tách tiến trình giúp quản lý vòng đời riêng nhưng cả hai vẫn có thể dừng cùng lúc khi máy hỏng. Tương tự, đặt bản sao trên một volume cùng thiết bị sẽ để lại rủi ro mất đồng thời.

**Lập luận khi bảo vệ**

Khi chỉ vào một nút, hãy nói nó giữ tài nguyên gì và chuyện gì xảy ra khi nó dừng. Trình duyệt mất kết nối có thể tải lại dữ liệu. Máy ứng dụng dừng làm gián đoạn xử lý. Mất kho dữ liệu đòi hỏi khôi phục. Tách kho sao lưu khỏi cùng miền sự cố giúp bản sao còn dùng được khi máy dữ liệu hỏng. Chi phí là thêm đường truyền và quy trình kiểm tra phục hồi.

**Chi tiết trên hình và trong thuyết minh gốc**

Thiết bị người dùng: Client Node và Administrator Workstation Node. Có thể chạy nhiều ngữ cảnh Web, không cần trình duyệt riêng cho từng vai trò.

Máy chủ ứng dụng: Application Server Node (môi trường triển khai ứng dụng), Malware Scanner Node (container clamd) và File Storage Node (volume bền vững).

Máy chủ dữ liệu: Internal Database Node chạy MySQL InnoDB kèm volume dữ liệu và binary log độc lập với vòng đời container.

Application Server Node: Một ApplicationServerProcess chạy gói ứng dụng máy chủ trên triển khai ứng dụng, cung cấp HTTP API và tài nguyên tĩnh HTML/CSS/JS, chứa nhóm luồng HTTP, scheduler, worker cùng 6 subsystem, Domain và Persistence trong cùng JVM.

Internal Database Node: Một MySQLServerProcess (MySQL 8.x InnoDB) lưu dữ liệu nghiệp vụ, audit, metadata và các bảng công việc bền vững trên volume tách biệt vòng đời container.

File Storage Node: Volume bền vững gắn vào máy chủ ứng dụng để lưu tệp đã quét theo storageKey, dung lượng tối thiểu 100 GB/năm học, không cấp URL công khai trực tiếp.

Malware Scanner Node: Một ClamAVProcess (clamd) thực hiện quét mã độc đồng bộ cho tệp tải lên, định nghĩa mã độc được cập nhật hằng ngày.

| Kết nối | Môi trường / giao thức | Đặc tính |
| --- | --- | --- |
| Client / Admin ↔ Application | Internet/Campus LAN; HTTPS/TLS 1.3; JSON, multipart/form-data; SSE | Tải tài nguyên giao diện; Fetch API gửi yêu cầu và nhận kết quả HTTP; EventSource tiếp nhận SSE theo phiên hợp lệ. |
| Application ↔ Internal Database | Mạng riêng LAN; JDBC/TCP, TLS khi qua mạng | Đọc/ghi qua JPA/Hibernate; CSDL không mở ra Internet. |
| Application ↔ Malware Scanner | Mạng container riêng, clamd | Quét đồng bộ, nếu lỗi hoặc mã độc thì không phát hành tệp. |
| Application ↔ File Storage | Volume gắn cục bộ; File I/O | Lưu theo storageKey, đây là truy cập tài nguyên, không phải đường truyền Internet. |
| Application ↔ University DB System | Mạng tích hợp; REST/JSON/HTTPS | Chỉ đọc dữ liệu học vụ sinh viên (syncStudentAcademicInfo) qua IUniversityDBSystem, timeout hữu hạn, không ghi dữ liệu và không phục vụ xác thực đăng nhập. |
| Application ↔ Faculty Management | Mạng tích hợp; REST/JSON/HTTPS | HTTP call đồng bộ ở worker, nghiệp vụ tạo công việc bất đồng bộ sau commit. |
| Application ↔ Mail Server | Mạng tích hợp; SMTP/TLS | Worker gửi thư, lưu kết quả theo kênh/người nhận, retry khi phù hợp. |
| Malware Scanner ↔ Signature Feed | Mạng ngoài, dịch vụ cập nhật | Cập nhật hằng ngày, kiểm soát lỗi và độ mới định nghĩa. |
| Backup Env ↔ Internal Database | Mạng riêng, công cụ full backup/binlog | Sao lưu/khôi phục, tài khoản riêng, quyền tối thiểu. |
| Backup Env ↔ File Storage | Mạng riêng qua kênh sao lưu được bảo vệ | Đọc/khôi phục tệp, đề xuất kênh truyền bảo mật, không công khai kho chính. |
| Backup Env ↔ Backup Storage | File I/O hoặc kênh lưu trữ bảo mật | Lưu và kiểm tra bản sao, khôi phục theo RPO tương ứng. |

Mục tiêu 500 CCU, thông lượng và kích thước pool phải được xác nhận bằng kiểm thử; CCU không đồng nghĩa với số thread. Khi cần mở rộng nhiều instance ứng dụng, phải thiết kế lại quản lý phiên, SSE, khóa nhận việc và lịch chạy, không thuộc cấu hình cơ sở.

[Danh sách hình DA](#da) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="da-2"></a>

### DA · Hình 2.2: Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc

[![Hình 2.2: Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc](hinh-kien-truc/da-2.png)](hinh-kien-truc/da-2.png)

**Lập luận khi bảo vệ**

Đi theo chiều phụ thuộc từ màn hình đến nghiệp vụ. Chính sách duyệt thuộc phía máy chủ vì hai trình duyệt có thể cùng nhìn thấy một chỗ trống. Application dùng hạ tầng để mở giao dịch, Business Services dùng hạ tầng để lưu. Hai cạnh cùng đi xuống giải thích vì sao giao dịch có thể bao trùm nhiều lời gọi lưu trữ.

**Chi tiết trên hình và trong thuyết minh gốc**

Tầng Presentation (Client Side): 21 Form/View được hiện thực bằng HTML5, CSS3 và JavaScript thuần. JavaScript xử lý tương tác, gửi yêu cầu qua Fetch API và nhận thông báo SSE qua EventSource, không truy cập trực tiếp các lớp Java hay cơ sở dữ liệu.

Tầng Application (Server Side): Gồm 11 Manager/Coordinator thuộc 6 gói hoạt động và gói kỹ thuật Web API tiếp nhận yêu cầu HTTP, ánh xạ DTO rồi chuyển tiếp tới Manager tương ứng.

Tầng Business Services (Server Side): Gồm Domain (6 gói con, 20 thực thể), Persistence, ExternalSystemInterfaces và 6 subsystem, quản lý logic dùng chung, gọi API hệ thống ngoài và điều phối công việc nền.

Tầng Middleware (Server Side): Gồm 5 gói kỹ thuật đã xác định và bổ sung gói Web Transport &amp; JSON cung cấp Spring Web MVC, Jackson, xử lý multipart và SSE.

Phụ thuộc trực tiếp có chủ ý: Application → Middleware sử dụng Spring Web MVC và Jackson cho Web API, Security Framework cho xác thực/phân quyền và Transaction Management thuộc ORM &amp; RDBMS Driver cho quản lý giao dịch.

[Danh sách hình DA](#da) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="da-3"></a>

### DA · Hình 2.3a: Các gói chính và điểm giao tiếp Web API

[![Hình 2.3a: Các gói chính và điểm giao tiếp Web API](hinh-kien-truc/da-3.png)](hinh-kien-truc/da-3.png)

**Lập luận khi bảo vệ**

Dừng ở biên Web API. Form biết dữ liệu cần gửi và kết quả cần hiển thị. Controller chuyển hợp đồng mạng sang lời gọi nội bộ. Nếu đổi tên cột điểm, ánh xạ phía máy chủ có thể giữ nguyên dữ liệu mà trình duyệt nhận. Đổi hợp đồng công khai đòi hỏi xem lại cả hai đầu.

**Chi tiết trên hình và trong thuyết minh gốc**

Presentation: 21 Form/View viết bằng HTML5, CSS3 và JavaScript, sử dụng Fetch API và EventSource theo hợp đồng Web API.

Application::Web API: Chứa các endpoint HTTP và DTO Web để ánh xạ request/response và điều phối tới Manager, không chứa logic nghiệp vụ cốt lõi và không tạo subsystem hay tiến trình mới.

Sáu gói hoạt động nghiệp vụ (11 Manager/Coordinator): User Activities (AuthenticationManager, TopicCatalogManager); Student Activities (StudentProfileManager); Student &amp; Lecturer Activities (TopicRegistrationManager, ReportTrackingManager, AppointmentCoordinator); Council Activities (CouncilEvaluationManager, GradeAppealManager); Dean Activities (ScheduleAndCouncilManager); Admin Activities (UserAccountManager, RegistrationShiftManager).

[Danh sách hình DA](#da) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="da-4"></a>

### DA · Hình 2.3b: Phụ thuộc gói hỗ trợ cơ chế phân tán

[![Hình 2.3b: Phụ thuộc gói hỗ trợ cơ chế phân tán](hinh-kien-truc/da-4.png)](hinh-kien-truc/da-4.png)

**Lập luận khi bảo vệ**

Đọc tiếp các phụ thuộc bị lược ở hình trước. Thư viện truyền tin, ánh xạ dữ liệu và quản lý kết nối thay đổi theo công nghệ. Gói sở hữu quy tắc xét duyệt chỉ cần kết quả nghiệp vụ. Cách đặt phụ thuộc này giới hạn phạm vi sửa khi thay kênh truyền.

**Chi tiết trên hình và trong thuyết minh gốc**

Domain: Gồm 6 gói con với 20 thực thể thiết kế: User (Account, Role, AccountRole, StudentProfile), ResearchTopic (6 thực thể), Evaluation (3 thực thể), Interaction (3 thực thể), Admin (3 thực thể) và Attachment (AttachmentMetadata).

Persistence: Gồm DBManager, 6 lớp *DB (UserDB, ResearchTopicDB, EvaluationDB, InteractionDB, AdminDB, AttachmentDB) và OutboxEvent quản lý lưu trữ trên MySQL qua JPA.

ExternalSystemInterfaces: Gồm 6 interface hệ thống con và 4 hợp đồng DTO/enum nội bộ (FileData, AttachmentType, AuditEvent, AuditLogFilter), là hợp đồng nội bộ, không mặc định là endpoint HTTP.

Sáu hệ thống con (Subsystems): UniversityDBSystem (syncStudentAcademicInfo, chỉ đọc dữ liệu học vụ Trường); FacultyManagementSystem (FacultySyncTask, chốt payload, lưu tác vụ và gửi lại theo idempotencyKey); NotificationSystem (tạo thông báo/outbox, phân phối SSE và Email sau commit); FileSecurityAndStorageSystem (đọc ngưỡng cấu hình từ SystemConfig, quét ClamAV, lưu tệp, metadata và đối soát); BackgroundJobSchedulerSystem (ScheduledJob, lập lịch và phục hồi sau sự cố); AuditLogSystem (nhật ký append-only, kiểm soát tra cứu và che điểm phía máy chủ).

[Danh sách hình DA](#da) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="da-5"></a>

### DA · Hình 2.2.3.1: Xác thực đăng nhập qua Web API

[![Hình 2.2.3.1: Xác thực đăng nhập qua Web API](hinh-kien-truc/da-5.png)](hinh-kien-truc/da-5.png)

**Lập luận khi bảo vệ**

Xác định hai lần đi qua mạng, lúc gửi thông tin và lúc nhận bằng chứng phiên. Máy chủ quyết định danh tính, trình duyệt giữ mã tham chiếu. Nếu phản hồi mất sau khi tạo phiên, người dùng có thể vẫn thấy màn hình đăng nhập. Trạng thái giao diện vì thế chỉ phản ánh lần trao đổi gần nhất.

**Chi tiết trên hình và trong thuyết minh gốc**

SignInForm (HTML/JS) sử dụng Fetch API gửi yêu cầu đăng nhập dạng JSON qua HTTPS tới Web API Endpoint. Máy chủ kiểm tra trạng thái khóa tạm thời theo tài khoản/IP, sau đó AuthenticationManager ủy quyền AuthenticationProvider (Spring Security + UserDetailsService + BCrypt) truy vấn trực tiếp các tài khoản đã khởi tạo sẵn trên UserDB (findByUsername) để đối chiếu passwordHash và trạng thái tài khoản . Khi xác thực thất bại, máy chủ phân tách rõ: nếu tài khoản tồn tại nhưng sai mật khẩu thì cập nhật nguyên tử bộ đếm cửa sổ 05 phút qua UserDB.saveLoginAttemptState(account) trong giao dịch độc lập (REQUIRES_NEW, khóa tạm 30 phút khi đủ 05 lần), nếu tài khoản không tồn tại thì chỉ ghi nhận bộ đếm thất bại theo IP/username và ghi AuditEvent (actorType = UNAUTHENTICATED, REQUIRES_NEW). Phản hồi HTTP 401 luôn dùng thông báo lỗi chung để tránh lộ sự tồn tại của tài khoản. Khi hợp lệ, SessionTokenStore tạo opaque token và trả cookie có thuộc tính Secure, HttpOnly, SameSite phù hợp qua Set-Cookie; JavaScript không đọc hoặc lưu token trong localStorage. Phiên hết hạn sau 30 phút không hoạt động, yêu cầu thay đổi dữ liệu cần bảo vệ CSRF

[Danh sách hình DA](#da) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="da-6"></a>

### DA · Hình 2.2.3.2: Đồng bộ dữ liệu sang Khoa sau khi đóng ca

[![Hình 2.2.3.2: Đồng bộ dữ liệu sang Khoa sau khi đóng ca](hinh-kien-truc/da-6.png)](hinh-kien-truc/da-6.png)

**Lập luận khi bảo vệ**

Vạch một đường sau lúc chốt ca và lưu yêu cầu đồng bộ. Phía trước cần tính nguyên tử trong MySQL. Phía sau phụ thuộc Khoa. Nếu Khoa đã nhận nhưng phản hồi mất, worker có thể gửi lại. Muốn tránh nhân đôi ở đích cần định danh ổn định và thỏa thuận xử lý lặp với Khoa.

**Chi tiết trên hình và trong thuyết minh gốc**

Khi đóng ca, dịch vụ xử lý ca thuộc Business Services chốt danh sách đề tài, giảng viên và nhóm sinh viên, đồng thời tạo FacultySyncTask trong cùng giao dịch MySQL (phương án đề xuất thống nhất). Sau commit, FacultySyncWorker nhận tác vụ nguyên tử trong giao dịch ngắn và gửi approvedPayload cùng idempotencyKey qua REST/HTTPS ngoài giao dịch giữ khóa nghiệp vụ. Nếu kết nối lỗi có thể phục hồi, hệ thống lưu retryCount và nextRetryAt. retrySync(taskId) chỉ đưa tác vụ đủ điều kiện trở lại xử lý với cùng payload và key. Khả năng chống trùng tại Khoa phụ thuộc hợp đồng mock, không cam kết exactly-once.

[Danh sách hình DA](#da) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="da-7"></a>

### DA · Hình 2.2.3.3: Phân phối thông báo và khôi phục kết nối SSE

[![Hình 2.2.3.3: Phân phối thông báo và khôi phục kết nối SSE](hinh-kien-truc/da-7.png)](hinh-kien-truc/da-7.png)

**Lập luận khi bảo vệ**

Theo dõi riêng đường đẩy và đường đọc bù. Sự kiện đến nhanh giúp cập nhật màn hình. Hộp thư bền vững giúp người vừa mất mạng tìm lại thông báo. Khi hai đường cùng đưa về một mục, giao diện cần nhận diện cùng định danh. Kết nối mở chỉ chứng tỏ có kênh truyền, còn trạng thái đã đọc thuộc từng người.

**Chi tiết trên hình và trong thuyết minh gốc**

Sau khi có phiên hợp lệ, JavaScript dùng EventSource thiết lập kết nối SSE. Máy chủ kiểm tra phiên và đăng ký kết nối theo người nhận. NotificationWorker chỉ nhận OutboxEvent đã commit, kiểm tra thu hồi và phân phối qua SSE và/hoặc Email theo kênh được yêu cầu. Khi SSE gián đoạn, trình duyệt kết nối lại nếu phiên còn hợp lệ, dùng Fetch API truy xuất thông báo bền vững và loại bỏ trùng theo định danh. Quyền truy cập và phiên được kiểm tra phía server, phiên bị thu hồi hoặc hết hạn không tiếp tục nhận dữ liệu. Email không bảo đảm đúng một lần và không thể thu hồi thư đã gửi.

Sự cố loại 1: RPO = 0 cho giao dịch đã xác nhận, nếu lưu trữ bền vững còn nguyên và cấu hình durability phù hợp. Sự cố loại 2: RPO CSDL ≤15 phút, tệp ≤24 giờ. RTO ≤2 giờ cho nghiệp vụ cốt lõi trong phạm vi sự cố và có bản sao khả dụng. Các chỉ tiêu không được suy ra chỉ từ lựa chọn Docker/MySQL.

| Chế độ lỗi | Hành vi xử lý |
| --- | --- |
| Mất kết nối trình duyệt | Request lỗi hoặc chưa rõ kết quả: tra cứu lại trạng thái, dùng idempotency key với thao tác cần chống gửi trùng. SSE reconnect và đọc thông báo bền vững. |
| MySQL hoặc ứng dụng lỗi | Không báo thành công khi commit chưa xác nhận, khởi động lại, phục hồi giao dịch và job/outbox chưa hoàn tất. Khi DB không khả dụng, không nhận cập nhật nghiệp vụ. |
| API Trường timeout hoặc lỗi | Khi đồng bộ học vụ (syncStudentAcademicInfo) gặp timeout/404/dữ liệu sai, giữ nguyên hồ sơ sinh viên cục bộ và báo lỗi cho người dùng, không ảnh hưởng luồng đăng nhập vì xác thực sử dụng UserDB nội bộ. |
| API Khoa / SMTP lỗi | Lưu trạng thái, retry có giới hạn/chính sách, không giữ khóa nghiệp vụ khi chờ mạng. Dùng payload/key cũ, không tuyên bố gửi đúng một lần. |
| ClamAV lỗi / thiếu tệp | Fail closed: không phát hành tệp chưa quét thành công, tệp bị thiếu sau restore được đánh dấu unavailable. |
| Mất dữ liệu chính | Full backup 02:00 hằng ngày, binary log ≤15 phút, tệp ≤24 giờ, khôi phục từ kho độc lập và đối soát. Không giả định failover tự động. |
| Phiên hết hạn / bị thu hồi | HTTP 401 cho mọi request mới, khi thu hồi phiên sau commit (khóa TK/đổi vai trò/đăng xuất), SessionTokenStore phát tín hiệu để SSE Publisher chủ động đóng (complete) các SseEmitter đang mở theo accountId/sessionId, yêu cầu đăng nhập lại |
| Không đủ quyền | HTTP 403, không thực hiện thao tác nghiệp vụ. |
| Dữ liệu đầu vào hoặc CSRF không hợp lệ | Máy chủ từ chối, không tin validation JavaScript. |

[Danh sách hình DA](#da) · [Phân biệt lớp](#lop) · [Câu hỏi bảo vệ](#bao-ve)

<a id="bao-ve"></a>

## 8. Trình bày xuyên bốn tài liệu và trả lời phản biện

### 8.1. Kịch bản mở đầu khoảng hai phút

“Nhóm em chọn ca đóng đăng ký để giải thích kiến trúc. Khi người quản trị đặt giờ đóng, yêu cầu trên trình duyệt kết thúc từ rất lâu trước thời điểm thực hiện. Nếu chỉ dùng bộ đếm trong bộ nhớ thì một lần khởi động lại có thể làm mất mốc. Vì vậy hệ thống lưu ý định dưới dạng ScheduledJob, kèm đối tượng và phiên bản lịch.

Đến hạn, luồng lập lịch kích hoạt xử lý. Worker nhận việc và đọc lại ca. Giả sử ca được dời từ 10 giờ sang 11 giờ trong lúc công việc cũ đang chờ. So sánh phiên bản giúp loại lượt 10 giờ. Khi ca hợp lệ, hệ thống chốt dữ liệu và lưu nhiệm vụ đồng bộ trong cùng giao dịch. Nếu giao dịch thất bại thì cả hai cùng được hoàn tác.

Sau khi dữ liệu đã bền vững, worker tích hợp mới chuyển kết quả sang Khoa. Nếu Khoa mất mạng, sinh viên vẫn thấy đúng trạng thái đóng. Nhóm có thể xác định lần chuyển nào đang chờ và thử lại. Nếu Khoa đã ghi nhưng phản hồi bị mất thì cần hai phía thống nhất cách nhận diện cùng một lần chuyển.

Nhìn lại bốn hình, IDE cho biết hợp đồng nào chịu trách nhiệm. DM giải thích cách giữ nhất quán. RA chỉ ra hai thời điểm và các luồng khác nhau. DA chỉ ra biên mạng khiến việc đồng bộ có thể thất bại độc lập với đóng ca.”

Thứ tự mở hình khi nói là [IDE 2.5.1](#ide-5), [DM 2.4.5b](#dm-20), [RA 3.3.4](#ra-24) và [DA 2.2.3.2](#da-6).

### 8.2. Ba bài phân tích trên bảng

**Bài 1 · Hai ràng buộc tuyển chọn vuông góc với nhau.** Vẽ ma trận có hàng là sinh viên, cột là đề tài trong một đợt. Tổng số ô được nhận trong một cột phải nằm trong chỉ tiêu. Tổng theo một hàng tối đa là một. Khóa đề tài bảo vệ cột. Kiểm soát theo sinh viên và đợt bảo vệ hàng. Khi bản ghi thành viên còn chưa tồn tại, cần điểm điều phối đã tồn tại để tuần tự hóa và ràng buộc duy nhất làm chốt cuối. Nếu hai giao dịch giữ hai tài nguyên theo thứ tự đối nhau, chúng có thể chờ nhau. Dùng thứ tự thống nhất và xử lý trường hợp một giao dịch bị hủy do bế tắc. [DM 2.4.3c](#dm-15)

**Bài 2 · Hai người chấm cuối.** Giả sử ba thành viên được phân công, đã có một phiếu. A và B cùng nộp. Nếu mỗi giao dịch chỉ thấy phiếu cũ và phiếu của mình thì cả hai cùng đếm được hai, cùng bỏ qua tổng hợp. Sau đó kho có đủ ba phiếu nhưng thiếu kết quả. Điểm điều phối chung buộc B xét lại sau A. B thấy đủ ba và có thể chốt một lần. Phải đếm thành viên hợp lệ, đúng vòng, đúng phạm vi. Nếu một người sửa phiếu hai lần thì số thành viên đã chấm vẫn là một. [DM 2.4.3d](#dm-16)

**Bài 3 · Báo cáo, tệp và thông báo.** Vẽ ba cột gồm kho tệp, dữ liệu nghiệp vụ và kênh chuyển tin. Sau khi tệp qua kiểm tra, cần lưu tham chiếu hợp lệ cho bài. Nếu phần dữ liệu hoàn tác sau khi ghi tệp, cần dọn hoặc đối soát tệp dư. Nếu dữ liệu đã xác nhận mà trình duyệt mất phản hồi, khóa nhận diện yêu cầu giúp tìm kết quả cũ. Nếu kênh chuyển tin hỏng, ý định phát còn trong outbox. Ba lỗi nằm ở ba ranh giới nên cần ba cách phục hồi. [DM 2.4.1e](#dm-5) · [DM 2.4.4b](#dm-18) · [RA 2.5](#ra-5)

### 8.3. Câu hỏi truy sâu

**Vì sao dùng quan hệ AccountRole thay kế thừa?** Kế thừa phù hợp khi có quan hệ kiểu con ổn định và thay thế được kiểu cha. Vai trò ở đây có thể đồng thời tồn tại và thay đổi theo thời gian. Gán hoặc thu hồi một liên kết giữ nguyên định danh, lịch sử và các vai trò khác. Đổi lại phải kiểm tra quyền hiệu lực theo ngữ cảnh. Một người có hai vai trò vẫn chịu quy tắc tránh xung đột lợi ích.

**Vì sao một giao diện hệ thống con có thể chỉ có một bên hiện thực?** Giá trị của hợp đồng nằm ở việc giới hạn điều bên gọi phải biết. Chẳng hạn, lớp hồ sơ cần dữ liệu học vụ đã ánh xạ và kết quả lỗi rõ ràng. Đổi định dạng trả về của Nhà trường chỉ cần xử lý tại biên tích hợp nếu hợp đồng nội bộ được giữ. Chi phí là phải duy trì quy ước lỗi và dữ liệu của hai bên.

**Vì sao không đặt toàn bộ kiểm tra trong cơ sở dữ liệu?** Khóa ngoại và tính duy nhất phù hợp với điều kiện địa phương, kiểm tra được trên mọi đường ghi. Tư cách người gọi, lịch ngày làm việc, xung đột hội đồng và phản hồi cho người dùng cần ngữ cảnh ca sử dụng. Đặt điều kiện đơn giản ở dữ liệu và điều phối quyết định nhiều đối tượng ở ứng dụng giúp giữ cả hai lớp bảo vệ.

**Khi nào khóa bi quan, khi nào kiểm tra phiên bản?** Chọn khóa ngắn cho tài nguyên chung đang tranh chấp và cần đọc lại trước khi quyết định. Chọn phiên bản khi người dùng có thể giữ bản nháp lâu. Giữ khóa suốt lúc nhập điểm làm người khác phải chờ. Chỉ so phiên bản trên từng phiếu lại bỏ sót xung đột tổng hợp nhiều phiếu. Hai cơ chế có thể cùng xuất hiện.

**Khóa chống gửi lặp, phiên bản phiếu và phiên bản lịch khác gì nhau?** Khóa gửi lặp trả lời “đây có phải cùng ý định đã tiếp nhận?”. Phiên bản phiếu trả lời “dữ liệu dùng để sửa còn mới?”. Phiên bản lịch trả lời “lệnh chạy sau còn áp dụng?”. Một lần chủ động nộp bản mới phải phân biệt với lần gửi lại sau mất phản hồi.

**Vì sao dùng SSE?** Các lệnh nghiệp vụ đã có đường yêu cầu–phản hồi. Nhu cầu bổ sung chủ yếu là máy chủ báo có thay đổi. SSE hỗ trợ chiều đẩy này, giảm truy vấn lặp khi ít sự kiện. Chi phí là duy trì kết nối, xác minh phiên, dọn kết nối chết và đọc bù sau gián đoạn. Nếu cần trao đổi hai chiều liên tục với tần suất cao, phải đánh giá lại lựa chọn.

**Outbox có bảo đảm người nhận chỉ thấy đúng một lần?** Giao dịch cục bộ giữ được ý định phát cùng thay đổi nghiệp vụ. Nếu worker đã gửi rồi dừng trước lúc đánh dấu xong, lượt phục hồi có thể gửi lại. Cần phân biệt nhận việc nguyên tử, xử lý có thể lặp và loại trùng ở đích. Với thư bên ngoài, mức bảo đảm còn phụ thuộc phía nhận.

**Tại sao dùng một máy ứng dụng ở cấu hình cơ sở?** Một đầu mối giúp quản lý phiên, kênh đẩy, lịch và phục hồi đơn giản hơn. Đổi lại đây là điểm gián đoạn nếu máy dừng. Khi tăng số bản sao, cần phối hợp thu hồi phiên, định tuyến sự kiện tới đúng kết nối, phân quyền nhận việc có thời hạn và chia sẻ kho tệp. Tự đặt lại mọi việc đang chạy lúc khởi động có thể cướp việc của bản sao còn sống.

**500 người dùng đồng thời có cần 500 luồng xử lý?** Người đang đọc trang, người giữ kênh đẩy và người đang thực hiện truy vấn tạo tải khác nhau. Ví dụ giả định 100 yêu cầu mỗi giây với thời gian trung bình 0,2 giây cho khoảng 20 yêu cầu đang xử lý trung bình ở trạng thái ổn định. Đỉnh đăng ký, thời gian chờ khóa, quét tệp và số kết nối dữ liệu có thể làm độ trễ tăng mạnh. Muốn kết luận phải đo theo hỗn hợp tải đại diện, gồm cả độ trễ ở phân vị cao.

**Khôi phục được cơ sở dữ liệu có đủ không?** Với sự cố mất thiết bị, điểm phục hồi tệp có thể cũ hơn điểm phục hồi dữ liệu. Một báo cáo còn metadata nhưng thiếu nội dung vẫn chưa dùng được. Cần đối soát hai chiều, xác định khoảng thiếu, phục hồi hoặc đánh dấu để xử lý. Khi trình bày RPO và RTO phải nêu loại sự cố, bản sao khả dụng và chức năng nào đã trở lại.

### 8.4. Hội đồng có thể yêu cầu chứng minh bằng cách nào?

| Giả thuyết cần kiểm tra | Cách tạo tình huống | Dấu hiệu đạt |
|---|---|---|
| Không vượt chỉ tiêu | Đồng thời duyệt hai người cho một chỗ | Chỉ một người được nhận. Đơn, số chỗ và thành viên khớp nhau. |
| Một sinh viên chỉ tham gia một đề tài trong đợt | Hai đề tài cùng duyệt một người | Chỉ một tư cách tham gia có hiệu lực. Bên còn lại nhận kết quả nhất quán. |
| Chốt điểm đúng vòng | Gửi đồng thời hai phiếu cuối rồi xét một đơn phúc khảo | Chốt đủ đúng tập thành viên. Truy lại được phiếu gốc và phiếu xét lại. |
| Phục hồi việc nền | Dừng qua mốc hẹn, đổi phiên bản rồi khởi động lại | Việc cũ bị loại, việc còn hiệu lực có kết quả truy vết được. |
| Phân biệt lỗi mạng với lỗi nghiệp vụ | Cho Khoa ghi thành công rồi làm mất phản hồi | Ca vẫn đóng, nhiệm vụ còn theo dõi được. Kiểm tra bản ghi đích để kết luận về chống trùng. |
| Kiểm toán đúng ngữ nghĩa | Gây lỗi sau khi ghi thay đổi, sau đó thử một truy cập bị từ chối | Không có bằng chứng thành công giả. Dấu vết từ chối vẫn tra được theo chính sách. |
| Phục hồi sau mất thiết bị | Khôi phục bản sao vào môi trường độc lập | Đo khoảng mất dữ liệu và thời gian phục vụ lại. Mở thử tệp từ bản ghi nghiệp vụ. |

Khi kết luận, quay lại ví dụ suất cuối. Quy tắc miền cho biết thế nào là đúng. Giao dịch và khóa bảo vệ quy tắc khi có tranh chấp. Việc nền giữ khả năng tiếp tục sau sự cố. Kiến trúc triển khai chỉ ra nơi cần đo và nơi phải chuẩn bị phục hồi.
