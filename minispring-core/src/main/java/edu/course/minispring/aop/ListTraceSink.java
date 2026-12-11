package edu.course.minispring.aop;

import java.util.ArrayList;
import java.util.List;

/**
 * 职责：内存轨迹记录器；以只读快照提供事件用于断言。
 * 对应任务书：4.4、T09—T10。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class ListTraceSink implements TraceSink {
    private final List<String> events = new ArrayList<>();
    private final List<Long> durationsNanos = new ArrayList<>();

    public void record(String event) {
        events.add(event);
    }

    public List<String> events() {
        return List.copyOf(events);
    }

    /** T09：保留每次增强调用的实际耗时，便于验证计时器确实测量了时间。 */
    public void recordDurationNanos(long nanos) {
        durationsNanos.add(nanos);
    }

    public List<Long> durationsNanos() {
        return List.copyOf(durationsNanos);
    }
}
