package edu.course.tests;

import edu.course.minispring.aop.ListTraceSink;
import edu.course.venue.VenueDemo;
import edu.course.venue.api.VenueOperations;
import edu.course.venue.store.VenueStore;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** V01—V02、T14：使用真实容器装配场地服务，断言回执、记录、通知与代理轨迹。 */
public class VenueIntegrationTest {
    @Test
    void t14VenueIntegration() {
        ListTraceSink trace = new ListTraceSink();
        try (var ctx = VenueDemo.context(trace)) {
            var service = ctx.getBean(VenueOperations.class);
            assertSame(service, ctx.getBean(VenueOperations.class));
            assertEquals("场地已登记:A-801:教学楼 201", service.reserve("A-801", "教学楼 201", "小林"));
            assertEquals(1, service.getRegisteredCount());
            assertEquals(List.of("A-801:教学楼 201"), ctx.getBean(VenueStore.class).records());
            assertEquals(List.of("小林:场地已登记:A-801:教学楼 201"), ctx.getBean(edu.course.venue.notice.EmailNoticeSender.class).sent());
            assertEquals(List.of("log-enter", "timer-start", "timer-end", "log-exit"), trace.events());
        }
    }

}
