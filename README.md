A Hardware Q&A Assistant for Your Linux Laptop

# Hardware Q&A Assistant

A local chatbot that answers plain-language questions about your laptop's hardware
(RAM, CPU, disks, GPU). It never guesses — every number comes from a real,
read-only system command. The LLM (optional) only decides *which* tool to call;
all facts are parsed from `lscpu`, `free`, `lsblk`, `lspci`, `/proc/meminfo`,
and `dmidecode`.

---

## 1. How it works
User question ("Can I add more RAM?")
│
▼
┌──────────────────────┐
│ Intent Router │ LLM tool-calling (Ollama) OR
│ │ deterministic keyword router (fallback)
└──────────┬───────────┘
│ picks tool(s): get_memory / get_cpu / get_disks / get_gpus
▼
┌──────────────────────┐
│ Tool Registry │ allow-listed, read-only commands only
│ SystemProbe │ LinuxProbe | WindowsProbe
└──────────┬───────────┘
▼
┌──────────────────────┐
│ Parsers │ raw command output → structured records
│ (MemInfoParser …) │ (MemoryInfo, CpuInfo, DiskInfo, GpuInfo)
└──────────┬───────────┘
▼
┌──────────────────────┐
│ Answer Composer │ structured data → plain English
│ (HardwareService) │ prints "I don't know" when data is missing
└──────────┬───────────┘
Final answer
Key design point: **the LLM never generates numbers.** It only selects a tool.
Every answer is derived from parsed command output, so the assistant cannot
hallucinate your RAM size or GPU model.

---

## 2. Safety

The assistant runs **only read-only, allow-listed commands** via `SafeCommandRunner`.

| Property                | How it's enforced                                          |
|-------------------------|------------------------------------------------------------|
| Allow-list              | Only 7 commands registered in `SafeCommandRunner.ALLOW_LIST` |
| Absolute paths          | Each entry is a full path (e.g. `/usr/bin/lscpu`) — no PATH hijack |
| No shell                | `ProcessBuilder(List<String>)` — no `sh -c`, no injection   |
| No user input in command| Question text never becomes part of a command               |
| Timeout                 | 5-second limit per command; killed if exceeded              |
| Read-only               | No writes, no mkdir, no rm, no network commands              |

If a question asks for something not on the allow-list, the assistant replies:
> "I can help with RAM, CPU, disks, GPU and root permissions. I don't have a tool to answer that, so I won't guess."

---

## 3. Permissions

Some data (RAM slot count, max board capacity) requires `dmidecode`, which needs root.

- The app calls `sudo -n dmidecode -t 17` — **non-interactive sudo**.
  - If passwordless sudo is configured → slot info is returned.
  - If not → the command fails cleanly and the assistant **degrades gracefully**:
    > "Slot details unavailable — run `sudo dmidecode -t 17` manually."
- The app **never prompts for a password** and never escalates privileges itself.
- All other data (`/proc/meminfo`, `lscpu`, `free`, `lsblk`, `lspci`) works without root.

---

## 4. Accuracy (anti-hallucination)

- **LLM is optional.** If Ollama is not running, `RuleBasedRouter` (pure keyword matching) is used.
- The LLM only chooses a tool. The answer text is built by `HardwareService.compose*()`
  from parsed `MemoryInfo` / `CpuInfo` / `DiskInfo` / `GpuInfo` records.
- Explicit **"I don't know"** paths:
  - No tool matches the question.
  - A probe returns a `-1` / empty result (command missing, permission denied).
  - `dmidecode` unavailable → says so instead of inventing slot info.

---

## 5. Portability (Linux + Windows dev)

- One interface: `SystemProbe`.
- Two implementations:
  - `LinuxProbe` — real commands (`lscpu`, `free`, `lsblk -J`, `lspci`, `/proc/meminfo`, `dmidecode`).
  - `WindowsProbe` — PowerShell CIM queries (works on modern Windows where `wmic` was removed).
- `ProbeConfig` picks the implementation at startup from `System.getProperty("os.name")`.
  No config file, no flag to forget.
- Missing tools are handled by `SafeCommandRunner.isAvailable()` — the assistant reports the missing tool instead of crashing.
- `lsblk -J` (JSON) is used instead of text parsing — stable across distros and versions.

---

## 6. Privacy

- **Default: everything stays on the laptop.**
- The optional LLM is a local Ollama instance at `http://127.0.0.1:11434` — loopback only.
- No external HTTP calls, no telemetry, no analytics.
- If Ollama is not installed, the app runs entirely offline with the rule-based router.

---

## 7. Project layout
src/main/java/com/hardware/qa/
├── QaApplication.java
├── cli/ChatCli.java # interactive CLI
├── controller/AskController.java # POST /api/ask
├── llm/
│ ├── OllamaClient.java # optional local LLM
│ └── RuleBasedRouter.java # deterministic fallback
├── model/
│ ├── MemoryInfo.java
│ ├── CpuInfo.java
│ ├── DiskInfo.java
│ └── GpuInfo.java
├── parser/
│ ├── MemInfoParser.java
│ ├── LscpuParser.java
│ ├── LsblkParser.java
│ └── LspciParser.java
├── service/HardwareService.java # answer composition
└── tools/
├── SafeCommandRunner.java # allow-list + timeouts
├── SystemProbe.java # interface
├── LinuxProbe.java
├── WindowsProbe.java
├── ProbeConfig.java # runtime OS detection
└── ToolRegistry.java # tool name → probe call


---

## 8. How to run

### Prerequisites
- Java 17+ (tested on Java 23)
- Maven (or use the included `mvnw` / `mvnw.cmd`)

### On Linux (target platform)

```bash
sudo apt update
sudo apt install -y lscpu util-linux pciutils dmidecode
mvn spring-boot:run

Fi▼
Final answer
