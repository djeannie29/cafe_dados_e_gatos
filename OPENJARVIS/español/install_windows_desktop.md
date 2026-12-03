# OpenJarvis en Windows: IA local con menos comandos

**Café com Dados & Gatos · Guía de instalación**

[Português](../portugues/install_windows_desktop.md) · [English](../english/install_windows_desktop.md) · [Español](../espa%C3%B1ol/install_windows_desktop.md)

Esta guía usa **OpenJarvis Desktop 1.0.5 en Windows x64 nativo**, sin WSL ni Docker. OpenJarvis es la aplicación y Ollama ejecuta el modelo en el equipo. La prueba local no necesita clave de API. Hace falta internet para descargar los instaladores, las dependencias y el modelo.

En **Configuración → Sistema → Acerca de**, revisa el **Tipo de sistema**. Usa esta guía si tu equipo es x64; ARM64 tiene otro instalador. Comprueba el espacio libre para el modelo, las herramientas de compilación y el entorno Python, además de la aplicación.

## Instalar Ollama primero

- Descarga y ejecuta **OllamaSetup.exe** desde la [página oficial de Ollama para Windows](https://ollama.com/download/windows).
- Abre **Ollama** desde el menú Inicio y déjalo en ejecución.
- En el selector, elige la variante local de [Qwen 3.5 2B](https://ollama.com/library/qwen3.5:2b), sin indicación de nube. Espera a que se descargue y envía un mensaje de prueba. Es un modelo pequeño para empezar, especialmente si lo pruebas con la CPU.

Si no aparece en el selector, ejecuta el siguiente comando en PowerShell de Windows. Envía un mensaje de prueba y escribe `/bye` para salir del chat de la terminal.

```powershell
ollama run qwen3.5:2b
```

## Instalar OpenJarvis Desktop x64

- Abre la [versión oficial de Desktop 1.0.5](https://github.com/open-jarvis/OpenJarvis/releases/tag/desktop-v1.0.5) y descarga **OpenJarvis_1.0.5_x64-setup.exe** desde **Assets**.
- Ejecuta el instalador desde Descargas. Esta vía no requiere clonar el repositorio ni ejecutar un script de instalación.
- Antes de abrirlo por primera vez, comprueba los requisitos del servidor local de la sección siguiente. Luego abre **OpenJarvis** desde Inicio y espera a que terminen **Inference Engine**, **AI Model** y **API Server**.
- Selecciona **Qwen 3.5 2B** local. Si no aparece, confirma que el modelo responde en Ollama y vuelve a abrir OpenJarvis con Ollama en ejecución.

El [script de instalación para PowerShell](https://open-jarvis.github.io/OpenJarvis/getting-started/windows-native/#install) es una vía avanzada e independiente para el backend nativo, con otro directorio predeterminado. El comando de Bash no es para PowerShell nativo. Ninguno de los dos es obligatorio al instalar Desktop con el archivo `.exe`.

## Requisitos del servidor local

La [documentación oficial de OpenJarvis](https://open-jarvis.github.io/OpenJarvis/getting-started/windows-native/#windows-arm64-desktop) indica Git, uv, Rust y las herramientas de compilación de Visual Studio con C++ para el primer arranque de Desktop, incluido x64. Instala solo lo que te falte:

- [Git para Windows](https://git-scm.com/download/win) y [uv para Windows](https://docs.astral.sh/uv/getting-started/installation/).
- [Rustup](https://rustup.rs/): descarga **rustup-init.exe para Windows x64 (64 bits)**, no ARM64 ni el comando para WSL. Si aparece **Rust Visual C++ prerequisites**, elige **1) Quick install via the Visual Studio Community installer**. Espera a que termine y continúa con Rustup. Si no aparece esa pantalla, sigue con la instalación estándar.
- Si la opción Quick no está disponible y faltan las herramientas de C++, instala [Build Tools for Visual Studio](https://visualstudio.microsoft.com/downloads/) con **Desarrollo para el escritorio con C++**, las herramientas MSVC x64/x86 y el SDK de Windows. No necesitas el IDE completo con esta alternativa manual.

Cierra las terminales antiguas y comprueba las versiones en una ventana nueva de PowerShell:

```powershell
git --version
uv --version
cargo --version
```

## Comprobar el chat local

Selecciona el modelo local en OpenJarvis. Pídele una función en Python que sume importes por producto a partir de pares (producto, importe), con café 10, té 5 y café 7. Totales esperados: **café = 17, té = 5**. Ejecuta el código aparte para comprobarlo; una respuesta escrita no demuestra que se ejecutó.

Si la primera comprobación funciona, desconéctate de internet, abre un chat nuevo y cambia el último dato por café 9. Totales esperados: **café = 19, té = 5**. Vuelve a conectarte después. Si al reabrir la aplicación vuelve a seleccionar StarCoder2, elige Qwen de nuevo; este comportamiento se [reportó en la versión 1.0.5](https://github.com/open-jarvis/OpenJarvis/issues/1323).

## Errores encontrados en la prueba de Windows

### La configuración se queda en Inference Engine

Abre Ollama por separado y comprueba que el modelo responde. Vuelve a abrir OpenJarvis. Si se detiene en **API Server**, revisa el primer error antes de descargar el modelo otra vez. El [endpoint de estado local](http://127.0.0.1:8000/health), si el servidor usa la dirección predeterminada, solo verifica el servicio, no las respuestas del modelo.

### API Server no encuentra Cargo

Ejecuta `cargo --version` en un PowerShell nuevo. Si no encuentra el comando, instala Rustup x64 y los requisitos de C++ indicados arriba, y vuelve a abrir la aplicación. Si el registro ya dice `Built openjarvis-rust`, la extensión compiló en ese intento. Revisa el primer `error:` en vez de tomar el aviso genérico sobre Rust al final como la causa.

### uv sync rechaza markdown-it-py y después rich

El primer error fue con `markdown-it-py==4.0.0`: `Metadata field Name not found`. Cierra OpenJarvis. En PowerShell de Windows, ve a la carpeta indicada en `uv sync failed in ...`; debe contener `pyproject.toml`. Si indica la carpeta OpenJarvis de tu perfil de Windows, usa:

```powershell
Set-Location -LiteralPath "$env:USERPROFILE\OpenJarvis"
```

Si indica otra ruta, ábrela en el Explorador de archivos y escribe `powershell` en la barra de direcciones. Después ejecuta:

```powershell
uv cache clean markdown-it-py
uv sync --extra desktop --extra inference-cloud --extra inference-google --group desktop-native
```

El siguiente intento se detuvo en `rich==14.3.2` con `Header cannot start with a space`. Si aparece ese patrón, prueba a sincronizar una vez sin reutilizar la caché existente:

```powershell
uv sync --no-cache --extra desktop --extra inference-cloud --extra inference-google --group desktop-native
```

La [documentación de la caché de uv](https://docs.astral.sh/uv/concepts/cache/) indica que se usa una caché temporal sin borrar la anterior. Puede descargar dependencias de nuevo: comprueba el espacio libre. Si termina, vuelve a abrir OpenJarvis y prueba el chat local. Si falla, guarda el primer `error:`, el apartado `Caused by:` y la salida de `uv --version`. Los registros no confirman la causa ni el éxito del intento sin caché.

### El modelo responde despacio

Empieza por 2B. Si el equipo tiene margen, compáralo con [Qwen 3.5 4B](https://ollama.com/library/qwen3.5:4b) usando la misma pregunta en chats nuevos. Con el modelo cargado, `ollama ps` indica el uso de CPU y GPU en **PROCESSOR**. Revisa la [compatibilidad de GPU de Ollama](https://docs.ollama.com/gpu) antes de contar con aceleración.

**Confirmado en el registro:** se ejecutó el instalador y se compiló la extensión Rust. El registro no confirma que `uv sync` terminara ni que el chat local de OpenJarvis funcionara.
