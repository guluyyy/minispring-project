package edu.course.minispring.metrics;



/**
 * 职责：不可变统计快照，保持 totalRequests = successfulRequests + failedRequests。
 * 对应任务书：4.5、T12—T13。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public record BeanAccessStats(long totalRequests, long successfulRequests, long failedRequests) {
}
