package edu.course.tests;

import edu.course.library.LibraryDemo;
import edu.course.library.command.BorrowCommand;
import edu.course.library.command.CommandExecutor;
import edu.course.library.command.CommandResult;
import edu.course.library.command.ReturnCommand;
import edu.course.library.model.Book;
import edu.course.library.model.BookStatus;
import edu.course.library.model.BorrowRequest;
import edu.course.library.model.ReaderType;
import edu.course.library.workflow.LibraryOperations;
import edu.course.minispring.aop.ListTraceSink;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.scope.ScopeType;
import java.util.List;
import org.junit.jupiter.api.Test;
import static edu.course.tests.TestBeans.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** 进阶选做 A、B：验证命令失败继续执行，以及扫描后复用 DI、初始化和代理流程。 */
public class OptionalFeaturesTest {
    @Test
    void optionalScanAndCommands() {
        ScanThing.initialized = 0;
        ScannedAction.calls = 0;
        ListTraceSink scanTrace = new ListTraceSink();
        try (var ctx = new MiniApplicationContext(scanTrace)) {
            ctx.register("leaf", Leaf.class, ScopeType.SINGLETON);
            ctx.scan("edu.course.tests");
            ctx.start();
            assertSame(ctx.getBean(ScanThing.class), ctx.getBean("scanThing"));
            assertEquals(1, ScanThing.initialized);
            ctx.getBean(Action.class).run();
            assertEquals(1, ScannedAction.calls);
            assertEquals(List.of("log-enter", "timer-start", "timer-end", "log-exit"), scanTrace.events());
        }
        try (var ctx = LibraryDemo.context(false, new ListTraceSink())) {
            var service = ctx.getBean(LibraryOperations.class);
            var book = new Book("C1", BookStatus.AVAILABLE);
            var executor = new CommandExecutor();
            executor.submit(new BorrowCommand(service,
                    new BorrowRequest("u", ReaderType.STUDENT, book)));
            executor.submit(new BorrowCommand(service,
                    new BorrowRequest("u", ReaderType.STUDENT, book)));
            executor.submit(new ReturnCommand(service, book));
            assertEquals(List.of(true, false, true),
                    executor.executeAll().stream().map(CommandResult::success).toList());
            assertEquals(BookStatus.AVAILABLE, book.status());
        }
    }
}
