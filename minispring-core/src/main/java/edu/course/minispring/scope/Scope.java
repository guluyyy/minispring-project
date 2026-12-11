package edu.course.minispring.scope;



/**
 * 职责：作用域策略接口；工厂通过它决定复用最终对外对象还是每次创建。
 * 对应任务书：4.3、T02—T03。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public interface Scope {
    Object get(String name, java.util.function.Supplier<Object> creator);
}
