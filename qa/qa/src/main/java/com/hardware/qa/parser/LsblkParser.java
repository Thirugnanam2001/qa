package com.hardware.qa.parser;

import com.fasterxml.jackson.databind.*;
import com.hardware.qa.model.DiskInfo;
import java.util.*;

public class LsblkParser {
    public List<DiskInfo> parse(String json) throws Exception {
        List<DiskInfo> out = new ArrayList<>();
        JsonNode root = new ObjectMapper().readTree(json);
        for (JsonNode dev : root.path("blockdevices")) {
            String type = dev.path("type").asText();
            if (!"disk".equals(type)) continue;
            String name = dev.path("name").asText();
            long size = parseSize(dev.path("size").asText("0"));
            String model = dev.path("model").asText("").trim();
            boolean nvme = name.startsWith("nvme");
            String t = dev.path("tran").asText(""); // "nvme", "sata", "usb"
            out.add(new DiskInfo(name, size, t, model, nvme));
        }
        return out;
    }
    private long parseSize(String s) {
        try { return Long.parseLong(s.trim()); } catch(Exception e) { return 0; }
    }
}