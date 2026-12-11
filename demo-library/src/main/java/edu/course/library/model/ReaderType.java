package edu.course.library.model;



/**
 * 职责：借阅者身份枚举；策略路由依据每次请求选择学生或教师借期。
 * 对应任务书：B01、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public enum ReaderType {
    STUDENT, TEACHER
}
