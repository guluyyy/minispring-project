package edu.course.library.notice;



/**
 * 职责：把 NoticeSender.send 转换为 LegacySmsClient.pushText；不修改监听器。
 * 对应任务书：6.2 适配器、L07—L08、T17—T18。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class SmsNoticeAdapter implements NoticeSender {
    private final LegacySmsClient client;

    public SmsNoticeAdapter(LegacySmsClient client) {
        this.client = client;
    }

    /**
     * L07—L08：把统一的 send 调用适配为第三方 pushText；返回 false 时抛出
     * NotificationFailedException，调用方可以识别失败，且无需修改借阅工作流。
     */
    public void send(String recipient, String message) {
        // 适配器把 send(recipient,message) 翻译为第三方 pushText(phone,text)。
        // 第三方用 boolean 表示失败，统一通知接口则用异常表达失败。
        if (!client.pushText(recipient, message))
            throw new NotificationFailedException("短信发送失败: " + recipient);
    }
}
