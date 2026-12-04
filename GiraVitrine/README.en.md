# GiraVitrine | Digital signage for TV Box

[Português](README.md) · [Español](README.es.md) · English

GiraVitrine is a free app from **Café com Dados & Gatos**. It turns a TV Box running **Android 9 or later** into a display for shop offers, property listings, and service ads. You edit the display in a browser on your phone or computer. The TV Box stores the content and plays it offline.

[Download GiraVitrine 0.5.1 for Android](https://github.com/djeannie29/cafe_dados_e_gatos/releases/download/giravitrine-v0.5.1/GiraVitrine.apk)

## Install and open the editor

1. Download **GiraVitrine.apk** in the TV Box browser, or copy it to the box with a USB drive. Open it and follow the Android installer prompts. If you're using a previous official test build, install over it to keep your listings.
2. Open **GiraVitrine**. There are three sample bakery offers. On the TV, select **Editar pelo celular ou computador** (Edit from a phone or computer), then **Iniciar editor** (Start editor). Press **OK** on the remote if the button is hidden.
3. Connect your phone or computer to the same private network. In your browser, enter the full address shown on the TV, beginning with `http://`. Enter the six-digit code and select **Conectar** (Connect).

The app and browser editor in version 0.5.1 use Portuguese. The steps below include the button and field names as they appear on screen.

## Create a display with your own branding

1. Under **Identidade visual** (Branding), set **Nome na TV** (Name on TV), **Logomarca** (Logo), **Cor de destaque** (Accent color), and **Cor de fundo** (Background color). **Assinatura do painel** (Display credit) is optional.
2. Select **Adicionar oferta** (Add listing), or edit an existing listing. Enter **Nome** (Name) and **Preço em R$** (Price in Brazilian reais). The price can be up to **R$ 9.999.999,99**. Add a photo, an expiry date, or a **Descrição** (Description) of up to 120 characters. For a property, try “2 bedrooms, 64 m², 1 parking space, balcony.”
3. Under **Modelo na TV** (TV layout), choose **Clássico** for a photo on the right, **Vitrine** for a photo on the left, or **Destaque** for a colored price banner. For a custom background, select **Meu modelo → Arte de fundo** (My layout → Background artwork). Upload a landscape **16:9 PNG or JPEG**, up to **8 MB**, at **1920 × 1080** or **1280 × 720**. Leave space on the left for the name and price, and at the top for branding.
4. Select **Salvar na TV** (Save to TV). The TV updates right away. To change how long each listing appears, go to **Exibição na TV → Tempo por oferta** (TV display → Time per listing), choose **3 to 60 seconds**, and save.
5. When you finish, select **Desligar editor** (Turn off editor) on the TV. Your saved content keeps playing. The app supports up to 12 listings. Turn off **Ativa** (Active) to hide a listing without deleting it.

Use the editor on a trusted private network. Its local HTTP connection is unencrypted. Close the editor between sessions and keep the router port closed.

## License and custom builds

The official APK is free. You can charge for installation, design, or support. The [MIT license](LICENSE) allows you to use, copy, modify, and distribute the software, including commercially, provided that the copyright and permission notices stay with copies or substantial portions. Channel branding and third-party images have separate permissions. [License notes in Portuguese](LICENCA.md)

To build your own APK, open this folder in Android Studio with Android SDK and Build-Tools 35 and JDK 17 or 21. On Linux, you can run `./scripts/build-apk.sh` with `ANDROID_HOME` set. Edit `app_name` in `app/src/main/res/values/strings.xml` to change the name in the TV Box menu. To install your own build alongside the official app, use your own application ID and sign with your own key. [Build details in Portuguese](README.md#gerar-o-apk-a-partir-do-código)
