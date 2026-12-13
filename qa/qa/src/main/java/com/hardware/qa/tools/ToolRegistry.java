package com.hardware.qa.tools;


import org.springframework.stereotype.Component;

/** Maps LLM function names to safe probe methods. */
@Component
public class ToolRegistry {
    private final SystemProbe probe;
    public ToolRegistry(SystemProbe probe) { this.probe = probe; }

    public Object call(String tool) {
        return switch (tool) {
            case "get_memory" -> probe.memory();
            case "get_cpu"    -> probe.cpu();
            case "get_disks"  -> probe.disks();
            case "get_gpus"   -> probe.gpus();
            case "check_root" -> probe.hasRoot();
            default -> throw new IllegalArgumentException("Unknown tool: " + tool);
        };
    }
}