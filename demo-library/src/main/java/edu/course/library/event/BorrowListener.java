package edu.course.library.event;



/**
 * 职责：同步成功事件的观察者接口；通知和审计分别实现。
 * 对应任务书：B06、T16。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public interface BorrowListener {
    void onBorrow(BorrowSucceededEvent event);
}
