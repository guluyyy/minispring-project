package edu.course.library.event;

import edu.course.library.model.BorrowRecord;
import edu.course.library.notice.NoticeSender;
import edu.course.minispring.annotation.Qualifier;

/**
 * 职责：成功事件通知监听器；只依赖 NoticeSender，渠道切换无需改监听逻辑。
 * 对应任务书：B06、L07、T16—T18。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class NoticeListener implements BorrowListener {
    private final NoticeSender sender;
    private int count;

    public NoticeListener(@Qualifier("noticeSender") NoticeSender sender) {
        this.sender = sender;
    }

    /**
     * B06 / T16：仅处理成功事件，按借阅记录生成统一消息。
     * sender 可由邮件实现或短信适配器替换；发送失败向调用方传播，不在此补偿借阅。
     */
    public void onBorrow(BorrowSucceededEvent event) {
        count++;
        BorrowRecord r = event.record();
        sender.send(r.reader(), "借阅成功:" + r.bookId() + ":" + r.days() + "天");
    }

    public int count() {
        return count;
    }
}
