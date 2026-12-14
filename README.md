# Bibi Agent (Android) — v1

App ligera (25 KB, sin dependencias) para un móvil Android de 2 GB. Bibi (en la nube) es el cerebro; esta app son las manos. Se controla por HTTP local en el puerto 8765 con token, pensado para usarse **solo vía Tailscale** (o tu LAN). Nunca expongas el puerto a internet.

## Instalación
1. Copia `bibi-agent.apk` al móvil e instálala (permite "instalar apps desconocidas" para tu navegador/archivos).
2. Abre **Bibi Agent** y pulsa en orden:
   - **1. Activar accesibilidad** → Servicios instalados → Bibi Agent → Activar.
   - **2. Acceso a notificaciones** → permite Bibi Agent.
   - **3. Sin restricción de batería** → Permitir.
3. Instala **Tailscale** en el móvil, inicia sesión con tu cuenta y actívalo. Anota la IP 100.x del móvil.
4. En la app verás el **token**. Pásaselo a Bibi (y la IP de Tailscale) para que pueda conectar. Puedes regenerarlo cuando quieras; el interruptor **Pausa** bloquea todas las acciones al instante.

## Seguridad
- Todas las peticiones exigen cabecera `X-Token`. Sin token: 401.
- Rate limit básico y registro de las últimas 100 acciones (visible en la app y en `GET /log`).
- Solo inicia sesión en este móvil en las apps que quieras que Bibi controle. **No pongas apps bancarias.**
- Algunas apps (banca/pagos) bloquean accesibilidad y capturas: es normal.

## API (http://<ip-tailscale>:8765, cabecera X-Token)
- `GET /status` — estado, pausa, accesibilidad
- `GET /screen` — árbol de accesibilidad: texto, coordenadas, clicables
- `GET /screenshot` — JPEG bajo demanda (Android 11+)
- `GET /notifications` — últimas 100 notificaciones
- `GET /log` — últimas 100 acciones
- `POST /tap` `{"x":500,"y":800}`
- `POST /tap-text` `{"text":"Enviar"}`
- `POST /type` `{"text":"hola"}` — escribe en el campo enfocado
- `POST /swipe` `{"x1":500,"y1":1500,"x2":500,"y2":500,"ms":300}`
- `POST /open` `{"package":"com.whatsapp"}`
- `POST /global` `{"action":"back"|"home"|"recents"}`

## Notas
- Arranca sola al encender el móvil (tras el primer desbloqueo) y se mantiene como servicio en primer plano.
- Wake lock opcional en la app (gasta batería; actívalo solo si el móvil duerme el servidor).
- Código fuente Java en `app/src/main/java/es/elvaulto/agent/`. Proyecto Gradle incluido; el APK v1 se compiló con aapt2/javac/d8 por falta de memoria para Gradle en la VM.
