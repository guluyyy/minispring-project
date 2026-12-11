package edu.course.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 职责：进阶扫描标记；扫描器只发现并注册定义，不创建对象。
 * 对应任务书：3.2、进阶选做 B。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Component {
}
