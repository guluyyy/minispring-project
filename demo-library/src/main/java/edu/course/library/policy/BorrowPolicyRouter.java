package edu.course.library.policy;

import edu.course.library.model.ReaderType;

/**
 * 职责：按当前请求身份选择学生或教师策略；借期在每次借阅时动态确定。
 * 对应任务书：B01、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class BorrowPolicyRouter {
    private final StudentPolicy student;
    private final TeacherPolicy teacher;

    public BorrowPolicyRouter(StudentPolicy student, TeacherPolicy teacher) {
        this.student = student;
        this.teacher = teacher;
    }

    /** B01 / T15：对每次请求重新选策略，学生 14 天、教师 30 天。 */
    public BorrowPolicy select(ReaderType type) {
        // switch 表达式直接返回 BorrowPolicy；两个分支返回不同策略对象，
        // 后续工作流只调用统一的 days()，无需关心具体身份类。
        return switch (type) {
            case STUDENT -> student;
            case TEACHER -> teacher;
        };
    }
}
