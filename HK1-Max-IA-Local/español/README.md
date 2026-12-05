# IA local en la HK1 Max con Android

La HK1 Max ejecuta el modelo en su CPU mediante Termux. La computadora y el teléfono solo abren el chat en el navegador. No hace falta sustituir Android, instalar Open WebUI ni descargar el modelo con Chrome.

**Resultado de la grabación:** **Liquid AI LFM2.5 350M** funcionó bien en esta HK1 Max y es el modelo recomendado para repetir la demostración. **Bonsai 1.7B** se probó primero. Cargó y generó texto, pero fue demasiado lento para un uso práctico. En una respuesta breve, el chat mostró 18 tokens y unos 14 segundos de generación (1,21 tokens/s). Es una medición puntual, no una prueba de rendimiento general.

## 1. Instalar y abrir Termux en la TV Box

Si Termux ya está instalado, ábrelo. Si no, abre la [página oficial de Termux en F-Droid](https://f-droid.org/packages/com.termux/) desde el navegador de la TV Box. En **Versiones**, elige **Descargar APK** para **Termux** (`com.termux`), que figura con **Tarek Sander** como autor. No elijas el botón que instala la tienda F-Droid. Abre el APK y confirma la instalación. Si Android te pide permiso para instalar desde el navegador o el gestor de archivos, revócalo después de instalar.

## 2. Comprobar la arquitectura, actualizar e instalar llama.cpp

En Termux, comprueba la arquitectura:

```sh
dpkg --print-architecture
```

En esta HK1 Max con Android 9, el resultado fue `aarch64`. Si aparece `arm`, no sigas estas instrucciones para el paquete de 64 bits.

Ejecuta cada línea por separado:

```sh
pkg update && pkg upgrade
pkg install llama-cpp
llama-server --version
```

En la grabación, se instaló llama.cpp antes de actualizar todos los paquetes y al principio apareció `CANNOT LINK EXECUTABLE` con `__hash_memory`. Actualizar los paquetes de Termux resolvió el error; después se mostró la versión **1.1.1**. Si la actualización pregunta si quieres sustituir `openssl.cnf`, pulsa **Enter** para aceptar la opción predeterminada **N** y conservar la configuración actual. `--version` solo comprueba la instalación: no inicia el servidor.

## 3. Anotar la dirección IP de la TV Box

En Android, abre **Configuración → Red e Internet** y consulta la conexión activa, **Ethernet** o **Wi-Fi**. Anota la dirección IPv4. La computadora y el teléfono deben estar en la misma red local que la TV Box. **Todavía no abras la dirección en el navegador:** primero hay que iniciar el servidor.

## 4. Primera prueba: descargar e iniciar Bonsai directamente en Termux

Cuando aparezca `$` en Termux en la TV Box, ejecuta la línea completa:

```sh
llama-server -hf prism-ml/Bonsai-1.7B-gguf:Q1_0 --host 0.0.0.0 --port 9931 -c 1024 -ngl 0 -np 1
```

En la primera ejecución, el comando descarga el modelo y después inicia el servidor. Deja Termux abierto y espera a que aparezcan `model loaded` y `listening on`. El aviso de que no hay GPU no impide la prueba en la CPU. **Si solo quieres probar el modelo recomendado, pasa al paso 6.**

## 5. Abrir el chat en el navegador

Una vez que aparezca `listening on`, abre la **IP de la TV Box con el puerto 9931** en el navegador de la computadora o del teléfono. Sustituye la IP del ejemplo por la de tu TV Box:

```text
http://192.168.1.50:9931/
```

Para probar en Chrome en la propia TV Box, usa `http://127.0.0.1:9931/`. No añadas `/v1` para abrir el chat. Deja Termux abierto mientras uses la página.

## 6. Segunda prueba: descargar e iniciar Liquid AI LFM2.5 350M

Si Bonsai sigue ejecutándose, vuelve a Termux y pulsa **Ctrl+C**. Cuando vuelva a aparecer `$`, ejecuta:

```sh
llama-server -hf LiquidAI/LFM2.5-350M-GGUF:Q4_K_M --host 0.0.0.0 --port 9931 -c 1024 -ngl 0 -np 1
```

En la primera ejecución, el comando descarga el modelo e inicia el servidor en el mismo puerto. Espera a que aparezca `listening on`, vuelve a la dirección del paso 5, actualiza la página y abre un chat nuevo. Si no probaste Bonsai, basta con abrir esa dirección.

**Este fue el modelo que funcionó bien en la HK1 Max de la grabación.** Para compararlo con Bonsai, usa la misma pregunta breve en chats nuevos. Ejemplo: «Responde en español, en una frase: ¿qué es un servidor local?»

## Si el chat no se abre

- **Termux muestra `>` en lugar de `$`:** el comando quedó incompleto. Pulsa **Ctrl+C** y pega de nuevo la línea completa.
- **El navegador indica «conexión rechazada»:** comprueba si Termux muestra `listening on`. Usa `http://` y el puerto que aparece en la terminal.
- Usa el chat solo en una red local de confianza. Estos comandos no configuran una contraseña. **No redirijas el puerto en el router.**

Fuentes: [Termux en F-Droid](https://f-droid.org/packages/com.termux/) · [Bonsai GGUF de Prism ML](https://huggingface.co/prism-ml/Bonsai-1.7B-gguf) · [LFM2.5 350M GGUF de Liquid AI](https://huggingface.co/LiquidAI/LFM2.5-350M-GGUF) · [llama.cpp](https://github.com/ggml-org/llama.cpp/blob/master/tools/server/README.md).
