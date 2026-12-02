# Recursos de terceros

[Guía del repositorio](GUIA_REPOSITORIO.md)

## Escudo de Millonarios FC

- Fuente: [sitio oficial de Millonarios FC](https://millonarios.com.co/), imagen enlazada en su cabecera.
- Archivo de origen: https://millonarios.com.co/wp-content/uploads/2024/08/logo2.png
- Consulta: 25 de octubre de 2026.
- Archivo local: `launcher/app/src/main/res/drawable-nodpi/millonarios_crest.png`.
- SHA256: `4b6a518dec7e8d1aefc9af63f471087ca022ee9221af8be2daf7a093c0da90e4`.
- Uso: identificar al club en la tarjeta informativa personal, con proporciones conservadas. Imagen local, sin seguimiento ni actualización remota.

El escudo y las marcas pertenecen a sus titulares; no se declaran bajo la licencia MIT del código ni se afirma afiliación oficial. Los iconos de las apps se obtienen de las apps instaladas. El video aportado por el propietario y el código upstream conservan la atribución y condiciones descritas en README y UPSTREAM-LICENSE.

## Escudos de los rivales

Desde la versión 3.1.0 se consulta el CDN de escudos enlazado por la agenda pública de DataFactory: `https://1287719000.rsc.cdn77.org/escudos/<ID>.gif`. Solo se admite un identificador numérico del equipo local o visitante del encuentro; no se aceptan URLs arbitrarias. Se descarga una imagen del rival en segundo plano y se conserva una sola imagen en caché privada con su ID. Es una conexión pública sin cuentas ni cookies; el servidor puede ver la IP pública y los datos normales de la petición.

No se incluyen estos escudos rivales en el APK ni se suben sus descargas o capturas a GitHub. Las marcas y derechos siguen perteneciendo a cada club; este mecanismo no establece una licencia de redistribución ni afiliación oficial. Si no se obtiene una imagen fiable, la tarjeta mantiene el nombre y omite ese escudo.

## Video y alcance de la publicación

El video de opción 3 fue aportado por el propietario y convertido a una copia 720p sin audio ni metadatos personales; el fotograma proviene de ese video. No se ha documentado una licencia de redistribución general del clip ni del escudo. No se afirma que sean de dominio público o que la MIT de la base los cubra. La atribución identifica procedencia, no sustituye permiso.

Antes de distribuir ampliamente, verificar autorizaciones o reemplazar estos recursos por material propio o con licencia adecuada; otra opción requiere adaptar el proyecto para que cada usuario aporte recursos locales. Este cambio documental no retira recursos ni altera el TV. Ver [Advertencias](ADVERTENCIAS_Y_RESPONSABILIDAD.md), [Créditos](CREDITOS_Y_LICENCIAS.md) y [licencia upstream](../UPSTREAM-LICENSE).
