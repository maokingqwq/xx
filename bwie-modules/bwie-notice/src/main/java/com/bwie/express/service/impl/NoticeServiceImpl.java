package com.bwie.express.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.bwie.common.domain.ExcelNo;
import com.bwie.common.domain.Notice;
import com.bwie.common.exceptions.BizException;
import com.bwie.common.utils.RedisLockTool;
import com.bwie.express.mapper.NoticeMapper;
import com.bwie.express.service.NoticeService;
import com.bwie.express.utils.EasyPoiUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
@Service
public class NoticeServiceImpl implements NoticeService {
    @Autowired
    private NoticeMapper mapper;
    @Autowired
    private EasyPoiUtil easyPoiUtil;
    @Autowired
    private HttpServletResponse response;
    @Autowired
    private RedisLockTool redisLockTool;
    @Override
    public List<Notice> noticeList(Notice notice) {
        //分布式锁


        return mapper.noticeList(notice);
    }

    @Override
    public void daoChu(Notice notice) {
        List<Notice> notices = mapper.noticeList(notice);
        List<ExcelNo> excelNos = BeanUtil.copyToList(notices, ExcelNo.class);

        easyPoiUtil.exportExcel(response,excelNos,ExcelNo.class,"dhawuiihda。xlsx");
    }
}
