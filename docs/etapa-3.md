# Etapa 3 · JPA con Postgres

**Objetivo:** que los datos sobrevivan a un reinicio, y entender qué hace JPA por
ti y qué trampas esconde.

Novedades de esta etapa:
- `Libro` pasa a ser una **entidad** y se guarda en Postgres.
- Aparecen **`Socio`** y **`Prestamo`**, con relaciones entre tablas.
- Para prestar un libro hay que indicar el socio: `{"socioId": 1}`.
- `GET /api/prestamos` muestra el historial.
- Un test arranca la app completa (`BibliotecaApplicationTests`), que habría detectado
  el `@Repository` que faltaba en la etapa 2.

## 1. Pruébala

Abre **Docker Desktop** y luego:

```bash
./mvnw spring-boot:run
```

No tuviste que arrancar Postgres: `spring-boot-docker-compose` ve `compose.yaml`,
levanta el contenedor y conecta la app sola. Es un poco como un `predev` de npm.

```bash
H='Content-Type: application/json'
curl -X POST localhost:9090/api/socios  -H "$H" -d '{"nombre": "Ana", "email": "ana@example.com"}'
curl -X POST localhost:9090/api/libros  -H "$H" -d '{"titulo": "Rayuela", "autor": "Julio Cortázar"}'
curl -X POST localhost:9090/api/libros/1/prestamo -H "$H" -d '{"socioId": 1}'
curl localhost:9090/api/prestamos
```

Ahora **reinicia la app y lista los libros: siguen ahí.** Mira también la consola:
verás cada SQL que genera Hibernate (`show-sql: true`). Acostúmbrate a leerlo.

Para ver las tablas tú mismo, IntelliJ tiene un panel **Database**; o desde la terminal:
`docker compose exec postgres psql -U biblioteca -c '\d prestamo'`.

## 2. Las piezas

| Pieza | Qué es | Analogía frontend |
|---|---|---|
| **JPA** | La especificación (el "contrato") de cómo mapear objetos a tablas | Una interfaz de TypeScript |
| **Hibernate** | La implementación de JPA que usa Spring Boot | La librería que implementa esa interfaz |
| **Spring Data JPA** | Genera los repositorios a partir de interfaces | Un cliente generado de OpenAPI |
| **JDBC + driver** | La conexión de bajo nivel a la base de datos | `fetch` |
| **Testcontainers** | Bases de datos reales y desechables para los tests | MSW, pero con el servicio real |

Fíjate en `LibroRepository`: es **una interfaz sin implementación**. Spring Data la
genera al arrancar, y del nombre `findByPrestadoFalse` deduce el `WHERE prestado = false`.
La clase `LibroRepositoryEnMemoria` ya no existe.

> **Sobre la promesa de la etapa 2** ("cambiar el repositorio sin tocar el service"):
> se cumplió en parte. El service sigue dependiendo de una interfaz, pero tuvimos que
> pasar `Libro` de `record` a clase, porque JPA necesita entidades mutables. Es un
> buen ejemplo de que las abstracciones ayudan, pero nunca aíslan al 100%.

## 3. Conceptos clave

### Entidades gestionadas y "dirty checking"

Mira `LibroService.prestar`: cambia el libro con `libro.prestar()` y **nunca llama a
`save(libro)`**. Aun así, en el log verás un `UPDATE libro ...`.

Dentro de una transacción, las entidades que lees están **gestionadas**: Hibernate
guarda una foto de cómo estaban y, al terminar, compara y genera el SQL por ti. Se
parece a un store reactivo que detecta mutaciones, solo que el "render" aquí es un
`UPDATE`. Es cómodo, pero sorprende: **cualquier cambio a una entidad dentro de una
transacción acaba en la base de datos**, aunque no lo quisieras.

### Transacciones (`@Transactional`)

`prestar` hace dos escrituras: marca el libro y crea el préstamo. Si la segunda
fallara, ¿quedaría el libro prestado sin préstamo? No. `@Transactional` garantiza que
**se guarda todo o nada**. En frontend lo más parecido es un update optimista con
rollback, pero aquí lo garantiza la base de datos.

Las transacciones se ponen en el **service**, porque es quien sabe qué operaciones
forman una unidad de negocio.

### Relaciones y LAZY

```java
@ManyToOne(fetch = FetchType.LAZY)
private Libro libro;
```

Al cargar un `Prestamo`, Hibernate **no** trae su libro. En su lugar deja un *proxy*
(un objeto hueco) que hace la consulta la primera vez que lo tocas. Pinta bien
(menos datos), pero lleva al problema más famoso de JPA...

### El problema N+1

Si listas 100 préstamos y por cada uno lees `getLibro().getTitulo()`, Hibernate hace
**1 consulta para los préstamos + 100 para los libros + 100 para los socios**. Es el
equivalente backend a un waterfall de `fetch` dentro de un `.map()`.

La solución está en `PrestamoRepository.findAllConLibroYSocio()`: un `join fetch` que
trae todo en **una** consulta. Lo comprobarás en el reto.

### Entidades vs DTOs

`GET /api/prestamos` no devuelve la entidad `Prestamo`, sino un `PrestamoDto`. La
entidad es tu modelo de base de datos y el DTO es el contrato de tu API. Si los mezclas,
cualquier cambio en las tablas rompe a tus clientes, y además serializar entidades con
relaciones LAZY provoca errores o consultas ocultas. Es la misma idea que no pasar
la respuesta cruda del backend a tus componentes, sino adaptarla.

## 4. Mindset backend

**La base de datos es la fuente de verdad, no tu objeto Java.** Un objeto en memoria
es una copia que puede estar desactualizada. Por eso las reglas que *deben* cumplirse
siempre se ponen también en la base de datos: por ejemplo, `@Column(unique = true)` en
el email del socio. Si dos peticiones simultáneas crean el mismo email, la BD lo impide
aunque el código Java no lo hubiera visto.

**Lee el SQL.** JPA es una abstracción con fugas. Quien trabaja bien con JPA mira el
log de SQL tanto como el código Java.

**`ddl-auto: update` es temporal.** Ahora Hibernate crea y modifica las tablas
adivinando a partir de las entidades. Nunca borra columnas, no sabe renombrar y no deja
historial. En la etapa 4 lo reemplaza Liquibase.

## 5. Tests

Los tests que tocan la base de datos usan **Testcontainers**: al empezar levantan un
Postgres real en Docker y lo tiran al acabar (necesitas Docker Desktop abierto). Van
más lentos que los unitarios, pero prueban el SQL de verdad.

| Test | Tipo | Qué prueba |
|---|---|---|
| `LibroControllerTest` | Capa web con service falso | Rutas, JSON y status |
| `LibroServiceTest` | Integración con Postgres | Reglas de negocio y consultas |
| `BibliotecaApplicationTests` | Arranque completo | Que todos los beans y entidades encajan |

## 6. Reto

1. **Provoca el N+1.** En `PrestamoController`, cambia `findAllConLibroYSocio()` por
   `findAll()`. Crea 3 socios y 3 préstamos, llama a `GET /api/prestamos` y **cuenta los
   `select` en la consola**. Luego vuelve al `join fetch` y cuenta otra vez.
2. **Rompe la transacción.** Quita el `@Transactional` de `LibroService.devolver`,
   devuelve un libro y consulta `GET /api/libros/{id}`. ¿Se guardó el cambio? ¿Por qué?
   (pista: dirty checking). Después restáuralo.
3. **Nueva consulta.** Añade `GET /api/socios/{id}/prestamos` con los préstamos de un
   socio, usando un método derivado en `PrestamoRepository` (por ejemplo
   `findBySocioId`). ¿Necesitas `join fetch`? Pruébalo con un test.
4. **Restricción en la BD.** Crea dos socios con el mismo email. ¿Qué status HTTP
   recibes? Busca la excepción en la consola. ¿Cómo la convertirías en un `409`?

Como siempre, corre `./mvnw test` antes de cada commit.
