package com.adpulse.analytics.service;

import com.adpulse.common.exception.BusinessRuleException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

record DateRange(LocalDate from, LocalDate to, OffsetDateTime start, OffsetDateTime endExclusive) {

    static DateRange resolve(LocalDate from, LocalDate to, int maxDays) {
        LocalDate end = to != null ? to : LocalDate.now(ZoneOffset.UTC);
        LocalDate begin = from != null ? from : end.minusDays(6);
        if (begin.isAfter(end)) {
            throw new BusinessRuleException("'from' must be on or before 'to'");
        }
        if (ChronoUnit.DAYS.between(begin, end) + 1 > maxDays) {
            throw new BusinessRuleException("Date range cannot exceed " + maxDays + " days");
        }
        return new DateRange(begin, end,
                begin.atStartOfDay().atOffset(ZoneOffset.UTC),
                end.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC));
    }
}
