package edu.course.library.notice;

import java.util.ArrayList;
import java.util.List;

/**
 * 职责：借阅成功的模拟邮件渠道；供监听器使用，不访问真实网络。
 * 对应任务书：B06、T16。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class EmailNoticeSender implements NoticeSender {
    private final List<String> sent = new ArrayList<>();

    public EmailNoticeSender() {
    }

    public void send(String recipient, String message) {
        sent.add(recipient + ":" + message);
    }

    public List<String> sent() {
        return List.copyOf(sent);
    }
}
