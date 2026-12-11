package edu.course.minispring.scope;



/**
 * 职责：每次获取都调用创建函数，不由容器自动销毁实例。
 * 对应任务书：4.3、T03。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class PrototypeScope implements Scope {
    /** 4.3 / T03：忽略缓存，每次触发完整创建和初始化；销毁由调用方负责。 */
    public Object get(String name, java.util.function.Supplier<Object> creator) {
        return creator.get();
    }
}
