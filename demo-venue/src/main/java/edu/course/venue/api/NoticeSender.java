package edu.course.venue.api;



/**
 * 职责：场地模拟通知接口；服务通过构造器依赖它，具体渠道由 Qualifier 指定。
 * 对应任务书：6.1、T06、T14。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public interface NoticeSender {
    void send(String recipient, String message);
}
