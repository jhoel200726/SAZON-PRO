# Declaración de uso de IA — Sazón Pro

## 1. Herramientas usadas
- Claude (Anthropic), modelo Claude Sonnet 5.5, en claude.ai.

## 2. Para qué la usé
- Revisar el proyecto contra la rúbrica de LP2 y la sesión S30, y detectar lo que faltaba.
- Migrar la base de datos a MySQL (`bd.sql`) y los SQL específicos de los repositorios.
- Seguridad: hash PBKDF2 (`Passwords.java`), JWT (`JwtService`, `JwtFilter`), roles y 401/403.
- Bean Validation en los DTO, `ApiError` y errores por campo.
- Front en React (React Hook Form + Zod), simulador del sistema externo, colección de Insomnia, README y conclusión.

## 3. Prompts principales
1. "usa la rubrica llamada 2_Proyecto_Personal_LP2 Y AGREGALE LO QUE FALTE A LOS SIGUIENTES PROYECTOS EN .ZIP Y YA ENTREGALOS TODO TERMINADO CON LO QUE VA A SER CALIFICADO EN BASE A LA RUBRICA HAZLO CON POCOS TOKENS"
2. "es este trata de un restaurante ahi modificale en base a lo que requiere el documento y lo que dice en el pptx pero hazlo bien para que luego me ayudes a subirle a git hub y hazle los cambios que sean necesarios para que quede bien y me mandas ya completo en .zip sin que falte nada , el front en react pero en el mismo proyecto la base de datos estoy trabajando en mysql con el usuario root y contraseña 2007 y la base de datos se llama sazon_pro y el soap elije el adecuado para el proyecto y hazlo con pocos tokens pero bien"
3. "PERO COMPLETA ESE ia.md Y AGREGALE A CADA PROYECTO BIEN ECHO Y CON POCOS TOKENS"

## 4. Qué generó la IA y qué modifiqué yo
- La IA generó: la migración a MySQL, `Passwords`, `JwtService`/`JwtFilter`, `AuthServlet`, los DTO con Bean Validation, el front React, el simulador, `docs/insomnia_collection.json`, el README y este archivo.
- Yo modifiqué/adapté: las reglas del restaurante (horario, 90 minutos, mesa activa), el teléfono ecuatoriano alineado con el `CHECK` de `bd.sql`, la semilla de platos, mesas y clientes, y los roles del sistema (ADMIN, MESERO, CONSULTA).
- Ejemplo concreto: la IA propuso guardar la clave del admin en `bd.sql`; yo la moví a la variable de entorno `ADMIN_PASSWORD` y el back la sincroniza al arrancar.

## 5. Un error de la IA que detecté y cómo lo corregí
- La primera versión de la validación del front no tenía el patrón de la cédula (10 dígitos), por lo que aceptaba valores que el back rechazaba con 400. Lo corregí agregando el patrón y la validación módulo 10, y confirmando que el error del back aparece en el campo.
- Al migrar a MySQL, las consultas de cruce de horario usaban `INTERVAL '1 minute'` (sintaxis de PostgreSQL); lo detecté al revisar los repositorios y lo cambié por `DATE_ADD(fecha_hora, INTERVAL ? MINUTE)`.

## 6. Partes escritas sin IA
- El tema (reservas de restaurante), el diseño de tablas y relaciones, la regla de disponibilidad de mesas, el CRUD por Servlet con capas y las pruebas manuales en el navegador y en Insomnia.
