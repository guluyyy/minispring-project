package edu.course.venue.notice;

import edu.course.venue.api.NoticeSender;
import java.util.ArrayList;
import java.util.List;

/**
 * 职责：场地登记的模拟邮件通知，记录接收者与完整回执。
 * 对应任务书：6.1、V01、T14。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class EmailNoticeSender implements NoticeSender {
    private final List<String> sent = new ArrayList<>();

    public EmailNoticeSender() {
    }

    /** V01：只记录收件人和完整回执，模拟邮件发送，不访问网络。 */
    public void send(String recipient, String message) {
        sent.add(recipient + ":" + message);
    }

    public List<String> sent() {
        return List.copyOf(sent);
    }
}
