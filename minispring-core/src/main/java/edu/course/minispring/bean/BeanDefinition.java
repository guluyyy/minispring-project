package edu.course.minispring.bean;

import edu.course.minispring.scope.ScopeType;

/**
 * 职责：保存 Bean 名称、实现类和作用域的不可变元数据；注册阶段不实例化对象。
 * 对应任务书：3.1、T01。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public record BeanDefinition(String name, Class<?> type, ScopeType scope) {
}
