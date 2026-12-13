package com.hardware.qa.service;

import com.hardware.qa.llm.RuleBasedRouter;
import com.hardware.qa.model.*;
import com.hardware.qa.tools.ToolRegistry;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class HardwareService {
    private final ToolRegistry tools;
    private final RuleBasedRouter router;

    public HardwareService(ToolRegistry tools, RuleBasedRouter router) {
        this.tools = tools; this.router = router;
    }

    public String answer(String question) {
        String tool = router.routeTool(question);
        if (tool == null)
            return "I can help with: RAM/memory, CPU, disks (SSD/HDD/NVMe), GPU, and root permissions. "
                    + "I don't have a tool to answer that, so I won't guess.";

        Object data = tools.call(tool);
        return compose(tool, data);
    }

    @SuppressWarnings("unchecked")
    private String compose(String tool, Object data) {
        return switch (tool) {
            case "get_memory" -> composeMemory((MemoryInfo) data);
            case "get_cpu"    -> composeCpu((CpuInfo) data);
            case "get_disks"  -> composeDisks((List<DiskInfo>) data);
            case "get_gpus"   -> composeGpus((List<GpuInfo>) data);
            case "check_root" -> "Root available: " + data;
            default -> "I don't know.";
        };
    }

    private String composeMemory(MemoryInfo m) {
        if (m.totalMb() < 0) return "I couldn't read memory info. Try installing 'dmidecode' or running as root.";
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("You have %d GB of RAM installed.%n", m.totalMb()/1024));
        if (m.slotsTotal() > 0) {
            sb.append(String.format("Slots: %d used of %d.%n", m.slotsUsed(), m.slotsTotal()));
            if (m.maxCapacityMb() > 0)
                sb.append(String.format("Board supports up to %d GB.%n", m.maxCapacityMb()/1024));
            else
                sb.append("I couldn't determine the max supported capacity (dmidecode needs root). ");
        } else {
            sb.append("Slot details unavailable — needs root (sudo dmidecode -t 17).");
        }
        return sb.toString();
    }

    private String composeCpu(CpuInfo c) {
        if ("unknown".equals(c.model())) return "I couldn't read CPU info (is 'lscpu' installed?).";
        return String.format("CPU: %s%nCores: %d, Threads: %d, Architecture: %s",
                c.model(), c.cores(), c.threads(), c.arch());
    }

    private String composeDisks(List<DiskInfo> disks) {
        if (disks.isEmpty()) return "No disks detected (or 'lsblk' is missing).";
        StringBuilder sb = new StringBuilder("Disks:\n");
        for (DiskInfo d : disks) {
            sb.append(String.format(" - %s: %d GB, type=%s%s%n",
                    d.name(), d.sizeBytes()/(1024*1024*1024),
                    d.type().isBlank() ? "unknown" : d.type(),
                    d.nvme() ? " (NVMe)" : ""));
        }
        return sb.toString();
    }

    private String composeGpus(List<GpuInfo> gpus) {
        if (gpus.isEmpty()) return "No GPU detected (or 'lspci' is missing).";
        StringBuilder sb = new StringBuilder("GPUs:\n");
        for (GpuInfo g : gpus) sb.append(" - ").append(g.model()).append('\n');
        return sb.toString();
    }
}