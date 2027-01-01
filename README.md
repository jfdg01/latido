# Latido

Una app de Android que lee por Bluetooth el pulso en directo de una Google Fitbit Air, y te avisa cuando te sales de tu rango de trabajo. Suena, y también puede vibrar.

Es un fork de [Heart Alert](https://github.com/nikashitsa/heart-alert-android), de Nikita Verkhovin. Esta versión no tiene anuncios, ni pagos, ni permiso de Internet.

## Lo que hace

- Se conecta a la pulsera sin otra app en medio. Lee el servicio estándar de pulso de Bluetooth, así que otros pulsómetros también deberían funcionar. La app está probada con la Fitbit Air y la Coospo 808S.
- Te avisa cuando tu pulso sube o baja del rango. Escribes el rango, o eliges una zona.
- Sigue en marcha con la pantalla apagada, desde **Iniciar** hasta **Detener**.
- Calcula las zonas Z1 a Z5 con la fórmula de Karvonen, con tu edad y tu pulso en reposo. El pulso en reposo viene de Google Health, o lo escribes a mano.
- Al acabar, enseña el tiempo en rango, el total y el tiempo en cada zona.
- Une dos móviles por Bluetooth para correr en pareja: cada corredor ve el pulso del otro, y oye sus avisos.
- Está en español y en inglés.

## La instalación

Necesitas Android 12 o posterior. Compila la app con el JDK 21 y el SDK de Android:

```bash
./gradlew :app:assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

## El uso

1. En Google Health, abre Fitbit Air y después Compartir frecuencia cardiaca. Activa Siempre visible.
2. Abre Latido, toca **Elegir dispositivo** y elige la pulsera.
3. Escribe tu edad, elige tu pulso en reposo y toca una zona, o escribe el rango de trabajo.
4. Toca **Iniciar**.

## Los límites

- La app está probada solo en dos móviles: un HONOR Magic6 Pro y un Vivo V2028 con Android 12.
- En Android 13 y posteriores, la app no pide el permiso de las notificaciones, y la notificación de la sesión no sale.
- Las zonas son una estimación, y no vienen de Google Health. El pulso máximo que sale de la edad puede fallar en 10 ppm o más.
- Esta app no es un dispositivo médico. Con un problema de corazón o con medicación, pregunta a tu médico antes de usar las zonas.
- Este proyecto no tiene relación con Google ni con Fitbit.

## La licencia

[MIT](LICENSE)
