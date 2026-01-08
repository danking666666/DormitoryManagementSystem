package com.example.springboot.common;

import java.util.regex.Pattern;

public class PasswordValidator {
    
    /**
     * 验证密码长度是否符合要求（6-20位字符）
     * @param password 待验证的密码
     * @return 符合要求返回true，否则返回false
     */
    public static boolean validatePasswordLength(String password) {
        if (password == null) {
            return false;
        }
        int length = password.length();
        return length >= 6 && length <= 20;
    }
    
    /**
     * 获取密码长度验证错误信息
     * @return 错误信息
     */
    public static String getPasswordLengthErrorMessage() {
        return "密码长度必须在6到20个字符之间";
    }
}