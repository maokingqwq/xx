//package com.bwie.common.utils;
//
//
//import com.bwie.common.domain.User;
//
//public class UserBaseContext {
//
//    private static final ThreadLocal<User> userThreadLocal = new ThreadLocal<>();
//
//    /**
//     * 将用户的信息存入 ThreadLocal
//     * @param userBase
//     */
//    public static void set(User userBase) {
//        userThreadLocal.set(userBase);
//    }
//
//    /**
//     * 取出登录人的信息
//     * @return
//     */
//    public static User get() {
//        return userThreadLocal.get();
//    }
//
//    /**
//     * 清空用户的信息
//     */
//    public static void clear() {
//        userThreadLocal.remove();
//    }
//
//}
