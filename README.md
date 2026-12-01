# SmartLab · aplicación para smartwatch

Proyecto completo en Kotlin y layouts XML para Android Studio. Contiene una aplicación Wear OS (`wear`) y una aplicación Android complementaria (`phone`). Ambas usan el paquete `com.example.smartwatchlab` y la misma firma de depuración al compilarse en este equipo.

## Ejecutar ahora

1. Abre esta carpeta **SmartLab** en Android Studio con **File > Open**. No abras solamente `wear`.
2. Espera a que termine la sincronización de Gradle.
3. Selecciona el módulo **wear** y el dispositivo virtual **SmartLab_Prueba**.
4. Pulsa **Run ▶**. En el reloj, desliza hacia arriba para ver todas las funciones.

En este equipo se creó el emulador SmartLab_Prueba con Wear OS 6 / Android 16, pantalla circular de 384 × 384 píxeles. También puedes ejecutar `ABRIR-ANDROID-STUDIO.bat` para abrir el proyecto.

El paquete ZIP del proyecto incluye APK de prueba en `apks/`. Si clonaste el repositorio, puedes generarlos con Gradle siguiendo los pasos de abajo. Instala el APK `wear` en el reloj y `phone` en el celular. Los dos módulos usan el mismo identificador, así que instalar ambos en el mismo emulador reemplaza la versión anterior.

## Capturas del emulador

[Inicio](capturas/01-inicio.png) · [Menú](capturas/02-menu.png) · [Segunda pantalla](capturas/03-segunda-pantalla.png) · [Vibración y audio](capturas/04-vibracion-y-audio.png) · [Acelerómetro](capturas/05-acelerometro.png)

## Funciones incluidas

| Función de la guía | Implementación |
| --- | --- |
| Pantalla inicial, botón y saludo | `wear/.../presentation/MainActivity.kt` y `activity_main.xml` |
| Segunda ventana y retorno | `Prueba.kt`, `prueba.xml` y actividad declarada en el manifest |
| Icono de aplicación | Icono vectorial compartido `ic_launcher.xml` |
| Vibración | Pulso de 500 ms, con detección de hardware disponible |
| Bocina | Sonido de prueba propio en `res/raw/sonido.wav`, reproducido con `MediaPlayer` |
| Micrófono | Grabación local de 5 segundos, permiso bajo demanda y reproducción; se detiene al salir |
| Sensores | Acelerómetro, aceleración lineal, giroscopio, campo magnético, luz, presión y frecuencia cardiaca |
| Proyecto reloj + celular | Módulos `wear` y `phone` con el mismo identificador |
| Envío y recepción | Data Layer, búsqueda de nodos, envío bidireccional y bandeja local de mensajes |
| HTTP | GET y POST con OkHttp, HTTPS, tiempo límite y manejo de errores |

Los layouts utilizan `ScrollView` y `LinearLayout` para admitir pantallas pequeñas y circulares. Se mantienen los conceptos de actividades, XML y Kotlin de la guía; no se copian sus inconsistencias entre los nombres `Prueba` y `Clase2`.

## Probar cada sección

- **Saludar:** muestra un saludo breve.
- **Segunda pantalla:** muestra “Soy la ventana 2”; **Volver** regresa al inicio.
- **Vibración y audio:** prueba los botones. La vibración física necesita hardware; el emulador permite verificar la llamada. Para voz, concede permiso de micrófono y habilita la entrada del micrófono del equipo en los controles del emulador si quieres capturar voz real. La grabación queda en la caché privada y se reemplaza al grabar otra.
- **Sensores:** elige un sensor y lee sus valores arriba. En **Extended controls > Virtual sensors** puedes modificar los valores emulados disponibles. Si el sensor no existe, se muestra “No disponible”. No se inventan lecturas de pulso. Los listeners se liberan al salir de la pantalla y se reactivan al volver.
- **Mensajes:** abre la aplicación en ambos dispositivos, pulsa **Buscar dispositivos** y después **Enviar mensaje**. Se conserva un historial local limitado. “Mensaje enviado” indica que la API aceptó el envío; confirma la recepción en la bandeja del otro dispositivo.
- **Prueba HTTP:** el servidor base predeterminado es `https://httpbin.org`. GET agrega `/get` y POST agrega `/post`. POST envía únicamente un saludo y el origen (reloj/celular), nunca sensores ni grabaciones. Puedes cambiar el servidor por otro compatible con esas rutas. El servicio público requiere Internet y puede fallar temporalmente.

Para mensajes entre emuladores, crea también un emulador Android de teléfono con Google Play y vincúlalo al emulador Wear OS mediante el asistente de emparejamiento de Android Studio. Instala y ejecuta `phone` en el teléfono y `wear` en el reloj. Sin esa pareja, la aplicación muestra el estado desconectado. No basta con tener dos emuladores encendidos.

## Compilar desde PowerShell

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
.\gradlew.bat :wear:assembleDebug :phone:assembleDebug :wear:lintDebug :phone:lintDebug
```

APK generados: `wear/build/outputs/apk/debug/wear-debug.apk` y `phone/build/outputs/apk/debug/phone-debug.apk`.

Configuración verificada en este equipo: Android Gradle Plugin 9.4.1, Gradle Wrapper 9.6.0, SDK de compilación 37.0, Build Tools 36.0.0, target SDK 36 y mínimo Android 11 / API 30. Usa una versión de Android Studio compatible con AGP 9.4. El SDK y las dependencias se descargan en la primera sincronización si faltan. En otro equipo, Android Studio debe crear `local.properties` con la ruta de su SDK; el ZIP no incluye rutas locales.

## Estructura

```text
SmartLab/
  wear/                 App del reloj y sus recursos
  phone/                App del celular
  common/src/main/      Código y recursos compartidos
  gradle/wrapper/       Gradle reproducible
  apks/                 APK de desarrollo ya compilados
  VERIFICACION.md        Resultado de las pruebas
```

Las clases compartidas son `LabActivity`, `LinkActivity`, `MessageService` y `HttpActivity`. Para editar las funciones del reloj, comienza por `wear/src/main/java/com/example/smartwatchlab/presentation/`.

## Límites y adaptación de la guía

La frecuencia cardiaca requiere un sensor compatible y permiso; usa `BODY_SENSORS` hasta API 35 y `READ_HEART_RATE` desde API 36. No hay lectura de salud en segundo plano. ECG, impedancia corporal y temperatura infrarroja necesitan SDK específicos del fabricante y no se implementan como sensores Android genéricos. La app no interpreta las lecturas ni emite diagnósticos.

La comunicación real reloj-celular requiere Google Play services, dispositivos vinculados, el mismo identificador y la misma firma. No se ha probado esa comunicación con una pareja física. El micrófono y el audio se mantienen locales. No se configura un servidor propio ni una cuenta externa.

Referencias oficiales usadas para adaptar el ejemplo:
- [Permisos de sensores de salud](https://developer.android.com/health-and-fitness/health-services/permissions)
- [Data Layer en Wear OS](https://developer.android.com/training/wearables/data/overview)
- [Kotlin integrado en Android Gradle Plugin](https://developer.android.com/build/migrate-to-built-in-kotlin)
