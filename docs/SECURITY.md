# Revisión de dependencias — 2026-12-13

> Actualización: consultar [la auditoría final de calidad y seguridad](QUALITY-SECURITY-AUDIT.md)
> para las 14 alertas reportadas, scopes de ejecución/pruebas, disponibilidad
> comprobada y propuesta de POM pendiente de aprobación. El detalle siguiente
> conserva el análisis inicial de Logback y las diferencias entre proveedores.

Se ejecutó mvn dependency:tree correctamente. No se agregaron dependencias ni se
cambiaron versiones administradas por Spring Boot 4.1.3. No se desactivaron
inspecciones. Esta revisión dirigida no equivale a un escaneo completo.

## Dependencia instalada y ruta

```text
com.example:rest-service:0.0.1-SNAPSHOT
└─ spring-boot-starter-webmvc:4.1.3
   └─ spring-boot-starter:4.1.3
      └─ spring-boot-starter-logging:4.1.3
         └─ ch.qos.logback:logback-classic:1.5.38
            └─ ch.qos.logback:logback-core:1.5.38
```

| Alerta | Hallazgo y severidad publicada | Corrección publicada |
| --- | --- | --- |
| WS-2026-0188 | Logback: eventos serializados con ciclos pueden provocar denegación de servicio en receptores socket. IBM atribuye a Mend CVSS 3.1 de 7.5 (alta). | 1.6.6 según IBM y notas de Logback. |
| CVE-2026-19880 | Logback-classic: traversal de rutas con MDC en SiftingAppender. NVD indica rango 0.9.14–1.6.2, sin evaluación CVSS propia. | 1.6.3, con corrección posterior relacionada. |
| CVE-2026-104721 | Logback-classic: protección incompleta del caso anterior. Red Hat publica impacto moderado y CVSS 3 de 5.6. | 1.6.5 según notas de Logback. |

Fuentes consultadas:

- [IBM, boletín que incluye WS-2026-0188](https://www.ibm.com/support/pages/node/7299876).
- [NVD, CVE-2026-19880](https://nvd.nist.gov/vuln/detail/CVE-2026-19880).
- [Red Hat, CVE-2026-104721](https://access.redhat.com/security/cve/cve-2026-104721).
- [Notas del fabricante Logback](https://logback.qos.ch/news.html), versiones 1.6.3, 1.6.5 y 1.6.6.

La versión instalada 1.5.38 está por debajo de las correcciones publicadas;
las alertas permanecen abiertas. El código y configuración inspeccionados no
configuran SiftingAppender, MDC basado en entradas HTTP ni receptores socket.
No observar esas rutas de explotación no demuestra que la biblioteca sea segura.

## Pendientes y compatibilidad

Contrastar en IntelliJ los componentes y rangos exactos del proveedor, incluyendo
posibles backports en la rama 1.5.x. No se accedió a la base privada de Mend ni se
ejecutó el escáner de IntelliJ. No se pudo demostrar corrección en 1.5.38.

El fabricante presenta 1.6.x como sucesora de 1.5.x con requisitos Java compatibles,
pero advierte cambios en configuraciones condicionales Janino. Una migración
conjunta de core/classic requiere validar la integración de logging de Boot,
arranque y pruebas. Se conserva el BOM solicitado: no se afirma compatibilidad
de una sobrescritura que no se probó. Priorizar una versión de mantenimiento de
Boot que administre la corrección o evaluar una sobrescritura documentada después.

La suite muestra la advertencia de Mockito sobre carga dinámica de su agente en
Java 21. No se ocultó con flags o supresiones; las pruebas pasan. Revisar el agente
recomendado por Mockito antes de migrar de JDK.
