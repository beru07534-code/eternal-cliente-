# Eternal Cliente (Fabric, Minecraft Java 1.21.11)

Port a Java de Eternal Cliente. Menu en columnas: **Right Shift** lo abre y lo cierra (cambiable en
Controles). Clic izquierdo activa un modulo, clic derecho abre sus ajustes.

## Modulos
- Combate: AutoTotem (todo el inventario, modo panico, avisos de totems)
- Movimiento: ElytraFly (se queda quieto en el aire), Glide, Jetpack, FastLadder, AutoJump, AutoSneak, Sprint
- Visual: Fullbright
- Mundo: Scaffold (bloques de la barra rapida; manten el salto para subir en columna)
- Misc: AntiAFK, TeleportGuard (apaga los modulos de movimiento si el servidor te devuelve de golpe)

No portado: FreeCam, AutoTNT, AutoWither, PvpMode y el resto de modulos de combate del mod de Starling.

## Convertirlo en .jar
### Opcion A: en la nube con GitHub (sin instalar nada)
1. Crea un repositorio en GitHub y sube TODO el contenido de esta carpeta (incluida `.github`).
2. Entra en la pestana **Actions** y abre el workflow **build**. Se ejecuta solo al subir los archivos
   (si no, pulsa **Run workflow**). Tarda unos minutos.
3. Abre la ejecucion terminada, baja a **Artifacts** y descarga `eternal-cliente`.
4. Dentro del zip esta el `.jar`. Usa el que NO termina en `-sources`.

### Opcion B: en tu PC
1. Instala JDK 21 y Gradle 8.14 o mas.
2. En esta carpeta: `gradle build`
3. El jar queda en `build/libs/eternal-cliente-1.0.0.jar`.

## Instalar
1. Instala Fabric Loader (0.18.1 o mas) para Minecraft 1.21.11 y Fabric API.
2. Copia el `.jar` a la carpeta `mods` de Minecraft.

## Si falla al compilar
- "Could not find ..." : algun numero de version de `gradle.properties` no existe. Copia los correctos de
  https://fabricmc.net/develop (Minecraft 1.21.11).
- Errores de nombres de clases o metodos: copia el mensaje completo del workflow (pestana Actions >
  el paso que fallo) y pasamelo.
