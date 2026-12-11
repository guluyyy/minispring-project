package edu.course.venue.api;



/**
 * 职责：对调用方暴露登记和数量查询；代理与依赖注入均面向此业务接口。
 * 对应任务书：6.1、V01—V02、T14。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public interface VenueOperations {
    String reserve(String activityId, String room, String leader);

    int getRegisteredCount();
}
