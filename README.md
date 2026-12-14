# FitCore 24/7

Aplicación de escritorio para gestionar socios y suscripciones de un gimnasio. El proyecto se plantea como una solución grupal en Java, organizada con MVC y capas, para demostrar los contenidos de programación orientada a objetos y persistencia relacional.

## Alcance del caso

El elemento principal del sistema es la **suscripción**. Cada suscripción pertenece a un socio y puede ser de uno de estos tipos:

- **PlanSoloGimnasio (PSG):** zona de acceso (Cardio, Pesas o Completa) y de 0 a 4 pases de invitado al mes.
- **PlanConEntrenamiento (PCE):** de 1 a 6 sesiones semanales y especialidad (Fuerza, Funcional o Rehabilitación).

Ambos tipos comparten código, socio, duración, modalidad de pago y estado. El código sigue el formato `PSG-0000`, es único y no se puede cambiar después del registro. La duración va de 1 a 12 meses; la modalidad es Contado, Débito/Transferencia o Crédito. El estado sigue el orden Pendiente → Activa → Finalizada y toda suscripción nueva comienza Pendiente.

El socio tiene RUT chileno válido, nombre completo obligatorio y teléfono de 9 dígitos. Un socio puede tener varias suscripciones.

## Cálculo y reglas del negocio

El costo mensual se calcula según el tipo y la modalidad de pago:

- **PSG:** $25.000 base, más $6.000 por zona Completa y $2.500 por cada pase de invitado. Contado descuenta $2.000; Débito/Transferencia no modifica el valor; Crédito agrega $1.500.
- **PCE:** $45.000 base, más $8.000 por sesión semanal y $5.000 por especialidad Rehabilitación. Contado descuenta $3.000; Débito/Transferencia no modifica el valor; Crédito agrega $2.000.

El total del período corresponde al costo mensual por la duración en meses. El detalle de cobro presenta el desglose del cálculo.

Se consideran estos límites, aplicados en la capa de repositorio/servicio:

- Hasta 3 suscripciones asociadas a cada socio.
- Hasta 20 PSG y 10 PCE vigentes. Para estos topes, las suscripciones Finalizadas no cuentan.

## Funcionalidades contempladas

### Requisitos funcionales

- **RF1 — Registrar suscripción:** capturar una suscripción en un formulario de una vista secundaria, asociándola a un socio previamente registrado o registrando al socio en ese momento.
- **RF2 — Listar suscripciones:** mostrar en la tabla de la vista principal todas las suscripciones con código, tipo, socio asociado, estado y valor calculado.
- **RF3 — Buscar:** filtrar en tiempo real por código de suscripción o por un dato del socio asociado.
- **RF4 — Editar:** abrir el formulario con los datos de la suscripción seleccionada precargados; el código debe permanecer bloqueado. Al guardar, la tabla debe reflejar los cambios.
- **RF5 — Eliminar:** permitir eliminar la suscripción seleccionada después de solicitar confirmación al usuario.
- **RF6 — Campos según tipo:** al elegir el tipo de plan, habilitar únicamente los campos específicos que correspondan a ese tipo.
- **RF7 — Estilos visuales:** aplicar una hoja de estilos propia de la aplicación a todas las vistas.
- **RF8 — Persistencia relacional:** guardar toda la información en una base de datos MySQL u Oracle y conservarla al cerrar y volver a abrir la aplicación. No usar archivos de texto, JSON u otro formato para almacenar los datos.

El formulario también validará campos obligatorios, formatos, rangos y opciones cerradas, y mostrará mensajes que indiquen qué corregir cuando un dato no sea válido.

## Tecnologías y conceptos

- Java 21 y Maven, en IntelliJ IDEA o NetBeans.
- JavaFX para la interfaz de escritorio, con vistas FXML y sus controladores.
- MVC y separación en capas para organizar interfaz, lógica de negocio y acceso a datos.
- Clases, objetos, encapsulamiento, herencia, abstracción, polimorfismo, interfaces y colecciones.
- SQL con JDBC, consultas parametrizadas y patrón DAO/Repository para acceder a una base de datos relacional MySQL (XAMPP / phpMyAdmin).

## Infraestructura y responsabilidades

```text
Vista JavaFX (FXML/CSS) → Controller → Service → Repository → DAO JDBC → MySQL
```

- **Controller:** conecta eventos de la interfaz con los servicios; no contiene SQL ni reglas centrales del negocio.
- **Service:** aplica validaciones y reglas de negocio, como cálculos, límites y cambios de estado.
- **Repository:** ofrece a los servicios operaciones del dominio y coordina el uso de uno o varios DAO; no construye consultas SQL.
- **DAO:** define contratos de persistencia. Su implementación JDBC ejecuta SQL parametrizado y convierte filas a objetos del modelo.
- **Config:** configura la conexión JDBC (`DatabaseConfig`) leyendo `.env` o valores locales por defecto de XAMPP.
- **Model:** entidades, jerarquía de suscripciones, interfaz `Facturable` y enumeraciones del dominio.

### Estructura del proyecto

```text
Examen_OOP-main/
├── db/
│   ├── schema_fitcore.sql      # Script DDL/DML en 3FN para MySQL (XAMPP)
│   └── mer_fitcore.md          # Modelo Entidad-Relación y justificación 3FN
├── src/main/java/cl/fitcore/
│   ├── app/                    # MainApp (JavaFX)
│   ├── config/                 # DatabaseConfig (JDBC)
│   ├── controller/             # MainController y SuscripcionFormController
│   ├── exception/              # ValidacionException, ReglaNegocioException, PersistenciaException
│   ├── model/                  # Socio, Suscripcion, PlanSoloGimnasio, PlanConEntrenamiento, Facturable
│   │   └── enums/              # EstadoSuscripcion, ModalidadPago, ZonaAcceso, Especialidad
│   ├── persistence/dao/        # Interfaces SocioDAO y SuscripcionDAO
│   │   └── jdbc/               # Implementaciones SocioDAOJdbc y SuscripcionDAOJdbc
│   ├── repository/             # SocioRepository y SuscripcionRepository
│   └── service/                # SocioService y SuscripcionService
├── src/main/resources/cl/fitcore/
│   ├── css/                    # styles.css
│   └── view/                   # main-view.fxml y suscripcion-form-view.fxml
└── src/test/java/cl/fitcore/   # Pruebas unitarias JUnit 5
```

## Equipo

| Integrante | Rol |
| --- | --- |
| Benjamin ([Tase](https://github.com/Tasesho)) Vasquez | Líder técnico |
| Juan Chavez | Desarrollador |
| Alan Apablaza | Desarrollador |

## Documentación del proyecto

- [Guía para colaborar](COLABORAR.md): clonación, sincronización y flujo de trabajo compartido en `main`.
- [Changelog](CHANGELOG.md): registro de cambios relevantes del proyecto.
- [Instalación](INSTALL.md): preparación de XAMPP, base SQL y ejecución de la aplicación.
