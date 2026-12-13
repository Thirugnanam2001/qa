package com.hardware.qa.llm;

import org.springframework.stereotype.Component;

/**
 * Deterministic intent router. Used when Ollama isn't available.
 * This is what makes the assignment robust — LLM is optional, not required.
 */
@Component
public class RuleBasedRouter {

    public String routeTool(String question) {
        String q = question.toLowerCase();
        if (q.contains("ram") || q.contains("memory") || q.contains("slot"))
            return "get_memory";
        if (q.contains("cpu") || q.contains("processor") || q.contains("core"))
            return "get_cpu";
        if (q.contains("disk") || q.contains("ssd") || q.contains("hdd")
                || q.contains("storage") || q.contains("nvme"))
            return "get_disks";
        if (q.contains("gpu") || q.contains("graphics") || q.contains("video"))
            return "get_gpus";
        if (q.contains("root") || q.contains("sudo") || q.contains("permission"))
            return "check_root";
        return null;
    }
}