# Tarjeta deportiva y fecha — 1 de diciembre de 2026

[Guía del repositorio](GUIA_REPOSITORIO.md) · [Manual](MANUAL_USUARIO.md) · [Checklist](CHECKLIST_VALIDACION.md)

## Cambios

- Recuadro de 300 × 86 dp; escudos de 60 dp de ancho, margen lateral y texto centrado. El local aparece a la izquierda y el visitante a la derecha.
- Competición, fase y edición del próximo encuentro obtenidas de la agenda; se elimina el sufijo «Agenda del club» del texto normal.
- Fecha española del inicio con año; formato del salvapantallas independiente.
- Actualización instalada conservando preferencias, fondo, apps y el servicio HOME autorizado. No se modifica firmware ni se añaden permisos Android.

## Fuentes y límites

La agenda pública de DataFactory enlazada por el club proporciona nombres, IDs, horario, título y fase. Su horario declarado UTC−3 se convierte a Colombia (UTC−5). Para la liga colombiana con edición identificada, «Grupo A/B - Fecha N» se interpreta como cuadrangulares. Se reconocen también final, semifinales, cuartos y octavos cuando la fuente los indica. Fuera de esos formatos se conserva el título disponible o se indica falta de confirmación; no se deducen fases por la fecha ni se inventa una edición.

La etiqueta del encuentro América–Millonarios de esta fecha se contrastó con la [programación de DIMAYOR de las fechas 3 y 4 de cuadrangulares semifinales](https://dimayor.com.co/wp-content/uploads/2026/11/PROG-CUAD-LIGA-BETPLAY-DIMAYOR-II-2026-V48.pdf). Esa comprobación respalda el formato observado; no garantiza que el proveedor mantenga su estructura para futuros torneos.

El siguiente cambio de competición se reflejará después de una consulta válida. Caché de seis horas, reintento mínimo de treinta minutos ante fallo y una comprobación al comenzar el partido mostrado. Solo hay una tarea diferida mientras el inicio está visible; no se crea un servicio permanente. No ofrece resultados en vivo ni garantiza reprogramaciones inmediatas.

El escudo rival se obtiene por HTTPS de `1287719000.rsc.cdn77.org/escudos/<ID>.gif`, con ID numérico validado, sin aceptar URLs arbitrarias de la página ni redirecciones. Límite de 128 KiB, dimensiones máximas 512 × 512 y decodificación reducida fuera del hilo de interfaz. Se conserva una imagen con su ID en preferencias privadas; no se comparte una imagen entre equipos distintos. Si falta, se mantiene el texto y se omite ese escudo.

## Privacidad y recursos

No usa cuentas Google, contraseñas, claves ni cookies. El proveedor y su CDN pueden recibir los datos normales de una conexión de red, incluida la IP pública. Los escudos, nombres y marcas pertenecen a sus titulares; no están cubiertos automáticamente por la licencia del código. El escudo rival descargado no se incorpora al repositorio ni al APK. Consulta [recursos de terceros](RECURSOS_TERCEROS.md).

El APK anterior y las capturas se conservan solo localmente. Esa copia de aplicación no equivale a una imagen del firmware ni a un respaldo de sus datos privados. La copia original cifrada continúa fuera de GitHub. Para volver a Google TV, consulta [recuperación](RECUPERACION.md). Para volver al código anterior sin borrar datos, se necesita una compilación con la misma firma y un versionCode superior; no desinstalar ni limpiar almacenamiento como método de reversión.

## Verificaciones

Los resultados de pruebas, compilación y comprobación en TV se registran en [Validaciones](VALIDACIONES.md). La revisión breve no sustituye el ensayo prolongado ni las pruebas físicas de HDMI, TDT, voz, mando y salvapantallas.
