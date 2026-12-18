# Mini-biblioteca (Spring Boot)

Proyecto de aprendizaje: una API REST para gestionar libros, socios y préstamos.
Cada etapa añade una pieza del stack y tiene su guía en `docs/`.

| Etapa | Tema | Guía |
|---|---|---|
| 1 | Herramientas y arranque | [docs/etapa-1.md](docs/etapa-1.md) |
| 2 | Spring Boot: capas e inyección de dependencias | [docs/etapa-2.md](docs/etapa-2.md) |
| 3 | JPA con Postgres | próximamente |
| 4 | Liquibase | próximamente |
| 5 | Calidad para producción | próximamente |
| 6 | Docker y Helm | próximamente |

## Arrancar

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
curl "localhost:9090/api/hola?nombre=Hugo"
```

## Tests

```bash
./mvnw test
```
