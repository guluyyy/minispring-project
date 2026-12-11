package edu.course.library.model;



/**
 * 职责：状态模式接口，定义当前状态允许的借阅和归还转换。
 * 对应任务书：B02、B04—B05、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public interface BookState {
    BookStatus status();

    BookState borrow();

    BookState giveBack();
}
