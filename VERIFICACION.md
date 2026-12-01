# Verificación de SmartLab

Fecha: 1 de diciembre de 2026.

## Compilación

`gradlew.bat :wear:assembleDebug :phone:assembleDebug :wear:lintDebug :phone:lintDebug` terminó con **BUILD SUCCESSFUL**.

Ambos módulos: **0 errores de Lint y 6 advertencias**. Las advertencias restantes corresponden a versiones más nuevas disponibles, configuración adicional de transferencia de datos y una sugerencia de extensión Kotlin. No se desactivaron los errores de Lint. Los textos están en español; el chequeo de textos incrustados está desactivado expresamente para esta aplicación de práctica.

Los dos APK se verificaron con `apksigner verify` y tienen la misma firma de depuración.

## Pruebas ejecutadas en Wear OS 6 / API 36

Dispositivo virtual independiente: **SmartLab_Prueba**, pantalla circular de 384 × 384.

| Prueba | Resultado observado |
| --- | --- |
| Instalación y arranque | APK instalado; MainActivity abrió correctamente |
| Saludar | Botón ejecutado sin error |
| Segunda pantalla | Texto “Soy la ventana 2” y retorno al inicio correctos |
| Vibración | Llamada de 500 ms completada; no equivale a una vibración física |
| Sonido incluido | Reproducción finalizada mediante callback de MediaPlayer |
| Grabación | Archivo local creado después de 5 segundos |
| Reproducir grabación | Reproducción finalizada sin error |
| Acelerómetro | Se observaron valores de X, Y y Z del sensor emulado |
| Frecuencia cardiaca | Apareció el permiso del sistema; tras concederlo, estado “Esperando una lectura válida…” |
| Sin dispositivo vinculado | Se mostró el estado desconectado y la indicación de vincular |
| GET HTTPS | HTTP 200 de httpbin.org/get |
| POST HTTPS | HTTP 200 de httpbin.org/post y saludo presente en la respuesta |
| Registro de ejecución | Sin FATAL EXCEPTION en AndroidRuntime durante las pruebas |

Se inspeccionaron visualmente las capturas del inicio y de sensores en pantalla circular. Las funciones se probaron mediante navegación, desplazamiento y pulsaciones en los controles del emulador.

## Pendiente de validación con dispositivos adicionales

- Entrega bidireccional de mensajes entre un reloj y un teléfono vinculados. Solo se comprobó el caso sin conexión y la coincidencia de firmas de los APK.
- Ejecución de la interfaz del módulo `phone` en un teléfono: su compilación y Lint sí se verificaron.
- Pulso real, vibración física, salida audible por bocina y calidad de captura del micrófono. Los callbacks y archivos de audio se verificaron en emulación sin salida audible.
- Sensores adicionales que dependen del hardware y dispositivos de fabricantes concretos.

Las lecturas emuladas no representan mediciones de una persona. El servicio público de prueba HTTP puede cambiar de disponibilidad después de esta verificación.
