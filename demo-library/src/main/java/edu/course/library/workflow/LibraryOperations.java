package edu.course.library.workflow;

import edu.course.library.model.Book;
import edu.course.library.model.BorrowRecord;
import edu.course.library.model.BorrowRequest;

/**
 * 职责：借阅服务公开接口；容器对它注入并返回 JDK 代理。
 * 对应任务书：B07、L06、T18。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public interface LibraryOperations {
    BorrowRecord borrow(BorrowRequest request);

    void giveBack(Book book);
}
