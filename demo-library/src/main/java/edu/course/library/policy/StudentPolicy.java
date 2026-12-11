package edu.course.library.policy;

import edu.course.library.model.ReaderType;

/**
 * 职责：学生借期策略，固定返回 14 天。
 * 对应任务书：B01、L01、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class StudentPolicy implements BorrowPolicy {
    public StudentPolicy() {
    }

    public ReaderType type() {
        return ReaderType.STUDENT;
    }

    public int days() {
        return 14;
    }
}
