package edu.course.library.notice;

import java.util.ArrayList;
import java.util.List;

/**
 * 职责：第三方模拟短信客户端；保留公开 pushText(String,String) 签名并记录调用。
 * 对应任务书：6.2 第三方接口、L07—L08、T17。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class LegacySmsClient {
    private final List<String> calls = new ArrayList<>();
    private boolean success = true;

    public LegacySmsClient() {
    }

    /**
     * L07—L08：保留任务书规定的公开接口签名，记录调用后返回模拟网关结果。
     * setSuccess 只用于测试 false 分支，不进行真实网络请求。
     */
    public boolean pushText(String phone, String text) {
        calls.add(phone + ":" + text);
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<String> calls() {
        return List.copyOf(calls);
    }
}
