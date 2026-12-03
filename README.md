# Sistema de gestión y seguimiento de alertas de ciberseguridad

**Autor:** Oscar J. L. V.
**Asignatura:** Persistencia de Datos  
**Entrega actual:** Unidad 3 actualizado  
**Estado:** Prototipo académico en desarrollo  

## Presentación

Este proyecto nace de interés por relacionar los conocimientos aprendidos. Su propósito es organizar el registro de alertas y facilitar la consulta de sus hallazgos técnicos, responsables y actividades de seguimiento ante alertas en ciberseguridad.

El desarrollo se ha realizado de forma progresiva durante la asignatura. Comencé con el almacenamiento de una alerta en PostgreSQL y posteriormente incorporé una interfaz gráfica, relaciones entre entidades y consultas para recuperar la información.

La versión de la Unidad 3 incorpora cinco entidades persistentes, clases DAO y consultas JPQL con filtros, ordenamiento y paginación.

> Este es un proyecto académico. No representa una plataforma oficial, ni acredita su implementación institucional. Para las demostraciones se deben utilizar datos ficticios.

## Necesidad que aborda

El seguimiento de una alerta requiere conocer qué se detectó, cuándo se registró, cuál es su severidad, quién está encargado de atenderla y qué acciones se han realizado.

El prototipo reúne esta información en una base de datos relacional. Los registros permanecen almacenados después de cerrar el programa y pueden recuperarse en otra ejecución.

## Funcionalidades

| Módulo | Operaciones disponibles |
|---|---|
| Alertas | Registrar, consultar, actualizar y anular registros mediante baja lógica. |
| Detalle técnico | Registrar, actualizar y consultar hallazgos asociados a una alerta. |
| Seguimiento y trazabilidad | Consultar el expediente y registrar novedades de atención. |
| Personal | Registrar y consultar personal, incluyendo búsquedas y filtro por estado activo. |
| Consultas | Filtrar información, ordenar resultados y recorrer páginas. |

El expediente reúne los datos generales de la alerta, sus detalles técnicos, las relaciones registradas y el historial de seguimiento disponible.

## Modelo de datos

El proyecto utiliza cinco entidades:

| Entidad | Responsabilidad |
|---|---|
| `Alerta` | Representa el registro principal: fecha, descripción, severidad, responsable, estado y condición de vigencia. |
| `DetalleTecnico` | Almacena los hallazgos de una alerta, como descripción, CVE, TTP, vector de ataque y estado de validación. |
| `Seguimiento` | Conserva las actividades realizadas, con fechas, autor declarado, acción, descripción y resultado. |
| `RelacionAlerta` | Representa un vínculo entre una alerta de origen y otra relacionada. |
| `Personal` | Almacena grado, apellidos, nombres y condición de actividad del personal. |

### Relaciones entre entidades

- Una alerta puede tener varios detalles técnicos.
- Una alerta puede tener varios registros de seguimiento.
- Cada relación entre alertas identifica una alerta de origen y una alerta relacionada.
- Una persona puede estar asociada como responsable de varias alertas.

En el código, los vínculos se representan mediante referencias con `@ManyToOne` y columnas de unión con `@JoinColumn`.

La existencia de la entidad `RelacionAlerta` no significa que todas sus operaciones dispongan de un formulario completo en esta versión.

## Estados de atención

| Estado | Significado |
|---|---|
| `REGISTRADA` | La alerta fue ingresada al sistema. |
| `EN_ANALISIS` | La información se encuentra en revisión. |
| `EN_TRATAMIENTO` | Se realizan acciones para atender la alerta. |
| `CERRADA` | Se registró la finalización de su atención. |

Al registrar una alerta nueva, el programa establece el estado `REGISTRADA`. Los cambios posteriores se realizan mediante la actualización del registro.

El prototipo todavía no exige evidencias ni aprobaciones para cambiar de estado o cerrar una alerta.

## Anulación y conservación de registros

Cerrar una alerta y anularla son operaciones diferentes.

Una alerta cerrada terminó su atención y conserva su vigencia. Una alerta anulada fue invalidada, por ejemplo, por duplicidad o por un ingreso incorrecto.

La anulación:

- Cambia el atributo `activo` a `false`.
- Conserva el motivo de anulación.
- Mantiene el registro almacenado en PostgreSQL.
- Permite consultar sus antecedentes.

La opción **Mostrar anuladas** permite incluir esos registros en los resultados. Marcarla no reactiva las alertas.

## Consultas JPQL

Las consultas trabajan con entidades y atributos Java. Hibernate se encarga de traducirlas a las instrucciones SQL correspondientes.

| Clase | Consulta implementada |
|---|---|
| `AlertaDAO` | Consulta alertas por descripción o responsable, permite incluir anuladas y ordena por fecha e ID descendentes. |
| `DetalleTecnicoDAO` | Recupera los campos de los detalles técnicos asociados a una alerta y los ordena por ID descendente. |
| `PersonalDAO` | Consulta por apellidos, nombres o grado, permite incluir inactivos y ordena por apellidos, nombres e ID. |

Se utilizan parámetros para incorporar los valores de búsqueda.

La paginación se implementa mediante:

- `setFirstResult()`: establece desde qué posición recuperar resultados.
- `setMaxResults()`: limita la cantidad de resultados de cada página.

La interfaz presenta hasta diez registros por página. Al cambiar la búsqueda, se reinicia la navegación.

## Persistencia y transacciones

Las entidades utilizan anotaciones de Jakarta Persistence, como `@Entity`, `@Id`, `@Column` y las anotaciones de relación.

La unidad de persistencia se denomina `AlertasPU` y se configura en:

`gestion_alertas/src/main/resources/META-INF/persistence.xml`

El programa utiliza `EntityManager` para consultar y modificar los datos.

Las operaciones de escritura se ejecutan dentro de transacciones:

1. Iniciar la transacción.
2. Realizar la operación.
3. Confirmar los cambios con `commit()`.
4. Si ocurre un error, revertir la transacción activa con `rollback()`.

Las consultas principales se encuentran en los DAO. Algunas operaciones de escritura todavía permanecen en las clases de interfaz.

## Interfaz y concurrencia

La aplicación utiliza Java Swing para presentar formularios, botones, tablas y mensajes.

Las tareas de acceso a datos se ejecutan mediante `SwingWorker` para mantener disponible la interfaz mientras se procesa la operación.

Cada operación debe utilizar su propio `EntityManager`; este objeto no debe compartirse entre tareas concurrentes.

En el registro de seguimiento se solicita un bloqueo `PESSIMISTIC_WRITE` sobre la alerta dentro de la transacción. Este control se aplica a esa operación; no constituye un control general de todas las modificaciones.

Las entidades de esta versión no incorporan `@Version` para bloqueo optimista.

## Tecnologías utilizadas

| Tecnología | Aplicación |
|---|---|
| Java | Desarrollo de clases y operaciones. |
| Java Swing | Interfaz gráfica de escritorio. |
| Jakarta Persistence | Anotaciones e interfaces de persistencia. |
| Hibernate ORM | Mapeo objeto-relacional y ejecución de operaciones de persistencia. |
| PostgreSQL | Almacenamiento relacional. |
| Maven | Administración de dependencias y compilación. |
| Apache NetBeans | Entorno de desarrollo. |
| pgAdmin | Inspección de tablas y verificación de datos. |

## Organización del código

El proyecto Maven se encuentra dentro de la carpeta `gestion_alertas`.

| Ubicación | Contenido |
|---|---|
| `gestion_alertas/pom.xml` | Dependencias, configuración de compilación y clase principal. |
| `gestion_alertas/src/main/java/ec/monitoreo/alertas/Gestion_alertas.java` | Inicio de la aplicación e interfaz principal. |
| `gestion_alertas/src/main/java/ec/monitoreo/alertas/PanelTrazabilidad.java` | Consulta del expediente y registro de novedades. |
| `gestion_alertas/src/main/java/ec/monitoreo/alertas/model/` | Las cinco entidades persistentes. |
| `gestion_alertas/src/main/java/ec/monitoreo/alertas/dao/` | Consultas de alertas, detalles técnicos y personal. |
| `gestion_alertas/src/main/java/ec/monitoreo/alertas/view/PanelPersonal.java` | Interfaz del módulo de personal. |
| `gestion_alertas/src/main/resources/META-INF/persistence.xml` | Configuración de la unidad de persistencia y conexión. |

La carpeta `target` contiene archivos generados durante la compilación. Maven puede volver a crearla y no forma parte del código fuente que se debe editar.

## Configuración y ejecución

1. Instalar un JDK compatible con la compilación configurada para Java 21, Maven y PostgreSQL.
2. Descargar o clonar el repositorio.
3. Abrir en NetBeans la carpeta `gestion_alertas`, donde está `pom.xml`.
4. Crear en PostgreSQL la base de datos `bd_grupociberdefensa`.
5. Abrir `src/main/resources/META-INF/persistence.xml`.
6. Configurar el servidor, puerto, nombre de base, usuario y contraseña del entorno local.
7. Permitir que Maven descargue las dependencias.
8. Ejecutar **Limpiar y construir**.
9. Ejecutar la clase `ec.monitoreo.alertas.Gestion_alertas`.

La contraseña real debe configurarse localmente y no publicarse en el repositorio.

La propiedad `hibernate.hbm2ddl.auto=update` permite crear o ajustar el esquema durante la práctica. No crea la base de datos y debe revisarse antes de utilizarse en otros entornos.

## Recorrido de demostración

1. Abrir la aplicación.
2. Pulsar **Nuevo / Limpiar**.
3. Ingresar una descripción de prueba, seleccionar severidad y responsable.
4. Pulsar **Registrar** y comprobar el ID asignado.
5. Seleccionar una alerta, modificar sus datos y pulsar **Actualizar**.
6. Abrir **Detalle técnico** y registrar un hallazgo para la alerta seleccionada.
7. Consultar los detalles almacenados.
8. Abrir **Seguimiento y trazabilidad** para consultar el expediente y agregar una novedad.
9. Realizar búsquedas y utilizar los controles de paginación cuando existan más de diez coincidencias.
10. Anular una alerta de prueba, indicar el motivo y consultarla mediante **Mostrar anuladas**.
11. Verificar los registros desde pgAdmin.

El botón **Nuevo / Limpiar** prepara el formulario; no elimina información almacenada.

## Aprendizajes

Con el desarrollo comprendí cómo relacionar clases Java con tablas y cómo representar vínculos mediante claves foráneas. También trabajé con consultas JPQL, parámetros, transacciones y paginación.

Separar las consultas en clases DAO me ayudó a ubicar el acceso a datos y a comprender mejor el recorrido entre la interfaz, las entidades y PostgreSQL.

La verificación desde pgAdmin permitió contrastar los mensajes de la aplicación con los registros almacenados.

Para desarrollar el proyecto utilicé material de clase, documentación técnica y asistencia de inteligencia artificial como apoyo. Continúo revisando los componentes incorporados para comprender su funcionamiento y explicarlos.

## Alcance y mejoras pendientes

El prototipo permite demostrar persistencia, relaciones entre entidades y operaciones desde una interfaz de escritorio.

Como mejoras posteriores se consideran:

- Completar el formulario para vincular alertas.
- Incorporar autenticación y permisos.
- Asociar las acciones a la identidad del usuario autenticado.
- Registrar una auditoría completa de las modificaciones.
- Ampliar filtros por fecha, severidad y estado.
- Incorporar reportes y exportación.
- Completar la separación entre interfaz, lógica de aplicación y persistencia.
- Ampliar los controles de concurrencia.
- Fortalecer la validación de los datos técnicos.
- Ampliar las pruebas de funcionamiento y manejo de errores.

El historial de seguimiento registra novedades de atención; no equivale a una auditoría automática de todos los cambios.

## Documentación de referencia

- Material y guías de la asignatura Persistencia de Datos.
- [Jakarta Persistence](https://jakarta.ee/specifications/persistence/)
- [Hibernate ORM](https://hibernate.org/orm/documentation/)
- [PostgreSQL](https://www.postgresql.org/docs/)
- [Java Swing](https://docs.oracle.com/javase/tutorial/uiswing/)
- [Apache Maven](https://maven.apache.org/guides/)

## Nota sobre los datos

Los ejemplos corresponden a prácticas académicas. Los valores ingresados en campos como CVE, direcciones IP o descripciones no deben interpretarse como indicadores de amenazas verificados.

El repositorio público debe mantenerse libre de credenciales, información reservada y datos operativos institucionales.
