package com.hardware.qa.parser;

import com.hardware.qa.model.CpuInfo;
import java.util.regex.*;

public class LscpuParser {
    public CpuInfo parse(String raw) {
        String model = field(raw, "Model name");
        String arch  = field(raw, "Architecture");
        int cores   = parseInt(field(raw, "Core(s) per socket")) *
                parseInt(field(raw, "Socket(s)"));
        int threads = parseInt(field(raw, "CPU(s)"));
        String mhzStr = field(raw, "CPU max MHz");
        double mhz = mhzStr.isBlank() ? 0 : Double.parseDouble(mhzStr.replace(",", "."));
        return new CpuInfo(model, cores, threads, arch, mhz);
    }
    private String field(String raw, String key) {
        Matcher m = Pattern.compile("^" + Pattern.quote(key) + ":\\s+(.+)$", Pattern.MULTILINE).matcher(raw);
        return m.find() ? m.group(1).trim() : "";
    }
    private int parseInt(String s) { try { return Integer.parseInt(s.trim()); } catch(Exception e){ return 0; } }
}