package edu.course.library.policy;

import edu.course.library.model.ReaderType;

/**
 * 职责：教师借期策略，固定返回 30 天。
 * 对应任务书：B01、L02、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class TeacherPolicy implements BorrowPolicy {
    public TeacherPolicy() {
    }

    public ReaderType type() {
        return ReaderType.TEACHER;
    }

    public int days() {
        return 30;
    }
}
