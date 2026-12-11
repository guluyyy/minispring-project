package edu.course.minispring.metrics;

import edu.course.minispring.bean.BeanFactory;

/**
 * 职责：组合真实工厂的装饰器；仅统计 ApplicationContext 发起的外部 getBean。
 * 对应任务书：4.5、T12—T13。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class MetricsBeanFactory implements BeanFactory {
    private final BeanFactory delegate;
    private long successes, failures;

    public MetricsBeanFactory(BeanFactory delegate) {
        this.delegate = delegate;
    }

    /**
     * 每个 Context 显式 getBean 恰计一次；成功与失败分别增加计数，
     * 异常原样继续抛出。构造器递归依赖直接访问 DefaultBeanFactory，不经过这里。
     * 对应 T12—T13。
     */
    private <T> T count(java.util.function.Supplier<T> action) {
        // Supplier<T> 把“真正取 Bean 的动作”作为参数传进来，名称查找和
        // 类型查找都复用这一个计数逻辑。只有 Context 显式请求会走到这里；
        // DefaultBeanFactory 内部递归解析依赖直接调用自身，不会重复计数。
        try {
            T result = action.get();
            successes++;
            return result;
        } catch (RuntimeException e) {
            // 只记录失败次数，不把异常吞掉或换成默认值；调用者仍收到原错误。
            failures++;
            throw e;
        }
    }

    public Object getBean(String name) {
        return count(() -> delegate.getBean(name));
    }

    public <T> T getBean(Class<T> type) {
        return count(() -> delegate.getBean(type));
    }

    public BeanAccessStats snapshot() {
        // record 是不可变数据载体。total 每次由两类结果相加，始终满足统计不变式。
        return new BeanAccessStats(successes + failures, successes, failures);
    }
}
