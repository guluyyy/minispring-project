package edu.course.library.model;



/**
 * 职责：已借状态：重复借阅拒绝；归还转 AVAILABLE。
 * 对应任务书：B02—B05、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class BorrowedState implements BookState {
    public static final BorrowedState INSTANCE = new BorrowedState();

    public BookStatus status() {
        return BookStatus.BORROWED;
    }

    public BookState borrow() {
        throw new IllegalStateException("图书已借出");
    }

    public BookState giveBack() {
        return new AvailableState();
    }
}
