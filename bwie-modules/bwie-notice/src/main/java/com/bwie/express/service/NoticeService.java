package com.bwie.express.service;

import com.bwie.common.domain.Notice;

import java.util.List;

public interface NoticeService {

    List<Notice> noticeList(Notice notice);
    //导出
    void daoChu(Notice notice);
}
