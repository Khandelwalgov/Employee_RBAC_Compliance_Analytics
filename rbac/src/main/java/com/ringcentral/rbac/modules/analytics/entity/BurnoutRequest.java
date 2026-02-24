package com.ringcentral.rbac.modules.analytics.entity;

public record BurnoutRequest(
        double avg_hrs_7d,
        double avg_hrs_15d,
        double avg_hrs_30d,
        double avg_hrs_6m,
        double weekend_hrs_curr,
        double weekend_hrs_2w,
        double weekend_hrs_5w,
        double weekend_hrs_27w,
        int consecutive_10hr_days
) {}
