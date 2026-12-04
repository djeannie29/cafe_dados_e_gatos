# Como usar o GiraVitrine

O GiraVitrine exibe ofertas e anúncios na TV. Você pode montar um painel para a sua loja, imobiliária ou para um cliente. Instale o APK na TV Box com Android 9 ou superior. A edição é pelo navegador do celular ou computador, na mesma rede privada.

## Instalar e montar seu primeiro painel

1. Abra o **APK** em **Downloads** ou no gerenciador de arquivos da TV Box. Escolha **Instalar** e depois **Abrir**. Para manter as ofertas de uma versão anterior, instale por cima. Veja o [passo a passo de instalação](README.md#instalar-na-tv-box).
2. Na TV, escolha **Editar pelo celular ou computador** e confirme em **Iniciar editor**.
3. No navegador, abra o endereço exibido na TV, digite o código e escolha **Conectar**.
4. Em **Identidade visual**, escolha **Nome na TV**, **Logomarca**, **Cor de destaque** e **Cor de fundo**. Em **Assinatura do painel**, você pode colocar o nome de quem presta o serviço.
5. Em **Lista de ofertas**, edite um exemplo ou clique em **Adicionar oferta**. Preencha **Nome** e **Preço em R$**. Se quiser, inclua **Descrição** de até 120 caracteres, foto e validade.
6. Se quiser usar sua própria arte de fundo, escolha **Modelo na TV → Meu modelo → Arte de fundo**. Envie um PNG ou JPEG de até 8 MB em **1920 × 1080** ou **1280 × 720**. Deixe espaço à esquerda para o nome e o preço.
7. Clique em **Salvar na TV** e confira a oferta na tela. Quando terminar, aperte **OK** em **Desligar editor** na TV. A marca e as ofertas continuam salvas e passam mesmo sem internet. Para editar novamente, aperte **OK** para mostrar o botão.

Uma imobiliária pode colocar **Apartamento no Centro** no nome e **2 quartos, 64 m², 1 vaga e varanda** na descrição. Uma padaria pode anunciar **Pão francês** com a própria logomarca e uma foto do produto.

## Trocar o ícone e o nome no menu da TV Box

O ícone, o banner e o nome que identificam o aplicativo no menu da TV Box fazem parte do APK. Para entregar um aplicativo com identidade própria também no menu, gere e assine um APK personalizado. O editor do painel permite trocar a marca que aparece nas ofertas sem gerar um novo APK.

- **Nome no menu** em `app/src/main/res/values/strings.xml`, no campo `app_name`.
- **Ícone quadrado** em `app/src/main/res/drawable/ic_tv.png`, com **192 × 192 pixels** no projeto atual.
- **Banner do Android TV** em `app/src/main/res/drawable/tv_banner.png`, com **320 × 180 pixels**.

Depois de personalizar esses arquivos, siga a seção de build do [guia de instalação](README.md#gerar-o-apk-a-partir-do-código). Use imagens da própria empresa ou autorizadas. Para instalar a versão personalizada ao lado do GiraVitrine, use um identificador de aplicativo próprio em `applicationId` no arquivo `app/build.gradle` e gere o APK pelo Android Studio. Para atualizar sua versão posteriormente, mantenha esse identificador e guarde sua chave de assinatura. [Guia de ícones do Android TV](https://developer.android.com/design/ui/tv/guides/system/tv-app-icon-guidelines)

## Copiar, modificar ou distribuir

Veja a [licença do GiraVitrine](LICENCA.md) para entender as condições para cópias e versões próprias.
