package com.hardware.qa.parser;


import com.hardware.qa.model.MemoryInfo;
import java.util.regex.*;

public class MemInfoParser {
    public MemoryInfo parseProcMeminfo(String raw) {
        long totalKb = grab(raw, "MemTotal");
        long freeKb = grab(raw, "MemFree");
        long availKb = grab(raw, "MemAvailable");
        return new MemoryInfo(totalKb/1024, freeKb/1024, availKb/1024,
                -1, -1, -1, "proc"); // slots come from dmidecode
    }

    /** Parse dmidecode -t 17 output: counts slots + max capacity */
    public MemoryInfo parseDmidecode(String raw) {
        int used = 0;
        long maxMb = -1;
        long totalMb = 0;
        // count "Size: 16384 MB" lines that aren't "No Module Installed"
        Matcher m = Pattern.compile("Size:\\s+(\\d+)\\s+MB").matcher(raw);
        while (m.find()) { used++; totalMb += Long.parseLong(m.group(1)); }
        // Look for "Maximum Capacity: 64 GB" (may not be present on all boards)
        Matcher max = Pattern.compile("Maximum Capacity:\\s+(\\d+)\\s+(GB|MB|TB)").matcher(raw);
        if (max.find()) {
            long v = Long.parseLong(max.group(1));
            maxMb = switch (max.group(2)) { case "GB" -> v*1024; case "TB" -> v*1024*1024; default -> v; };
        }
        // count total slots = "Size:" lines including "No Module"
        Matcher slots = Pattern.compile("Size:\\s+(No Module Installed|\\d+\\s+MB)").matcher(raw);
        int totalSlots = 0;
        while (slots.find()) totalSlots++;
        return new MemoryInfo(totalMb, -1, -1, totalSlots, used, maxMb, "dmidecode");
    }

    private long grab(String raw, String key) {
        Matcher m = Pattern.compile(key + ":\\s+(\\d+)").matcher(raw);
        return m.find() ? Long.parseLong(m.group(1)) : 0;
    }
}