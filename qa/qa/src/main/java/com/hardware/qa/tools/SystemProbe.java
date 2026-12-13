package com.hardware.qa.tools;

import com.hardware.qa.model.*;
import java.util.List;

public interface SystemProbe {
    MemoryInfo memory();
    CpuInfo cpu();
    List<DiskInfo> disks();
    List<GpuInfo> gpus();
    boolean hasRoot();
}