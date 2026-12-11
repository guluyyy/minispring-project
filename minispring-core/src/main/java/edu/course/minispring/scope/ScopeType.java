package edu.course.minispring.scope;



/**
 * 职责：选择 singleton 或 prototype 作用域；它描述容器获取规则，不等同 GoF 单例或原型模式。
 * 对应任务书：4.3、T02—T03。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public enum ScopeType {
    SINGLETON, PROTOTYPE
}
