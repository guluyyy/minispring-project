package edu.course.library.notice;



/**
 * 职责：借阅通知渠道接口；监听器只依赖此接口，邮件和短信适配器可替换。
 * 对应任务书：6.2、L07—L08、T17—T18。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public interface NoticeSender {
    void send(String recipient, String message);
}
