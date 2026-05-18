package com.bwie.common.domain;

import lombok.Data;

@Data
public class Notice {
    private Integer id;
    private String noticeName;
    private String code;
    private Integer typeId;
    private String status;
    private String type;

}
