package edu.course.library.notice;



/**
 * 职责：将第三方短信返回 false 映射为可识别的通知失败。
 * 对应任务书：L08、T17。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class NotificationFailedException extends RuntimeException {
    public NotificationFailedException(String message) {
        super(message);
    }
}
