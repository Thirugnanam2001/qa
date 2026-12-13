package com.hardware.qa.tools;

import com.hardware.qa.model.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.*;

//@Component
//@ConditionalOnProperty(name = "qa.os", havingValue = "windows",matchIfMissing = false)
public class WindowsProbe implements SystemProbe {

    private String ps(String script) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                    "powershell.exe", "-NoProfile", "-NonInteractive",
                    "-Command", script);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            StringBuilder sb = new StringBuilder();
            try (var r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String l; while ((l = r.readLine()) != null) sb.append(l).append('\n');
            }
            p.waitFor();
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    public MemoryInfo memory() {
        try {
            // Total physical memory in bytes
            String totalRaw = ps("(Get-CimInstance Win32_ComputerSystem).TotalPhysicalMemory").trim();
            // Free physical memory in KB (convert to MB)
            String freeRaw = ps("(Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory").trim();
            // Available memory in bytes (better number)
            String availRaw = ps("(Get-CimInstance Win32_OperatingSystem).FreeVirtualMemory").trim();

            long totalMb = Long.parseLong(totalRaw) / (1024 * 1024);
            long freeMb = Long.parseLong(freeRaw) / 1024;

            // Slot info via CIM
            int slotsUsed = 0, slotsTotal = 0;
            long maxCapMb = -1;
            try {
                String slotsRaw = ps(
                        "Get-CimInstance Win32_PhysicalMemory | ForEach-Object { $_.Capacity }");
                for (String line : slotsRaw.split("\\R")) {
                    if (!line.isBlank() && line.trim().matches("\\d+")) slotsUsed++;
                }
                String arr = ps("Get-CimInstance Win32_PhysicalMemoryArray | " +
                        "Select-Object -ExpandProperty MemoryDevices").trim();
                if (!arr.isBlank()) slotsTotal = Integer.parseInt(arr.split("\\R")[0].trim());
                String maxCap = ps("Get-CimInstance Win32_PhysicalMemoryArray | " +
                        "Select-Object -ExpandProperty MaxCapacity").trim();
                if (!maxCap.isBlank()) maxCapMb = Long.parseLong(maxCap.split("\\R")[0].trim()) / 1024;
            } catch (Exception ignored) {}

            return new MemoryInfo(totalMb, freeMb, freeMb, slotsTotal, slotsUsed, maxCapMb, "wmi");
        } catch (Exception e) {
            return new MemoryInfo(-1, -1, -1, -1, -1, -1, "unavailable");
        }
    }

    @Override
    public CpuInfo cpu() {
        try {
            String name = ps("(Get-CimInstance Win32_Processor).Name").trim();
            String cores = ps("(Get-CimInstance Win32_Processor).NumberOfCores").trim();
            String threads = ps("(Get-CimInstance Win32_Processor).NumberOfLogicalProcessors").trim();
            String mhz = ps("(Get-CimInstance Win32_Processor).MaxClockSpeed").trim();
            return new CpuInfo(
                    name.isBlank() ? "unknown" : name.split("\\R")[0].trim(),
                    cores.isBlank() ? -1 : Integer.parseInt(cores.split("\\R")[0].trim()),
                    threads.isBlank() ? -1 : Integer.parseInt(threads.split("\\R")[0].trim()),
                    System.getProperty("os.arch"),
                    mhz.isBlank() ? 0 : Double.parseDouble(mhz.split("\\R")[0].trim())
            );
        } catch (Exception e) {
            return new CpuInfo("unknown", -1, -1, "unknown", 0);
        }
    }

    @Override
    public List<DiskInfo> disks() {
        List<DiskInfo> out = new ArrayList<>();
        try {
            String raw = ps(
                    "Get-CimInstance Win32_DiskDrive | ForEach-Object { " +
                            "\"$($_.Model)|$($_.Size)|$($_.InterfaceType)|$($_.MediaType)\" }");
            for (String line : raw.split("\\R")) {
                if (line.isBlank() || !line.contains("|")) continue;
                String[] p = line.split("\\|", -1);
                if (p.length < 2) continue;
                String model = p[0].trim();
                long size = 0;
                try { size = Long.parseLong(p[1].trim()); } catch (Exception ignored) {}
                String iface = p.length > 2 ? p[2].trim() : "";
                String media = p.length > 3 ? p[3].trim() : "";
                boolean nvme = model.toLowerCase().contains("nvme") ||
                        iface.toUpperCase().contains("NVME");
                out.add(new DiskInfo(model, size, iface, media, nvme));
            }
        } catch (Exception ignored) {}
        return out;
    }

    @Override
    public List<GpuInfo> gpus() {
        List<GpuInfo> out = new ArrayList<>();
        try {
            String raw = ps("(Get-CimInstance Win32_VideoController).Name");
            for (String line : raw.split("\\R")) {
                String n = line.trim();
                if (!n.isBlank()) {
                    String vendor = n.split(" ")[0];
                    out.add(new GpuInfo(vendor, n, ""));
                }
            }
        } catch (Exception ignored) {}
        return out;
    }

    @Override
    public boolean hasRoot() {
        return true; // Windows: admin check omitted for simplicity
    }
}
//import com.hardware.qa.model.*;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.stereotype.Component;
//import java.io.*;
//import java.util.*;
//
//@Component
//@ConditionalOnProperty(name = "qa.os", havingValue = "windows")
//public class WindowsProbe implements SystemProbe {
//    @Override public MemoryInfo memory() {
//        try {
//            String total = wmic("wmic computersystem get TotalPhysicalMemory");
//            String free  = wmic("wmic OS get FreePhysicalMemory");
//            long totalMb = Long.parseLong(total.trim()) / (1024*1024);
//            long freeMb  = Long.parseLong(free.trim()) / 1024;
//            return new MemoryInfo(totalMb, freeMb, freeMb, -1, -1, -1, "wmic");
//        } catch (Exception e) { return new MemoryInfo(-1,-1,-1,-1,-1,-1,"unavailable"); }
//    }
//    @Override public CpuInfo cpu() {
//        try {
//            String out = wmic("wmic cpu get Name,NumberOfCores,NumberOfLogicalProcessors");
//            String[] lines = out.trim().split("\n");
//            if (lines.length < 2) return new CpuInfo("unknown",-1,-1,"unknown",0);
//            String[] cols = lines[1].trim().split("\\s{2,}");
//            return new CpuInfo(cols[0], Integer.parseInt(cols[1].trim()),
//                    Integer.parseInt(cols[2].trim()), "x86_64", 0);
//        } catch (Exception e) { return new CpuInfo("unknown",-1,-1,"unknown",0); }
//    }
//    @Override public List<DiskInfo> disks() {
//        List<DiskInfo> out = new ArrayList<>();
//        try {
//            String raw = wmic("wmic diskdrive get Model,Size,MediaType");
//            String[] lines = raw.trim().split("\n");
//            for (int i = 1; i < lines.length; i++) {
//                String[] c = lines[i].trim().split("\\s{2,}");
//                if (c.length < 2) continue;
//                long size = Long.parseLong(c[1].trim());
//                String type = c.length > 2 ? c[2].trim() : "";
//                out.add(new DiskInfo("disk"+i, size, type, c[0], type.toLowerCase().contains("ssd")));
//            }
//        } catch (Exception ignored) {}
//        return out;
//    }
//    @Override public List<GpuInfo> gpus() {
//        List<GpuInfo> out = new ArrayList<>();
//        try {
//            String raw = wmic("wmic path win32_VideoController get Name");
//            String[] lines = raw.trim().split("\n");
//            for (int i = 1; i < lines.length; i++) {
//                String n = lines[i].trim();
//                if (!n.isEmpty()) out.add(new GpuInfo(n.split(" ")[0], n, ""));
//            }
//        } catch (Exception ignored) {}
//        return out;
//    }
//    @Override public boolean hasRoot() { return true; }
//
//    private String wmic(String cmd) throws IOException, InterruptedException {
//        ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", cmd);
//        pb.redirectErrorStream(true);
//        Process p = pb.start();
//        StringBuilder sb = new StringBuilder();
//        try (var r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
//            String l; while ((l = r.readLine()) != null) sb.append(l).append('\n');
//        }
//        p.waitFor();
//        return sb.toString();
//    }
//}