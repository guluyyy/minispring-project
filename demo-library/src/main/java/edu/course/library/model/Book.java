package edu.course.library.model;



/**
 * 职责：普通领域数据对象；持有 BookState 并委托状态对象决定转换，不注册为 Bean。
 * 对应任务书：B02—B05、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class Book {
    private final String id;
    private BookState state;

    public Book(String id, BookStatus status) {
        this.id = id;
        // Java switch 表达式会“返回一个值”，这里把外部枚举映射为真正执行规则的
        // 状态对象；规则不堆在 Book 的一长串 if/switch 中。
        state = switch (status) {
            case AVAILABLE -> new AvailableState();
            case BORROWED -> BorrowedState.INSTANCE;
            case MAINTENANCE -> new MaintenanceState();
        };
    }

    public String id() {
        return id;
    }

    public BookStatus status() {
        return state.status();
    }

    /** 状态模式入口：只有 AVAILABLE 返回下一状态；异常时赋值不发生。对应 B02—B04。 */
    public void borrow() {
        // Java 先计算等号右侧；若当前状态的 borrow() 抛异常，赋值不会发生，
        // 所以失败借阅后 Book 仍保持原状态。
        state = state.borrow();
    }

    /** 只有 BORROWED 能转换回 AVAILABLE；其他状态由各状态对象拒绝。对应 B05。 */
    public void giveBack() {
        // 与借阅同理：只有状态对象成功返回下一状态时才更新 state。
        state = state.giveBack();
    }
}
