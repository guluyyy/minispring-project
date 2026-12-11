package edu.course.venue;

import edu.course.minispring.aop.ListTraceSink;
import edu.course.minispring.aop.TraceSink;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.scope.ScopeType;
import edu.course.venue.api.VenueOperations;
import edu.course.venue.notice.CampusNoticeSender;
import edu.course.venue.notice.EmailNoticeSender;
import edu.course.venue.service.VenueService;
import edu.course.venue.store.VenueStore;

/**
 * 职责：场地应用装配入口；显式注册业务组件并运行 V01 演示，不包含业务规则。
 * 对应任务书：6.1、V01—V02、T14。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class VenueDemo {
    private VenueDemo() {
    }
    /**
     * V01—V02：应用只负责显式登记 Bean 定义。Store、通知器和 Service 的实例
     * 均由容器在首次获取或解析依赖时创建；emailNotice 在构造器解析时被选中。
     */
    public static MiniApplicationContext context(TraceSink sink) {
        MiniApplicationContext ctx = new MiniApplicationContext(sink);
        ctx.register("venueStore", VenueStore.class, ScopeType.SINGLETON);
        ctx.register("emailNotice", EmailNoticeSender.class, ScopeType.SINGLETON);
        ctx.register("campusNotice", CampusNoticeSender.class, ScopeType.SINGLETON);
        ctx.register("venueService", VenueService.class, ScopeType.SINGLETON);
        ctx.start();
        return ctx;
    }

    public static void main(String[] args) {
        try (var ctx = context(new ListTraceSink())) {
            VenueOperations service = ctx.getBean(VenueOperations.class);
            System.out.println(service.reserve("A-801", "教学楼 201", "小林"));
            System.out.println("登记数: " + service.getRegisteredCount());
        }
    }
}
