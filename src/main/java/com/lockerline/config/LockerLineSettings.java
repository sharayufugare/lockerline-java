package com.lockerline.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Operational settings for a LockerLine tower, bound from {@code application.yml}.
 *
 * @param freeWindowHours hours a collected parcel stays free before it is considered overdue
 * @param seedDir         folder containing the tower's seed files
 * @param codeHashKey     the key of the keyed hash pickup codes are stored as; never kept in the database
 */
@ConfigurationProperties(prefix = "lockerline")
public record LockerLineSettings(
        @DefaultValue("48") int freeWindowHours,
        @DefaultValue("seed") String seedDir,
        @DefaultValue("dev-only-change-me") String codeHashKey) {
}