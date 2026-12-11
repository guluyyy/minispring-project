package edu.course.library.store;

import edu.course.library.model.BorrowRecord;
import java.util.ArrayList;
import java.util.List;

/**
 * 职责：只保存成功借阅的内存记录；拒绝操作不调用 add。
 * 对应任务书：B03—B04、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class BorrowRecordStore {
    private final List<BorrowRecord> records = new ArrayList<>();

    public BorrowRecordStore() {
    }

    /** B03—B04：仅由成功借阅流程调用；被拒绝的请求不生成记录。 */
    public void add(BorrowRecord record) {
        records.add(record);
    }

    public List<BorrowRecord> records() {
        return List.copyOf(records);
    }
}
