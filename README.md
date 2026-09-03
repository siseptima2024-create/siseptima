# Siseptima

App de Android (Kotlin + Jetpack Compose) pensada como asistente de comunicación para personas
sordas o hipoacúsicas. Escucha al interlocutor, le propone al usuario dos posibles respuestas
generadas con la API de Claude (Anthropic) y las reproduce por texto a voz. También incluye un
teclado del sistema (IME) propio, utilizable en cualquier app, con sugerencias rápidas generadas
por IA.

## Funcionalidad

- **Pantalla principal**: muestra dos burbujas con las respuestas sugeridas (una más cautelosa,
  otra más afirmativa), cada una con una barra de progreso que indica cuánto se lleva reproducido
  por voz. Un botón circular ("loop") regenera las sugerencias; el botón cuadrado silencia/activa
  la escucha del micrófono (se pone verde mientras está escuchando activamente).
- **Modo teclado**: un botón inferior en forma de píldora abre un modo de escritura manual, con
  un campo de texto que dispara el teclado del sistema y un botón de "volver".
- **Ajustes**: pantalla para cargar la clave de API de Anthropic y un perfil/instrucciones de
  usuario en texto libre (equivalente a las instrucciones de un "proyecto" de Claude), que se
  usan como contexto del sistema en cada pedido.
- **Teclado Siseptima (IME)**: un teclado QWERTY en español instalable como teclado del sistema,
  con una fila de chips de respuesta rápida (Hola, Gracias, Sí, No, Ayuda, etc.) y un botón de
  micrófono que escucha y regenera esos chips con Claude.

## Requisitos

- Android Studio (Koala o superior) con JDK 17.
- Un dispositivo o emulador con Android 8.0 (API 26) o superior.
- Una clave de API de Anthropic (https://console.anthropic.com/).

## Cómo correrla

1. Abrí la carpeta del proyecto con Android Studio y dejá que sincronice Gradle (usa el wrapper
   incluido, `./gradlew`).
2. Ejecutá la app en un dispositivo/emulador.
3. La primera vez te va a pedir permiso de micrófono.
4. Tocá el ícono de ajustes (arriba a la izquierda) y cargá tu clave de API de Anthropic y,
   opcionalmente, tu perfil/instrucciones.
5. Para usar el teclado Siseptima en otras apps: Ajustes del sistema → Sistema → Idiomas y
   entrada → Teclado en pantalla → Gestionar teclados → activar "Teclado Siseptima", y después
   elegirlo desde el selector de teclado al escribir en cualquier app.

## Notas de diseño y limitaciones conocidas

- Este proyecto se generó sin acceso a un SDK de Android en el entorno de build, por lo que el
  código **no fue compilado** acá; está escrito para compilar limpio en Android Studio, pero
  conviene hacer una primera sincronización/compilación y avisar si algo no levanta.
- Por las restricciones de la API de `InputMethodService` de Android, el teclado **no puede leer
  el historial completo de una conversación** de otra app (por ejemplo WhatsApp) — solo tiene
  acceso al campo de texto donde se está escribiendo. Por eso las sugerencias rápidas del teclado
  se generan a partir de lo que el botón de micrófono escucha, no de los mensajes en pantalla.
- La clave de API y el perfil del usuario se guardan cifrados en el dispositivo con
  `EncryptedSharedPreferences` (`androidx.security.crypto`), nunca en texto plano ni en el código.
- El modelo de Claude usado por defecto es `claude-sonnet-5` (configurable en
  `ai/ClaudeClient.kt`).

## Estructura

```
app/src/main/java/com/siseptima/app/
├── MainActivity.kt            # Entry point, navegación Main/Ajustes, permiso de mic
├── MainViewModel.kt           # Estado de la pantalla principal
├── ai/                        # Cliente de la API de Claude + generación de sugerencias
├── data/                      # Almacenamiento seguro (API key, perfil de usuario)
├── speech/                    # Reconocimiento de voz y texto a voz
├── keyboard/                  # Teclado del sistema (InputMethodService)
└── ui/                        # Pantallas y componentes de Compose
```
