package com.example.tax.service;

/**
 * 审核操作结果。状态机校验不通过时由 Controller 通过重定向提示返回，
 * 不抛出 500，保持项目现有的 PRG + flash 提示风格。
 */
public final class DeclarationAuditResult {

    private final boolean success;
    private final String message;

    private DeclarationAuditResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public static DeclarationAuditResult success(String message) {
        return new DeclarationAuditResult(true, message);
    }

    public static DeclarationAuditResult failure(String message) {
        return new DeclarationAuditResult(false, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}
