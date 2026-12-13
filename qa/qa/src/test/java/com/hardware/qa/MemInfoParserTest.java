package com.hardware.qa;

import com.hardware.qa.model.MemoryInfo;
import com.hardware.qa.parser.MemInfoParser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MemInfoParserTest {
    @Test void parsesProcMeminfo() {
        String raw = "MemTotal:       16384000 kB\nMemFree:         8192000 kB\nMemAvailable:   12000000 kB\n";
        MemoryInfo m = new MemInfoParser().parseProcMeminfo(raw);
        assertEquals(16000, m.totalMb());
        assertEquals(8000, m.freeMb());
    }

    @Test void parsesDmidecodeSlots() {
        String raw = """
            Memory Device
                Size: 16 GB
                Size: No Module Installed
                Maximum Capacity: 64 GB
            """;
        MemoryInfo m = new MemInfoParser().parseDmidecode(raw);
        assertEquals(2, m.slotsTotal());
        assertEquals(1, m.slotsUsed());
        assertEquals(64*1024, m.maxCapacityMb());
    }
}