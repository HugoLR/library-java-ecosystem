# Etapa 1 · Herramientas y arranque

**Objetivo:** tener el entorno instalado, entender qué es cada pieza del proyecto
y levantar un endpoint que responde JSON.

## 1. Qué instalar

| Herramienta | Para qué sirve | Equivalente en frontend |
|---|---|---|
| **JDK 21** (recomiendo [Temurin](https://adoptium.net) o SDKMAN) | Compila y ejecuta Java | Node.js |
| **Maven** | Dependencias y build. No hace falta instalarlo: el repo trae `./mvnw` | npm / pnpm |
| **IntelliJ IDEA Community** | IDE. Para Java es muy superior a VS Code: entiende Spring, navega por anotaciones, refactoriza | VS Code |
| **Docker Desktop** | Lo usaremos desde la etapa 3 (Postgres) | — |
| **Git** | Ya lo tienes 🙂 | — |

Comprueba la instalación:

```bash
java -version      # debe decir 21.x
docker --version
```

> **Tip:** si usas macOS o Linux, [SDKMAN](https://sdkman.io) es como `nvm` para Java:
> `sdk install java 21-tem`.

## 2. Clonar y ejecutar

```bash
git clone https://github.com/HugoLR/library-java-ecosystem.git
cd library-java-ecosystem
./mvnw spring-boot:run
```

La primera vez tarda porque Maven descarga dependencias a `~/.m2` (tu `node_modules`
global, compartido entre proyectos). Luego abre:

- http://localhost:8080/api/hola
- http://localhost:8080/api/hola?nombre=Hugo

Para correr los tests: `./mvnw test`.

En IntelliJ: **File → Open** sobre la carpeta, espera a que indexe y pulsa ▶ junto a
`BibliotecaApplication`.

## 3. Mapa del proyecto

```
pom.xml                         ← package.json (dependencias y scripts de build)
mvnw / .mvn/                    ← fija la versión de Maven (como el campo "packageManager")
src/main/java/com/hugo/biblioteca/
  BibliotecaApplication.java    ← main.tsx: arranca la app
  HolaController.java           ← un route handler
src/main/resources/
  application.yaml              ← configuración (.env con estructura)
src/test/java/...               ← tests (JUnit ≈ Vitest/Jest)
target/                         ← dist/ (salida del build, ignorado en git)
```

Convención importante: **la carpeta del paquete (`com/hugo/biblioteca`) debe coincidir
con la línea `package` del archivo.** En Java la estructura de carpetas no es opcional.

## 4. Conceptos y mindset

**"Convention over configuration".** Fíjate en que no configuraste un servidor, un
puerto ni un serializador JSON. Spring Boot ve que añadiste `spring-boot-starter-webmvc`
y asume lo razonable: Tomcat en el 8080 y Jackson para JSON. Tú solo cambias lo que
no te sirve (por ejemplo `server.port` en `application.yaml`). Es la misma filosofía
de Next.js con su routing por carpetas.

**Las anotaciones no hacen nada por sí solas.** `@RestController` o `@GetMapping` son
solo etiquetas. Al arrancar, Spring escanea las clases, lee esas etiquetas y actúa
(crea el objeto, registra la ruta). Cuando algo "mágico" no funcione, la pregunta casi
siempre es: *¿Spring llegó a ver esta clase?* (por ejemplo, porque está fuera del
paquete `com.hugo.biblioteca`).

**Tú no haces `new` del controller.** Spring crea los objetos importantes de la app
(los llama *beans*) y los conecta entre sí. Es el tema central de la etapa 2.

**Un proceso de larga vida.** Tu app de frontend vive en cada navegador; este servidor
es un único proceso que atiende a todos los usuarios a la vez, en varios hilos.
Por eso un controller no debe guardar estado del usuario en variables.

**Tipos estrictos y compilación.** Java compila antes de ejecutar, como `tsc` en modo
estricto pero sin `any` como escape fácil. Los errores aparecen antes, pero hay que
declarar más.

## 5. Reto

1. Arranca la app y cambia el puerto a `9090` desde `application.yaml`.
2. Añade un endpoint `GET /api/hora` que devuelva `{"hora": "..."}` con la hora actual
   (pista: `java.time.LocalTime.now().toString()`).
3. Escribe un test para él copiando el estilo de `HolaControllerTest`.
4. Rompe algo a propósito (por ejemplo, mueve `HolaController` a otro paquete fuera de
   `com.hugo.biblioteca`) y observa qué pasa. ¿Por qué ya no responde?

Cuando termines, haz commit y avísame: lo revisamos y pasamos a la etapa 2.
