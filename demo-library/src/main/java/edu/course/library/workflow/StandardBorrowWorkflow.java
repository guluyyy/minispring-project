package edu.course.library.workflow;

import edu.course.library.event.BorrowEventPublisher;
import edu.course.library.model.BorrowRecord;
import edu.course.library.policy.BorrowPolicyRouter;
import edu.course.library.store.BorrowRecordStore;

/**
 * 职责：具体工作流实现成功记录扩展点，证明模板可扩展而非固定函数。
 * 对应任务书：B03、模板方法模式、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class StandardBorrowWorkflow extends AbstractBorrowWorkflow {
    private int completed;

    public StandardBorrowWorkflow(BorrowPolicyRouter router, BorrowRecordStore store,
            BorrowEventPublisher publisher) {
        super(router, store, publisher);
    }

    /** 模板方法真实扩展点：每次成功保存记录后增加完成次数，拒绝借阅不会调用。 */
    protected void afterRecord(BorrowRecord record) {
        completed++;
    }

    public int completed() {
        return completed;
    }
}
