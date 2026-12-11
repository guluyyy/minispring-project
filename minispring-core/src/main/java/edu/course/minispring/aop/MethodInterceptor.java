package edu.course.minispring.aop;



/**
 * 职责：责任链节点接口；通过 MethodInvocation.proceed 推进到下一节点或目标。
 * 对应任务书：4.4、T09—T10。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public interface MethodInterceptor {
    Object invoke(MethodInvocation invocation) throws Throwable;
}
