# GiraVitrine | TV de Ofertas

Português · [Español](README.es.md) · [English](README.en.md)

**GiraVitrine** é um app gratuito do canal **Café com Dados e Gatos**. Uma TV Box com Android 9 ou superior exibe ofertas e anúncios de comércios, imobiliárias e prestadores de serviço. Você muda o painel pelo navegador do celular ou computador e a TV mostra a mudança assim que você salva. O download e o uso são gratuitos, sem conta ou mensalidade. O painel funciona localmente no Android da caixa.

Versão **0.5.1**. [Baixar APK para a TV Box](https://github.com/djeannie29/cafe_dados_e_gatos/releases/download/giravitrine-v0.5.1/GiraVitrine.apk). Veja [Como usar o GiraVitrine](MARCA_PROPRIA.md) para montar um painel com a sua marca. Os resultados da versão estão em [Testes](TESTES.md).

## Instalar na TV Box

1. Baixe **GiraVitrine.apk** pelo link acima no navegador da TV Box. Se baixar pelo computador, copie o APK para um pendrive e conecte-o à caixinha.
2. Com o controle remoto, abra o **Gerenciador de arquivos** da caixa, localize o APK e selecione-o.
3. Se aparecer a opção **Configurações**, abra-a e ative **Permitir desta fonte** para esse gerenciador. Volte à instalação e escolha **Instalar**. Os nomes podem variar conforme o fabricante.
4. Toque em **Abrir**. Depois, você também encontra **GiraVitrine** na lista de apps. Se quiser desativar a permissão de instalação, volte às configurações do gerenciador.

Se já instalou o APK de teste anterior deste projeto, selecione **Atualizar** para instalar por cima e manter os dados. O app passa a aparecer como **GiraVitrine**. A atualização usa o mesmo identificador e a mesma assinatura de teste.

## Exibir as ofertas

Ao abrir, você verá três exemplos de padaria. A tela troca a oferta a cada oito segundos por padrão e fica acordada enquanto o painel está aberto. As setas esquerda e direita do controle passam as ofertas na hora.

O painel fica salvo na própria TV Box. Se reiniciar a caixa, abra **GiraVitrine** novamente para recuperar o painel. A exibição funciona sem conexão. Quando nenhuma oferta estiver ativa ou dentro da validade, você verá **Ofertas em breve**.

## Configurar a identidade visual e escolher um modelo

O APK é instalado só na TV Box. No celular ou computador, use o navegador para abrir o endereço mostrado pela caixa e digite o código de pareamento. O editor recebe arquivos JPEG ou PNG da galeria do celular ou de uma pasta do computador.

1. Em **Identidade visual**, preencha **Nome na TV**, escolha a **Logomarca** e toque em **Cor de destaque**. Essa cor aparece no preço e na barra de troca das ofertas. Em **Cor de fundo**, escolha a cor atrás das ofertas ou toque em **Usar fundo do modelo** para restaurar a aparência original. Em **Meu modelo**, a arte enviada ocupa o fundo. Um PNG transparente mantém a transparência. **Assinatura do painel** é opcional e pode conter o nome de quem presta o serviço.
2. No cartão de cada oferta, preencha **Nome** e **Preço em R$**. Se quiser, inclua uma **Descrição** de até 120 caracteres e adicione uma foto. O preço aceita até **R$ 9.999.999,99**.
3. Em **Modelo na TV**, selecione **Clássico** (foto à direita), **Vitrine** (foto à esquerda) ou **Destaque** (preço em faixa colorida). Cada oferta pode usar um modelo diferente. Para enviar uma arte, escolha **Meu modelo**.
4. Toque em **Salvar na TV**. Os arquivos ficam na caixa e aparecem no painel mesmo sem internet.

Para um imóvel, você pode usar **Apartamento no Centro** como nome e **2 quartos, 64 m², 1 vaga e varanda** como descrição. A descrição aparece abaixo do nome na TV. Deixe o campo em branco para exibir a oferta sem descrição.

## Mudar o tempo por oferta

No navegador, vá a **Exibição na TV**, informe o **Tempo por oferta** entre 3 e 60 segundos e toque em **Salvar na TV**. O tempo vale para todas as ofertas, fica salvo na caixa e continua funcionando sem internet.

## Preparar uma arte para Meu modelo

- No Canva ou em outro editor de imagens, crie uma tela horizontal **16:9**. Use **1920 × 1080** ou **1280 × 720 pixels**.
- Exporte em **PNG ou JPEG de até 8 MB**. O editor reduz o arquivo para guardar na TV Box e corrige pequenas diferenças na proporção. Se a arte estiver fora do formato, o aviso mostra as dimensões do arquivo enviado.
- Deixe a parte esquerda livre para o nome e o preço do produto. Se adicionar uma foto do produto em separado, ela aparece à direita. Deixe também espaço no topo para a logomarca e a assinatura.
- Em **Modelo na TV**, escolha **Meu modelo**, envie a arte e toque em **Salvar na TV**. A TV escurece um pouco o fundo para facilitar a leitura. Se quiser reutilizar a mesma arte em outra oferta, selecione o mesmo arquivo nela. Cada oferta mantém o próprio nome, preço e validade.

## Testar na sua caixa com o celular

1. Conecte o celular ou computador e a TV Box à mesma rede privada. A caixa pode estar no cabo de rede do mesmo roteador.
2. Na TV, aperte **OK** se o botão estiver oculto. Depois, selecione **Editar pelo celular ou computador**. No controle, o contorno marca o botão selecionado. Aperte **OK**, leia o aviso e confirme **Iniciar editor** com **OK**. Se usar mouse, o cursor vira uma mão sobre o botão.
3. No navegador do celular ou computador, digite o endereço completo que aparece na TV, começando por `http://`. Digite o código de seis dígitos que a TV mostra e toque em **Conectar**.
4. Em **Identidade visual**, preencha **Nome na TV**, escolha uma logomarca da galeria e, se quiser, escolha uma **Cor de fundo**. Encontre **Pão francês** e troque o preço de **12,90** para **9,90**. Se estiver atualizando, também pode usar uma oferta já cadastrada.
5. Toque em **Salvar na TV** e confira a logomarca e o preço mudando na tela. Se for gravar, enquadre o celular e a TV antes de salvar.
6. Na TV, selecione **Desligar editor**. Reinicie a TV Box e abra **GiraVitrine** de novo. Confira se nome, logomarca, cor e preço voltaram. Você também pode abrir o painel com a internet desconectada.

Você também pode adicionar ou excluir ofertas, mover cada uma para cima ou para baixo na fila e desligar **Ativa** para esconder uma oferta. Há espaço para até 12 ofertas. Adicione uma foto JPG ou PNG, se quiser. O navegador ajusta a foto para a tela. Em **Válida até**, escolha a data final ou deixe o campo vazio. A oferta vale até o fim do dia escolhido, conforme a data e a hora da TV Box.

Se o endereço não abrir, verifique se o dispositivo e a caixa estão na mesma rede. Redes de convidados podem bloquear a comunicação entre aparelhos.

## Desligar o editor

Ao abrir o GiraVitrine, o editor começa desligado. Se estiver aberto, selecione **Desligar editor** na TV e aperte **OK**. Você pode deixar a aba do navegador aberta. O botão e o endereço somem da TV, as ofertas continuam passando e o navegador avisa quando o editor fica indisponível. No OBS, a prévia HDMI só mostra a imagem. Use o controle da caixa ou um mouse ligado à própria caixa. Para trazer o botão de volta, aperte **OK** no controle ou clique na marca no canto superior esquerdo da TV com o mouse. Depois, escolha **Iniciar editor** para abrir uma nova sessão. O editor também fecha ao sair do painel, quando a conexão local usada muda ou depois de 15 minutos. A sessão pareada dura até 10 minutos, limitada pelo tempo restante do editor. Se o código ou a sessão tiver expirado, desligue e reabra o editor na TV para receber um código novo.

Use o editor apenas em Wi-Fi privado e confiável, como o da equipe. O HTTP local trafega sem criptografia. Evite Wi-Fi aberto ou compartilhado com clientes. Mantenha o editor fechado entre as edições e evite redirecionar a porta do roteador.

## Uso comercial e cobrança pelo serviço

A loja pode instalar e usar o app gratuito por conta própria. Quem presta serviços pode cobrar pela instalação, configuração da identidade visual, preparo das artes ou suporte. O nome e a logomarca escolhidos aparecem nas ofertas, com assinatura opcional e sem marca-d’água obrigatória.

## Redistribuição ou revenda do APK com outra marca

O nome, o ícone e o banner do menu da TV Box fazem parte do APK. Veja a [licença MIT do projeto](LICENCA.md) para copiar, modificar ou redistribuir o software.

## Gerar o APK a partir do código

Para trocar o nome provisório, edite `app_name` em `app/src/main/res/values/strings.xml`. O menu da caixa, o editor e o painel de demonstração usam esse recurso. A descrição vem de `app_description`. Mantenha o identificador do app e a assinatura de build para que o Android aceite a atualização sobre a versão instalada.

### Com Android Studio

Abra a pasta do projeto em **File → Open**. Sincronize o projeto e aceite a instalação do SDK 35, se solicitada. Use **Build → Build Bundle(s) / APK(s) → Build APK(s)**. Quando o Android Studio mostrar o aviso de sucesso, selecione **Locate** para ver o APK.

O projeto usa Java, Android Gradle Plugin 8.9.2 e Gradle 8.11.1. O projeto inclui o Gradle Wrapper. Use JDK 17 ou 21.

### Pelo terminal Linux

Com o JDK instalado, configure `ANDROID_HOME` para o SDK Android com a plataforma 35 e Build-Tools 35.0.0. Instale Bash, `zip` e `openssl`. Na pasta do projeto, execute:

```bash
./scripts/build-apk.sh
```

O script grava o APK em `app/build/`. Na primeira execução ele cria uma chave de teste privada em `~/.local/share/tv-de-ofertas/assinatura-teste/` (ou sob `XDG_DATA_HOME`). Guarde a chave usada se quiser atualizar a instalação de teste mantendo as ofertas. Outra assinatura exige uma instalação limpa para o mesmo identificador. O APK de teste tem assinatura própria e o ZIP de código-fonte pode ser compartilhado sem a chave.
