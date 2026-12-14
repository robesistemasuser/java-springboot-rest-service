# Auditoría final de calidad y seguridad — 2026-12-13

Esta revisión amplía SECURITY.md y VALIDATION.md. Las dependencias no se han
actualizado: el usuario pidió aprobar previamente cualquier propuesta. No se
realizaron commit, push, exclusiones ni supresiones de inspecciones.

## Advertencias y cambios de código

**application.properties:** se conserva `spring.mvc.problemdetails.enabled=true`.
El JAR instalado spring-boot-webmvc-4.1.3.jar contiene esta propiedad en
META-INF/spring-configuration-metadata.json, de tipo Boolean y valor por defecto
false, asociada a WebMvcProperties.Problemdetails. Su descripción indica soporte
RFC 9457. Es una propiedad válida, también documentada por
[Spring Boot](https://docs.spring.io/spring-boot/reference/web/servlet.html).
Las pruebas MockMvc y las peticiones HTTP verifican los errores con detail.
No se ejecutó una nueva inspección de IntelliJ: su aviso Unused property queda
pendiente de resincronización Maven y revisión del soporte Spring del IDE.
No se borra ni se añade una propiedad ficticia para silenciarlo.

**app.js:** se sustituyó el throw capturado en el mismo try/catch por una rama
explícita para respuestas HTTP fallidas. Se muestra detail, message o el código
HTTP, incluso cuando el cuerpo de error no es JSON o es null. Un return termina
esa respuesta y finally restaura botón y aria-busy. Se conservan fetch, timeout,
errores de conexión, estado de carga y uso de textContent. No se añadieron
supresiones. La nueva forma elimina la causa de la advertencia; no se afirma
haber vuelto a ejecutar el inspector de IntelliJ.

Se añadió src/test/js/app.test.cjs con el ejecutor nativo de Node, sin npm ni
dependencias nuevas. Son pruebas del flujo asíncrono con DOM/fetch simulados;
no equivalen a un navegador real. Cubren éxito, Problem Details, message, cuerpo
null, error HTTP no JSON, fallo de conexión, timeout, JSON inválido en respuesta
exitosa, validación del formulario y estado de carga pendiente.

## Dependencias directas y transitivas

Se ejecutaron mvn dependency:tree y mvn help:effective-pom. Java efectivo: 21;
UTF-8 y mainClass explícita se conservan. Tener un artefacto en dependencyManagement
del POM efectivo no significa que esté incorporado: se contrastó con el árbol y
con BOOT-INF/lib del JAR.

| Directa | Versión | Scope |
| --- | --- | --- |
| spring-boot-starter-webmvc | 4.1.3 | compile / ejecución |
| spring-boot-starter-webmvc-test | 4.1.3 | test |

Todas las bibliotecas reportadas son transitivas:

```text
starter-webmvc:4.1.3
├─ starter:4.1.3 → starter-logging:4.1.3
│  └─ logback-classic:1.5.38 → logback-core:1.5.38
└─ starter-tomcat:4.1.3 → starter-tomcat-runtime:4.1.3
   ├─ tomcat-embed-core:11.0.27
   ├─ tomcat-embed-el:11.0.27
   └─ tomcat-embed-websocket:11.0.27

starter-webmvc-test:4.1.3 → starter-test:4.1.3 [test]
├─ mockito-core:5.23.0 → objenesis:3.3
└─ jsonassert:1.5.3 → android-json:0.0.20131108.vaadin1
```

Objenesis y Android JSON no están en el JAR ejecutable. El scope runtime del
Objenesis declarado por Mockito se convierte en test en este proyecto por su
ruta desde el starter de pruebas. El riesgo de herramientas de prueba/CI sigue
existiendo y se documenta; no se cierra la alerta por ese motivo.

## Alertas y alcance

La columna Mend reproduce las puntuaciones entregadas por el usuario, sin
atribuirles una verificación directa de la base privada. Las valoraciones del
fabricante pueden diferir: no se mezclan CVSS v3/v4 ni etiquetas de proveedores.
Todas las alertas permanecen abiertas hasta actualizar y volver a escanear.

### Ejecución: Logback Classic 1.5.38

| Identificador | Mend | Condición / impacto | Corrección publicada |
| --- | ---: | --- | --- |
| WS-2026-0188 | 7.5 | Receptor socket y eventos serializados cíclicos; DoS. | 1.6.6 |
| CVE-2026-19880 | 7.3 | SiftingAppender y discriminador MDC influenciable; traversal. | 1.6.3 |
| CVE-2026-104721 | 7.3 | Corrección anterior incompleta; traversal por MDC. | 1.6.5 |

No se configuran esos receptores o appenders en el proyecto inspeccionado.
Eso limita las rutas observadas, pero no demuestra ausencia de vulnerabilidades.
Fuentes: [notas Logback](https://logback.qos.ch/news.html),
[NVD 19880](https://nvd.nist.gov/vuln/detail/CVE-2026-19880),
[Red Hat 104721](https://access.redhat.com/security/cve/cve-2026-104721) y
[boletín IBM con WS-2026-0188](https://www.ibm.com/support/pages/node/7299876).
NVD no presenta puntuación propia para 19880; Red Hat publica 5.6 para 104721.
Estas diferencias no invalidan las alertas de Mend.

### Ejecución: Tomcat Embed 11.0.27

Apache incluye los nueve casos siguientes en las correcciones de **11.0.29**.
Tomcat 11.0.28 no se publicó. La tabla resume el
[aviso oficial](https://tomcat.apache.org/security-11.html).

| Artefacto | Identificador | Mend | Superficie afectada |
| --- | --- | ---: | --- |
| Core | CVE-2026-116561 | 9.1 | Jakarta Authentication: AuthException en secureResponse produce 200 incorrecto. |
| Core | CVE-2026-118028 | 9.1 | RewriteValve: continúa ejecución tras reglas F/G/R. |
| Core | CVE-2026-116830 | 7.5 | Recursos de conexión HTTP/2; DoS. |
| Core | CVE-2026-118233 | 7.5 | Recursos de HTTP upgrade; DoS. |
| Core | CVE-2026-118436 | 7.5 | CGIServlet con POST chunked; DoS. |
| Core | CVE-2026-117517 | 7.3 | Corrección incompleta de CVE-2026-25854; descripción pública limitada. |
| Core | CVE-2026-106012 | 7.3 | security-role-ref en dispatch/forward; autorización incorrecta. |
| Core | CVE-2026-121649 | 5.3 | ExpiresFilter elimina Cache-Control privado; exposición por caché. |
| WebSocket | CVE-2026-116600 | 7.5 | Fuga de memoria con integración OWB; DoS. |

No se encontraron configuraciones de CGI, RewriteValve, Jakarta Authentication,
ExpiresFilter, OWB, roles de seguridad ni endpoints WebSocket propios. Tampoco
se habilita HTTP/2 explícitamente en application.properties. Tomcat y su soporte
de upgrade están presentes en ejecución: no se declara que todos los casos sean
inexplotables ni se excluyen módulos necesarios.
El propio fabricante asigna niveles diferentes a varios casos; por ejemplo
116561 figura como Low. Se conserva la puntuación Mend como dato de su informe.

### Exclusivas de pruebas

| Dependencia instalada | Identificador | Mend | Alcance y corrección |
| --- | --- | ---: | --- |
| Objenesis 3.3 | CVE-2026-116486 | 4.5 | Caché de instanciadores compartida entre classloaders con clases homónimas: confusión de tipos. Corregida en 3.6. |
| Android JSON 0.0.20131108.vaadin1 | CVE-2026-110974 | 5.3 | JSON profundamente anidado puede agotar la pila al parsearse. No habrá versión corregida del artefacto. |

Fuentes: [aviso del mantenedor de Objenesis](https://github.com/easymock/objenesis/security/advisories/GHSA-743r-26gf-97ff)
y [registro oficial de Vaadin en CVE List](https://raw.githubusercontent.com/CVEProject/cvelistV5/main/cves/2026/110xxx/CVE-2026-110974.json).
Vaadin recomienda reemplazar Android JSON por una implementación con límite de
anidamiento, por ejemplo org.json:json desde 20231013. No basta con retirar el
parser que necesita JSONAssert. Las fixtures locales se controlan en el repo;
no se expone este parser como endpoint REST del JAR de producción.

## Disponibilidad real y prioridad de actualización

Se consultó directamente el
[metadata de Maven Central para Boot](https://repo.maven.apache.org/maven2/org/springframework/boot/spring-boot-dependencies/maven-metadata.xml)
y se descargaron sus POM de BOM, sin modificar el pom del proyecto:

| Boot estable publicado en 4.1.x | Logback del BOM | Tomcat del BOM |
| --- | --- | --- |
| 4.1.0 | 1.5.34 | 11.0.22 |
| 4.1.1 | 1.5.38 | 11.0.24 |
| 4.1.2 | 1.5.38 | 11.0.27 |
| 4.1.3 | 1.5.38 | 11.0.27 |

No existe una versión estable posterior de la rama 4.1.x en el metadata
consultado. No se propone una versión inventada ni una migración de rama.
Se priorizará un parche de Boot que gestione las correcciones cuando se publique.

Se comprobó HTTP 200 mediante HEAD en Maven Central para estos JAR:

- logback-classic y logback-core **1.6.8**.
- tomcat-embed-core, tomcat-embed-el y tomcat-embed-websocket **11.0.29**.
- objenesis **3.6**.
- org.json:json **20231013** y **20261213**.

Rutas bajo https://repo.maven.apache.org/maven2/ usando las coordenadas habituales.
También se comprobaron los POM de Classic 1.6.8, Tomcat Core 11.0.29 y Objenesis
3.6. El [metadata de org.json](https://repo.maven.apache.org/maven2/org/json/json/maven-metadata.xml)
publica 20261213 como release. El
[metadata de JSONAssert](https://repo.maven.apache.org/maven2/org/skyscreamer/jsonassert/maven-metadata.xml)
mantiene 1.5.3 como última estable; 2.0-rc1 es preliminar y no se propone.
La existencia de artefactos y una corrección publicada no acreditan por sí solas
compatibilidad con esta aplicación ni ausencia de otras vulnerabilidades.

## Propuesta concreta de POM — requiere aprobación; NO aplicada

Al no existir parche 4.1.x disponible, se propone una excepción acotada y
documentada al BOM, manteniendo el parent 4.1.3 y Java 21:

1. Actualizar conjuntamente Logback Classic/Core con la propiedad logback.version.
2. Actualizar conjuntamente los módulos Tomcat con tomcat.version.
3. Gestionar explícitamente Objenesis 3.6, ya que su 3.3 viene del POM de Mockito
   5.23.0 y no de una propiedad objenesis.version del BOM efectivo.
4. Sustituir exclusivamente el parser Android JSON de pruebas por org.json, sin
   retirar JSONAssert ni cambiar el scope test del parser.

Adiciones propuestas en properties (conservar las existentes):

```xml
<logback.version>1.6.8</logback.version>
<tomcat.version>11.0.29</tomcat.version>
```

Bloque nuevo dependencyManagement antes de dependencies:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.objenesis</groupId>
            <artifactId>objenesis</artifactId>
            <version>3.6</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

Añadir esta exclusión al starter-webmvc-test existente y añadir el reemplazo
como dependencia de pruebas, conservando JSONAssert transitivo:

```xml
<exclusions>
    <exclusion>
        <groupId>com.vaadin.external.google</groupId>
        <artifactId>android-json</artifactId>
    </exclusion>
</exclusions>
```

```xml
<dependency>
    <groupId>org.json</groupId>
    <artifactId>json</artifactId>
    <version>20261213</version>
    <scope>test</scope>
</dependency>
```

Justificación de compatibilidad por validar: Logback declara la rama 1.6.x como
sucesora de 1.5.x, con cambios en condicionales Janino; no hay configuración
Janino propia en este proyecto. Tomcat conserva la línea 11.0.x. Objenesis sigue
en su rama 3.x. org.json ofrece las clases org.json usadas por JSONAssert, pero
la compatibilidad de APIs y comportamiento requiere pruebas específicas.
No se han compilado ni ejecutado estas versiones propuestas contra el proyecto.

Después de aprobar: aplicar el POM, resolver árbol y POM efectivo, comprobar que
se alinean Classic/Core y los tres módulos Tomcat, ejecutar clean verify y Node,
añadir una prueba real de JSONAssert con el parser nuevo, revisar ausencia de
clases org.json duplicadas, ejecutar runners/REST/web y volver a escanear en
IntelliJ/Mend. Evaluar además las demás alertas que aparezcan con las versiones
nuevas. Solo entonces se podrá informar qué alertas se cerraron.

## Validación ejecutada con el POM actual

- mvn clean verify: **BUILD SUCCESS**, 38.772 s.
- **74 JUnit/MockMvc:** 74 exitosas, 0 fallos, 0 errores, 0 omitidas.
- **10 Node:** 10 exitosas, 0 fallos, 0 canceladas, 0 omitidas.
- node --check de app.js: correcto.
- JAR reempaquetado y ejecutado con Java 21 en puerto temporal 18080.
- HelloWorldRunner, LasagnaRunner, AnnalynRunner y menú ejecutados con aserciones
  de salida; entradas incorrectas, ejecución conjunta e individual verificadas.

Node se ejecuta aparte; Maven no ejecuta esas diez pruebas automáticamente.
La validación de navegador no se debe inferir de los tests con DOM simulado.
Resultados de integración y cierre se registran al final de este informe.

Comprobaciones adicionales realizadas sobre http://localhost:18080/:

- **12 comprobaciones HTTP exitosas:** saludo predeterminado y personalizado;
  Lasagna válida, inválida y sin minutes; Annalyn favorable, desfavorable,
  booleano inválido y sin parámetros; HTML, CSS y JavaScript actualizado.
- Los 400 incluyen application/problem+json y detail. Se confirma así el efecto
  real de la propiedad que el IDE marca como no utilizada.
- 8080 permanece ocupado por el proceso anterior; no se detuvo ni se modificó
  permanentemente el puerto. El JAR de esta auditoría se arrancó con
  --server.port=18080 y respondió a las peticiones.
- Chrome cargó la página y su árbol accesible mostró navegación y formulario
  Hello World. No se completó el clic de envío: la automatización devolvió
  coordenadas fuera de los límites de ventana y la captura posterior no mostró
  la superficie esperada. Se detuvo esa interacción para no actuar sobre otra
  aplicación. Queda pendiente la validación visual/interactiva completa y móvil.
- El host de automatización de pestañas informó que no estaba disponible.
  No se atribuye éxito de navegador a los tests de Node ni a las peticiones HTTP.
- Node usado: v20.20.0. Los diez casos de frontend no agregan dependencias Maven.
- Evidencias locales ignoradas por Git: audit-build.log, audit-dependencies.log,
  target/audit-effective-pom.xml y target/audit-dependency-tree.txt.

## Publicación y riesgos pendientes

El POM y el staging previo se conservan. No se recomienda presentar este estado
como libre de vulnerabilidades. Antes de publicar: resolver/aprobar la propuesta,
volver a escanear dependencias y documentar cualquier riesgo aceptado.
El aviso de carga dinámica del agente de Mockito permanece visible.
No se añadieron flags para ocultarlo. No se ejecutó el escáner privado de Mend
ni las inspecciones del IDE; no hay evidencia suficiente para cerrar sus alertas.

Revisión sugerida antes de preparar un commit, sin ejecutarlo automáticamente:

```powershell
mvn clean verify
node --test src/test/js/app.test.cjs
git diff
git diff --cached
git status --short
git diff --check
```

Preparar solo archivos revisados, inspeccionar git diff --cached y después
solicitar autorización para git commit y git push. El informe previo VALIDATION.md
incluye comandos de publicación ilustrativos, no ejecutados.
