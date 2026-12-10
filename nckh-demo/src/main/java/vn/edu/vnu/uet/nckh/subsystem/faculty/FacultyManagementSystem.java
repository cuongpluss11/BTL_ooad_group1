package vn.edu.vnu.uet.nckh.subsystem.faculty;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFacultyManagementSystem;

@Component
public class FacultyManagementSystem implements IFacultyManagementSystem {
    private final AdminDB db;
    private final FacultyPayloadSerializer payload;

    FacultyManagementSystem(AdminDB db, FacultyPayloadSerializer payload) {
        this.db = db;
        this.payload = payload;
    }

    @Override
    public String exportApprovedTopicsAndGroups(String shiftId, long version, List<Map<String, Object>> approved) {
        String task = id();
        String key = "shift:" + shiftId + ":" + version;
        db.insertFacultySyncTask(task, shiftId, payload.serialize(shiftId, approved), key);
        return task;
    }

    @Override
    public void retrySync(String taskId) {
        require(db.requeueFacultyTask(taskId), HttpStatus.CONFLICT, "Tác vụ chưa ở trạng thái có thể thử lại.");
    }

    @Override
    public List<Map<String, Object>> listSyncTasks() {
        return db.listFacultyTasks();
    }
}
