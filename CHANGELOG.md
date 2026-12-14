# Changelog

Este archivo registra los cambios relevantes del proyecto a medida que evoluciona: nuevas funciones, modificaciones de comportamiento, correcciones y cambios de infraestructura o documentación.

## Historial

2026-12-09

Autor: Benjamin (Tase) Vasquez

- Añadido: definición inicial de la infraestructura Maven y estructura de paquetes prevista.
- Añadido: documentación del caso FitCore 24/7, sus requisitos funcionales, equipo y flujo de colaboración Y Guia de Instalacion.

2026-12-12

Autores: Juan Chavez y Alan Apablaza

- Añadido: esquema relacional normalizado hasta 3FN (`db/schema_fitcore.sql`) y documentación MER (`db/mer_fitcore.md`).
- Añadido: capa de modelo orientado a objetos (`Socio`, `Suscripcion`, `PlanSoloGimnasio`, `PlanConEntrenamiento`, interfaz `Facturable`, enumeraciones y excepciones específicas).
- Añadido: capa de persistencia con patrón DAO/Repository (`SocioDAO`, `SuscripcionDAO`, implementaciones JDBC parametrizadas y repositorios) y configuración centralizada (`DatabaseConfig`).
- Añadido: capa de servicios (`SocioService`, `SuscripcionService`) con validaciones y reglas de capacidad/límite por socio.
- Añadido: interfaz gráfica JavaFX con arquitectura MVC (`main-view.fxml`, `suscripcion-form-view.fxml`, `MainController`, `SuscripcionFormController` y hoja de estilos `styles.css`).
- Añadido: pruebas unitarias en JUnit 5 para cálculos polimórficos y validaciones de dominio.

2026-12-13

Autor: Benjamin (Tase) Vasquez

- Mejorado: el formulario de creación conserva los campos ingresados al cerrar la ventana y volver a abrirla; el borrador se limpia al guardar correctamente.
- Mejorado: los mensajes de error del formulario desaparecen automáticamente después de 6 segundos, evitando que permanezcan ocupando espacio en ventanas pequeñas.
- Actualizado: guía `INSTALL.md` con pasos detallados para iniciar MySQL en XAMPP, importar y verificar el esquema, configurar JDBC y probar operaciones de lectura, creación, edición y eliminación; `.env.example` ahora usa los valores locales habituales de XAMPP.
