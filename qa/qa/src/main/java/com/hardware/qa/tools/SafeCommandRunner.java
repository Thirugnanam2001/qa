package com.hardware.qa.tools;

import java.io.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Runs ONLY commands from an explicit allow-list.
 * Never accepts user input as part of a command string.
 */
public class SafeCommandRunner {

    // Absolute paths only — no shell, no PATH hijack
    private static final Map<String, List<String>> ALLOW_LIST = Map.ofEntries(
            Map.entry("lscpu",          List.of("/usr/bin/lscpu")),
            Map.entry("free",           List.of("/usr/bin/free", "-m")),
            Map.entry("lsblk",          List.of("/usr/bin/lsblk", "-J")), // JSON output!
            Map.entry("lspci",          List.of("/usr/bin/lspci", "-mm")),
            Map.entry("meminfo",        List.of("/bin/cat", "/proc/meminfo")),
            Map.entry("dmi_memory",     List.of("/usr/bin/sudo", "-n", "/usr/sbin/dmidecode", "-t", "17")),
            Map.entry("block_devs",     List.of("/bin/ls", "-l", "/sys/block"))
    );

    public String run(String key) throws IOException, InterruptedException {
        List<String> cmd = ALLOW_LIST.get(key);
        if (cmd == null) throw new SecurityException("Command not allow-listed: " + key);

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process p = pb.start();

        String output;
        try (var reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line).append('\n');
            output = sb.toString();
        }

        boolean finished = p.waitFor(5, TimeUnit.SECONDS);
        if (!finished) { p.destroyForcibly(); throw new IOException("Timeout: " + key); }
        if (p.exitValue() != 0 && !"dmi_memory".equals(key)) {
            throw new IOException("Command failed (exit " + p.exitValue() + "): " + key);
        }
        return output;
    }

    public boolean isAvailable(String key) {
        List<String> cmd = ALLOW_LIST.get(key);
        return cmd != null && new File(cmd.get(0)).canExecute();
    }
}