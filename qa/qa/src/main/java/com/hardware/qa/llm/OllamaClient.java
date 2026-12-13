package com.hardware.qa.llm;

import com.fasterxml.jackson.databind.*;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;

/**
 * Optional local LLM. If Ollama isn't running, RuleBasedRouter is used instead.
 * Privacy: default 127.0.0.1 — no data leaves the laptop.
 */
@Component
public class OllamaClient {
    private static final String URL = "http://127.0.0.1:11434/api/chat";
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2)).build();
    private final ObjectMapper mapper = new ObjectMapper();

    public boolean isUp() {
        try {
            var req = HttpRequest.newBuilder(URI.create("http://127.0.0.1:11434/api/tags"))
                    .timeout(Duration.ofSeconds(1)).GET().build();
            return http.send(req, HttpResponse.BodyHandlers.ofString()).statusCode() == 200;
        } catch (Exception e) { return false; }
    }

    public String chat(String system, String user, String toolsJson) throws Exception {
        Map<String,Object> body = Map.of(
                "model", "llama3.2",
                "stream", false,
                "messages", new Object[]{
                        Map.of("role","system","content",system),
                        Map.of("role","user","content",user)
                },
                "tools", mapper.readTree(toolsJson),
                "options", Map.of("temperature", 0.0)
        );
        var req = HttpRequest.newBuilder(URI.create(URL))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type","application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .build();
        var resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        return resp.body();
    }
}