# Java Learning Lab — Java 21 & Spring Boot

Proyecto de formación que amplía la primera aplicación REST de la guía oficial
[Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/).
Reúne Hello World, Lasagna y Annalyn's Infiltration del
[track Java de Exercism](https://exercism.org/tracks/java), con consola, REST y web.
Las pruebas locales complementan y no sustituyen la validación oficial de Exercism.

## Stack y requisitos

- Eclipse Temurin Java 21 LTS (validado con 21.0.13.1).
- Spring Boot 4.1.3, Maven 3.9.16, UTF-8; Windows 11 e IntelliJ IDEA.
- JUnit Jupiter, AssertJ y MockMvc mediante spring-boot-starter-webmvc-test.
- HTML5, CSS3, JavaScript nativo y Fetch API; sin servicios externos ni base de datos.

Configura JAVA_HOME con el JDK 21 y Maven en PATH. Comprueba `java -version`
y `mvn -version`. El wrapper apunta a Maven 3.9.16; su primera ejecución requiere
conexión para descargar distribución y dependencias.

## Estructura

```text
rest-service/
├── .mvn/wrapper/maven-wrapper.properties
├── src/main/java/com/example/restservice/
│   ├── RestServiceApplication.java
│   └── exercises/
│       ├── ConsoleInput.java
│       ├── ExercisesRunner.java
│       ├── helloworld/ (Greeter, Greeting, GreetingController, HelloWorldRunner)
│       ├── lasagna/ (Lasagna, LasagnaController, LasagnaResponse, LasagnaRunner)
│       └── annalyn/ (AnnalynsInfiltration, AnnalynController, AnnalynResponse, AnnalynRunner)
├── src/main/resources/
│   ├── application.properties
│   └── static/ (index.html, css/styles.css, js/app.js)
├── src/test/java/com/example/restservice/
│   ├── RestServiceApplicationTests.java
│   └── exercises/ (helloworld/, lasagna/, annalyn/)
├── http/exercises.http
├── docs/ (SECURITY.md, VALIDATION.md)
├── .gitattributes, .gitignore, mvnw, mvnw.cmd
├── pom.xml
└── README.md
```

Un único proyecto Maven y una aplicación Spring Boot. Organización **Package by
Feature**: cada ejercicio reúne lógica, controlador, respuesta y runner. Los
controladores y runners delegan en las clases Java originales; estas no dependen
de Spring. ConsoleInput centraliza lectura y reintentos. El menú comparte un
solo Scanner; los métodos `run(Scanner)` no cierran System.in.

## Compilar y probar

Desde la raíz, en PowerShell:

```powershell
mvn clean verify
# Alternativa con el wrapper
.\mvnw.cmd clean verify
```

JAR: `target/rest-service-0.0.1-SNAPSHOT.jar`.
Informes JUnit: `target/surefire-reports/`. Las pruebas de lógica no inician
Spring Boot; las REST usan @WebMvcTest del paquete
org.springframework.boot.webmvc.test.autoconfigure. Se conserva contextLoads.

Para comprobar el manejo asíncrono de errores de la interfaz, con Node.js 20.19 o
posterior (sin instalar paquetes npm):

```powershell
node --test src/test/js/app.test.cjs
```

Estas pruebas usan DOM/fetch simulados y se ejecutan por separado de Maven.
La [auditoría final](docs/QUALITY-SECURITY-AUDIT.md) documenta las alertas,
versiones verificadas y la propuesta de actualización pendiente de aprobación.

## Ejecutar por consola

Después de compilar, cada comando funciona sin iniciar Spring Boot:

```powershell
java -cp target/classes com.example.restservice.exercises.helloworld.HelloWorldRunner
java -cp target/classes com.example.restservice.exercises.lasagna.LasagnaRunner
java -cp target/classes com.example.restservice.exercises.annalyn.AnnalynRunner
java -cp target/classes com.example.restservice.exercises.ExercisesRunner
```

En IntelliJ puedes ejecutar el main de cada runner con JDK 21.
El menú permite elegir un ejercicio, ejecutar todos y volver al menú; 0 sale.
Las entradas inválidas se solicitan de nuevo; el fin de entrada termina limpiamente.

## Ejecutar Spring Boot y la interfaz web

```powershell
mvn spring-boot:run
# O ejecutar el JAR
java -jar target/rest-service-0.0.1-SNAPSHOT.jar
```

Abre [Java Learning Lab](http://localhost:8080/). Los formularios consumen el
backend con fetch y muestran carga, resultados y errores HTTP. Se inserta texto
mediante textContent. La página no necesita CDNs ni frameworks frontend.
Detén la aplicación iniciada en la terminal con Ctrl+C.
Si 8080 está ocupado, identifica el proceso con
`Get-NetTCPConnection -LocalPort 8080 -State Listen`; no detengas procesos ajenos.

## API y ejemplos

| Petición GET | Resultado |
| --- | --- |
| /greeting | {"id":1,"content":"Hello, World!"} (id creciente por proceso) |
| /greeting?name=Roberto | Saludo personalizado |
| /api/exercises/lasagna?layers=2&minutes=30 | Esperado 40, restante 10, preparación 4, total 34 |
| /api/exercises/annalyn?knight=false&archer=false&prisoner=true&dog=true | Las cuatro acciones permitidas |
| /api/exercises/annalyn?knight=true&archer=true&prisoner=false&dog=false | Solo espiar permitido |

```powershell
Invoke-RestMethod 'http://localhost:8080/greeting?name=Roberto'
Invoke-RestMethod 'http://localhost:8080/api/exercises/lasagna?layers=2&minutes=30'
Invoke-RestMethod 'http://localhost:8080/api/exercises/annalyn?knight=false&archer=false&prisoner=true&dog=true'
```

Hello World normaliza espacios exteriores y usa World para nombre nulo, vacío
o compuesto solo por espacios. Conserva los espacios interiores de nombres compuestos.

En las interfaces de Lasagna se aceptan capas enteras de 0 a 1073741803 y minutos
de 0 a 40, ambos obligatorios. El límite de capas evita overflow de int al calcular
2 * layers + minutes. La lógica de Exercism conserva sus firmas y operaciones
originales; estas restricciones se aplican en las interfaces.
Annalyn requiere los cuatro parámetros true/false (sin distinguir mayúsculas).
Valores como yes, 1 o cadenas vacías son inválidos.
Entradas inválidas o ausentes devuelven HTTP 400 con Problem Details y detail
comprensible. Abre [http/exercises.http](http/exercises.http) en IntelliJ para
ejecutar ejemplos válidos e inválidos.

## Validación y dependencias

Consulta [la validación real](docs/VALIDATION.md) para resultados, inventario y
evidencias de formación, y [la revisión de seguridad](docs/SECURITY.md) para
alertas pendientes. No se desactivan inspecciones ni se sobrescriben versiones
transitivas administradas por Boot.

```powershell
mvn dependency:tree
```

target/, .idea/, logs, .env y formatos habituales de claves están ignorados.
Revisa el diff antes del commit: .gitignore no protege secretos ya versionados.
No se ha ejecutado git push.
