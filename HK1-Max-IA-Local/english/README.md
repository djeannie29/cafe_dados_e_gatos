# Local AI on the HK1 Max with Android

The HK1 Max runs the model on its CPU through Termux. The computer and phone only open the chat in a browser. There is no need to replace Android, install Open WebUI, or download the model through Chrome.

**Recording result:** **Liquid AI LFM2.5 350M** worked well on this HK1 Max and is the recommended model for reproducing the demo. **Bonsai 1.7B** was tested first. It loaded and generated text, but was too slow for practical use. In one short reply, the chat reported 18 tokens and about 14 seconds of generation (1.21 tokens/s). This is one measurement, not a benchmark.

## 1. Install and open Termux on the TV box

If Termux is already installed, open it. Otherwise, open the [official Termux listing on F-Droid](https://f-droid.org/packages/com.termux/) in the TV box browser. In **Versions**, choose **Download APK** for **Termux** (`com.termux`), listed with **Tarek Sander** as the author. Do not choose the button that installs the F-Droid store. Open the APK and confirm the installation. If Android asks you to allow installation from the browser or file manager, revoke that permission afterward.

## 2. Check the architecture, update packages, and install llama.cpp

In Termux, check the architecture:

```sh
dpkg --print-architecture
```

This HK1 Max with Android 9 returned `aarch64`. If yours returns `arm`, these instructions for the 64-bit package do not apply.

Run each line separately:

```sh
pkg update && pkg upgrade
pkg install llama-cpp
llama-server --version
```

In the recording, llama.cpp was installed before all packages were updated and initially returned `CANNOT LINK EXECUTABLE` with `__hash_memory`. Updating the Termux packages fixed it; the version shown afterward was **1.1.1**. If the update asks whether to replace `openssl.cnf`, press **Enter** to accept the default **N** and keep your current configuration. The `--version` command only checks the installation; it does not start the server.

## 3. Note the TV box IP address

On Android, open **Settings → Network & Internet** and check the active **Ethernet** or **Wi-Fi** connection. Note its IPv4 address. The computer and phone must be on the same local network as the TV box. **Do not open the address yet:** start the server first.

## 4. First test: download and start Bonsai directly in Termux

At the `$` prompt in Termux on the TV box, run the entire line:

```sh
llama-server -hf prism-ml/Bonsai-1.7B-gguf:Q1_0 --host 0.0.0.0 --port 9931 -c 1024 -ngl 0 -np 1
```

On the first run, the command downloads the model and then starts the server. Leave Termux open and wait for `model loaded` and `listening on`. A missing-GPU warning does not prevent this CPU test. **To use only the recommended model, skip to step 6.**

## 5. Open the chat in a browser

Once `listening on` appears, open the **TV box IP address and port 9931** in the browser on your computer or phone. Replace the example IP address with your own:

```text
http://192.168.1.50:9931/
```

To test in Chrome on the TV box itself, use `http://127.0.0.1:9931/`. Do not add `/v1` to open the chat. Leave Termux running while using the page.

## 6. Second test: download and start Liquid AI LFM2.5 350M

If Bonsai is still running, return to Termux and press **Ctrl+C**. When the `$` prompt comes back, run:

```sh
llama-server -hf LiquidAI/LFM2.5-350M-GGUF:Q4_K_M --host 0.0.0.0 --port 9931 -c 1024 -ngl 0 -np 1
```

On the first run, the command downloads the model and starts the server on the same port. Wait for `listening on`, return to the address in step 5, refresh the page, and start a new chat. If you skipped Bonsai, open that address for the first time.

**This was the model that worked well on the HK1 Max used in the recording.** To compare it with Bonsai, use the same short prompt in fresh chats. Example: “In one sentence, what is a local server?”

## Troubleshooting

- **Termux shows `>` instead of `$`:** the command is incomplete. Press **Ctrl+C** and paste the full line again.
- **The browser reports “connection refused”:** check whether Termux shows `listening on`. Use `http://` and the port displayed in the terminal.
- Use this chat only on a trusted local network. These commands do not set a password. **Do not forward the port on your router.**

Sources: [Termux on F-Droid](https://f-droid.org/packages/com.termux/) · [Prism ML Bonsai GGUF](https://huggingface.co/prism-ml/Bonsai-1.7B-gguf) · [Liquid AI LFM2.5 350M GGUF](https://huggingface.co/LiquidAI/LFM2.5-350M-GGUF) · [llama.cpp](https://github.com/ggml-org/llama.cpp/blob/master/tools/server/README.md).
