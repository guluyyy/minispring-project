package edu.course.library.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 职责：内存顺序命令执行器；每项独立记录结果，失败后继续下一项。
 * 对应任务书：5 进阶选做 A。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class CommandExecutor {
    private final List<LibraryCommand> queue = new ArrayList<>();

    /** 进阶选做 A：保存命令对象而非立即执行业务，保持提交顺序。 */
    public void submit(LibraryCommand command) {
        queue.add(Objects.requireNonNull(command));
    }

    /**
     * 进阶选做 A：逐条执行，运行时失败转换成单条结果并继续下一项。
     * 本队列是内存顺序执行器，不提供撤销、回滚或异步任务语义。
     */
    public List<CommandResult> executeAll() {
        // 增强 for 逐条取命令；try/catch 放在循环内部，因此一条命令失败
        // 只生成本条失败结果，不会中断后面的归还或借阅。
        List<CommandResult> results = new ArrayList<>();
        for (LibraryCommand command : queue)
            try {
                command.execute();
                results.add(new CommandResult(true, "完成"));
            } catch (RuntimeException e) {
                results.add(new CommandResult(false, e.getMessage()));
            }
        queue.clear();
        // List.copyOf 返回不可修改快照，调用方不能篡改本批执行结果。
        return List.copyOf(results);
    }
}
