# Zelda-Java

[![Build](https://github.com/GastonGuber/Zelda-Java/actions/workflows/build.yml/badge.svg)](https://github.com/GastonGuber/Zelda-Java/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/GastonGuber/Zelda-Java)](https://github.com/GastonGuber/Zelda-Java/releases/latest)

Juego 2D inspirado en *The Legend of Zelda*, hecho en **Java** con interfaz gráfica (**Swing**). Proyecto grupal de **Tecnología de Programación** (DCIC, UNS, 2026 2C, Comisión 13).

> **Nota sobre la publicación del código**  
> Por restricciones de propiedad intelectual y de uso de material protegido por derechos de autor, la cátedra no autoriza la exposición pública del repositorio académico donde consta el historial de commits y la contribución individual de cada integrante del grupo.  
> Este repositorio es un **espejo técnico** de ese workspace privado: se clona y publica aquí el árbol de fuentes y recursos resultante, sin el historial colaborativo original, con el único fin de distribuir el artefacto compilable y documentar la arquitectura del sistema.

Repositorio: [GastonGuber/Zelda-Java](https://github.com/GastonGuber/Zelda-Java)

---

## Español

Link recorre **dos niveles**. Cada nivel es una grilla de **cuatro escenas** (2×2). Hay que llegar a la sala del jefe y derrotarlo para pasar al siguiente nivel. La partida se gana al vencer al jefe del nivel 2.

Antes de jugar se elige el **dominio gráfico** y el **modo**:

- **Dominio clásico** y **dominio alternativo**: el mismo juego, con gráficos distintos. El alternativo usa un estilo de bloques y, cuando existe, sus propios sonidos.
- **Clásico**: sin límite de tiempo. Conservás vidas, corazones, rupias, puntaje y la espada entre niveles.
- **Contrarreloj**: 4 minutos para terminar.
- **No Hit**: la partida termina si Link recibe daño.

Al terminar, si el puntaje entra en el **Top 5** del modo, se pide un nombre. El ranking queda guardado en un archivo de texto.

La intro se salta con **Enter** o con un clic.

### Controles

| Tecla | Acción |
| --- | --- |
| Flechas | Mover a Link |
| A | Espada. Si se mantiene apretada, carga un ataque más fuerte |
| S | Escudo |
| Tab | Cambiar el objeto equipado (espada / escudo) |
| Enter o clic | Saltar la intro |
| Flechas + Enter | Elegir y confirmar en la pantalla de Game Over |

Link empieza con **3 vidas**. Los enemigos y las caídas sacan corazones. En el mapa hay rupias, corazones, fragmentos de corazón, bellotas y la espada.

### Requisitos

- **Java 8 o superior** (solo el JRE alcanza para jugar). Para generar el JAR hace falta un **JDK**.
- En Windows, si las imágenes se ven cortadas o borrosas, poné el **escalado de pantalla en 100%**.

### Cómo ejecutar la versión compilada (JAR)

1. Entrá a [Releases](https://github.com/GastonGuber/Zelda-Java/releases/latest) (también podés hacer clic en el botón **Release** de arriba) y descargá el archivo `Zelda.jar`.
2. Necesitás **Java 8 o superior** instalado.
3. Ejecutá:

```bash
java -jar Zelda.jar
```

En Windows también podés hacer doble clic en `scripts/ejecutar.bat` si tenés el JAR en la carpeta del proyecto, o en `Zelda.jar` si el sistema abre los `.jar` con Java.

> Si usás Windows, configurá el **escalado de pantalla al 100%**, si no las imágenes se ven cortadas.

El ranking se escribe en `Datos/Ranking/ranking.txt` **al lado del JAR** (no dentro del archivo). La primera vez que abrís el JAR, si esa carpeta no existe, se crea con el ranking que viene en el proyecto. Si movés el JAR a otra carpeta, el ranking viaja con él.

### Cómo generar el JAR

**Windows:** doble clic en `scripts/compilar.bat`, o en PowerShell desde la raíz del proyecto:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/compilar.ps1
```

Eso compila el código para **Java 8**, mete imágenes, sonidos y los dos niveles dentro de `Zelda.jar`, y deja la clase principal en `GUI.Programa`.

Si `javac` no está en el PATH, el script busca un JDK en las instalaciones habituales y en la extensión de Java de Cursor o VS Code.

**A mano**, con un JDK 8 o superior y la consola parada en la raíz del proyecto:

```bash
javac -encoding UTF-8 --release 8 -d build/clases $(find . -name "*.java" -not -path "./build/*" -not -path "./bin/*" -not -path "./scripts/*")
```

En Windows, sin `find`, usá `scripts/compilar.ps1`: arma la lista de fuentes, copia `imagenes/`, `sonidos/` y `Datos/EspecificacionNiveles/*.txt`, y llama a `jar`. La clase de arranque del manifest es `GUI.Programa`.

### Cómo ejecutarlo desde el código

Abrí la carpeta del proyecto en VS Code o Cursor (la configuración de `.vscode/settings.json` ya apunta el código a la raíz y la salida a `bin/`) y ejecutá el `main` de `GUI.Programa`.

El directorio de trabajo tiene que ser la raíz del proyecto. Los niveles, el menú y el ranking también se leen desde el disco si no están en el classpath, así que sigue funcionando al correrlo desde el IDE.

### Estructura

| Carpeta | Qué hay |
| --- | --- |
| `GUI/` | Ventana, menús, sprites y teclado |
| `Logica/` | Link, enemigos, colisiones, modos y la partida |
| `Datos/` | Lectura de niveles, ranking y excepciones de formato |
| `Sonidos/` | Efectos de sonido |
| `imagenes/` | Intro, menú y sprites (clásico y alternativo) |
| `Diagramas/` | Diagramas de clase y de secuencia de la materia |
| `scripts/` | Compilar y ejecutar el JAR (`compilar.bat`, `ejecutar.bat`) |
| `Datos/EspecificacionNiveles/` | `nivel1.txt`, `nivel2.txt` y la especificación del formato |

El formato de los niveles (símbolos, escenas de 11×16 y las cuatro posiciones `0x0`, `0x1`, `1x0`, `1x1`) está en `Datos/EspecificacionNiveles/especificacion_formateo_de_niveles.txt`.

---

## English

A 2D game inspired by *The Legend of Zelda*, written in **Java** with a **Swing** interface. Group project for the **Tecnología de Programación** course (DCIC, UNS, 2026 2C, section 13).

Link plays through **two levels**. Each level is a **2×2 grid of scenes**. Reach the boss room and defeat the boss to advance. The game is won by defeating the level 2 boss.

Before a run you pick a **graphic set** and a **mode**:

- **Classic** and **alternative** graphics: same game, different art. The alternative set uses a block style and its own sounds when they exist.
- **Classic**: no time limit. Lives, hearts, rupees, score and the sword carry over between levels.
- **Time attack**: 4 minutes to finish.
- **No Hit**: the run ends if Link takes damage.

If the score makes the **top 5** for that mode, the game asks for a name. The ranking is stored in a text file.

Skip the intro with **Enter** or a click.

### Controls

| Key | Action |
| --- | --- |
| Arrow keys | Move Link |
| A | Sword. Hold it to charge a stronger attack |
| S | Shield |
| Tab | Switch the equipped item (sword / shield) |
| Enter or click | Skip the intro |
| Arrows + Enter | Choose and confirm on the Game Over screen |

Link starts with **3 lives**. Enemies and pits remove hearts. The map has rupees, hearts, heart pieces, acorns and the sword.

### Requirements

- **Java 8 or newer** (a JRE is enough to play). Building the JAR requires a **JDK**.
- On Windows, if images look cropped or blurry, set display **scaling to 100%**.

### Run the compiled version (JAR)

1. Go to [Releases](https://github.com/GastonGuber/Zelda-Java/releases/latest) (or click the **Release** badge above) and download `Zelda.jar`.
2. You need **Java 8 or newer**.
3. Run:

```bash
java -jar Zelda.jar
```

On Windows you can also double-click `scripts/ejecutar.bat` if the JAR is in the project folder, or `Zelda.jar` if `.jar` files are associated with Java.

> On Windows, set display **scaling to 100%**, otherwise images will look cropped.

The ranking is written to `Datos/Ranking/ranking.txt` **next to the JAR**, not inside it. The first launch creates that file from the ranking shipped with the project. If you move the JAR, the ranking stays beside it.

### Build the JAR

**Windows:** double-click `scripts/compilar.bat`, or from PowerShell at the project root:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/compilar.ps1
```

The script compiles for **Java 8**, packs images, sounds and both levels into `Zelda.jar`, and sets the main class to `GUI.Programa`.

If `javac` is not on the PATH, the script looks for a JDK in the usual install folders and in the Cursor or VS Code Java extension.

### Run from source

Open the project folder in VS Code or Cursor (`.vscode/settings.json` already sets the source root and the `bin/` output) and run `main` in `GUI.Programa`.

The working directory must be the project root. Levels, the menu and the ranking are also read from disk when they are not on the classpath, so running from the IDE still works.

### Layout

| Folder | Contents |
| --- | --- |
| `GUI/` | Window, menus, sprites and keyboard input |
| `Logica/` | Link, enemies, collisions, modes and the session |
| `Datos/` | Level loading, ranking and format errors |
| `Sonidos/` | Sound effects |
| `imagenes/` | Intro, menu and sprites (classic and alternative) |
| `Diagramas/` | Class and sequence diagrams for the course |
| `scripts/` | Build and run the JAR (`compilar.bat`, `ejecutar.bat`) |
| `Datos/EspecificacionNiveles/` | `nivel1.txt`, `nivel2.txt` and the level-format spec |

Level symbols, the 11×16 scene size and the four scene positions (`0x0`, `0x1`, `1x0`, `1x1`) are described in `Datos/EspecificacionNiveles/especificacion_formateo_de_niveles.txt`.
