package vn.edu.vnu.uet.nckh.subsystem.interfaces;

import java.util.List;
import java.util.Map;

public interface IFacultyManagementSystem {
    String exportApprovedTopicsAndGroups(String shiftId, long version, List<Map<String, Object>> approved);

    void retrySync(String taskId);

    List<Map<String, Object>> listSyncTasks();
}
