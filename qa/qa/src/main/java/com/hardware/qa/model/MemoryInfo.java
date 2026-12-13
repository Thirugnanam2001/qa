package com.hardware.qa.model;

public record MemoryInfo(
        long totalMb,
        long freeMb,
        long availableMb,
        int slotsTotal,
        int slotsUsed,
        long maxCapacityMb,   // -1 if unknown
        String source          // "proc", "dmidecode", "unknown"
) {}