# GiraVitrine | TV de Ofertas

![Capa do vídeo do GiraVitrine com uma TV Box e anúncios de pão, café e imóvel](capa-video.png)

*Capa do vídeo de demonstração. Na TV, o GiraVitrine exibe um anúncio por vez.*

[Português](#português) · [Español](#español) · [English](#english)

## Português

**GiraVitrine** é um app gratuito do canal **Café com Dados e Gatos**. Uma TV Box com Android 9 ou superior exibe ofertas e anúncios de comércios, imobiliárias e prestadores de serviço. Você muda o painel pelo navegador do celular ou computador e a TV mostra a mudança assim que você salva. O download e o uso são gratuitos, sem conta ou mensalidade. O painel funciona localmente no Android da caixa.

Versão **0.5.1**. [Baixar APK para a TV Box](https://github.com/djeannie29/cafe_dados_e_gatos/releases/download/giravitrine-v0.5.1/GiraVitrine.apk). Veja [Como usar o GiraVitrine](MARCA_PROPRIA.md) para montar um painel com a sua marca. Os resultados da versão estão em [Testes](TESTES.md).

### Instalar na TV Box

1. Baixe **GiraVitrine.apk** pelo link acima no navegador da TV Box. Se baixar pelo computador, copie o APK para um pendrive e conecte-o à caixinha.
2. Com o controle remoto, abra o **Gerenciador de arquivos** da caixa, localize o APK e selecione-o.
3. Se aparecer a opção **Configurações**, abra-a e ative **Permitir desta fonte** para esse gerenciador. Volte à instalação e escolha **Instalar**. Os nomes podem variar conforme o fabricante.
4. Toque em **Abrir**. Depois, você também encontra **GiraVitrine** na lista de apps. Se quiser desativar a permissão de instalação, volte às configurações do gerenciador.

Se já instalou o APK de teste anterior deste projeto, selecione **Atualizar** para instalar por cima e manter os dados. O app passa a aparecer como **GiraVitrine**. A atualização usa o mesmo identificador e a mesma assinatura de teste.

### Exibir as ofertas

Ao abrir, você verá três exemplos de padaria. A tela troca a oferta a cada oito segundos por padrão e fica acordada enquanto o painel está aberto. As setas esquerda e direita do controle passam as ofertas na hora.

O painel fica salvo na própria TV Box. Se reiniciar a caixa, abra **GiraVitrine** novamente para recuperar o painel. A exibição funciona sem conexão. Quando nenhuma oferta estiver ativa ou dentro da validade, você verá **Ofertas em breve**.

### Configurar a identidade visual e escolher um modelo

O APK é instalado só na TV Box. No celular ou computador, use o navegador para abrir o endereço mostrado pela caixa e digite o código de pareamento. O editor recebe arquivos JPEG ou PNG da galeria do celular ou de uma pasta do computador.

1. Em **Identidade visual**, preencha **Nome na TV**, escolha a **Logomarca** e toque em **Cor de destaque**. Essa cor aparece no preço e na barra de troca das ofertas. Em **Cor de fundo**, escolha a cor atrás das ofertas ou toque em **Usar fundo do modelo** para restaurar a aparência original. Em **Meu modelo**, a arte enviada ocupa o fundo. Um PNG transparente mantém a transparência. **Assinatura do painel** é opcional e pode conter o nome de quem presta o serviço.
2. No cartão de cada oferta, preencha **Nome** e **Preço em R$**. Se quiser, inclua uma **Descrição** de até 120 caracteres e adicione uma foto. O preço aceita até **R$ 9.999.999,99**.
3. Em **Modelo na TV**, selecione **Clássico** (foto à direita), **Vitrine** (foto à esquerda) ou **Destaque** (preço em faixa colorida). Cada oferta pode usar um modelo diferente. Para enviar uma arte, escolha **Meu modelo**.
4. Toque em **Salvar na TV**. Os arquivos ficam na caixa e aparecem no painel mesmo sem internet.

Para um imóvel, você pode usar **Apartamento no Centro** como nome e **2 quartos, 64 m², 1 vaga e varanda** como descrição. A descrição aparece abaixo do nome na TV. Deixe o campo em branco para exibir a oferta sem descrição.

### Mudar o tempo por oferta

No navegador, vá a **Exibição na TV**, informe o **Tempo por oferta** entre 3 e 60 segundos e toque em **Salvar na TV**. O tempo vale para todas as ofertas, fica salvo na caixa e continua funcionando sem internet.

### Preparar uma arte para Meu modelo

- No Canva ou em outro editor de imagens, crie uma tela horizontal **16:9**. Use **1920 × 1080** ou **1280 × 720 pixels**.
- Exporte em **PNG ou JPEG de até 8 MB**. O editor reduz o arquivo para guardar na TV Box e corrige pequenas diferenças na proporção. Se a arte estiver fora do formato, o aviso mostra as dimensões do arquivo enviado.
- Deixe a parte esquerda livre para o nome e o preço do produto. Se adicionar uma foto do produto em separado, ela aparece à direita. Deixe também espaço no topo para a logomarca e a assinatura.
- Em **Modelo na TV**, escolha **Meu modelo**, envie a arte e toque em **Salvar na TV**. A TV escurece um pouco o fundo para facilitar a leitura. Se quiser reutilizar a mesma arte em outra oferta, selecione o mesmo arquivo nela. Cada oferta mantém o próprio nome, preço e validade.

### Testar na sua caixa com o celular

1. Conecte o celular ou computador e a TV Box à mesma rede privada. A caixa pode estar no cabo de rede do mesmo roteador.
2. Na TV, aperte **OK** se o botão estiver oculto. Depois, selecione **Editar pelo celular ou computador**. No controle, o contorno marca o botão selecionado. Aperte **OK**, leia o aviso e confirme **Iniciar editor** com **OK**. Se usar mouse, o cursor vira uma mão sobre o botão.
3. No navegador do celular ou computador, digite o endereço completo que aparece na TV, começando por `http://`. Digite o código de seis dígitos que a TV mostra e toque em **Conectar**.
4. Em **Identidade visual**, preencha **Nome na TV**, escolha uma logomarca da galeria e, se quiser, escolha uma **Cor de fundo**. Encontre **Pão francês** e troque o preço de **12,90** para **9,90**. Se estiver atualizando, também pode usar uma oferta já cadastrada.
5. Toque em **Salvar na TV** e confira a logomarca e o preço mudando na tela. Se for gravar, enquadre o celular e a TV antes de salvar.
6. Na TV, selecione **Desligar editor**. Reinicie a TV Box e abra **GiraVitrine** de novo. Confira se nome, logomarca, cor e preço voltaram. Você também pode abrir o painel com a internet desconectada.

Você também pode adicionar ou excluir ofertas, mover cada uma para cima ou para baixo na fila e desligar **Ativa** para esconder uma oferta. Há espaço para até 12 ofertas. Adicione uma foto JPG ou PNG, se quiser. O navegador ajusta a foto para a tela. Em **Válida até**, escolha a data final ou deixe o campo vazio. A oferta vale até o fim do dia escolhido, conforme a data e a hora da TV Box.

Se o endereço não abrir, verifique se o dispositivo e a caixa estão na mesma rede. Redes de convidados podem bloquear a comunicação entre aparelhos.

### Desligar o editor

Ao abrir o GiraVitrine, o editor começa desligado. Se estiver aberto, selecione **Desligar editor** na TV e aperte **OK**. Você pode deixar a aba do navegador aberta. O botão e o endereço somem da TV, as ofertas continuam passando e o navegador avisa quando o editor fica indisponível. No OBS, a prévia HDMI só mostra a imagem. Use o controle da caixa ou um mouse ligado à própria caixa. Para trazer o botão de volta, aperte **OK** no controle ou clique na marca no canto superior esquerdo da TV com o mouse. Depois, escolha **Iniciar editor** para abrir uma nova sessão. O editor também fecha ao sair do painel, quando a conexão local usada muda ou depois de 15 minutos. A sessão pareada dura até 10 minutos, limitada pelo tempo restante do editor. Se o código ou a sessão tiver expirado, desligue e reabra o editor na TV para receber um código novo.

Use o editor apenas em Wi-Fi privado e confiável, como o da equipe. O HTTP local trafega sem criptografia. Evite Wi-Fi aberto ou compartilhado com clientes. Mantenha o editor fechado entre as edições e evite redirecionar a porta do roteador.

### Uso comercial e cobrança pelo serviço

A loja pode instalar e usar o app gratuito por conta própria. Quem presta serviços pode cobrar pela instalação, configuração da identidade visual, preparo das artes ou suporte. O nome e a logomarca escolhidos aparecem nas ofertas, com assinatura opcional e sem marca-d’água obrigatória.

### Redistribuição ou revenda do APK com outra marca

O nome, o ícone e o banner do menu da TV Box fazem parte do APK. Veja a [licença MIT do projeto](LICENCA.md) para copiar, modificar ou redistribuir o software.

### Gerar o APK a partir do código

Para trocar o nome provisório, edite `app_name` em `app/src/main/res/values/strings.xml`. O menu da caixa, o editor e o painel de demonstração usam esse recurso. A descrição vem de `app_description`. Mantenha o identificador do app e a assinatura de build para que o Android aceite a atualização sobre a versão instalada.

#### Com Android Studio

Abra a pasta do projeto em **File → Open**. Sincronize o projeto e aceite a instalação do SDK 35, se solicitada. Use **Build → Build Bundle(s) / APK(s) → Build APK(s)**. Quando o Android Studio mostrar o aviso de sucesso, selecione **Locate** para ver o APK.

O projeto usa Java, Android Gradle Plugin 8.9.2 e Gradle 8.11.1. O projeto inclui o Gradle Wrapper. Use JDK 17 ou 21.

#### Pelo terminal Linux

Com o JDK instalado, configure `ANDROID_HOME` para o SDK Android com a plataforma 35 e Build-Tools 35.0.0. Instale Bash, `zip` e `openssl`. Na pasta do projeto, execute:

```bash
./scripts/build-apk.sh
```

O script grava o APK em `app/build/`. Na primeira execução ele cria uma chave de teste privada em `~/.local/share/tv-de-ofertas/assinatura-teste/` (ou sob `XDG_DATA_HOME`). Guarde a chave usada se quiser atualizar a instalação de teste mantendo as ofertas. Outra assinatura exige uma instalação limpa para o mesmo identificador. O APK de teste tem assinatura própria e o ZIP de código-fonte pode ser compartilhado sem a chave.

---

## Español

GiraVitrine es una aplicación gratuita del canal **Café com Dados & Gatos**. Convierte una TV Box con **Android 9 o posterior** en una pantalla para mostrar promociones de tiendas, anuncios inmobiliarios y servicios. Puedes editar el contenido desde el navegador del móvil o del ordenador. La TV Box guarda los anuncios y los muestra sin internet.

[Descargar GiraVitrine 0.5.1 para Android](https://github.com/djeannie29/cafe_dados_e_gatos/releases/download/giravitrine-v0.5.1/GiraVitrine.apk)

### Instalar y abrir el editor

1. Descarga **GiraVitrine.apk** desde el navegador de la TV Box o cópialo a la TV Box con una memoria USB. Ábrelo y sigue las instrucciones de Android. Si ya usas una versión de prueba oficial, instala la nueva encima de la anterior para conservar los anuncios.
2. Abre **GiraVitrine**. Verás tres promociones de ejemplo de una panadería. En el televisor, selecciona **Editar pelo celular ou computador** (Editar desde el móvil o el ordenador) y luego **Iniciar editor** (Iniciar el editor). Pulsa **OK** en el mando si el botón está oculto.
3. Conecta el móvil o el ordenador a la misma red privada. Abre en el navegador la dirección completa que aparece en el televisor, empezando por `http://`. Introduce el código de seis dígitos y selecciona **Conectar**.

La versión 0.5.1 tiene la interfaz de la aplicación y del editor en portugués. Esta guía indica los nombres de los botones y campos tal como aparecen en pantalla.

### Crear un panel con tu propia marca

1. En **Identidade visual** (Identidad visual), configura **Nome na TV** (Nombre en pantalla), **Logomarca** (Logotipo), **Cor de destaque** (Color de acento) y **Cor de fundo** (Color de fondo). **Assinatura do painel** (Firma del panel) es opcional.
2. Selecciona **Adicionar oferta** (Añadir anuncio) o edita un anuncio existente. Introduce **Nome** (Nombre) y **Preço em R$** (Precio en reales brasileños). El límite es **R$ 9.999.999,99**. Puedes añadir una foto, una fecha de caducidad o una **Descrição** (Descripción) de hasta 120 caracteres. Para un inmueble, por ejemplo, “2 habitaciones, 64 m², plaza de garaje y balcón”.
3. En **Modelo na TV** (Diseño en pantalla), elige **Clássico** para colocar la foto a la derecha, **Vitrine** para colocarla a la izquierda o **Destaque** para mostrar el precio sobre una franja de color. Si quieres usar tu propio fondo, selecciona **Meu modelo → Arte de fundo** (Mi diseño → Imagen de fondo). Sube un **PNG o JPEG horizontal en 16:9** de hasta **8 MB**, en **1920 × 1080** o **1280 × 720**. Deja espacio a la izquierda para el nombre y el precio, y arriba para la marca.
4. Selecciona **Salvar na TV** (Guardar en el televisor). El anuncio se actualiza al momento. Puedes cambiar la duración de cada anuncio en **Exibição na TV → Tempo por oferta** (Visualización en pantalla → Tiempo por anuncio). Elige entre **3 y 60 segundos** y guarda.
5. Cuando termines, selecciona **Desligar editor** (Cerrar el editor) en el televisor. Los anuncios guardados siguen mostrándose. Puedes guardar hasta 12 anuncios. Desactiva **Ativa** (Activo) para ocultar un anuncio sin eliminarlo.

Usa el editor en una red privada de confianza. La conexión HTTP local va sin cifrar. Cierra el editor entre sesiones y mantén cerrado el puerto del router.

### Licencia y versiones personalizadas

El APK oficial es gratuito. Puedes cobrar por la instalación, el diseño o el soporte. La [licencia MIT](LICENSE) permite usar, copiar, modificar y distribuir el software, incluso con fines comerciales, si conservas los avisos de derechos de autor y de licencia en las copias o partes sustanciales. La marca del canal y las imágenes de terceros tienen permisos propios. [Notas sobre la licencia en portugués](LICENCA.md)

Para generar tu propio APK, abre esta carpeta en Android Studio con Android SDK y Build-Tools 35 y JDK 17 o 21. En Linux, puedes ejecutar `./scripts/build-apk.sh` después de configurar `ANDROID_HOME`. Para cambiar el nombre que aparece en el menú de la TV Box, edita `app_name` en `app/src/main/res/values/strings.xml`. Si quieres instalar tu versión junto a la aplicación oficial, usa tu propio identificador de aplicación y firma con tu propia clave. [Más detalles sobre la compilación en portugués](#gerar-o-apk-a-partir-do-código)

---

## English

GiraVitrine is a free app from **Café com Dados & Gatos**. It turns a TV Box running **Android 9 or later** into a display for shop offers, property listings, and service ads. You edit the display in a browser on your phone or computer. The TV Box stores the content and plays it offline.

[Download GiraVitrine 0.5.1 for Android](https://github.com/djeannie29/cafe_dados_e_gatos/releases/download/giravitrine-v0.5.1/GiraVitrine.apk)

### Install and open the editor

1. Download **GiraVitrine.apk** in the TV Box browser, or copy it to the box with a USB drive. Open it and follow the Android installer prompts. If you're using a previous official test build, install over it to keep your listings.
2. Open **GiraVitrine**. There are three sample bakery offers. On the TV, select **Editar pelo celular ou computador** (Edit from a phone or computer), then **Iniciar editor** (Start editor). Press **OK** on the remote if the button is hidden.
3. Connect your phone or computer to the same private network. In your browser, enter the full address shown on the TV, beginning with `http://`. Enter the six-digit code and select **Conectar** (Connect).

The app and browser editor in version 0.5.1 use Portuguese. The steps below include the button and field names as they appear on screen.

### Create a display with your own branding

1. Under **Identidade visual** (Branding), set **Nome na TV** (Name on TV), **Logomarca** (Logo), **Cor de destaque** (Accent color), and **Cor de fundo** (Background color). **Assinatura do painel** (Display credit) is optional.
2. Select **Adicionar oferta** (Add listing), or edit an existing listing. Enter **Nome** (Name) and **Preço em R$** (Price in Brazilian reais). The price can be up to **R$ 9.999.999,99**. Add a photo, an expiry date, or a **Descrição** (Description) of up to 120 characters. For a property, try “2 bedrooms, 64 m², 1 parking space, balcony.”
3. Under **Modelo na TV** (TV layout), choose **Clássico** for a photo on the right, **Vitrine** for a photo on the left, or **Destaque** for a colored price banner. For a custom background, select **Meu modelo → Arte de fundo** (My layout → Background artwork). Upload a landscape **16:9 PNG or JPEG**, up to **8 MB**, at **1920 × 1080** or **1280 × 720**. Leave space on the left for the name and price, and at the top for branding.
4. Select **Salvar na TV** (Save to TV). The TV updates right away. To change how long each listing appears, go to **Exibição na TV → Tempo por oferta** (TV display → Time per listing), choose **3 to 60 seconds**, and save.
5. When you finish, select **Desligar editor** (Turn off editor) on the TV. Your saved content keeps playing. The app supports up to 12 listings. Turn off **Ativa** (Active) to hide a listing without deleting it.

Use the editor on a trusted private network. Its local HTTP connection is unencrypted. Close the editor between sessions and keep the router port closed.

### License and custom builds

The official APK is free. You can charge for installation, design, or support. The [MIT license](LICENSE) allows you to use, copy, modify, and distribute the software, including commercially, provided that the copyright and permission notices stay with copies or substantial portions. Channel branding and third-party images have separate permissions. [License notes in Portuguese](LICENCA.md)

To build your own APK, open this folder in Android Studio with Android SDK and Build-Tools 35 and JDK 17 or 21. On Linux, you can run `./scripts/build-apk.sh` with `ANDROID_HOME` set. Edit `app_name` in `app/src/main/res/values/strings.xml` to change the name in the TV Box menu. To install your own build alongside the official app, use your own application ID and sign with your own key. [Build details in Portuguese](#gerar-o-apk-a-partir-do-código)
