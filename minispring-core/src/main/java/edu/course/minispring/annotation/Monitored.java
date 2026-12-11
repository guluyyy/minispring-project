package edu.course.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 职责：业务实现方法的增强标记；仅接口代理调用此方法时经过日志和计时链。
 * 对应任务书：4.4、T09—T11。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Monitored {
}
