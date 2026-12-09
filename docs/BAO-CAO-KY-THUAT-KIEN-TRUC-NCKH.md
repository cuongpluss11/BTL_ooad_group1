# Tài liệu chuẩn bị bảo vệ thiết kế kiến trúc

**Hệ thống quản lý sinh viên nghiên cứu khoa học · Nhóm 1 · Assignment 03**

## 0. Mạch liên kết bốn tài liệu theo RUP

Giả sử ca đăng ký đóng lúc 10 giờ và hệ thống Khoa mất mạng đúng lúc đó. **Ca vẫn phải đóng đúng quy tắc. Kết quả gửi sang Khoa có thể đến sau.** Bốn tài liệu giải thích cùng tình huống ở bốn góc nhìn.

| Tài liệu | Câu hỏi để bắt đầu | Trả lời bằng ví dụ đóng ca |
| --- | --- | --- |
| [1. Xác định phần tử thiết kế (IDE)](#ide) | **Ai chịu trách nhiệm?** | Lớp quản lý ca yêu cầu lập lịch. Hệ thống con lập lịch và hệ thống con tích hợp Khoa cung cấp hai hợp đồng riêng. |
| [2. Xác định cơ chế thiết kế (DM)](#dm) | **Bằng cách nào?** | Lưu lịch qua lần khởi động lại. Chốt ca và lưu yêu cầu chuyển dữ liệu trong cùng giao dịch. |
| [3. Kiến trúc thực thi (RA)](#ra) | **Ai chạy, vào lúc nào?** | Luồng lập lịch phát hiện đến hạn. Worker xử lý đóng ca. Worker tích hợp chuyển kết quả sau khi chốt. |
| [4. Kiến trúc phân tán (DA)](#da) | **Chạy ở đâu, qua đường nào?** | Máy ứng dụng ghi vào MySQL nội bộ. Việc chuyển kết quả đi qua mạng tới Khoa và có thể thử lại. |
| [5. Kịch bản và câu hỏi bảo vệ](#bao-ve) | **Nói thế nào khi chỉ vào hình?** | Chỉ rõ lớp nhận việc, nơi chốt dữ liệu và điều xảy ra khi mất liên lạc. |

Một **tầng** nhóm trách nhiệm và quy định chiều phụ thuộc. Một **hệ thống con** cung cấp một dịch vụ qua hợp đồng. Một **tiến trình** là ngữ cảnh đang thực thi. Một **nút triển khai** cung cấp tài nguyên để tiến trình chạy. Vì vậy bốn tầng, sáu hệ thống con và sáu vai trò tiến trình có thể cùng xuất hiện trong một thiết kế ba cấp.

**Cách đọc.** Bấm vào hình để mở ảnh gốc. Số hình đi kèm tên tài liệu vì các tài liệu có thể dùng trùng số. Phần 5 có kịch bản nói và câu hỏi thường gặp. Tài liệu trình bày các quyết định của mô hình Assignment 03. [Bộ thiết kế kiến trúc của nhóm](https://drive.google.com/drive/folders/1H4vd_T3erZU_Dc7h0-4Fq-0Hkn3Y8OLy)

<a id="ide"></a>

## Phần 1. Xác định các phần tử thiết kế (IDE)

### 1.1. Vì sao có sáu hệ thống con?

| Hệ thống con | Trách nhiệm | Lý do tách |
| --- | --- | --- |
| UniversityDBSystem | Đọc học vụ chính thức từ Nhà trường. | Định dạng dữ liệu bên ngoài có thể đổi. Lớp hồ sơ chỉ cần một hợp đồng ổn định. |
| FacultyManagementSystem | Chuyển danh sách đã chốt sang Khoa. | Mạng có thể gián đoạn. Một bản chụp bền vững cho phép gửi lại đúng dữ liệu đã chốt. |
| NotificationSystem | Quản lý nội dung, người nhận và kênh phát. | Nhiều nghiệp vụ phát tin. Dùng chung một đường gửi giúp thống nhất trạng thái đọc, thử lại và thu hồi. |
| FileSecurityAndStorageSystem | Kiểm tra, quét, lưu và cung cấp tệp. | CV, báo cáo và minh chứng cần cùng hàng rào an toàn dù quy tắc sở hữu khác nhau. |
| BackgroundJobSchedulerSystem | Ghi việc theo lịch, kích hoạt và phục hồi. | Công việc phải tiếp tục sau khi đóng trình duyệt hoặc khởi động lại máy ứng dụng. |
| AuditLogSystem | Ghi bằng chứng và kiểm soát việc tra cứu. | Quyền xem và mục đích của nhật ký khác quyền sửa nghiệp vụ hoặc đọc thông báo. |

**Vì sao tách Trường và Khoa?** Trường là nguồn đọc học vụ. Nếu lần đọc thất bại, hồ sơ có thể giữ giá trị cũ. Khoa là đích nhận kết quả. Khi chuyển chậm, hệ thống cần nhớ lần gửi, giữ nguyên dữ liệu đã chốt và thử lại. Hai luồng có cách phục hồi riêng.

**Vì sao các subsystem chạy chung?** Cấu hình cơ sở đặt chúng trong ApplicationServerProcess. Các lớp gọi nhau trong cùng tiến trình và các phần liên quan có thể ghi trong cùng giao dịch. Đổi lại, khi tiến trình ứng dụng dừng thì nhiều chức năng gián đoạn cùng lúc.

### 1.2. Giải thích từng hình, từng liên kết và bội số

| Ký hiệu | Đọc thế nào? |
| --- | --- |
| Nét liền và bội số | Đây là liên kết giữa các đối tượng. Đọc số ở đầu B cho một A. Với đầu B là 0..1, mỗi A có thể liên hệ với không hoặc một B trong phạm vi hình. |
| Nét đứt, tam giác rỗng | Lớp đại diện hệ thống con thực hiện hợp đồng. Tam giác chỉ về giao diện. |
| Nét đứt, đầu mũi tên mở | Nguồn phụ thuộc đích. Ví dụ, chữ ký trả StudentProfile khiến giao diện phụ thuộc kiểu StudentProfile. |
| «subsystem proxy» và «subsystem» | Hình bối cảnh vẽ lớp đại diện tiếp nhận lời gọi. Hình gói vẽ cả đơn vị đóng gói. |

**Nếu được hỏi về 0..1 ở cả hai đầu.** Mô hình vẽ quan hệ tùy chọn. Ví dụ, StudentProfileManager chỉ cần dịch vụ Nhà trường khi đồng bộ học vụ. Đọc bội số theo liên kết đối tượng. Muốn xác định số yêu cầu song song phải xem tiến trình, pool luồng và cấu hình triển khai.

<a id="ide-1"></a>

#### Hình 2.1.1 · Hệ thống con UniversityDBSystem

[![Hình 2.1.1 · Hệ thống con UniversityDBSystem](hinh-kien-truc/ide-1.png)](hinh-kien-truc/ide-1.png)

Chỉ vào đường **queries** từ StudentProfileManager. Đây là bên yêu cầu dữ liệu học vụ khi người dùng chọn đồng bộ. Đường hiện thực đi từ UniversityDBSystem lên IUniversityDBSystem. Kiểu StudentProfile xuất hiện ở cả hợp đồng và phần thực hiện vì bên gọi cần nhận kết quả đã ánh xạ.

**Khi bảo vệ.** StudentProfileManager quyết định trường nào được cập nhật trong hồ sơ nội bộ. UniversityDBSystem đọc nguồn ngoài. Xác thực đăng nhập sử dụng tài khoản nội bộ nên có thể tiếp tục khi nguồn học vụ gián đoạn.

<a id="ide-2"></a>

#### Hình 2.2.1 · Hệ thống con FacultyManagementSystem

[![Hình 2.2.1 · Hệ thống con FacultyManagementSystem](hinh-kien-truc/ide-2.png)](hinh-kien-truc/ide-2.png)

| Đường trên hình | Lý do thiết kế |
| --- | --- |
| RegistrationShiftManager → IFacultyManagementSystem | Đóng ca chủ động có thể yêu cầu xuất dữ liệu. Thao tác tạo ca chưa cần gửi. |
| BackgroundJobSchedulerSystem → IFacultyManagementSystem | Đóng ca theo lịch dùng cùng hợp đồng. Handler có thể xử lý ở tầng dịch vụ. |
| Giao diện → RegistrationShift, ResearchTopic | Ca và đề tài là dữ liệu để xác định nội dung cần xuất. |
| FacultyManagementSystem → FacultySyncTask | Giữ bản chụp, mã chống gửi trùng, số lần thử và lịch thử lại phía trong subsystem. |

**Khi bảo vệ.** Bản chụp trả lời “lúc đóng ca đã chốt gì?”. Đọc lại danh sách đang thay đổi ở mỗi lần thử có thể gửi kết quả khác nhau cho cùng một lần đóng.

<a id="ide-3"></a>

#### Hình 2.3.1 · Biểu đồ hệ thống con NotificationSystem

[![Hình 2.3.1 · Biểu đồ hệ thống con NotificationSystem](hinh-kien-truc/ide-3.png)](hinh-kien-truc/ide-3.png)

- **Các đường notifies** từ Manager chỉ về INotificationSystem. Lớp duyệt quyết định có sự kiện gì và ai cần biết. Subsystem quyết định chuyển tin qua kênh nào.
- **Các đường uses** đến cùng giao diện cho thấy lịch nền, kiểm toán và an toàn tệp cũng có thể phát cảnh báo.
- **NotificationRecipient** nối nội dung với từng Account. Một thông báo gửi ba sinh viên có thể có ba thời điểm đọc.

**Khi bảo vệ.** Notification là dữ liệu có thể tra lại. NotificationSystem là dịch vụ tổ chức việc ghi, chuyển và thu hồi dữ liệu đó.

<a id="ide-4"></a>

#### Hình 2.4.1 · Hệ thống con FileSecurityAndStorageSystem

[![Hình 2.4.1 · Hệ thống con FileSecurityAndStorageSystem](hinh-kien-truc/ide-4.png)](hinh-kien-truc/ide-4.png)

Bốn bên gọi minh họa bốn loại tệp gồm tài liệu hướng dẫn, CV, báo cáo và minh chứng. **FileData** mang nội dung qua biên. **AttachmentType** chọn nhóm chính sách. **SystemConfig** cung cấp giới hạn. **AttachmentMetadata** giữ mã tham chiếu và kết quả kiểm tra.

**Khi bảo vệ.** Chỉ vào hai thao tác công khai tải lên và tải xuống. Kiểm tra định dạng, quét và ghi kho nằm bên trong. Khi tải xuống, còn phải xét người gọi có quyền đối với hồ sơ, báo cáo hoặc đơn gắn tệp hay không.

<a id="ide-5"></a>

#### Hình 2.5.1 · Hệ thống con BackgroundJobSchedulerSystem

[![Hình 2.5.1 · Hệ thống con BackgroundJobSchedulerSystem](hinh-kien-truc/ide-5.png)](hinh-kien-truc/ide-5.png)

| Bên yêu cầu | Đối tượng được lập lịch | Việc sẽ xảy ra |
| --- | --- | --- |
| ScheduleAndCouncilManager | ResearchPeriod | Mở hoặc đóng giai đoạn, kiểm tra hạn báo cáo. |
| RegistrationShiftManager | RegistrationShift | Mở hoặc đóng ca đăng ký. |
| AppointmentCoordinator | Appointment | Nhắc lịch đã xác nhận hoặc hủy nhắc. |

Tam giác hướng về IBackgroundJobSchedulerSystem. ScheduledJob nằm phía trong hệ thống con và lưu việc cần chạy. Ba đường phụ thuộc tới các dịch vụ Khoa, thông báo và audit cho biết việc đến hạn có thể tạo kết quả cần chuyển, lời nhắc hoặc bằng chứng.

**Khi bảo vệ.** Giờ trên ScheduledJob có thể đã cũ. Worker phải so phiên bản và đọc lại trạng thái trước khi đổi ca hoặc nhắc hẹn.

<a id="ide-6"></a>

#### Hình 2.6.1 · Hệ thống con AuditLogSystem

[![Hình 2.6.1 · Hệ thống con AuditLogSystem](hinh-kien-truc/ide-6.png)](hinh-kien-truc/ide-6.png)

Các đường **logs to** gom sự kiện từ nhiều lớp về cùng IAuditLogSystem. **AuditEvent** là dữ liệu đầu vào của lần ghi. **AuditLog** là bằng chứng đã lưu. **AuditLogFilter** giới hạn kết quả tra theo tiêu chí. Đường sang thông báo phục vụ cảnh báo.

**Khi bảo vệ.** Quản trị viên có thể cần xem ai sửa điểm và khi nào. Che giá trị điểm trên bản trả về giúp giữ giới hạn quyền đọc trong khi bằng chứng gốc vẫn nguyên vẹn.

<a id="ide-7"></a>

#### Hình 5.1 · Biểu đồ quan hệ phụ thuộc giữa các lớp kiến trúc

[![Hình 5.1 · Biểu đồ quan hệ phụ thuộc giữa các lớp kiến trúc](hinh-kien-truc/ide-7.png)](hinh-kien-truc/ide-7.png)

| Tầng | Khi xét một đơn sinh viên |
| --- | --- |
| Presentation | Nhận thao tác duyệt và hiển thị kết quả. |
| Application | Xác minh người duyệt, đọc lại chỉ tiêu và điều phối cập nhật. |
| Business Services | Biểu diễn đơn, đề tài và thành viên. Cung cấp đường truy xuất và dịch vụ dùng chung. |
| Middleware | Cung cấp bảo mật, giao dịch và kết nối lưu trữ. |

**Mũi tên đi tắt ở bên phải có ý gì?** Application cần áp dụng bảo mật và giao dịch ở biên ca sử dụng. Một lần duyệt có thể thay đổi đơn, thành viên và chỉ tiêu. Nếu từng thao tác lưu tự xác nhận riêng, một lần lỗi ở giữa có thể để lại kết quả dở dang.

<a id="ide-8"></a>

#### Hình 6.1 · Biểu đồ quan hệ phụ thuộc giữa các gói

[![Hình 6.1 · Biểu đồ quan hệ phụ thuộc giữa các gói](hinh-kien-truc/ide-8.png)](hinh-kien-truc/ide-8.png)

1. Ở trên cùng, Presentation gọi sáu nhóm hoạt động. Mỗi nhóm gom các ca sử dụng có ngữ cảnh giống nhau.
2. Từ Application, lần theo ba đích **Domain**, **Persistence** và **ExternalSystemInterfaces**. Chúng lần lượt cung cấp dữ liệu miền, truy xuất và hợp đồng dịch vụ.
3. Ở giữa, các subsystem hiện thực giao diện. Năm subsystem cần lưu trạng thái qua Persistence. UniversityDBSystem đọc nguồn ngoài, còn StudentProfileManager điều phối bước lưu học vụ qua UserDB.
4. Ở dưới, các gói hạ tầng phục vụ từng nhu cầu. Ví dụ, Persistence dùng ORM và driver, dịch vụ tệp dùng I/O và bộ quét. Gói User có thể được nhiều gói miền tham chiếu vì tài khoản xuất hiện trong đăng ký, lịch hẹn, điểm và audit.

**Khi bảo vệ.** Bắt đầu theo đầu mũi tên của một gói thay vì đọc tất cả cạnh. Ví dụ, đổi API Nhà trường trước hết tác động UniversityDBSystem. Nếu hợp đồng giữ nguyên, luồng học vụ của Manager vẫn dùng được.

### 1.3. Đọc bảng ánh xạ và phân biệt từng lớp

**Bảng 3.1 của IDE** đi từ lớp phân tích sang phần tử thiết kế. Giữ một lớp khi trách nhiệm đã rõ. Tách lớp khi khác tác nhân, quyền hoặc vòng đời. Ví dụ, sinh viên nộp và giảng viên chấm dùng hai màn hình, nhưng cùng dựa vào một vòng đời báo cáo nên vẫn có thể dùng một Manager.

| Khi nộp báo cáo | Phần tử nào nhận trách nhiệm? |
| --- | --- |
| Nhận tệp và lựa chọn của sinh viên | **ReportSubmissionForm**, lớp ranh giới giao diện. |
| Tiếp nhận dữ liệu từ trình duyệt và chuyển kết quả trả về | **Web API Controller**, lớp ranh giới trên máy chủ. |
| Kiểm tra thời hạn, tư cách thành viên và điều phối nộp | **ReportTrackingManager**, lớp điều khiển. |
| Lưu ý nghĩa nghiệp vụ của bài và trạng thái đã nộp | **ProgressReport**, thực thể miền. |
| Tìm và lưu bản ghi báo cáo | **ResearchTopicDB**, lớp truy xuất dữ liệu. |
| Áp dụng chính sách tệp, quét và lưu nội dung | **FileSecurityAndStorageSystem**, dịch vụ dùng chung. |

<details>
<summary>Tra cứu 21 Form/View và lý do tách màn hình</summary>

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

</details>

**Lớp điều phối xác định thứ tự xử lý.** Ví dụ, TopicRegistrationManager duyệt đơn và thay đổi tư cách thành viên. CouncilEvaluationManager xét duyệt đề tài và điều phối điểm nghiệm thu. Ba đối tượng quyết định là đơn, đề tài và phiếu điểm, nên cần xem đúng lớp chịu trách nhiệm.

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

**Thực thể giữ danh tính và vòng đời.** Trong cùng một đợt, một đề tài có nhiều đơn. Một đơn đang chờ chưa làm sinh viên trở thành thành viên. StudentPeriodMembership ghi nhận kết quả tham gia theo đợt.

<details>
<summary>Tra cứu 20 thực thể và các lớp dễ nhầm</summary>

| Thực thể | Giữ gì và phân biệt với lớp nào? |
| --- | --- |
| Account | Danh tính và trạng thái truy cập. Một tài khoản có thể có nhiều vai trò. |
| Role | Định nghĩa vai trò dùng chung, như thành viên hội đồng. |
| AccountRole | Một lần gán vai trò cho tài khoản. Có thể thu hồi liên kết này trong khi giữ danh tính. |
| StudentProfile | Học vụ và năng lực của sinh viên. Dữ liệu học vụ khác dữ liệu quyền truy cập. |
| ResearchPeriod | Đợt nghiên cứu với các giai đoạn từ đề xuất đến công bố. |
| RegistrationShift | Cửa sổ đăng ký thuộc đợt, có thể đổi hoặc hủy riêng. |
| ResearchTopic | Đề tài, người hướng dẫn, chỉ tiêu và trạng thái. Đây là tài nguyên dùng chung khi xét nhiều đơn. |
| TopicRegistration | Đơn của một sinh viên vào một đề tài, gồm trạng thái chờ hoặc quyết định. |
| StudentPeriodMembership | Tư cách tham gia sau khi được nhận, có ràng buộc theo sinh viên và đợt. |
| ProgressReport | Bài tiến độ hoặc tổng kết, mốc, thời gian nộp và đánh giá. |
| CouncilAssignment | Ai được phân công chấm đề tài và vòng nào. Có thể tồn tại khi người đó chưa nộp phiếu. |
| EvaluationRecord | Phiếu thực tế của thành viên. Dựa vào phân công để xác định có hợp lệ và đã đủ số phiếu chưa. |
| GradeAppeal | Đơn đề nghị xét lại cùng căn cứ và kết quả xử lý. Điểm gốc và điểm xét lại có phạm vi riêng. |
| Appointment | Khoảng thời gian và trạng thái hẹn. Có thể còn chờ hoặc đã xác nhận. |
| Notification | Nội dung chung của thông báo. Nhiều người có thể cùng nhận. |
| NotificationRecipient | Liên kết người nhận với thông báo, giữ trạng thái đọc và chuyển riêng. |
| AttachmentMetadata | Mô tả tệp, mã tra nội dung và kết quả kiểm tra. Nội dung nhị phân được giữ ở kho tệp. |
| SystemConfig | Chính sách có thể cấu hình, ví dụ giới hạn tệp. |
| SystemErrorReport | Sự cố cần theo dõi và xử lý. |
| AuditLog | Bằng chứng về hành động và thay đổi. Một thay đổi thành công vẫn có thể cần lưu vết. |

</details>

**Bảng 3.2 của IDE** giải thích những phần tử xuất hiện khi thiết kế xử lý yêu cầu kỹ thuật. AccountRole cho phép một tài khoản có nhiều vai trò. NotificationRecipient lưu trạng thái theo người nhận. AttachmentMetadata thay một đường dẫn trực tiếp bằng định danh và thông tin để máy chủ kiểm tra. ScheduledJob, OutboxEvent và FacultySyncTask ghi nhớ ba loại việc có thể phải tiếp tục sau sự cố.

**Bảng 3.3, 4.1 và 6.4** lần lượt trả lời lớp nào dùng giao diện nào, lớp thuộc gói nào và thành phần nào được dùng lại. Ví dụ, ReportTrackingManager dùng dịch vụ tệp để nhận bài và dùng dịch vụ thông báo để báo kết quả. Persistence cung cấp truy xuất theo dữ liệu quản lý.

<details>
<summary>Tra cứu sáu lớp Persistence và DBManager</summary>

| Thành phần | Dữ liệu quản lý |
| --- | --- |
| UserDB | Account, Role, AccountRole, StudentProfile |
| ResearchTopicDB | ResearchPeriod, RegistrationShift, ResearchTopic, TopicRegistration, ProgressReport, StudentPeriodMembership |
| EvaluationDB | CouncilAssignment, EvaluationRecord, GradeAppeal |
| InteractionDB | Appointment, Notification, NotificationRecipient |
| AdminDB | SystemErrorReport, AuditLog, SystemConfig |
| AttachmentDB | AttachmentMetadata |
| DBManager | Hỗ trợ truy cập dữ liệu thông qua các abstraction Persistence |

</details>

**Vì sao tách Student Activities khỏi Student & Lecturer Activities?** Hồ sơ cá nhân theo sinh viên qua nhiều đợt và có phụ thuộc riêng vào nguồn học vụ. Đăng ký, báo cáo và lịch hẹn thay đổi qua tương tác giữa sinh viên với giảng viên. Tách gói theo hai nhóm giúp thay hợp đồng học vụ mà ít ảnh hưởng đến quy tắc duyệt đơn, chấm bài hay xác nhận lịch.

<a id="dm"></a>

## Phần 2. Xác định các cơ chế thiết kế (DM)

### 2.1. Ánh xạ ba mức

| Mức | Câu hỏi | Ví dụ với thông báo |
| --- | --- | --- |
| Phân tích | Cần đạt điều gì? | Người nhận có thể biết kết quả duyệt dù vừa mất kết nối. |
| Thiết kế | Các thành phần phối hợp thế nào? | Ghi ý định gửi cùng quyết định duyệt. Phát sau xác nhận. Cho phép tra cứu lại. |
| Cài đặt | Kiến trúc dự kiến dùng công nghệ nào? | Lưu outbox trong MySQL, dùng SSE cho web và SMTP cho thư. |

**Vì sao tám cơ chế và sáu hệ thống con?** Cơ chế dùng lại để giải một bài toán ở nhiều nơi. Một cơ chế tích hợp sinh hai hệ thống con vì Nhà trường và Khoa có vai trò khác nhau. Ngược lại, bảo mật và lưu trữ cùng xuất hiện trong một dịch vụ tệp. Giao dịch được dùng chung ở nhiều phần mà không cần một subsystem nghiệp vụ riêng.

### 2.2. Giải thích tám cơ chế và các hình Mục 2.4

[Bảo mật](#dm-1) · [Lưu trữ](#dm-6) · [Giao dịch và đồng thời](#dm-13) · [Thông báo](#dm-17) · [Việc nền](#dm-19) · [Tích hợp Trường và Khoa](#dm-21) · [Nhật ký](#dm-25) · [Phân tán](#dm-27)

#### Cơ chế 1. Bảo mật

Kiểm tra theo thứ tự **danh tính → vai trò → quyền trên đối tượng**. Ví dụ, có phiên hợp lệ và vai trò giảng viên vẫn cần được phân công hướng dẫn đúng đề tài mới được xem báo cáo của nhóm.

<a id="dm-1"></a>

##### Hình 2.4.1a · Khung nhìn tĩnh cơ chế bảo mật

[![Hình 2.4.1a · Khung nhìn tĩnh cơ chế bảo mật](hinh-kien-truc/dm-1.png)](hinh-kien-truc/dm-1.png)

- **AuthenticationManager** điều phối đăng nhập. **AuthenticationProvider** kiểm tra thông tin xác thực qua dữ liệu UserDB. **SessionTokenStore** cấp, kiểm tra và thu hồi phiên.
- **AccountRole** nối một Account với một Role. Một Account có nhiều lần gán và cùng một Role có thể được gán cho nhiều Account.
- **WebSecurity** kiểm tra yêu cầu vào. **SecuredOperation** kiểm tra quyền trên thao tác và dữ liệu. Khi đổi vai trò hoặc khóa tài khoản, cần xử lý các phiên đã mở.

<a id="dm-2"></a>

##### Hình 2.4.1b · Khung nhìn động xác thực người dùng

[![Hình 2.4.1b · Khung nhìn động xác thực người dùng](hinh-kien-truc/dm-2.jpg)](hinh-kien-truc/dm-2.jpg)

Đọc khối **alt** từ trên xuống. Nếu đang bị khóa tạm thì dừng sớm. Nếu được thử, kiểm tra thông tin xác thực nội bộ. Tài khoản tồn tại nhưng sai mật khẩu có thể cập nhật bộ đếm của tài khoản. Khi tên tài khoản chưa tồn tại, bộ đếm theo nguồn vẫn ghi nhận được lần thử. Hai nhánh trả lỗi chung để tránh tiết lộ danh sách tài khoản.

**Vì sao tách giao dịch cho lần thử sai?** Yêu cầu đăng nhập bị từ chối nhưng hệ thống vẫn cần nhớ bộ đếm và bằng chứng. Khi hợp lệ, máy chủ cấp mã phiên tham chiếu qua cookie.

<a id="dm-3"></a>

##### Hình 2.4.1c · Khung nhìn động truy cập dữ liệu an toàn

[![Hình 2.4.1c · Khung nhìn động truy cập dữ liệu an toàn](hinh-kien-truc/dm-3.jpg)](hinh-kien-truc/dm-3.jpg)

1. Kiểm tra phiên. Phiên hết hiệu lực cần đăng nhập lại.
2. Dựa vào vai trò và mã tài nguyên để kiểm tra quyền. Ví dụ, đổi mã báo cáo sang báo cáo nhóm khác sẽ bị từ chối dù tài khoản vẫn có vai trò giảng viên.
3. Dọn ngữ cảnh khi yêu cầu kết thúc. Luồng dùng lại có thể phục vụ người khác ngay sau đó.

<a id="dm-4"></a>

##### Hình 2.4.1d · Khung nhìn tĩnh bảo mật và lưu trữ tệp đính kèm

[![Hình 2.4.1d · Khung nhìn tĩnh bảo mật và lưu trữ tệp đính kèm](hinh-kien-truc/dm-4.png)](hinh-kien-truc/dm-4.png)

Theo **FileClient → giao diện tệp → hệ thống con**. Từ hệ thống con tách ba nhánh. AttachmentDB quản lý metadata. Bộ quét kiểm tra nội dung. Kho tệp giữ dữ liệu nhị phân. SystemConfig giới hạn loại và kích thước. Audit và thông báo phục vụ dấu vết hoặc cảnh báo.

<a id="dm-5"></a>

##### Hình 2.4.1e · Khung nhìn động bảo mật và lưu trữ tệp đính kèm

[![Hình 2.4.1e · Khung nhìn động bảo mật và lưu trữ tệp đính kèm](hinh-kien-truc/dm-5.jpg)](hinh-kien-truc/dm-5.jpg)

- **Tải lên.** Kiểm tra chính sách, quét nội dung, sau đó mới công nhận tệp. Nếu bộ quét quá hạn, thiết kế từ chối công nhận để tránh phát hành tệp chưa rõ kết quả.
- **Tải xuống.** Đọc metadata để biết tệp thuộc đối tượng nào rồi kiểm tra quyền trước khi lấy nội dung.
- **Nếu ghi dở.** MySQL và kho tệp có vòng đời riêng. Nếu tệp đã ghi nhưng giao dịch nghiệp vụ bị hoàn tác, cần đối soát hoặc dọn phần tệp dư.

#### Cơ chế 2. Lưu trữ bền vững

Dữ liệu đề tài, đơn, phân công và phiếu điểm cần tham chiếu và giao dịch. MySQL InnoDB phù hợp với các ràng buộc quan hệ. Tệp lớn nằm ở kho tệp, còn CSDL giữ định danh và metadata để tra cứu nghiệp vụ.

<a id="dm-6"></a>

##### Hình 2.4.2a · Khung nhìn tĩnh cơ chế lưu trữ bền vững

[![Hình 2.4.2a · Khung nhìn tĩnh cơ chế lưu trữ bền vững](hinh-kien-truc/dm-6.png)](hinh-kien-truc/dm-6.png)

Theo **PersistencyClient → DBClass → hạ tầng lưu trữ**. Lớp điều phối quyết định dữ liệu cần đọc hoặc ghi. Lớp DB gom truy vấn theo nhóm dữ liệu. Repository thao tác trên kiểu thực thể, EntityManager theo dõi thực thể trong ngữ cảnh làm việc, DataSource cấp kết nối. Nhánh sao lưu đọc cả hai kho vì khôi phục bảng mà thiếu tệp vẫn làm một số nghiệp vụ mất dữ liệu.

<a id="dm-7"></a>

##### Hình 2.4.2b · Khung nhìn động đọc dữ liệu

[![Hình 2.4.2b · Khung nhìn động đọc dữ liệu](hinh-kien-truc/dm-7.png)](hinh-kien-truc/dm-7.png)

Bên gọi cung cấp định danh. Lớp truy xuất tìm và trả dữ liệu đã ánh xạ. Kết quả rỗng có thể bình thường khi tra cứu. Thiếu đề tài trong lúc xét đơn cần dừng vì quyết định mất căn cứ.

<a id="dm-8"></a>

##### Hình 2.4.2c · Khung nhìn động tạo dữ liệu

[![Hình 2.4.2c · Khung nhìn động tạo dữ liệu](hinh-kien-truc/dm-8.png)](hinh-kien-truc/dm-8.png)

Đọc ba mốc **tạo đối tượng → ghi dữ liệu → xác nhận giao dịch**. Chẳng hạn, CSDL có thể phát hiện trùng khóa khi ghi. Chỉ sau xác nhận, bên gọi mới có căn cứ công bố kết quả.

<a id="dm-9"></a>

##### Hình 2.4.2d · Khung nhìn động cập nhật dữ liệu

[![Hình 2.4.2d · Khung nhìn động cập nhật dữ liệu](hinh-kien-truc/dm-9.png)](hinh-kien-truc/dm-9.png)

Thực thể được nạp vào ngữ cảnh làm việc rồi thay đổi. ORM đồng bộ thay đổi xuống CSDL. Với dữ liệu có thể bị người khác sửa trong lúc người dùng giữ màn hình mở, cần kiểm tra trạng thái hoặc phiên bản trước khi chấp nhận bản sửa.

<a id="dm-10"></a>

##### Hình 2.4.2e · Khung nhìn động xóa dữ liệu

[![Hình 2.4.2e · Khung nhìn động xóa dữ liệu](hinh-kien-truc/dm-10.png)](hinh-kien-truc/dm-10.png)

Đọc nhánh lựa chọn theo chính sách lưu giữ. Một bản ghi kỹ thuật hết hạn có thể được dọn khi thỏa ràng buộc. Một đơn đã xét có giá trị giải trình, nên có thể chuyển trạng thái hủy để giữ lịch sử.

<a id="dm-11"></a>

##### Hình 2.4.2f · Khung nhìn động khởi tạo hạ tầng lưu trữ

[![Hình 2.4.2f · Khung nhìn động khởi tạo hạ tầng lưu trữ](hinh-kien-truc/dm-11.png)](hinh-kien-truc/dm-11.png)

Khi khởi động, tạo cấu hình kết nối, bộ quản lý thực thể và lớp truy xuất trước khi phục vụ. Pool tái sử dụng kết nối. Giữ giao dịch trong lúc chờ mạng ngoài sẽ giữ lâu tài nguyên hữu hạn đó.

<a id="dm-12"></a>

##### Hình 2.4.2g · Khung nhìn động sao lưu và phục hồi

[![Hình 2.4.2g · Khung nhìn động sao lưu và phục hồi](hinh-kien-truc/dm-12.png)](hinh-kien-truc/dm-12.png)

| Phạm vi sự cố | Đường phục hồi trên hình | Ý nghĩa |
| --- | --- | --- |
| Tiến trình dừng, lưu trữ còn nguyên | Khôi phục giao dịch theo cơ chế InnoDB, khởi động lại và quét việc dở. | Mục tiêu RPO = 0 áp dụng cho giao dịch đã xác nhận khi điều kiện độ bền còn đáp ứng. |
| Mất lưu trữ chính | Khôi phục bản đầy đủ, phát lại nhật ký giao dịch, phục hồi tệp và đối soát. | Mục tiêu RPO CSDL ≤ 15 phút, tệp ≤ 24 giờ, RTO ≤ 2 giờ cần đo khi diễn tập. |

RPO là khoảng dữ liệu có thể mất. RTO là thời gian mục tiêu để đưa nghiệp vụ về hoạt động. Hình vẽ các lịch sao lưu độc lập vì dữ liệu và tệp có khối lượng, tần suất thay đổi khác nhau.

#### Cơ chế 3. Giao dịch và đồng thời

Giao dịch trả lời **những thay đổi nào cùng thành công hoặc cùng hoàn tác**. Kiểm soát đồng thời trả lời **hai thao tác chen nhau thế nào để quy tắc vẫn đúng**.

<a id="dm-13"></a>

##### Hình 2.4.3a · Khung nhìn tĩnh giao dịch và đồng thời

[![Hình 2.4.3a · Khung nhìn tĩnh giao dịch và đồng thời](hinh-kien-truc/dm-13.png)](hinh-kien-truc/dm-13.png)

TransactionClient xác định thao tác cần bảo vệ. Bộ quản lý giao dịch thực hiện bắt đầu, xác nhận và hoàn tác. ResearchTopicDB và EvaluationDB chọn điểm khóa phù hợp. Ràng buộc duy nhất bảo vệ dữ liệu ngay cả khi có đường ghi khác. Phiên bản giúp phát hiện sửa trên dữ liệu cũ.

<a id="dm-14"></a>

##### Hình 2.4.3b · Khung nhìn động kích hoạt giao dịch

[![Hình 2.4.3b · Khung nhìn động kích hoạt giao dịch](hinh-kien-truc/dm-14.png)](hinh-kien-truc/dm-14.png)

Trong nhánh thành công, công việc được xác nhận thành một đơn vị. Trong nhánh lỗi cần hoàn tác, dữ liệu trung gian bị hủy. Nếu bế tắc được phép thử lại, bắt đầu giao dịch mới với số lần giới hạn để có thể đọc lại trạng thái.

<a id="dm-15"></a>

##### Hình 2.4.3c · Khung nhìn động xét duyệt hai sinh viên cho vị trí cuối

[![Hình 2.4.3c · Khung nhìn động xét duyệt hai sinh viên cho vị trí cuối](hinh-kien-truc/dm-15.png)](hinh-kien-truc/dm-15.png)

Giả sử đề tài còn đúng một suất. A khóa tài nguyên chung, đọc lại chỉ tiêu và duyệt. B chờ, rồi thấy đề tài đã đủ khi A xác nhận. Nếu A hoàn tác thì B có thể nhận suất. Khóa theo một thứ tự thống nhất giảm tình huống hai giao dịch giữ tài nguyên của nhau.

**Vì sao cần thêm StudentPeriodMembership?** Khóa đề tài bảo vệ chỉ tiêu của từng đề tài. Hai đề tài khác nhau vẫn có thể nhận cùng một sinh viên. Ràng buộc duy nhất theo sinh viên và đợt bảo vệ điều kiện thứ hai.

<a id="dm-16"></a>

##### Hình 2.4.3d · Nhập điểm nghiệm thu đồng thời

[![Hình 2.4.3d · Nhập điểm nghiệm thu đồng thời](hinh-kien-truc/dm-16.png)](hinh-kien-truc/dm-16.png)

Hai thành viên cuối cùng nộp phiếu riêng. Cả hai cần vào qua điểm điều phối của **cùng lượt chấm**. Người vào trước ghi phiếu và vẫn thấy thiếu. Người vào sau đọc được phiếu vừa xác nhận, thấy đủ phân công rồi chốt điểm. Khóa riêng từng phiếu có thể khiến cả hai cùng bỏ qua bước tổng hợp.

Nếu **hai tab sửa cùng một phiếu**, dùng phiên bản để phát hiện tab gửi sau đang sửa dữ liệu cũ. Khi phúc khảo, giữ phạm vi theo đơn và vòng để bảo toàn điểm gốc.

#### Cơ chế 4. Giao tiếp và thông báo

<a id="dm-17"></a>

##### Hình 2.4.4a · Khung nhìn tĩnh cơ chế giao tiếp

[![Hình 2.4.4a · Khung nhìn tĩnh cơ chế giao tiếp](hinh-kien-truc/dm-17.png)](hinh-kien-truc/dm-17.png)

Phân biệt **Notification** là nội dung, **NotificationRecipient** là trạng thái từng người và **OutboxEvent** là việc chuyển tin đang chờ. Người A mở thông báo mà người B chưa mở thì chỉ cập nhật bản ghi của A.

<a id="dm-18"></a>

##### Hình 2.4.4b · Khung nhìn động gửi thông báo

[![Hình 2.4.4b · Khung nhìn động gửi thông báo](hinh-kien-truc/dm-18.png)](hinh-kien-truc/dm-18.png)

1. Ghi thông báo và outbox cùng thay đổi nghiệp vụ.
2. Sau khi xác nhận, worker nhận việc và kiểm tra thông báo còn hiệu lực.
3. Chuyển qua SSE hoặc email, rồi cập nhật kết quả hoặc lịch thử lại.

**Nếu worker đã gửi rồi dừng?** Lần phục hồi có thể phát lại. Hộp thư web có thể nhận diện mục theo mã thông báo. Mức chống trùng của thư còn phụ thuộc phía chuyển và phía nhận.

#### Cơ chế 5. Tiến trình chạy ngầm

<a id="dm-19"></a>

##### Hình 2.4.5a · Khung nhìn tĩnh tiến trình chạy ngầm

[![Hình 2.4.5a · Khung nhìn tĩnh tiến trình chạy ngầm](hinh-kien-truc/dm-19.png)](hinh-kien-truc/dm-19.png)

**ScheduledJob** giữ loại việc, đối tượng, thời điểm và phiên bản. **TaskScheduler** phát hiện đến hạn. **ScheduledJobHandler** thực hiện quy tắc của loại việc. Ví dụ, nhắc hẹn chỉ đúng nghĩa khi cuộc hẹn vẫn còn hiệu lực.

<a id="dm-20"></a>

##### Hình 2.4.5b · Khung nhìn động thực thi công việc theo lịch

[![Hình 2.4.5b · Khung nhìn động thực thi công việc theo lịch](hinh-kien-truc/dm-20.png)](hinh-kien-truc/dm-20.png)

Dò ba chỗ trên hình **quét việc → nhận nguyên tử → kiểm tra lại rồi chạy**. Nếu lịch dời từ 10 giờ sang 11 giờ, bản việc lúc 10 giờ phải bị bỏ qua khi phiên bản lệch. Nếu máy dừng qua giờ hẹn, cơ chế khởi động tìm việc lỡ hoặc dở rồi kiểm tra điều kiện trước khi tiếp tục.

#### Cơ chế 6. Giao tiếp hệ thống ngoài

<a id="dm-21"></a>

##### Hình 2.4.6a · Khung nhìn tĩnh giao tiếp với hệ thống của trường

[![Hình 2.4.6a · Khung nhìn tĩnh giao tiếp với hệ thống của trường](hinh-kien-truc/dm-21.png)](hinh-kien-truc/dm-21.png)

UniversityClient gọi hợp đồng học vụ. Proxy tiếp nhận yêu cầu. Thành phần thích nghi đọc định dạng của Nhà trường và ánh xạ các trường chính thức. Khi phía Trường đổi cấu trúc phản hồi, sửa ở biên tích hợp giúp lớp hồ sơ tiếp tục dùng cùng cách gọi.

<a id="dm-22"></a>

##### Hình 2.4.6b · Khung nhìn tĩnh giao tiếp với hệ thống của khoa

[![Hình 2.4.6b · Khung nhìn tĩnh giao tiếp với hệ thống của khoa](hinh-kien-truc/dm-22.png)](hinh-kien-truc/dm-22.png)

FacultyClient yêu cầu chuyển kết quả đã chốt. **FacultySyncTask** giữ bản chụp và tình trạng chuyển. **FacultySyncWorker** thực hiện cuộc gọi mạng. Tách hai vai trò giúp đóng ca không phải đợi hệ thống Khoa trả lời.

<a id="dm-23"></a>

##### Hình 2.4.6c · Khung nhìn động truy xuất dữ liệu sinh viên

[![Hình 2.4.6c · Khung nhìn động truy xuất dữ liệu sinh viên](hinh-kien-truc/dm-23.png)](hinh-kien-truc/dm-23.png)

Theo mã sinh viên ra ngoài rồi theo dữ liệu học vụ về. Khi có kết quả hợp lệ, lớp hồ sơ chỉ cập nhật phần thuộc nguồn chính thức. Nếu nguồn ngoài chậm hoặc lỗi, giữ dữ liệu cục bộ. GPA bằng 0 là giá trị dữ liệu và cần được phân biệt với không lấy được dữ liệu.

<a id="dm-24"></a>

##### Hình 2.4.6d · Khung nhìn động đồng bộ dữ liệu sang khoa

[![Hình 2.4.6d · Khung nhìn động đồng bộ dữ liệu sang khoa](hinh-kien-truc/dm-24.png)](hinh-kien-truc/dm-24.png)

Đặt mốc xác nhận giữa hai đoạn. Trước mốc đó, chốt ca và lưu nhiệm vụ trong một giao dịch. Sau mốc đó, worker gọi Khoa. Lỗi tạm thời có thể thử lại với cùng bản chụp và cùng mã chống trùng. Lỗi hợp đồng cần được ghi nhận để xử lý.

#### Cơ chế 7. Ghi nhật ký

<a id="dm-25"></a>

##### Hình 2.4.7a · Khung nhìn tĩnh cơ chế ghi nhật ký

[![Hình 2.4.7a · Khung nhìn tĩnh cơ chế ghi nhật ký](hinh-kien-truc/dm-25.png)](hinh-kien-truc/dm-25.png)

**AuditEvent** mô tả sự kiện. **AuditLog** giữ bằng chứng. **AuditLogFilter** là điều kiện đọc. Giao diện ghi và đọc chung ở một đầu mối để chuẩn hóa tác nhân, đối tượng và thay đổi. Việc che điểm áp dụng trên dữ liệu trả về.

<a id="dm-26"></a>

##### Hình 2.4.7b · Khung nhìn động cơ chế ghi nhật ký

[![Hình 2.4.7b · Khung nhìn động cơ chế ghi nhật ký](hinh-kien-truc/dm-26.png)](hinh-kien-truc/dm-26.png)

| Nhánh | Cách giữ dấu vết |
| --- | --- |
| Thay đổi nghiệp vụ thành công | Ghi nhật ký trong giao dịch chính. Nếu đổi điểm bị hoàn tác, bằng chứng thành công cũng phải hoàn tác. |
| Yêu cầu bị từ chối | Dùng giao dịch độc lập để dấu vết từ chối còn lại khi luồng chính thất bại. |
| Tra cứu | Kiểm tra quyền, lọc kết quả và che trường điểm trên bản đọc. |

#### Cơ chế 8. Phân tán

<a id="dm-27"></a>

##### Hình 2.4.8a · Khung nhìn tĩnh cơ chế phân tán

[![Hình 2.4.8a · Khung nhìn tĩnh cơ chế phân tán](hinh-kien-truc/dm-27.png)](hinh-kien-truc/dm-27.png)

**WebClient** đại diện màn hình. **WebApiEndpoint** tiếp nhận và chuyển hợp đồng mạng. **ApplicationManager** điều phối nghiệp vụ. **RequestDTO** và **ResponseDTO** chọn trường truyền qua mạng. Một biểu mẫu chấm gửi điểm đề nghị, còn danh tính người chấm đến từ phiên đã được kiểm tra.

<a id="dm-28"></a>

##### Hình 2.4.8b · Khung nhìn động cơ chế phân tán

[![Hình 2.4.8b · Khung nhìn động cơ chế phân tán](hinh-kien-truc/dm-28.png)](hinh-kien-truc/dm-28.png)

Hình có hai đường. **Fetch** phục vụ thao tác cần phản hồi như duyệt đơn. **EventSource** nhận sự kiện do máy chủ đẩy qua SSE. Sau rớt kết nối, trình duyệt nối lại và dùng đường đọc để bù thông báo. Nếu mất phản hồi của lệnh ghi, cần tra kết quả đã lưu hoặc gửi lại cùng định danh khi thao tác hỗ trợ chống lặp.

### 2.3. Mẫu thiết kế và Pattern Binding

Pattern Binding là bảng gắn vai trò trong một cơ chế vào phần tử cụ thể của dự án. Ví dụ, ReportTrackingManager là **FileClient** khi nộp bài và **AuditClient** khi ghi dấu vết. Một lớp có thể thực hiện nhiều vai trò.

| Cơ chế | Mẫu hoặc kỹ thuật chính | Nhớ bằng một ví dụ |
| --- | --- | --- |
| Bảo mật | Bộ lọc truy cập, RBAC, kiểm tra quyền đối tượng | WebSecurity xác định phiên. SecuredOperation kiểm tra quyền trên báo cáo cụ thể. |
| Lưu trữ | Repository, Data Mapper, Unit of Work | DBClass ứng với các lớp truy xuất như UserDB. Mô hình miền giữ hành vi và danh tính. |
| Giao dịch | Ranh giới giao dịch, khóa bi quan, kiểm tra phiên bản | ResearchTopicDB phối hợp khóa khi tranh suất. EvaluationRecord giữ phiên bản phiếu. |
| Giao tiếp | Transactional Outbox, bên phát và worker | NotificationSystem lưu ý định. NotificationWorker mới chuyển đi. |
| Việc nền | Lập lịch bền vững, scheduler–worker | JobClient đặt việc. ScheduledJobHandler kiểm tra việc còn hợp lệ. |
| Hệ thống ngoài | Proxy, Adapter, thử lại bền vững | StudentProfileManager đọc học vụ. Worker Khoa gửi lại bản chụp đã chốt. |
| Nhật ký | Nhật ký ghi nối tiếp, che dữ liệu khi đọc | AuditClient dùng một hợp đồng ghi. Quản trị xem bản đã che điểm. |
| Phân tán | Thin Client, Web API, DTO, đẩy và đọc bù | 21 Form/View đóng vai WebClient. Controller thuộc gói Web API nhận dữ liệu mạng. |

### 2.4. Ba khung nhìn kiến trúc trong DM

<a id="dm-29"></a>

#### Hình 3.1 · Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc

[![Hình 3.1 · Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc](hinh-kien-truc/dm-29.png)](hinh-kien-truc/dm-29.png)

Đọc bốn tầng từ trên xuống bằng ví dụ chấm điểm. Màn hình thu điểm. Application xác minh phân công. Business Services biểu diễn phiếu và cung cấp truy xuất. Middleware thực hiện bảo mật và giao dịch.

<a id="dm-30"></a>

#### Hình 3.2 · Biểu đồ phụ thuộc giữa các gói (Package Dependencies Diagram)

[![Hình 3.2 · Biểu đồ phụ thuộc giữa các gói (Package Dependencies Diagram)](hinh-kien-truc/dm-30.png)](hinh-kien-truc/dm-30.png)

Theo mũi tên từ nhóm hoạt động đến Domain, Persistence hoặc hợp đồng hệ thống con. Hình phân tán sẽ bổ sung Web API và hạ tầng truyền tin để thấy biên mạng nằm ở đâu. [DA 2.3a và 2.3b](#da-3)

<a id="dm-31"></a>

#### Hình 4.1 · Khung nhìn tiến trình

[![Hình 4.1 · Khung nhìn tiến trình](hinh-kien-truc/dm-31.png)](hinh-kien-truc/dm-31.png)

Cùng một ứng dụng chứa luồng nhận yêu cầu, lập lịch và xử lý nền. Bản ghi bền vững nối hai lượt thực thi có thể cách xa nhau. Chẳng hạn, một thao tác đặt lịch kết thúc hôm nay, còn worker nhắc vào ngày mai.

<a id="dm-32"></a>

#### Hình 5.1 · Khung nhìn triển khai

[![Hình 5.1 · Khung nhìn triển khai](hinh-kien-truc/dm-32.png)](hinh-kien-truc/dm-32.png)

Đặt từng tiến trình lên nút của nó. Máy ứng dụng gọi MySQL và bộ quét. Trình duyệt trao đổi qua HTTPS. Bản sao nằm trong miền sự cố độc lập. Theo chú giải, đường truyền mạng và đường truy cập tài nguyên lưu trữ có ý nghĩa riêng. [DA 2.1](#da-1)

<a id="ra"></a>

## Phần 3. Mô tả kiến trúc thực thi (RA)

### 3.1. Vì sao có sáu tiến trình và ba nhóm luồng?

| Vai trò tiến trình | Trách nhiệm và thời điểm hoạt động |
| --- | --- |
| ClientBrowserProcess | Chạy Form/View của sinh viên, giảng viên, hội đồng và người điều phối. Một người có thể mở nhiều tab. |
| AdminBrowserProcess | Biểu diễn ngữ cảnh tác vụ quản trị. Hai ngữ cảnh trình duyệt có thể dùng cùng công nghệ nhưng có phạm vi quyền khác nhau. |
| ApplicationServerProcess | Nhận yêu cầu, chạy các lớp ứng dụng và điều phối việc nền trong cấu hình một máy ứng dụng. |
| MySQLServerProcess | Lưu dữ liệu, giữ khóa và xác nhận giao dịch. Có vòng đời độc lập với ứng dụng. |
| ClamAVProcess | Nhận tệp cần quét và trả kết quả. Lỗi quét được xử lý ở biên an toàn tệp. |
| BackupProcess | Chạy theo lịch sao lưu độc lập và kết thúc từng lượt sau khi ghi kết quả. |

| Nhóm luồng trong ApplicationServerProcess | Ai kích hoạt? | Vì sao cần riêng? |
| --- | --- | --- |
| HttpRequestThread | Yêu cầu của người dùng | Cần trả phản hồi khi quyết định đã có. Ví dụ, kết quả quét là điều kiện của việc công nhận tệp. |
| TaskSchedulerThread | Đồng hồ và lịch đã lưu | Cần tìm việc đến hạn mà không giữ luồng để chờ gửi thư hay gọi Khoa. |
| AsyncWorkerThread | Việc đã sẵn sàng | Có thể chạy sau yêu cầu gốc, lưu kết quả và thử lại khi lỗi tạm thời. |

**Phân biệt bằng một ví dụ.** ScheduledJob là bản ghi nhắc hẹn. ScheduledJobHandler là thành phần xử lý bản ghi ấy. AsyncWorkerThread là luồng được cấp để chạy handler. Bản ghi có thể tồn tại qua nhiều lần khởi động. Luồng kết thúc lượt việc rồi được tái sử dụng.

### 3.2. Cách đọc 19 lát cắt ca sử dụng

Hình thoi đặc chỉ phía tiến trình chứa các thể hiện phần tử. Bội số **1..*** thể hiện ít nhất một thể hiện theo mô hình. **0..*** cho phép chưa có hoặc có nhiều. Mũi tên **invokes** biểu diễn lời gọi logic. Nhãn HTTPS, JDBC hoặc clamd chỉ đường giao tiếp thực tế. Hình lát cắt tập trung vào phần đang tham gia ca sử dụng.

| Nhóm | Mở ca sử dụng |
| --- | --- |
| Đăng nhập và sinh viên | [2.1 Đăng nhập](#ra-1) · [2.2 Tra cứu](#ra-2) · [2.3 Hồ sơ](#ra-3) · [2.4 Đăng ký](#ra-4) · [2.5 Nộp bài](#ra-5) · [2.6 Khiếu nại điểm](#ra-6) |
| Đề tài và đánh giá | [2.7 Đề xuất](#ra-7) · [2.8 Duyệt sinh viên](#ra-8) · [2.9 Theo dõi báo cáo](#ra-9) · [2.10 Duyệt đề tài](#ra-10) · [2.11 Đánh giá](#ra-11) · [2.12 Phúc khảo](#ra-12) |
| Điều phối và quản trị | [2.13 Lịch đợt](#ra-13) · [2.14 Phân công](#ra-14) · [2.15 Ca đăng ký](#ra-15) · [2.16 Đặt hẹn](#ra-16) · [2.17 Hướng dẫn](#ra-17) · [2.18 Quản lý hẹn](#ra-18) · [2.19 Người dùng](#ra-19) |

| Dạng lát cắt | Hình nên xem trước | Câu hỏi để phân biệt |
| --- | --- | --- |
| Đọc đồng bộ | 2.2 Tra cứu | Cần chờ truy vấn nào để hiển thị? |
| Ghi và chuyển tin | 2.8 Duyệt sinh viên | Việc nào chốt trong giao dịch? Việc nào đợi sau đó? |
| Quét tệp | 2.5 Nộp báo cáo | Lúc nào đủ căn cứ công nhận đã nộp? |
| Việc có lịch | 2.18 Quản lý cuộc hẹn | Khi giờ hẹn đổi, ai phát hiện việc nhắc cũ? |
| Quản trị | 2.15 Quản lý ca, 2.19 Quản lý người dùng | Hành động ảnh hưởng tới công việc đang chờ hoặc phiên nào? |

<a id="ra-1"></a>

#### Hình 2.1 · Đăng nhập

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.1 · Đăng nhập](hinh-kien-truc/ra-1.png)](hinh-kien-truc/ra-1.png)

</details>

**Nhìn vào HttpRequestThread.** AuthenticationManager điều phối, AuthenticationProvider kiểm tra tài khoản nội bộ qua UserDB. Cấp phiên cần kết quả ngay. Cảnh báo bảo mật có thể chuyển sau qua worker, để người dùng không phải chờ kênh thư.

<a id="ra-2"></a>

#### Hình 2.2 · Tra cứu đề tài

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.2 · Tra cứu đề tài](hinh-kien-truc/ra-2.png)](hinh-kien-truc/ra-2.png)

</details>

**Đường chính là đọc.** TopicSearchForm gửi điều kiện lọc. TopicCatalogManager đọc danh mục qua kho nội bộ. Chỉ tiêu hiển thị là giá trị tại lúc đọc. Khi đăng ký ở hình sau, máy chủ cần kiểm tra lại.

<a id="ra-3"></a>

#### Hình 2.3 · Quản lý hồ sơ cá nhân

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.3 · Quản lý hồ sơ cá nhân](hinh-kien-truc/ra-3.png)](hinh-kien-truc/ra-3.png)

</details>

**Ba thao tác có ba nhu cầu.** Đọc hồ sơ dùng CSDL nội bộ. Đồng bộ học vụ gọi Nhà trường. Thay CV dùng bộ quét. Khi Nhà trường gián đoạn, chỉ nhánh lấy học vụ mới mất nguồn dữ liệu.

<a id="ra-4"></a>

#### Hình 2.4 · Đăng ký đề tài

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.4 · Đăng ký đề tài](hinh-kien-truc/ra-4.png)](hinh-kien-truc/ra-4.png)

</details>

**Điểm cần chỉ là biên ghi đơn.** TopicRegistrationManager kiểm tra điều kiện đăng ký và lưu ý định của sinh viên. Nếu người dùng gửi lại cùng yêu cầu sau mất phản hồi, phải phân biệt với lần nộp mới. Đơn chờ khác tư cách thành viên đã duyệt.

<a id="ra-5"></a>

#### Hình 2.5 · Nộp báo cáo

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.5 · Nộp báo cáo](hinh-kien-truc/ra-5.png)](hinh-kien-truc/ra-5.png)

</details>

**Dừng ở đường sang ClamAVProcess.** Luồng yêu cầu cần kết quả quét để công nhận bài. Sau khi lưu bền vững, worker có thể báo cho người hướng dẫn. Thời điểm xác nhận nộp và thời điểm giảng viên nhận tin có thể khác nhau.

<a id="ra-6"></a>

#### Hình 2.6 · Khiếu nại điểm

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.6 · Khiếu nại điểm](hinh-kien-truc/ra-6.png)](hinh-kien-truc/ra-6.png)

</details>

**Tách tiếp nhận và xét đơn.** GradeAppealManager kiểm tra tư cách, hạn và kết quả bị khiếu nại. Minh chứng đi qua quét tệp. Hội đồng xử lý sau khi đơn đã có định danh và trạng thái. Kết nối của sinh viên có thể đóng sau khi nhận biên nhận.

<a id="ra-7"></a>

#### Hình 2.7 · Đề xuất đề tài nghiên cứu

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.7 · Đề xuất đề tài nghiên cứu](hinh-kien-truc/ra-7.png)](hinh-kien-truc/ra-7.png)

</details>

**Xác nhận đề xuất trước, xét duyệt sau.** TopicCatalogManager tạo đề xuất thuộc người hướng dẫn. Nếu có tài liệu thì qua bộ quét. Hội đồng sẽ ra quyết định trong một yêu cầu khác. Hai tác nhân để lại hai dấu vết riêng.

<a id="ra-8"></a>

#### Hình 2.8 · Phê duyệt sinh viên

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.8 · Phê duyệt sinh viên](hinh-kien-truc/ra-8.png)](hinh-kien-truc/ra-8.png)

</details>

**Tìm tài nguyên chung giữa hai yêu cầu.** Hai lượt duyệt khác nhau có thể được gửi gần như cùng lúc. Hai đơn khác nhau vẫn tranh cùng chỉ tiêu. TopicRegistrationManager cần đọc lại dưới khóa trước khi xác nhận. Thông báo đến sau quyết định. [DM 2.4.3c](#dm-15)

<a id="ra-9"></a>

#### Hình 2.9 · Theo dõi báo cáo

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.9 · Theo dõi báo cáo](hinh-kien-truc/ra-9.png)](hinh-kien-truc/ra-9.png)

</details>

**Đọc danh sách, lấy tệp và chấm là ba lượt xử lý.** ReportTrackingManager dùng siêu dữ liệu để dựng danh sách. Khi lấy nội dung cần kiểm tra quyền đối với tệp và báo cáo. Khi ghi điểm quá trình, cần kiểm tra bài và đề tài vẫn ở trạng thái được chấm.

<a id="ra-10"></a>

#### Hình 2.10 · Phê duyệt đề tài

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.10 · Phê duyệt đề tài](hinh-kien-truc/ra-10.png)](hinh-kien-truc/ra-10.png)

</details>

**Đối tượng được duyệt là đề tài.** CouncilEvaluationManager xác minh tư cách và trạng thái đang chờ. Trang mở từ trước có thể còn nút duyệt. Quyết định phải dựa dữ liệu hiện hành, sau đó mới báo cho người đề xuất.

<a id="ra-11"></a>

#### Hình 2.11 · Đánh giá đề tài

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.11 · Đánh giá đề tài](hinh-kien-truc/ra-11.png)](hinh-kien-truc/ra-11.png)

</details>

**Mỗi thành viên có một phiếu trong phạm vi phân công.** Nhiều luồng HTTP có thể cùng xử lý. Điểm điều phối lượt chấm bảo vệ việc tổng hợp đủ phiếu. Phiên bản phiếu bảo vệ trường hợp hai cửa sổ sửa cùng một bản. [DM 2.4.3d](#dm-16)

<a id="ra-12"></a>

#### Hình 2.12 · Phúc khảo

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.12 · Phúc khảo](hinh-kien-truc/ra-12.png)](hinh-kien-truc/ra-12.png)

</details>

**Theo phạm vi đơn phúc khảo.** GradeAppealManager làm việc với đơn và các phiếu của vòng xét lại. Cùng một đề tài có thể có điểm gốc và điểm xét lại. Dữ liệu cần giữ đủ hai căn cứ để giải trình.

<a id="ra-13"></a>

#### Hình 2.13 · Lên lịch trình các đợt NCKH

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.13 · Lên lịch trình các đợt NCKH](hinh-kien-truc/ra-13.png)](hinh-kien-truc/ra-13.png)

</details>

**Hai thời điểm thực thi.** HttpRequestThread phục vụ lúc công bố kế hoạch đợt. TaskSchedulerThread và worker phục vụ lúc mốc đến hạn. Nếu mốc đã đổi, việc cũ cần được đối chiếu trước khi mở hoặc đóng giai đoạn.

<a id="ra-14"></a>

#### Hình 2.14 · Phân công hội đồng

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.14 · Phân công hội đồng](hinh-kien-truc/ra-14.png)](hinh-kien-truc/ra-14.png)

</details>

**Phân công tạo căn cứ chấm.** ScheduleAndCouncilManager xác định thành viên, đề tài và loại hội đồng. Vai trò hội đồng cho biết nhóm chức năng. Phân công cho biết đề tài nào thuộc phạm vi của người đó.

<a id="ra-15"></a>

#### Hình 2.15 · Quản lý ca đăng ký

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.15 · Quản lý ca đăng ký](hinh-kien-truc/ra-15.png)](hinh-kien-truc/ra-15.png)

</details>

**Đọc đường quản trị rồi đường theo lịch.** Lượt đầu đặt hoặc đổi thời gian ca. Lượt nền thực thi mở hoặc đóng. Khi đóng, chốt danh sách và lưu nhiệm vụ chuyển Khoa. Worker gửi sang Khoa sau xác nhận. [DA 2.2.3.2](#da-6)

<a id="ra-16"></a>

#### Hình 2.16 · Đặt lịch hẹn

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.16 · Đặt lịch hẹn](hinh-kien-truc/ra-16.png)](hinh-kien-truc/ra-16.png)

</details>

**Kết quả ban đầu là yêu cầu chờ.** AppointmentCoordinator kiểm tra quan hệ hướng dẫn và khoảng giờ. Xem khung rảnh trước đó chưa giữ được chỗ. Giảng viên sẽ phản hồi ở ca sử dụng kế tiếp.

<a id="ra-17"></a>

#### Hình 2.17 · Quản lý đề tài hướng dẫn

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.17 · Quản lý đề tài hướng dẫn](hinh-kien-truc/ra-17.png)](hinh-kien-truc/ra-17.png)

</details>

**Người sửa phải còn quyền trên đề tài.** TopicCatalogManager kiểm tra người hướng dẫn và trạng thái trước khi cập nhật. Nếu đề tài vừa được duyệt, một số trường cốt lõi có thể đã khóa dù màn hình cũ vẫn mở.

<a id="ra-18"></a>

#### Hình 2.18 · Quản lý lịch hẹn

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.18 · Quản lý lịch hẹn](hinh-kien-truc/ra-18.png)](hinh-kien-truc/ra-18.png)

</details>

**Một quyết định lúc này, một lời nhắc về sau.** Xác nhận lịch có thể tạo việc nhắc. Khi hủy hoặc đổi giờ, worker cần đọc lại trạng thái và phiên bản sát thời điểm gửi. Nếu đã gửi, việc thay đổi lịch có thể cần thông báo tiếp theo.

<a id="ra-19"></a>

#### Hình 2.19 · Quản lý người dùng

<details>
<summary>Xem sơ đồ tiến trình</summary>

[![Hình 2.19 · Quản lý người dùng](hinh-kien-truc/ra-19.png)](hinh-kien-truc/ra-19.png)

</details>

**Thay quyền phải tác động đến phiên đang mở.** UserAccountManager quản lý khóa và vai trò. Sau khi thay đổi bền vững, phiên liên quan cần bị thu hồi hoặc kiểm tra lại. Nhật ký giữ rõ người quản trị thao tác và tài khoản đích.

### 3.3. Biểu đồ tổng hợp, vòng đời và bảng ánh xạ

<a id="ra-20"></a>

#### Hình 3.1.1 · Tổng quan tiến trình và luồng

[![Hình 3.1.1 · Tổng quan tiến trình và luồng](hinh-kien-truc/ra-20.png)](hinh-kien-truc/ra-20.png)

Đọc từ khung chứa tiến trình ứng dụng tới ba nhóm luồng. Lần theo đường **dispatches** từ lập lịch sang worker. Bội số của luồng mô tả cấu trúc trong cấu hình mô hình. Năng lực phục vụ cần biết số luồng cấu hình, tài nguyên và thời gian chờ.

<a id="ra-21"></a>

#### Hình 3.1.2 · Phân bổ các phần tử thiết kế tiêu biểu

[![Hình 3.1.2 · Phân bổ các phần tử thiết kế tiêu biểu](hinh-kien-truc/ra-21.png)](hinh-kien-truc/ra-21.png)

Chọn **AuthenticationManager** rồi tìm ngữ cảnh xử lý yêu cầu. Chọn **FacultySyncWorker** rồi tìm ngữ cảnh nền. Bảng ánh xạ giúp nhìn ra nơi mỗi phần tử chạy. Dữ liệu theo yêu cầu, như người gọi, phải đi qua ngữ cảnh riêng để nhiều lượt dùng chung dịch vụ an toàn.

<a id="ra-22"></a>

#### Hình 3.3.2 · Trình tự khởi tạo kiến trúc

[![Hình 3.3.2 · Trình tự khởi tạo kiến trúc](hinh-kien-truc/ra-22.png)](hinh-kien-truc/ra-22.png)

Theo trình tự **hạ tầng sẵn sàng → ứng dụng khởi động → phục hồi công việc → nhận xử lý bình thường**. Sau khi khởi động lại, việc đã lưu từ trước cần được kiểm tra cùng tình trạng hiện hành.

<a id="ra-23"></a>

#### Hình 3.3.3 · Biểu đồ vòng đời ngữ cảnh web và xử lý request

[![Hình 3.3.3 · Biểu đồ vòng đời ngữ cảnh web và xử lý request](hinh-kien-truc/ra-23.png)](hinh-kien-truc/ra-23.png)

Một trang có thể mở hàng giờ, gửi nhiều yêu cầu. Phiên có thể hết hạn khi trang còn mở. Luồng xử lý chỉ giữ ngữ cảnh của một lượt rồi quay lại pool. Vì thế mỗi yêu cầu cần căn cứ phiên hiện hành.

<a id="ra-24"></a>

#### Hình 3.3.4 · Vòng đời công việc nền

[![Hình 3.3.4 · Vòng đời công việc nền](hinh-kien-truc/ra-24.png)](hinh-kien-truc/ra-24.png)

Khoảng cần chú ý là **đã nhận việc nhưng chưa ghi kết quả**. Nếu dừng ở đây, lần phục hồi phải nhận ra bản ghi dở và kiểm tra việc đã tạo tác động tới đâu. Đọc lại dữ liệu và nhận nguyên tử giúp hạn chế tác động trùng.

<a id="ra-25"></a>

#### Hình 3.3.6 · Vòng đời tác vụ sao lưu

[![Hình 3.3.6 · Vòng đời tác vụ sao lưu](hinh-kien-truc/ra-25.png)](hinh-kien-truc/ra-25.png)

Một lượt sao lưu có thời điểm bắt đầu, kiểm tra kết quả và ghi thành công hoặc lỗi. Để kiểm chứng phục hồi, thử đưa bản sao lên môi trường độc lập và mở tệp từ bản ghi nghiệp vụ. Thời gian sao lưu và thời gian khôi phục là hai đại lượng riêng.

<a id="da"></a>

## Phần 4. Mô tả kiến trúc phân tán (DA)

### 4.1. Vì sao đặt các tiến trình lên những nút này?

<a id="da-1"></a>

#### Hình 2.1 · Biểu đồ mô hình triển khai

[![Hình 2.1 · Biểu đồ mô hình triển khai](hinh-kien-truc/da-1.png)](hinh-kien-truc/da-1.png)

| Nơi đặt | Đọc trên hình | Vì sao đặt ở đó? |
| --- | --- | --- |
| Thiết bị người dùng và máy quản trị | Trình duyệt đi vào Application Server qua HTTPS và nhận SSE. | Cùng dùng một điểm vào, phân quyền ở máy chủ theo phiên và thao tác. |
| Máy ứng dụng | Chạy lớp điều phối, miền, truy xuất và hệ thống con. | Nhiều phần tử cộng tác trong một lần xử lý. Gọi nội bộ giữ được giao dịch cục bộ. |
| Bộ quét và kho tệp | Cùng phân vùng ứng dụng. App gọi bộ quét và truy cập tệp qua đường nội bộ. | Quét cần kết quả trước khi công nhận tệp. Kho giữ nội dung bền vững và được truy cập qua kiểm tra quyền. |
| Máy cơ sở dữ liệu | MySQL ở nút riêng, nối qua JDBC trong mạng nội bộ. | Tách tải lưu trữ và giới hạn đường vào CSDL. |
| Máy và kho sao lưu | Một miền sự cố độc lập. | Nếu thiết bị chính hỏng, bản sao ở miền khác còn khả năng phục hồi. |
| Hệ thống bên ngoài | Trường cung cấp học vụ, Khoa nhận kết quả, máy thư chuyển email, nguồn mẫu cập nhật bộ quét. | Từng kết nối có phạm vi dữ liệu và chế độ lỗi riêng. |

**Nút, môi trường chạy và kho lưu trữ khác nhau thế nào?** Nút cung cấp tài nguyên, môi trường chạy chứa phần mềm đang thực thi, kho lưu trữ giữ dữ liệu. Ví dụ, tách bộ quét thành tiến trình riêng vẫn có thể đặt nó trên cùng máy vật lý với ứng dụng. Khi máy đó hỏng, hai tiến trình có thể dừng cùng lúc.

### 4.2. Từ cơ chế phân tán đến các gói và lớp

<a id="da-2"></a>

#### Hình 2.2 · Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc

[![Hình 2.2 · Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc](hinh-kien-truc/da-2.png)](hinh-kien-truc/da-2.png)

Hình chia **Client Side** và **Server Side**. Presentation chạy trong trình duyệt. Ba tầng còn lại chạy phía máy chủ. Mũi tên từ trình duyệt là hợp đồng HTTP. Quyết định nghiệp vụ, giao dịch và quyền vẫn được xử lý tập trung ở máy chủ.

<a id="da-3"></a>

#### Hình 2.3a · Các gói chính và điểm giao tiếp Web API

[![Hình 2.3a · Các gói chính và điểm giao tiếp Web API](hinh-kien-truc/da-3.png)](hinh-kien-truc/da-3.png)

Theo một lệnh duyệt đi qua **Form → Web API → nhóm hoạt động**. Form nhận ý định và hiển thị kết quả. Web API đổi dữ liệu qua mạng sang lời gọi nội bộ. Lớp điều phối dùng trạng thái mới nhất để quyết định. DTO phản hồi chọn dữ liệu cần hiển thị, thay vì đưa cả mô hình đối tượng ra mạng.

<a id="da-4"></a>

#### Hình 2.3b · Phụ thuộc gói hỗ trợ cơ chế phân tán

[![Hình 2.3b · Phụ thuộc gói hỗ trợ cơ chế phân tán](hinh-kien-truc/da-4.png)](hinh-kien-truc/da-4.png)

Đọc từng phụ thuộc xuống Middleware theo nhu cầu. Web API dùng truyền tin, JSON và bảo mật. Persistence dùng ORM và driver. Dịch vụ nền dùng lập lịch và thực thi bất đồng bộ. Tích hợp Khoa dùng HTTP client. Dịch vụ tệp dùng bộ quét và kho tệp. Đặt các nhóm khả năng này phía hạ tầng để đổi cách truyền hoặc kết nối tại nơi phụ thuộc trực tiếp.

**Vì sao dùng HTTPS/JSON, multipart và SSE?** Các biểu mẫu cần đường yêu cầu–phản hồi dễ dùng từ trình duyệt. Tệp cần kênh tải dữ liệu nhị phân. Thông báo chủ yếu theo chiều máy chủ tới người dùng, nên SSE phù hợp với phần đẩy. Một kết nối SSE kéo dài vẫn cần kiểm soát phiên và phục hồi khi rớt mạng.

### 4.3. Ba biểu đồ động qua biên mạng

<a id="da-5"></a>

#### Hình 2.2.3.1 · Xác thực đăng nhập qua Web API

[![Hình 2.2.3.1 · Xác thực đăng nhập qua Web API](hinh-kien-truc/da-5.png)](hinh-kien-truc/da-5.png)

1. Trình duyệt gửi thông tin đăng nhập tới điểm vào Web API qua HTTPS.
2. Trong máy ứng dụng, lớp xác thực dùng nguồn tài khoản nội bộ. Nhánh đang khóa hoặc thất bại trả lỗi chung và ghi sự kiện theo chính sách.
3. Khi hợp lệ, máy chủ cấp phiên. Phản hồi mang cookie phiên. Nếu phản hồi mất, trình duyệt có thể vẫn hiện trang đăng nhập dù phía máy chủ đã tạo phiên.

**Cách phân biệt hai hình đăng nhập.** DM 2.4.1b nhấn vào kiểm tra thông tin và nhánh thất bại. DA 2.2.3.1 đặt thêm điểm vào Web API và ranh giới mạng. [DM 2.4.1b](#dm-2)

<a id="da-6"></a>

#### Hình 2.2.3.2 · Đồng bộ dữ liệu sang Khoa sau khi đóng ca

[![Hình 2.2.3.2 · Đồng bộ dữ liệu sang Khoa sau khi đóng ca](hinh-kien-truc/da-6.png)](hinh-kien-truc/da-6.png)

- **Trước xác nhận.** ScheduledJobHandler chốt ca, lưu bản chụp và FacultySyncTask cùng giao dịch. Nếu hoàn tác, ca và yêu cầu chuyển phải nhất quán.
- **Sau xác nhận.** FacultySyncWorker nhận việc trong giao dịch ngắn, sau đó gọi Khoa qua mạng. Lỗi tạm thời được thử lại theo lịch.
- **Khi phía Khoa đã ghi nhưng mất phản hồi.** Gửi lại đúng bản chụp và mã ổn định. Việc chặn trùng ở đích cần API Khoa nhận diện cùng mã.

<a id="da-7"></a>

#### Hình 2.2.3.3 · Phân phối thông báo và khôi phục kết nối SSE

[![Hình 2.2.3.3 · Phân phối thông báo và khôi phục kết nối SSE](hinh-kien-truc/da-7.png)](hinh-kien-truc/da-7.png)

Hình có ba đoạn **mở kênh → phát thông báo → kết nối lại**. Khi mở, máy chủ kiểm tra phiên. Sau khi nghiệp vụ được xác nhận, worker chuyển thông báo vào kênh phù hợp. Nếu mạng rớt, trình duyệt nối lại và tra các thông báo bị lỡ từ dữ liệu bền vững, rồi nhận diện mục trùng theo mã thông báo.

**Vì sao cần cả hai đường?** SSE giảm thời gian người dùng chờ biết có thay đổi. Đường đọc bù giúp phục hồi phần mất trong lúc kênh đẩy bị ngắt.

### 4.4. Chế độ lỗi, mục tiêu phục hồi và giới hạn mở rộng

| Nếu xảy ra | Cách thiết kế ứng xử |
| --- | --- |
| Mất phản hồi ngay sau một thao tác ghi | Tra lại kết quả. Nếu hỗ trợ chống lặp, gửi lại cùng định danh yêu cầu. |
| Ứng dụng hoặc CSDL gián đoạn khi đang ghi | Chỉ công nhận giao dịch đã xác nhận. Khi chạy lại, tìm công việc nền dở. |
| Nhà trường chậm hoặc lỗi | Giữ hồ sơ cục bộ hiện hành. Đăng nhập tiếp tục dựa trên tài khoản nội bộ. |
| Khoa hoặc máy thư lỗi | Giữ bản việc và trạng thái chuyển để thử lại ngoài khóa nghiệp vụ. |
| Bộ quét lỗi | Dừng công nhận tệp ở biên kiểm tra. |
| Phiên hết hạn hoặc bị thu hồi | Kiểm tra lại quyền khi có yêu cầu và đóng kết nối đẩy không còn hiệu lực. |
| Mất lưu trữ chính | Khôi phục CSDL và tệp từ bản sao độc lập, rồi đối soát. |

**500 CCU là gì?** Đây là mục tiêu số người dùng đồng thời. Nhiều người đang đọc trang, một số đang giữ kết nối đẩy, một số đang ghi dữ liệu. Tải thực tế phụ thuộc tốc độ yêu cầu, dung lượng tệp và thời gian chờ khóa. Cần kiểm thử tải theo kịch bản đại diện. Mục tiêu RPO và RTO cần diễn tập phục hồi. [DM 2.4.2g](#dm-12)

**Nếu triển khai hai bản sao ứng dụng?** Cần chia sẻ hoặc đồng bộ hiệu lực phiên, chuyển sự kiện tới đúng máy giữ kết nối SSE, phối hợp nhận việc nền và chia sẻ kho tệp. Một bản sao vừa khởi động phải phân biệt việc bị bỏ dở với việc bản sao khác đang xử lý.

<a id="bao-ve"></a>

## Phần 5. Kịch bản liên thông, câu hỏi phản biện và rà soát

### 5.1. Kịch bản nói khoảng hai phút

> “Em lấy tình huống ca đăng ký đóng lúc 10 giờ. Tại IDE, RegistrationShiftManager yêu cầu lập lịch qua giao diện hệ thống con. Việc đóng ca có thể diễn ra sau khi quản trị viên đã thoát trang.
>
> Tại DM, lớp lập lịch ghi ScheduledJob với đối tượng và phiên bản. Khi đến hạn, worker đọc lại trạng thái. Nếu ca đã dời sang 11 giờ thì lượt 10 giờ bị bỏ qua.
>
> Tại RA, luồng lập lịch phát hiện đến hạn và chuyển việc cho worker. Worker chốt ca và lưu tác vụ chuyển dữ liệu trong cùng giao dịch. Khi giao dịch đã xác nhận, một lượt nền mới gọi Khoa.
>
> Tại DA, chốt ca nằm ở MySQL nội bộ, còn chuyển kết quả đi qua mạng sang Khoa. Nếu Khoa chưa trả lời, ca vẫn đã đóng và lần chuyển có thể theo dõi. Nếu cần gửi lại, worker giữ đúng bản chụp và mã của lần chuyển đó.”

Thứ tự mở hình khi nói. [IDE 2.5.1](#ide-5) → [DM 2.4.5b](#dm-20) → [RA 3.3.4](#ra-24) → [DA 2.2.3.2](#da-6)

### 5.2. Câu hỏi phản biện và hướng trả lời

**Vì sao sáu subsystem nhưng chỉ có một tiến trình ứng dụng?** Subsystem nhóm năng lực theo hợp đồng. Tiến trình nhóm các phần tử đang thực thi. Cấu hình cơ sở triển khai chung để dùng lời gọi nội bộ và giao dịch cục bộ. [IDE 6.1](#ide-8) · [RA 3.1.1](#ra-20)

**Vì sao có cạnh Application xuống Middleware?** Application biết phạm vi của quyết định. Middleware cung cấp phương tiện mở và kết thúc giao dịch, kiểm tra quyền hoặc xử lý Web. Chẳng hạn, duyệt đơn, ghi thành viên và cập nhật chỉ tiêu phải cùng được xác nhận. [IDE 5.1](#ide-7)

**Vì sao dùng AccountRole?** Một giảng viên có thể kiêm vai trò hội đồng. Khi bỏ vai trò hội đồng, danh tính giảng viên và lịch sử vẫn được giữ. Cặp tài khoản–vai trò biểu diễn đúng một lần gán. [DM 2.4.1a](#dm-1)

**Vì sao lưu phiên phía máy chủ?** Máy chủ có thể xác định hết hạn theo lần hoạt động và thu hồi khi tài khoản đổi quyền. Trình duyệt giữ mã tham chiếu. Cái giá là mỗi đường bảo vệ phải dựa được vào tình trạng phiên hiện hành. [DM 2.4.1b](#dm-2)

**Khóa chỉ tiêu rồi còn cần kiểm tra gì?** Hai đề tài khác nhau có thể cùng duyệt một sinh viên. Khóa theo đề tài bảo vệ chỉ tiêu. Ràng buộc theo sinh viên và đợt bảo vệ điều kiện mỗi người chỉ tham gia một đề tài trong đợt. Thứ tự lấy khóa nhất quán giúp giảm bế tắc. [DM 2.4.3c](#dm-15)

**Hai người nộp phiếu cuối cùng thì ai chốt?** Người lấy khóa lượt chấm sau sẽ thấy phiếu của người trước, đếm lại đúng hội đồng và chốt khi đủ. Sửa cùng một phiếu từ hai tab là bài toán khác, cần kiểm tra phiên bản của phiếu. [DM 2.4.3d](#dm-16)

**Vì sao quét tệp đồng bộ còn gửi thư bất đồng bộ?** Kết quả quét quyết định có công nhận tệp. Email báo một kết quả đã có. Nếu thư lỗi, xử lý tiếp dựa vào ý định gửi đã lưu. [DM 2.4.1e](#dm-5) · [DM 2.4.4b](#dm-18)

**Outbox có bảo đảm gửi đúng một lần?** Nó giữ ý định gửi qua sự cố. Nếu worker gửi xong nhưng chưa kịp ghi kết quả, lần phục hồi có thể gửi lại. Cần xử lý lặp an toàn và xác định khả năng chống trùng của kênh nhận. [DM 2.4.4b](#dm-18)

**Ba bản ghi việc khác nhau thế nào?** ScheduledJob có giờ và phiên bản lịch. OutboxEvent gắn với việc phát thông báo sau xác nhận nghiệp vụ. FacultySyncTask gắn với bản chụp và tiến độ chuyển kết quả sang Khoa. Chúng khác điều kiện bỏ qua, cách thử lại và tiêu chí hoàn tất. [RA 3.3.4](#ra-24)

**Vì sao che điểm trên bản đọc nhật ký?** Quản trị cần tra tác nhân và thời điểm. Che trên bản trả về giúp giữ quyền đọc giới hạn và bảo toàn nội dung kiểm toán. [DM 2.4.7b](#dm-26)

### 5.3. Rà soát trước giờ bảo vệ

- Khi được yêu cầu giải thích hình, mở đúng tài liệu và số hình. Vẽ lại tối đa ba mũi tên cần thiết trước khi giải thích chi tiết.
- Khi giải thích lớp, nêu dữ liệu hoặc quyết định nó chịu trách nhiệm, rồi chọn một lớp gần tên để phân biệt.
- Khi nói về tải, sao lưu và phục hồi, nêu đây là mục tiêu thiết kế và chỉ ra phép đo cần có.
- Khi trình bày Trường và Khoa, phân biệt chiều đọc và chiều chuyển kết quả. Bản minh họa kiến trúc dùng hợp đồng dịch vụ giả lập.
- Khi gặp câu hỏi sự cố, chỉ rõ mốc xác nhận giao dịch. Trước mốc đó cần xem khả năng hoàn tác. Sau mốc đó cần xem dữ liệu bền vững, lần gửi lại hoặc việc dở.

### 5.4. Câu hỏi bổ sung để tự luyện

| Tình huống | Điểm cần giải thích |
| --- | --- |
| Trình duyệt mất mạng ngay sau khi máy chủ ghi thành công | Trạng thái giao diện chưa đủ để suy ra kết quả. Dùng tra cứu hoặc khóa nhận diện cùng yêu cầu nếu thao tác hỗ trợ. |
| Ca vừa đổi giờ nhưng worker đã lấy việc cũ | Đọc lại phiên bản và trạng thái ngay trước lúc áp dụng. |
| Khoa nhận được dữ liệu nhưng worker bị timeout | Lần thử lại giữ bản chụp và khóa. Chống trùng đầu cuối phụ thuộc hợp đồng Khoa. |
| Phiên hết hiệu lực sau khi mở SSE | Kênh đẩy có vòng đời dài. Cần kiểm tra hiệu lực và kết thúc kết nối khi phiên không còn dùng được. |
| Khôi phục được MySQL nhưng thiếu tệp | Đối soát metadata với nội dung. Đo riêng khả năng và thời gian khôi phục của hai kho. |
