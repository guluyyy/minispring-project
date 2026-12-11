package edu.course.minispring.bean;



/**
 * 职责：统一 Bean 获取接口；真实工厂与访问统计装饰器实现相同调用契约。
 * 对应任务书：4.5、T12—T13。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public interface BeanFactory {
    Object getBean(String name);

    <T> T getBean(Class<T> type);
}
