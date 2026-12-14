# Informe de implementación y validación

Fecha: 2026-12-13. Trabajo realizado sobre el proyecto existente, sin crear otro
proyecto Maven ni otra aplicación Spring Boot. No se realizó commit ni push.

## Auditoría inicial

Se inspeccionaron archivos de aplicación, recursos, pruebas, configuración Maven,
wrapper, README, reglas Git y árbol del proyecto, incluyendo inventario de archivos
ocultos y de IntelliJ. No había AGENTS.md en el proyecto ni en sus directorios
antecesores consultados. rg no estaba instalado; se usó Get-ChildItem.

Se revisaron git status, git diff y git diff --cached antes de modificar código.
Había cambios preparados y sin preparar, incluidos los movimientos de Greeting y
GreetingController. Se conservaron. Las declaraciones package de las copias de
trabajo ya coincidían con sus rutas; algunas versiones del índice aún tenían
declaraciones antiguas. No se encontraron clases duplicadas ni imports erróneos
en las fuentes iniciales. No se alteró el índice de Git.

La lógica de Lasagna y Annalyn, Greeting, AtomicLong y la delegación del saludo
ya existían y se reutilizaron. El pom ya contenía Java 21, UTF-8, los dos starters
solicitados y mainClass explícita: se conservó sin nuevas modificaciones.

Línea base real: mvn clean verify terminó con BUILD SUCCESS; 1 prueba,
0 fallos, 0 errores, 0 omitidas. Generó el JAR ejecutable.

## Inventario de cambios de esta intervención

Archivos creados:

- exercises/ConsoleInput.java.
- exercises/lasagna/LasagnaController.java, LasagnaResponse.java, LasagnaRunner.java.
- exercises/annalyn/AnnalynController.java, AnnalynResponse.java, AnnalynRunner.java.
- static/index.html, static/css/styles.css, static/js/app.js.
- GreeterTest.java y GreetingControllerTest.java en tests de helloworld.
- LasagnaTest.java y LasagnaControllerTest.java en tests de lasagna.
- AnnalynsInfiltrationTest.java y AnnalynControllerTest.java en tests de annalyn.
- http/exercises.http, docs/SECURITY.md y este informe.

Archivos modificados:

- Greeter.java: contrato de nombres vacíos/nulos y espacios exteriores.
- HelloWorldRunner.java: main independiente y run(Scanner) reutilizable.
- ExercisesRunner.java: menú, ejecución conjunta y gestión de fin de entrada.
- application.properties: Problem Details para mensajes de error HTTP.
- .mvn/wrapper/maven-wrapper.properties: Maven 3.10.3 → 3.9.16.
- .gitignore: logs, .env y extensiones habituales de claves.
- README.md: documentación de estructura, ejecución, API y pruebas.

No se reubicaron más archivos durante esta intervención. Git ya registraba
Greeting.java y GreetingController.java movidos de la raíz del paquete a
exercises/helloworld antes de comenzar. Lasagna y Annalyn ya estaban en sus
carpetas por funcionalidad. Se conservó RestServiceApplicationTests/contextLoads.
La estructura final está documentada en el README; se añadió ConsoleInput como
único soporte compartido para la consola, además de docs/ para evidencias.

## Arquitectura y funcionalidades

Se mantiene Package by Feature, lógica Java independiente de Spring, records
para respuestas, un proyecto y un arranque web. Los runners delegan las reglas
en Greeter, Lasagna y AnnalynsInfiltration. No se duplicaron reglas en JavaScript.
El menú reutiliza run(Scanner), comparte una instancia y vuelve tras cada opción.
Entradas inválidas se reintentan y EOF termina limpiamente, sin System.exit.

Se conservó GET /greeting y AtomicLong. Se añadieron GET /api/exercises/lasagna
y GET /api/exercises/annalyn con validación y HTTP 400. Las firmas de Exercism se
mantienen. Las capas tienen límite para evitar overflow y el horno admite 0–40
minutos en las interfaces, sin cambiar las operaciones originales de Lasagna.

La web usa HTML/CSS/JavaScript nativo, fetch, navegación, formularios accesibles,
carga, errores y resultados con textContent. Incluye estilos responsive sin
fuentes, frameworks o servicios externos.

## Resultado Maven y pruebas reales

Último mvn clean verify: **BUILD SUCCESS**, duración 30.346 s.

| Clase | Ejecutadas | Fallos | Errores | Omitidas |
| --- | ---: | ---: | ---: | ---: |
| GreeterTest | 7 | 0 | 0 | 0 |
| GreetingControllerTest | 3 | 0 | 0 | 0 |
| LasagnaTest | 13 | 0 | 0 | 0 |
| LasagnaControllerTest | 11 | 0 | 0 | 0 |
| AnnalynsInfiltrationTest | 30 | 0 | 0 | 0 |
| AnnalynControllerTest | 9 | 0 | 0 | 0 |
| RestServiceApplicationTests | 1 | 0 | 0 | 0 |
| **Total** | **74** | **0** | **0** | **0** |

Los 30 casos booleanos usan resultados explícitos: 2 + 8 + 4 + 16 combinaciones.
Los imports MVC se verificaron en el JAR instalado de Spring Boot 4.1.3.
JUnit Jupiter 6.0.3 y AssertJ 3.27.7 son transitivos del starter existente.
Informes originales en target/surefire-reports y salida en build-validation.log.

JAR generado: target/rest-service-0.0.1-SNAPSHOT.jar, **20 016 120 bytes**.
Se ejecutó con java -jar y arrancó correctamente en 18080.
node --check validó la sintaxis de app.js.

## Ejecuciones por consola realizadas

Se ejecutaron realmente, mediante entrada canalizada:

- HelloWorldRunner: Roberto → Hello, Roberto!.
- LasagnaRunner: texto, negativos y 41 minutos se rechazaron; 2 capas/30 minutos
  produjeron 40, 10, 4 y 34.
- AnnalynRunner: yes se rechazó; false/false/true/true permitió las cuatro acciones.
- ExercisesRunner: opción 9 rechazada; opción 4 ejecutó los tres con nombre vacío;
  luego opciones 1, 2 y 3 individuales, retorno al menú y salida con 0.

Comandos independientes y del menú:

```powershell
java -cp target/classes com.example.restservice.exercises.helloworld.HelloWorldRunner
java -cp target/classes com.example.restservice.exercises.lasagna.LasagnaRunner
java -cp target/classes com.example.restservice.exercises.annalyn.AnnalynRunner
java -cp target/classes com.example.restservice.exercises.ExercisesRunner
```

## Integración HTTP real

8080 estaba ocupado por un proceso java, PID 32336. El primer arranque del JAR
falló por ese puerto ocupado. No se detuvo el proceso ajeno. Se inició el JAR con
un argumento temporal, sin modificar el puerto predeterminado:

```powershell
java -jar target/rest-service-0.0.1-SNAPSHOT.jar --server.port=18080
```

En 18080 se verificaron con aserciones los estados y cuerpos JSON:

| Solicitud | Resultado observado |
| --- | --- |
| /greeting | 200, Hello, World!, id positivo |
| /greeting?name=Roberto | 200, Hello, Roberto! |
| /api/exercises/lasagna?layers=2&minutes=30 | 200, seis campos y valores correctos |
| Lasagna con layers=-1 y minutes=41 | 400, detail comprensible |
| Lasagna sin minutes | 400, parámetro requerido |
| Annalyn false/false/true/true | 200, cuatro acciones permitidas |
| Annalyn true/true/false/false | 200, solo espiar permitido |
| Annalyn con knight=invalid | 400, detail comprensible |
| Annalyn sin parámetros | 400, parámetro requerido |
| / | 200, text/html, Java Learning Lab |
| /css/styles.css | 200, text/css, incluye reglas responsive |
| /js/app.js | 200, text/javascript, incluye fetch |

Son 12 comprobaciones HTTP sobre el JAR nuevo, adicionales a las 74 pruebas JUnit.
Una comprobación adicional confirmó /greeting en el proceso anterior de 8080
(200 y saludo predeterminado). Su raíz / respondió 404: ese proceso todavía no
sirve la interfaz nueva. Para ver la nueva versión en 8080 hay que reiniciar ese
proceso con el JAR actualizado cuando su propietario lo autorice.

## Límites y advertencias

La comprobación visual y la interacción fetch en un navegador real quedan
pendientes: chrome-devtools-cli agotó el tiempo de espera. Se consultó su guía
de troubleshooting y se solicitó al usuario una ruta/comando autorizado, como
exige esa habilidad. Se recibió la URL http://localhost:8080/, correspondiente
al proceso anterior. No se afirma haber validado visualmente escritorio o móvil.
Los recursos y endpoints sí se comprobaron por HTTP. No se ejecutó validación
oficial de Exercism ni un escaneo completo de dependencias.

Get-CimInstance no pudo leer las líneas de comando por permisos del entorno;
netstat y Get-Process sí permitieron identificar el PID y el ejecutable de 8080.
Las alertas WS-2026-0188, CVE-2026-19880 y CVE-2026-104721 permanecen abiertas:
Logback 1.5.38 es transitivo del starter de logging. Versiones corregidas,
severidad, fuentes y compatibilidad pendiente están en SECURITY.md.
La advertencia de agente dinámico de Mockito permanece visible; no impidió pruebas.

## Git y evidencias de formación

Se revisaron git diff, git diff --cached y git status. git diff --check no detectó
errores de whitespace; Git avisó conversiones LF/CRLF según su configuración.
Se comprobó con git check-ignore que target/, .idea/, .env, claves y logs están
ignorados. No hay archivos de target/ o .idea/ versionados. No se encontraron
nombres de secretos habituales en el inventario versionado; esto no sustituye
una revisión de contenido antes del commit. Se conserva el staging previo.

Capturar para el documento de formación:

1. java -version y mvn -version mostrando Java 21 y Maven 3.9.16.
2. Árbol por funcionalidad y mainClass del pom.
3. BUILD SUCCESS, total 74 y reportes Surefire; JAR generado.
4. Cada runner y el menú, con un ejemplo inválido y uno válido.
5. Respuestas 200/400 del cliente http/exercises.http.
6. Arranque del JAR y conflicto de 8080, documentando el puerto temporal.
7. Cuando esté disponible el navegador: tres formularios, resultados, error y
   vista móvil. Esta evidencia aún no se ha obtenido.
8. dependency:tree, alertas de IntelliJ y SECURITY.md.
9. git diff y git status, verificando exclusiones antes del commit.

Comandos sugeridos, **no ejecutados**, después de revisar todos los cambios:

```powershell
git status --short
git diff
git diff --cached
mvn clean verify
git add .gitignore .mvn/wrapper/maven-wrapper.properties README.md src http docs
git diff --cached --check
git diff --cached
git commit -m "Complete Java Learning Lab console REST web and tests"
git branch --show-current
# Solo con autorización posterior y la rama correcta:
git push origin <rama>
```

pom.xml ya tenía cambios locales al comenzar; revisarlos y prepararlos
explícitamente con git add pom.xml si se desean incluir. No se publicó nada.
