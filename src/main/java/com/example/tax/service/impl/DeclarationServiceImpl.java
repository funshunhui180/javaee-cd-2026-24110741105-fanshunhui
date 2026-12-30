package com.example.tax.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.tax.common.DeclarationStatus;
import com.example.tax.entity.AuditRecord;
import com.example.tax.entity.Declaration;
import com.example.tax.mapper.DeclarationMapper;
import com.example.tax.service.AuditRecordService;
import com.example.tax.service.DeclarationAuditResult;
import com.example.tax.service.DeclarationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class DeclarationServiceImpl extends ServiceImpl<DeclarationMapper, Declaration> implements DeclarationService {

    private static final long DEFAULT_PAGE_SIZE = 10L;
    private static final long MAX_PAGE_SIZE = 100L;

    private final AuditRecordService auditRecordService;

    public DeclarationServiceImpl(AuditRecordService auditRecordService) {
        this.auditRecordService = auditRecordService;
    }

    @Override
    public IPage<Declaration> pageDeclarations(long pageNum, long pageSize, LambdaQueryWrapper<Declaration> wrapper) {
        long current = Math.max(pageNum, 1L);
        long size = pageSize < 1 ? DEFAULT_PAGE_SIZE : Math.min(pageSize, MAX_PAGE_SIZE);
        return page(new Page<>(current, size), wrapper);
    }

    /**
     * 审核申报单：状态机校验 + 状态更新 + 审核记录写入在同一事务内。
     * <p>状态机：只有 status=0 待审核可审核；status=1 已通过、status=2 已驳回为终态，
     * 不能直接再次审核。被驳回后由纳税人重新填写并提交申报单（/declaration/save）生成
     * 新的待审核记录后再审核。</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeclarationAuditResult audit(Long declarationId, int targetStatus, String auditor, String remark) {
        if (declarationId == null) {
            return DeclarationAuditResult.failure("审核失败：申报单ID不能为空");
        }
        if (targetStatus != DeclarationStatus.APPROVED && targetStatus != DeclarationStatus.REJECTED) {
            return DeclarationAuditResult.failure("审核失败：目标状态不合法");
        }

        Declaration declaration = getById(declarationId);
        if (declaration == null) {
            return DeclarationAuditResult.failure("审核失败：申报单不存在或已删除");
        }
        if (!DeclarationStatus.isPending(declaration.getStatus())) {
            return DeclarationAuditResult.failure("审核失败：申报单当前状态为「"
                    + DeclarationStatus.label(declaration.getStatus())
                    + "」，只有待审核的申报单可以审核；被驳回的申报单需重新提交后再审核");
        }

        Declaration update = new Declaration();
        update.setId(declarationId);
        update.setStatus(targetStatus);
        if (!updateById(update)) {
            return DeclarationAuditResult.failure("审核失败：申报单状态更新失败");
        }

        LocalDateTime now = LocalDateTime.now();
        AuditRecord record = new AuditRecord();
        record.setDeclarationId(declarationId);
        record.setAuditResult(targetStatus == DeclarationStatus.APPROVED ? 1 : 2);
        record.setAuditor(auditor);
        record.setAuditRemark(StringUtils.hasText(remark) ? remark.trim()
                : (targetStatus == DeclarationStatus.APPROVED ? "同意" : "驳回"));
        record.setAuditTime(now);
        record.setCreateTime(now);
        record.setUpdateTime(now);
        record.setDeleted(0);
        if (!auditRecordService.save(record)) {
            // 状态更新后审核记录未写入：抛出异常触发 @Transactional 回滚
            throw new IllegalStateException("审核记录保存失败，申报状态已回滚");
        }
        return DeclarationAuditResult.success(
                targetStatus == DeclarationStatus.APPROVED ? "审核通过" : "已驳回");
    }
}
