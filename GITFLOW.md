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
