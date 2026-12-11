package edu.course.library.command;



/**
 * 职责：选做命令模式接口，把一次借阅或归还封装为统一执行动作。
 * 对应任务书：5 进阶选做 A。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public interface LibraryCommand {
    void execute();
}
