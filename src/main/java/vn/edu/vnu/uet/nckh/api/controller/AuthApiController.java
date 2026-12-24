package vn.edu.vnu.uet.nckh.api.controller;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.AuthResultDTO;
import vn.edu.vnu.uet.nckh.api.dto.AuthResultDTO.CsrfTokenDTO;
import vn.edu.vnu.uet.nckh.api.dto.LoginRequestDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.security.SessionTokenStore;
import vn.edu.vnu.uet.nckh.service.AuthenticationManager;

@RestController
@RequestMapping("/api/v1/auth")
class AuthApiController {
    private final AuthenticationManager auth;
    private final boolean secure;

    AuthApiController(AuthenticationManager auth, @Value("${nckh.cookies-secure}") boolean secure) {
        this.auth = auth;
        this.secure = secure;
    }

    @GetMapping("/csrf")
    CsrfTokenDTO csrf(CsrfToken csrf) {
        return new CsrfTokenDTO(csrf.getToken());
    }

    @PostMapping("/login")
    ResponseEntity<AuthResultDTO> login(@RequestBody LoginRequestDTO credentials, HttpServletRequest request) {
        var outcome = auth.login(credentials.username(), credentials.password(), request.getRemoteAddr());
        require(
                outcome != null,
                HttpStatus.UNAUTHORIZED,
                "Thông tin đăng nhập không hợp lệ hoặc tài khoản đang bị khóa.");
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(outcome.token()).build().toString())
                .cacheControl(CacheControl.noStore())
                .body(new AuthResultDTO(outcome.id(), outcome.username(), outcome.name(), outcome.roles()));
    }

    @GetMapping("/me")
    AuthResultDTO me(@AuthenticationPrincipal PrincipalAccount actor) {
        return new AuthResultDTO(actor.id(), actor.username(), actor.fullName(), actor.roles());
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(@AuthenticationPrincipal PrincipalAccount actor) {
        auth.logout(actor);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("").maxAge(0).build().toString())
                .build();
    }

    private ResponseCookie.ResponseCookieBuilder cookie(String value) {
        return ResponseCookie.from(SessionTokenStore.COOKIE, value)
                .path("/")
                .httpOnly(true)
                .sameSite("Lax")
                .secure(secure);
    }
}
