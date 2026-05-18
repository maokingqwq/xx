package com.bwie.express.mapper;

import com.bwie.common.domain.Notice;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface NoticeMapper {
    List<Notice> noticeList(Notice notice);

}
