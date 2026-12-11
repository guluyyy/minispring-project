package edu.course.tests;

import edu.course.minispring.aop.ListTraceSink;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.metrics.BeanAccessStats;
import edu.course.minispring.scope.ScopeType;
import java.util.List;
import org.junit.jupiter.api.Test;
import static edu.course.tests.TestBeans.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 框架层 T01—T13：分别断言注册、查找、作用域、依赖、生命周期、代理和统计。
 * 测试使用最小 Bean 与事件记录器，避免依赖两个业务示例的正确性。
 */
public class CoreContainerTest {
    @Test
    void t01To04DefinitionsScopesAndDependencies() {
        Leaf.made = Leaf.init = Leaf.destroy = 0;
        try (var ctx = new MiniApplicationContext()) {
            ctx.register("leaf", Leaf.class, ScopeType.SINGLETON);
            ctx.register("parent", Parent.class, ScopeType.SINGLETON);
            assertEquals(0, Leaf.made);
            ctx.start();
            assertSame(ctx.getBean("leaf"), ctx.getBean(Leaf.class));
            assertSame(ctx.getBean(Parent.class).leaf, ctx.getBean(Leaf.class));
            assertEquals(1, Leaf.made);
            assertEquals(1, Leaf.init);
        }
        assertEquals(1, Leaf.destroy);
        Leaf.made = Leaf.init = Leaf.destroy = 0;
        try (var ctx = new MiniApplicationContext()) {
            ctx.register("leaf", Leaf.class, ScopeType.PROTOTYPE);
            ctx.start();
            assertNotSame(ctx.getBean(Leaf.class), ctx.getBean(Leaf.class));
            assertEquals(2, Leaf.init);
        }
        assertEquals(0, Leaf.destroy);
    }

    @Test
    void t05To07QualifierAndCycles() {
        try (var ctx = new MiniApplicationContext()) {
            ctx.register("one", One.class, ScopeType.SINGLETON);
            ctx.register("two", Two.class, ScopeType.SINGLETON);
            ctx.register("ambiguous", Ambiguous.class, ScopeType.SINGLETON);
            ctx.register("qualified", Qualified.class, ScopeType.SINGLETON);
            ctx.register("bad", BadQualified.class, ScopeType.SINGLETON);
            ctx.register("leaf", Leaf.class, ScopeType.SINGLETON);
            ctx.register("wrong", WrongQualified.class, ScopeType.SINGLETON);
            ctx.start();
            assertThrows(IllegalArgumentException.class, () -> ctx.getBean(Ambiguous.class));
            assertSame(ctx.getBean(Two.class), ctx.getBean(Qualified.class).marker);
            assertThrows(IllegalArgumentException.class, () -> ctx.getBean(BadQualified.class));
            assertThrows(IllegalStateException.class, () -> ctx.getBean(WrongQualified.class));
        }
        try (var ctx = new MiniApplicationContext()) {
            ctx.register("a", CycleA.class, ScopeType.SINGLETON);
            ctx.register("b", CycleB.class, ScopeType.SINGLETON);
            ctx.start();
            assertTrue(assertThrows(IllegalStateException.class, () -> ctx.getBean("a")).getMessage()
                    .contains("a -> b -> a"));
            assertTrue(assertThrows(IllegalStateException.class, () -> ctx.getBean("a")).getMessage()
                    .contains("a -> b -> a"));
        }
    }

    @Test
    void t08LifecycleAndExceptions() {
        DestroyA.order.clear();
        MiniApplicationContext ctx = new MiniApplicationContext();
        ctx.register("a", DestroyA.class, ScopeType.SINGLETON);
        ctx.register("b", DestroyB.class, ScopeType.SINGLETON);
        ctx.start();
        ctx.getBean(DestroyB.class);
        ctx.close();
        ctx.close();
        assertEquals(List.of("B", "A"), DestroyA.order);
        assertThrows(IllegalStateException.class, () -> ctx.getBean("a"));
        MiniApplicationContext bad = new MiniApplicationContext();
        bad.register("x", Multi.class, ScopeType.SINGLETON);
        bad.start();
        assertThrows(IllegalStateException.class, () -> bad.getBean("x"));
        bad.close();
    }

    @Test
    void t09To13ProxyAndMetrics() {
        ListTraceSink normalTrace = new ListTraceSink();
        NormalAction.sink = normalTrace;
        try (var normal = new MiniApplicationContext(normalTrace)) {
            normal.register("normal", NormalAction.class, ScopeType.SINGLETON);
            normal.start();
            normal.getBean(Action.class).run();
            assertEquals(List.of("log-enter", "timer-start", "target", "timer-end", "log-exit"), normalTrace.events());
            assertEquals(1, normalTrace.durationsNanos().size());
            assertTrue(normalTrace.durationsNanos().get(0) >= 0);
        }
        ListTraceSink trace = new ListTraceSink();
        try (var ctx = new MiniApplicationContext(trace)) {
            ctx.register("action", Failing.class, ScopeType.SINGLETON);
            ctx.register("caller", Calling.class, ScopeType.SINGLETON);
            ctx.start();
            Calling caller = ctx.getBean(Calling.class);
            assertSame(Failing.ERROR, assertThrows(IllegalArgumentException.class, caller::call));
            assertEquals(List.of("log-enter", "timer-start", "timer-end", "log-exit"), trace.events());
            assertThrows(IllegalStateException.class, () -> ctx.getBean(Failing.class));
            assertSame(ctx.getBean(Action.class), ctx.getBean(Action.class));
            assertThrows(IllegalArgumentException.class, () -> ctx.getBean("absent"));
            assertEquals(new BeanAccessStats(5, 3, 2), ctx.getBeanAccessStats());
        }
        try (var ctx = new MiniApplicationContext()) {
            assertThrows(IllegalArgumentException.class, () -> {
                ctx.register("one", One.class, ScopeType.SINGLETON);
                ctx.register("one", One.class, ScopeType.SINGLETON);
            });
            ctx.register("bad", NoInterface.class, ScopeType.SINGLETON);
            ctx.start();
            assertThrows(IllegalStateException.class, () -> ctx.getBean("bad"));
        }
    }

}
