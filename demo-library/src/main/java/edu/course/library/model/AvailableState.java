package edu.course.library.model;



/**
 * 职责：可借状态：借阅转 BORROWED；未借出时归还必须拒绝。
 * 对应任务书：B02—B05、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class AvailableState implements BookState {
    public BookStatus status() {
        return BookStatus.AVAILABLE;
    }

    public BookState borrow() {
        return BorrowedState.INSTANCE;
    }

    public BookState giveBack() {
        throw new IllegalStateException("未借出图书不能归还");
    }
}
