# Estrategia de Branching — RifasDUOC
## Unidad 2.3 — Estrategias de branching y gestión de componentes

## GitFlow

Este proyecto usa **GitFlow** como estrategia de branching.

```
main
 └── develop
      ├── feature/rifa-service-factory-pattern
      ├── feature/user-service-registro
      ├── feature/notification-websocket
      ├── release/1.0.0
      └── hotfix/fix-sorteo-express
```

## Ramas y su propósito

| Rama | Propósito | Quien la crea |
|------|-----------|---------------|
| `main` | Código en producción. Siempre estable. | Release merge |
| `develop` | Integración de features. Base para features. | Auto |
| `feature/*` | Nueva funcionalidad aislada. | Desarrollador |
| `release/*` | Preparación para release (solo bugfixes). | Tech Lead |
| `hotfix/*` | Corrección urgente en producción. | Desarrollador |

## Flujo de trabajo

### 1. Crear feature
```bash
git checkout develop
git pull origin develop
git checkout -b feature/rifa-service-strategy-pattern
```

### 2. Desarrollar y commitear
```bash
git add rifa-service/src/...
git commit -m "feat(rifa): add SorteoPonderadoStrategy implementation"
```

### 3. Convención de commits (Conventional Commits)
```
feat:     Nueva funcionalidad
fix:      Corrección de bug
docs:     Documentación
style:    Formato (no cambia lógica)
refactor: Refactorización
test:     Tests
chore:    Tareas de mantenimiento (build, deps)
```

### 4. Pull Request
```bash
git push origin feature/rifa-service-strategy-pattern
# Crear PR: feature/... → develop
# Requiere: 1 code review + CI verde
```

### 5. Release
```bash
git checkout -b release/1.0.0 develop
# Solo bugfixes en esta rama
git checkout main && git merge release/1.0.0
git tag -a v1.0.0 -m "Release 1.0.0"
git checkout develop && git merge release/1.0.0
```

### 6. Hotfix
```bash
git checkout -b hotfix/fix-express-sorteo main
# Fix urgente
git checkout main && git merge hotfix/...
git checkout develop && git merge hotfix/...
```

## Protección de ramas (GitHub)

En `Settings > Branches`:
- `main`: require PR + 2 reviews + CI passing
- `develop`: require PR + 1 review + CI passing

## Tags de versión

```
v1.0.0 — Release inicial
v1.0.1 — Hotfix sorteo express
v1.1.0 — Nuevas estrategias de sorteo
v2.0.0 — Migración a Spring Boot 3.3
```
