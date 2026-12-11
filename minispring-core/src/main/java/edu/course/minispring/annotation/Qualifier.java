package edu.course.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 职责：构造器参数限定符；同类型候选不唯一时按已注册名称精确选择，并检查类型兼容。
 * 对应任务书：4.2、T05—T06。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface Qualifier {
    String value();
}
