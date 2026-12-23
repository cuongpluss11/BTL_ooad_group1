package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;

@Service
public class StudentProfileManager {
    private final UserDB db;
    private final IUniversityDBSystem university;
    private final IFileSecurityAndStorageSystem files;
    private final IAuditLogSystem audit;
    private final TransactionTemplate tx;

    StudentProfileManager(
            UserDB db,
            IUniversityDBSystem university,
            IFileSecurityAndStorageSystem files,
            IAuditLogSystem audit,
            PlatformTransactionManager transactionManager) {
        this.db = db;
        this.university = university;
        this.files = files;
        this.audit = audit;
        this.tx = new TransactionTemplate(transactionManager);
    }

    public record ProfileInput(
            String phoneNumber, List<String> skills, String experiences, List<String> researchInterests) {}

    public Map<String, Object> get(String account) {
        return db.findStudentProfileByAccountId(account);
    }

    public record SyncResult(Map<String, Object> profile, String warning) {}

    public SyncResult sync(String account) {
        var profile = get(account);
        IUniversityDBSystem.AcademicProfile academic;
        try {
            academic = university.readAcademicProfile(str(profile, "student_code"));
        } catch (ResponseStatusException error) {
            if (!error.getStatusCode().is5xxServerError()) throw error;
            return new SyncResult(profile, error.getReason());
        }
        return tx.execute(status -> {
            db.updateReadOnlyAcademicFields(
                    account, academic.className(), academic.academicYear(), academic.gpa(), academic.cpa());
            audit.record(
                    account,
                    "ACADEMIC_PROFILE_SYNCED",
                    "StudentProfile",
                    str(profile, "profile_id"),
                    Map.of("source", "UniversityAPI"));
            return new SyncResult(get(account), null);
        });
    }

    @Transactional
    public Map<String, Object> update(String account, ProfileInput input, IFileSecurityAndStorageSystem.Upload upload) {
        db.lock(account);
        var profile = db.lockStudentProfileByAccountId(account);
        String profileId = str(profile, "profile_id");
        if (input != null) {
            db.saveStudentProfile(
                    account,
                    optional(input.phoneNumber(), 20),
                    cleanList(input.skills()),
                    optional(input.experiences(), 8000),
                    cleanList(input.researchInterests()));
        }
        if (upload != null) {
            String file = files.store(account, "PROFILE", profileId, IFileSecurityAndStorageSystem.Purpose.CV, upload);
            db.updateStudentCvFile(account, file);
        }
        audit.record(account, "PROFILE_UPDATED", "StudentProfile", profileId, Map.of());
        return get(account);
    }

    public IFileSecurityAndStorageSystem.Download cv(String account, String fileId) {
        var profile = get(account);
        require(fileId.equals(profile.get("cv_file_id")), HttpStatus.NOT_FOUND, "Không tìm thấy tệp CV.");
        return files.load("PROFILE", str(profile, "profile_id"), fileId);
    }

    private static List<String> cleanList(List<String> values) {
        if (values == null) return null;
        require(
                values.size() <= 30,
                HttpStatus.BAD_REQUEST,
                "Chỉ nhập tối đa 30 mục cho kỹ năng hoặc hướng nghiên cứu.");
        return values.stream().map(v -> text(v, 150, "Nội dung")).toList();
    }
}
