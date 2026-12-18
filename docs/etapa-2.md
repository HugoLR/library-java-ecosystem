# Etapa 2 · Capas e inyección de dependencias

**Objetivo:** entender cómo se organiza una app Spring Boot y por qué casi nunca
escribes `new` para crear tus clases principales.

Esta etapa añade una API de libros que, de momento, guarda todo en memoria.

## 1. Pruébala

```bash
./mvnw spring-boot:run
```

```bash
# crear un libro
curl -X POST localhost:9090/api/libros \
  -H "Content-Type: application/json" \
  -d '{"titulo": "Rayuela", "autor": "Julio Cortázar"}'

curl localhost:9090/api/libros                     # listar
curl -X POST localhost:9090/api/libros/1/prestamo  # prestar
curl -i -X POST localhost:9090/api/libros/1/prestamo   # otra vez → 409 Conflict
curl -i localhost:9090/api/libros/99               # no existe → 404
```

Ahora reinicia la app y lista de nuevo: **los libros desaparecieron**. Recuérdalo,
es la motivación de la etapa 3.

## 2. Las tres capas

```
HTTP ──▶ LibroController ──▶ LibroService ──▶ LibroRepository ──▶ datos
         (traduce HTTP)      (reglas)          (guardar/leer)
```

| Capa | Responsabilidad | Qué NO debe hacer | Analogía frontend |
|---|---|---|---|
| **Controller** | Recibir la petición, llamar al service, devolver JSON y status | Tomar decisiones de negocio | El componente de página que solo conecta eventos |
| **Service** | Las reglas: "no se presta un libro ya prestado" | Saber de HTTP o de SQL | Un custom hook o store con la lógica |
| **Repository** | Guardar y leer datos | Aplicar reglas | El cliente de API (`fetch`/axios) |

La regla de oro: **cada capa solo conoce a la de abajo**. El service no sabe si lo
llamó un endpoint HTTP, un test o un job nocturno. El repository no sabe por qué
le piden un libro.

## 3. Inyección de dependencias (DI)

Mira el constructor de `LibroService`:

```java
public LibroService(LibroRepository repository) {
    this.repository = repository;
}
```

El service **no crea** su repositorio, lo **pide**. Al arrancar, Spring:

1. Escanea el paquete y encuentra `@RestController`, `@Service` y `@Repository`.
2. Crea **una sola instancia** de cada una (un *bean*, singleton).
3. Ve que `LibroService` necesita un `LibroRepository`, busca un bean que cumpla ese
   contrato (`LibroRepositoryEnMemoria`) y se lo pasa.
4. Hace lo mismo con el controller y el service.

A este contenedor de beans se le llama **ApplicationContext**. Es muy parecido a un
`<Provider>` de React en la raíz de la app: los componentes piden lo que necesitan y
alguien de arriba se lo da.

**¿Por qué tanto lío?** Porque así cambiar una pieza es trivial:
- En `LibroServiceTest` creamos el service a mano con el repositorio que queremos,
  sin levantar Spring. El test tarda milisegundos.
- En `LibroControllerTest`, `@MockitoBean` cambia el service por uno falso
  (como `vi.mock`).
- En la etapa 3 cambiaremos `LibroRepositoryEnMemoria` por JPA **sin tocar una
  línea del service**, porque el service depende de la interfaz, no de la implementación.

> **Por qué inyectar por constructor y no con `@Autowired` en un campo:** verás ambos en
> código real. Con el constructor, la dependencia es obligatoria y explícita, el campo
> puede ser `final` y puedes crear la clase en un test sin Spring. Es la práctica recomendada.

## 4. Mindset backend

**Un singleton compartido por todos.** Solo existe un `LibroService` y lo usan *todas*
las peticiones a la vez, cada una en su propio hilo. Por eso:
- Los beans **no guardan estado de una petición** en sus campos (nada de
  `this.usuarioActual = ...`).
- Si guardan estado compartido, debe ser seguro entre hilos. Por eso el repositorio en
  memoria usa `ConcurrentHashMap` y `AtomicLong` y no `HashMap` y un `long`.

**Los errores son parte del contrato.** `LibroYaPrestadoException` se convierte en un
`409 Conflict` y `LibroNoEncontradoException` en un `404`. Tu frontend decide qué
mostrar según el status, así que elegirlo bien importa tanto como el JSON.

**El cliente no decide lo que no le corresponde.** `NuevoLibro` solo acepta `titulo`
y `autor`. El `id` y `prestado` los decide el servidor. Nunca confíes en lo que llega
del cliente.

## 5. Reto

1. Añade `GET /api/libros/disponibles`, que devuelva solo los libros no prestados.
   ¿En qué capa va el filtro? (pista: es una regla de negocio).
2. Escribe un test unitario en `LibroServiceTest` para ese método.
3. Haz que `devolver` un libro que **no** está prestado responda `409` con una nueva
   excepción `LibroNoPrestadoException`, y pruébalo.
4. Experimento: quita `@Repository` de `LibroRepositoryEnMemoria` y arranca la app.
   Lee el error completo. ¿Qué te dice Spring que le falta?

Como siempre, corre `./mvnw test` antes del commit.
