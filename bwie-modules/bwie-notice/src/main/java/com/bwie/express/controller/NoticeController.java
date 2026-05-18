package com.bwie.express.controller;

import com.bwie.common.domain.Notice;
import com.bwie.common.result.Result;
import com.bwie.express.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class NoticeController {
    @Autowired
    private NoticeService service;

    @PostMapping("noticeList")
    public Result<List<Notice>> noList(@RequestBody Notice notice){
        List<Notice> notices = service.noticeList(notice);
        return Result.success(notices);
    }

}
