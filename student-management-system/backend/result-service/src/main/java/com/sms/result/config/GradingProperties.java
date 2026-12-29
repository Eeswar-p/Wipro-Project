package com.sms.result.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
@ConfigurationProperties(prefix = "sms.grading")
public class GradingProperties {

    private BigDecimal maxInternal = BigDecimal.valueOf(40.0);
    private BigDecimal maxExternal = BigDecimal.valueOf(60.0);
    private BigDecimal passMinTotal = BigDecimal.valueOf(40.0);
    private BigDecimal passMinExternal = BigDecimal.valueOf(24.0);

    public BigDecimal getMaxInternal() { return maxInternal; }
    public void setMaxInternal(BigDecimal maxInternal) { this.maxInternal = maxInternal; }
    public BigDecimal getMaxExternal() { return maxExternal; }
    public void setMaxExternal(BigDecimal maxExternal) { this.maxExternal = maxExternal; }
    public BigDecimal getPassMinTotal() { return passMinTotal; }
    public void setPassMinTotal(BigDecimal passMinTotal) { this.passMinTotal = passMinTotal; }
    public BigDecimal getPassMinExternal() { return passMinExternal; }
    public void setPassMinExternal(BigDecimal passMinExternal) { this.passMinExternal = passMinExternal; }
}

