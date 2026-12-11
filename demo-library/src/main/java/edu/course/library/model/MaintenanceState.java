package edu.course.library.model;



/**
 * 职责：维修状态：借阅和归还都拒绝，状态保持不变。
 * 对应任务书：B02、B04—B05、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class MaintenanceState implements BookState {
    public BookStatus status() {
        return BookStatus.MAINTENANCE;
    }

    public BookState borrow() {
        throw new IllegalStateException("图书维修中");
    }

    public BookState giveBack() {
        throw new IllegalStateException("维修中图书不能归还");
    }
}
