# Baseline Log 10a — Thiết kế Ca sử dụng theo từng bước tích hợp: UC 2.1 – UC 2.5

> **Phạm vi:** Hiện thực hóa thiết kế theo từng bước tích hợp (*Subsystem Interfaces → Security → Persistence & Transaction → Distribution Web API → Integrated Final Design*) kèm **100% mã PlantUML** (Sequence Diagram + VOPC liền kề) cho 5 ca sử dụng đầu tiên: **UC 2.1 (Đăng nhập)**, **UC 2.2 (Tra cứu đề tài)**, **UC 2.3 (Quản lý hồ sơ cá nhân)**, **UC 2.4 (Đăng ký đề tài)** và **UC 2.5 (Nộp báo cáo)**.
> **Tuân thủ quy ước:** Tham chiếu [10-USE-CASE-DESIGN-TEMPLATE-AND-UNIFICATION.md](file:///home/antigravity/.gemini/jetski/brain/v1/default/jetski_remote_agents_3p_devbox/31edcb71-38e9-4eef-9b43-305fa4126bce/10-USE-CASE-DESIGN-TEMPLATE-AND-UNIFICATION.md) — bỏ hoàn toàn stereotype phân tích (`boundary/control/entity`), dùng `:` trước tên lớp trên Sequence, không vẽ mũi tên đi ra từ `<<Interface>>`, không đưa lớp `Database`, tên hàm `camelCase`.

---

## 2.1. Đăng nhập (UC 2.1)

### Bảng 2.1 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.1)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `SignInForm` | `SignInForm` (`Presentation`) | HTML5/CSS3/JS gửi `Fetch API` `POST /api/auth/login` (HTTPS/JSON); không đọc cookie `HttpOnly`. |
| *(phát sinh từ `DA`)* | `AuthApiController` (`Application::Web API`) | Ánh xạ `LoginRequestDTO` / `AuthResultDTO`, gắn `Set-Cookie` (`Secure; HttpOnly; SameSite`), trả `401` lỗi chung. |
| `AuthenticationManager` | `AuthenticationManager` (`Application::User Activities`) | Điều phối kiểm tra khóa tạm (5 lần/5 phút → khóa 30 phút, `R-02`), ủy quyền xác thực, lập phiên & ghi audit. |
| `Account` + 5 lớp con | `Account`, `Role`, `AccountRole` (`Domain::User`) | RBAC đa vai trò (`R-04`), `passwordHash` (BCrypt), `failedLoginAttempts`, `failedWindowStart`, `lockedUntil`. |
| *(phát sinh từ `DM/DE`)* | `AuthenticationProvider`, `SessionTokenStore`, `UserDB`, `IAuditLogSystem` | `R-01` (xác thực trực tiếp trên `UserDB`, **không gọi `IUniversityDBSystem`**); `SessionTokenStore` lưu bảng phiên MySQL (30p sliding idle timeout, `A1–A3`); `IAuditLogSystem` (`REQUIRES_NEW` khi thất bại). |

### 2.1.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)
- Thay mô hình kế thừa 5 lớp con của `Account` bằng bộ `Account` – `AccountRole` – `Role` (`R-04`).
- Tích hợp giao diện `IAuditLogSystem` để đóng gói ghi nhật ký xác thực (thành công/thất bại/khóa tạm thời); không đưa `IUniversityDBSystem` theo `R-01`.

```plantuml
@startuml
title Hình 2.1.1a — Biểu đồ tuần tự UC 2.1 Đăng nhập (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "User" as U
participant ":SignInForm" as Form
participant ":AuthenticationManager" as Mgr
participant ":Account" as Acc
participant ":IAuditLogSystem" as IAudit

U -> Form : enterCredentials(username, password)
activate Form
U -> Form : submitSignIn()
Form -> Mgr : login(username, password, ipAddress)
activate Mgr
Mgr -> Acc : verifyCredentials(password)
activate Acc
Acc --> Mgr : authValid
deactivate Acc
alt Valid & ACTIVE
  Mgr -> Acc : getActiveRoles()
  activate Acc
  Acc --> Mgr : roles
  deactivate Acc
  Mgr -> IAudit : recordImmutableLog(loginSuccessEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : authResult
else Invalid credentials or LOCKED
  Mgr -> IAudit : recordImmutableLog(loginFailedEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : authError
end
deactivate Mgr
Form --> U : displayResult()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.1.1b — VOPC UC 2.1 Đăng nhập (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class SignInForm {
  (from Presentation)
  --
  +enterCredentials(username : String, password : String) : void
  +submitSignIn() : void
  +displayResult() : void
}

class AuthenticationManager {
  (from Application::User Activities)
  --
  +login(username : String, password : String, ipAddress : String) : LoginOutcome
}

class Account {
  (from Business Services::Domain::User)
  -accountId : String
  -username : String
  -passwordHash : String
  -status : AccountStatusEnum
  --
  +verifyCredentials(rawPassword : String) : boolean
  +getActiveRoles() : List<Role>
}

class AccountRole {
  (from Business Services::Domain::User)
  -accountId : String
  -roleId : String
}

class Role {
  (from Business Services::Domain::User)
  -roleId : String
  -roleCode : String
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

SignInForm "1" --> "1" AuthenticationManager
AuthenticationManager "1" --> "0..*" Account
AuthenticationManager ..> IAuditLogSystem
Account "1" -- "0..*" AccountRole
Role "1" -- "0..*" AccountRole
@enduml
```

### 2.1.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- Tách logic đối chiếu mật khẩu băm BCrypt cho `AuthenticationProvider` (Spring Security + `UserDetailsService` + `BCryptPasswordEncoder`).
- Bổ sung `SessionTokenStore` (lưu trạng thái phiên trên bảng phiên MySQL kèm `lastAccessedAt`, chính sách **30 phút không hoạt động — sliding idle timeout**).
- Phân tách rõ 2 nhánh lỗi xác thực (`A2`): (a) tài khoản tồn tại nhưng sai mật khẩu → tăng bộ đếm cửa sổ 5 phút (`failedWindowStart`, `failedLoginAttempts`), đủ 5 lần khóa 30 phút (`lockedUntil`), ghi `AuditEvent` với `REQUIRES_NEW`; (b) tài khoản không tồn tại → chỉ ghi bộ đếm IP/username và `AuditEvent (actorType = UNAUTHENTICATED, REQUIRES_NEW)`. Mọi lỗi xác thực trả thông báo lỗi chung để không lộ sự tồn tại tài khoản.

```plantuml
@startuml
title Hình 2.1.2a — Biểu đồ tuần tự UC 2.1 Đăng nhập (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "User" as U
participant ":SignInForm" as Form
participant ":AuthenticationManager" as Mgr
participant ":AuthenticationProvider" as AuthProv
participant ":SessionTokenStore" as TokenStore
participant ":IAuditLogSystem" as IAudit

U -> Form : submitSignIn(username, password)
activate Form
Form -> Mgr : login(username, password, ipAddress)
activate Mgr
Mgr -> Mgr : checkTemporaryLock(username, ipAddress)
alt Temporarily locked
  Mgr -> IAudit : recordImmutableLog(lockedAttemptEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : genericAuthError
else Not locked
  Mgr -> AuthProv : authenticate(usernamePasswordToken)
  activate AuthProv
  note right of AuthProv
    UserDetailsService + BCryptPasswordEncoder
    verify passwordHash & account status
  end note
  alt Authenticated & ACTIVE
    AuthProv --> Mgr : authentication(accountId, roles)
    deactivate AuthProv
    Mgr -> TokenStore : createToken(accountId, roles)
    activate TokenStore
    TokenStore --> Mgr : opaqueToken
    deactivate TokenStore
    Mgr -> IAudit : recordImmutableLog(loginSuccessEvent)
    activate IAudit
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Form : authSuccess(opaqueToken, roles)
  else Account exists, invalid password
    AuthProv --> Mgr : badCredentials(account)
    Mgr -> Mgr : recordFailedAttemptIn5MinWindow(account, ipAddress)
    Mgr -> IAudit : recordImmutableLog(failedEvent)
    activate IAudit
    note right of IAudit : Propagation.REQUIRES_NEW
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Form : genericAuthError
  else Account not found
    AuthProv --> Mgr : userNotFound()
    Mgr -> IAudit : recordImmutableLog(unauthenticatedEvent)
    activate IAudit
    note right of IAudit : actorType = UNAUTHENTICATED\nPropagation.REQUIRES_NEW
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Form : genericAuthError
  end
end
deactivate Mgr
Form --> U : renderOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.1.2b — VOPC UC 2.1 Đăng nhập (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class SignInForm {
  (from Presentation)
  --
  +submitSignIn(username : String, password : String) : void
  +renderOutcome() : void
}

class AuthenticationManager {
  (from Application::User Activities)
  --
  +login(username : String, password : String, ipAddress : String) : LoginOutcome
  +logout(token : String) : void
  -checkTemporaryLock(username : String, ipAddress : String) : boolean
}

class AuthenticationProvider {
  (from Middleware::Security Framework)
  --
  +authenticate(authentication : Authentication) : Authentication
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +createToken(accountId : String, roles : List<Role>) : String
  +validate(token : String) : SessionContext
  +revoke(token : String) : void
  +revokeByAccountId(accountId : String) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

SignInForm "1" --> "1" AuthenticationManager
AuthenticationManager "1" --> "1" AuthenticationProvider
AuthenticationManager "1" --> "1" SessionTokenStore
AuthenticationManager ..> IAuditLogSystem
@enduml
```

### 2.1.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững (`with Persistence & Transaction`)
- Tích hợp `UserDB` (`Business Services::Persistence`) để truy xuất `Account` (`findByUsername`) và cập nhật nguyên tử bộ đếm thất bại/mở khóa (`saveLoginAttemptState`) trong giao dịch `REQUIRES_NEW` nhằm đảm bảo bộ đếm sai không bị rollback khi ném ngoại lệ xác thực.

```plantuml
@startuml
title Hình 2.1.3a — Biểu đồ tuần tự UC 2.1 Đăng nhập (Bước 3: Tích hợp Persistence)
autonumber
skinparam shadowing false

actor "User" as U
participant ":SignInForm" as Form
participant ":AuthenticationManager" as Mgr
participant ":AuthenticationProvider" as AuthProv
participant ":UserDB" as UserDB
participant ":SessionTokenStore" as TokenStore
participant ":IAuditLogSystem" as IAudit

U -> Form : submitSignIn(username, password)
activate Form
Form -> Mgr : login(username, password, ipAddress)
activate Mgr
Mgr -> UserDB : findByUsername(username)
activate UserDB
UserDB --> Mgr : accountOrNull
deactivate UserDB
Mgr -> Mgr : checkTemporaryLock(username, ipAddress)
Mgr -> AuthProv : authenticate(usernamePasswordToken)
activate AuthProv
AuthProv -> UserDB : findByUsername(username)
activate UserDB
UserDB --> AuthProv : accountWithRoles
deactivate UserDB
alt Password valid & ACTIVE
  AuthProv --> Mgr : authentication(accountId, roles)
  deactivate AuthProv
  Mgr -> UserDB : saveLoginAttemptState(resetAccount)
  activate UserDB
  UserDB --> Mgr : void
  deactivate UserDB
  Mgr -> TokenStore : createToken(accountId, roles)
  activate TokenStore
  TokenStore --> Mgr : opaqueToken
  deactivate TokenStore
  Mgr -> IAudit : recordImmutableLog(loginSuccessEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : authSuccess(opaqueToken, roles)
else Account exists, invalid password
  AuthProv --> Mgr : badCredentials
  Mgr -> UserDB : saveLoginAttemptState(incrementedAccount)
  activate UserDB
  note right of UserDB : Propagation.REQUIRES_NEW\nLock 30m if 5 fails in 5m
  UserDB --> Mgr : void
  deactivate UserDB
  Mgr -> IAudit : recordImmutableLog(failedEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : genericAuthError
else Account not found
  AuthProv --> Mgr : userNotFound
  Mgr -> IAudit : recordImmutableLog(unauthenticatedEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : genericAuthError
end
deactivate Mgr
Form --> U : renderOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.1.3b — VOPC UC 2.1 Đăng nhập (Bước 3: Tích hợp Persistence)
skinparam classAttributeIconSize 0
skinparam shadowing false

class SignInForm {
  (from Presentation)
  --
  +submitSignIn(username : String, password : String) : void
}

class AuthenticationManager {
  (from Application::User Activities)
  --
  +login(username : String, password : String, ipAddress : String) : LoginOutcome
  -checkTemporaryLock(username : String, ipAddress : String) : boolean
}

class AuthenticationProvider {
  (from Middleware::Security Framework)
  --
  +authenticate(authentication : Authentication) : Authentication
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +createToken(accountId : String, roles : List<Role>) : String
}

class UserDB {
  (from Business Services::Persistence)
  --
  +findByUsername(username : String) : Account
  +saveLoginAttemptState(account : Account) : void
}

class Account {
  (from Business Services::Domain::User)
  -accountId : String
  -username : String
  -passwordHash : String
  -status : AccountStatusEnum
  -failedLoginAttempts : int
  -failedWindowStart : DateTime
  -lockedUntil : DateTime
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

SignInForm "1" --> "1" AuthenticationManager
AuthenticationManager "1" --> "1" AuthenticationProvider
AuthenticationManager "1" --> "1" SessionTokenStore
AuthenticationManager "1" --> "1" UserDB
AuthenticationManager ..> IAuditLogSystem
AuthenticationProvider "1" --> "1" UserDB
UserDB "1" --> "0..*" Account
@enduml
```

### 2.1.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- Trình duyệt (`SignInForm`, HTML5/CSS3/JS) gửi `POST /api/auth/login` (HTTPS/JSON) mang `LoginRequestDTO` qua `Fetch API` tới `AuthApiController` (`Application::Web API`).
- `AuthApiController` không tuần tự hóa thực thể JPA; khi thành công trả `HTTP 200 OK` kèm header `Set-Cookie: NCKH_SESSION=<opaqueToken>; HttpOnly; Secure; SameSite=Lax` và `AuthResultDTO` (không chứa token trong body để JS không lưu vào `localStorage`); khi thất bại trả thống nhất `HTTP 401 Unauthorized` với thông báo lỗi chung.

```plantuml
@startuml
title Hình 2.1.4a — Biểu đồ tuần tự UC 2.1 Đăng nhập (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "User" as U
participant ":SignInForm" as Form
participant ":AuthApiController" as Api
participant ":AuthenticationManager" as Mgr

U -> Form : submitSignIn(username, password)
activate Form
Form -> Api : POST /api/auth/login (LoginRequestDTO, HTTPS/JSON)
activate Api
Api -> Mgr : login(req.username, req.password, clientIp)
activate Mgr
alt Success
  Mgr --> Api : authResult(opaqueToken, userSummary, roles)
  Api --> Form : HTTP 200 OK + Set-Cookie(HttpOnly, Secure, SameSite) + AuthResultDTO
else Failure
  Mgr --> Api : AuthenticationException
  deactivate Mgr
  Api --> Form : HTTP 401 Unauthorized (ErrorDTO: genericAuthError)
end
deactivate Api
Form --> U : redirectDashboardOrShowError()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.1.4b — VOPC UC 2.1 Đăng nhập (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class SignInForm {
  (from Presentation)
  --
  +submitSignIn(username : String, password : String) : void
  +redirectDashboardOrShowError() : void
}

class AuthApiController {
  (from Application::Web API)
  --
  +postLogin(request : LoginRequestDTO, httpReq : HttpServletRequest) : ResponseEntity<AuthResultDTO>
  +postLogout(httpReq : HttpServletRequest) : ResponseEntity<Void>
}

class AuthenticationManager {
  (from Application::User Activities)
  --
  +login(username : String, password : String, ipAddress : String) : LoginOutcome
  +logout(token : String) : void
}

SignInForm ..> AuthApiController : HTTPS/JSON (Fetch API)
AuthApiController "1" --> "1" AuthenticationManager
@enduml
```

### 2.1.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.1)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. **Luồng chính:** Người dùng nhập `username`, `password` trên `SignInForm` → `Fetch API` gửi `POST /api/auth/login` (HTTPS/JSON kèm kiểm tra Origin/SameSite chống login-CSRF) tới `AuthApiController` → `AuthenticationManager.login(username, password, ipAddress)` kiểm tra chặn tạm thời qua `checkTemporaryLock(username, ipAddress)` (kết hợp `LoginAttemptTracker.isBlocked(username, ipAddress)` và trạng thái `lockedUntil` trong `UserDB`) → ủy quyền `AuthenticationProvider.authenticate(...)` (`UserDetailsService` + `BCryptPasswordEncoder`) xác thực mật khẩu, trạng thái `ACTIVE` và có ít nhất một vai trò hiệu lực trong `AccountRole` → đặt lại bộ đếm sai (`UserDB.saveLoginAttemptState` và `LoginAttemptTracker.resetOnSuccess`) → tạo phiên phía máy chủ qua `SessionTokenStore.createToken(accountId, roles)` (bảng phiên MySQL, 30p sliding idle timeout) → ghi `IAuditLogSystem.recordImmutableLog(loginSuccessEvent)` → trả `LoginOutcome` (nội bộ chứa `opaqueToken`, `accountId`, `roles`). `AuthApiController` **chỉ đặt `opaqueToken` vào header `Set-Cookie` (`Secure; HttpOnly; SameSite=Lax`)** và ánh xạ phần công khai sang `AuthResultDTO` (không chứa token/passwordHash) trả `HTTP 200 OK` → trình duyệt chuyển hướng theo vai trò và mở kênh `EventSource` SSE.
2. **Luồng ngoại lệ:**
   - **Tài khoản tồn tại, sai mật khẩu:** cập nhật nguyên tử `failedWindowStart`/`failedLoginAttempts` (đủ 5 lần trong 5 phút đặt `lockedUntil = now + 30m`) qua `UserDB.saveLoginAttemptState` (`REQUIRES_NEW`), tăng bộ đếm IP/username qua `LoginAttemptTracker.recordIpUsernameFailure` và ghi `IAuditLogSystem.recordImmutableLog` (`REQUIRES_NEW`, kích hoạt cảnh báo Admin ≤ 1 phút nếu chạm ngưỡng khóa); trả `HTTP 401` lỗi chung.
   - **Tài khoản không tồn tại:** **không cập nhật `Account` null**; chỉ tăng bộ đếm nguyên tử theo IP/username qua `LoginAttemptTracker.recordIpUsernameFailure(username, ipAddress)` (chặn tạm thời nếu vượt ngưỡng) và ghi `IAuditLogSystem.recordImmutableLog(actorType = UNAUTHENTICATED)` (`REQUIRES_NEW`); trả `HTTP 401` lỗi chung.
   - **Tài khoản đang bị khóa (`LOCKED` / tạm khóa 30p / không có vai trò hiệu lực):** ghi `AuditEvent` (`REQUIRES_NEW`) và trả `HTTP 401` lỗi chung để tránh lộ sự tồn tại hoặc trạng thái nội bộ của tài khoản.

```plantuml
@startuml
title Hình 2.1.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.1: Đăng nhập (Integrated Final)
autonumber
skinparam shadowing false

actor "User" as U
participant ":SignInForm" as Form
participant ":AuthApiController" as Api
participant ":AuthenticationManager" as Mgr
participant ":LoginAttemptTracker" as Tracker
participant ":AuthenticationProvider" as AuthProv
participant ":UserDB" as UserDB
participant ":SessionTokenStore" as TokenStore
participant ":IAuditLogSystem" as IAudit

U -> Form : enterCredentials(username, password)
activate Form
U -> Form : submitSignIn()
Form -> Api : POST /api/auth/login (LoginRequestDTO, HTTPS/JSON + Origin/CSRF)
activate Api
Api -> Mgr : login(username, password, ipAddress)
activate Mgr
Mgr -> Tracker : isBlocked(username, ipAddress)
activate Tracker
Tracker --> Mgr : ipBlocked
deactivate Tracker
Mgr -> UserDB : findByUsername(username)
activate UserDB
UserDB --> Mgr : accountOrNull
deactivate UserDB
Mgr -> Mgr : checkTemporaryLock(username, ipAddress)

alt Temporarily locked (IP/account) or permanently LOCKED
  Mgr -> IAudit : recordImmutableLog(lockedAttemptEvent)
  activate IAudit
  note right of IAudit : Propagation.REQUIRES_NEW
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Api : throw AuthenticationException
  Api --> Form : HTTP 401 Unauthorized (genericAuthError)
  Form --> U : displayGenericAuthError()
else Eligible to authenticate
  Mgr -> AuthProv : authenticate(usernamePasswordToken)
  activate AuthProv
  AuthProv -> UserDB : findByUsername(username)
  activate UserDB
  UserDB --> AuthProv : accountWithRoles
  deactivate UserDB
  alt Password matches BCrypt & ACTIVE & has active roles
    AuthProv --> Mgr : authentication(accountId, roles)
    deactivate AuthProv
    Mgr -> UserDB : saveLoginAttemptState(resetAccount)
    activate UserDB
    UserDB --> Mgr : void
    deactivate UserDB
    Mgr -> Tracker : resetOnSuccess(username, ipAddress)
    activate Tracker
    Tracker --> Mgr : void
    deactivate Tracker
    Mgr -> TokenStore : createToken(accountId, roles)
    activate TokenStore
    note right of TokenStore : MySQL session table\n30m sliding idle timeout
    TokenStore --> Mgr : opaqueToken
    deactivate TokenStore
    Mgr -> IAudit : recordImmutableLog(loginSuccessEvent)
    activate IAudit
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Api : LoginOutcome(opaqueToken, userSummary, roles)
    note right of Api : Set opaqueToken ONLY in Set-Cookie;\nmap public fields to AuthResultDTO
    Api --> Form : HTTP 200 OK + Set-Cookie(Secure, HttpOnly, SameSite) + AuthResultDTO
    Form --> U : redirectByRoleAndOpenSse()
  else Account exists, invalid password
    AuthProv --> Mgr : badCredentials
    Mgr -> UserDB : saveLoginAttemptState(updatedFailCountAccount)
    activate UserDB
    note right of UserDB : REQUIRES_NEW: 5 fails / 5m -> lock 30m
    UserDB --> Mgr : void
    deactivate UserDB
    Mgr -> Tracker : recordIpUsernameFailure(username, ipAddress)
    activate Tracker
    Tracker --> Mgr : void
    deactivate Tracker
    Mgr -> IAudit : recordImmutableLog(loginFailedEvent)
    activate IAudit
    note right of IAudit : REQUIRES_NEW
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Api : throw AuthenticationException
    Api --> Form : HTTP 401 Unauthorized (genericAuthError)
    Form --> U : displayGenericAuthError()
  else Account not found
    AuthProv --> Mgr : userNotFound
    Mgr -> Tracker : recordIpUsernameFailure(username, ipAddress)
    activate Tracker
    note right of Tracker : Atomic IP/username failure counter\n(never update null Account)
    Tracker --> Mgr : void
    deactivate Tracker
    Mgr -> IAudit : recordImmutableLog(unauthenticatedEvent)
    activate IAudit
    note right of IAudit : actorType = UNAUTHENTICATED\nREQUIRES_NEW
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Api : throw AuthenticationException
    deactivate Mgr
    Api --> Form : HTTP 401 Unauthorized (genericAuthError)
    deactivate Api
    Form --> U : displayGenericAuthError()
  end
end
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.1.5b — VOPC Thiết kế cuối cùng UC 2.1: Đăng nhập (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class SignInForm {
  (from Presentation)
  --
  +enterCredentials(username : String, password : String) : void
  +submitSignIn() : void
  +redirectByRoleAndOpenSse() : void
  +displayGenericAuthError() : void
}

class AuthApiController {
  (from Application::Web API)
  --
  +postLogin(req : LoginRequestDTO, httpReq : HttpServletRequest) : ResponseEntity<AuthResultDTO>
  +postLogout(httpReq : HttpServletRequest) : ResponseEntity<Void>
}

class AuthenticationManager {
  (from Application::User Activities)
  --
  +login(username : String, password : String, ipAddress : String) : LoginOutcome
  +logout(token : String) : void
  -checkTemporaryLock(username : String, ipAddress : String) : boolean
}

class LoginAttemptTracker {
  (from Middleware::Security Framework)
  --
  +isBlocked(username : String, ip : String) : boolean
  +recordIpUsernameFailure(username : String, ip : String) : void
  +resetOnSuccess(username : String, ip : String) : void
}

class AuthenticationProvider {
  (from Middleware::Security Framework)
  --
  +authenticate(authentication : Authentication) : Authentication
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +createToken(accountId : String, roles : List<Role>) : String
  +validate(token : String) : SessionContext
  +revoke(token : String) : void
  +revokeDbSessionsInTx(accountId : String) : void
}

class UserDB {
  (from Business Services::Persistence)
  --
  +findByUsername(username : String) : Account
  +saveLoginAttemptState(account : Account) : void
}

class Account {
  (from Business Services::Domain::User)
  -accountId : String
  -username : String
  -passwordHash : String
  -status : AccountStatusEnum
  -failedLoginAttempts : int
  -failedWindowStart : DateTime
  -lockedUntil : DateTime
}

class AccountRole {
  (from Business Services::Domain::User)
  -accountId : String
  -roleId : String
}

class Role {
  (from Business Services::Domain::User)
  -roleId : String
  -roleCode : String
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

SignInForm ..> AuthApiController : HTTPS/JSON
AuthApiController "1" --> "1" AuthenticationManager
AuthenticationManager "1" --> "1" LoginAttemptTracker
AuthenticationManager "1" --> "1" AuthenticationProvider
AuthenticationManager "1" --> "1" SessionTokenStore
AuthenticationManager "1" --> "1" UserDB
AuthenticationManager ..> IAuditLogSystem
AuthenticationProvider "1" --> "1" UserDB
UserDB "1" --> "0..*" Account
Account "1" -- "0..*" AccountRole
Role "1" -- "0..*" AccountRole
@enduml
```
---

## 2.2. Tra cứu đề tài (UC 2.2)

### Bảng 2.2 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.2)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `TopicSearchForm` | `TopicSearchForm` (`Presentation`) | HTML5/CSS3/JS gửi `GET /api/topics`, `GET /api/topics/{topicId}`, `GET /api/topics/{topicId}/attachments/{fileId}`. |
| *(phát sinh từ `DA`)* | `TopicCatalogApiController` (`Application::Web API`) | Phân trang `Page<TopicSummaryDTO>` và `TopicDetailDTO`; stream tệp đính kèm không lộ URL vật lý. |
| `TopicCatalogManager` | `TopicCatalogManager` (`Application::User Activities`) | Chuẩn hóa tiêu chí lọc, truy vấn chỉ đọc (`@Transactional(readOnly = true)`), ủy quyền tải tệp qua `IFileSecurityAndStorageSystem`. |
| `ResearchTopic`, `LecturerAccount` | `ResearchTopic`, `Account` (`Domain`), `ResearchTopicDB`, `UserDB` (`Persistence`) | Thay `LecturerAccount` bằng `Account` + hồ sơ giảng viên (`R-04`); ẩn điểm nếu chưa đến `resultPublishDate`. |
| *(bổ sung từ `B4`)* | `SecurityFilterChain`, `SessionTokenStore`, `IFileSecurityAndStorageSystem` | Nhánh tải tệp tài liệu đề tài kiểm tra phiên/quyền đối tượng & trạng thái `CLEAN`, trả rõ `403 Forbidden` / `404 Not Found` (`B4`). |

### 2.2.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)
- Thay `LecturerAccount` bằng `Account` (gắn hồ sơ giảng viên theo `R-04`).
- Tích hợp `IFileSecurityAndStorageSystem.retrieveAttachment(fileId)` cho thao tác tải tài liệu mô tả/hướng dẫn trên trang chi tiết đề tài (thay vì truy cập trực tiếp tệp).

```plantuml
@startuml
title Hình 2.2.1a — Biểu đồ tuần tự UC 2.2 Tra cứu đề tài (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "User" as U
participant ":TopicSearchForm" as Form
participant ":TopicCatalogManager" as Mgr
participant ":ResearchTopic" as Topic
participant ":Account" as Lec
participant ":IFileSecurityAndStorageSystem" as IFile

U -> Form : requestSearchTopic(keyword, filters, page)
activate Form
Form -> Mgr : searchTopics(criteria, pageRequest)
activate Mgr
Mgr -> Topic : filterMatchingTopics(criteria)
activate Topic
Topic --> Mgr : topicPage
deactivate Topic
Mgr --> Form : topicSummaryPage
deactivate Mgr
Form --> U : displayTopicList()

opt User views topic detail
  U -> Form : viewTopicDetail(topicId)
  Form -> Mgr : getTopicDetail(topicId)
  activate Mgr
  Mgr -> Topic : getDetail()
  activate Topic
  Topic --> Mgr : topicData
  deactivate Topic
  Mgr -> Lec : getSupervisorSummary()
  activate Lec
  Lec --> Mgr : supervisorInfo
  deactivate Lec
  Mgr --> Form : topicDetail
  deactivate Mgr
  Form --> U : displayTopicDetail()
end

opt User downloads topic attachment
  U -> Form : requestDownloadAttachment(topicId, fileId)
  Form -> Mgr : downloadTopicAttachment(topicId, fileId)
  activate Mgr
  Mgr -> IFile : retrieveAttachment(fileId)
  activate IFile
  IFile --> Mgr : fileDataOrError
  deactivate IFile
  Mgr --> Form : fileStreamOrError
  deactivate Mgr
  Form --> U : downloadOrShowError()
end
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.2.1b — VOPC UC 2.2 Tra cứu đề tài (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicSearchForm {
  (from Presentation)
  --
  +requestSearchTopic(keyword : String, filters : Map, page : int) : void
  +viewTopicDetail(topicId : String) : void
  +requestDownloadAttachment(topicId : String, fileId : String) : void
}

class TopicCatalogManager {
  (from Application::User Activities)
  --
  +searchTopics(criteria : TopicSearchCriteria, page : PageRequest) : Page<TopicSummaryDTO>
  +getTopicDetail(topicId : String) : TopicDetailDTO
  +downloadTopicAttachment(topicId : String, fileId : String) : FileData
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -topicCode : String
  -title : String
  -status : TopicStatusEnum
  -maxStudents : int
}

class Account {
  (from Business Services::Domain::User)
  -accountId : String
  -fullName : String
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +retrieveAttachment(fileId : String) : FileData
}

TopicSearchForm "1" --> "1" TopicCatalogManager
TopicCatalogManager "1" --> "0..*" ResearchTopic
TopicCatalogManager "1" --> "0..*" Account
TopicCatalogManager ..> IFileSecurityAndStorageSystem
@enduml
```

### 2.2.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- Tra cứu danh mục đề tài đã duyệt hỗ trợ mọi người dùng (không bắt buộc đăng nhập đối với dữ liệu công khai); tuy nhiên yêu cầu tải tài liệu đính kèm đi qua `SecurityFilterChain` + `SessionTokenStore.validate(token)` và kiểm tra quyền đối tượng + trạng thái `CLEAN` bên trong `IFileSecurityAndStorageSystem.retrieveAttachment(fileId)` → trả `401`/`403`/`404` rõ ràng (`B4`).

```plantuml
@startuml
title Hình 2.2.2a — Biểu đồ tuần tự UC 2.2 Tra cứu đề tài (Bước 2: Tích hợp Bảo mật tải tệp)
autonumber
skinparam shadowing false

actor "User" as U
participant ":TopicSearchForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":TopicCatalogManager" as Mgr
participant ":IFileSecurityAndStorageSystem" as IFile

U -> Form : requestDownloadAttachment(topicId, fileId)
activate Form
Form -> SecFilter : processRequest(cookieToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
alt Invalid or expired session
  TokenStore --> SecFilter : invalidSession
  SecFilter --> Form : error401Unauthorized
else Valid session
  TokenStore --> SecFilter : sessionContext
  deactivate TokenStore
  SecFilter -> Mgr : downloadTopicAttachment(topicId, fileId)
  activate Mgr
  Mgr -> IFile : retrieveAttachment(fileId)
  activate IFile
  alt Authorized & CLEAN & physical file exists
    IFile --> Mgr : fileData
    Mgr --> SecFilter : fileData
    SecFilter --> Form : streamFile(fileData)
  else Access denied
    IFile --> Mgr : throw AccessDeniedException
    Mgr --> SecFilter : error403Forbidden
    SecFilter --> Form : error403Forbidden
  else Not found or scanStatus != CLEAN or unavailable
    IFile --> Mgr : throw AttachmentUnavailableException
    deactivate IFile
    Mgr --> SecFilter : error404NotFound
    deactivate Mgr
    SecFilter --> Form : error404NotFound
  end
end
deactivate SecFilter
Form --> U : downloadOrShowError()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.2.2b — VOPC UC 2.2 Tra cứu đề tài (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicSearchForm {
  (from Presentation)
  --
  +requestDownloadAttachment(topicId : String, fileId : String) : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class TopicCatalogManager {
  (from Application::User Activities)
  --
  +downloadTopicAttachment(topicId : String, fileId : String) : FileData
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +retrieveAttachment(fileId : String) : FileData
}

TopicSearchForm "1" --> "1" TopicCatalogManager
TopicCatalogManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
TopicCatalogManager ..> IFileSecurityAndStorageSystem
@enduml
```

### 2.2.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững (`with Persistence`)
- Truy vấn tìm kiếm và chi tiết đề tài đi qua `ResearchTopicDB` và `UserDB` trong chế độ `@Transactional(readOnly = true)`, hỗ trợ phân trang đáp ứng `P95 < 2s`.

```plantuml
@startuml
title Hình 2.2.3a — Biểu đồ tuần tự UC 2.2 Tra cứu đề tài (Bước 3: Tích hợp Persistence)
autonumber
skinparam shadowing false

actor "User" as U
participant ":TopicSearchForm" as Form
participant ":TopicCatalogManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":UserDB" as UserDB

U -> Form : requestSearchTopic(keyword, filters, page)
activate Form
Form -> Mgr : searchTopics(criteria, pageRequest)
activate Mgr
note right of Mgr : @Transactional(readOnly = true)
Mgr -> TopicDB : searchTopics(criteria, pageRequest)
activate TopicDB
TopicDB --> Mgr : topicPage
deactivate TopicDB
Mgr --> Form : topicSummaryPage
deactivate Mgr
Form --> U : displayTopicList()

opt View detail
  U -> Form : viewTopicDetail(topicId)
  Form -> Mgr : getTopicDetail(topicId)
  activate Mgr
  Mgr -> TopicDB : findTopicById(topicId)
  activate TopicDB
  TopicDB --> Mgr : topic
  deactivate TopicDB
  Mgr -> UserDB : findById(topic.supervisorId)
  activate UserDB
  UserDB --> Mgr : supervisorAccount
  deactivate UserDB
  Mgr --> Form : topicDetailDTO
  deactivate Mgr
  Form --> U : displayTopicDetail()
end
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.2.3b — VOPC UC 2.2 Tra cứu đề tài (Bước 3: Tích hợp Persistence)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicSearchForm {
  (from Presentation)
  --
  +requestSearchTopic(keyword : String, filters : Map, page : int) : void
  +viewTopicDetail(topicId : String) : void
}

class TopicCatalogManager {
  (from Application::User Activities)
  --
  +searchTopics(criteria : TopicSearchCriteria, page : PageRequest) : Page<TopicSummaryDTO>
  +getTopicDetail(topicId : String) : TopicDetailDTO
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +searchTopics(criteria : TopicSearchCriteria, page : PageRequest) : Page<ResearchTopic>
  +findTopicById(topicId : String) : ResearchTopic
}

class UserDB {
  (from Business Services::Persistence)
  --
  +findById(accountId : String) : Account
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -title : String
  -status : TopicStatusEnum
}

class Account {
  (from Business Services::Domain::User)
  -accountId : String
  -fullName : String
}

TopicSearchForm "1" --> "1" TopicCatalogManager
TopicCatalogManager "1" --> "1" ResearchTopicDB
TopicCatalogManager "1" --> "1" UserDB
ResearchTopicDB "1" --> "0..*" ResearchTopic
UserDB "1" --> "0..*" Account
@enduml
```

### 2.2.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `TopicSearchForm` gọi `GET /api/topics?...`, `GET /api/topics/{topicId}` và `GET /api/topics/{topicId}/attachments/{fileId}` qua `Fetch API` tới `TopicCatalogApiController`; mọi danh sách trả `Page<TopicSummaryDTO>` phân trang JSON.

```plantuml
@startuml
title Hình 2.2.4a — Biểu đồ tuần tự UC 2.2 Tra cứu đề tài (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "User" as U
participant ":TopicSearchForm" as Form
participant ":TopicCatalogApiController" as Api
participant ":TopicCatalogManager" as Mgr

U -> Form : requestSearchTopic(keyword, filters, page)
activate Form
Form -> Api : GET /api/topics?keyword=...&page=0&size=20 (HTTPS/JSON)
activate Api
Api -> Mgr : searchTopics(criteriaDTO, pageRequest)
activate Mgr
Mgr --> Api : Page<TopicSummaryDTO>
deactivate Mgr
Api --> Form : HTTP 200 OK (Page<TopicSummaryDTO>)
deactivate Api
Form --> U : renderPaginatedTopics()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.2.4b — VOPC UC 2.2 Tra cứu đề tài (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicSearchForm {
  (from Presentation)
  --
  +requestSearchTopic(keyword : String, filters : Map, page : int) : void
  +renderPaginatedTopics() : void
}

class TopicCatalogApiController {
  (from Application::Web API)
  --
  +getTopics(criteria : TopicSearchCriteria, page : PageRequest) : ResponseEntity<Page<TopicSummaryDTO>>
  +getTopicDetail(topicId : String) : ResponseEntity<TopicDetailDTO>
  +getTopicAttachment(topicId : String, fileId : String) : ResponseEntity<Resource>
}

class TopicCatalogManager {
  (from Application::User Activities)
  --
  +searchTopics(criteria : TopicSearchCriteria, page : PageRequest) : Page<TopicSummaryDTO>
  +getTopicDetail(topicId : String) : TopicDetailDTO
  +downloadTopicAttachment(topicId : String, fileId : String) : FileData
}

TopicSearchForm ..> TopicCatalogApiController : HTTPS/JSON (Fetch API)
TopicCatalogApiController "1" --> "1" TopicCatalogManager
@enduml
```

### 2.2.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.2)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. **Tìm kiếm & lọc công khai:** `TopicSearchForm` gửi `GET /api/topics` tới `TopicCatalogApiController` → ánh xạ `TopicSearchQueryDTO` sang `TopicSearchCriteria` (miền) → `TopicCatalogManager.searchTopics` (`@Transactional(readOnly = true)`) ép bộ lọc công khai chỉ lấy các đề tài đã được duyệt (`APPROVED`, `FULL_QUOTA`, `IN_PROGRESS`, `EVALUATED`; loại trừ `PENDING_APPROVAL`/`REJECTED`), gọi `ResearchTopicDB.searchTopics(criteria, pageRequest)` nhận `Page<ResearchTopic>` rồi ánh xạ sang `Page<TopicSummaryDTO>` (tuyệt đối không lộ điểm trước `resultPublishDate` hay dữ liệu nội bộ).
2. **Xem chi tiết:** `GET /api/topics/{topicId}` nạp `ResearchTopic` qua `ResearchTopicDB.findTopicById(topicId)` (nếu không tồn tại hoặc không thuộc trạng thái công khai trả `404`) + thông tin GVHD công khai từ `UserDB.findById(topic.supervisorId)` (chỉ xuất tên/học hàm/bộ môn, không xuất `passwordHash`) → ánh xạ `TopicDetailDTO` (ẩn `finalDefenseScore` nếu `serverNow < resultPublishDate`).
3. **Tải tài liệu đính kèm (`B4`):** `GET /api/topics/{topicId}/attachments/{fileId}` đi qua `SecurityFilterChain` (`SessionTokenStore.validate`, lỗi phiên trả `401`) → `TopicCatalogManager.downloadTopicAttachment(topicId, fileId)` nạp `ResearchTopic` và **kiểm tra `fileId` thực sự thuộc `topicId`** (tránh IDOR; không khớp trả `404`) rồi gọi `IFileSecurityAndStorageSystem.retrieveAttachment(fileId)` (kiểm tra quyền đối tượng & `scanStatus == CLEAN`; từ chối trả `403 Forbidden`, không tồn tại/chưa sạch/unavailable trả `404 Not Found`).

```plantuml
@startuml
title Hình 2.2.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.2: Tra cứu đề tài (Integrated Final)
autonumber
skinparam shadowing false

actor "User" as U
participant ":TopicSearchForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":TopicCatalogApiController" as Api
participant ":TopicCatalogManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":UserDB" as UserDB
participant ":IFileSecurityAndStorageSystem" as IFile

U -> Form : requestSearchTopic(keyword, filters, page)
activate Form
Form -> Api : GET /api/topics (TopicSearchQueryDTO, HTTPS/JSON)
activate Api
Api -> Mgr : searchTopics(topicSearchCriteria, pageRequest)
activate Mgr
note right of Mgr : @Transactional(readOnly = true)\nPublic filter: approved/published statuses only
Mgr -> TopicDB : searchTopics(topicSearchCriteria, pageRequest)
activate TopicDB
TopicDB --> Mgr : Page<ResearchTopic>
deactivate TopicDB
Mgr --> Api : Page<TopicSummaryDTO>
deactivate Mgr
Api --> Form : HTTP 200 OK (Page<TopicSummaryDTO>)
deactivate Api
alt Has results
  Form --> U : displayPaginatedTopics()
else Empty
  Form --> U : displayEmptyMessage()
end

opt View topic detail
  U -> Form : viewTopicDetail(topicId)
  Form -> Api : GET /api/topics/{topicId}
  activate Api
  Api -> Mgr : getTopicDetail(topicId)
  activate Mgr
  Mgr -> TopicDB : findTopicById(topicId)
  activate TopicDB
  TopicDB --> Mgr : topicOrNull
  deactivate TopicDB
  alt Topic found & publicly visible
    Mgr -> UserDB : findById(topic.supervisorId)
    activate UserDB
    UserDB --> Mgr : supervisorAccount
    deactivate UserDB
    note right of Mgr : Mask finalDefenseScore if serverNow < resultPublishDate
    Mgr --> Api : TopicDetailDTO
    Api --> Form : HTTP 200 OK (TopicDetailDTO)
    Form --> U : displayTopicDetail()
  else Not found or restricted status
    Mgr --> Api : throw ResourceNotFoundException
    deactivate Mgr
    Api --> Form : HTTP 404 Not Found
    deactivate Api
    Form --> U : displayError()
  end
end

opt Download topic attachment
  U -> Form : requestDownloadAttachment(topicId, fileId)
  Form -> SecFilter : GET /api/topics/{topicId}/attachments/{fileId}
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  alt Valid session
    TokenStore --> SecFilter : sessionContext
    deactivate TokenStore
    SecFilter -> Api : getTopicAttachment(topicId, fileId)
    activate Api
    Api -> Mgr : downloadTopicAttachment(topicId, fileId)
    activate Mgr
    Mgr -> TopicDB : findTopicById(topicId)
    activate TopicDB
    TopicDB --> Mgr : topic
    deactivate TopicDB
    alt fileId does not belong to topicId
      Mgr --> Api : throw ResourceNotFoundException
      Api --> SecFilter : HTTP 404 Not Found
      SecFilter --> Form : HTTP 404 Not Found
      Form --> U : displayNotFoundError()
    else fileId linked to topicId
      Mgr -> IFile : retrieveAttachment(fileId)
      activate IFile
      alt Authorized & CLEAN
        IFile --> Mgr : fileData
        Mgr --> Api : fileData
        Api --> SecFilter : HTTP 200 OK (application/octet-stream)
        SecFilter --> Form : binaryStream
        Form --> U : saveDownloadedFile()
      else Forbidden
        IFile --> Mgr : throw AccessDeniedException
        Mgr --> Api : error403
        Api --> SecFilter : HTTP 403 Forbidden
        SecFilter --> Form : HTTP 403 Forbidden
        Form --> U : displayForbiddenError()
      else Not found or unavailable
        IFile --> Mgr : throw AttachmentUnavailableException
        deactivate IFile
        Mgr --> Api : error404
        deactivate Mgr
        Api --> SecFilter : HTTP 404 Not Found
        deactivate Api
        SecFilter --> Form : HTTP 404 Not Found
        Form --> U : displayNotFoundError()
      end
    end
  else Invalid session
    TokenStore --> SecFilter : invalidSession
    SecFilter --> Form : HTTP 401 Unauthorized
    deactivate SecFilter
    Form --> U : redirectSignIn()
  end
end
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.2.5b — VOPC Thiết kế cuối cùng UC 2.2: Tra cứu đề tài (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicSearchForm {
  (from Presentation)
  --
  +requestSearchTopic(keyword : String, filters : Map, page : int) : void
  +viewTopicDetail(topicId : String) : void
  +requestDownloadAttachment(topicId : String, fileId : String) : void
  +displayPaginatedTopics() : void
  +displayTopicDetail() : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class TopicCatalogApiController {
  (from Application::Web API)
  --
  +getTopics(criteria : TopicSearchQueryDTO, page : PageRequest) : ResponseEntity<Page<TopicSummaryDTO>>
  +getTopicDetail(topicId : String) : ResponseEntity<TopicDetailDTO>
  +getTopicAttachment(topicId : String, fileId : String) : ResponseEntity<Resource>
}

class TopicCatalogManager {
  (from Application::User Activities)
  --
  +searchTopics(criteria : TopicSearchCriteria, page : PageRequest) : Page<TopicSummaryDTO>
  +getTopicDetail(topicId : String) : TopicDetailDTO
  +downloadTopicAttachment(topicId : String, fileId : String) : FileData
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +searchTopics(criteria : TopicSearchCriteria, page : PageRequest) : Page<ResearchTopic>
  +findTopicById(topicId : String) : ResearchTopic
}

class UserDB {
  (from Business Services::Persistence)
  --
  +findById(accountId : String) : Account
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -topicCode : String
  -title : String
  -field : String
  -status : TopicStatusEnum
  -maxStudents : int
  -guidanceDocFileId : String
}

class Account {
  (from Business Services::Domain::User)
  -accountId : String
  -fullName : String
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +retrieveAttachment(fileId : String) : FileData
}

TopicSearchForm ..> TopicCatalogApiController : HTTPS/JSON
TopicCatalogApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
TopicCatalogApiController "1" --> "1" TopicCatalogManager
TopicCatalogManager "1" --> "1" ResearchTopicDB
TopicCatalogManager "1" --> "1" UserDB
TopicCatalogManager ..> IFileSecurityAndStorageSystem
ResearchTopicDB "1" --> "0..*" ResearchTopic
UserDB "1" --> "0..*" Account
@enduml
```
---

## 2.3. Quản lý hồ sơ cá nhân (UC 2.3)

### Bảng 2.3 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.3)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `StudentProfileForm` | `StudentProfileForm` (`Presentation`) | HTML5/CSS3/JS gửi `GET /api/students/me/profile`, `POST /api/students/me/profile/sync`, `PUT /api/students/me/profile` (`multipart/form-data`). |
| `RegistrationManager` | `StudentProfileManager` (`Application::Student Activities`) + `StudentProfileApiController` | Tách từ `RegistrationManager` (`DE Bảng 3.1`). |
| `UniversityDBBoundary` | `IUniversityDBSystem` (`ExternalSystemInterfaces`) | Đồng bộ học vụ chỉ đọc (`syncStudentAcademicInfo(studentCode)`), không ghi sang hệ thống Trường (`R-01`, `B4`). |
| `StudentAccount`, `StudentProfile` | `Account`, `StudentProfile` (`Domain::User`), `UserDB` (`Persistence`) | `StudentProfile` lưu `studentCode, className, academicYear, gpa, cpa` (chỉ đọc từ Trường) + kỹ năng/lĩnh vực/CV tự khai báo. |
| Quét tệp nội bộ + thiếu Audit | `IFileSecurityAndStorageSystem`, `IAuditLogSystem`, `SecurityFilterChain`, `SessionTokenStore` | Quét CV đồng bộ ≤ 5 MB (`ClamAV`, `R-03`), cập nhật học vụ vào `UserDB` trong local TX ngoài lời gọi HTTP (`B4`), ghi Audit (`R-05`). |

### 2.3.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)
- Tách `RegistrationManager` → `StudentProfileManager`; thay `UniversityDBBoundary` → `IUniversityDBSystem`; đóng gói toàn bộ kiểm tra đuôi/dung lượng/quét mã độc CV sang `IFileSecurityAndStorageSystem.uploadSecureAttachment(cvFile, CV)` và bổ sung `IAuditLogSystem`.

```plantuml
@startuml
title Hình 2.3.1a — Biểu đồ tuần tự UC 2.3 Quản lý hồ sơ cá nhân (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":StudentProfileForm" as Form
participant ":StudentProfileManager" as Mgr
participant ":IUniversityDBSystem" as IUni
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":StudentProfile" as Prof
participant ":IAuditLogSystem" as IAudit

S -> Form : openProfileForm()
activate Form
Form -> Mgr : getOwnProfile(studentAccountId)
activate Mgr
Mgr -> IUni : syncStudentAcademicInfo(studentCode)
activate IUni
IUni --> Mgr : academicProfileData
deactivate IUni
Mgr -> Prof : mergeReadOnlyAcademicFields(academicProfileData)
activate Prof
Prof --> Mgr : currentProfile
deactivate Prof
Mgr --> Form : profileData
deactivate Mgr
Form --> S : displayProfileForm()

S -> Form : submitProfileUpdate(profileInput, cvFile)
Form -> Mgr : updateStudentProfile(studentAccountId, profileInput, cvFile)
activate Mgr
opt cvFile attached
  Mgr -> IFile : uploadSecureAttachment(cvFile, CV)
  activate IFile
  IFile --> Mgr : attachmentMetadata
  deactivate IFile
end
Mgr -> Prof : updateSelfDeclaredFields(profileInput, attachmentMetadata)
activate Prof
Prof --> Mgr : updatedProfile
deactivate Prof
Mgr -> IAudit : recordImmutableLog(profileUpdateEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
Mgr --> Form : updateSuccess
deactivate Mgr
Form --> S : showSuccessMessage()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.3.1b — VOPC UC 2.3 Quản lý hồ sơ cá nhân (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class StudentProfileForm {
  (from Presentation)
  --
  +openProfileForm() : void
  +submitProfileUpdate(profileInput : StudentProfileUpdateDTO, cvFile : FileData) : void
}

class StudentProfileManager {
  (from Application::Student Activities)
  --
  +getOwnProfile(studentAccountId : String) : StudentProfileDTO
  +updateStudentProfile(studentAccountId : String, dto : StudentProfileUpdateDTO, cvFile : FileData) : StudentProfile
}

class StudentProfile {
  (from Business Services::Domain::User)
  -studentCode : String
  -gpa : float
  -cpa : float
  -skills : String
  -cvFileId : String
  --
  +mergeReadOnlyAcademicFields(source : StudentProfile) : void
  +updateSelfDeclaredFields(dto : StudentProfileUpdateDTO, meta : AttachmentMetadata) : void
}

interface IUniversityDBSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +syncStudentAcademicInfo(studentCode : String) : StudentProfile
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

StudentProfileForm "1" --> "1" StudentProfileManager
StudentProfileManager "1" --> "0..1" StudentProfile
StudentProfileManager ..> IUniversityDBSystem
StudentProfileManager ..> IFileSecurityAndStorageSystem
StudentProfileManager ..> IAuditLogSystem
@enduml
```

### 2.3.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- `SecurityFilterChain` xác thực phiên (`SessionTokenStore.validate`) và CSRF token cho thao tác `PUT`; `@PreAuthorize("hasRole('STUDENT')")` kết hợp ràng buộc đối tượng: chỉ cập nhật hồ sơ của đúng `studentAccountId` trong `SecurityContext` (không tin `studentId` từ client).
- Tệp CV bắt buộc qua `IFileSecurityAndStorageSystem.uploadSecureAttachment(cvFile, CV)` (fail-closed nếu tệp nhiễm mã độc hoặc lỗi `ClamAV`).

```plantuml
@startuml
title Hình 2.3.2a — Biểu đồ tuần tự UC 2.3 Quản lý hồ sơ cá nhân (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":StudentProfileForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":StudentProfileManager" as Mgr
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":IAuditLogSystem" as IAudit

S -> Form : submitProfileUpdate(profileInput, cvFile)
activate Form
Form -> SecFilter : processAuthenticatedRequest(cookieToken, csrfToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
alt Session invalid / CSRF invalid
  TokenStore --> SecFilter : invalid
  SecFilter --> Form : error401Or403
else Valid session
  TokenStore --> SecFilter : sessionContext(accountId, STUDENT)
  deactivate TokenStore
  SecFilter -> Mgr : updateStudentProfile(sessionContext.accountId, profileInput, cvFile)
  activate Mgr
  note right of Mgr : @PreAuthorize("hasRole('STUDENT')")\nObject-level: own profile only
  opt cvFile attached
    Mgr -> IFile : uploadSecureAttachment(cvFile, CV)
    activate IFile
    alt Clean & valid <= 5MB
      IFile --> Mgr : attachmentMetadata
    else Malware / blocked ext / ClamAV error
      IFile --> Mgr : throw SecurityFileException
      deactivate IFile
      Mgr --> SecFilter : error422Or400
      SecFilter --> Form : displayFileSecurityError()
    end
  end
  Mgr -> IAudit : recordImmutableLog(profileUpdateEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> SecFilter : updatedProfile
  deactivate Mgr
  SecFilter --> Form : success
end
deactivate SecFilter
Form --> S : showResult()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.3.2b — VOPC UC 2.3 Quản lý hồ sơ cá nhân (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class StudentProfileForm {
  (from Presentation)
  --
  +submitProfileUpdate(profileInput : StudentProfileUpdateDTO, cvFile : FileData) : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class StudentProfileManager {
  (from Application::Student Activities)
  --
  +updateStudentProfile(studentAccountId : String, dto : StudentProfileUpdateDTO, cvFile : FileData) : StudentProfile
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

StudentProfileForm "1" --> "1" StudentProfileManager
StudentProfileManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
StudentProfileManager ..> IFileSecurityAndStorageSystem
StudentProfileManager ..> IAuditLogSystem
@enduml
```

### 2.3.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững & Giao dịch (`with Persistence & Transaction`)
- Theo `B4` & `DM 2.4.6`: **không mở giao dịch DB khi gọi `IUniversityDBSystem.syncStudentAcademicInfo(studentCode)`**. Chỉ sau khi nhận phản hồi hợp lệ từ API Trường, `StudentProfileManager` mới mở một giao dịch cục bộ ngắn gọi `UserDB.updateReadOnlyAcademicFields(academicProfile)` (không ghi đè dữ liệu tự khai báo); nếu timeout/404, giữ nguyên dữ liệu cũ trong `UserDB`.
- Khi lưu cập nhật hồ sơ, `UserDB.saveStudentProfile(profile)` và `IAuditLogSystem.recordImmutableLog(...)` chạy trong cùng `@Transactional` (`Propagation.REQUIRED`).

```plantuml
@startuml
title Hình 2.3.3a — Biểu đồ tuần tự UC 2.3 Quản lý hồ sơ cá nhân (Bước 3: Tích hợp Persistence & Transaction)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":StudentProfileForm" as Form
participant ":StudentProfileManager" as Mgr
participant ":IUniversityDBSystem" as IUni
participant ":UserDB" as UserDB
participant ":IAuditLogSystem" as IAudit

S -> Form : requestSyncAcademicInfo()
activate Form
Form -> Mgr : syncAcademicInfo(studentAccountId)
activate Mgr
Mgr -> UserDB : findStudentProfileByAccountId(studentAccountId)
activate UserDB
UserDB --> Mgr : existingProfile
deactivate UserDB
Mgr -> IUni : syncStudentAcademicInfo(existingProfile.studentCode)
activate IUni
note right of IUni : External HTTP call OUTSIDE DB transaction
alt Valid academic data returned
  IUni --> Mgr : academicData
  deactivate IUni
  Mgr -> UserDB : updateReadOnlyAcademicFields(academicData)
  activate UserDB
  note right of UserDB : Local @Transactional (read-only academic fields only)
  UserDB --> Mgr : syncedProfile
  deactivate UserDB
  Mgr --> Form : syncedProfile
else Timeout / 404 / Invalid payload
  IUni --> Mgr : throw ExternalSyncException
  Mgr --> Form : keepExistingProfileWithWarning()
end
deactivate Mgr

S -> Form : submitProfileUpdate(dto, cvFile)
Form -> Mgr : updateStudentProfile(studentAccountId, dto, cvFile)
activate Mgr
note right of Mgr : @Transactional (REQUIRED)
Mgr -> UserDB : saveStudentProfile(updatedProfile)
activate UserDB
UserDB --> Mgr : savedProfile
deactivate UserDB
Mgr -> IAudit : recordImmutableLog(profileUpdateEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
Mgr --> Form : savedProfile
deactivate Mgr
Form --> S : showResult()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.3.3b — VOPC UC 2.3 Quản lý hồ sơ cá nhân (Bước 3: Tích hợp Persistence)
skinparam classAttributeIconSize 0
skinparam shadowing false

class StudentProfileForm {
  (from Presentation)
  --
  +requestSyncAcademicInfo() : void
  +submitProfileUpdate(dto : StudentProfileUpdateDTO, cvFile : FileData) : void
}

class StudentProfileManager {
  (from Application::Student Activities)
  --
  +syncAcademicInfo(studentAccountId : String) : StudentProfile
  +updateStudentProfile(studentAccountId : String, dto : StudentProfileUpdateDTO, cvFile : FileData) : StudentProfile
}

class UserDB {
  (from Business Services::Persistence)
  --
  +findStudentProfileByAccountId(accountId : String) : StudentProfile
  +updateReadOnlyAcademicFields(profile : StudentProfile) : StudentProfile
  +saveStudentProfile(profile : StudentProfile) : StudentProfile
}

class StudentProfile {
  (from Business Services::Domain::User)
  -studentCode : String
  -className : String
  -academicYear : String
  -gpa : float
  -cpa : float
  -skills : String
  -researchInterests : String
  -cvFileId : String
}

interface IUniversityDBSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +syncStudentAcademicInfo(studentCode : String) : StudentProfile
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

StudentProfileForm "1" --> "1" StudentProfileManager
StudentProfileManager "1" --> "1" UserDB
StudentProfileManager ..> IUniversityDBSystem
StudentProfileManager ..> IAuditLogSystem
UserDB "1" --> "0..*" StudentProfile
@enduml
```

### 2.3.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `StudentProfileForm` dùng `Fetch API`: `GET /api/students/me/profile` (JSON), `POST /api/students/me/profile/sync` (JSON + CSRF) và `PUT /api/students/me/profile` (`multipart/form-data` + CSRF) gửi tới `StudentProfileApiController` để tách multipart thành `StudentProfileUpdateDTO` + `FileData`.

```plantuml
@startuml
title Hình 2.3.4a — Biểu đồ tuần tự UC 2.3 Quản lý hồ sơ cá nhân (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":StudentProfileForm" as Form
participant ":StudentProfileApiController" as Api
participant ":StudentProfileManager" as Mgr

S -> Form : submitProfileUpdate(profileData, cvFile)
activate Form
Form -> Api : PUT /api/students/me/profile (multipart/form-data + Cookie + CSRF)
activate Api
Api -> Mgr : updateStudentProfile(accountId, profileUpdateDTO, fileData)
activate Mgr
Mgr --> Api : StudentProfile
deactivate Mgr
Api --> Form : HTTP 200 OK (StudentProfileDTO)
deactivate Api
Form --> S : displayUpdatedProfile()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.3.4b — VOPC UC 2.3 Quản lý hồ sơ cá nhân (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class StudentProfileForm {
  (from Presentation)
  --
  +submitProfileUpdate(profileData : Object, cvFile : File) : void
}

class StudentProfileApiController {
  (from Application::Web API)
  --
  +getMyProfile() : ResponseEntity<StudentProfileDTO>
  +postSyncAcademicInfo() : ResponseEntity<StudentProfileDTO>
  +putMyProfile(dto : StudentProfileUpdateDTO, cv : MultipartFile) : ResponseEntity<StudentProfileDTO>
}

class StudentProfileManager {
  (from Application::Student Activities)
  --
  +getOwnProfile(studentAccountId : String) : StudentProfileDTO
  +syncAcademicInfo(studentAccountId : String) : StudentProfile
  +updateStudentProfile(studentAccountId : String, dto : StudentProfileUpdateDTO, cvFile : FileData) : StudentProfile
}

StudentProfileForm ..> StudentProfileApiController : HTTPS / multipart/form-data
StudentProfileApiController "1" --> "1" StudentProfileManager
@enduml
```

### 2.3.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.3)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. **Tách rõ đọc chỉ đọc (`GET`) và đồng bộ học vụ (`POST /sync`) (`B4`):** `GET /api/students/me/profile` chỉ đọc dữ liệu cục bộ từ `UserDB` (`@Transactional(readOnly = true)`, tuyệt đối không gây tác dụng phụ ghi DB ngầm). Khi sinh viên chủ động bấm đồng bộ, `StudentProfileForm` gửi `POST /api/students/me/profile/sync` (Cookie + CSRF) → `StudentProfileManager.syncAcademicInfo` gọi `IUniversityDBSystem.syncStudentAcademicInfo(studentCode)` **ngoài giao dịch DB**; chỉ khi phản hồi hợp lệ mới mở một local TX ngắn ghi các trường học vụ chỉ đọc (`GPA, CPA, className, academicYear`) qua `UserDB.updateReadOnlyAcademicFields`; nếu timeout/404, giữ nguyên hồ sơ cũ và trả cảnh báo nhẹ.
2. **Cập nhật hồ sơ & tải CV (`R-03`):** `PUT /api/students/me/profile` (`multipart/form-data` + Cookie + CSRF) đi qua mẫu `Protected HTTP Request` → `@PreAuthorize("hasRole('STUDENT')")` → nếu có CV, gọi `IFileSecurityAndStorageSystem.uploadSecureAttachment(cvFile, CV)` **trước khi mở TX dài** (quét `ClamAV` đồng bộ, ≤ 5 MB, fail-closed; nếu lỗi quét/nhiễm độc dừng ngay, không cập nhật hồ sơ) → trong `@Transactional` lưu các trường tự khai báo qua `UserDB.saveStudentProfile` và ghi `IAuditLogSystem.recordImmutableLog` (`REQUIRED`). Nếu giao dịch DB rollback sau khi tệp vật lý đã ghi, đánh dấu/dọn tệp mồ côi theo cơ chế đối soát `FileSecurityAndStorageSystem`.

```plantuml
@startuml
title Hình 2.3.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.3: Quản lý hồ sơ cá nhân (Integrated Final)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":StudentProfileForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":StudentProfileApiController" as Api
participant ":StudentProfileManager" as Mgr
participant ":UserDB" as UserDB
participant ":IUniversityDBSystem" as IUni
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":IAuditLogSystem" as IAudit

S -> Form : openProfileForm()
activate Form
Form -> SecFilter : POST /api/students/me/profile/sync (Cookie + CSRF)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(studentId, STUDENT)
deactivate TokenStore
SecFilter -> Api : postSyncAcademicInfo()
activate Api
Api -> Mgr : syncAcademicInfo(studentId)
activate Mgr
Mgr -> UserDB : findStudentProfileByAccountId(studentId)
activate UserDB
UserDB --> Mgr : currentProfile
deactivate UserDB
Mgr -> IUni : syncStudentAcademicInfo(currentProfile.studentCode)
activate IUni
alt University API returns valid academic info
  IUni --> Mgr : academicData
  deactivate IUni
  Mgr -> UserDB : updateReadOnlyAcademicFields(academicData)
  activate UserDB
  note right of UserDB : Local @Transactional (no DB lock during HTTP)
  UserDB --> Mgr : syncedProfile
  deactivate UserDB
  Mgr --> Api : syncedProfile
  Api --> SecFilter : HTTP 200 OK (StudentProfileDTO)
else Timeout / 404 / Invalid
  IUni --> Mgr : throw ExternalSyncException
  Mgr --> Api : currentProfileWithSyncWarning
  deactivate Mgr
  Api --> SecFilter : HTTP 200 OK (StudentProfileDTO + warning)
  deactivate Api
end
SecFilter --> Form : profileResponse
deactivate SecFilter
Form --> S : displayProfileForm()

S -> Form : submitProfileUpdate(profileInput, cvFile)
Form -> SecFilter : PUT /api/students/me/profile (multipart/form-data + Cookie + CSRF)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(studentId, STUDENT)
deactivate TokenStore
SecFilter -> Api : putMyProfile(dto, cvMultipart)
activate Api
Api -> Mgr : updateStudentProfile(studentId, dto, fileData)
activate Mgr
opt cvFile attached
  Mgr -> IFile : uploadSecureAttachment(fileData, CV)
  activate IFile
  note right of IFile : Sync ClamAV scan <= 5MB (fail-closed)
  IFile --> Mgr : attachmentMetadata
  deactivate IFile
end
alt Valid input & file clean
  note right of Mgr : @Transactional (REQUIRED)
  Mgr -> UserDB : saveStudentProfile(updatedProfile)
  activate UserDB
  UserDB --> Mgr : savedProfile
  deactivate UserDB
  Mgr -> IAudit : recordImmutableLog(profileUpdateEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Api : savedProfile
  Api --> SecFilter : HTTP 200 OK (StudentProfileDTO)
else Validation or Malware error
  Mgr --> Api : throw ValidationOrSecurityException
  deactivate Mgr
  Api --> SecFilter : HTTP 422 / 400 (ErrorDTO)
  deactivate Api
end
SecFilter --> Form : updateResponse
deactivate SecFilter
Form --> S : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.3.5b — VOPC Thiết kế cuối cùng UC 2.3: Quản lý hồ sơ cá nhân (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class StudentProfileForm {
  (from Presentation)
  --
  +openProfileForm() : void
  +submitProfileUpdate(profileInput : Object, cvFile : File) : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class StudentProfileApiController {
  (from Application::Web API)
  --
  +getMyProfile() : ResponseEntity<StudentProfileDTO>
  +postSyncAcademicInfo() : ResponseEntity<StudentProfileDTO>
  +putMyProfile(dto : StudentProfileUpdateDTO, cv : MultipartFile) : ResponseEntity<StudentProfileDTO>
}

class StudentProfileManager {
  (from Application::Student Activities)
  --
  +getOwnProfile(studentAccountId : String) : StudentProfileDTO
  +syncAcademicInfo(studentAccountId : String) : StudentProfile
  +updateStudentProfile(studentAccountId : String, dto : StudentProfileUpdateDTO, cvFile : FileData) : StudentProfile
}

class UserDB {
  (from Business Services::Persistence)
  --
  +findStudentProfileByAccountId(accountId : String) : StudentProfile
  +updateReadOnlyAcademicFields(profile : StudentProfile) : StudentProfile
  +saveStudentProfile(profile : StudentProfile) : StudentProfile
}

class Account {
  (from Business Services::Domain::User)
  -accountId : String
  -username : String
}

class StudentProfile {
  (from Business Services::Domain::User)
  -studentCode : String
  -className : String
  -academicYear : String
  -gpa : float
  -cpa : float
  -skills : String
  -researchInterests : String
  -cvFileId : String
}

class AttachmentMetadata {
  (from Business Services::Domain::Attachment)
  -fileId : String
  -storageKey : String
  -scanStatus : ScanStatusEnum
}

interface IUniversityDBSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +syncStudentAcademicInfo(studentCode : String) : StudentProfile
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

StudentProfileForm ..> StudentProfileApiController : HTTPS/JSON
StudentProfileApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
StudentProfileApiController "1" --> "1" StudentProfileManager
StudentProfileManager "1" --> "1" UserDB
StudentProfileManager ..> IUniversityDBSystem
StudentProfileManager ..> IFileSecurityAndStorageSystem
StudentProfileManager ..> IAuditLogSystem
UserDB "1" --> "0..*" StudentProfile
Account "1" -- "0..1" StudentProfile
StudentProfile "0..1" --> "0..1" AttachmentMetadata : cvAttachment
@enduml
```

---

## 2.4. Đăng ký đề tài (UC 2.4)

### Bảng 2.4 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.4)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `TopicRegistrationForm` | `TopicRegistrationForm` (`Presentation`) | HTML5/CSS3/JS kèm `Idempotency-Key` chống bấm gửi lặp (`DA T14`). |
| `RegistrationManager` | `TopicRegistrationManager` (`Application::Student & Lecturer Activities`) + `TopicRegistrationApiController` | Tách từ `RegistrationManager` (`DE Bảng 3.1`). |
| `RegistrationShift`, `ResearchTopic`, `StudentProfile`, `TopicRegistration` | Các thực thể `Domain` + `ResearchTopicDB`, `UserDB` (`Persistence`) | Kiểm tra ca đang mở theo đồng hồ máy chủ, hồ sơ tồn tại, chưa có `StudentPeriodMembership` trong đợt, chỉ tiêu còn chỗ. |
| `Notification` | `INotificationSystem` + `IAuditLogSystem` | Thay tạo trực tiếp `Notification` bằng `INotificationSystem.sendUserNotification(...)` (Transactional Outbox trong cùng `@Transactional`) + Audit (`R-05`). |

### 2.4.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)
- Tách `RegistrationManager` → `TopicRegistrationManager`; thay tạo trực tiếp `Notification` bằng `INotificationSystem.sendUserNotification(lecturerAccount, notification)` và bổ sung `IAuditLogSystem.recordImmutableLog(...)`.

```plantuml
@startuml
title Hình 2.4.1a — Biểu đồ tuần tự UC 2.4 Đăng ký đề tài (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":TopicRegistrationForm" as Form
participant ":TopicRegistrationManager" as Mgr
participant ":ResearchTopic" as Topic
participant ":TopicRegistration" as Reg
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

S -> Form : confirmRegistration(topicId)
activate Form
Form -> Mgr : submitRegistration(studentId, topicId, idempotencyKey)
activate Mgr
Mgr -> Topic : hasAvailableQuota()
activate Topic
Topic --> Mgr : true
deactivate Topic
Mgr -> Reg : createPending(studentId, topicId, profileSnapshot)
activate Reg
Reg --> Mgr : registration
deactivate Reg
Mgr -> INotif : sendUserNotification(lecturerAccount, newRegNotif)
activate INotif
INotif --> Mgr : void
deactivate INotif
Mgr -> IAudit : recordImmutableLog(registerTopicEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
Mgr --> Form : registrationResult
deactivate Mgr
Form --> S : displayRegistrationSuccess()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.4.1b — VOPC UC 2.4 Đăng ký đề tài (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicRegistrationForm {
  (from Presentation)
  --
  +confirmRegistration(topicId : String) : void
  +displayRegistrationSuccess() : void
}

class TopicRegistrationManager {
  (from Application::Student & Lecturer Activities)
  --
  +getOpenTopicsInShift(shiftId : String) : List<ResearchTopic>
  +submitRegistration(studentId : String, topicId : String, idempotencyKey : String) : TopicRegistration
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -maxStudents : int
  -approvedCount : int
  --
  +hasAvailableQuota() : boolean
}

class TopicRegistration {
  (from Business Services::Domain::ResearchTopic)
  -registrationId : String
  -status : RegistrationStatusEnum
  -submittedAt : DateTime
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +sendUserNotification(recipient : Account, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

TopicRegistrationForm "1" --> "1" TopicRegistrationManager
TopicRegistrationManager "1" --> "0..*" ResearchTopic
TopicRegistrationManager "1" --> "0..*" TopicRegistration
TopicRegistrationManager ..> INotificationSystem
TopicRegistrationManager ..> IAuditLogSystem
@enduml
```

### 2.4.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- `SecurityFilterChain` xác thực phiên (`SessionTokenStore.validate`) và CSRF token; `@PreAuthorize("hasRole('STUDENT')")` đảm bảo chỉ sinh viên tự đăng ký bằng `accountId` trong `SecurityContext`.

```plantuml
@startuml
title Hình 2.4.2a — Biểu đồ tuần tự UC 2.4 Đăng ký đề tài (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":TopicRegistrationForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":TopicRegistrationManager" as Mgr
participant ":IAuditLogSystem" as IAudit

S -> Form : confirmRegistration(topicId)
activate Form
Form -> SecFilter : processRequest(cookieToken, csrfToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
alt Invalid session
  TokenStore --> SecFilter : invalid
  SecFilter --> Form : error401Unauthorized
else Valid session
  TokenStore --> SecFilter : sessionContext(studentId, roles)
  deactivate TokenStore
  alt Has role STUDENT
    SecFilter -> Mgr : submitRegistration(studentId, topicId, idempotencyKey)
    activate Mgr
    note right of Mgr : @PreAuthorize("hasRole('STUDENT')")
    Mgr --> SecFilter : registration
    deactivate Mgr
    SecFilter --> Form : success
  else Not STUDENT
    SecFilter -> IAudit : recordImmutableLog(forbiddenEvent)
    activate IAudit
    note right of IAudit : REQUIRES_NEW
    IAudit --> SecFilter : auditLog
    deactivate IAudit
    SecFilter --> Form : error403Forbidden
  end
end
deactivate SecFilter
Form --> S : renderOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.4.2b — VOPC UC 2.4 Đăng ký đề tài (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicRegistrationForm {
  (from Presentation)
  --
  +confirmRegistration(topicId : String) : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class TopicRegistrationManager {
  (from Application::Student & Lecturer Activities)
  --
  +submitRegistration(studentId : String, topicId : String, idempotencyKey : String) : TopicRegistration
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

TopicRegistrationForm "1" --> "1" TopicRegistrationManager
TopicRegistrationManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
SecurityFilterChain ..> IAuditLogSystem
@enduml
```

### 2.4.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững & Giao dịch (`with Persistence & Transaction`)
- Trong `@Transactional`, `TopicRegistrationManager` kiểm tra idempotency (`ResearchTopicDB.findRegistrationByIdempotencyKey`), kiểm tra hồ sơ (`UserDB.findStudentProfileByAccountId`), kiểm tra ca đang mở theo đồng hồ máy chủ (`ResearchTopicDB.findShiftById`), kiểm tra chưa trúng tuyển đợt đó (`ResearchTopicDB.existsMembership(studentId, periodId)`), kiểm tra chỉ tiêu còn chỗ → lưu `TopicRegistration (PENDING)` + gọi `INotificationSystem` + `IAuditLogSystem` cùng commit nguyên tử (nếu rollback sẽ không có `OutboxEvent` nào được gửi đi).

```plantuml
@startuml
title Hình 2.4.3a — Biểu đồ tuần tự UC 2.4 Đăng ký đề tài (Bước 3: Tích hợp Persistence & Transaction)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":TopicRegistrationForm" as Form
participant ":TopicRegistrationManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":UserDB" as UserDB
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

S -> Form : confirmRegistration(topicId)
activate Form
Form -> Mgr : submitRegistration(studentId, topicId, idempotencyKey)
activate Mgr
note right of Mgr : @Transactional (REQUIRED)
Mgr -> TopicDB : findRegistrationByIdempotencyKey(idempotencyKey)
activate TopicDB
TopicDB --> Mgr : existingOrNull
deactivate TopicDB
alt Idempotent replay
  Mgr --> Form : existingRegistration
else New request
  Mgr -> UserDB : findStudentProfileByAccountId(studentId)
  activate UserDB
  UserDB --> Mgr : studentProfile
  deactivate UserDB
  Mgr -> TopicDB : findTopicById(topicId)
  activate TopicDB
  TopicDB --> Mgr : topicAndShift
  deactivate TopicDB
  Mgr -> TopicDB : existsMembership(studentId, topic.periodId)
  activate TopicDB
  TopicDB --> Mgr : alreadyApproved
  deactivate TopicDB
  alt Profile exists & shift OPEN & !alreadyApproved & quota > 0
    Mgr -> TopicDB : saveRegistration(pendingRegistration)
    activate TopicDB
    TopicDB --> Mgr : savedReg
    deactivate TopicDB
    Mgr -> INotif : sendUserNotification(lecturerAccount, newRegNotif)
    activate INotif
    INotif --> Mgr : void
    deactivate INotif
    Mgr -> IAudit : recordImmutableLog(registerTopicEvent)
    activate IAudit
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Form : savedReg
  else Quota full / No profile / Already approved / Shift closed
    Mgr --> Form : throw BusinessRuleException
  end
end
deactivate Mgr
Form --> S : showOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.4.3b — VOPC UC 2.4 Đăng ký đề tài (Bước 3: Tích hợp Persistence)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicRegistrationForm {
  (from Presentation)
  --
  +confirmRegistration(topicId : String) : void
}

class TopicRegistrationManager {
  (from Application::Student & Lecturer Activities)
  --
  +submitRegistration(studentId : String, topicId : String, idempotencyKey : String) : TopicRegistration
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findRegistrationByIdempotencyKey(key : String) : TopicRegistration
  +findTopicById(topicId : String) : ResearchTopic
  +existsMembership(studentId : String, periodId : String) : boolean
  +saveRegistration(reg : TopicRegistration) : TopicRegistration
}

class UserDB {
  (from Business Services::Persistence)
  --
  +findStudentProfileByAccountId(accountId : String) : StudentProfile
}

class TopicRegistration {
  (from Business Services::Domain::ResearchTopic)
  -registrationId : String
  -idempotencyKey : String
  -status : RegistrationStatusEnum
}

class StudentProfile {
  (from Business Services::Domain::User)
  -studentCode : String
  -gpa : float
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +sendUserNotification(recipient : Account, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

TopicRegistrationForm "1" --> "1" TopicRegistrationManager
TopicRegistrationManager "1" --> "1" ResearchTopicDB
TopicRegistrationManager "1" --> "1" UserDB
TopicRegistrationManager ..> INotificationSystem
TopicRegistrationManager ..> IAuditLogSystem
ResearchTopicDB "1" --> "0..*" TopicRegistration
UserDB "1" --> "0..*" StudentProfile
@enduml
```

### 2.4.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `TopicRegistrationForm` gửi `GET /api/shifts/{shiftId}/topics` và `POST /api/registrations` kèm header `Idempotency-Key`, Cookie `HttpOnly` và CSRF token tới `TopicRegistrationApiController` (`Application::Web API`).

```plantuml
@startuml
title Hình 2.4.4a — Biểu đồ tuần tự UC 2.4 Đăng ký đề tài (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":TopicRegistrationForm" as Form
participant ":TopicRegistrationApiController" as Api
participant ":TopicRegistrationManager" as Mgr

S -> Form : confirmRegistration(topicId)
activate Form
Form -> Api : POST /api/registrations (RegistrationRequestDTO + Idempotency-Key + CSRF)
activate Api
Api -> Mgr : submitRegistration(studentId, req.topicId, idempotencyKey)
activate Mgr
Mgr --> Api : TopicRegistration
deactivate Mgr
Api --> Form : HTTP 201 Created (RegistrationDTO)
deactivate Api
Form --> S : displayRegistrationSuccess()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.4.4b — VOPC UC 2.4 Đăng ký đề tài (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicRegistrationForm {
  (from Presentation)
  --
  +confirmRegistration(topicId : String) : void
}

class TopicRegistrationApiController {
  (from Application::Web API)
  --
  +getOpenTopics(shiftId : String) : ResponseEntity<List<TopicSummaryDTO>>
  +postRegistration(req : RegistrationRequestDTO, idempotencyKey : String) : ResponseEntity<RegistrationDTO>
}

class TopicRegistrationManager {
  (from Application::Student & Lecturer Activities)
  --
  +getOpenTopicsInShift(shiftId : String) : List<ResearchTopic>
  +submitRegistration(studentId : String, topicId : String, idempotencyKey : String) : TopicRegistration
}

TopicRegistrationForm ..> TopicRegistrationApiController : HTTPS/JSON (Fetch API)
TopicRegistrationApiController "1" --> "1" TopicRegistrationManager
@enduml
```

### 2.4.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.4)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. **Xem đề tài mở trong ca:** `GET /api/shifts/{shiftId}/topics` qua mẫu `Protected HTTP Request` → `TopicRegistrationManager.getOpenTopicsInShift` truy vấn `ResearchTopicDB.findOpenTopicsInShift`.
2. **Gửi đơn đăng ký (`POST /api/registrations`):** Mang header `Idempotency-Key` + Cookie + CSRF → xác thực phiên & `@PreAuthorize("hasRole('STUDENT')")` → trong `@Transactional`:
   - Kiểm tra chống gửi lặp theo phạm vi `(studentId, idempotencyKey)` (`UNIQUE(studentId, idempotencyKey)`): nếu đã tồn tại bản ghi khớp `topicId` thì trả lại kết quả cũ (`200 OK`); nếu cùng `Idempotency-Key` nhưng **khác `topicId`** (lệch payload) trả `409 Conflict`.
   - Khóa/đọc trạng thái mới nhất của ca đăng ký và đề tài (`ResearchTopicDB.findShiftByIdForUpdate` / `findTopicByIdForUpdate`) phối hợp đồng bộ với UC 2.8 (phê duyệt đầy chỉ tiêu) và UC 2.15 (đóng/hủy ca): xác nhận `shift.status == OPEN` (theo giờ server), `topic.status == APPROVED`, `approvedCount < maxStudents`, sinh viên có `StudentProfile` và `!existsMembership(studentId, topic.periodId)`.
   - Lưu `TopicRegistration (PENDING)` kèm snapshot hồ sơ, gọi `INotificationSystem.sendUserNotification` (Outbox) và `IAuditLogSystem.recordImmutableLog` cùng commit → trả `HTTP 201 Created`.
3. **Ngoại lệ:** Lệch payload `Idempotency-Key` / hết chỉ tiêu / ca vừa đóng (`409 Conflict`), chưa có hồ sơ hoặc đã trúng tuyển đợt này (`422 Unprocessable Entity`), lỗi phiên/quyền (`401`/`403`).

```plantuml
@startuml
title Hình 2.4.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.4: Đăng ký đề tài (Integrated Final)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":TopicRegistrationForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":TopicRegistrationApiController" as Api
participant ":TopicRegistrationManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":UserDB" as UserDB
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

S -> Form : confirmRegistration(topicId)
activate Form
Form -> SecFilter : POST /api/registrations (DTO + Idempotency-Key + Cookie + CSRF)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(studentId, STUDENT)
deactivate TokenStore
SecFilter -> Api : postRegistration(req, idempotencyKey)
activate Api
Api -> Mgr : submitRegistration(studentId, req.topicId, idempotencyKey)
activate Mgr
note right of Mgr : @PreAuthorize("hasRole('STUDENT')")\n@Transactional (REQUIRED)\nIdempotency scope: (studentId, operation, key)
Mgr -> TopicDB : findRegistrationByStudentAndIdempotencyKey(studentId, idempotencyKey)
activate TopicDB
TopicDB --> Mgr : existingOrNull
deactivate TopicDB
alt Existing key with same topicId (idempotent replay)
  Mgr --> Api : existingRegistration
  Api --> SecFilter : HTTP 200 OK (RegistrationDTO)
else Existing key with different topicId (payload mismatch)
  Mgr --> Api : throw IdempotencyConflictException
  Api --> SecFilter : HTTP 409 Conflict (ErrorDTO)
else New registration
  Mgr -> UserDB : findStudentProfileByAccountId(studentId)
  activate UserDB
  UserDB --> Mgr : profileOrNull
  deactivate UserDB
  Mgr -> TopicDB : findTopicByIdForUpdate(req.topicId)
  activate TopicDB
  note right of TopicDB : Read fresh topic & shift under lock\n(coordinated with UC 2.8 & UC 2.15)
  TopicDB --> Mgr : lockedTopic
  deactivate TopicDB
  Mgr -> TopicDB : findShiftByIdForUpdate(lockedTopic.shiftId)
  activate TopicDB
  TopicDB --> Mgr : lockedShift
  deactivate TopicDB
  Mgr -> TopicDB : existsMembership(studentId, lockedTopic.periodId)
  activate TopicDB
  TopicDB --> Mgr : alreadyApproved
  deactivate TopicDB
  alt Profile exists & shift OPEN (server clock) & topic APPROVED & quota > 0 & !alreadyApproved
    Mgr -> TopicDB : saveRegistration(pendingReg)
    activate TopicDB
    TopicDB --> Mgr : savedReg
    deactivate TopicDB
    Mgr -> INotif : sendUserNotification(lecturerAccount, newRegNotif)
    activate INotif
    INotif --> Mgr : void
    deactivate INotif
    Mgr -> IAudit : recordImmutableLog(registerTopicEvent)
    activate IAudit
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Api : savedReg
    Api --> SecFilter : HTTP 201 Created (RegistrationDTO)
  else Shift closed / cancelled OR Topic full quota
    Mgr --> Api : throw ShiftOrQuotaConflictException
    Api --> SecFilter : HTTP 409 Conflict (ErrorDTO)
  else No profile OR Already approved in period
    Mgr --> Api : throw EligibilityException
    deactivate Mgr
    Api --> SecFilter : HTTP 422 Unprocessable Entity (ErrorDTO)
    deactivate Api
  end
end
SecFilter --> Form : response
deactivate SecFilter
Form --> S : displayRegistrationOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.4.5b — VOPC Thiết kế cuối cùng UC 2.4: Đăng ký đề tài (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicRegistrationForm {
  (from Presentation)
  --
  +viewOpenTopicsInShift(shiftId : String) : void
  +confirmRegistration(topicId : String) : void
  +displayRegistrationOutcome() : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class TopicRegistrationApiController {
  (from Application::Web API)
  --
  +getOpenTopics(shiftId : String) : ResponseEntity<List<TopicSummaryDTO>>
  +postRegistration(req : RegistrationRequestDTO, idempotencyKey : String) : ResponseEntity<RegistrationDTO>
}

class TopicRegistrationManager {
  (from Application::Student & Lecturer Activities)
  --
  +getOpenTopicsInShift(shiftId : String) : List<ResearchTopic>
  +submitRegistration(studentId : String, topicId : String, idempotencyKey : String) : TopicRegistration
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findOpenTopicsInShift(shiftId : String) : List<ResearchTopic>
  +findRegistrationByStudentAndIdempotencyKey(studentId : String, key : String) : TopicRegistration
  +findTopicByIdForUpdate(topicId : String) : ResearchTopic
  +findShiftByIdForUpdate(shiftId : String) : RegistrationShift
  +existsMembership(studentId : String, periodId : String) : boolean
  +saveRegistration(reg : TopicRegistration) : TopicRegistration
}

class UserDB {
  (from Business Services::Persistence)
  --
  +findStudentProfileByAccountId(accountId : String) : StudentProfile
}

class RegistrationShift {
  (from Business Services::Domain::ResearchTopic)
  -shiftId : String
  -startTime : DateTime
  -endTime : DateTime
  -status : ShiftStatusEnum
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -shiftId : String
  -periodId : String
  -status : TopicStatusEnum
  -maxStudents : int
  -approvedCount : int
}

class TopicRegistration {
  (from Business Services::Domain::ResearchTopic)
  -registrationId : String
  -studentId : String
  -idempotencyKey : String
  -status : RegistrationStatusEnum
  -submittedAt : DateTime
}

class StudentProfile {
  (from Business Services::Domain::User)
  -studentCode : String
  -gpa : float
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +sendUserNotification(recipient : Account, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

TopicRegistrationForm ..> TopicRegistrationApiController : HTTPS/JSON
TopicRegistrationApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
TopicRegistrationApiController "1" --> "1" TopicRegistrationManager
TopicRegistrationManager "1" --> "1" ResearchTopicDB
TopicRegistrationManager "1" --> "1" UserDB
TopicRegistrationManager ..> INotificationSystem
TopicRegistrationManager ..> IAuditLogSystem
ResearchTopicDB "1" --> "0..*" RegistrationShift
ResearchTopicDB "1" --> "0..*" ResearchTopic
ResearchTopicDB "1" --> "0..*" TopicRegistration
UserDB "1" --> "0..*" StudentProfile
ResearchTopic "1" -- "0..*" TopicRegistration
@enduml
```
---

## 2.5. Nộp báo cáo (UC 2.5)

### Bảng 2.5 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.5)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `ReportSubmissionForm` | `ReportSubmissionForm` (`Presentation`) | Tách khỏi `ReportTrackingForm` của GV (`DE Bảng 3.1`); tải tệp `multipart/form-data` ≤ 50 MB. |
| `ReportTrackingManager` | `ReportTrackingManager` + `ProgressReportApiController` | Kiểm tra quyền thành viên nhóm đề tài, đối chiếu hạn nộp bằng **đồng hồ máy chủ** (không phụ thuộc scheduler), lưu báo cáo & thông báo GVHD. |
| `ResearchPeriod`, `ResearchTopic`, `ProgressReport` | Thực thể `Domain::ResearchTopic`, `AttachmentMetadata` + `ResearchTopicDB` | Gắn nhãn `ON_TIME` / `LATE` theo hạn `ResearchPeriod`. |
| Quét tệp nội bộ, `Notification`, thiếu `AuditLog` | `IFileSecurityAndStorageSystem`, `INotificationSystem`, `IAuditLogSystem`, `SecurityFilterChain`, `SessionTokenStore` | Quét `ClamAV` đồng bộ ≤ 50 MB (`R-03`, fail-closed), phát thông báo Outbox và ghi Audit (`R-05`) trong cùng `@Transactional`. |

### 2.5.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)
- Đóng gói kiểm tra định dạng/dung lượng/quét mã độc vào `IFileSecurityAndStorageSystem.uploadSecureAttachment(file, PROGRESS_REPORT)`, gửi thông báo qua `INotificationSystem` và bổ sung `IAuditLogSystem`.

```plantuml
@startuml
title Hình 2.5.1a — Biểu đồ tuần tự UC 2.5 Nộp báo cáo (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":ReportSubmissionForm" as Form
participant ":ReportTrackingManager" as Mgr
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":ProgressReport" as Report
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

S -> Form : submitReport(topicId, summary, file)
activate Form
Form -> Mgr : submitProgressReport(studentId, topicId, dto, file)
activate Mgr
Mgr -> IFile : uploadSecureAttachment(file, PROGRESS_REPORT)
activate IFile
IFile --> Mgr : attachmentMetadata
deactivate IFile
Mgr -> Report : createWithDeadlineTag(dto, attachmentMetadata, serverNow)
activate Report
Report --> Mgr : progressReport
deactivate Report
Mgr -> INotif : sendUserNotification(supervisorAccount, newReportNotif)
activate INotif
INotif --> Mgr : void
deactivate INotif
Mgr -> IAudit : recordImmutableLog(submitReportEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
Mgr --> Form : progressReport
deactivate Mgr
Form --> S : displaySubmissionSuccess()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.5.1b — VOPC UC 2.5 Nộp báo cáo (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ReportSubmissionForm {
  (from Presentation)
  --
  +submitReport(topicId : String, summary : String, file : FileData) : void
}

class ReportTrackingManager {
  (from Application::Student & Lecturer Activities)
  --
  +getSubmissionContext(studentId : String, topicId : String) : ReportContextDTO
  +submitProgressReport(studentId : String, topicId : String, dto : ReportSubmitDTO, file : FileData) : ProgressReport
}

class ProgressReport {
  (from Business Services::Domain::ResearchTopic)
  -reportId : String
  -milestone : String
  -submissionStatus : SubmissionStatusEnum
  -submittedAt : DateTime
  -attachmentFileId : String
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +sendUserNotification(recipient : Account, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

ReportSubmissionForm "1" --> "1" ReportTrackingManager
ReportTrackingManager "1" --> "0..*" ProgressReport
ReportTrackingManager ..> IFileSecurityAndStorageSystem
ReportTrackingManager ..> INotificationSystem
ReportTrackingManager ..> IAuditLogSystem
@enduml
```

### 2.5.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- Xác thực phiên & CSRF qua `SecurityFilterChain` + `SessionTokenStore`; `@PreAuthorize("hasRole('STUDENT')")` + kiểm tra quyền mức đối tượng (sinh viên phải thuộc `StudentPeriodMembership` của đúng `topicId`); quét mã độc đồng bộ qua `IFileSecurityAndStorageSystem` (ngưỡng 50 MB từ `SystemConfig`, chặn `.exe/.bat/.sh/.vbs/.cmd/.msi`, fail-closed nếu `ClamAV` lỗi hoặc phát hiện mã độc).

```plantuml
@startuml
title Hình 2.5.2a — Biểu đồ tuần tự UC 2.5 Nộp báo cáo (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":ReportSubmissionForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":ReportTrackingManager" as Mgr
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":IAuditLogSystem" as IAudit

S -> Form : submitReport(topicId, summary, file)
activate Form
Form -> SecFilter : processRequest(cookieToken, csrfToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(studentId, STUDENT)
deactivate TokenStore
SecFilter -> Mgr : submitProgressReport(studentId, topicId, dto, file)
activate Mgr
Mgr -> Mgr : verifyStudentMembershipInTopic(studentId, topicId)
alt Not a member of this topic
  Mgr -> IAudit : recordImmutableLog(forbiddenSubmitEvent)
  activate IAudit
  note right of IAudit : REQUIRES_NEW
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> SecFilter : error403Forbidden
else Authorized member
  Mgr -> IFile : uploadSecureAttachment(file, PROGRESS_REPORT)
  activate IFile
  alt Clean & valid <= 50MB
    IFile --> Mgr : attachmentMetadata
    Mgr --> SecFilter : success
  else Malware / Invalid file / ClamAV unavailable
    IFile --> Mgr : throw SecurityFileException
    deactivate IFile
    Mgr --> SecFilter : error422Or503
    deactivate Mgr
  end
end
SecFilter --> Form : response
deactivate SecFilter
Form --> S : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.5.2b — VOPC UC 2.5 Nộp báo cáo (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ReportSubmissionForm {
  (from Presentation)
  --
  +submitReport(topicId : String, summary : String, file : FileData) : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class ReportTrackingManager {
  (from Application::Student & Lecturer Activities)
  --
  +submitProgressReport(studentId : String, topicId : String, dto : ReportSubmitDTO, file : FileData) : ProgressReport
  -verifyStudentMembershipInTopic(studentId : String, topicId : String) : void
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

ReportSubmissionForm "1" --> "1" ReportTrackingManager
ReportTrackingManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
ReportTrackingManager ..> IFileSecurityAndStorageSystem
ReportTrackingManager ..> IAuditLogSystem
@enduml
```

### 2.5.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững & Giao dịch (`with Persistence & Transaction`)
- Quét & lưu tệp vật lý qua `IFileSecurityAndStorageSystem` hoàn tất trước khi commit giao dịch nghiệp vụ lưu `ProgressReport` (`ResearchTopicDB.saveProgressReport`), `OutboxEvent` (`INotificationSystem`) và `AuditLog` (`IAuditLogSystem`) trong cùng `@Transactional`. Hạn nộp đối chiếu `ResearchPeriod.reportDeadline` với `serverNow`.

```plantuml
@startuml
title Hình 2.5.3a — Biểu đồ tuần tự UC 2.5 Nộp báo cáo (Bước 3: Tích hợp Persistence & Transaction)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":ReportSubmissionForm" as Form
participant ":ReportTrackingManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

S -> Form : submitReport(topicId, summary, file)
activate Form
Form -> Mgr : submitProgressReport(studentId, topicId, dto, file)
activate Mgr
Mgr -> TopicDB : findTopicById(topicId)
activate TopicDB
TopicDB --> Mgr : topic
deactivate TopicDB
Mgr -> TopicDB : findPeriodById(topic.periodId)
activate TopicDB
TopicDB --> Mgr : period
deactivate TopicDB
Mgr -> IFile : uploadSecureAttachment(file, PROGRESS_REPORT)
activate IFile
IFile --> Mgr : attachmentMetadata
deactivate IFile
note right of Mgr : @Transactional (REQUIRED)\nCompare serverNow vs period.reportDeadline -> ON_TIME / LATE
Mgr -> TopicDB : saveProgressReport(progressReport)
activate TopicDB
TopicDB --> Mgr : savedReport
deactivate TopicDB
Mgr -> INotif : sendUserNotification(supervisorAccount, newReportNotif)
activate INotif
INotif --> Mgr : void
deactivate INotif
Mgr -> IAudit : recordImmutableLog(submitReportEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
Mgr --> Form : savedReport
deactivate Mgr
Form --> S : showSuccess()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.5.3b — VOPC UC 2.5 Nộp báo cáo (Bước 3: Tích hợp Persistence)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ReportSubmissionForm {
  (from Presentation)
  --
  +submitReport(topicId : String, summary : String, file : FileData) : void
}

class ReportTrackingManager {
  (from Application::Student & Lecturer Activities)
  --
  +submitProgressReport(studentId : String, topicId : String, dto : ReportSubmitDTO, file : FileData) : ProgressReport
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findTopicById(topicId : String) : ResearchTopic
  +findPeriodById(periodId : String) : ResearchPeriod
  +saveProgressReport(report : ProgressReport) : ProgressReport
}

class ResearchPeriod {
  (from Business Services::Domain::ResearchTopic)
  -periodId : String
  -reportDeadline : DateTime
}

class ProgressReport {
  (from Business Services::Domain::ResearchTopic)
  -reportId : String
  -submissionStatus : SubmissionStatusEnum
  -attachmentFileId : String
  -submittedAt : DateTime
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +sendUserNotification(recipient : Account, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

ReportSubmissionForm "1" --> "1" ReportTrackingManager
ReportTrackingManager "1" --> "1" ResearchTopicDB
ReportTrackingManager ..> IFileSecurityAndStorageSystem
ReportTrackingManager ..> INotificationSystem
ReportTrackingManager ..> IAuditLogSystem
ResearchTopicDB "1" --> "0..*" ResearchPeriod
ResearchTopicDB "1" --> "0..*" ProgressReport
@enduml
```

### 2.5.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `ReportSubmissionForm` gửi `POST /api/topics/{topicId}/reports` (`multipart/form-data`, ≤ 50 MB, Cookie + CSRF) tới `ProgressReportApiController` (`Application::Web API`), chuyển `MultipartFile` thành `FileData` và trả `HTTP 201 Created (ProgressReportDTO)`.

```plantuml
@startuml
title Hình 2.5.4a — Biểu đồ tuần tự UC 2.5 Nộp báo cáo (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":ReportSubmissionForm" as Form
participant ":ProgressReportApiController" as Api
participant ":ReportTrackingManager" as Mgr

S -> Form : submitReport(topicId, summary, file)
activate Form
Form -> Api : POST /api/topics/{topicId}/reports (multipart/form-data + Cookie + CSRF)
activate Api
Api -> Mgr : submitProgressReport(studentId, topicId, reportSubmitDTO, fileData)
activate Mgr
Mgr --> Api : ProgressReport
deactivate Mgr
Api --> Form : HTTP 201 Created (ProgressReportDTO)
deactivate Api
Form --> S : displaySubmissionSuccess()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.5.4b — VOPC UC 2.5 Nộp báo cáo (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ReportSubmissionForm {
  (from Presentation)
  --
  +submitReport(topicId : String, summary : String, file : FileData) : void
}

class ProgressReportApiController {
  (from Application::Web API)
  --
  +getSubmissionContext(topicId : String) : ResponseEntity<ReportContextDTO>
  +postProgressReport(topicId : String, dto : ReportSubmitDTO, file : MultipartFile) : ResponseEntity<ProgressReportDTO>
}

class ReportTrackingManager {
  (from Application::Student & Lecturer Activities)
  --
  +getSubmissionContext(studentId : String, topicId : String) : ReportContextDTO
  +submitProgressReport(studentId : String, topicId : String, dto : ReportSubmitDTO, file : FileData) : ProgressReport
}

ReportSubmissionForm ..> ProgressReportApiController : HTTPS / multipart/form-data
ProgressReportApiController "1" --> "1" ReportTrackingManager
@enduml
```

### 2.5.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.5)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. **Lấy bối cảnh nộp bài:** `GET /api/topics/{topicId}/reports/context` kiểm tra phiên và trả hạn nộp (`ResearchPeriod.reportDeadline`) cùng các báo cáo đã nộp.
2. **Nộp báo cáo kèm tệp:** `POST /api/topics/{topicId}/reports` (`multipart/form-data` + Cookie + CSRF) qua `SecurityFilterChain` → `ProgressReportApiController` → `ReportTrackingManager`:
   - Kiểm tra `@PreAuthorize("hasRole('STUDENT')")` và quyền thành viên của `topicId` (vi phạm → ghi `IAuditLogSystem` `REQUIRES_NEW` + trả `403`).
   - Gọi `IFileSecurityAndStorageSystem.uploadSecureAttachment(fileData, PROGRESS_REPORT)` (quét `ClamAV` đồng bộ, ≤ 50 MB, fail-closed; lỗi tệp/mã độc trả `422`, lỗi ClamAV trả `503`).
   - Kiểm tra hợp lệ loại báo cáo/mốc (`milestone` / `reportType`) và quy tắc nộp lại (tạo phiên bản báo cáo mới gắn `versionNo`, không xóa vật lý bản đã nộp trước).
   - Trong `@Transactional`: đối chiếu đồng hồ máy chủ với `ResearchPeriod.reportDeadline` gắn nhãn `ON_TIME` hoặc `LATE` theo quy định gốc, lưu `ProgressReport` qua `ResearchTopicDB.saveProgressReport`, gửi thông báo GVHD qua `INotificationSystem.sendUserNotification` và ghi `IAuditLogSystem.recordImmutableLog` (`REQUIRED`) → trả `HTTP 201 Created (ProgressReportDTO)`. Nếu giao dịch DB rollback sau khi tệp đã ghi, đánh dấu/dọn tệp mồ côi theo cơ chế đối soát `FileSecurityAndStorageSystem`.

```plantuml
@startuml
title Hình 2.5.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.5: Nộp báo cáo (Integrated Final)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":ReportSubmissionForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":ProgressReportApiController" as Api
participant ":ReportTrackingManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

S -> Form : submitReport(topicId, summary, file)
activate Form
Form -> SecFilter : POST /api/topics/{topicId}/reports (multipart/form-data + Cookie + CSRF)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(studentId, STUDENT)
deactivate TokenStore
SecFilter -> Api : postProgressReport(topicId, dto, multipartFile)
activate Api
Api -> Mgr : submitProgressReport(studentId, topicId, dto, fileData)
activate Mgr
Mgr -> TopicDB : findTopicById(topicId)
activate TopicDB
TopicDB --> Mgr : topic
deactivate TopicDB
Mgr -> TopicDB : existsMembership(studentId, topic.periodId)
activate TopicDB
TopicDB --> Mgr : isMember
deactivate TopicDB
alt Not a member of topic
  Mgr -> IAudit : recordImmutableLog(forbiddenSubmitEvent)
  activate IAudit
  note right of IAudit : REQUIRES_NEW
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Api : throw AccessDeniedException
  Api --> SecFilter : HTTP 403 Forbidden
else Authorized member
  Mgr -> IFile : uploadSecureAttachment(fileData, PROGRESS_REPORT)
  activate IFile
  note right of IFile : Sync ClamAV scan <= 50MB (fail-closed)
  alt File clean & stored
    IFile --> Mgr : attachmentMetadata
    deactivate IFile
    note right of Mgr : @Transactional (REQUIRED)\nTag ON_TIME / LATE using server clock
    Mgr -> TopicDB : findPeriodById(topic.periodId)
    activate TopicDB
    TopicDB --> Mgr : period
    deactivate TopicDB
    Mgr -> TopicDB : saveProgressReport(progressReport)
    activate TopicDB
    TopicDB --> Mgr : savedReport
    deactivate TopicDB
    Mgr -> INotif : sendUserNotification(supervisorAccount, newReportNotif)
    activate INotif
    INotif --> Mgr : void
    deactivate INotif
    Mgr -> IAudit : recordImmutableLog(submitReportEvent)
    activate IAudit
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Api : savedReport
    Api --> SecFilter : HTTP 201 Created (ProgressReportDTO)
  else Invalid file / Malware / ClamAV error
    IFile --> Mgr : throw SecurityFileException
    Mgr --> Api : throw SecurityFileException
    deactivate Mgr
    Api --> SecFilter : HTTP 422 / 503 (ErrorDTO)
    deactivate Api
  end
end
SecFilter --> Form : response
deactivate SecFilter
Form --> S : displaySubmissionOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.5.5b — VOPC Thiết kế cuối cùng UC 2.5: Nộp báo cáo (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ReportSubmissionForm {
  (from Presentation)
  --
  +getReportForm(topicId : String) : void
  +submitReport(topicId : String, summary : String, file : File) : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class ProgressReportApiController {
  (from Application::Web API)
  --
  +getSubmissionContext(topicId : String) : ResponseEntity<ReportContextDTO>
  +postProgressReport(topicId : String, dto : ReportSubmitDTO, file : MultipartFile) : ResponseEntity<ProgressReportDTO>
}

class ReportTrackingManager {
  (from Application::Student & Lecturer Activities)
  --
  +getSubmissionContext(studentId : String, topicId : String) : ReportContextDTO
  +submitProgressReport(studentId : String, topicId : String, dto : ReportSubmitDTO, file : FileData) : ProgressReport
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findTopicById(topicId : String) : ResearchTopic
  +findPeriodById(periodId : String) : ResearchPeriod
  +existsMembership(studentId : String, periodId : String) : boolean
  +saveProgressReport(report : ProgressReport) : ProgressReport
}

class ResearchPeriod {
  (from Business Services::Domain::ResearchTopic)
  -periodId : String
  -reportDeadline : DateTime
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -periodId : String
  -supervisorId : String
}

class ProgressReport {
  (from Business Services::Domain::ResearchTopic)
  -reportId : String
  -milestone : String
  -submissionStatus : SubmissionStatusEnum
  -attachmentFileId : String
  -submittedAt : DateTime
}

class AttachmentMetadata {
  (from Business Services::Domain::Attachment)
  -fileId : String
  -storageKey : String
  -scanStatus : ScanStatusEnum
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +sendUserNotification(recipient : Account, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

ReportSubmissionForm ..> ProgressReportApiController : HTTPS/JSON
ProgressReportApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
ProgressReportApiController "1" --> "1" ReportTrackingManager
ReportTrackingManager "1" --> "1" ResearchTopicDB
ReportTrackingManager ..> IFileSecurityAndStorageSystem
ReportTrackingManager ..> INotificationSystem
ReportTrackingManager ..> IAuditLogSystem
ResearchTopicDB "1" --> "0..*" ResearchPeriod
ResearchTopicDB "1" --> "0..*" ResearchTopic
ResearchTopicDB "1" --> "0..*" ProgressReport
ResearchTopic "1" -- "0..*" ProgressReport
ProgressReport "1" --> "1" AttachmentMetadata : reportFile
@enduml
```
