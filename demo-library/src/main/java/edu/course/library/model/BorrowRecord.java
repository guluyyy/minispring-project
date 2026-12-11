package edu.course.library.model;



/**
 * 职责：成功借阅输出，保存借阅者、图书编号和借期天数。
 * 对应任务书：B03、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public record BorrowRecord(String reader, String bookId, int days) {
}
