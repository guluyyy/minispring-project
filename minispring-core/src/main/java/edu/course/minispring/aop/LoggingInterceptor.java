package edu.course.minispring.aop;



/**
 * 职责：日志外层拦截器；进入和退出均记录，异常时 finally 仍记录退出。
 * 对应任务书：4.4、T09—T10。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class LoggingInterceptor implements MethodInterceptor {
    private final TraceSink sink;

    public LoggingInterceptor(TraceSink sink) {
        this.sink = sink;
    }

    /** 4.4 / T09—T10：外层记录 enter，finally 记录 exit，业务抛异常也保证退出轨迹。 */
    public Object invoke(MethodInvocation call) throws Throwable {
        sink.record("log-enter");
        try {
            return call.proceed();
        } finally {
            sink.record("log-exit");
        }
    }
}
