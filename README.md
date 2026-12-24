# Brewing Tea Tales

Prepare for tea time! Tes, lattes y facturas para Minecraft 26.1 a 26.4, en Fabric y
NeoForge desde el mismo codigo.

- [Modrinth](https://modrinth.com/mod/brewingteatales)
- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/brewing-tea-tales)

## Ramas

| Rama | Minecraft | JDK |
|---|---|---|
| `release/1.21.x` | 1.21.1 | 21 |
| `release/1.21.11` | 1.21.11 | 25 |
| `port/26.x` | 26.1, 26.2, 26.3 y 26.4 | 25 |

## Compilar

```bash
./gradlew build             # 26.2
./gradlew build -Pmc=26.4   # 26.1, 26.2, 26.3 o 26.4
```

Deja los dos jars en `fabric/build/libs/` y `neoforge/build/libs/`.

## Desarrollo

```bash
./gradlew :fabric:runClient    # probar en Fabric
./gradlew :neoforge:runClient  # probar en NeoForge
```

La estructura del repo y como agregar contenido estan en
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

En esta rama no hay datagen: los recursos de `common/src/generated` se editan a
mano o se traen de `release/1.21.x`.

## Licencia

CC-BY-NC-SA-4.0. Ver [LICENSE](LICENSE).
