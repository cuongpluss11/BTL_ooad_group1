package vn.edu.vnu.uet.nckh.subsystem.university;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IUniversityDBSystem.AcademicProfile;

@Component
class UniversityApiAdapter {
    private final RestClient web;
    private final String base;

    UniversityApiAdapter(RestClient web, @Value("${nckh.university-url}") String base) {
        this.web = web;
        this.base = base;
    }

    AcademicProfile fetchAcademicProfile(String studentCode) {
        try {
            return web.get()
                    .uri(base + "/students/{code}/academic", studentCode)
                    .retrieve()
                    .body(AcademicProfile.class);
        } catch (RestClientResponseException error) {
            if (error.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Không tìm thấy hồ sơ học vụ tại Trường.");
            }
            throw unavailable();
        } catch (RestClientException error) {
            throw unavailable();
        }
    }

    private static ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Chưa thể lấy dữ liệu học vụ từ Trường.");
    }
}
