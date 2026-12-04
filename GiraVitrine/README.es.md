# GiraVitrine | Pantalla de ofertas para TV Box

[Português](README.md) · Español · [English](README.en.md)

GiraVitrine es una aplicación gratuita del canal **Café com Dados & Gatos**. Convierte una TV Box con **Android 9 o posterior** en una pantalla para mostrar promociones de tiendas, anuncios inmobiliarios y servicios. Puedes editar el contenido desde el navegador del móvil o del ordenador. La TV Box guarda los anuncios y los muestra sin internet.

[Descargar GiraVitrine 0.5.1 para Android](https://github.com/djeannie29/cafe_dados_e_gatos/releases/download/giravitrine-v0.5.1/GiraVitrine.apk)

## Instalar y abrir el editor

1. Descarga **GiraVitrine.apk** desde el navegador de la TV Box o cópialo a la TV Box con una memoria USB. Ábrelo y sigue las instrucciones de Android. Si ya usas una versión de prueba oficial, instala la nueva encima de la anterior para conservar los anuncios.
2. Abre **GiraVitrine**. Verás tres promociones de ejemplo de una panadería. En el televisor, selecciona **Editar pelo celular ou computador** (Editar desde el móvil o el ordenador) y luego **Iniciar editor** (Iniciar el editor). Pulsa **OK** en el mando si el botón está oculto.
3. Conecta el móvil o el ordenador a la misma red privada. Abre en el navegador la dirección completa que aparece en el televisor, empezando por `http://`. Introduce el código de seis dígitos y selecciona **Conectar**.

La versión 0.5.1 tiene la interfaz de la aplicación y del editor en portugués. Esta guía indica los nombres de los botones y campos tal como aparecen en pantalla.

## Crear un panel con tu propia marca

1. En **Identidade visual** (Identidad visual), configura **Nome na TV** (Nombre en pantalla), **Logomarca** (Logotipo), **Cor de destaque** (Color de acento) y **Cor de fundo** (Color de fondo). **Assinatura do painel** (Firma del panel) es opcional.
2. Selecciona **Adicionar oferta** (Añadir anuncio) o edita un anuncio existente. Introduce **Nome** (Nombre) y **Preço em R$** (Precio en reales brasileños). El límite es **R$ 9.999.999,99**. Puedes añadir una foto, una fecha de caducidad o una **Descrição** (Descripción) de hasta 120 caracteres. Para un inmueble, por ejemplo, “2 habitaciones, 64 m², plaza de garaje y balcón”.
3. En **Modelo na TV** (Diseño en pantalla), elige **Clássico** para colocar la foto a la derecha, **Vitrine** para colocarla a la izquierda o **Destaque** para mostrar el precio sobre una franja de color. Si quieres usar tu propio fondo, selecciona **Meu modelo → Arte de fundo** (Mi diseño → Imagen de fondo). Sube un **PNG o JPEG horizontal en 16:9** de hasta **8 MB**, en **1920 × 1080** o **1280 × 720**. Deja espacio a la izquierda para el nombre y el precio, y arriba para la marca.
4. Selecciona **Salvar na TV** (Guardar en el televisor). El anuncio se actualiza al momento. Puedes cambiar la duración de cada anuncio en **Exibição na TV → Tempo por oferta** (Visualización en pantalla → Tiempo por anuncio). Elige entre **3 y 60 segundos** y guarda.
5. Cuando termines, selecciona **Desligar editor** (Cerrar el editor) en el televisor. Los anuncios guardados siguen mostrándose. Puedes guardar hasta 12 anuncios. Desactiva **Ativa** (Activo) para ocultar un anuncio sin eliminarlo.

Usa el editor en una red privada de confianza. La conexión HTTP local va sin cifrar. Cierra el editor entre sesiones y mantén cerrado el puerto del router.

## Licencia y versiones personalizadas

El APK oficial es gratuito. Puedes cobrar por la instalación, el diseño o el soporte. La [licencia MIT](LICENSE) permite usar, copiar, modificar y distribuir el software, incluso con fines comerciales, si conservas los avisos de derechos de autor y de licencia en las copias o partes sustanciales. La marca del canal y las imágenes de terceros tienen permisos propios. [Notas sobre la licencia en portugués](LICENCA.md)

Para generar tu propio APK, abre esta carpeta en Android Studio con Android SDK y Build-Tools 35 y JDK 17 o 21. En Linux, puedes ejecutar `./scripts/build-apk.sh` después de configurar `ANDROID_HOME`. Para cambiar el nombre que aparece en el menú de la TV Box, edita `app_name` en `app/src/main/res/values/strings.xml`. Si quieres instalar tu versión junto a la aplicación oficial, usa tu propio identificador de aplicación y firma con tu propia clave. [Más detalles sobre la compilación en portugués](README.md#gerar-o-apk-a-partir-do-código)
