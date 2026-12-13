package com.hardware.qa.parser;


import com.hardware.qa.model.GpuInfo;
import java.util.*;

public class LspciParser {
    public List<GpuInfo> parse(String raw) {
        List<GpuInfo> out = new ArrayList<>();
        for (String line : raw.split("\n")) {
            if (!line.contains("VGA") && !line.contains("3D controller")) continue;
            // format: 0000:00:02.0 VGA compatible controller: Intel Corporation UHD Graphics
            String[] parts = line.split(": ", 2);
            if (parts.length < 2) continue;
            String desc = parts[1];
            String vendor = desc.split(" ")[0];
            out.add(new GpuInfo(vendor, desc, ""));
        }
        return out;
    }
}