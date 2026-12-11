package edu.course.venue.store;

import java.util.ArrayList;
import java.util.List;

/**
 * 职责：保存“活动编号:场地名称”内存记录并返回只读快照与数量。
 * 对应任务书：6.1、V01、T14。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class VenueStore {
    private final List<String> records = new ArrayList<>();

    public VenueStore() {
    }

    /** V01：追加一条“活动编号:场地名称”；仅在内存中保存。 */
    public void save(String record) {
        records.add(record);
    }

    /** 返回防修改快照，外部调用方无法改动存储内容。 */
    public List<String> records() {
        return List.copyOf(records);
    }

    public int count() {
        return records.size();
    }
}
