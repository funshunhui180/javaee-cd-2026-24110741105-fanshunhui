package com.example.tax.controller;

import com.example.tax.entity.Taxpayer;
import com.example.tax.service.TaxpayerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * 税号前后端统一校验的 Controller 测试：@Valid 生效，非法税号返回表单错误而不是 500。
 */
class TaxpayerControllerTest {

    private TaxpayerService taxpayerService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        taxpayerService = mock(TaxpayerService.class);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new TaxpayerController(taxpayerService))
                .setValidator(validator)
                .build();
    }

    @Test
    void invalidTaxpayerIdentifyNoReturnsFormWithError() throws Exception {
        mockMvc.perform(post("/taxpayer/save")
                        .param("taxpayerIdentifyNo", "12345678901234")
                        .param("companyName", "测试企业")
                        .param("registrationStatus", "正常"))
                .andExpect(status().isOk())
                .andExpect(view().name("taxpayer/edit"))
                .andExpect(model().attribute("error", "纳税人识别号必须为15位数字或18位统一社会信用代码"));

        verifyNoInteractions(taxpayerService);
    }

    @Test
    void invalidTaxpayerIdentifyNoOnUpdateAlsoReturnsFormError() throws Exception {
        mockMvc.perform(post("/taxpayer/save")
                        .param("id", "1")
                        .param("taxpayerIdentifyNo", "12345678901234")
                        .param("companyName", "测试企业")
                        .param("registrationStatus", "正常"))
                .andExpect(status().isOk())
                .andExpect(view().name("taxpayer/edit"))
                .andExpect(model().attribute("error", "纳税人识别号必须为15位数字或18位统一社会信用代码"));

        verifyNoInteractions(taxpayerService);
    }

    @Test
    void validTaxpayerIdentifyNoSavesAndRedirects() throws Exception {
        when(taxpayerService.save(any(Taxpayer.class))).thenReturn(true);

        mockMvc.perform(post("/taxpayer/save")
                        .param("taxpayerIdentifyNo", "123456789012345")
                        .param("companyName", "测试企业")
                        .param("registrationStatus", "正常"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/taxpayer/list"));

        verify(taxpayerService).save(any(Taxpayer.class));
    }
}
