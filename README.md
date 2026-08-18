# 🏎 Simulación de Fórmula 1 — Qualifying

Aplicación de consola en **Java 17+** (sin dependencias externas) que simula la **gestión y clasificación (qualifying)** de Fórmula 1: administra equipos, pilotos, vehículos y circuitos, calcula tiempos de vuelta según la configuración del vehículo y el clima, y determina la **pole position**.

**Requisito tecnológico central:** persistencia temporal en memoria con `Map`/`HashMap` para circuitos, pilotos, vehículos, asignaciones, historial de clasificaciones y configuraciones previas.

---

## 1. Estructura de paquetes

```
com.f1simulator
├── model/          Piloto, Equipo, Circuito, Vehiculo, Rendimiento, ModoRendimiento,
│                   ValoresPorClima, ConfiguracionVehiculo, ResultadoClasificacion,
│                   RegistroTiempo, RecordVuelta, GanadorTemporada
│                   + enums: Rol, Clima, ModoConduccion, CargaAerodinamica,
│                            PresionNeumaticos, EstrategiaCombustible
├── repository/     Repositorios que encapsulan los HashMap (una clase por Map)
├── service/        GestionPilotos, GestionEquipos, GestionCircuitos, GestionVehiculos,
│                   ConfiguradorVehiculo, SimuladorClasificacion, HistorialService,
│                   ContextoSimulacion (estado de la sesión)
├── ui/             MenuPrincipal + submenús por módulo, LectorConsola (lectura segura)
├── gui/            VentanaPrincipal (pestañas) + un panel por módulo,
│                   TemaF1 (paleta) y ComponentesF1 (tablas estilizadas)
├── util/           Constantes (sin números mágicos), FormateadorTiempo, DataSeeder
├── exception/      ElementoNoEncontradoException, AsignacionInvalidaException
└── Main.java       Ensamblaje de capas + arranque (GUI o consola)
```

Arquitectura en capas estricta: la **UI** solo habla con **servicios**, los servicios solo con **repositorios**, y los repositorios son los únicos dueños de los `HashMap`.

> **Dos interfaces, una sola lógica.** `ui/` (consola) y `gui/` (Swing) son intercambiables: ambas consumen exactamente los mismos servicios y no existe una sola línea de lógica de negocio duplicada entre ellas. Cambiar la presentación completa sin tocar el dominio es precisamente lo que la arquitectura en capas hace posible.

---

## 2. Compilar y ejecutar

```bash
# Desde la raíz del proyecto (Linux / macOS / WSL)
javac -encoding UTF-8 -d bin $(find src -name "*.java")
```

```powershell
# En Windows (PowerShell). Funciona aunque la ruta tenga espacios:
$archivos = Get-ChildItem -Recurse -Path src -Filter *.java | ForEach-Object { '"' + $_.FullName + '"' }
javac -encoding UTF-8 -d bin $archivos
```

Y para ejecutar:

```bash
java -cp bin com.f1simulator.Main             # interfaz gráfica (por defecto)
java -cp bin com.f1simulator.Main --consola   # interfaz de consola original
```

Si en Windows la consola muestra `?` en lugar de tildes o bordes de tabla:

```powershell
java "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" -cp bin com.f1simulator.Main --consola
```

Al iniciar se precargan automáticamente (clase `DataSeeder`):
- **10 escuderías** y **20 pilotos** de la parrilla (Verstappen, Pérez, Hamilton, Russell, Leclerc, Sainz, Norris, Piastri, Alonso, Stroll, Ocon, Gasly, Bottas, Zhou, Magnussen, Hülkenberg, Tsunoda, Ricciardo, Albon, Sargeant).
- **7 circuitos** (Mónaco, Silverstone, Spa-Francorchamps, Monza, Interlagos, Yas Marina, Suzuka) con longitud, vueltas, récord de vuelta, clima promedio y ganadores 2021–2023.
- **10 vehículos**, incluidos **RB20** (Red Bull) y **W15** (Mercedes) con sus tablas completas de rendimiento por modo y clima, ya asignados a sus pilotos.

---

## 3. Persistencia temporal con Map/HashMap

Cada repositorio declara con la **interfaz** `Map` e instancia con `HashMap` (programación orientada a interfaces):

| Estructura | Repositorio | Uso |
|---|---|---|
| `Map<Integer, Piloto>` | `PilotoRepository` | Pilotos por id |
| `Map<String, Equipo>` | `EquipoRepository` | Equipos por nombre |
| `Map<String, Circuito>` | `CircuitoRepository` | Circuitos por nombre |
| `Map<String, Vehiculo>` | `VehiculoRepository` | Vehículos por modelo |
| `Map<Integer, String>` | `AsignacionRepository` | Asignación piloto → vehículo |
| `Map<String, List<ResultadoClasificacion>>` | `HistorialRepository` | Historial de clasificaciones por circuito |
| `Map<Integer, ConfiguracionVehiculo>` | `ConfiguracionRepository` | Última configuración por piloto/usuario |

**¿Por qué HashMap?** Acceso, inserción y borrado en **O(1) promedio** por clave, y **unicidad de claves** garantizada (un id de piloto no puede repetirse). Se usan los métodos idiomáticos: `put`, `get`, `getOrDefault` (asignaciones e historial), `containsKey`, `remove`, `values`, `entrySet` (ordenamiento de tiempos), `computeIfAbsent` (crear la lista de sesiones de un circuito la primera vez) y `forEach` (resumen de configuraciones).

**`equals()` y `hashCode()`** están sobrescritos en `Piloto`, `Equipo`, `Circuito` y `Vehiculo`: `hashCode` determina el *bucket* donde HashMap coloca el objeto y `equals` resuelve colisiones; sin ellos, dos instancias lógicamente iguales se tratarían como claves distintas.

### Todas las estructuras de datos y su justificación

| Estructura | Dónde | Por qué esa y no otra |
|---|---|---|
| `Map` / `HashMap` | Los 7 repositorios | Acceso O(1) por clave única (id, nombre, modelo); requisito central del proyecto |
| `List` / `ArrayList` | Tabla de tiempos, pilotos por equipo, sesiones del historial | Secuencias con orden de inserción relevante y recorrido secuencial |
| `Queue` / `ArrayDeque` | `SimuladorClasificacion.prepararColaSalida()` | La salida del pit lane es una **fila FIFO real**: los pilotos esperan turno (`offer`), salen de a uno (`poll`) y la cola se vacía al terminar la sesión. `ArrayDeque` supera a `LinkedList` en memoria y localidad de caché para colas sin bloqueo |

La cola notifica cada salida a un `ObservadorSalidaPista` (interfaz funcional), lo que permite narrar la sesión piloto a piloto tanto en consola como en la interfaz gráfica sin acoplar el simulador a ninguna UI.

---

## 4. Fórmula del tiempo de vuelta (HU-22)

Documentada también en el JavaDoc de `SimuladorClasificacion`; todos los coeficientes viven en `util/Constantes` (cero números mágicos):

```
tiempoBase = (longitudKm / velocidadPromedioDelModo) × 3600

tiempo = tiempoBase
         × factorTrazado        (Mónaco callejero ×1.35 | medio ×0.97 | Spa rápido ×0.95)
         × factorClima          (seco ×1.00 | lluvioso ×1.12 | extremo ×1.25)
         × factorAerodinámica   (interacción carga ↔ clima: en seco gana la carga BAJA,
                                 en mojado gana la carga ALTA)
         × factorPresión        (baja ×0.998 | estándar ×1.000 | alta ×1.004)
         × factorCombustible    (agresiva ×0.995 | balanceada ×1.000 | ahorro ×1.008)
         × factorPiloto         (1 − (habilidad − 80) × 0.0005)
         × factorAleatorio      (1 + U(−0.3 %, +0.5 %))
```

El **factor de trazado** conecta la HU-14 (impacto del circuito) con la simulación: aproxima cuántas curvas por km tiene el circuito a partir de su longitud, y también escala el desgaste de neumáticos (×1.25 callejero) y el consumo (×1.15 rápido) mostrados en el menú de circuitos.

Los tiempos resultantes son realistas: pole en Mónaco en seco ≈ 1:07–1:10; en Spa ≈ 1:44 y penalizaciones coherentes bajo lluvia.

---

## 5. Mapeo historia de usuario → implementación

La columna de la derecha indica la clase y el método que implementa cada historia, y entre guiones la ruta para demostrarla en la **interfaz de consola**. En la **interfaz gráfica** cada historia vive en la pestaña correspondiente según la tabla de la sección 6.

| HU | Historia | Clase / método |
|---|---|---|
| 1 | CRUD equipos y pilotos | `GestionEquipos.registrar/editar/eliminar`, `GestionPilotos.registrar/editar/eliminar` — Menú 1 |
| 2 | Listar pilotos con equipo, rol y estadísticas | `GestionPilotos.listar` + `Piloto.toString` — Menú 1 → 1 |
| 3 | Listar equipos con motor y pilotos | `GestionEquipos.describirConPilotos` — Menú 1 → 2 |
| 4 | Buscar pilotos por nombre o equipo | `PilotoRepository.buscarPorNombre/buscarPorEquipo` — Menú 1 → 3 |
| 5 | CRUD vehículos | `GestionVehiculos.registrar/editar/eliminar` — Menú 2 |
| 6 | Asignar pilotos según su equipo | `GestionVehiculos.asignarPiloto` (lanza `AsignacionInvalidaException`) — Menú 2 → 4 |
| 7 | Especificaciones completas | `GestionVehiculos.especificaciones` — Menú 2 → 2 |
| 8 | Comparar vehículos lado a lado | `GestionVehiculos.comparar` — Menú 2 → 3 |
| 9 | Seleccionar vehículo para simular | `ContextoSimulacion.setVehiculoSeleccionado` — Menú 2 → 5 |
| 10 | CRUD circuitos + búsqueda nombre/país | `GestionCircuitos.*`, `CircuitoRepository.buscar` — Menú 3 |
| 11 | Estadísticas del circuito | `MenuCircuitos.estadisticas` (longitud, vueltas, récord) — Menú 3 → 3 |
| 12 | Clima promedio de cada circuito | `Circuito.getClimaPromedio` — Menú 3 → 1 y 3 |
| 13 | Historial de ganadores (ID → nombre) | `GestionCircuitos.historialGanadores` — Menú 3 → 4 |
| 14 | Impacto del circuito en desgaste/consumo | `GestionCircuitos.explicarImpacto/factorTrazado` — Menú 3 → 5 |
| 15 | Seleccionar circuito antes de simular | `ContextoSimulacion.setCircuitoSeleccionado` — Menú 3 → 6 |
| 16 | Elegir modo de conducción | `MenuConfiguracion` + enum `ModoConduccion` — Menú 4 |
| 17 | Ajustar carga aerodinámica | enum `CargaAerodinamica` — Menú 4 |
| 18 | Ajustar presión de neumáticos | enum `PresionNeumaticos` — Menú 4 |
| 19 | Elegir estrategia de combustible | enum `EstrategiaCombustible` — Menú 4 |
| 20 | Guardar configuración y ofrecer "usar última" | `ConfiguradorVehiculo.configurar/usarUltimaConfiguracion` + `ConfiguracionRepository` — Menú 4 |
| 21 | Clima aleatorio por sesión | `SimuladorClasificacion.generarClimaAleatorio` — Menú 5 |
| 22 | Tiempo de vuelta con fórmula documentada | `SimuladorClasificacion.calcularTiempoVuelta` — Menú 5 |
| 23 | Calcular todos los tiempos y ordenarlos | `SimuladorClasificacion.simular` (Comparator sobre `entrySet`) — Menú 5 |
| 24 | Tabla final con pole destacada (m:ss.mmm) | `MenuSimulacion.imprimirTabla` + `FormateadorTiempo` — Menú 5 |
| 25 | Persistir resultados por circuito | `HistorialRepository.guardar` (`computeIfAbsent`) — automático al simular |
| 26 | Consultar configuraciones previas | `HistorialService.resumenConfiguraciones` — Menú 6 → 2 |
| 27 | Comparar tiempos entre sesiones | `HistorialService.compararSesiones` — Menú 6 → 3 |

---

## 6. Interfaz gráfica (Swing)

La aplicación arranca por defecto con una interfaz gráfica construida en **Java Swing**, incluida en el JDK: no añade ninguna dependencia externa ni cambia la forma de compilar. Los seis módulos del sistema están organizados en pestañas, con una barra de estado permanente que muestra el circuito y el vehículo seleccionados.

| Pestaña | Qué ofrece | HU |
|---|---|---|
| Equipos y pilotos | Tabla de la parrilla con rol y estadísticas; búsqueda por nombre o equipo | 1–4 |
| Vehículos | Especificaciones, comparación lado a lado (Ctrl+clic) y selección para simular | 5–9 |
| Circuitos | Estadísticas y récord al seleccionar, ganadores históricos e impacto del trazado | 10–15 |
| Configuración | Modo, aerodinámica, presión y combustible en listas desplegables; guardado automático y "usar última" | 16–20 |
| Clasificación | Clima sorteado, **cola de salida a pista en vivo** y tabla final con la pole resaltada | 21–24 |
| Historial | Sesiones guardadas, configuraciones previas y comparación entre sesiones | 25–27 |

**La cola FIFO se ve funcionar.** Durante la sesión, la pestaña de Clasificación va narrando quién sale del pit lane y cuántos pilotos siguen esperando, porque el simulador notifica cada `poll()` a través de `ObservadorSalidaPista`. La simulación corre dentro de un `SwingWorker`, de modo que la ventana nunca se congela mientras se procesa la cola.

![Parrilla de pilotos](docs/capturas/01-pilotos.png)

![Cola de salida a pista en vivo](docs/capturas/04-cola-salida-pista.png)

![Clasificación final con la pole resaltada](docs/capturas/05-clasificacion-final.png)

La interfaz de consola original sigue disponible con `--consola`, y ambas comparten los mismos servicios.

---

## 7. Calidad y buenas prácticas

- **Encapsulamiento estricto**, constructores sobrecargados (`Piloto`, `Circuito`), `toString()` en todas las entidades.
- **Excepciones personalizadas** (`ElementoNoEncontradoException`, `AsignacionInvalidaException`) capturadas en la UI: ninguna entrada inválida tumba el programa (`LectorConsola` valida números y rangos con reintento).
- **Sin números mágicos** (`util/Constantes`), sin código duplicado, nombres en español con convenciones Java.
- **JavaDoc** en todas las clases y métodos públicos (`@param`, `@return`, `@throws`, `@author`).
- Menú profesional con marcos, submenús por módulo y tablas alineadas con `printf`/`String.format`.
- **Git Flow** documentado en [`GITFLOW.md`](GITFLOW.md): ramas `main`/`develop`, una `feature/*` por módulo, `release/1.0.0`, tag `v1.0.0` y commits con formato *Conventional Commits*.

---

## 8. Ejemplo de salida — clasificación en Mónaco (clima aleatorio: Seco)

```
╔══════════════════════════════════════════════════════════════╗
║  SESIÓN DE CLASIFICACIÓN — MÓNACO                            ║
╚══════════════════════════════════════════════════════════════╝
Clima generado aleatoriamente para la sesión: Seco
Configuración aplicada a su vehículo (RB20): Modo: Conducción agresiva | Aero: Alta | Presión: Estándar | Combustible: Agresiva
Presione ENTER para lanzar la sesión...

┌─────┬────────────────────────┬───────────────┬───────────┬──────────┐
│ POS │ PILOTO                 │ EQUIPO        │ TIEMPO    │ DELTA    │
├─────┼────────────────────────┼───────────────┼───────────┼──────────┤
│   1 │ Max Verstappen         │ Red Bull      │  1:07.772 │ 🏁 POLE  │
│   2 │ Sergio Pérez           │ Red Bull      │  1:08.036 │ +0.264   │
│   3 │ Lando Norris           │ McLaren       │  1:11.018 │ +3.245   │
│   4 │ Carlos Sainz           │ Ferrari       │  1:11.264 │ +3.492   │
│   5 │ Oscar Piastri          │ McLaren       │  1:11.281 │ +3.509   │
│   6 │ Charles Leclerc        │ Ferrari       │  1:11.288 │ +3.516   │
│   7 │ Lewis Hamilton         │ Mercedes      │  1:11.637 │ +3.865   │
│   8 │ George Russell         │ Mercedes      │  1:11.864 │ +4.091   │
│   9 │ Fernando Alonso        │ Aston Martin  │  1:12.650 │ +4.878   │
│  10 │ Daniel Ricciardo       │ RB            │  1:13.141 │ +5.369   │
│ ... │ ...                    │ ...           │  ...      │ ...      │
│  20 │ Guanyu Zhou            │ Sauber        │  1:14.613 │ +6.841   │
└─────┴────────────────────────┴───────────────┴───────────┴──────────┘
POLE POSITION: Max Verstappen (Red Bull) con 1:07.772
  ✔ Resultado guardado en el historial del circuito.
```

Comparación de sesiones del mismo circuito (HU-27):

```
Nº   Fecha                 Clima       Pole                   Tiempo      Δ vs anterior
1    14/08/2026 12:35:10   Seco        Max Verstappen         1:07.772    —
2    14/08/2026 12:35:11   Extremo     Max Verstappen         1:23.794    +16.022 s
```

> El vehículo del usuario (RB20 en modo agresivo) corre con su configuración; el resto de la parrilla usa la configuración por defecto (Normal / Media / Estándar / Balanceada), por eso Red Bull abre diferencia en este ejemplo.
