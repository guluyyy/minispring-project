package edu.course.library.policy;

import edu.course.library.model.ReaderType;

/**
 * 职责：借期策略接口；不同身份实现不同天数，不把分支写入借阅主流程。
 * 对应任务书：B01、T15。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public interface BorrowPolicy {
    ReaderType type();

    int days();
}
