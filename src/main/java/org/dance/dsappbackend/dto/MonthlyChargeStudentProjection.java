package org.dance.dsappbackend.dto;

import java.math.BigDecimal;

public interface MonthlyChargeStudentProjection{
    Long getStudentId();
    Long getGroupId();
    Long getSubscriptionPlanId();
    BigDecimal getPrice();

}
