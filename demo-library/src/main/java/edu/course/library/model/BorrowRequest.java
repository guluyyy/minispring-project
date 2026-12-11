package edu.course.library.model;



/**
 * 职责：一次借阅输入，携带借阅者、身份和 Book；由业务代码创建。
 * 对应任务书：B01—B03、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public record BorrowRequest(String reader, ReaderType type, Book book) {
}
