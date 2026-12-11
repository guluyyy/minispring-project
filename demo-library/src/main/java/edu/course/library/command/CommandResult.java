package edu.course.library.command;



/**
 * 职责：顺序执行器的单条结果，明确成功与失败消息。
 * 对应任务书：5 进阶选做 A。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public record CommandResult(boolean success, String message) {
}
