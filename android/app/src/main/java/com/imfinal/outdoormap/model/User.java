package com.imfinal.outdoormap.model;

/**
 * 【共用】使用者。#1 會員模組完成後會補上更多欄位。
 * [SHARED] A user. More fields will be added by member module #1.
 */
public class User {

    public final long id;          // 使用者編號 / User ID
    public final String nickname;  // 暱稱 / Nickname

    public User(long id, String nickname) {
        this.id = id;
        this.nickname = nickname;
    }
}
