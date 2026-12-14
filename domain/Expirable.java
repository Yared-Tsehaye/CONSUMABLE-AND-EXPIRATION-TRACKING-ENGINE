package com.expiryengine.domain;
import java.time.LocalDate;
public interface Expirable {
    long daysToExpiry(LocalDate today);
    ExpiryStatus status(LocalDate today, int thresholdDays);
}
