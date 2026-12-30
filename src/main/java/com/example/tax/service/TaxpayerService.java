package com.example.tax.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.tax.entity.Taxpayer;

public interface TaxpayerService extends IService<Taxpayer> {

    /**
     * 纳税人分页查询：Controller 只传 pageNum/pageSize 与查询条件，Page 对象在 Service 实现内创建。
     */
    IPage<Taxpayer> pageTaxpayers(long pageNum, long pageSize, LambdaQueryWrapper<Taxpayer> wrapper);
}
