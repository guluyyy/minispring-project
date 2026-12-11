package edu.course.library.event;

import edu.course.library.model.BorrowRecord;

/**
 * 职责：成功借阅后发布的不可变事件，载有新借阅记录。
 * 对应任务书：B06、T16。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public record BorrowSucceededEvent(BorrowRecord record) {
}
