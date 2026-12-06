package vn.edu.vnu.uet.nckh.api.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Login;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.security.SessionTokenStore;
import vn.edu.vnu.uet.nckh.service.AuthenticationManager;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

@RestController
@RequestMapping("/api/v1/auth")
class AuthApiController {
    private final AuthenticationManager auth;
    private final boolean secure;
    AuthApiController(AuthenticationManager auth,@Value("${nckh.cookies-secure}") boolean secure) { this.auth=auth; this.secure=secure; }

    @GetMapping("/csrf") Map<String,String> csrf(CsrfToken csrf) { return Map.of("token",csrf.getToken()); }

    @PostMapping("/login")
    ResponseEntity<?> login(@RequestBody Login credentials,HttpServletRequest request) {
        var outcome=auth.login(credentials.username(),credentials.password(),request.getRemoteAddr());
        require(outcome!=null,HttpStatus.UNAUTHORIZED,"Thông tin đăng nhập không hợp lệ hoặc tài khoản đang bị khóa.");
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,cookie(outcome.token()).build().toString())
            .cacheControl(CacheControl.noStore()).body(Map.of("id",outcome.id(),"username",outcome.username(),
                "fullName",outcome.name(),"roles",outcome.roles()));
    }

    @GetMapping("/me") Map<String,?> me(@AuthenticationPrincipal PrincipalAccount actor) {
        return Map.of("id",actor.id(),"username",actor.username(),"fullName",actor.fullName(),"roles",actor.roles());
    }

    @PostMapping("/logout") ResponseEntity<Void> logout(@AuthenticationPrincipal PrincipalAccount actor) {
        auth.logout(actor);
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE,cookie("").maxAge(0).build().toString()).build();
    }

    private ResponseCookie.ResponseCookieBuilder cookie(String value) {
        return ResponseCookie.from(SessionTokenStore.COOKIE,value).path("/").httpOnly(true).sameSite("Lax").secure(secure);
    }
}
