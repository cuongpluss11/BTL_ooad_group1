package vn.edu.vnu.uet.nckh.subsystem.interfaces;

import java.time.LocalDateTime;
public interface IBackgroundJobSchedulerSystem {
    void schedule(String type, String target, LocalDateTime at, long version);
    void cancel(String target);
}
