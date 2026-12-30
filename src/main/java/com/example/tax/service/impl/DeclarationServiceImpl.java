package com.example.tax.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.tax.entity.Declaration;
import com.example.tax.mapper.DeclarationMapper;
import com.example.tax.service.DeclarationService;
import org.springframework.stereotype.Service;

@Service
public class DeclarationServiceImpl extends ServiceImpl<DeclarationMapper, Declaration> implements DeclarationService {

    private static final long DEFAULT_PAGE_SIZE = 10L;
    private static final long MAX_PAGE_SIZE = 100L;

    @Override
    public IPage<Declaration> pageDeclarations(long pageNum, long pageSize, LambdaQueryWrapper<Declaration> wrapper) {
        long current = pageNum < 1 ? 1L : pageNum;
        long size = pageSize < 1 ? DEFAULT_PAGE_SIZE : Math.min(pageSize, MAX_PAGE_SIZE);
        return page(new Page<>(current, size), wrapper);
    }
}
