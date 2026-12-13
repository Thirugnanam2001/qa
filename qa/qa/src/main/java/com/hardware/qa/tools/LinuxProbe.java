package com.hardware.qa.tools;

import com.hardware.qa.model.*;
import com.hardware.qa.parser.*;
import org.springframework.stereotype.Component;
import java.util.List;

//@Component
public class LinuxProbe implements SystemProbe {
    private final SafeCommandRunner runner = new SafeCommandRunner();
    private final MemInfoParser memParser = new MemInfoParser();
    private final LscpuParser cpuParser = new LscpuParser();
    private final LsblkParser diskParser = new LsblkParser();
    private final LspciParser gpuParser = new LspciParser();

    @Override
    public MemoryInfo memory() {
        try {
            MemoryInfo proc = memParser.parseProcMeminfo(runner.run("meminfo"));
            if (runner.isAvailable("dmi_memory")) {
                try {
                    MemoryInfo dmi = memParser.parseDmidecode(runner.run("dmi_memory"));
                    return new MemoryInfo(proc.totalMb(), proc.freeMb(), proc.availableMb(),
                            dmi.slotsTotal(), dmi.slotsUsed(), dmi.maxCapacityMb(), "proc+dmidecode");
                } catch (Exception ignored) { /* sudo not available */ }
            }
            return proc;
        } catch (Exception e) { return new MemoryInfo(-1,-1,-1,-1,-1,-1,"unavailable"); }
    }
    @Override public CpuInfo cpu() {
        try { return cpuParser.parse(runner.run("lscpu")); }
        catch (Exception e) { return new CpuInfo("unknown",-1,-1,"unknown",0); }
    }
    @Override public List<DiskInfo> disks() {
        try { return diskParser.parse(runner.run("lsblk")); }
        catch (Exception e) { return List.of(); }
    }
    @Override public List<GpuInfo> gpus() {
        try { return gpuParser.parse(runner.run("lspci")); }
        catch (Exception e) { return List.of(); }
    }
    @Override public boolean hasRoot() {
        try { runner.run("dmi_memory"); return true; } catch (Exception e) { return false; }
    }
}