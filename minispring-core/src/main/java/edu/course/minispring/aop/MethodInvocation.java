package edu.course.minispring.aop;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

/**
 * 职责：单次代理调用的独立执行上下文，保存方法、参数、目标及链游标。
 * 对应任务书：4.4、T09—T10。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class MethodInvocation {
    private final List<MethodInterceptor> chain;
    private final Object target;
    private final Method method;
    private final Object[] args;
    private int index;

    public MethodInvocation(List<MethodInterceptor> chain, Object target, Method method, Object[] args) {
        this.chain = chain;
        this.target = target;
        this.method = method;
        this.args = args;
    }

    public Method method() {
        return method;
    }

    /**
     * 4.4 / T09—T10：每次调用持有自己的游标，依次运行拦截器；链耗尽后目标只调用一次。
     * 反射包装的 InvocationTargetException 被拆开，使业务异常原样传给调用者。
     */
    public Object proceed() throws Throwable {
        // index++ 是“先取当前索引，再加 1”：第一次选日志，日志内部再调用
        // proceed() 时选计时，计时内部再调用时才到目标。每次代理调用都新建
        // MethodInvocation，因此 index 从 0 开始，不与其他调用串线。
        if (index < chain.size())
            return chain.get(index++).invoke(this);
        try {
            // 反射调用的 target 是原始业务对象，不是代理；否则会再次进入处理器，
            // 造成无限递归。args 是调用者原来的方法参数。
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            // Method.invoke 把目标方法抛出的异常包装起来；getCause() 还原原异常。
            throw e.getCause();
        }
    }
}
