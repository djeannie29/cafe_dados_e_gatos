# OpenJarvis on Windows: local AI with fewer terminal commands

**Café com Dados & Gatos · Installation guide**

[Português](../portugues/install_windows_desktop.md) · [English](../english/install_windows_desktop.md) · [Español](../espa%C3%B1ol/install_windows_desktop.md)

This guide uses **OpenJarvis Desktop 1.0.5 on native Windows x64**, without WSL or Docker. OpenJarvis is the app; Ollama runs the model on your computer. No API key is required for the local test. Internet access is needed to download the installers, dependencies, and model.

Under **Settings → System → About**, check **System type**. Use this guide on x64; ARM64 has a separate installer. Check your free disk space for the model, build tools, and Python environment as well as the app.

## Install Ollama first

- Download and run **OllamaSetup.exe** from the [official Ollama Windows page](https://ollama.com/download/windows).
- Open **Ollama** from the Start menu and leave it running.
- In its model picker, select the local [Qwen 3.5 2B](https://ollama.com/library/qwen3.5:2b) variant, without a cloud label. Let it download and send a short test message. This smaller model is a reasonable starting point when testing on the CPU.

If the model is missing from the picker, run the following in native Windows PowerShell. Send a test prompt, then type `/bye` to leave the terminal chat.

```powershell
ollama run qwen3.5:2b
```

## Install OpenJarvis Desktop x64

- Open the [official Desktop 1.0.5 release](https://github.com/open-jarvis/OpenJarvis/releases/tag/desktop-v1.0.5) and download **OpenJarvis_1.0.5_x64-setup.exe** under **Assets**.
- Run the installer from Downloads. This route requires neither cloning the repository nor running an install script.
- Before first launch, check the local server prerequisites below. Then open **OpenJarvis** from the Start menu and let **Inference Engine**, **AI Model**, and **API Server** finish.
- Select the local **Qwen 3.5 2B** model in OpenJarvis. If it is missing, verify that it responds in Ollama and reopen OpenJarvis with Ollama still running.

The [PowerShell install script](https://open-jarvis.github.io/OpenJarvis/getting-started/windows-native/#install) is a separate, advanced native-backend path with a different default directory. The Bash command is not meant for native PowerShell. Neither is required for the Desktop installer route.

## Local server prerequisites

The [official OpenJarvis Windows documentation](https://open-jarvis.github.io/OpenJarvis/getting-started/windows-native/#windows-arm64-desktop) lists Git, uv, Rust, and the Visual Studio C++ build tools for the first Desktop launch, including x64. Install only what is missing:

- [Git for Windows](https://git-scm.com/download/win) and [uv for Windows](https://docs.astral.sh/uv/getting-started/installation/).
- [Rustup](https://rustup.rs/): choose **rustup-init.exe for Windows x64 (64-bit)** rather than ARM64 or the WSL command. Run it. If **Rust Visual C++ prerequisites** appears, choose **1) Quick install via the Visual Studio Community installer**. Let it finish and continue with Rustup. If that screen does not appear, use the standard Rust installation.
- If Quick is unavailable and the C++ tools are missing, install [Build Tools for Visual Studio](https://visualstudio.microsoft.com/downloads/) with **Desktop development with C++**, the MSVC x64/x86 tools and the Windows SDK. The full IDE is not required for this manual route.

Close old terminals and check in a fresh PowerShell window:

```powershell
git --version
uv --version
cargo --version
```

## Verify the local chat

Select the local model in OpenJarvis. Ask it to write a Python function that totals a list of (product, amount) pairs by product, with coffee 10, tea 5, and coffee 7 as inputs. Expected totals: **coffee = 17, tea = 5**. Run the code separately if you want to verify execution; a text answer is not proof it ran.

Once the first check passes, disconnect from the internet, open a new chat, and change the last input to coffee 9. Expected totals: **coffee = 19, tea = 5**. Reconnect afterward. If the app switches back to StarCoder2 on restart, select Qwen again; model selection resetting was [reported for 1.0.5](https://github.com/open-jarvis/OpenJarvis/issues/1323).

## Troubleshooting from the Windows test

### Setup stops at Inference Engine

Open Ollama separately and check that the local model responds. Reopen OpenJarvis. If it stops at **API Server**, inspect the first error before downloading the model again. The [local health endpoint](http://127.0.0.1:8000/health), when the server uses its default address, checks the service only, not model responses.

### API Server cannot find Cargo

Run `cargo --version` in a new PowerShell window. If not found, install Rustup x64 and the C++ prerequisites above, then reopen the app. If the log already says `Built openjarvis-rust`, Rust compiled in that attempt. Read the first `error:` instead of taking the generic Rust hint at the end as the cause.

### uv sync rejects markdown-it-py, then rich

The first failure was `markdown-it-py==4.0.0`: `Metadata field Name not found`. Close OpenJarvis. In native PowerShell, go to the folder named after `uv sync failed in ...`; it should contain `pyproject.toml`. If the path is the OpenJarvis folder in your Windows profile, use:

```powershell
Set-Location -LiteralPath "$env:USERPROFILE\OpenJarvis"
```

If the path differs, open the folder from the error in File Explorer and type `powershell` into its address bar. Then run:

```powershell
uv cache clean markdown-it-py
uv sync --extra desktop --extra inference-cloud --extra inference-google --group desktop-native
```

The next attempt stopped at `rich==14.3.2` with `Header cannot start with a space`. If you see this pattern, try syncing once without reusing the existing cache:

```powershell
uv sync --no-cache --extra desktop --extra inference-cloud --extra inference-google --group desktop-native
```

[The uv cache documentation](https://docs.astral.sh/uv/concepts/cache/) explains that this uses a temporary cache without deleting the old one. Dependencies may download again; check disk space. If it finishes, reopen OpenJarvis and test the local chat. If it fails, save the first `error:`, `Caused by:`, and `uv --version`. Neither the cause nor success of the cache-free attempt is confirmed by the recorded error logs.

### The model is slow

Start with 2B. If you have headroom, compare with [Qwen 3.5 4B](https://ollama.com/library/qwen3.5:4b) using the same prompt in a fresh chat. While the model is loaded, `ollama ps` shows CPU/GPU use in **PROCESSOR**. Check [Ollama GPU compatibility](https://docs.ollama.com/gpu) rather than assuming acceleration.

**Verified in the captured log:** the installer started and the Rust extension built. The log does not verify completion of `uv sync` or a working OpenJarvis local chat.
