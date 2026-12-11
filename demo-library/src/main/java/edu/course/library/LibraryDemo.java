package edu.course.library;

import edu.course.library.event.AuditListener;
import edu.course.library.event.BorrowEventPublisher;
import edu.course.library.event.NoticeListener;
import edu.course.library.model.Book;
import edu.course.library.model.BookStatus;
import edu.course.library.model.BorrowRequest;
import edu.course.library.model.ReaderType;
import edu.course.library.notice.EmailNoticeSender;
import edu.course.library.notice.LegacySmsClient;
import edu.course.library.notice.SmsNoticeAdapter;
import edu.course.library.policy.BorrowPolicyRouter;
import edu.course.library.policy.StudentPolicy;
import edu.course.library.policy.TeacherPolicy;
import edu.course.library.store.BorrowRecordStore;
import edu.course.library.workflow.LibraryOperations;
import edu.course.library.workflow.LibraryService;
import edu.course.library.workflow.StandardBorrowWorkflow;
import edu.course.minispring.aop.ListTraceSink;
import edu.course.minispring.aop.TraceSink;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.scope.ScopeType;

/**
 * 职责：图书应用装配入口；通过同名 NoticeSender 定义选择邮件或短信，不改变借阅流程。
 * 对应任务书：6.2、L07—L08、T18。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class LibraryDemo {
    private LibraryDemo() {
    }

    /**
     * L07—L08 / T18：两种配置只改变 noticeSender 对应的实现类。
     * NoticeListener 通过 Qualifier 注入同名 Bean，工作流和监听主体逻辑不变。
     * 成功事件监听器在 start 后显式加入发布器，不要求容器集合注入。
     */
    public static MiniApplicationContext context(boolean sms, TraceSink sink) {
        MiniApplicationContext ctx = new MiniApplicationContext(sink);
        ctx.register("studentPolicy", StudentPolicy.class, ScopeType.SINGLETON);
        ctx.register("teacherPolicy", TeacherPolicy.class, ScopeType.SINGLETON);
        ctx.register("policyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
        ctx.register("recordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
        ctx.register("publisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
        if (sms) {
            ctx.register("smsClient", LegacySmsClient.class, ScopeType.SINGLETON);
            ctx.register("noticeSender", SmsNoticeAdapter.class, ScopeType.SINGLETON);
        } else
            ctx.register("noticeSender", EmailNoticeSender.class, ScopeType.SINGLETON);
        ctx.register("noticeListener", NoticeListener.class, ScopeType.SINGLETON);
        ctx.register("auditListener", AuditListener.class, ScopeType.SINGLETON);
        ctx.register("workflow", StandardBorrowWorkflow.class, ScopeType.SINGLETON);
        ctx.register("libraryService", LibraryService.class, ScopeType.SINGLETON);
        ctx.start();
        ctx.getBean(BorrowEventPublisher.class).addListener(ctx.getBean(NoticeListener.class));
        ctx.getBean(BorrowEventPublisher.class).addListener(ctx.getBean(AuditListener.class));
        return ctx;
    }

    public static void main(String[] args) {
        try (var ctx = context(false, new ListTraceSink())) {
            LibraryOperations service = ctx.getBean(LibraryOperations.class);
            System.out.println(service
                    .borrow(new BorrowRequest("小林", ReaderType.STUDENT, new Book("B-01", BookStatus.AVAILABLE))));
        }
    }
}
