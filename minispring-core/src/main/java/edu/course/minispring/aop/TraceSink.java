package edu.course.minispring.aop;



/**
 * 职责：拦截器轨迹输出接口；允许测试记录器观察顺序而不依赖控制台打印。
 * 对应任务书：4.4、T09—T10。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public interface TraceSink {
    /** T09—T10：记录可断言的顺序标签，例如 log-enter 和 timer-end。 */
    void record(String event);

    /** 4.4：记录本次调用的实际耗时；默认空实现便于只关心顺序的记录器。 */
    default void recordDurationNanos(long nanos) {
    }
}
