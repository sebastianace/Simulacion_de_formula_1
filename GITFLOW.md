# Flujo de trabajo — Git Flow

El repositorio sigue el modelo **Git Flow** con commits en formato **Conventional Commits**. Toda la historia es real y verificable con:

```bash
git log --graph --oneline --all
```

---

## 1. Modelo de ramas

| Rama | Propósito | Vive |
|---|---|---|
| `main` | Código estable; solo recibe *releases* etiquetadas (`v1.0.0`) | Siempre |
| `develop` | Integración continua de funcionalidades terminadas | Siempre |
| `feature/*` | Una funcionalidad o módulo por rama; nace de `develop` y vuelve a `develop` | Hasta su merge |
| `release/*` | Estabilización previa a publicar; nace de `develop` | Hasta su merge |
| `hotfix/*` | Correcciones urgentes sobre `main` (no fue necesaria en 1.0.0) | Hasta su merge |

Todos los merges se hacen con `--no-ff` para conservar el contexto de cada rama en el grafo.

## 2. Ramas feature utilizadas

| Rama | Contenido |
|---|---|
| `feature/modelo-dominio` | Enums, entidades (`Piloto`, `Equipo`, `Vehiculo`, `Circuito`…), rendimiento por clima y excepciones personalizadas |
| `feature/repositorios-hashmap` | Los 7 repositorios en memoria basados en `Map`/`HashMap` |
| `feature/servicios-negocio` | Constantes, formateo m:ss.mmm, servicios de gestión, configurador, simulador de clasificación e historial |
| `feature/datos-precargados` | `DataSeeder`: parrilla 2024, 7 circuitos con récords y ganadores 2021-2023, RB20/W15 |
| `feature/ui-consola` | Lector seguro de consola, menús por módulo y `Main` |
| `feature/documentacion` | `README.md` y este documento |

## 3. Convención de commits

Formato: `tipo(ámbito): descripción en imperativo`

- `feat` — nueva funcionalidad · `fix` — corrección · `docs` — documentación · `chore` — mantenimiento y releases · `refactor`/`test`/`style` — reservados para evolución futura.

Ejemplos reales del historial:

```
feat(model): entidades principales con equals/hashCode para uso en HashMap
feat(repository): persistencia temporal en memoria con Map/HashMap (put, get, computeIfAbsent)
feat(service): simulador de clasificacion con formula documentada e historial
chore(release): preparar version 1.0.0
```

## 4. Ciclo de una funcionalidad

```bash
git checkout develop
git checkout -b feature/mi-modulo      # 1. crear la rama
# ... commits atómicos con Conventional Commits ...
git checkout develop
git merge --no-ff feature/mi-modulo    # 2. integrar conservando el grafo
```

## 5. Publicación de la versión 1.0.0

```bash
git checkout -b release/1.0.0 develop   # estabilización
git commit -m "chore(release): preparar version 1.0.0"
git checkout main
git merge --no-ff release/1.0.0         # publicar
git tag -a v1.0.0 -m "Simulacion de Formula 1 - version 1.0.0"
git checkout develop
git merge --no-ff release/1.0.0         # back-merge para no perder cambios
```

## 6. Grafo real de la historia (v1.0.0)

Salida de `git log --graph --oneline --all` al cierre de la release:

```
*   1b0555b Merge branch 'release/1.0.0' into develop
|\  
| | *   99bb6b8 Merge branch 'release/1.0.0'
| | |\  
| | |/  
| |/|   
| * | 08e2835 chore(release): preparar version 1.0.0
|/ /  
* |   0189e29 Merge branch 'feature/documentacion' into develop
|\ \  
| * | 9c9fd03 docs: agregar README con arquitectura, formula, mapeo de HU y guia de Git Flow
|/ /  
* |   7c200c4 Merge branch 'feature/ui-consola' into develop
|\ \  
| * | e28757a feat(app): ensamblar capas e iniciar la aplicacion desde Main
| * | c88e187 feat(ui): menu principal y submenus con tablas formateadas por modulo
| * | 7fcd9b9 feat(ui): lectura segura de consola y fabrica de rendimiento para altas
|/ /  
* |   f265de8 Merge branch 'feature/datos-precargados' into develop
|\ \  
| * | 1ad3a45 feat(util): precargar parrilla 2024, 7 circuitos con records y vehiculos RB20/W15
|/ /  
* |   f74283d Merge branch 'feature/servicios-negocio' into develop
|\ \  
| * | 4337625 feat(service): simulador de clasificacion con formula documentada e historial
| * | 3190b80 feat(service): contexto de simulacion y configurador con guardado automatico
| * | a7c0ec7 feat(service): servicios de gestion de equipos, pilotos, circuitos y vehiculos
| * | af2f08f feat(util): centralizar constantes de simulacion y formateo de tiempos m:ss.mmm
|/ /  
* |   590045f Merge branch 'feature/repositorios-hashmap' into develop
|\ \  
| * | 47a8799 feat(repository): persistencia temporal en memoria con Map/HashMap (put, get, computeIfAbsent)
|/ /  
* |   d785dbd Merge branch 'feature/modelo-dominio' into develop
|\ \  
| |/  
|/|   
| * b77ddcc feat(model): configuracion, resultados de clasificacion y excepciones personalizadas
| * 4d91508 feat(model): entidades principales con equals/hashCode para uso en HashMap
| * 1bf5093 feat(model): modelar rendimiento por modo de conduccion y clima
| * bcd5058 feat(model): agregar enums de dominio (rol, clima, modos y estrategias)
|/  
* b3023f8 chore: inicializar repositorio con .gitignore para artefactos de compilacion
```
