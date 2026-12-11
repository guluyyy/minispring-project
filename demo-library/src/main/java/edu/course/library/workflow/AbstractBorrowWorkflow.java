package edu.course.library.workflow;

import edu.course.library.event.BorrowEventPublisher;
import edu.course.library.event.BorrowSucceededEvent;
import edu.course.library.model.BookStatus;
import edu.course.library.model.BorrowRecord;
import edu.course.library.model.BorrowRequest;
import edu.course.library.policy.BorrowPolicyRouter;
import edu.course.library.store.BorrowRecordStore;
import java.util.Objects;

/**
 * 职责：模板方法固定合法性、借期、状态、记录和事件步骤，并提供成功记录扩展点。
 * 对应任务书：B01—B06、T15—T16。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public abstract class AbstractBorrowWorkflow {
    private final BorrowPolicyRouter router;
    private final BorrowRecordStore store;
    private final BorrowEventPublisher publisher;

    protected AbstractBorrowWorkflow(BorrowPolicyRouter router, BorrowRecordStore store,
            BorrowEventPublisher publisher) {
        this.router = router;
        this.store = store;
        this.publisher = publisher;
    }

    /**
     * B01—B06：先拒绝不可借图书，再按本次身份确定 14/30 天；成功后变更状态、
     * 保存一条记录、执行扩展点，最后同步发布一次事件。拒绝路径不改变状态、
     * 记录数或监听器计数。通知失败不会回滚已完成的借阅，符合任务书边界。
     */
    public final BorrowRecord execute(BorrowRequest request) {
        // Objects.requireNonNull 在入口立即拒绝缺失输入，避免后面读字段时
        // 出现不易定位的空指针；Book 等领域数据由业务方创建，不经容器注册。
        Objects.requireNonNull(request);
        Objects.requireNonNull(request.book());
        // 非 AVAILABLE 时调用当前状态对象的 borrow()，让 BORROWED 和
        // MAINTENANCE 给出各自明确的拒绝原因。这里的异常发生在记录和事件之前。
        // AVAILABLE 先不转换：还要先根据身份确定借期，再执行状态转换。
        if (request.book().status() != BookStatus.AVAILABLE)
            request.book().borrow();
        // 策略路由依据“本次请求”的身份选 14 或 30 天；不把借期写死在流程里。
        int days = router.select(request.type()).days();
        request.book().borrow();
        BorrowRecord record = new BorrowRecord(request.reader(), request.book().id(), days);
        store.add(record);
        // 模板方法的扩展点由具体子类实现，主流程的先后顺序仍由 final 方法固定。
        afterRecord(record);
        // 成功事件同步分发；监听器异常由调用方看到，本案例不做回滚。
        publisher.publish(new BorrowSucceededEvent(record));
        return record;
    }

    protected abstract void afterRecord(BorrowRecord record);
}
