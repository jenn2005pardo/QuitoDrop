# AVANCE DEL PROYECTO – PROGRESO 2
**Universidad de Las Américas (UDLA)**  
**Facultad de Ingeniería y Ciencias Aplicadas · Ingeniería de Software**  
**Asignatura:** ISWZ2102 – Programación III  
**Lugar:** Quito – Ecuador  

- **TEMA:** *QuitoDrop: Sistema Algorítmico de Gestión Dinámica de Cupos Relámpago (Flash Drops), Asignación por Prioridad y Enrutamiento de Eventos y Gastronomía en Quito (Java).*
- **ESTUDIANTES:**
  1. Aspiazu Jennifer
  2. Vallejo *(Completar nombre completo)*

---

## Principio de continuidad y Matriz de atención de retroalimentación

| N.º | Observación recibida (Progreso 1) | Entrega | Acción realizada | Evidencia / ubicación | Estado |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | Inconsistencia entre 2 integrantes en portada/tabla y 4 roles en el plan de implementación | Progreso 1 | Se unificó la asignación del equipo a 2 integrantes distribuyendo los 5 módulos equitativamente y se limpió la etiqueta residual de tabla | `README.md` e Informe Progreso 2 | Corregido |
| 2 | Falta incluir el diagrama de clases UML prometido en la Sección 3 | Progreso 1 | Se diseñó y sincronizó el diagrama UML completo con los atributos, métodos y relaciones reales del código en Java | `docs/diagrama_uml.md` y Sección 4 | Corregido |
| 3 | Posible ambigüedad entre lote estándar $K = 15$ y mínimo de $5$ cupos en Módulo 1 | Progreso 1 | Se parametrizó `CampaniaDrop`: el lote mínimo permitido es $K \ge 5$ y el valor VIP estándar por defecto es $K = 15$ | `CampaniaDrop.java` (`CUPOS_MINIMOS = 5`, `CUPOS_VIP_ESTANDAR = 15`) | Corregido |
| 4 | Definir explícitamente la ventana de redención QR y evitar traslape horario por usuario | Progreso 1 | Se fijó ventana por defecto de 45 min (`VENTANA_REDENCION_DEFAULT_MIN`) y validación estricta de traslape con `seTraslapaCon()` | `CampaniaDrop.java` y `ReservasWaitlistService.reclamarCupo()` | Corregido |
| 5 | Verificar el uso de estructuras dinámicas eficientes en lugar de CRUD secuencial | Progreso 1 | Se implementaron desde cero `TablaHash`, `ColaPrioridadMaxHeap`, `ArbolBST`, `ListaEnlazada`, `MergeSort/QuickSort` y `GrafoSectorQuito` | Paquete `src/com/quitodrop/structures/` | Corregido |

---

## 1. Síntesis actualizada de la solución

- **Identidad y enfoque piloto (QuitoDrop):** Se adoptó el nombre comercial/académico **QuitoDrop** manteniendo la arquitectura algorítmica del Progreso 1 e integrando el flujo validado en el prototipo funcional de Emprendimiento para el corredor universitario **UDLA Granados – UDLA Park – El Batán**.
- **Reglas de negocio consolidadas:**
  - Todo Flash Drop exige al menos **5 cupos iniciales** ($K = 15$ por defecto) y un **descuento mínimo del 15%**.
  - Un estudiante no puede mantener dos pases activos en **franjas horarias superpuestas**.
  - Dos inasistencias consecutivas sin cancelación previa degradan la prioridad en `Smart Waitlist` durante **7 días**; tres inasistencias consecutivas activan bloqueo preventivo temporal.
  - En el módulo de microempresas, se incorporó el cálculo de **comisión estimada ($0.50 por canje)** junto con el simulador de **punto de equilibrio** en horas valle.

---

## 2. Implementación de módulos funcionales principales (Entorno Gráfico Java Swing)

*(La consigna exige mínimo 2 módulos completos en entorno gráfico; esta entrega implementa los 5 módulos de forma funcional)*:

1. **Módulo 1 – Catálogo Dinámico y Filtrado Multicriterio (`CatalogoService` + Vista *Inicio*):**
   - Publicación de campañas con validación de reglas de negocio (`cupos >= 5`, `descuento >= 15%`), filtrado por categoría y presupuesto máximo mediante `ArbolBST`, y ordenamiento en tiempo real con `MergeSort` (urgencia, descuento, precio o distancia Dijkstra).
2. **Módulo 2 – Asignación "Los 15 Primeros" y Smart Waitlist (`ReservasWaitlistService` + Vista *Mis Pases & Waitlist*):**
   - Adjudicación inmediata de cupo VIP en $O(1)$, verificación de traslape horario, encolamiento en `ColaPrioridadMaxHeap` al agotarse el lote y promoción automática (*Dequeue & Promote*) al cancelar o registrar inasistencia.
3. **Módulo 3 – Validación Criptográfica Ligera por QR (`ReservasWaitlistService` + Vista *Validar QR*):**
   - Emisión de tokens únicos (`QD-XXXX`) indexados en `TablaHash`, renderizado gráfico de matriz QR (`QrVisualPanel`), validación en caja en $O(1)$ con rechazo de doble uso o expiración y barrido por lotes.
4. **Módulo 4 – Rutas Óptimas y Plan Cruzado (`RecomendadorRutasService` + `MapaGrafoPanel`):**
   - Grafo ponderado de 13 ubicaciones reales de Quito (`GrafoSectorQuito`) con **Dijkstra** (camino mínimo y ETA a pie), **BFS** (vecindario por saltos) y emparejamiento **Evento ↔ Comida** filtrado por margen de llegada antes del cierre del cupón.
5. **Módulo 5 – Reputación y Simulador de Rentabilidad (`ReputacionRentabilidadService` + *Perfil* / *Panel Local*):**
   - Penalizaciones automáticas por inasistencia, Ranking VIP mensual ordenado con `QuickSort` y simulador financiero de punto de equilibrio y margen neto.

---

## 3. Estructuras de datos y algoritmos implementados

| Estructura / Algoritmo | Dónde se utiliza (Clase / Método) | Necesidad que resuelve | Por qué fue seleccionado | Operaciones principales y Complejidad | Limitaciones / Consideraciones |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TablaHash<K, V>`** (Hashing abierto con `ListaEnlazada`) | `ReservasWaitlistService.validarYCanjearQR()`, `CatalogoService.buscarPorId()`, `GrafoSectorQuito` | Validar códigos QR en puerta/caja y buscar campañas/nodos sin recorridos lineales | Evita búsquedas $O(n)$ cuando hay cientos de tokens emitidos simultáneamente | `poner()`, `obtener()`, `contieneClave()`, `eliminar()`: **$O(1)$ promedio** ($O(n)$ peor caso) | Requiere redimensionamiento al superar factor de carga `0.75`. |
| **`ColaPrioridadMaxHeap<T>`** (Montículo Binario Máximo) | `LoteBeneficio.encolarWaitlist()`, `promoverSiguienteDeWaitlist()` | Gestionar la lista de espera priorizando reputación y antigüedad de solicitud | Garantiza extraer al candidato más confiable inmediatamente cuando se libera un cupo | `insertar()` y `extraerMaximo()`: **$O(\log n)$**; `verMaximo()`: **$O(1)$** | Calcular la posición exacta `#k` de un usuario en espera toma $O(n \log n)$ al ordenar una copia. |
| **`ArbolBST<K, V>`** (Árbol Binario de Búsqueda) | `CatalogoService.indicePorPrecio` (`buscarYOrdenar()`) | Filtrar campañas dentro de un rango de presupuesto `[min, max]` | Poda subárboles fuera del rango sin explorar todo el catálogo | `insertar()` y `buscarEnRango()`: **$O(\log n + k)$ promedio** | Un BST sin autobalanceo (AVL/Red-Black) puede degradarse a $O(n)$ si se insertan precios estrictamente ordenados. |
| **`OrdenamientoUtil`** (**MergeSort**, **QuickSort**, **Búsqueda Binaria**) | `CatalogoService.buscarYOrdenar()`, `ReputacionRentabilidadService.obtenerRankingVIP()` | Ordenar ofertas multicriterio de forma estable y generar el ranking VIP | MergeSort preserva orden relativo en empates ($O(n \log n)$ garantizado); QuickSort ordena in-place | `mergeSort()`: **$O(n \log n)$** estable; `quickSort()`: **$O(n \log n)$** prom.; `busquedaBinariaRango()`: **$O(\log n + k)$** | MergeSort utiliza memoria auxiliar $O(n)$. |
| **`GrafoSectorQuito`** (Listas de Adyacencia + **Dijkstra** + **BFS**) | `RecomendadorRutasService.calcularRuta()`, `recomendarPlanCruzado()` | Modelar sectores/locales reales de Quito y calcular caminatas óptimas | Un grafo urbano es disperso ($E \ll V^2$); listas de adyacencia ahorran memoria frente a matriz | Dijkstra (con Min-Heap): **$O((V + E) \log V)$**; BFS: **$O(V + E)$** | Los tiempos de caminata son estáticos por arista (no consideran tráfico o clima en tiempo real). |

---

## 4. UML y correspondencia con el código

![Diagrama de Clases UML QuitoDrop](diagramas/diagrama_uml_clases.png)
![Arquitectura por Capas y Módulos QuitoDrop](diagramas/diagrama_arquitectura_modulos.png)

*(El código fuente Mermaid editable también está disponible en [diagrama_uml.md](diagrama_uml.md)).*

### Estado de correspondencia entre el UML y el código fuente:
- **Implementado al 100% en Progreso 2:** `Participante`, `EstudianteUsuario`, `ComercioOrganizador`, `CampaniaDrop`, `LoteBeneficio`, `PaseQR`, `SolicitudWaitlist`, `NodoUbicacion`, `GrafoSectorQuito`, `TablaHash`, `ColaPrioridadMaxHeap`, `ArbolBST`, `OrdenamientoUtil`, `ListaEnlazada` y la interfaz Swing (`QuitoDropFrame`, `MapaGrafoPanel`, `QrVisualPanel`, `VerificacionPanel`).
- **Pendiente para entrega final (Progreso 3):** Persistencia en disco/JSON o base de datos embebida para conservar historial entre sesiones y exportación de reportes PDF/CSV para comercios.

---

## 5. Registro de verificación funcional

*(Estos mismos 6 casos pueden ejecutarse en vivo dentro de la app en la pestaña **Casos VF01 - VF06** o ejecutando `PruebasSistema.java`)*:

| Caso | Funcionalidad / Algoritmo | Datos de entrada | Resultado esperado | Resultado obtenido | Cumple |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **VF01** | Reserva VIP + Validación QR en $O(1)$ (`TablaHash`) | Estudiante `Camila Prueba`, Drop `D-VF1` ($K=5$), validación de token generado | Emisión de token `QD-...`, validación exitosa y cambio de estado a `CANJEADO` | Token emitido, validado y marcado `CANJEADO` en $O(1)$ | Sí |
| **VF02** | Caso error / dato inexistente y doble canje (`TablaHash`) | Token `"QD-NOEXISTE"` y re-escaneo del token ya canjeado en VF01 | Rechazo controlado en ambos intentos sin alterar estado | Ambos intentos rechazados con mensaje descriptivo | Sí |
| **VF03** | Caso límite en reglas de negocio (`CampaniaDrop`) | `cuposIniciales = 3` (< 5) y `descuento = 10%` (< 15%) | Lanzar `IllegalArgumentException` impidiendo crear campaña inválida | Excepción capturada y mostrada en interfaz | Sí |
| **VF04** | Prioridad y reasignación automática (`ColaPrioridadMaxHeap`) | `BajaRep` (75 pts) y `AltaRep` (110 pts) en Waitlist + cancelación de ganador | `Max-Heap` promueve automáticamente a `AltaRep` y le emite un nuevo `PaseQR` | Promovido `AltaRep` con nuevo token activo | Sí |
| **VF05** | Ruta mínima y Plan Cruzado (`GrafoSectorQuito`: Dijkstra + BFS) | Origen `N_UDLA_GRANADOS` → Destino `N_UDLA_ARENA` y campaña `DROP-05` | Ruta óptima calculada y recomendaciones gastronómicas alcanzables antes del cierre | Ruta calculada con ETA en minutos y sugerencias válidas | Sí |
| **VF06** | Caso límite: bloqueo por traslape de franja horaria | `AltaRep` intenta reclamar un segundo pase en horario superpuesto | Rechazar la segunda reserva indicando conflicto de horario | Reserva rechazada por conflicto horario | Sí |

---

## 6. Repositorio y evidencia de desarrollo

- **Repositorio GitHub oficial:** https://github.com/jenn2005pardo/QuitoDrop (rama `main`)

Secuencia de commits incrementales registrada en el historial del repositorio:

```bash
git init
git add .vscode/ README.md docs/diagrama_uml.md
git commit -m "docs: configuracion inicial VS Code, README y diagrama UML actualizado"

git add src/com/quitodrop/structures/
git commit -m "feat(structures): implementacion propia de ListaEnlazada, TablaHash, MaxHeap, ArbolBST y MergeSort/QuickSort"

git add src/com/quitodrop/model/
git commit -m "feat(model): entidades de dominio y GrafoSectorQuito con Dijkstra y BFS"

git add src/com/quitodrop/service/
git commit -m "feat(service): logica de los 5 modulos y fachada QuitoDrop con datos semilla UDLA"

git add src/com/quitodrop/ui/ src/com/quitodrop/Main.java
git commit -m "feat(ui): interfaz grafica Swing con mapa interactivo, QR visual y verificacion VF01-VF06"

git add src/com/quitodrop/tests/ compilar_y_probar.bat ejecutar_app.bat compilar_y_probar.ps1 ejecutar_app.ps1 docs/INFORME_PROGRESO_2.md
git commit -m "test(docs): suite de 31 aserciones, scripts de ejecucion e informe Progreso 2"
```

---

## Declaración de uso de herramientas de inteligencia artificial

*(Revisar y ajustar según el uso real del equipo antes de entregar)*:

| Herramienta | Uso realizado | Resultado incorporado | Forma de verificación |
| :--- | :--- | :--- | :--- |
| Asistente de código IA (Antigravity / Gemini) | Apoyo en estructuración de paquetes Java, diseño de interfaz Swing y plantillas de pruebas | Clases base de estructuras, vistas Swing y suite `PruebasSistema` adaptadas al dominio QuitoDrop | Revisión línea por línea del código, ejecución de `PruebasSistema.java` (31 aserciones) y pruebas manuales en la GUI |

---

## 7. Demostración técnica y capturas del proyecto ejecutable

![Catálogo Flash Drops](capturas/01_inicio_flash_drops.png)
![Mapa Dijkstra y Plan Cruzado](capturas/02_mapa_dijkstra_plan_cruzado.png)
![Mis Pases QR y Waitlist](capturas/03_mis_pases_qr_waitlist.png)
![Panel y Simulador de Rentabilidad](capturas/05_local_panel_rentabilidad.png)
![Validación QR O(1)](capturas/06_local_validar_qr.png)
![Casos VF01-VF06](capturas/07_verificacion_vf01_vf06.png)

### Guion para la demostración técnica en laboratorio (3 puntos)

1. **Ejecutar la app (`Main.java`)**: mostrar la pantalla *Inicio · Flash Drops* filtrando por presupuesto (`ArbolBST`) y ordenando por cercanía o descuento (`MergeSort`).
2. **Demostrar Módulo 2 y 3 (Caso normal + Caso de error)**:
   - Reservar un pase en *Inicio* → ver el QR generado en *Mis Pases & Waitlist* → ir a *Validar QR en Caja*, validarlo en $O(1)$ (caso normal) y volver a intentar validarlo o ingresar `QD-NOEXISTE` (caso error).
   - Luego presionar **Simular inasistencia** en la barra superior para ver cómo el `Max-Heap` promueve al siguiente estudiante en lista de espera.
3. **Demostrar Módulo 4**: ir a *Mapa & Plan Cruzado*, hacer clic en nodos del mapa para recalcular **Dijkstra** y mostrar las sugerencias de **Plan Cruzado**.
4. **Ejecutar *Verificación Progreso 2 (VF01 - VF06)*** desde el botón **Demo & Progreso 2** en la cabecera y abrir en VS Code `TablaHash.java`, `ColaPrioridadMaxHeap.java` o `GrafoSectorQuito.java` para explicar su complejidad.
5. **Mostrar el repositorio Git** con los commits incrementales y el `README.md`.

---

## 8. Conclusiones y próximos pasos

- **Logros:** Se consolidó la transición desde el prototipo conceptual hacia una aplicación ejecutable en Java orientada a objetos con estructuras no lineales reales y verificación funcional automatizada.
- **Dificultades abordadas:** Unificar el cálculo de prioridad en `ColaPrioridadMaxHeap` con desempate temporal y asegurar que `GrafoSectorQuito` reutilizara las estructuras propias del proyecto sin depender de librerías externas.
- **Próximos pasos (Progreso 3):** Incorporar persistencia local (JSON/SQLite), carga dinámica de mapas y exportación de auditoría de campañas.

---

## Bibliografía

- Aguas Bucheli, L. F. (2024). *Estructuras de Datos para Todos: Ejercicios y Teoría con Java*. Our Knowledge Publishing.
- Aguas Bucheli, L. F. (2023). *Dominando la Programación Orientada a Objetos con Java en NetBeans*. Our Knowledge Publishing.
- Aguas Bucheli, L. F. (2023). *Manos a la Obra: Prácticas de Laboratorio en Estructuras de Datos*. Our Knowledge Publishing.
- Bloch, J. (2018). *Effective Java* (3rd ed.). Addison-Wesley.
- Horstmann, C. S. (2018). *Core Java Volume I—Fundamentals* (11th ed.). Prentice Hall.
- Sierra, K., & Bates, B. (2014). *Head First Java*. O’Reilly Media.
