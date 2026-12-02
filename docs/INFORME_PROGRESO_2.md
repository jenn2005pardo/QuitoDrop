# AVANCE DEL PROYECTO – PROGRESO 2
**Universidad de Las Américas (UDLA)**  
**Facultad de Ingeniería y Ciencias Aplicadas · Ingeniería de Software**  
**Asignatura:** ISWZ2102 – Programación III  
**Lugar:** Quito – Ecuador  

- **TEMA:** *QuitoDrop Eventos: Sistema Algorítmico de Gestión Dinámica de Cupos Relámpago, Asignación por Prioridad y Enrutamiento de Eventos Culturales y Musicales en Quito (Java).*
- **ESTUDIANTES:**
  1. Aspiazu Jennifer
  2. Vallejo *(Completar nombre completo)*

---

## Principio de continuidad y Matriz de atención de retroalimentación

| N.º | Observación recibida (Progreso 1) | Entrega | Acción realizada | Evidencia / ubicación | Estado |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | Inconsistencia entre 2 integrantes en portada/tabla y 4 roles en el plan de implementación | Progreso 1 | Se unificó la asignación del equipo a 2 integrantes distribuyendo los 5 módulos equitativamente y se limpió la etiqueta residual de tabla | `README.md` e Informe Progreso 2 | Corregido |
| 2 | Falta incluir el diagrama de clases UML prometido en la Sección 3 | Progreso 1 | Se diseñó y sincronizó el diagrama UML completo con los atributos, métodos y relaciones reales del código en Java | `docs/diagramas/diagrama_uml_clases.png` y Sección 4 | Corregido |
| 3 | Posible ambigüedad entre lote estándar $K = 15$ y mínimo de $5$ cupos en Módulo 1 | Progreso 1 | Se parametrizó `CampaniaDrop`: el lote mínimo permitido es $K \ge 5$ y el valor VIP estándar por defecto es $K = 15$ | `CampaniaDrop.java` (`CUPOS_MINIMOS = 5`, `CUPOS_VIP_ESTANDAR = 15`) | Corregido |
| 4 | Definir explícitamente la ventana de redención QR y evitar traslape horario por usuario | Progreso 1 | Se fijó ventana por defecto de 45 min y validación estricta de traslape con `seTraslapaCon()` | `CampaniaDrop.java` y `ReservasWaitlistService.reclamarCupo()` | Corregido |
| 5 | Verificar el uso de estructuras dinámicas eficientes en lugar de CRUD secuencial | Progreso 1 | Se implementaron desde cero `TablaHash`, `ColaPrioridadMaxHeap`, `ArbolBST`, `ListaEnlazada`, `MergeSort/QuickSort` y `GrafoSectorQuito` | Paquete `src/com/quitodrop/structures/` | Corregido |

---

## 1. Síntesis actualizada de la solución

- **Enfoque especializado en Eventos de Quito (QuitoDrop Eventos):** Se consolidó la plataforma exclusivamente para la gestión de cupos limitados y pases QR de **eventos musicales, teatro, cultura, desfiles y ferias en Quito**, integrando la agenda real del fin de semana del **4 al 6 de diciembre de 2026 (Fiestas de Quito)**: *Quitofest 2026* (Ágora CCE y Parque Bicentenario), *Teatro Nacional Sucre & Variedades*, *Teatro México*, *Teatro Capitol*, *Desfile de la Confraternidad Norte*, *Yaku Parque Museo del Agua* y recorridos turísticos nocturnos.
- **Reglas de negocio consolidadas:**
  - Todo evento exige al menos **5 cupos iniciales** ($K = 15$ por defecto). Los eventos gratuitos (`$0.00`) otorgan acceso libre prioritario mediante QR; los eventos con entrada pagada ofrecen un **descuento mínimo del 15%**.
  - Un asistente no puede mantener dos entradas activas en **franjas horarias superpuestas**.
  - Dos inasistencias consecutivas sin cancelación previa degradan la prioridad en `Smart Waitlist` durante **7 días**; tres inasistencias consecutivas activan bloqueo preventivo temporal.

---

## 2. Implementación de módulos funcionales principales (Entorno Gráfico Java Swing)

1. **Módulo 1 – Agenda Dinámica y Filtrado Multicriterio (`CatalogoService` + Vista *Eventos*):**
   - Publicación de eventos con validación de reglas (`cupos >= 5`, gratuito o `descuento >= 15%`), filtrado por categoría y precio máximo mediante `ArbolBST`, y ordenamiento en tiempo real con `MergeSort`.
2. **Módulo 2 – Asignación "Los 15 Primeros" y Smart Waitlist (`ReservasWaitlistService` + Vista *Mis Pases & Waitlist*):**
   - Adjudicación inmediata de pase VIP en $O(1)$, verificación de traslape horario, encolamiento en `ColaPrioridadMaxHeap` al agotarse el lote y promoción automática (*Dequeue & Promote*) al cancelar o registrar inasistencia.
3. **Módulo 3 – Validación Criptográfica Ligera por QR (`ReservasWaitlistService` + Vista *Validar QR*):**
   - Emisión de tokens únicos (`QD-XXXX`) indexados en `TablaHash`, renderizado gráfico de matriz QR (`QrVisualPanel`), validación en puerta en $O(1)$ con rechazo de doble uso o expiración y barrido por lotes.
4. **Módulo 4 – Rutas Óptimas y Circuito Multi-Evento (`RecomendadorRutasService` + `MapaGrafoPanel`):**
   - Grafo ponderado de 11 recintos y nodos de Quito (`GrafoSectorQuito`) con **Dijkstra** (camino mínimo y ETA) y **BFS** (vecindario por saltos) para armar circuitos entre eventos complementarios alcanzables a tiempo.
5. **Módulo 5 – Reputación y Simulador de Viabilidad (`ReputacionRentabilidadService` + *Perfil* / *Panel Organizador*):**
   - Penalizaciones automáticas por inasistencia, Ranking VIP ordenado con `QuickSort` y simulador de punto de equilibrio para organizadores de eventos.

---

## 3. Estructuras de datos y algoritmos implementados

| Estructura / Algoritmo | Dónde se utiliza (Clase / Método) | Necesidad que resuelve | Por qué fue seleccionado | Operaciones principales y Complejidad | Limitaciones / Consideraciones |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TablaHash<K, V>`** | `ReservasWaitlistService.validarYCanjearQR()`, `CatalogoService`, `GrafoSectorQuito` | Validar entradas QR en puerta y buscar eventos/sedes sin latencia | Evita búsquedas $O(n)$ cuando hay cientos de entradas emitidas | `poner()`, `obtener()`, `eliminar()`: **$O(1)$ promedio** | Redimensionamiento al superar factor de carga `0.75`. |
| **`ColaPrioridadMaxHeap<T>`** | `LoteBeneficio.encolarWaitlist()`, `promoverSiguienteDeWaitlist()` | Lista de espera priorizando reputación y orden de solicitud | Extrae al candidato más confiable inmediatamente al liberarse un pase | `insertar()` y `extraerMaximo()`: **$O(\log n)$** | Calcular la posición `#k` requiere ordenar una copia en $O(n \log n)$. |
| **`ArbolBST<K, V>`** | `CatalogoService.indicePorPrecio` (`buscarYOrdenar()`) | Filtrar eventos por rango de precio `[0, max]` | Poda subárboles fuera de rango sin recorrer toda la agenda | `insertar()`, `buscarEnRango()`: **$O(\log n + k)$ prom.** | Sin autobalanceo puede degradarse a $O(n)$ con entradas ordenadas. |
| **`OrdenamientoUtil`** | `CatalogoService` y `ReputacionRentabilidadService.obtenerRankingVIP()` | Ordenar agenda multicriterio estable y ranking VIP | MergeSort estable $O(n \log n)$; QuickSort in-place rápido | `mergeSort()`, `quickSort()`: **$O(n \log n)$**; binaria: **$O(\log n + k)$** | MergeSort usa memoria auxiliar $O(n)$. |
| **`GrafoSectorQuito`** | `RecomendadorRutasService.calcularRuta()`, `recomendarPlanCruzado()` | Rutas óptimas entre campus y recintos culturales de Quito | Grafo urbano disperso; listas de adyacencia ahorran memoria | Dijkstra: **$O((V+E)\log V)$**; BFS: **$O(V+E)$** | Tiempos estáticos de traslado por arista. |

---

## 4. UML y correspondencia con el código

![Diagrama de Clases UML QuitoDrop](diagramas/diagrama_uml_clases.png)
![Arquitectura por Capas y Módulos QuitoDrop](diagramas/diagrama_arquitectura_modulos.png)

*(Código Mermaid editable disponible en [diagrama_uml.md](diagrama_uml.md)).*

---

## 5. Registro de verificación funcional

| Caso | Funcionalidad / Algoritmo | Datos de entrada | Resultado esperado | Resultado obtenido | Cumple |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **VF01** | Reserva VIP + Validación QR O(1) (`TablaHash`) | Asistente `Camila Prueba`, Evento `Obra Prueba VF` ($K=5$) | Token `QD-...` válido y marcado `CANJEADO` | Token emitido, validado en $O(1)$ y `CANJEADO` | Sí |
| **VF02** | Caso error / dato inexistente y doble canje | Token `QD-NOEXISTE` y re-escaneo del token canjeado | Rechazo controlado en ambos intentos | Ambos rechazados sin alterar estado | Sí |
| **VF03** | Caso límite en reglas de negocio (`CampaniaDrop`) | `cupos = 3` (< 5) y `descuento = 10%` (< 15%) | `IllegalArgumentException` controlada | Excepción capturada correctamente | Sí |
| **VF04** | Prioridad y promoción en Waitlist (`Max-Heap`) | `BajaRep` (75) y `AltaRep` (110) + cancelación | `Max-Heap` promueve primero a `AltaRep` | Promovido `AltaRep` con nuevo QR | Sí |
| **VF05** | Ruta mínima y Circuito Multi-Evento (`Dijkstra/BFS`) | `N_UDLA_GRANADOS` → `N_CCE` + `DROP-01` | Ruta óptima y eventos cercanos alcanzables | ETA calculado y sugerencias válidas | Sí |
| **VF06** | Caso límite: bloqueo por traslape horario | `AltaRep` intenta reservar segundo evento simultáneo | Rechazo por conflicto de horario | Reserva rechazada por conflicto horario | Sí |

---

## 6. Repositorio y evidencia de desarrollo

- **Repositorio GitHub oficial:** https://github.com/jenn2005pardo/QuitoDrop (rama `main`)

---

## Declaración de uso de herramientas de inteligencia artificial

| Herramienta | Uso realizado | Resultado incorporado | Forma de verificación |
| :--- | :--- | :--- | :--- |
| Antigravity / Gemini | Apoyo en arquitectura Java, interfaz Swing, generación de imágenes de eventos y suite de pruebas | Estructuras propias, vistas Swing y `PruebasSistema.java` adaptadas a eventos de Quito | Revisión del código, 43 aserciones automatizadas y verificación visual |

---

## 7. Demostración técnica y capturas del proyecto ejecutable

![Agenda Eventos Quito](capturas/01_inicio_flash_drops.png)
![Mapa Dijkstra y Circuito Multi-Evento](capturas/02_mapa_dijkstra_plan_cruzado.png)
![Mis Eventos Activos, QR y Waitlist](capturas/03_mis_pases_qr_waitlist.png)
![Panel Organizador y Viabilidad](capturas/05_local_panel_rentabilidad.png)
![Validación QR O(1)](capturas/06_local_validar_qr.png)
![Casos VF01-VF06](capturas/07_verificacion_vf01_vf06.png)

### Guion para la demostración técnica en laboratorio (3 puntos)
1. **Ejecutar la app (`Main.java`)**: mostrar los eventos reales de Quito (4–6 dic) filtrando por presupuesto (`ArbolBST`) y ordenando por cercanía o fecha (`MergeSort`).
2. **Demostrar Módulo 2 y 3 (Normal + Error)**: reservar entrada en *Eventos* → ver QR en *Mis pases* → validar en *Modo Organizador → Validar QR* → probar `QD-NOEXISTE` o doble escaneo → usar **Simular inasistencia** para ver la promoción desde el `Max-Heap`.
3. **Demostrar Módulo 4**: abrir *Mapa*, tocar recintos para recalcular **Dijkstra** y mostrar el **Circuito Cultural (Multi-Evento)**.
4. **Ejecutar *Verificación Progreso 2 (VF01 - VF06)*** y mostrar `TablaHash.java`, `ColaPrioridadMaxHeap.java` y `GrafoSectorQuito.java` en VS Code.
5. **Mostrar el repositorio GitHub** con los commits incrementales.

---

## 8. Conclusiones y próximos pasos

- **Logros:** Se consolidó una aplicación Java Swing orientada exclusivamente a eventos reales en Quito con 5 módulos funcionales y estructuras propias verificadas.
- **Próximos pasos (Entrega Final):** Incorporar persistencia local (JSON/SQLite) para conservar reservas y reputación entre sesiones.

## Bibliografía

- Aguas Bucheli, L. F. (2024). *Estructuras de Datos para Todos: Ejercicios y Teoría con Java*.
- Aguas Bucheli, L. F. (2023). *Dominando la Programación Orientada a Objetos con Java en NetBeans*.
- Aguas Bucheli, L. F. (2023). *Manos a la Obra: Prácticas de Laboratorio en Estructuras de Datos*.
- Bloch, J. (2018). *Effective Java* (3rd ed.). Addison-Wesley.
- Horstmann, C. S. (2018). *Core Java Volume I—Fundamentals* (11th ed.). Prentice Hall.
- Sierra, K., & Bates, B. (2014). *Head First Java*. O’Reilly Media.
