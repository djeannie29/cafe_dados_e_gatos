# OpenJarvis no Windows: IA local, mais cliques e menos terminal

**Café com Dados & Gatos · Guia de instalação**

[Português](../portugues/install_windows_desktop.md) · [English](../english/install_windows_desktop.md) · [Español](../espa%C3%B1ol/install_windows_desktop.md)

Este guia usa o **OpenJarvis Desktop 1.0.5 no Windows x64**, sem WSL e sem Docker. O OpenJarvis é o aplicativo; o Ollama roda o modelo no computador. O teste local não precisa de chave de API. É necessária internet para baixar os instaladores, as dependências e o modelo.

Em **Configurações → Sistema → Sobre**, confira o **Tipo de sistema**. Use este guia se o processador for **x64**. O instalador ARM64 é outro arquivo. Confira também o espaço livre: o instalador do Desktop é só uma parte do que será baixado. O modelo, as ferramentas de compilação e o ambiente Python também ocupam espaço.

## Instalar o Ollama primeiro

- Abra a [página oficial do Ollama para Windows](https://ollama.com/download/windows), clique em **Download manually** e execute **OllamaSetup.exe**. Se já tiver o Ollama instalado no Windows, pule o download.
- Abra **Ollama** pelo menu **Iniciar** e mantenha-o em execução.
- No seletor de modelos do Ollama, procure **Qwen 3.5 2B** (`qwen3.5:2b`) e escolha a variante local, sem indicação de nuvem. Aguarde o download e envie uma mensagem simples para verificar se responde. O 2B é um ponto de partida mais leve, principalmente para teste no processador.

Se o modelo não aparecer no seletor, abra o **PowerShell do Windows**, rode o comando abaixo e envie uma mensagem no chat que abrir. Para sair do chat no terminal, digite `/bye`.

```powershell
ollama run qwen3.5:2b
```

## Instalar o OpenJarvis Desktop x64

- Abra a [release oficial do OpenJarvis Desktop 1.0.5](https://github.com/open-jarvis/OpenJarvis/releases/tag/desktop-v1.0.5).
- Em **Assets**, baixe **OpenJarvis_1.0.5_x64-setup.exe**. Abra o arquivo em **Downloads** e conclua a instalação. Para este caminho, não é preciso clonar o repositório nem executar o script de instalação.
- Antes da primeira abertura, confira os pré-requisitos do servidor local na seção abaixo. Depois, abra **OpenJarvis** pelo menu **Iniciar** e aguarde **Inference Engine**, **AI Model** e **API Server** concluírem.
- Selecione o **Qwen 3.5 2B** local no OpenJarvis. Se não aparecer, confirme que responde no Ollama e reabra o OpenJarvis com o Ollama em execução.

O [instalador em PowerShell `install.ps1`](https://open-jarvis.github.io/OpenJarvis/getting-started/windows-native/#install) é um caminho avançado separado para o backend nativo, com outro diretório padrão. O comando com `install.sh | bash` é para Bash, não para PowerShell. Nenhum deles é uma etapa obrigatória para instalar o Desktop pelo `.exe`.

## Preparar o servidor local: Git, uv, Rust e ferramentas de C++

A [documentação oficial do OpenJarvis](https://open-jarvis.github.io/OpenJarvis/getting-started/windows-native/#windows-arm64-desktop) lista Git, uv, Rust e Visual Studio Build Tools com C++ como pré-requisitos da primeira abertura do Desktop x64. Instale apenas o que estiver faltando:

- **Git:** baixe o instalador oficial do [Git para Windows](https://git-scm.com/download/win).
- **uv:** siga a [instalação oficial do uv para Windows](https://docs.astral.sh/uv/getting-started/installation/).
- **Rust para Windows x64:** abra o [site oficial do Rustup](https://rustup.rs/), baixe **`rustup-init.exe` para Windows x64 (64 bits)** e execute o arquivo. Para este guia, não escolha a versão ARM64 nem o comando do WSL.
- **Pré-requisitos do Visual Studio pelo Rustup:** se aparecer a tela **Rust Visual C++ prerequisites**, escolha **`1) Quick install via the Visual Studio Community installer`**. Essa opção instala os componentes de compilação que faltam. Deixe a instalação concluir e siga com o Rustup. Se o Rustup não mostrar essa tela, continue com a instalação padrão do Rust.
- **Alternativa manual para o C++:** se a opção Quick não estiver disponível e os componentes ainda estiverem faltando, abra a [página de downloads da Microsoft](https://visualstudio.microsoft.com/downloads/), baixe **Build Tools for Visual Studio** e marque **Desenvolvimento para desktop com C++**. Mantenha as ferramentas MSVC x64/x86 e o SDK do Windows selecionados. Não é preciso instalar a IDE completa por esse caminho.

Feche as janelas antigas do terminal. Em um PowerShell novo, os três comandos abaixo devem mostrar suas versões:

```powershell
git --version
uv --version
cargo --version
```

## Conferir se o chat local funciona

No chat do OpenJarvis, escolha o modelo local e cole:

> Escreva uma função Python que receba uma lista de pares (produto, valor) e some os valores por produto. Teste com café 10, chá 5 e café 7. Mostre o código e o resultado esperado.

O resultado esperado é **café = 17** e **chá = 5**. Para validar o código, execute-o separadamente: a resposta escrita pelo modelo não comprova a execução.

Para conferir o funcionamento offline, espere o primeiro teste passar e confira o nome do modelo selecionado. Desconecte a internet, abra uma conversa nova e mude o último valor para **café 9**. A soma esperada agora é **café = 19** e **chá = 5**. Reconecte a internet depois. Se o modelo voltar para StarCoder2 após reabrir o app, selecione o Qwen novamente antes do teste. Esse comportamento foi [relatado na versão 1.0.5](https://github.com/open-jarvis/OpenJarvis/issues/1323).

## Erros encontrados e como investigar

### A configuração para em `Inference Engine`

Abra o Ollama separadamente e confirme que o modelo local responde. Depois reabra o OpenJarvis. Se o Ollama funcionar e o OpenJarvis parar em **API Server**, confira o primeiro erro dessa etapa antes de baixar o modelo novamente. Se o backend já deveria estar no endereço padrão, [127.0.0.1:8000/health](http://127.0.0.1:8000/health) verifica apenas o serviço, não a resposta do modelo.

### `API Server: Could not find Rust's cargo command`

Abra um PowerShell novo e rode `cargo --version`. Se o comando não for encontrado, instale o Rust pelo [Rustup x64](https://rustup.rs/). Se aparecer a tela de pré-requisitos do Visual C++, escolha **`1) Quick install via the Visual Studio Community installer`**; a alternativa manual está na seção de pré-requisitos. Feche e reabra o aplicativo depois de instalar os pré-requisitos.

Se o log já mostrar `Built openjarvis-rust`, a extensão Rust compilou naquela tentativa. Uma mensagem genérica no fim do log sugerindo instalar Rust não substitui a primeira linha `error:`. Há um [relato separado sobre `E0463`/`async_trait`](https://github.com/open-jarvis/OpenJarvis/issues/1326); ele não é o mesmo erro de pacote descrito a seguir.

### `uv sync`: `markdown-it-py` inválido, `Metadata field Name not found`

Esse erro apareceu ao instalar `markdown-it-py==4.0.0`, **depois** de o log indicar a compilação de `openjarvis-rust`. A primeira tentativa é baixar uma cópia nova apenas desse pacote, sem apagar todo o cache nem a pasta do projeto. A [limpeza seletiva é documentada pelo uv](https://docs.astral.sh/uv/concepts/cache/#clearing-the-cache). Ela ainda não foi confirmada como solução neste teste, e o log não comprova que o cache foi a causa.

Feche o OpenJarvis. Use o **PowerShell do Windows**, não o WSL. Se a mensagem `uv sync failed in ...` apontar para a pasta `OpenJarvis` dentro do seu perfil, execute:

```powershell
Set-Location -LiteralPath "$env:USERPROFILE\OpenJarvis"
```

Se a mensagem apontar para outro lugar, abra **a pasta indicada no erro**, que deve conter `pyproject.toml`: cole o caminho na barra de endereços do Explorador, pressione Enter para entrar e depois digite `powershell` na mesma barra e pressione Enter. Só rode o próximo bloco quando o terminal estiver na pasta correta.

```powershell
uv cache clean markdown-it-py
uv sync --extra desktop --extra inference-cloud --extra inference-google --group desktop-native
```

Se o comando terminar sem erro, reabra o OpenJarvis e faça o teste do chat local. Se falhar, registre a primeira linha `error:` e o trecho `Caused by:`. Não apague o projeto nem reinstale o Rust só por esse erro.

### `uv sync`: o erro muda para `rich` depois da limpeza seletiva

Após limpar o cache de `markdown-it-py`, a sincronização deixou de apontar para esse pacote e parou em `rich==14.3.2`, com o erro `Header cannot start with a space`. A instalação ainda não havia terminado. Como a falha apareceu em dois pacotes, o próximo teste é rodar a sincronização uma vez sem reutilizar o cache antigo, em vez de limpar pacote por pacote.

Com o OpenJarvis fechado, ainda no **PowerShell do Windows** aberto na pasta do projeto, rode:

```powershell
uv sync --no-cache --extra desktop --extra inference-cloud --extra inference-google --group desktop-native
```

O [modo `--no-cache` do uv](https://docs.astral.sh/uv/concepts/cache/) usa um cache temporário e não apaga o antigo. Pode baixar várias dependências de novo, então confira o espaço livre no disco antes de executar. Se terminar sem erro, reabra o OpenJarvis e teste o chat local. Se falhar, guarde a primeira linha `error:`, o trecho `Caused by:` e a saída de `uv --version`. O resultado dessa tentativa ainda não foi confirmado.

### O modelo responde devagar

Comece pelo **2B**. Se houver margem de desempenho, compare com o [Qwen 3.5 4B](https://ollama.com/library/qwen3.5:4b), usando a mesma pergunta em conversas novas. Para verificar se o Ollama está usando CPU, GPU ou as duas, rode `ollama ps` em outro PowerShell enquanto o modelo estiver carregado e veja a coluna **PROCESSOR**. Consulte a [compatibilidade de GPU do Ollama](https://docs.ollama.com/gpu) antes de contar com aceleração.

**Estado do teste:** o instalador foi aberto e o log registrou a compilação da extensão Rust. A conclusão do `uv sync` e o chat local no OpenJarvis ainda não foram confirmados.
