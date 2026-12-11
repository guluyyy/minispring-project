package edu.course.library.model;



/**
 * 职责：图书三种状态的外部只读表示；真实转换由 BookState 对象负责。
 * 对应任务书：B02、B04—B05、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public enum BookStatus {
    AVAILABLE, BORROWED, MAINTENANCE
}
