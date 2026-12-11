package edu.course.library.event;

import java.util.ArrayList;
import java.util.List;

/**
 * 职责：同步顺序发布成功事件；拒绝借阅时工作流不调用它。
 * 对应任务书：B06、T16。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class BorrowEventPublisher {
    private final List<BorrowListener> listeners = new ArrayList<>();

    public BorrowEventPublisher() {
    }

    /** B06：装配入口显式登记监听器；不要求框架集合注入或事件总线。 */
    public void addListener(BorrowListener listener) {
        listeners.add(listener);
    }

    /** B06 / T16：借阅成功后同步顺序通知所有监听器；失败借阅根本不调用这里。 */
    public void publish(BorrowSucceededEvent event) {
        // 同步 for-each：通知监听器执行完才轮到审计监听器；任务书不要求异步。
        for (BorrowListener listener : listeners)
            listener.onBorrow(event);
    }
}
