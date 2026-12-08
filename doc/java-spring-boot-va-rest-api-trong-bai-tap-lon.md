# Java, Spring Boot và REST API trong bài tập lớn NCKH

`nckh-demo` là ứng dụng quản lý sinh viên nghiên cứu khoa học. Giao diện HTML, CSS và JavaScript chạy trong trình duyệt. Backend dùng **Java 21 và Spring Boot 3.3.13** để phục vụ giao diện, nhận yêu cầu HTTP, áp dụng quy tắc nghiệp vụ và lưu dữ liệu vào MySQL. [Cấu hình Maven](../nckh-demo/pom.xml) · [README của demo](../nckh-demo/README.md)

Tài liệu đối chiếu bốn nhóm nguồn trong **Assignment 03** gồm *Tài liệu về xác định các cơ chế thiết kế*, *Kiến trúc thực thi và phân tán*, *Thiết kế chi tiết* và *Kế hoạch chi tiết cài đặt Demo*. Phần mô tả công nghệ lấy ví dụ từ mã `nckh-demo`. Các mục 2.4.1 đến 2.4.8 trong tài liệu thiết kế là mốc tra cứu cho tám cơ chế bên dưới (đã cập nhật cơ chế thứ 8 về Phân tán và mô hình triển khai thống nhất). [Baseline về cơ chế thiết kế](../baseline-logs/05-DESIGN-MECHANISMS-AND-VIEWS.md) · [Bổ sung cơ chế 2.4.8](../baseline-logs/18-DISTRIBUTION-MECHANISM-2.4.8-CHANGELOG.md) · [Baseline về kế hoạch demo](../baseline-logs/16-DEMO-IMPLEMENTATION-PLAN.md)

[DTO và Web API (2.4.8)](#42-dto-spring-mvc-và-web-api) · [Security](#43-spring-security-và-bảo-mật-tệp) · [JDBC và JPA](#44-spring-jdbc-jpa-hibernate-và-mysql) · [Giao dịch](#45-giao-dịch-đồng-thời-và-tính-lặp-an-toàn) · [Process, thread và worker](#process-thread-worker-và-job) · [Đồng bộ thiết kế với demo](#411-khi-nào-cần-đồng-bộ-thiết-kế-và-demo) · [Mẫu thiết kế trong 8 cơ chế](#412-tổng-hợp-mẫu-thiết-kế-trong-8-cơ-chế-và-cách-hiện-thực-bằng-spring-boot)

## 1. Java, Spring Framework và Spring Boot

| Thành phần | Dùng để làm gì | Áp dụng trong bài tập lớn |
| --- | --- | --- |
| **Java** | Ngôn ngữ viết lớp, kiểu dữ liệu và quy tắc nghiệp vụ. JVM chạy chương trình đã biên dịch. | Mô hình lịch hẹn, báo cáo, trạng thái nghiệp vụ và các lớp xử lý ở backend. Java `record` được dùng cho DTO, tức đối tượng mang dữ liệu qua ranh giới API. |
| **Spring Framework** | Quản lý các đối tượng ứng dụng, hỗ trợ web, truy cập dữ liệu và giao dịch. | Spring MVC chuyển request đến controller. Spring Security kiểm tra phiên và quyền. `@Transactional` khai báo phạm vi giao dịch của một thao tác nghiệp vụ. |
| **Spring Boot** | Khởi động ứng dụng Spring với starter, cấu hình tự động có điều kiện và máy chủ web nhúng. | `spring-boot-starter-web` đưa Spring MVC và Tomcat vào backend. Các starter khác hỗ trợ Security, JPA, Mail và Actuator. Maven đóng gói ứng dụng thành JAR để chạy trong Docker. |

`NckhApplication.main()` gọi `SpringApplication.run(...)`. Annotation `@SpringBootApplication` bật quét thành phần, đăng ký cấu hình và kích hoạt cấu hình tự động. `@EnableScheduling` bật hỗ trợ chạy tác vụ định kỳ. Dự án khai báo các thông số như cổng, kết nối MySQL và giới hạn tải tệp trong `application.yml`. [Điểm khởi động](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/NckhApplication.java) · [Cấu hình ứng dụng](../nckh-demo/src/main/resources/application.yml) · [Tài liệu Spring Boot](https://docs.spring.io/spring-boot/reference/using/using-the-springbootapplication-annotation.html)

**Dependency injection** là cách Spring cung cấp các đối tượng mà một lớp cần dùng. Chẳng hạn, Spring tạo `AppointmentCoordinator`, rồi truyền nó qua constructor của `AppointmentApiController`. Controller gọi nghiệp vụ trên đối tượng được cung cấp, còn việc tạo và kết nối các thành phần do Spring quản lý. [AppointmentApiController](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/AppointmentApiController.java) · [Spring Beans và Dependency Injection](https://docs.spring.io/spring-boot/reference/using/spring-beans-and-dependency-injection.html)

## 2. REST API và HTTP

**REST** (*Representational State Transfer*) là một kiểu kiến trúc cho hệ thống phân tán. Trong một API theo phong cách REST, client thao tác với tài nguyên như đề tài, báo cáo hoặc lịch hẹn thông qua URI và trao đổi biểu diễn của tài nguyên đó. Demo dùng HTTP để truyền request và response, JSON cho phần lớn dữ liệu có cấu trúc, `multipart/form-data` khi nộp báo cáo đính kèm tệp và nội dung nhị phân khi tải tệp. Các ví dụ dưới đây dùng route thực thi có tiền tố phiên bản `/api/v1`. [Luận án của Roy Fielding về REST](https://ics.uci.edu/~fielding/pubs/dissertation/rest_arch_style.htm) · [RFC 9110 về ngữ nghĩa HTTP](https://www.rfc-editor.org/rfc/rfc9110.html) · [Bảng ánh xạ API thiết kế và demo](anh-xa-api-thiet-ke-va-demo.md)

| Phần của trao đổi HTTP | Ý nghĩa trong demo |
| --- | --- |
| **Method** | `GET` đọc dữ liệu, chẳng hạn danh sách đề tài. `POST` gửi dữ liệu để tạo hoặc xử lý yêu cầu, chẳng hạn đặt lịch. `PUT` cập nhật dữ liệu tại một URI đã biết, chẳng hạn điểm và nhận xét của một báo cáo. |
| **URI và tham số** | Trong `/api/v1/appointments/{id}/confirm`, `{id}` là mã lịch hẹn trong đường dẫn. Spring MVC đọc giá trị đó qua `@PathVariable`. |
| **Headers và body** | `Content-Type` mô tả định dạng phần thân. `@RequestBody` nhận JSON để chuyển thành DTO Java. `@RequestPart` nhận từng phần dữ liệu của request multipart. |
| **Response** | Server trả mã trạng thái và, tùy thao tác, có thể kèm JSON hoặc tệp. Tạo lịch thành công trong demo trả `200` kèm `id`. Xác nhận lịch thành công trả `200` với thân rỗng. |

Spring MVC dùng `@RestController` cho lớp xử lý HTTP. `@RequestMapping` đặt tiền tố chung, còn `@GetMapping`, `@PostMapping` và `@PutMapping` chọn phương thức theo từng route. Các route `confirm`, `reject` và `cancel` biểu diễn thao tác nghiệp vụ trên một lịch cụ thể. [Tài liệu Spring MVC về ánh xạ request](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-requestmapping.html) · [Controller lịch hẹn](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/AppointmentApiController.java)

### Các mã phản hồi thường gặp trong demo

| Mã | Ví dụ |
| --- | --- |
| `200 OK` | Lấy dữ liệu, nộp báo cáo hoặc xử lý lịch hẹn thành công. |
| `400 Bad Request` | JSON sai định dạng, thiếu phần multipart bắt buộc hoặc giờ kết thúc lịch không sau giờ bắt đầu. |
| `401 Unauthorized` | Gọi API yêu cầu đăng nhập khi thiếu phiên hợp lệ. |
| `403 Forbidden` | Tài khoản thiếu quyền trên đối tượng hoặc request thay đổi dữ liệu thiếu token CSRF hợp lệ. |
| `404 Not Found` | Tệp được yêu cầu không thuộc báo cáo hoặc tên thao tác lịch hẹn không tồn tại. |
| `409 Conflict` | Khung giờ trùng lịch, yêu cầu đã được xử lý hoặc đề tài đang ngoài cửa sổ nộp báo cáo. |
| `413 Content Too Large` | Tệp tải lên vượt giới hạn tiếp nhận của ứng dụng. |

Backend xử lý lỗi nghiệp vụ và lỗi đọc request tại `ApiExceptionHandler` bằng `@RestControllerAdvice`. Spring Security cũng trả lỗi ở lớp lọc khi request bị chặn trước controller. [Bộ xử lý lỗi API](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/advice/ApiExceptionHandler.java) · [Cấu hình bảo mật](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/security/SecurityConfig.java)

## 3. Một request đi qua hệ thống như thế nào

```mermaid
flowchart LR
    Browser[Trình duyệt gọi Fetch API] --> Security[Spring Security]
    Security --> Controller[Spring MVC Controller và DTO]
    Controller --> Service[Service xử lý nghiệp vụ]
    Service --> Persistence[Persistence JDBC hoặc JPA]
    Persistence --> MySQL[(MySQL)]
    Service --> Subsystems[Hệ thống con qua interface]
```

1. **Trình duyệt** gọi `fetch` qua `api.js`. Với request ghi dữ liệu, helper lấy token từ `GET /api/v1/auth/csrf` và gửi header `X-CSRF-TOKEN`. Trình duyệt gửi cookie phiên `NCKH_SESSION` khi gọi cùng nguồn. [Client API](../nckh-demo/src/main/resources/static/js/api.js) · [Controller xác thực](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/AuthApiController.java)
2. **Spring Security** xác thực bằng token phiên tham chiếu tới dữ liệu phía server, kiểm tra CSRF và áp dụng quyền theo vai trò từ `@PreAuthorize`. Service còn kiểm tra quyền trên bản ghi cụ thể, chẳng hạn giảng viên có thực sự hướng dẫn đề tài hoặc phụ trách lịch hẹn đó. Demo lưu trạng thái phiên phía server. Trong REST theo định nghĩa của Fielding, tính phi trạng thái yêu cầu mỗi request có đủ thông tin xử lý mà không phụ thuộc vào ngữ cảnh phiên lưu phía server. [Cấu hình bảo mật](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/security/SecurityConfig.java) · [SessionTokenStore](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/security/SessionTokenStore.java) · [Ràng buộc stateless của REST](https://ics.uci.edu/~fielding/pubs/dissertation/rest_arch_style.htm#sec_5_1_3)
3. **Controller** chuyển dữ liệu HTTP thành DTO Java, nhận danh tính tài khoản đã xác thực và gọi service. **Service** kiểm tra nghiệp vụ, phối hợp lưu dữ liệu hoặc gọi hệ thống con. **Persistence** thực hiện truy vấn MySQL và cung cấp kết quả cho service. Nhiều lớp `*DB` dùng `JdbcTemplate` để chạy SQL, còn `EvaluationRecord` là ví dụ dùng JPA với `@Version` để phát hiện cập nhật cạnh tranh. [SqlStore](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/persistence/SqlStore.java) · [EvaluationRecord](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/domain/model/EvaluationRecord.java)
4. **Spring MVC** chuyển kết quả controller thành phản hồi HTTP. Với các luồng có thông báo, hệ thống có thể ghi sự kiện vào bảng outbox trong giao dịch, rồi gửi sau khi giao dịch đã commit. Cập nhật thời gian thực trên trình duyệt dùng một kết nối SSE qua `GET /api/v1/notifications/stream`. [NotificationSystem](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/notification/NotificationSystem.java) · [NotificationApiController](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/NotificationApiController.java)

## 4. Các thành phần trong Assignment 03 và cách demo hiện thực

Assignment 03 dùng **bốn tầng logic**. `Presentation` là Form/View chạy trong trình duyệt. `Application` tiếp nhận lời gọi (qua gói kỹ thuật `Web API`) và điều phối nghiệp vụ (qua 6 gói hoạt động). `Business Services` gồm mô hình miền, lớp truy cập dữ liệu và các hợp đồng hệ thống con. `Middleware` cung cấp hạ tầng như Web Transport & JSON, Security, JPA, JDBC, bộ lập lịch, kho tệp/quét mã độc và client tích hợp. Về triển khai (thống nhất giữa Hình 5.1 của DM và Hình 2.1 của DA), trình duyệt, `Application Server Node` (chứa JVM/Docker chạy `NCKH-Backend.jar`, `File Storage Node` và `Malware Scanner Node`) và `Internal Database Node` (`MySQL 8.x InnoDB`) là ba cấp chính, tách riêng với `Independent Backup Host`. Sáu hệ thống con Java chạy bên trong backend. [Khung nhìn kiến trúc](../baseline-logs/05-DESIGN-MECHANISMS-AND-VIEWS.md) · [Bổ sung cơ chế 2.4.8](../baseline-logs/18-DISTRIBUTION-MECHANISM-2.4.8-CHANGELOG.md) · [Bản đồ thiết kế sang mã](../baseline-logs/16-DEMO-IMPLEMENTATION-PLAN.md)

| Mục Assignment 03 | Cơ chế | Thành phần tra cứu trong demo |
| --- | --- | --- |
| 2.4.1 | Bảo mật | `SecurityFilterChain`, `AuthenticationProvider`, `SessionTokenStore`, CSRF, kiểm tra quyền, hệ thống con bảo mật tệp |
| 2.4.2 | Lưu trữ bền vững | `DataSource`, HikariCP, `JdbcTemplate`, Spring Data JPA, Hibernate, Flyway, MySQL |
| 2.4.3 | Giao dịch và đồng thời | `@Transactional`, `TransactionTemplate`, khóa dòng, `@Version`, ràng buộc `UNIQUE` |
| 2.4.4 | Giao tiếp | `SseEmitter`, outbox, `JavaMailSender` |
| 2.4.5 | Tiến trình chạy ngầm | `@EnableScheduling`, `@Scheduled`, `ApplicationReadyEvent`, `ScheduledJobHandler` |
| 2.4.6 | Giao tiếp hệ thống ngoài | `RestClient`, adapter Nhà trường, client Khoa, `FacultySyncTask` |
| 2.4.7 | Ghi nhật ký | `AuditLogSystem`, `ApplicationEventPublisher`, `@TransactionalEventListener`, `audit_logs` |
| 2.4.8 | Phân tán | `HTML5/CSS3/JS` (same-origin), `Fetch API` (`api.js`), `EventSource`, `DispatcherServlet`, `@RestController`, Java `record` DTO, Jackson `ObjectMapper`, `ApiExceptionHandler`, `SseEmitter` |

### 4.1. Spring Core và cách nối các lớp

**Bean** là đối tượng do Spring quản lý trong `ApplicationContext`. **IoC** (*Inversion of Control*) giao việc tạo và nối các đối tượng cho container. **Dependency injection** là cách container chuyển phụ thuộc vào lớp cần dùng, thường qua constructor. Ví dụ, `AppointmentCoordinator` nhận `INotificationSystem`, Spring cung cấp hiện thực `NotificationSystem`, rồi coordinator gọi qua interface. UML gọi đây là phụ thuộc vào hợp đồng của hệ thống con. [AppointmentCoordinator](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/AppointmentCoordinator.java) · [Spring Beans và Dependency Injection](https://docs.spring.io/spring-boot/reference/using/spring-beans-and-dependency-injection.html)

| Thành phần | Định nghĩa và ví dụ trong demo |
| --- | --- |
| `@SpringBootApplication` | Kết hợp cấu hình ứng dụng, quét thành phần và bật auto-configuration. `NckhApplication` đặt trong gói gốc `vn.edu.vnu.uet.nckh` để quét các gói con. |
| `@Configuration`, `@Bean` | Khai báo bean bằng phương thức. `ClockConfig` cung cấp `Clock` theo múi giờ Việt Nam và `RestClient` dùng chung. `SecurityConfig` cung cấp bộ mã hóa mật khẩu, bộ xác thực và chuỗi lọc bảo mật. |
| `@Component`, `@Service`, `@Repository` | Đánh dấu thành phần để Spring phát hiện. `@Component` dùng cho lớp như worker, `@Service` cho lớp điều phối nghiệp vụ, còn `@Repository` cho lớp truy cập dữ liệu như `InteractionDB`. |
| Constructor injection và `@Autowired` | Spring chọn constructor duy nhất để tiêm phụ thuộc mà không cần annotation. `ClamAvScanClient` có nhiều constructor và đánh dấu constructor cho Spring bằng `@Autowired`. |
| `@Value`, `Environment`, `Profiles` | `@Value` lấy cấu hình như URL dịch vụ Khoa. `Environment` cho phép hỏi profile nào đang bật. `ClamAvScanClient` dùng profile `demo-mock-clamav` cho chế độ giả lập khi demo. |

Các starter trong `pom.xml` chọn nhóm dependency. `spring-boot-starter-parent` quản lý phiên bản và cấu hình build chung. `spring-boot-maven-plugin` đóng gói JAR chạy được với `java -jar`. Cấu hình có thể lấy từ `application.yml` và biến môi trường của Compose. [pom.xml](../nckh-demo/pom.xml) · [ClockConfig](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/config/ClockConfig.java) · [ClamAvScanClient](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/filesecurity/ClamAvScanClient.java)

### 4.2. DTO, Spring MVC và Web API

**DTO** (*Data Transfer Object*) mô tả dữ liệu đi qua một ranh giới, chẳng hạn từ trình duyệt vào controller hoặc giữa hai hệ thống con. DTO giúp mỗi bên thấy đúng trường cần dùng. Trong **Cơ chế Phân tán (`Mục 2.4.8` của DM)** và **Tài liệu mô tả kiến trúc phân tán (`Mục 2.2` của DA)**, biên giao tiếp giữa trình duyệt và backend được chuẩn hóa bằng gói kỹ thuật `Application::Web API` cùng gói hạ tầng `Middleware::Web Transport & JSON`. Trong mẫu Thiết kế ca sử dụng, **Bước 4** đưa Web API và DTO vào biểu đồ tuần tự. Trong UML, `«entity»` biểu thị vai trò của một đối tượng miền. Trong code, `@Entity` là annotation Jakarta Persistence trên lớp mà JPA quản lý. [Mẫu thiết kế ca sử dụng](../baseline-logs/10-USE-CASE-DESIGN-TEMPLATE-AND-UNIFICATION.md) · [Baseline thiết kế lớp](../baseline-logs/14-CLASS-DESIGN-TEMPLATE-AND-SPEC.md) · [Giải thích chi tiết Mục 2.4.8](tai-lieu-bao-ve-thiet-ke-kien-truc.md#cơ-chế-8-phân-tán-248---2-hình-248a-và-248b)

| Thành phần | Dữ liệu và trách nhiệm trong demo |
| --- | --- |
| **DTO đầu vào** | `AppointmentInput` chứa ID đề tài, giảng viên, khung giờ, hình thức, địa điểm và nội dung. Mã sinh viên đến từ `PrincipalAccount` do Security cung cấp. |
| **DTO đầu ra** | `AppointmentDTO`, `ProgressReportDTO`, `NotificationDTO` và `AuthResultDTO` định hình dữ liệu trả về. `Identifier` biểu diễn phản hồi chỉ có `id`. `AuthResultDTO` trả thông tin tài khoản, còn token phiên được gửi qua cookie. |
| **DTO giữa các hệ thống con** | `AuditEvent` mang dữ liệu sự kiện vào hệ thống con audit. `AuditLogFilter` mang tiêu chí tìm kiếm (6 trường lọc đồng bộ với IDE Hình `2.6.1`). `FileData` và các kiểu upload/download mô tả dữ liệu tệp qua hợp đồng hệ thống con. |
| **Lớp miền và bản ghi lưu trữ** | `EvaluationRecord` giữ trạng thái chấm điểm và được JPA ánh xạ. `EvaluationRecordDTO` biểu diễn dữ liệu cần trả cho API. Một số luồng JDBC chuyển `Map<String,Object>` thành DTO qua hàm `from(...)`. |
| **Java `record` và Jackson** | `record` cung cấp constructor và phương thức đọc các trường. Jackson đọc JSON thành Java và ghi Java thành JSON. `@JsonProperty` đặt tên trường giao tiếp, ví dụ `report_id`. `@JsonInclude(NON_NULL)` bỏ trường null trong các DTO có khai báo. `ObjectMapper` cũng được gọi trực tiếp khi đọc hoặc ghi JSON nội bộ. |

Nguồn mã cho các ví dụ DTO gồm [AppointmentDTO](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/dto/AppointmentDTO.java), [ProgressReportDTO](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/dto/ProgressReportDTO.java), [NotificationDTO](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/dto/NotificationDTO.java), [AuthResultDTO](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/dto/AuthResultDTO.java), [AuthApiController](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/AuthApiController.java) và [hợp đồng hệ thống con](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/interfaces).

| Thành phần Spring MVC | Cách đọc trong code |
| --- | --- |
| `@RestController`, `@RequestMapping` | Đăng ký lớp xử lý HTTP với tiền tố chung. Spring MVC chọn handler theo đường dẫn và HTTP method. `DispatcherServlet` là bộ điều phối request trong MVC. |
| `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` | Gắn thao tác HTTP với phương thức Java. Demo dùng `DELETE` trong một số thao tác xóa tệp khỏi đề tài hoặc workspace theo quyền nghiệp vụ. |
| `@PathVariable`, `@RequestParam`, `@DateTimeFormat` | Đọc mã từ đường dẫn, lọc từ query string và chuyển chuỗi ngày giờ. Lọc nhật ký audit dùng cặp `from`/`to` với định dạng ISO. |
| `@RequestBody`, `@RequestPart`, `@RequestHeader` | Đọc JSON, đọc từng phần multipart, hoặc lấy header như `Idempotency-Key` từ request. `MultipartFile` biểu diễn tệp đã nhận ở biên HTTP. |
| `ResponseEntity`, `HttpStatus`, `HttpHeaders`, `MediaType`, `CacheControl`, `@ResponseStatus` | Đặt mã trạng thái, headers, định dạng và thân phản hồi. Tải tệp dùng `ResponseEntity<Resource>` và `Content-Disposition`. Đăng nhập dùng `Set-Cookie` và `Cache-Control: no-store`. `@ResponseStatus` khai báo `204` cho một số thao tác workspace. |
| `Resource`, `FileSystemResource` | `Resource` là abstraction để đọc nội dung. Kho tệp cục bộ tạo `FileSystemResource` từ đường dẫn và controller gửi nội dung qua HTTP. |
| `@RestControllerAdvice`, `@ExceptionHandler`, `ResponseStatusException` | Gom xử lý lỗi API. Các kiểm tra nghiệp vụ phát sinh lỗi có status. Advice chuyển lỗi thành JSON `message` và xử lý riêng JSON hỏng, thiếu phần multipart, xung đột dữ liệu và tải quá kích thước. |

#### Đối chiếu Cơ chế Phân tán (`Hình 2.4.8a` và `Hình 2.4.8b`) với mã `nckh-demo`

Trong buổi bảo vệ, khi trình bày hai sơ đồ của **Mục 2.4.8**, có thể chỉ thẳng từng hộp `<<role>>` và `<<framework>>` sang đúng thành phần trong Spring Boot và mã nguồn demo:

| Phần tử trên `Hình 2.4.8a`/`2.4.8b` | Vai trò / Mẫu thiết kế áp dụng | Hiện thực tương ứng trong `nckh-demo` |
| --- | --- | --- |
| `WebClient <<role>>` | **Thin Client** (HTML5/CSS3/JS cùng nguồn gốc, không xử lý quy tắc nghiệp vụ cốt lõi) | 21 Form/View JS trong `static/js/forms/` và `static/js/views/` |
| `FetchAPI <<framework>>` | **Synchronous Request/Response Client** qua HTTPS/TLS 1.3 | Hàm `fetch()` bọc trong [api.js](../nckh-demo/src/main/resources/static/js/api.js), tự gắn cookie `NCKH_SESSION`, `X-CSRF-TOKEN` và `Idempotency-Key` |
| `EventSource <<framework>>` | **Server-Push Event Stream Client** kết hợp **Pull Catch-Up** khi nối lại | `EventSource` mở tới `GET /api/v1/notifications/stream`; khi rớt mạng trong lúc phiên còn hiệu lực thì tự nối lại và gọi `FetchAPI` truy vấn bù `NotificationDTO` khử trùng theo ID |
| `WebSecurity <<role>>` | **Intercepting Filter / Chain of Responsibility** (kế thừa Mục `2.4.1`) | [SecurityConfig](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/security/SecurityConfig.java), [OpaqueSessionAuthFilter](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/security/OpaqueSessionAuthFilter.java), [SessionTokenStore](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/security/SessionTokenStore.java) |
| `SpringWebMVC <<framework>>` | **Front Controller** (`DispatcherServlet`) + **Centralized Exception Handler** (`handleError(ex)`) | `DispatcherServlet`, [ApiExceptionHandler](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/advice/ApiExceptionHandler.java) và đăng ký luồng `SseEmitter` tại [SsePublisherRegistry](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/notification/SsePublisherRegistry.java) |
| `JacksonSerializer <<framework>>` | **Data Marshalling / Serialization** tại biên JSON | `ObjectMapper` của Jackson (`@JsonProperty`, `@JsonInclude`) trong `Middleware::Web Transport & JSON` |
| `WebApiEndpoint <<role>>` | **API Boundary Controller** (gói `Application::Web API`) | 15 lớp `*ApiController` trong [gói api.controller](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller) (như `AuthApiController`, `AppointmentApiController`, `NotificationApiController`) |
| `RequestDTO`, `ResponseDTO <<role>>` | **DTO Boundary / Anti-Corruption Layer** | Các Java `record` trong [gói api.dto](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/dto) (`AppointmentInput`, `AppointmentDTO`, `ProgressReportDTO`, `NotificationDTO`, `AuthResultDTO`) |
| `ApplicationManager <<role>>` | **Application Service / Use-Case Controller** | 11 lớp `@Service` Manager/Coordinator như `AppointmentCoordinator`, `ReportTrackingManager`, `TopicRegistrationManager` |

Bốn điểm kỹ thuật trên `Hình 2.4.8a` và `Hình 2.4.8b` cần nêu rõ khi trả lời phản biện:
1. **Lý do không tuần tự hóa trực tiếp JPA `@Entity` ra JSON:** dùng `RequestDTO`/`ResponseDTO` tại biên `WebApiEndpoint` ngăn lộ trường nhạy cảm (`passwordHash`, điểm chưa đến `resultPublishDate`), tránh lỗi lazy-loading hoặc tham chiếu vòng của Hibernate, và giữ hợp đồng REST ổn định khi bảng CSDL thay đổi.
2. **Cách tránh phụ thuộc vòng giữa `SpringWebMVC` và `WebApiEndpoint`:** ở Kịch bản 2 (`Hình 2.4.8b`), `WebApiEndpoint.openEventStream(sessionContext)` tạo và trả về `SseEmitter`, còn bước giữ vòng đời kết nối `text/event-stream` nằm ở `SpringWebMVC.registerEmitter(accountId, emitter)` (tương ứng `NotificationApiController` trả `SseEmitter` từ `SsePublisherRegistry`). Nhờ đó chiều phụ thuộc luôn giữ một chiều từ `SpringWebMVC` sang `WebApiEndpoint`.
3. **Lý do dùng Web API cùng origin thay vì Java RMI và `ServiceRegistry`:** hệ thống phục vụ trình duyệt Web đa nền tảng; đóng gói HTML/CSS/JS tĩnh chung trong `NCKH-Backend.jar` loại bỏ cấu hình CORS phức tạp, tăng an toàn cho cookie phiên `SameSite` và không cần đăng ký dịch vụ phân tán cho một backend đơn tiến trình.
4. **Phân tách binding HTTP và kiểm tra nghiệp vụ:** Spring MVC và Jackson chỉ chịu trách nhiệm chuyển chuỗi JSON/multipart thành `RequestDTO` và trả mã lỗi cấu trúc (`400`, `413`) qua `ApiExceptionHandler` (`handleError(ex)`). Toàn bộ quy tắc miền (khung giờ hợp lệ, tư cách hướng dẫn, chỉ tiêu, quyền đối tượng) do `ApplicationManager` (`@PreAuthorize`, `@Transactional`) kiểm soát. [Controller báo cáo](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/ProgressReportApiController.java) · [HttpFiles](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/HttpFiles.java) · [ApiExceptionHandler](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/advice/ApiExceptionHandler.java) · [Tài liệu Spring MVC](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-requestmapping.html)

### 4.3. Spring Security và bảo mật tệp

Luồng bảo mật có ba câu hỏi. **Xác thực** xác định người đang gọi. **Phân quyền theo vai trò** kiểm tra người đó được gọi loại thao tác nào. **Phân quyền mức đối tượng** kiểm tra người đó có quyền trên bản ghi được chỉ định hay không. Trong UC 2.18, người gọi có vai trò giảng viên vẫn phải là giảng viên của lịch hẹn thì mới được xác nhận. [SecurityConfig](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/security/SecurityConfig.java) · [AppointmentCoordinator](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/AppointmentCoordinator.java) · [Kiến trúc Spring Security](https://docs.spring.io/spring-security/reference/servlet/architecture.html)

| Thành phần | Cách hoạt động trong demo |
| --- | --- |
| `HttpSecurity`, `SecurityFilterChain` | Cấu hình chuỗi filter xử lý request servlet. Xác định route công khai, route cần đăng nhập, CSRF, các header bảo mật và phản hồi khi thiếu quyền. `AntPathRequestMatcher` nhận diện một số route xem trước tệp để áp dụng chính sách nhúng khung. |
| `AuthenticationManager` của ứng dụng và `AuthenticationProvider` của Spring Security | Service đăng nhập của NCKH nhận thông tin, điều phối xác thực và quản lý lần đăng nhập thất bại. `DaoAuthenticationProvider` dùng `UserDetailsService` cấu hình trong `SecurityConfig` để đọc tài khoản và vai trò từ `UserDB`. |
| `PasswordEncoder`, `BCryptPasswordEncoder` | So khớp mật khẩu nhập với giá trị băm BCrypt đã lưu. BCrypt dùng cho mật khẩu. `SessionTokenStore` dùng SHA-256 để lưu bản băm token phiên ngẫu nhiên. |
| `SessionTokenStore`, `ResponseCookie` | Tạo và quản lý opaque token. Trình duyệt giữ cookie `NCKH_SESSION` với `HttpOnly` để JavaScript không đọc cookie, `SameSite=Lax` để giới hạn gửi cookie qua site khác, và `Secure` theo cấu hình để yêu cầu HTTPS khi bật. MySQL giữ bản băm token và thông tin phiên. Phiên quá 30 phút không hoạt động sẽ hết hiệu lực. Đăng xuất, khóa tài khoản hoặc đổi vai trò có thể thu hồi phiên. |
| `OncePerRequestFilter`, `OpaqueSessionAuthFilter` | Filter riêng đọc cookie, xác thực phiên và tạo `PrincipalAccount`. Filter được thêm trước `AnonymousAuthenticationFilter`. Mỗi vai trò được chuyển thành `SimpleGrantedAuthority` có tiền tố `ROLE_`. |
| `UsernamePasswordAuthenticationToken`, `SecurityContextHolder`, `NullSecurityContextRepository` | Token của Spring biểu diễn thông tin xác thực tại thời điểm đăng nhập hoặc principal đã xác thực trong request. Filter đặt authentication vào context và dọn context khi kết thúc. Demo tự nạp phiên từ MySQL cho mỗi request qua filter. |
| `@EnableMethodSecurity`, `@PreAuthorize`, `@AuthenticationPrincipal` | Bật kiểm tra quyền tại phương thức, khai báo điều kiện gọi như `hasRole('LECTURER')`, và tiêm principal đã xác thực vào tham số controller. Service bổ sung kiểm tra quyền trên đối tượng nghiệp vụ. |
| `CookieCsrfTokenRepository`, `CsrfTokenRequestAttributeHandler`, `CsrfToken` | Spring lưu token CSRF phía trình duyệt, cung cấp token cho controller đọc và đối chiếu qua header `X-CSRF-TOKEN` khi gửi request ghi dữ liệu. Token CSRF bảo vệ request trong trình duyệt, còn cookie phiên xác định người dùng. |

Nguồn mã cho luồng đăng nhập và khôi phục principal gồm [AuthenticationManager](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/AuthenticationManager.java), [OpaqueSessionAuthFilter](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/security/OpaqueSessionAuthFilter.java), [SessionTokenStore](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/security/SessionTokenStore.java) và [UserAccountManager](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/UserAccountManager.java). [Tài liệu Spring Security về CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html)

**Bảo mật tệp** tại mục 2.4.1d–e dùng `MultipartFile` ở lớp Web. Hệ thống con `IFileSecurityAndStorageSystem` kiểm tra dung lượng, kiểu tệp và dấu hiệu định dạng, gọi ClamAV trước khi phát hành, lưu nội dung trong kho tệp và lưu metadata trong MySQL. Service gọi hệ thống con sau khi kiểm tra quyền tải lên hoặc tải xuống. Spring cung cấp biên HTTP, bean và cơ chế giao dịch để phối hợp với ClamAV và kho tệp. [FileSecurityAndStorageSystem](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/filesecurity/FileSecurityAndStorageSystem.java) · [FileValidationPolicy](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/filesecurity/FileValidationPolicy.java)

### 4.4. Spring JDBC, JPA, Hibernate và MySQL

**JDBC** là API Java làm việc với CSDL quan hệ qua driver. **JPA** (*Jakarta Persistence*) là chuẩn ánh xạ và quản lý thực thể Java. **Hibernate** hiện thực chuẩn JPA và phát sinh SQL khi thao tác với thực thể. **Spring Data JPA** tạo triển khai repository trên hạ tầng JPA. Các khái niệm này nằm ở những mức khác nhau và có thể cùng tồn tại trong một ứng dụng. [Tài liệu Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html) · [Thiết kế lưu trữ Assignment 03](../baseline-logs/15-DATABASE-DESIGN-TEMPLATE-AND-SPEC.md)

| Thành phần | Định nghĩa và cách dùng |
| --- | --- |
| `DataSource`, HikariCP, Connector/J, InnoDB | `DataSource` cung cấp kết nối. HikariCP giữ pool để tái sử dụng kết nối. Connector/J là driver MySQL. InnoDB là engine lưu trữ và thực thi giao dịch phía MySQL. |
| Spring JDBC và `JdbcTemplate` | Chạy SQL với tham số, đọc kết quả, thực hiện cập nhật và chuyển lỗi SQL thành hệ thống ngoại lệ truy cập dữ liệu của Spring. Các lớp `*DB` gọi qua `SqlStore`. `GeneratedKeyHolder` lấy ID do CSDL sinh, ví dụ khi lưu tin nhắn đề tài. |
| `@Entity`, `@Table`, `@Id`, `@Column`, `@Version` | Đánh dấu thực thể do JPA quản lý, bảng, khóa chính, ánh xạ cột và trường phiên bản. `EvaluationRecord` ánh xạ vào bảng `evaluation_records`. |
| `EntityManagerFactory`, `EntityManager`, persistence context | Factory tạo `EntityManager`. `EntityManager` thao tác với thực thể như `find`, `persist`, `merge` và `flush`. Persistence context theo dõi các thực thể đang được quản lý. Hibernate có thể nhận ra trường đã đổi bằng dirty checking và sinh `UPDATE` khi flush. |
| `JpaRepository<EvaluationRecord, String>` | Spring Data sinh triển khai cho `EvaluationRecordRepository`. `EvaluationDB` dùng `findById()` để đọc và `saveAndFlush()` để lưu rồi đẩy thay đổi xuống DB. `flush` gửi SQL trong giao dịch đang mở. `commit` xác nhận giao dịch. |
| **Flyway** và `ddl-auto: none` | Flyway chạy các migration `V*__*.sql` theo thứ tự khi khởi động. Hibernate sử dụng schema đã có. `open-in-view: false` giữ truy cập JPA trong ngữ cảnh do tầng ứng dụng quản lý. |

Trong **mục 2.4.2 của Assignment 03**, sơ đồ mô tả `DBClass` truy cập thực thể qua JPA/Hibernate. Trong **demo**, đường tra cứu tài khoản, đề tài, lịch hẹn, phiên, outbox và tác vụ nền chủ yếu dùng Spring JDBC. `EvaluationRecord` là thực thể JPA hiện có trong code. Giữ cách phân biệt này khi mô tả sơ đồ và chỉ mã nguồn bằng ví dụ tương ứng. [SqlStore](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/persistence/SqlStore.java) · [EvaluationDB](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/persistence/EvaluationDB.java) · [EvaluationRecordRepository](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/persistence/repo/EvaluationRecordRepository.java) · [Cấu hình database](../nckh-demo/src/main/resources/application.yml)

### 4.5. Giao dịch, đồng thời và tính lặp an toàn

**Transaction** gom các thay đổi CSDL cần thành công hoặc hoàn tác cùng nhau. Ở mục 2.4.3, `TransactionInterceptor` và `PlatformTransactionManager` đại diện cho hạ tầng Spring điều phối giao dịch. Spring AOP dùng proxy để chặn lời gọi vào bean và áp dụng chính sách `@Transactional` trước và sau khi chạy nghiệp vụ. `TransactionTemplate` cho phép chỉ định phạm vi trong code. `StudentProfileManager.sync()` gọi API Nhà trường trước, rồi dùng template cho phần cập nhật CSDL và audit. [StudentProfileManager](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/StudentProfileManager.java) · [Tài liệu Spring về giao dịch khai báo](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)

| Cơ chế | Ý nghĩa và ví dụ |
| --- | --- |
| `Propagation.REQUIRED` | Mặc định của `@Transactional`. Tham gia giao dịch hiện có hoặc mở mới nếu chưa có. Tạo báo cáo, thông báo và audit thành công có thể cùng một giao dịch. |
| `Propagation.REQUIRES_NEW` | Mở giao dịch độc lập, tạm dừng giao dịch đang có nếu cần. Dùng cho một số bản ghi audit bị từ chối để chúng có thể tồn tại dù thao tác nghiệp vụ bị hoàn tác. |
| `readOnly = true` | Đánh dấu giao dịch phục vụ đọc, ví dụ mở workspace. Đây là chỉ dẫn cấu hình cho hạ tầng giao dịch. |
| `REPEATABLE_READ`, `READ_COMMITTED` | Mức cô lập quy định dữ liệu giao dịch có thể thấy khi giao dịch khác chạy đồng thời. Demo đặt mặc định `REPEATABLE_READ`. Luồng duyệt đăng ký có chỗ chỉ định `Isolation.READ_COMMITTED` tại service. |
| **Khóa bi quan** với `SELECT ... FOR UPDATE` | Khóa dòng ngay khi đọc để tuần tự hóa thao tác cạnh tranh. Ví dụ, `TopicRegistrationManager` khóa sinh viên và đề tài trước khi cập nhật chỉ tiêu và thành viên. |
| **Khóa lạc quan** với `@Version` | Khi cập nhật, Hibernate kiểm tra phiên bản đã đọc để phát hiện dữ liệu vừa bị giao dịch khác thay đổi. Dùng với `EvaluationRecord`. Xung đột có thể được advice trả về `409`. |
| **`UNIQUE` và idempotency** | Ràng buộc CSDL bảo vệ dữ liệu, ví dụ chỉ một thành viên đang hoạt động cho một sinh viên trong một đợt. Idempotency dùng khóa yêu cầu để nhận diện lần gửi lại và trả kết quả cũ, ví dụ nộp lại cùng `Idempotency-Key` cho cùng đề tài. |
| `TransactionSynchronizationManager`, `TransactionSynchronization` | Đăng ký callback `afterCommit` hoặc `afterCompletion`. Demo dùng sau commit cho việc thu hồi kết nối SSE hoặc xóa tệp cần dọn, và dọn tệp vừa ghi nếu giao dịch bị rollback. |

Nguồn mã cho các ví dụ giao dịch gồm [TopicRegistrationManager](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/TopicRegistrationManager.java), [CouncilEvaluationManager](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/CouncilEvaluationManager.java), [UserAccountManager](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/UserAccountManager.java) và [ràng buộc trong migration V1](../nckh-demo/src/main/resources/db/migration/V1__init_nckh_schema.sql).

### 4.6. Thông báo, SSE và Spring Mail

**Outbox** là bảng lưu sự kiện cần gửi. `NotificationSystem` ghi thông báo, người nhận và bản ghi outbox trong một giao dịch. `NotificationWorker` đọc sự kiện đã commit, gửi qua kênh web hoặc email và ghi kết quả. Mẫu này giúp lần gửi có thể được thử lại khi dịch vụ gửi hoặc ứng dụng gặp lỗi. [NotificationSystem](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/notification/NotificationSystem.java) · [NotificationWorker](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/notification/NotificationWorker.java)

- **`SseEmitter`** là cơ chế Spring MVC giữ luồng HTTP mở để server đẩy sự kiện một chiều. `SsePublisherRegistry` quản lý các kết nối, còn trình duyệt dùng `EventSource`. Ở luồng thông báo, sự kiện SSE chứa tín hiệu để giao diện lấy hoặc cập nhật dữ liệu. Phản hồi SSE dùng `text/event-stream`. [SsePublisherRegistry](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/notification/SsePublisherRegistry.java) · [NotificationApiController](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/NotificationApiController.java)
- **`JavaMailSender` và `SimpleMailMessage`** là API của Spring Mail để dựng và gửi email qua SMTP. `EmailNotificationChannel` dùng hai thành phần này. Mailpit là dịch vụ nhận email mẫu để quan sát trong môi trường demo. [EmailNotificationChannel](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/notification/EmailNotificationChannel.java) · [Docker Compose](../nckh-demo/docker-compose.yml)

### 4.7. Spring Scheduling và công việc chạy nền

#### Process, thread, worker và job

| Thuật ngữ | Định nghĩa | Ví dụ trong bài tập lớn |
| --- | --- | --- |
| **Process (tiến trình)** | Một chương trình đang chạy, có không gian bộ nhớ và tài nguyên do hệ điều hành quản lý. Một tiến trình có thể chứa nhiều luồng. | `ApplicationServerProcess` chạy JVM chứa Spring Boot. `MySQLServerProcess` là tiến trình CSDL riêng và backend kết nối với nó qua JDBC. |
| **Thread (luồng)** | Một luồng thực thi bên trong tiến trình. Mỗi luồng có ngăn xếp lời gọi riêng và chia sẻ bộ nhớ của tiến trình với các luồng khác. **Thread pool** là nhóm luồng có thể tái sử dụng để thực thi nhiều công việc. | Tomcat dùng các luồng để xử lý request HTTP. Spring Scheduling dùng các luồng lập lịch để chạy các phương thức `@Scheduled`. |
| **Worker (thành phần thực thi công việc)** | Vai trò nhận và xử lý việc đã được giao hoặc lấy từ hàng đợi. Trong demo, worker là lớp Java, còn phương thức của nó chạy trên luồng do hạ tầng cung cấp. | `NotificationWorker` lấy sự kiện outbox và gửi thông báo. `FacultySyncWorker` lấy tác vụ đồng bộ và gọi API Khoa. |
| **Job (tác vụ)** | Một đơn vị công việc cần thực hiện, thường có loại, đối tượng đích, thời điểm chạy và trạng thái. Job có thể được ghi vào CSDL để xử lý sau hoặc phục hồi khi ứng dụng khởi động lại. | Nhắc một lịch hẹn trước 30 phút là một job. `ScheduledJobHandler` đọc và xử lý job đến hạn. |

Assignment 03 dùng ba **vai trò luồng** bên trong `ApplicationServerProcess`. `HttpRequestThread` xử lý một request, `TaskSchedulerThread` quét công việc đến hạn, còn `AsyncWorkerThread` là vai trò thực thi nền mà thiết kế giao việc cho. Một lớp worker có thể phục vụ nhiều job qua nhiều lượt chạy. Mô hình còn phân biệt các tiến trình trình duyệt người dùng, trình duyệt Admin, MySQL, ClamAV và sao lưu. [Khung nhìn thực thi Assignment 03](../baseline-logs/05-DESIGN-MECHANISMS-AND-VIEWS.md) · [Giải thích sáu tiến trình và ba nhóm luồng](tai-lieu-bao-ve-thiet-ke-kien-truc.md#31-vì-sao-chia-đúng-6-tiến-trình-và-3-nhóm-luồng-như-vậy)

**Ví dụ xác nhận lịch hẹn.** Một luồng HTTP trong tiến trình backend lưu lịch `CONFIRMED` và tạo job nhắc lịch. Đến thời điểm nhắc, luồng scheduler trong cùng tiến trình gọi handler để xử lý job. Hệ thống con thông báo ghi sự kiện outbox, rồi `NotificationWorker` lấy sự kiện và gửi qua kênh phù hợp. Lời gọi HTTP ban đầu có thể hoàn tất sau khi lưu lịch và job, trước khi thông báo đến người nhận. [AppointmentCoordinator](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/AppointmentCoordinator.java) · [NotificationWorker](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/notification/NotificationWorker.java)

#### Cách Spring kích hoạt công việc nền

`@EnableScheduling` bật hỗ trợ lập lịch. `@Scheduled` đăng ký phương thức cho bộ lập lịch Spring. `fixedDelay` đặt khoảng chờ tính từ lúc lượt chạy trước kết thúc. `initialDelay` đặt khoảng chờ trước lượt chạy đầu. `TaskScheduler` là abstraction của Spring cho lập lịch, còn bảng `scheduled_jobs` lưu công việc nghiệp vụ bền vững. [Tài liệu Spring Scheduling](https://docs.spring.io/spring-framework/reference/integration/scheduling.html) · [Cấu hình bộ lập lịch](../nckh-demo/src/main/resources/application.yml)

Trong mục 2.4.5, thiết kế trình bày vai trò luồng lập lịch và worker. Trong code, `JobPollingScheduler.poll()` gọi trực tiếp `ScheduledJobHandler` trên lượt chạy của scheduler. Handler nhận công việc đến hạn và dùng `TransactionTemplate` cho các thao tác cần giao dịch. `@EventListener(ApplicationReadyEvent.class)` gọi phục hồi khi ứng dụng sẵn sàng. Các job thực tế gồm mở/đóng ca, nhắc lịch hẹn và theo dõi hạn báo cáo. Worker thông báo, worker đồng bộ Khoa, heartbeat SSE và đối soát tệp cũng được kích hoạt bằng `@Scheduled`. [JobPollingScheduler](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/scheduler/JobPollingScheduler.java) · [ScheduledJobHandler](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/scheduler/ScheduledJobHandler.java) · [Đặc tả cơ chế nền](../baseline-logs/12-DM-DYNAMIC-VIEWS-UML25-FIX.md)

### 4.8. RestClient và tích hợp Nhà trường, Khoa

**`RestClient`** là client HTTP đồng bộ của Spring cho các lời gọi đi từ backend. `ClockConfig` tạo bean bằng `RestClient.Builder` và `SimpleClientHttpRequestFactory` với timeout kết nối 2,5 giây và timeout đọc 3,5 giây. `RestClientException` đại diện cho lỗi khi gọi và xử lý phản hồi. `RestClientResponseException` cho phép đọc mã trạng thái và header của phản hồi lỗi. [ClockConfig](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/config/ClockConfig.java) · [Tài liệu Spring REST clients](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html)

- **Nhà trường.** `UniversityApiAdapter` gọi `GET /students/{code}/academic` bên dưới URL tích hợp. Luồng hồ sơ dùng dữ liệu trả về để cập nhật các trường học vụ chính thức trong giao dịch local. [UniversityApiAdapter](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/university/UniversityApiAdapter.java) · [StudentProfileManager](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/StudentProfileManager.java)
- **Khoa.** Backend chốt payload và lưu `FacultySyncTask`. Worker gọi `POST /faculty/sync` kèm `Idempotency-Key`, phân loại kết quả, và có thể đưa tác vụ vào lần thử sau với cùng khóa. Việc gửi là bất đồng bộ ở mức nghiệp vụ vì worker chạy sau, dù lời gọi `RestClient` bên trong worker là đồng bộ. Hai API ngoài dùng WireMock trong demo. [FacultyApiClient](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/faculty/FacultyApiClient.java) · [FacultySyncWorker](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/faculty/FacultySyncWorker.java) · [Docker Compose](../nckh-demo/docker-compose.yml)

### 4.9. Audit, Spring Events và các hệ thống con

**Audit trail** ghi người thực hiện, hành động, đối tượng, thời điểm và kết quả để truy vết nghiệp vụ. `AuditLogSystem` lấy principal từ `SecurityContextHolder` và lấy thông tin request khi có qua `RequestContextHolder` và `ServletRequestAttributes`. `AdminDB` chèn bản ghi vào `audit_logs`. Trigger MySQL chặn sửa và xóa trên bảng. Lớp audit lọc dữ liệu nhạy cảm và che điểm ở kết quả đọc. [AuditLogSystem](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/audit/AuditLogSystem.java) · [Migration V1](../nckh-demo/src/main/resources/db/migration/V1__init_nckh_schema.sql)

`ApplicationEventPublisher` phát một sự kiện nội bộ ứng dụng. `@TransactionalEventListener` mặc định xử lý sau commit. `SecurityAlertEvaluator` lắng nghe sự kiện truy cập bị từ chối và áp dụng điều kiện cảnh báo cho quản trị viên trong giao dịch mới. Khi cần gửi thông báo, outbox lưu công việc gửi bền vững trong MySQL. [SecurityAlertEvaluator](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/audit/SecurityAlertEvaluator.java) · [Tài liệu sự kiện gắn với giao dịch](https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html)

| Hợp đồng hệ thống con trong Assignment 03 | Hiện thực và trách nhiệm |
| --- | --- |
| `IUniversityDBSystem` | `UniversityDBSystem` đọc dữ liệu học vụ qua adapter. |
| `IFacultyManagementSystem` | `FacultyManagementSystem` chuẩn bị việc gửi dữ liệu Khoa và đưa tác vụ vào hàng đợi bền vững. |
| `INotificationSystem` | `NotificationSystem` quản lý thông báo, người nhận và outbox. |
| `IFileSecurityAndStorageSystem` | `FileSecurityAndStorageSystem` điều phối kiểm tra, lưu và truy xuất tệp. |
| `IBackgroundJobSchedulerSystem` | `BackgroundJobSchedulerSystem` ghi lịch công việc nghiệp vụ để worker xử lý. |
| `IAuditLogSystem` | `AuditLogSystem` ghi và tra cứu dấu vết nghiệp vụ, bảo mật. |

Spring quản lý các lớp hiện thực như bean và tiêm chúng vào nơi gọi theo kiểu interface. Sáu hợp đồng này do nhóm thiết kế cho bài toán NCKH. [Thiết kế hệ thống con 1–3](../baseline-logs/11a-SSD-UNIVERSITY-FACULTY-NOTIFICATION.md) · [Thiết kế hệ thống con 4–6](../baseline-logs/11b-SSD-FILESECURITY-SCHEDULER-AUDIT.md) · [Các interface trong mã](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/interfaces)

### 4.10. Vận hành và kiểm thử

- **Spring Boot Actuator** cung cấp endpoint quan sát ứng dụng. Demo expose `health`, gọi qua `/actuator/health`. Cấu hình Compose khởi động cùng MySQL, WireMock, ClamAV và Mailpit. [application.yml](../nckh-demo/src/main/resources/application.yml) · [Docker Compose](../nckh-demo/docker-compose.yml)
- **`spring-boot-starter-test`** là nhóm dependency kiểm thử. JUnit 5 chạy các test, còn Mockito tạo đối tượng thay thế cho một số lớp. Ví dụ `WorkingDayCalendarTest` thay `AdminDB` để kiểm tra quy tắc ngày làm việc với cấu hình xác định. `mvn test` chạy unit test, còn `check-demo.py` là kịch bản E2E gọi HTTP và kiểm tra dữ liệu trên stack QA. [Cấu hình test](../nckh-demo/pom.xml) · [Hướng dẫn kiểm thử](../nckh-demo/README.md#kiểm-thử-tự-động-mvn-test-check-demopy--k6) · [check-demo.py](../nckh-demo/scripts/check-demo.py)

### 4.11. Khi nào cần đồng bộ thiết kế và demo

| Tình huống | Cách xử lý |
| --- | --- |
| Khác tên lớp, cấu trúc DTO hoặc URI | Nếu hành vi bắt buộc tương đương, ghi ánh xạ và chỉ đúng chỗ trong code khi demo. Ví dụ hình đặt lịch dùng `/api/appointments`, còn demo dùng `/api/v1/appointments` và trả `200` kèm `id`. |
| Khác kỹ thuật lưu trữ nội bộ | Ghi rõ sơ đồ JPA/Hibernate là mô tả của tài liệu thiết kế, demo dùng JDBC hay JPA ở từng luồng. Kiểm chứng quy tắc giao dịch, ràng buộc và kết quả quan sát được. |
| Khác cấu hình khi trình diễn | Ghi môi trường đang dùng và bật tùy chọn cần chứng minh. Ví dụ thiết kế phân tán chọn HTTPS/TLS 1.3, còn cấu hình Compose mặc định giúp chạy localhost qua HTTP. Khi cần chứng minh TLS, dùng cấu hình `compose.tls.yml` với kho khóa đã chuẩn bị. |
| Khác quyền, điều kiện xử lý, trạng thái hoặc tác dụng phụ bắt buộc | Đối chiếu lại yêu cầu, xác định phần cần sửa và cập nhật kiểm thử hoặc kịch bản demo. Ví dụ, giảng viên chỉ được xác nhận lịch do mình phụ trách và lịch đã xác nhận cần có tác vụ nhắc. |
| Tiêu chí chấm yêu cầu biểu đồ mô tả chính xác bản đang chạy | Cập nhật các hình liên quan theo demo, gồm dữ liệu, mã trạng thái và bước xử lý. Với yêu cầu nghiệp vụ còn thiếu, cập nhật hiện thực và kiểm thử trước khi chỉnh biểu đồ tương ứng. |

Đối chiếu thêm tại [Bảng ánh xạ API thiết kế và demo](anh-xa-api-thiet-ke-va-demo.md) và [hướng dẫn bật TLS của demo](../nckh-demo/README.md#tùy-chọn-tls-13-và-chế-độ-tiết-kiệm-ram-mock-clamav).

### 4.12. Tổng hợp mẫu thiết kế trong 8 cơ chế và cách hiện thực bằng Spring Boot

Trong tài liệu *Xác định các cơ chế thiết kế* (DM), mỗi cơ chế cài đặt (`2.4.1` đến `2.4.8`) được đặc tả như một mẫu cộng tác tái sử dụng qua 21 vai trò `<<role>>` (bảng `Pattern Binding`), kết hợp các mẫu GoF, mẫu doanh nghiệp (PoEAA / Enterprise Integration) và cơ chế khung ứng dụng Spring Boot. Bảng dưới đây giúp đối chiếu nhanh từ tên mẫu thiết kế trong buổi bảo vệ sang đúng lớp thực thi trong `nckh-demo`:

| Mục DM | Cơ chế | Mẫu thiết kế & kiến trúc áp dụng | Cách Spring Boot & `nckh-demo` hiện thực |
| --- | --- | --- | --- |
| 2.4.1 | Bảo mật | **Intercepting Filter / Chain of Responsibility**, **Protection Proxy**, **RBAC + Object-Level Access Control**, **Facade / Gatekeeper (Fail-Closed)** | `SecurityFilterChain` + `OpaqueSessionAuthFilter` xác thực cookie phiên và CSRF; `@PreAuthorize` tạo proxy kiểm tra vai trò; `FileSecurityAndStorageSystem` ẩn kiểm tra định dạng, quét `ClamAvScanClient` đồng bộ, lưu tệp và kiểm tra quyền đối tượng (`findById` -> kiểm tra quyền -> `403` + audit `REQUIRES_NEW`). |
| 2.4.2 | Lưu trữ bền vững | **Repository**, **Data Mapper**, **Unit of Work & Identity Map**, **Object Pool**, **Claim-Check (Metadata Separation)** | 6 lớp `*DB` (`@Repository`) qua `SqlStore` (`JdbcTemplate`) và `EvaluationRecordRepository` (`JpaRepository` / Hibernate `EntityManager`); `DataSource` HikariCP; tách tệp nhị phân ra kho tệp và giữ `AttachmentMetadata` trong MySQL. |
| 2.4.3 | Giao dịch và đồng thời | **AOP Proxy / Interceptor**, **Pessimistic Row Lock + Canonical Lock Ordering**, **Optimistic Offline Lock**, **Database Invariant Guard & Bounded Retry** | `@Transactional` (`TransactionInterceptor` + `PlatformTransactionManager`) và `TransactionTemplate`; `SELECT ... FOR UPDATE` khóa `Account (SV) -> ResearchTopic`; `@Version` trên `EvaluationRecord`; ràng buộc `UNIQUE` trên `student_period_memberships` và `evaluation_records`. |
| 2.4.4 | Giao tiếp | **Transactional Outbox**, **Producer-Consumer (Polling Publisher)**, **Strategy / Channel Abstraction**, **Server-Push Observer** | `NotificationSystem` ghi `Notification`, `NotificationRecipient` và `OutboxEvent` trong cùng giao dịch; `NotificationWorker` đọc bản ghi đã commit và phát qua `SsePublisherRegistry` (`SseEmitter`) hoặc `EmailNotificationChannel` (`JavaMailSender`). |
| 2.4.5 | Tiến trình chạy ngầm | **Persistent Scheduler-Worker**, **Optimistic Version Guard (Idempotent Consumer)**, **Startup Recovery / Reconciliation** | Bảng `scheduled_jobs` lưu bền vững `scheduleVersion`; `JobPollingScheduler` (`@Scheduled`) chuyển việc cho `ScheduledJobHandler`; `@EventListener(ApplicationReadyEvent.class)` phục hồi job bị ngắt hoặc bị lỡ khi khởi động lại. |
| 2.4.6 | Giao tiếp hệ thống ngoài | **Adapter**, **Subsystem Proxy / Facade**, **Persistent Retry + Exponential Backoff + Idempotency Key** | `UniversityDBSystem` + `UniversityApiAdapter` (`RestClient` timeout hữu hạn, chỉ đọc); `FacultyManagementSystem` chốt `approvedPayload` + `idempotencyKey` vào `FacultySyncTask`, `FacultySyncWorker` gửi `POST /faculty/sync` ngoài khóa nghiệp vụ. |
| 2.4.7 | Ghi nhật ký | **DTO**, **Append-Only Immutable Log**, **Detached Copy / Projection Masking**, **Split Transaction Policy (`REQUIRED` / `REQUIRES_NEW`)**, **Observer (Internal Event)** | `AuditEvent` và `AuditLogFilter`; bảng `audit_logs` kèm trigger chặn `UPDATE`/`DELETE`; `AuditLogSystem` che điểm trên kết quả đọc cho Admin; `ApplicationEventPublisher` + `@TransactionalEventListener` kích hoạt `SecurityAlertEvaluator`. |
| 2.4.8 | Phân tán | **Thin Client - Fat Server**, **Front Controller**, **DTO Boundary / Anti-Corruption Layer**, **Centralized Exception Handler**, **Server-Push + Pull Catch-Up** | 21 Form/View JS cùng nguồn gốc gọi `api.js` (`Fetch API`) và `EventSource`; `DispatcherServlet` định tuyến tới 15 `*ApiController`; Java `record` DTO + Jackson `ObjectMapper`; `ApiExceptionHandler` (`@RestControllerAdvice`); `SseEmitter` kết hợp `GET` bù thông báo khi nối lại. |

Khi trả lời hội đồng về mối liên hệ giữa mẫu thiết kế và mã Spring Boot, nên tách bạch ba ý: (1) **Dependency Injection** (`IoC`) của Spring giúp hiện thực nguyên lý *Dependency Inversion* giữa tầng `Application` và 6 hợp đồng `I*System`; (2) một cơ chế thiết kế trong DM thường ghép nhiều mẫu GoF, PoEAA và Enterprise thay vì gán ép 1-1 mỗi cơ chế với một mẫu GoF duy nhất; (3) với phần Persistence (`2.4.2`), tài liệu DM đặc tả theo JPA/Hibernate chuẩn, còn `nckh-demo` dùng `JdbcTemplate` cho phần lớn lớp `*DB` và dùng JPA `@Entity`/`@Version` ở `EvaluationRecord` như đã ghi rõ ở Mục `4.4` và `4.11`. Xem thêm phân tích chi tiết 27 sơ đồ và 21 vai trò `<<role>>` tại [Tài liệu bảo vệ Thiết kế kiến trúc](tai-lieu-bao-ve-thiet-ke-kien-truc.md#23-tổng-hợp-các-mẫu-thiết-kế-design--architectural-patterns-và-pattern-binding-trong-8-cơ-chế).

## 5. Hai luồng thực tế trong bài tập lớn

### UC 2.16 và 2.18 · Đặt và xác nhận lịch hẹn

Sinh viên mở trang đặt lịch, xem khung giờ rảnh của giảng viên qua `GET /api/v1/appointments/schedule-note/{lecturer}`, rồi gửi `POST /api/v1/appointments`. Ví dụ request dưới đây dùng ID minh họa và cần thay bằng ID thuộc nhóm đang demo cùng khung giờ tương lai. [Biểu mẫu đặt lịch](../nckh-demo/src/main/resources/static/js/forms/AppointmentBookingForm.js)

```http
POST /api/v1/appointments HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Cookie: NCKH_SESSION=<phien>; XSRF-TOKEN=<token>
X-CSRF-TOKEN: <token>

{
  "topicId": "<ma-de-tai>",
  "lecturerId": "<ma-giang-vien>",
  "startTime": "2027-01-15T09:00:00",
  "endTime": "2027-01-15T09:30:00",
  "meetingMode": "OFFLINE",
  "location": "Phòng 302",
  "content": "Trao đổi về báo cáo định kỳ"
}
```

`AppointmentApiController.book()` nhận `AppointmentInput` và gọi `AppointmentCoordinator.book()`. Service kiểm tra giờ hẹn, tư cách thành viên, giảng viên hướng dẫn và lịch trùng. Nếu hợp lệ, hệ thống lưu yêu cầu `PENDING`, ghi thông báo cho giảng viên và trả JSON dạng `{"id":"<ma-lich-hen>"}`. Khi giảng viên gọi `POST /api/v1/appointments/{id}/confirm`, service kiểm tra trạng thái và xung đột, cập nhật thành `CONFIRMED` và lập tác vụ nhắc trước giờ hẹn 30 phút. [Controller lịch hẹn](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/AppointmentApiController.java) · [Nghiệp vụ lịch hẹn](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/AppointmentCoordinator.java)

### UC 2.5 và 2.9 · Nộp và theo dõi báo cáo

1. Sinh viên mở tab **Báo cáo** của đề tài. `GET /api/v1/workspaces/{id}` cung cấp hạn nộp, danh sách báo cáo và cờ `submissionsOpen` để giao diện quyết định có hiển thị nút nộp hay không. [Workspace controller](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/ResearchWorkspaceApiController.java) · [Giao diện workspace](../nckh-demo/src/main/resources/static/js/views/ResearchWorkspaceView.js)
2. `POST /api/v1/reports/topics/{topic}` gửi hai phần multipart. `data` chứa JSON gồm loại báo cáo, số mốc và ghi chú. `file` chứa tệp báo cáo. Giao diện tạo `Idempotency-Key` cho lần nộp. Nếu người dùng gửi lại cùng khóa cho cùng đề tài và thao tác đã hoàn tất, service trả ID cũ để tránh tạo thêm phiên bản do gửi lặp. [Biểu mẫu nộp báo cáo](../nckh-demo/src/main/resources/static/js/forms/ReportSubmissionForm.js) · [Nghiệp vụ báo cáo](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/ReportTrackingManager.java)
3. `ReportTrackingManager` kiểm tra thành viên và cửa sổ nộp, chuyển tệp qua hệ thống con kiểm tra và lưu trữ, rồi ghi báo cáo cùng thông báo. Giảng viên xem danh sách qua `GET /api/v1/reports/tracking` và gửi điểm, nhận xét qua `PUT /api/v1/reports/{id}/evaluation`. Các thao tác ghi nghiệp vụ được khai báo `@Transactional`, giúp các thay đổi trong cùng giao dịch CSDL được commit hoặc rollback cùng nhau. [Controller báo cáo](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/ProgressReportApiController.java) · [Spring Framework về `@Transactional`](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)

## 6. Chạy và minh họa

Chạy từ thư mục `nckh-demo` khi Docker Engine đang hoạt động. Compose khởi động backend, MySQL và các dịch vụ hỗ trợ. Flyway áp dụng migration để chuẩn bị schema. Actuator cung cấp endpoint kiểm tra trạng thái ứng dụng. [Hướng dẫn chạy demo](../nckh-demo/README.md#chạy-bằng-docker) · [Dockerfile](../nckh-demo/Dockerfile) · [Docker Compose](../nckh-demo/docker-compose.yml)

```powershell
docker compose up -d --build
Invoke-RestMethod 'http://localhost:8080/actuator/health'
Invoke-RestMethod 'http://localhost:8080/api/v1/topics'
```

Khi minh họa trong buổi bảo vệ, mở **Network** trong công cụ phát triển của trình duyệt, thực hiện một lần đặt lịch hoặc nộp báo cáo, rồi đối chiếu request với controller, service và lớp `*DB`. Với lịch hẹn, có thể mở thêm phiên giảng viên để thấy yêu cầu xuất hiện và theo dõi lần xác nhận. [Hướng dẫn tài khoản demo](../nckh-demo/README.md#tài-khoản-demo-và-ca-sử-dụng) · [Ánh xạ API theo ca sử dụng](anh-xa-api-thiet-ke-va-demo.md)
