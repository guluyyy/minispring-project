package edu.course.minispring.aop;



/**
 * 职责：计时内层拦截器；目标异常时仍在 finally 记录结束。
 * 对应任务书：4.4、T09—T10。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class TimingInterceptor implements MethodInterceptor {
    private final TraceSink sink;

    public TimingInterceptor(TraceSink sink) {
        this.sink = sink;
    }

    /** 4.4 / T09—T10：在目标调用前后取单调时钟，异常时仍结束计时并记录轨迹。 */
    public Object invoke(MethodInvocation call) throws Throwable {
        sink.record("timer-start");
        long started = System.nanoTime();
        try {
            return call.proceed();
        } finally {
            long elapsed = System.nanoTime() - started;
            // 保留数值供测试与诊断使用；顺序轨迹仍采用固定 timer-end 标签。
            sink.recordDurationNanos(elapsed);
            sink.record("timer-end");
        }
    }
}
