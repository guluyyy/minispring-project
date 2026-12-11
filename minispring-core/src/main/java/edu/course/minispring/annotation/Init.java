package edu.course.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 职责：初始化标记；目标对象构造和依赖注入完成后调用一次 public 无参 void 方法。
 * 对应任务书：4.3、T08。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Init {
}
