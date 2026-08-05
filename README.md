<div align="center">

<img src="readme-header.png" alt="Lapis-Jade2Rebar" width="600">

<p><b>Bridge Rebar WAILA System to Jade Client Mod</b></p>

[![License](https://img.shields.io/github/license/LapisWorks/Lapis-Jade2Rebar)](LICENSE)&nbsp;
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)&nbsp;
[![Minecraft](https://img.shields.io/badge/Minecraft-26.1.2-62B47A?style=flat-square&logo=minecraft&logoColor=white)](https://www.minecraft.net/)&nbsp;
[![Version](https://img.shields.io/badge/v1.0.0-00FF88?style=flat-square)](#)&nbsp;
[![Paper API](https://img.shields.io/badge/Paper_API-26.1-3DA539?style=flat-square)](https://papermc.io/)&nbsp;
[![Rebar](https://img.shields.io/badge/Rebar-0.39.0-F57C00?style=flat-square)](#)&nbsp;

![](https://img.shields.io/badge/WAILA_Bridge-7B61FF?style=for-the-badge)
![](https://img.shields.io/badge/Jade_Client_Support-00FF88?style=for-the-badge)
![](https://img.shields.io/badge/Multi_Language-zh_CN__en_US-FF61DC?style=for-the-badge)
![](https://img.shields.io/badge/Paper_Server-FFA116?style=for-the-badge&logo=minecraft&logoColor=white)

<a href="#installation"><img src="https://img.shields.io/badge/Install_Now-00FF88?style=for-the-badge&logo=rocket&logoColor=black" alt="Install Now"></a>&nbsp;
<a href="#quick-commands"><img src="https://img.shields.io/badge/Quick_Commands-7B61FF?style=for-the-badge&logo=terminal&logoColor=white" alt="Quick Commands"></a>&nbsp;
<a href="#configuration"><img src="https://img.shields.io/badge/Configuration-FF61DC?style=for-the-badge&logo=settings&logoColor=white" alt="Configuration"></a>

</div>

---

## What's New in v1.0.0

<table>
<tr><td>

| | Feature | Description |
|:---:|---|---|
| **🔗** | **WAILA Bridge** | Seamlessly forwards Rebar WAILA data to Jade client mod users |
| **🔍** | **Client Detection** | Auto-detects Jade client mod on player join via custom handshake protocol |
| **📦** | **Packet System** | Custom plugin messaging channels for reliable data transmission |
| **🌐** | **Multi-language** | Built-in zh_CN and en_US support with Catppuccin Mocha theme |
| **⚙️** | **Configurable** | Fine-grained control over detection timeout, throttle intervals, retries |
| **🛡️** | **Error Handling** | Graceful degradation — non-Jade players see Rebar WAILA normally |
| **📊** | **Status Commands** | Real-time monitoring of connected Jade clients and system health |
| **🔄** | **Hot Reload** | `/jade2rebar reload` — apply config changes without restart |

</td></tr>
</table>

---

## Quick Commands

<div align="center">

| Command | Action | Permission | Works in |
|:---:|---|:---:|:---:|
| `/jade2rebar` | **Help** — show all available commands | — | Game Chat |
| `/jade2rebar reload` | **Reload** — reload configuration from disk | `jade2rebar.admin` | Game Chat |
| `/jade2rebar status` | **Status** — view version, player count, connections | `jade2rebar.admin` | Game Chat |
| `q` | **Quit** — exit help display | — | Help Screen |

</div>

---

### Core Components

| Component | File | Description |
|:---|---|:---|
| **Main Plugin** | [Jade2Rebar.kt](src/main/kotlin/top/mc506lw/rebar/Jade2Rebar/Jade2Rebar.kt) | Entry point, lifecycle management, channel registration |
| **WAILA Listener** | [WailaEventListener.kt](src/main/kotlin/top/mc506lw/rebar/Jade2Rebar/WailaEventListener.kt) | Intercepts Rebar WAILA events, forwards to Jade |
| **Data Converter** | [WailaDataConverter.kt](src/main/kotlin/top/mc506lw/rebar/Jade2Rebar/WailaDataConverter.kt) | Converts Rebar WAILA format → Jade data format |
| **Packet Sender** | [PacketEventSender.kt](src/main/kotlin/top/mc506lw/rebar/Jade2Rebar/PacketEventSender.kt) | Handles plugin message channel communication |
| **Command Handler** | [Jade2RebarCommand.kt](src/main/kotlin/top/mc506lw/rebar/Jade2Rebar/Jade2RebarCommand.kt) | Processes `/jade2rebar` commands |
| **Tab Completer** | [Jade2RebarTabCompleter.kt](src/main/kotlin/top/mc506lw/rebar/Jade2Rebar/Jade2RebarTabCompleter.kt) | Auto-completion for commands |
| **Message Manager** | [MessageManager.kt](src/main/kotlin/top/mc506lw/rebar/Jade2Rebar/MessageManager.kt) | i18n message loading and formatting |
| **Resource Manager** | [ResourceManger.kt](src/main/kotlin/top/mc506lw/rebar/Jade2Rebar/ResourceManger.kt) | Config and language file management |

---

## Plugin Messaging Channels

<div align="center">

| Channel | Direction | Purpose |
|:---:|:---:|:---|
| `jade2rebar:server_handshake` | Server → Client | Server initiates handshake |
| `jade2rebar:client_handshake` | Client → Server | Client responds with version info |
| `jade2rebar:receive_data` | Server → Client | Send block/entity WAILA data |
| `jade2rebar:request_block` | Client → Server | Request block data |
| `jade2rebar:request_entity` | Client → Server | Request entity data |

</div>

---

## Installation

<table>
<tr>
<td width="50%">

### Prerequisites

- **Java**: Zulu JDK 26+
- **Minecraft**: Paper 26.1.x server
- **Rebar**: v0.39.0+ (required dependency)

</td>
<td width="50%">

### Build from Source

```bash
git clone https://github.com/LapisWorks/Lapis-Jade2Rebar.git
cd Lapis-Jade2Rebar

# Place rebar-0.39.0.jar in libs/
D:\gradle-9.4.0\bin\gradle.bat build

# Output: build/libs/Lapis-Jade2Rebar-1.0.0.jar
```

</td>
</tr>
</table>

### Deploy to Server

```bash
# Copy to plugins folder (auto via gradle task):
gradle copyToServer

# Or manually:
cp build/libs/Lapis-Jade2Rebar-1.0.0.jar /path/to/server/plugins/
```

> **Note**: Ensure `Rebar.jar` is already installed in your server's `plugins` folder.

---

## Configuration

All settings are managed through [`config.yml`](src/main/resources/config.yml):

```yaml
settings:
  enabled: true              # Enable/disable plugin
  debug: false               # Debug mode for verbose logging
  auto-detect-on-startup: true  # Detect online players on startup

language:
  locale: "zh_CN"           # Language: zh_CN or en_US

detection:
  timeout-ms: 5000          # Detection timeout
  use-custom-handshake: true # Use custom handshake protocol
  detection-interval: -1     # -1 = detect only once

packet-sending:
  throttle-interval-ms: 100  # Throttle between packets
  max-retries: 3             # Max retry count
  retry-delay-ms: 10         # Delay between retries

waila-conversion:
  preserve-colors: true      # Keep original color codes
  convert-progress-bar: true # Convert progress bars
  max-text-length: 256       # Truncate long text
```

### Language Files

| File | Language | Theme |
|:---|:---|:---|
| [messages_zh_CN.yml](src/main/resources/messages_zh_CN.yml) | 简体中文 | Catppuccin Mocha |
| [messages_en_US.yml](src/main/resources/messages_en_US.yml) | English | Catppuccin Mocha |

---

## How It Works

```
Player Join
    │
    ▼
┌──────────────────┐
│ Send Handshake   │ ◄── 40 tick delay
│ to Client        │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐     ┌──────────────────┐
│ Client Responds  │────▶│ Add to jadePlayers│
│ (if Jade mod)    │     │ Set              │
└──────────────────┘     └────────┬─────────┘
                                  │
         ┌────────────────────────┼────────────────────────┐
         │                        │                        │
         ▼                        ▼                        ▼
  ┌──────────────┐        ┌──────────────┐        ┌──────────────┐
  │ Player looks │        │ Player looks │        │ Non-Jade     │
  │ at Block     │        │ at Entity    │        │ Player       │
  └──────┬───────┘        └──────┬───────┘        └──────┬───────┘
         │                       │                       │
         ▼                       ▼                       ▼
  ┌──────────────┐        ┌──────────────┐        ┌──────────────┐
  │ Rebar Fires  │        │ Rebar Fires  │        │ Normal Rebar │
  │ WAILA Event  │        │ WAILA Event  │        │ WAILA Display│
  └──────┬───────┘        └──────┬───────┘        └──────────────┘
         │                       │
         ▼                       ▼
  ┌──────────────┐        ┌──────────────┐
  │ Convert Data │        │ Convert Data │
  │ to Jade Format│       │ to Jade Format│
  └──────┬───────┘        └──────┬───────┘
         │                       │
         ▼                       ▼
  ┌──────────────────────────────────────┐
  │ Send via Plugin Message Channel     │
  │ to Jade Client Mod                  │
  └──────────────────────────────────────┘
```

---

## Requirements

| Dependency | Version | Needed for |
|---|---|---|
| Java | 26+ (Zulu JDK) | Runtime environment |
| Kotlin | 2.3.0+ | Core language |
| Paper API | 26.1.x | Bukkit/Spigot API |
| Rebar | 0.39.0+ | WAILA event system |

---

## Contributing

<table>
<tr>
<td width="50%">

### Report a Bug

> **Title:** `[Bug] Brief description of the issue`

Include:
- Server version & Rebar version
- Steps to reproduce
- Expected vs actual behavior
- Relevant logs

</td>
<td width="50%">

### Suggest a Feature

> **Title:** `[Feature] Feature name`

Describe:
- What you want to add
- Why it's useful
- Possible implementation approach

</td>
</tr>
</table>

---

## License

This project is licensed under the terms specified in the [LICENSE](LICENSE) file.

---

## Support

If this project helps your server, consider giving it a star!

[![GitHub](https://img.shields.io/badge/GitHub-mc506lw-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/mc506lw/)

> **Built with ❤️ for the Minecraft community**
> Thanks to [Rebar](https://github.com/pylonmc/Rebar) and [Jade](https://moulberry.github.io/jade/) teams.
