package vn.edu.vnu.uet.nckh.subsystem.interfaces;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
public interface INotificationSystem {
    String send(String sender, Collection<String> recipients, String title, String content, String channel);
    String sendToResearchGroup(String topic, String sender, Collection<String> recipients, String title, String content);
    List<Map<String,Object>> researchGroupAnnouncements(String topic);
    List<Map<String,Object>> inbox(String account);
    List<Map<String,Object>> sent(String sender);
    void read(String account, String id);
    void revoke(String actor, String id);
    SseEmitter connect(String account, String sessionHash);
    void closeAccount(String account);
    void closeSession(String sessionHash);
}
