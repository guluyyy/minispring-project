package edu.course.venue.service;

import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.annotation.Qualifier;
import edu.course.venue.api.NoticeSender;
import edu.course.venue.api.VenueOperations;
import edu.course.venue.store.VenueStore;

/**
 * 职责：按保存、生成回执、模拟通知、返回的固定顺序执行登记；reserve 接受 AOP 增强。
 * 对应任务书：6.1、V01—V02、T14。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class VenueService implements VenueOperations {
    private final VenueStore store;
    private final NoticeSender notice;

    public VenueService(VenueStore store, @Qualifier("emailNotice") NoticeSender notice) {
        this.store = store;
        this.notice = notice;
    }

    /**
     * V01：保存“活动编号:场地”，生成同内容回执并发送给负责人，最后返回回执。
     * {@code @Monitored} 使接口代理对本方法应用日志与计时；getRegisteredCount 不增强。
     * 对应 T14，并通过 @Qualifier("emailNotice") 验证多通知实现的依赖选择。
     */
    @Monitored
    public String reserve(String activityId, String room, String leader) {
        store.save(activityId + ":" + room);
        String receipt = "场地已登记:" + activityId + ":" + room;
        notice.send(leader, receipt);
        return receipt;
    }

    public int getRegisteredCount() {
        return store.count();
    }
}
