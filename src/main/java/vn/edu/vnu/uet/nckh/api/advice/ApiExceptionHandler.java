package vn.edu.vnu.uet.nckh.api.advice;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.security.SecurityIntrusionRecorder;

@RestControllerAdvice
class ApiExceptionHandler {
    private final SecurityIntrusionRecorder recorder;

    ApiExceptionHandler(SecurityIntrusionRecorder recorder) {
        this.recorder = recorder;
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<?> status(ResponseStatusException error, HttpServletRequest request) {
        String reason = error.getReason() == null ? "Yêu cầu chưa được thực hiện." : error.getReason();
        if (error.getStatusCode().value() == 403) recorder.record(request, "OBJECT_ACCESS_DENIED", reason);
        return ResponseEntity.status(error.getStatusCode()).body(Map.of("message", reason));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<?> denied(HttpServletRequest request) {
        recorder.record(request, "ACCESS_DENIED", "Access denied");
        return ResponseEntity.status(403)
                .body(Map.of("message", "Bạn không có quyền thực hiện thao tác này hoặc phiên yêu cầu đã hết hạn."));
    }

    @ExceptionHandler({
        DataIntegrityViolationException.class,
        PessimisticLockingFailureException.class,
        ObjectOptimisticLockingFailureException.class
    })
    ResponseEntity<?> conflict() {
        return ResponseEntity.status(409)
                .body(Map.of("message", "Dữ liệu đã thay đổi hoặc bị trùng. Vui lòng tải lại và thử lại."));
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MissingServletRequestPartException.class,
        MissingRequestHeaderException.class
    })
    ResponseEntity<?> badRequest() {
        return ResponseEntity.badRequest().body(Map.of("message", "Dữ liệu gửi lên thiếu hoặc sai định dạng."));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<?> tooLarge() {
        return ResponseEntity.status(413).body(Map.of("message", "Dung lượng tệp vượt giới hạn."));
    }
}
