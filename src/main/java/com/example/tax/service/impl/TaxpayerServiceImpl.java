package com.example.tax.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.tax.entity.Taxpayer;
import com.example.tax.mapper.TaxpayerMapper;
import com.example.tax.service.TaxpayerService;
import org.springframework.stereotype.Service;

@Service
public class TaxpayerServiceImpl extends ServiceImpl<TaxpayerMapper, Taxpayer> implements TaxpayerService {

    private static final long DEFAULT_PAGE_SIZE = 10L;
    private static final long MAX_PAGE_SIZE = 100L;

    @Override
    public IPage<Taxpayer> pageTaxpayers(long pageNum, long pageSize, LambdaQueryWrapper<Taxpayer> wrapper) {
        long current = pageNum < 1 ? 1L : pageNum;
        long size = pageSize < 1 ? DEFAULT_PAGE_SIZE : Math.min(pageSize, MAX_PAGE_SIZE);
        return page(new Page<>(current, size), wrapper);
    }
}
