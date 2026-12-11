package edu.course.tests;

import edu.course.minispring.annotation.Component;
import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.annotation.Qualifier;
import edu.course.minispring.aop.TraceSink;
import java.util.ArrayList;
import java.util.List;

/** T01—T18：用断言验证行为与轨迹，测试编号对应任务书。 */
/**
 * 框架测试专用最小 Bean：用构造、初始化和销毁计数验证 T01—T13，
 * 并提供歧义、Qualifier、循环依赖、代理异常和组件扫描故障场景。
 */
public final class TestBeans {
    private TestBeans() {}
    public interface Action {
        void run();
    }

    public static final class Leaf {
        static int made, init, destroy;

        public Leaf() {
            made++;
        }

        @Init
        public void init() {
            init++;
        }

        @Destroy
        public void destroy() {
            destroy++;
        }
    }

    public static final class Parent {
        final Leaf leaf;

        public Parent(Leaf leaf) {
            this.leaf = leaf;
        }
    }

    public static final class CycleA {
        public CycleA(CycleB b) {
        }
    }

    public static final class CycleB {
        public CycleB(CycleA a) {
        }
    }

    public static final class Multi {
        public Multi() {
        }

        public Multi(Leaf leaf) {
        }
    }

    public static final class NoInterface {
        public NoInterface() {
        }

        @Monitored
        public void call() {
        }
    }

    public static final class Failing implements Action {
        static final RuntimeException ERROR = new IllegalArgumentException("business");

        public Failing() {
        }

        @Monitored
        public void run() {
            throw ERROR;
        }
    }

    public static final class NormalAction implements Action {
        static TraceSink sink;

        public NormalAction() {
        }

        @Monitored
        public void run() {
            sink.record("target");
        }
    }

    public static final class Calling {
        final Action action;

        public Calling(Action action) {
            this.action = action;
        }

        public void call() {
            action.run();
        }
    }

    public interface Marker {
    }

    public static final class One implements Marker {
        public One() {
        }
    }

    public static final class Two implements Marker {
        public Two() {
        }
    }

    public static final class Ambiguous {
        public Ambiguous(Marker marker) {
        }
    }

    public static final class Qualified {
        final Marker marker;

        public Qualified(@Qualifier("two") Marker marker) {
            this.marker = marker;
        }
    }

    public static final class BadQualified {
        public BadQualified(@Qualifier("missing") Marker marker) {
        }
    }

    public static final class WrongQualified {
        public WrongQualified(@Qualifier("leaf") Marker marker) {
        }
    }

    public static final class DestroyA {
        static final List<String> order = new ArrayList<>();

        public DestroyA() {
        }

        @Init
        public void init() {
        }

        @Destroy
        public void end() {
            order.add("A");
        }
    }

    public static final class DestroyB {
        public DestroyB(DestroyA a) {
        }

        @Init
        public void init() {
        }

        @Destroy
        public void end() {
            DestroyA.order.add("B");
        }
    }

    @Component
    public static final class ScanThing {
        static int initialized;

        public ScanThing(Leaf leaf) {
        }

        @Init
        public void init() {
            initialized++;
        }
    }

    @Component
    public static final class ScannedAction implements Action {
        static int calls;

        public ScannedAction() {
        }

        @Monitored
        public void run() {
            calls++;
        }
    }

}
