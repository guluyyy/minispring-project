package edu.course.library.command;

import edu.course.library.model.Book;
import edu.course.library.workflow.LibraryOperations;

/**
 * 职责：归还命令，保存服务与图书并延后调用 giveBack。
 * 对应任务书：5 进阶选做 A。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class ReturnCommand implements LibraryCommand {
    private final LibraryOperations service;
    private final Book book;

    public ReturnCommand(LibraryOperations service, Book book) {
        this.service = service;
        this.book = book;
    }

    public void execute() {
        service.giveBack(book);
    }
}
