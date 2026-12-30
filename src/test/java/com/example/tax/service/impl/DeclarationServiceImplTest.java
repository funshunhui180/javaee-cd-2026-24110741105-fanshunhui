package com.example.tax.service.impl;

import com.example.tax.common.DeclarationStatus;
import com.example.tax.entity.AuditRecord;
import com.example.tax.entity.Declaration;
import com.example.tax.mapper.DeclarationMapper;
import com.example.tax.service.AuditRecordService;
import com.example.tax.service.DeclarationAuditResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 申报审核状态机单元测试：合法/非法流转、审核记录写入与事务注解检查。
 */
@ExtendWith(MockitoExtension.class)
class DeclarationServiceImplTest {

    @Mock
    private DeclarationMapper declarationMapper;

    @Mock
    private AuditRecordService auditRecordService;

    private DeclarationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new DeclarationServiceImpl(auditRecordService);
        ReflectionTestUtils.setField(service, "baseMapper", declarationMapper);
    }

    private Declaration declaration(long id, int status) {
        Declaration declaration = new Declaration();
        declaration.setId(id);
        declaration.setStatus(status);
        return declaration;
    }

    @Test
    void pendingCanBeApprovedAndAuditRecordIsSaved() {
        when(declarationMapper.selectById(10L)).thenReturn(declaration(10L, DeclarationStatus.PENDING));
        when(declarationMapper.updateById(any(Declaration.class))).thenReturn(1);
        when(auditRecordService.save(any(AuditRecord.class))).thenReturn(true);

        DeclarationAuditResult result = service.audit(10L, DeclarationStatus.APPROVED, "auditor", "同意");

        assertTrue(result.isSuccess());
        assertEquals("审核通过", result.getMessage());
        ArgumentCaptor<Declaration> declarationCaptor = ArgumentCaptor.forClass(Declaration.class);
        verify(declarationMapper).updateById(declarationCaptor.capture());
        assertEquals(Integer.valueOf(DeclarationStatus.APPROVED), declarationCaptor.getValue().getStatus());

        ArgumentCaptor<AuditRecord> recordCaptor = ArgumentCaptor.forClass(AuditRecord.class);
        verify(auditRecordService).save(recordCaptor.capture());
        AuditRecord record = recordCaptor.getValue();
        assertEquals(Long.valueOf(10L), record.getDeclarationId());
        assertEquals(Integer.valueOf(1), record.getAuditResult());
        assertEquals("auditor", record.getAuditor());
        assertEquals("同意", record.getAuditRemark());
        assertNotNull(record.getAuditTime());
        assertEquals(Integer.valueOf(0), record.getDeleted());
    }

    @Test
    void pendingCanBeRejectedWithDefaultRemark() {
        when(declarationMapper.selectById(11L)).thenReturn(declaration(11L, DeclarationStatus.PENDING));
        when(declarationMapper.updateById(any(Declaration.class))).thenReturn(1);
        when(auditRecordService.save(any(AuditRecord.class))).thenReturn(true);

        DeclarationAuditResult result = service.audit(11L, DeclarationStatus.REJECTED, "auditor", null);

        assertTrue(result.isSuccess());
        assertEquals("已驳回", result.getMessage());
        ArgumentCaptor<AuditRecord> recordCaptor = ArgumentCaptor.forClass(AuditRecord.class);
        verify(auditRecordService).save(recordCaptor.capture());
        assertEquals(Integer.valueOf(2), recordCaptor.getValue().getAuditResult());
        assertEquals("驳回", recordCaptor.getValue().getAuditRemark());
    }

    @Test
    void rejectedCannotBeApprovedAgain() {
        when(declarationMapper.selectById(12L)).thenReturn(declaration(12L, DeclarationStatus.REJECTED));

        DeclarationAuditResult result = service.audit(12L, DeclarationStatus.APPROVED, "auditor", "再次通过");

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("已驳回"));
        assertTrue(result.getMessage().contains("重新提交"));
        verify(declarationMapper, never()).updateById(any(Declaration.class));
        verifyNoInteractions(auditRecordService);
    }

    @Test
    void approvedCannotBeRejectedAgain() {
        when(declarationMapper.selectById(13L)).thenReturn(declaration(13L, DeclarationStatus.APPROVED));

        DeclarationAuditResult result = service.audit(13L, DeclarationStatus.REJECTED, "auditor", "再次驳回");

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("已通过"));
        verify(declarationMapper, never()).updateById(any(Declaration.class));
        verifyNoInteractions(auditRecordService);
    }

    @Test
    void missingDeclarationReturnsClearFailure() {
        when(declarationMapper.selectById(99L)).thenReturn(null);

        DeclarationAuditResult result = service.audit(99L, DeclarationStatus.APPROVED, "auditor", null);

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("不存在"));
        verify(declarationMapper, never()).updateById(any(Declaration.class));
        verifyNoInteractions(auditRecordService);
    }

    @Test
    void auditMethodIsTransactional() throws NoSuchMethodException {
        Method method = DeclarationServiceImpl.class.getMethod(
                "audit", Long.class, int.class, String.class, String.class);
        assertNotNull(method.getAnnotation(Transactional.class));
    }
}
