# SkyLeap

Plataformas 2D en Java puro (Swing/AWT, sin frameworks ni librerías externas) donde
no controlas el avance: el nivel se desplaza solo hacia la izquierda y lo único que
decides es **cuándo saltar**, con la gravedad como mecánica principal — estilo Flappy
Bird, pero con portales que la invierten y misiles que esquivar.

Proyecto de Trabajo de Fin de Grado (TFG).

## Cómo se juega

- **ESPACIO** — saltar (y arrancar la partida).
- **ESC** — pausar.
- El personaje no se mueve en horizontal: solo sube o baja según la gravedad mientras
  el escenario se desplaza hacia él.
- Los **portales** invierten la gravedad al tocarlos; hay que planificar el salto antes
  de cruzarlos, no después.
- A partir del **nivel 3** aparecen **misiles** cronometrados que hay que esquivar.
- El progreso se guarda entre partidas: completar un nivel desbloquea el siguiente y
  registra tu mejor marca (menos intentos).

5 niveles, con dificultad creciente: plataformas fijas y móviles, hasta 4 portales de
gravedad por nivel y misiles cronometrados en los niveles 3 a 5.

## Cómo ejecutarlo

### Jar ya compilado

```bash
java -jar Skyleap.jar
```

Requiere JDK/JRE 17 o superior instalado.

### Desde el código fuente

```bash
javac -d bin src/*.java
cp -r src/fuentes src/imagenes src/sonidos bin/
java -cp bin MenuPrincipal
```

## Arquitectura

Sin motor ni frameworks: un único `JPanel` (`GameLoop`) actualiza y dibuja el mundo a
~60 fps con un `javax.swing.Timer`. El resto se organiza así:

```
MenuPrincipal ─▶ MenuNiveles ─▶ GameLoop(nivel) ─▶ PauseOverlay
                     │                              (pausa / game over / nivel completado)
                     ▼
                 Progreso
        (récords y niveles desbloqueados,
         persistido en ~/.skyleap/)

GameLoop usa:
  Nivel (abstracta) ── Nivel1..Nivel5 (solo datos: alturas, portales, misiles)
  Player · Platform · Portal · Missile · Flag ──▶ ImageCache (un sprite, una carga)
  AudioManager ──▶ música de fondo + efectos (salto / muerte / victoria / botones)
```

- **`Nivel`** concentra en un solo sitio la lógica de construir plataformas, portales y
  misiles; cada `NivelN` solo declara sus propios datos (alturas, posiciones), sin
  repetir código de construcción.
- **`ImageCache`** carga cada sprite del classpath una única vez y la comparte entre
  todas las instancias que lo usan — una plataforma normal aparece ~40 veces por nivel.
- **`Progreso`** guarda en disco (`~/.skyleap/progreso.properties`) qué nivel has
  desbloqueado y tu mejor resultado por nivel.
- **`PauseOverlay`** monta la UI de pausa/game-over/nivel-completado por separado de la
  lógica de juego: solo sabe mostrar botones y ejecutar el callback que le pasen.

## Estructura del repositorio

| Ruta | Contenido |
|---|---|
| `src/` | Código fuente (`.java`) y recursos (`imagenes/`, `sonidos/`, `fuentes/`) |
| `Skyleap.jar` | Build ejecutable, listo para `java -jar Skyleap.jar` |
| `bin/` | Salida de compilación local (generada, no se versiona) |

## Requisitos

- JDK 17 o superior (usa `record`, disponible desde JDK 16).
- Sin dependencias externas: solo `javax.swing`, `java.awt` y `javax.sound.sampled` de
  la biblioteca estándar de Java.
