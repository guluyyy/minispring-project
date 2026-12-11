package edu.course.tests;

import edu.course.library.LibraryDemo;
import edu.course.library.event.AuditListener;
import edu.course.library.event.NoticeListener;
import edu.course.library.model.Book;
import edu.course.library.model.BookStatus;
import edu.course.library.model.BorrowRequest;
import edu.course.library.model.ReaderType;
import edu.course.library.notice.LegacySmsClient;
import edu.course.library.notice.NotificationFailedException;
import edu.course.library.notice.SmsNoticeAdapter;
import edu.course.library.store.BorrowRecordStore;
import edu.course.library.workflow.LibraryOperations;
import edu.course.minispring.aop.ListTraceSink;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** L01—L08、T15—T18：验证借期、状态、成功事件、短信适配与容器集成。 */
public class LibraryIntegrationTest {
        @Test
        void t15To18LibraryRulesEventsAndSms() {
                ListTraceSink trace = new ListTraceSink();
                try (var ctx = LibraryDemo.context(false, trace)) {
                        var service = ctx.getBean(LibraryOperations.class);
                        var book = new Book("B1", BookStatus.AVAILABLE);
                        assertEquals(14, service
                                        .borrow(new BorrowRequest("student", ReaderType.STUDENT, book)).days());
                        assertEquals(BookStatus.BORROWED, book.status());
                        assertThrows(IllegalStateException.class, () -> service
                                        .borrow(new BorrowRequest("student", ReaderType.STUDENT, book)));
                        assertThrows(IllegalStateException.class, () -> service.borrow(new BorrowRequest("student",
                                        ReaderType.STUDENT, new Book("M", BookStatus.MAINTENANCE))));
                        assertEquals(1, ctx.getBean(BorrowRecordStore.class).records().size());
                        assertEquals(1, ctx.getBean(NoticeListener.class).count());
                        assertEquals(1, ctx.getBean(AuditListener.class).events().size());
                        service.giveBack(book);
                        assertEquals(BookStatus.AVAILABLE, book.status());
                        assertEquals(30, service
                                        .borrow(new BorrowRequest("teacher", ReaderType.TEACHER, book)).days());
                        assertEquals(2, ctx.getBean(AuditListener.class).events().size());
                        assertEquals(4, trace.events().stream().filter("log-enter"::equals).count());
                }
                try (var ctx = LibraryDemo.context(true, new ListTraceSink())) {
                        ctx.getBean(LibraryOperations.class).borrow(new BorrowRequest("13800138000",
                                        ReaderType.STUDENT, new Book("B2", BookStatus.AVAILABLE)));
                        var sms = ctx.getBean(LegacySmsClient.class);
                        assertEquals(List.of("13800138000:借阅成功:B2:14天"), sms.calls());
                        sms.setSuccess(false);
                        assertThrows(NotificationFailedException.class,
                                        () -> ctx.getBean(SmsNoticeAdapter.class).send("x", "y"));
                }
        }

}
