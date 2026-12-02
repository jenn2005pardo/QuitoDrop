# Diagrama de Clases UML — QuitoDrop

Puedes copiar este bloque Mermaid directamente en Notion, GitHub o Mermaid Live Editor para insertarlo en la **Sección 3** de tu informe de Programación III.

```mermaid
classDiagram
    direction TB

    class Participante {
        <<abstract>>
        -String id
        -String nombre
        -String correo
        -String nodoSectorId
        +getTipoRol()* String
    }

    class EstudianteUsuario {
        -String semestre
        -int puntajeReputacion
        -int asistenciasTotales
        -int inasistenciasConsecutivas
        -LocalDateTime degradadoHasta
        -double ahorroAcumulado
        +getPrioridadEfectiva(ahora) int
        +registrarAsistencia(ahorro) void
        +registrarInasistencia(ahora) void
    }

    class ComercioOrganizador {
        -String categoriaPrincipal
        -boolean esOrganizadorEventos
        -String sector
        -int aforoTotal
        -int canjesAcumulados
    }

    class CampaniaDrop {
        -String id
        -String titulo
        -double precioNormal
        -double costoUnitario
        -double porcentajeDescuento
        -double precioConPase
        -LocalDateTime fechaInicio
        -LocalDateTime fechaFin
        -EstadoCampania estado
        +actualizarEstado(ahora) EstadoCampania
        +seTraslapaCon(otra) boolean
    }

    class LoteBeneficio {
        -String campaniaId
        -int capacidadMaxima
        -List~PaseQR~ ganadores
        -ColaPrioridadMaxHeap~SolicitudWaitlist~ listaEspera
        +agregarGanador(pase) boolean
        +encolarWaitlist(solicitud) void
        +promoverSiguienteDeWaitlist() SolicitudWaitlist
    }

    class PaseQR {
        -String token
        -int numeroCupo
        -LocalDateTime emitidoEn
        -LocalDateTime expiraEn
        -EstadoPase estado
        +marcarCanjeado(ahora) void
        +estaExpirado(ahora) boolean
    }

    class NodoUbicacion {
        -String id
        -String nombre
        -String sector
        -TipoNodo tipo
        -double coordX
        -double coordY
    }

    class GrafoSectorQuito {
        -TablaHash~String, NodoUbicacion~ nodos
        -TablaHash~String, ListaEnlazada~Arista~~ adyacencia
        +calcularCaminoMinimo(origen, destino) RutaOptima
        +buscarPorRadioBFS(origen, maxSaltos) List~NodoUbicacion~
    }

    Participante <|-- EstudianteUsuario
    Participante <|-- ComercioOrganizador
    ComercioOrganizador "1" --> "0..*" CampaniaDrop : publica
    CampaniaDrop "1" *-- "1" LoteBeneficio : gestiona
    LoteBeneficio "1" o-- "0..*" PaseQR : adjudica
    EstudianteUsuario "1" --> "0..*" PaseQR : posee
    GrafoSectorQuito "1" *-- "1..*" NodoUbicacion : contiene
    Participante "0..*" --> "1" NodoUbicacion : ubicado en
```
