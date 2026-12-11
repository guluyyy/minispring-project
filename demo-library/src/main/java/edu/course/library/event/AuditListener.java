package edu.course.library.event;

import java.util.ArrayList;
import java.util.List;

/**
 * 职责：成功事件审计监听器；保留事件快照供断言。
 * 对应任务书：B06、T16。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class AuditListener implements BorrowListener {
    private final List<BorrowSucceededEvent> events = new ArrayList<>();

    public AuditListener() {
    }

    /** B06 / T16：同步记录一条成功事件；拒绝借阅不会触发本方法。 */
    public void onBorrow(BorrowSucceededEvent event) {
        events.add(event);
    }

    public List<BorrowSucceededEvent> events() {
        return List.copyOf(events);
    }
}
