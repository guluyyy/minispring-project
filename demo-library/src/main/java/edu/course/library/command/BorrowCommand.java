package edu.course.library.command;

import edu.course.library.model.BorrowRequest;
import edu.course.library.workflow.LibraryOperations;

/**
 * 职责：借阅命令，保存服务与请求并延后调用 borrow。
 * 对应任务书：5 进阶选做 A。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class BorrowCommand implements LibraryCommand {
    private final LibraryOperations service;
    private final BorrowRequest request;

    public BorrowCommand(LibraryOperations service, BorrowRequest request) {
        this.service = service;
        this.request = request;
    }

    public void execute() {
        service.borrow(request);
    }
}
