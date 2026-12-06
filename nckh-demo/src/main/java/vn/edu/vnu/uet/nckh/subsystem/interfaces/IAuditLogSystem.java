package vn.edu.vnu.uet.nckh.subsystem.interfaces;

import java.util.List;
import java.util.Map;
public interface IAuditLogSystem {
    void record(String actor, String action, String target, String id, Map<String,?> data);
    void rejected(String actor, String ip, String action, String target, String id, Map<String,?> data);
    List<Map<String,Object>> listMasked();
}
