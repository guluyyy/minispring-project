package edu.course.library.workflow;

import edu.course.library.model.Book;
import edu.course.library.model.BorrowRecord;
import edu.course.library.model.BorrowRequest;
import edu.course.minispring.annotation.Monitored;

/**
 * 职责：借阅服务入口；监控 borrow，归还由 BookState 决定，主流程由工作流完成。
 * 对应任务书：B05、B07、L06、T18。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class LibraryService implements LibraryOperations {
    private final StandardBorrowWorkflow workflow;

    public LibraryService(StandardBorrowWorkflow workflow) {
        this.workflow = workflow;
    }

    /** B07 / L06：公开接口经 JDK 代理进入此方法，再委托固定借阅工作流。 */
    @Monitored
    public BorrowRecord borrow(BorrowRequest request) {
        return workflow.execute(request);
    }

    /** B05：直接委托 Book 当前状态对象判断是否允许归还。 */
    public void giveBack(Book book) {
        book.giveBack();
    }
}
