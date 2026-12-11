package edu.course.venue.notice;

import edu.course.venue.api.NoticeSender;
import java.util.ArrayList;
import java.util.List;

/**
 * 职责：场地通知的第二个模拟实现，用于验证 Qualifier 能在同接口候选中选定邮件实现。
 * 对应任务书：4.2、6.1、T06、T14。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class CampusNoticeSender implements NoticeSender {
    private final List<String> sent = new ArrayList<>();

    public CampusNoticeSender() {
    }

    public void send(String recipient, String message) {
        sent.add(recipient + ":" + message);
    }

    public List<String> sent() {
        return List.copyOf(sent);
    }
}
