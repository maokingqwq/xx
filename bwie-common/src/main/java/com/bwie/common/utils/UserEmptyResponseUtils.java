package com.bwie.common.utils;

import com.alibaba.fastjson.JSONObject;
import com.bwie.common.result.Result;
import lombok.extern.log4j.Log4j2;


import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * @author zhuwq
 * @description: 用户信息为空的响应处理工具类
 */
@Log4j2
public class UserEmptyResponseUtils {

    // 内置固定错误提示信息
    private static final String USER_ID_EMPTY_MSG = "用户不能为空，请检查请求参数";
    // 默认响应编码
    private static final String DEFAULT_CHARSET = "UTF-8";
    // JSON响应头
    private static final String CONTENT_TYPE_JSON = "application/json;charset=" + DEFAULT_CHARSET;

    /**
     * 处理userId为空的响应（默认200状态码，内置固定错误信息）
     * @param request  请求对象
     * @param response 响应对象
     */
    public static void userIdEmptyResponse(HttpServletRequest request, HttpServletResponse response) {
        userIdEmptyResponse(request, response, HttpServletResponse.SC_OK);
    }

    /**
     * 处理userId为空的响应（自定义状态码，内置固定错误信息）
     * @param request    请求对象
     * @param response   响应对象
     * @param statusCode 响应状态码（如400=SC_BAD_REQUEST）
     */
    public static void userIdEmptyResponse(HttpServletRequest request, HttpServletResponse response, int statusCode) {
        try {
            // 设置响应配置
            response.setCharacterEncoding(DEFAULT_CHARSET);
            response.setContentType(CONTENT_TYPE_JSON);
            response.setStatus(statusCode);

            // 构建统一返回结果
            Result<?> result = Result.error(USER_ID_EMPTY_MSG);
            String resultJson = JSONObject.toJSONString(result);

            // 打印日志（对齐原有GatewayUtils的日志格式）
            log.error("[鉴权异常处理]请求路径:[{}]，异常信息：[{}]，响应结果：[{}]",
                    request.getRequestURI(), USER_ID_EMPTY_MSG, resultJson);

            // 写入响应体
            try (PrintWriter writer = response.getWriter()) {
                writer.write(resultJson);
                writer.flush();
            }
        } catch (IOException e) {
            log.error("[userId为空响应处理]响应写入失败，请求路径：[{}]", request.getRequestURI(), e);
        }
    }
}