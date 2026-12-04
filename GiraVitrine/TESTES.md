# Testes do GiraVitrine

## Importação de artes na versão 0.5.1

No Chromium conectado ao emulador Android TV 9, importei e salvei artes de 1280 × 720 e 1920 × 1080, além de uma prévia de 1672 × 941. O editor ajustou a prévia para 16:9. Um PNG de 1920 × 1080 com muito detalhe foi reduzido a 960 × 540 e salvo na TV. Uma imagem de 1720 × 1080 foi rejeitada com um aviso que mostrou suas dimensões.

## Descrição e preço de imóveis na versão 0.5.0

No emulador Android TV 9, salvei uma descrição com área, quartos e vaga e um preço de R$ 450.000,00. A TV atualizou a oferta durante a edição e recuperou o conteúdo ao reiniciar sem internet. A API recusou uma descrição com 121 caracteres. Conferi também a leitura do texto e do preço máximo de R$ 9.999.999,99 ao lado de uma foto, com o editor aberto.

Em um teste do editor no Chromium com tela de celular, um registro antigo foi exibido com a descrição vazia. O campo pôde ser preenchido e limpo, e os preços formatados em reais foram enviados corretamente. A instalação desta versão na TV Box física ainda não foi testada.

## Desligar com o navegador aberto na versão 0.4.5

No emulador Android TV 9, pareei o Chromium e deixei a aba do editor aberta. Repeti o teste com **OK** do controle e com o clique do mouse. Nos dois casos, a TV escondeu o botão e o endereço. O navegador mostrou **Editor indisponível** e desativou **Salvar na TV**. Falta repetir o teste com o controle da TV Box física.

## Botão oculto na versão 0.4.4

No Android TV 9, o toque em **Desligar editor** encerrou o acesso pela rede. Repetir o toque no mesmo ponto e tocar no meio da TV manteve o botão oculto. O clique na marca no canto esquerdo e o **OK** do controle revelaram o botão novamente. O painel salvo permaneceu no aparelho.

## Tempo por oferta na versão 0.4.3

No Android TV 9, configurei três segundos por oferta e observei a troca no painel. O tempo permaneceu salvo depois de reabrir o app, junto com as ofertas e a identidade anteriores. A API rejeitou dois segundos e o navegador rejeitou 61 segundos. Depois do teste, restaurei o tempo da demonstração.

## Controle e mouse na versão 0.4.2

No Android TV 9, a cor do botão mudou enquanto ele estava pressionado. A opção **Desligar editor** encerrou o acesso pela rede e retirou o botão, o endereço e o código da TV. A oferta permaneceu no painel depois de reabrir o app, com o botão ainda oculto. O **OK** do controle e o clique em uma área livre mostraram o botão novamente.

## Correções da versão 0.4.1

A versão 0.4.1 foi instalada por cima no mesmo emulador Android TV 9, preservando a identidade e a fotografia da oferta de demonstração. O preço de R$ 12,90 ficou inteiro ao lado da foto. Também conferi R$ 9.999,99, com o editor aberto. Pelo navegador, apliquei um fundo claro, conferi o contraste na TV e usei **Usar fundo do modelo** para restaurar o fundo anterior.

## Testes gerais da versão 0.4.0

A validação foi feita em 30 de novembro de 2026 com a imagem oficial **Android TV 9, API 28, x86, revisão 10**, em tela de 1280 × 720. O emulador ficou em uma rede isolada do Linux, com interface de loopback e sem saída para a internet. A rede virtual interna do emulador permitiu acessar o editor durante o teste. O APK passou na verificação de assinatura para a API 28 e foi instalado com ADB.

## Abertura e rotação

O app foi reconhecido pelo lançador de TV. A captura de 720p mostrou o painel em tela cheia e em paisagem, com um preço grande por vez. A troca funcionou pelo D-pad e automaticamente entre as três ofertas.

## Atualização pela rede local

O preço do pão passou de R$ 12,90 para R$ 9,90 na TV sem pressionar o controle após o salvamento. O Chromium em perfil de celular pareou com a TV, mudou o preço e adicionou, reordenou e desativou uma oferta com foto e validade. O recarregamento recuperou os dados salvos. A API aceitou o PNG e o armazenou como JPEG. Conteúdo de imagem inválido e revisão antiga foram rejeitados.

## Modelos e identidade do comércio

Pelo editor, testado no Chromium em perfis de celular e computador, foi possível carregar uma logomarca PNG transparente, uma foto de produto e escolher o modelo por oferta. O Chromium preservou a transparência da logo após recarregar. A TV apresentou **Vitrine** com a foto à esquerda e **Destaque** com o preço na faixa colorida. A identidade e a seleção dos modelos foram recuperadas ao reabrir o app.

## Assinatura e modelo próprio

O Chromium em perfis de celular e computador salvou a assinatura **Estúdio Vale**, uma arte JPEG 16:9 e a foto do produto. A TV mostrou a arte atrás da oferta e exibiu o novo nome, o preço e a logomarca. O navegador restaurou a assinatura e a arte ao recarregar. Tentativas com a arte ausente ou fora da proporção esperada foram rejeitadas. Após reiniciar o Android, a configuração e o arquivo de arte continuaram no painel. Salvar a assinatura em branco ocultou o texto na TV.

## GiraVitrine e identidade visual

O APK declarou no menu e o editor exibiu o nome **GiraVitrine**. O navegador exibiu **TV de Ofertas** como descrição. No Chromium em perfis de celular e computador, o nome na TV, a logomarca e o destaque verde foram salvos com o preço de **R$ 9,90**. As capturas de 720p confirmaram a marca e a cor em **Destaque** e **Meu modelo**.

## Atualização do APK

A atualização do APK 0.3.0 para GiraVitrine 0.4.0 foi instalada por cima com o mesmo identificador. Nome na TV, logo, assinatura, arte e preço personalizado continuaram salvos. O painel anterior recebeu a cor padrão até uma nova escolha.

## Persistência

Depois de reiniciar o Android e abrir o app, o painel recuperou o preço de R$ 9,90 e a seleção das ofertas ativas. O teste também comprovou a persistência do nome na TV, da logomarca, da assinatura e da cor.

## Oferta vencida

A oferta vencida saiu da rotação. Com todas as ofertas vencidas ou desativadas, a TV mostrou **Ofertas em breve** sem preço.

## Pareamento

Leitura e escrita do painel foram recusadas sem sessão. Origem e nome de host diferentes do endereço da TV também foram rejeitados. O código correto abriu uma sessão com cookie protegido. Após oito tentativas erradas, o editor bloqueou novas tentativas até ser reaberto. **Desligar editor** interrompeu o acesso.

## Funcionamento sem internet

O painel abriu, exibiu e recuperou as ofertas sem saída para a internet. O editor recebeu a atualização pela rede virtual local isolada.

## Validação na TV Box

A instalação pelo gerenciador de arquivos e o comportamento do controle e da rede da sua TV Box ficam pendentes até o teste no aparelho. O tempo total de expiração da sessão e o tempo de tela acordada foram conferidos na implementação, sem ensaio cronometrado até o limite.

## Repetir no emulador

Crie um dispositivo virtual Android TV com Android 9, instale o APK de teste e execute `python3 tests/android9_smoke.py --serial emulator-5556 --host-port 17861`. Ajuste o identificador mostrado em `adb devices`. O teste apaga os dados do painel no emulador e reinicia o Android.

Se a leitura de tela do Android 9 for instável, gere o leitor com `./tests/build-probe.sh`, instale `app/build/leitor-testes.apk` em um emulador descartável e acrescente `--probe` ao comando. O leitor é usado apenas pelos testes. A opção `--check-offline` verifica se o teste foi iniciado no mesmo isolamento de rede do emulador, com apenas loopback.
