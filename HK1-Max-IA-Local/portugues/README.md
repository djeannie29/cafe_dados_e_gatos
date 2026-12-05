# IA local na HK1 Max com Android

A HK1 Max executa o modelo na CPU, pelo Termux. O computador e o celular só abrem o chat no navegador. Não é necessário trocar o Android, instalar o Open WebUI ou baixar o modelo pelo Chrome.

**Resultado da gravação:** o **Liquid AI LFM2.5 350M** funcionou bem nesta HK1 Max e é o modelo recomendado para repetir a demonstração. O **Bonsai 1.7B** foi o primeiro teste: carregou e gerou texto, mas ficou lento demais para uso prático. Em uma resposta curta, o chat mostrou 18 tokens em cerca de 14 segundos de geração (1,21 token/s). Isso é uma medição pontual, não um benchmark.

## 1. Instalar e abrir o Termux na caixinha

Se o Termux já estiver instalado, apenas abra o aplicativo. Caso contrário, no navegador da caixinha abra a [página oficial do Termux no F-Droid](https://f-droid.org/packages/com.termux/). Em **Versões**, escolha **Baixar APK** do **Termux**, listado no F-Droid com **Tarek Sander** como autor (`com.termux`), não o botão que instala a loja F-Droid. Abra o APK e confirme a instalação. Se o Android pedir permissão para instalar pelo navegador ou gerenciador de arquivos, revogue-a depois de instalar.

## 2. Confirmar a arquitetura, atualizar e instalar o llama.cpp

No Termux, confirme a arquitetura:

```sh
dpkg --print-architecture
```

Nesta HK1 Max com Android 9, apareceu `aarch64`. Se o resultado for `arm`, este caminho com o pacote de 64 bits não se aplica.

Execute um comando por vez:

```sh
pkg update && pkg upgrade
pkg install llama-cpp
llama-server --version
```

Na gravação, o pacote do llama.cpp foi instalado antes da atualização completa e inicialmente deu `CANNOT LINK EXECUTABLE` com `__hash_memory`. Atualizar os pacotes do Termux resolveu; a versão exibida depois foi **1.1.1**. Se a atualização perguntar se deve substituir `openssl.cnf`, **Enter** aceita a opção padrão **N** e mantém a configuração atual. O comando `--version` só confere a instalação: ainda não liga o servidor.

## 3. Anotar o IP da caixinha

No Android, abra **Configurações → Rede e Internet** e veja os detalhes da conexão ativa, **Ethernet** ou **Wi-Fi**. Anote o IPv4. O PC e o celular devem estar na mesma rede local da caixinha. **Ainda não abra o IP no navegador:** primeiro é preciso iniciar o servidor no passo seguinte.

## 4. Primeiro teste: baixar e iniciar o Bonsai direto no Termux

No Termux da caixinha, com o prompt `$` na tela, rode a linha inteira:

```sh
llama-server -hf prism-ml/Bonsai-1.7B-gguf:Q1_0 --host 0.0.0.0 --port 9931 -c 1024 -ngl 0 -np 1
```

Na primeira execução, o comando baixa o modelo e depois abre o servidor. Deixe o Termux aberto e aguarde `model loaded` e `listening on`. O aviso de ausência de GPU não impede o teste pela CPU. **Para repetir a demonstração com o modelo recomendado, pule este teste e vá ao passo 6.**

## 5. Abrir o chat no navegador

Só depois de aparecer `listening on`, abra no navegador do PC ou do celular o **IP da caixinha + porta 9931**. Exemplo (troque pelo IP da sua caixinha):

```text
http://192.168.1.50:9931/
```

Se for testar no Chrome da própria caixinha, use `http://127.0.0.1:9931/`. Não acrescente `/v1` para abrir o chat. Não feche o Termux enquanto estiver usando a página.

## 6. Segundo teste: baixar e iniciar o Liquid AI LFM2.5 350M

Se o Bonsai ainda estiver rodando, volte ao Termux e pressione **Ctrl+C**. Quando o prompt `$` voltar, rode:

```sh
llama-server -hf LiquidAI/LFM2.5-350M-GGUF:Q4_K_M --host 0.0.0.0 --port 9931 -c 1024 -ngl 0 -np 1
```

O comando baixa o modelo na primeira execução e liga o servidor na mesma porta. Aguarde `listening on`, volte ao endereço do passo 5, atualize a página e abra uma conversa nova. Se pulou o Bonsai, basta abrir o endereço pela primeira vez.

**Este foi o modelo que funcionou bem na HK1 Max da gravação.** Para comparar com o Bonsai, use o mesmo pedido curto em conversas novas. Exemplo: “Responda em português, em uma frase: o que é um servidor local?”

## Se não abrir

- **O Termux mostra `>` no lugar de `$`:** o comando ficou incompleto. Pressione **Ctrl+C** e cole a linha inteira novamente.
- **O navegador diz “conexão recusada”:** volte ao Termux e confira se apareceu `listening on`. Use o endereço com `http://` e a porta que aparece no terminal.
- Use o chat apenas em rede local confiável. O comando não configura senha: **não redirecione a porta no roteador**.

Fontes: [Termux no F-Droid](https://f-droid.org/packages/com.termux/) · [Bonsai GGUF da Prism ML](https://huggingface.co/prism-ml/Bonsai-1.7B-gguf) · [LFM2.5 350M GGUF da Liquid AI](https://huggingface.co/LiquidAI/LFM2.5-350M-GGUF) · [llama.cpp](https://github.com/ggml-org/llama.cpp/blob/master/tools/server/README.md).
