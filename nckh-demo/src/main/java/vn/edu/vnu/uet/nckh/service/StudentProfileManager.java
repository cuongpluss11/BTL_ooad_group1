package vn.edu.vnu.uet.nckh.service;

import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Service
public class StudentProfileManager {
    private final UserDB db;
    private final IUniversityDBSystem university;
    private final IFileSecurityAndStorageSystem files;
    private final IAuditLogSystem audit;
    private final org.springframework.transaction.support.TransactionTemplate tx;

    StudentProfileManager(UserDB db, IUniversityDBSystem university, IFileSecurityAndStorageSystem files,
                          IAuditLogSystem audit, org.springframework.transaction.PlatformTransactionManager transactionManager) {
        this.db=db; this.university=university; this.files=files; this.audit=audit;
        this.tx=new org.springframework.transaction.support.TransactionTemplate(transactionManager);
    }

    public record ProfileInput(String phoneNumber, java.util.List<String> skills, String experiences, java.util.List<String> researchInterests) {}

    public Map<String,Object> get(String account) {
        return db.one("""
            SELECT p.profile_id,p.student_code,p.class_name,p.academic_year,p.gpa,p.cpa,p.phone_number,p.skills_json,
            p.experiences,p.research_interests_json,p.cv_file_id,a.full_name,a.email FROM student_profiles p
            JOIN accounts a USING(account_id) WHERE p.account_id=?
            """,account);
    }

    public Map<String,Object> sync(String account) {
        var profile = get(account);
        var academic=university.readAcademicProfile(str(profile,"student_code"));
        return tx.execute(status -> {
            db.run("UPDATE student_profiles SET class_name=?,academic_year=?,gpa=?,cpa=? WHERE account_id=?",
                academic.className(),academic.academicYear(),academic.gpa(),academic.cpa(),account);
            audit.record(account,"ACADEMIC_PROFILE_SYNCED","StudentProfile",str(profile,"profile_id"),Map.of("source","UniversityAPI"));
            return get(account);
        });
    }

    @Transactional
    public Map<String,Object> update(String account, ProfileInput input, IFileSecurityAndStorageSystem.Upload upload) {
        var profile=db.one("SELECT profile_id FROM student_profiles WHERE account_id=? FOR UPDATE",account);
        String profileId=str(profile,"profile_id");
        if (input != null) {
            db.run("""
                UPDATE student_profiles SET phone_number=?,skills_json=?,experiences=?,research_interests_json=? WHERE account_id=?
                """,optional(input.phoneNumber(),20),stringArray(input.skills()),optional(input.experiences(),8000),
                stringArray(input.researchInterests()),account);
        }
        if (upload!=null) {
            String file=files.store(account,"PROFILE",profileId,IFileSecurityAndStorageSystem.Purpose.CV,upload);
            db.run("UPDATE student_profiles SET cv_file_id=? WHERE account_id=?",file,account);
        }
        audit.record(account,"PROFILE_UPDATED","StudentProfile",profileId,Map.of());
        return get(account);
    }

    public IFileSecurityAndStorageSystem.Download cv(String account, String fileId) {
        var profile=get(account);
        require(fileId.equals(profile.get("cv_file_id")),org.springframework.http.HttpStatus.NOT_FOUND,"Không tìm thấy CV.");
        return files.load("PROFILE",str(profile,"profile_id"),fileId);
    }

    private String stringArray(java.util.List<String> values) {
        if (values==null) return null;
        require(values.size()<=30,org.springframework.http.HttpStatus.BAD_REQUEST,"Tối đa 30 mục.");
        return db.encode(values.stream().map(v -> text(v,150,"Nội dung")).toList());
    }
}
