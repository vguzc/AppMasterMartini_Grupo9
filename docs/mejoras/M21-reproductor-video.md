# M21 — Videos verticales y horizontales, y pantalla completa

## Contexto
`ui/components/MartiniVideoPlayer.kt` usa `RESIZE_MODE_ZOOM`, que recorta el video para llenar el contenedor: un video vertical en un contenedor horizontal (o al revés) se ve cortado. Tampoco hay pantalla completa.

## Qué hacer (en `app/`)
1. El reproductor muestra el video completo en su proporción real, sin recortar ni estirar: leer el tamaño del video (`Player.Listener.onVideoSizeChanged`) y ajustar el contenedor a esa proporción, con un alto máximo para que un video vertical no ocupe toda la pantalla en el detalle (`RESIZE_MODE_FIT` con fondo negro cuando no calce).
2. Botón de pantalla completa: abre el video a pantalla completa y gira a horizontal si el video es horizontal (vertical si es vertical), ocultando las barras del sistema; atrás o el botón vuelven a la vista normal **sin perder la posición** ni reiniciar el video. Restaurar la orientación al salir.
3. Debe funcionar con las dos fuentes: recurso `R.raw` y URL `http://…/media/…` (preparado para M23 y M24). Se mantiene la pausa en `ON_PAUSE`, el silencio y play/pausa táctil.
4. Mantener el player en un solo lugar (este componente); no duplicarlo en pantallas.

## Criterios de aceptación
- La lógica pura (proporción del contenedor según ancho, alto del video y alto máximo; orientación a pedir en pantalla completa) está en una función probada con pruebas unitarias.
- Prueba manual con un video horizontal (los de `res/raw`) y uno vertical (grabar uno con el celular o el emulador).

## Verificación
`./gradlew testDebugUnitTest` en verde y la prueba manual de arriba; anotar en `PROGRESO.md` con qué videos se probó.
