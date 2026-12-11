package edu.course.minispring.aop;

import edu.course.minispring.annotation.Monitored;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;

/**
 * 职责：只对实现接口且方法带 @Monitored 的目标建立 JDK 动态代理；未标注方法直接调用。
 * 对应任务书：4.4、T09—T11。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class ProxyFactory {
    private final TraceSink sink;

    public ProxyFactory(TraceSink sink) {
        this.sink = sink;
    }

    /**
     * 若目标没有 @Monitored，原样返回；需要增强却无业务接口则明确失败。
     * 代理按接口方法找到实现方法，只有实现方法标注时才建立本次调用的独立链。
     * 顺序固定为日志外层、计时内层，目标异常保持原样传播。对应 T09—T11。
     */
    public Object wrap(Object target) {
        // Class<?>：运行时只知道“这是某个类”，不必把业务类写死在框架中。
        // getMethods() 取 public 方法；stream + anyMatch 只判断是否至少有一个方法需要增强。
        // 这里先做一次总检查，完全不需要增强的 Bean 直接返回目标，避免无意义的代理。
        Class<?> type = target.getClass();
        boolean monitored = Arrays.stream(type.getMethods()).anyMatch(m -> m.isAnnotationPresent(Monitored.class));
        if (!monitored)
            return target;

        // JDK Proxy 只能生成“实现接口”的对象，不能生成目标类的子类。
        // 因此增强 Bean 应通过业务接口获取；无接口却标注 @Monitored 是配置错误。
        Class<?>[] interfaces = type.getInterfaces();
        if (interfaces.length == 0)
            throw new IllegalStateException("@Monitored Bean 无业务接口: " + type.getName());

        // 三个参数依次是类加载器、代理要实现的接口、调用处理器。
        // lambda 是 InvocationHandler.invoke 的简写：每次用户调用代理接口方法，
        // JVM 都会传入 proxy（代理）、method（本次接口方法）、args（实参）。
        // lambda 捕获外层的 target/type，因此能把调用转发给真正的业务对象。
        return Proxy.newProxyInstance(type.getClassLoader(), interfaces, (proxy, method, args) -> {
            // equals/hashCode/toString 属于 Object，不是这里定义的业务切点。
            if (method.getDeclaringClass() == Object.class)
                return method.invoke(target, args);

            // method 来自接口，而 @Monitored 标在实现类方法上；按方法名与参数类型
            // 反查实现方法，才能正确读取注解。参数类型也参与匹配以区分重载方法。
            Method implementation = type.getMethod(method.getName(), method.getParameterTypes());
            if (!implementation.isAnnotationPresent(Monitored.class)) {
                try {
                    return implementation.invoke(target, args);
                } catch (InvocationTargetException e) {
                    // 反射把目标异常包进 InvocationTargetException；拆包后调用者
                    // 仍看到原来的业务异常，而不是框架产生的反射包装异常。
                    throw e.getCause();
                }
            }

            // List.of 按顺序建立不可变链：日志在外层、计时在内层。
            // 每次代理调用都 new 一个 MethodInvocation，游标不会跨调用共享；
            // proceed() 最终只会执行一次目标方法。
            return new MethodInvocation(List.of(new LoggingInterceptor(sink), new TimingInterceptor(sink)), target,
                    implementation, args).proceed();
        });
    }
}
