package com.example.tax.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.tax.entity.Declaration;

public interface DeclarationService extends IService<Declaration> {

    /**
     * 申报单分页查询：Controller 只传 pageNum/pageSize 与查询条件，Page 对象在 Service 实现内创建。
     */
    IPage<Declaration> pageDeclarations(long pageNum, long pageSize, LambdaQueryWrapper<Declaration> wrapper);

    /**
     * 审核申报单（Service 层状态机校验）：
     * 只有待审核(status=0)可以审核；已通过/已驳回不可再次审核。
     * 状态更新与审核记录写入在同一事务内完成。
     *
     * @param declarationId 申报单 ID
     * @param targetStatus  目标状态（{@code DeclarationStatus.APPROVED} 或 {@code REJECTED}）
     * @param auditor       审核人
     * @param remark        审核意见（为空时使用默认文案）
     * @return 审核结果（成功或明确失败原因）
     */
    DeclarationAuditResult audit(Long declarationId, int targetStatus, String auditor, String remark);
}
