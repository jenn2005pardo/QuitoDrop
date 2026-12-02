# QuitoDrop — Cupos Relámpago, Prioridad y Rutas en Quito (Java)

Proyecto de **ISWZ2102 – Programación III (UDLA · 4.º Semestre Ingeniería de Software)** desarrollado en **Java puro (sin dependencias externas)** que integra el enfoque de producto de Emprendimiento con implementaciones propias de estructuras de datos dinámicas y algoritmos en memoria.

- **Repositorio:** https://github.com/jenn2005pardo/QuitoDrop

## Integrantes

- **Aspiazu Jennifer**
- **Vallejo** *(Completar nombre)*

## Estructura de Carpetas

```text
QuitoDrop/
├── .vscode/
│   ├── launch.json               # Configuraciones Run/Debug en VS Code
│   └── settings.json             # Rutas fuente (src) y salida (bin)
├── docs/
│   ├── diagramas/                # Diagramas PNG de alta resolución para exposición
│   ├── capturas/                 # Capturas reales de la app ejecutándose
│   ├── diagrama_uml.md           # Diagrama de clases UML (Mermaid)
│   ├── INFORME_PROGRESO_2.html   # Informe completo listo para imprimir a PDF
│   └── INFORME_PROGRESO_2.md     # Versión Markdown del informe Progreso 2
├── src/com/quitodrop/
│   ├── Main.java                 # Arranque de la app gráfica Swing
│   ├── structures/               # Estructuras implementadas desde cero
│   │   ├── ListaEnlazada.java    # Lista enlazada genérica
│   │   ├── TablaHash.java        # Hashing abierto con redimensionamiento O(1)
│   │   ├── ColaPrioridadMaxHeap.java # Binary Max-Heap para Smart Waitlist O(log n)
│   │   ├── ArbolBST.java         # Árbol Binario de Búsqueda con rango [min, max]
│   │   └── OrdenamientoUtil.java # MergeSort, QuickSort y Búsqueda Binaria
│   ├── model/                    # Clases de dominio (alineadas al informe UML)
│   │   ├── Participante.java
│   │   ├── EstudianteUsuario.java
│   │   ├── ComercioOrganizador.java
│   │   ├── NodoUbicacion.java
│   │   ├── GrafoSectorQuito.java # Listas de adyacencia + Dijkstra + BFS
│   │   ├── CampaniaDrop.java
│   │   ├── LoteBeneficio.java
│   │   ├── PaseQR.java
│   │   └── SolicitudWaitlist.java
│   ├── service/                  # Lógica de los 5 módulos + datos semilla Quito/UDLA
│   ├── ui/                       # Interfaz gráfica Java Swing + Mapa + QR visual
│   └── tests/
│       └── PruebasSistema.java   # Suite automatizada de pruebas
├── compilar_y_probar.ps1
└── ejecutar_app.ps1
```

## Cómo abrir y ejecutar en Visual Studio Code

1. Abre **Visual Studio Code** (`File` → `Open Folder...`) y selecciona `C:\Users\jenni\.gemini\antigravity\scratch\QuitoDrop`.
2. Asegúrate de tener instalada la extensión **Extension Pack for Java** (Microsoft).
3. Abre `src/com/quitodrop/Main.java` y presiona **Run (`F5`)** para abrir la aplicación gráfica, o ejecuta desde la terminal / explorador:
   ```cmd
   compilar_y_probar.bat
   ejecutar_app.bat
   ```
