# Instalación y ejecución

Esta guía prepara FitCore 24/7 en Windows, macOS o Linux con Java 21, Maven y MySQL/MariaDB de XAMPP. También explica cómo comprobar que la aplicación consulta y modifica la base de datos.

## 1. Requisitos

- JDK 21 instalado y disponible en `PATH`.
- Maven 3.8 o superior, o el Maven integrado en IntelliJ IDEA/NetBeans.
- XAMPP con Apache y MySQL (MariaDB) instalados.
- Código fuente del proyecto descargado.

Comprueba Java y Maven en una terminal:

```bash
java -version
mvn -version
```

## 2. Preparar MySQL en XAMPP

1. Abre el **XAMPP Control Panel**.
2. En la fila **MySQL**, pulsa **Start**. Apache no es necesario para JDBC; puedes iniciarlo si quieres usar phpMyAdmin.
3. Confirma que MySQL indique `Running` y que use el puerto `3306`. Si configuraste otro puerto, anótalo.
4. Pulsa **Admin** junto a MySQL o abre [http://localhost/phpmyadmin](http://localhost/phpmyadmin).
5. En phpMyAdmin abre **Importar**, selecciona `db/schema_fitcore.sql` desde la carpeta del proyecto y pulsa **Importar/Ejecutar**.
6. En la lista de bases debe aparecer `fitcore_db`. Al abrirla deben aparecer las tablas `socio`, `suscripcion`, `plan_solo_gimnasio` y `plan_con_entrenamiento`.
7. Abre la pestaña **SQL** y ejecuta estas consultas para verificar las tablas y datos iniciales:

   ```sql
   SELECT COUNT(*) AS socios FROM socio;
   SELECT codigo, rut_socio, tipo_plan, estado FROM suscripcion ORDER BY codigo;
   ```

   La importación inicial incluye 3 socios y 4 suscripciones de demostración. El script elimina y vuelve a crear las tablas de FitCore antes de insertar esos datos; exporta o respalda la base antes de importarlo si quieres conservar datos previos.

## 3. Configurar la conexión de la aplicación

En la raíz del proyecto, copia `.env.example` a `.env` y configura los valores según XAMPP. Para una instalación local típica:

```dotenv
DB_HOST=localhost
DB_PORT=3306
DB_DATABASE=fitcore_db
DB_USERNAME=root
DB_PASSWORD=
```

En Windows puedes copiar el archivo desde CMD con `copy .env.example .env` o duplicarlo desde el Explorador. En macOS/Linux:

```bash
cp .env.example .env
```

Edita `.env` con un editor de texto. En XAMPP la cuenta `root` suele tener contraseña vacía por defecto; si definiste una contraseña, escribe ese valor en `DB_PASSWORD`. No compartas ni subas `.env` al repositorio. Si MySQL escucha en otro puerto, actualiza `DB_PORT`.

`DatabaseConfig` prioriza variables de entorno del sistema y luego los valores de `.env`. Como alternativa admite `DB_URL`, por ejemplo:

```dotenv
DB_URL=jdbc:mysql://localhost:3306/fitcore_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
```

Si usas `DB_URL`, esta reemplaza host, puerto y base de datos. La dependencia JDBC está declarada en Maven.

## 4. Ejecutar y probar la aplicación con la base de datos

Desde la raíz del proyecto, con MySQL iniciado:

```bash
mvn clean javafx:run
```

Prueba que la conexión funciona con estos pasos:

1. Al abrir la ventana principal, verifica que la tabla muestre las cuatro suscripciones importadas.
2. Escribe `PSG-0001`, un RUT de ejemplo como `18456321-5` o `Camila` en el buscador. La tabla debe filtrar los resultados.
3. Selecciona una fila y comprueba que se muestre el detalle de cobro.
4. Registra una suscripción de prueba con un código libre que cumpla el formato `PSG-0000` y guarda. Debe aparecer en la tabla.
5. En phpMyAdmin ejecuta `SELECT * FROM suscripcion ORDER BY id DESC;` y confirma que el nuevo registro está en MySQL. Verifica también su fila en la tabla de subtipo correspondiente y su socio si registraste uno nuevo.
6. Edita el registro de prueba y comprueba el cambio en la tabla y en phpMyAdmin.
7. Elimina el registro de prueba y confirma en phpMyAdmin que ya no aparece.

Para repetir la prueba desde cero puedes importar nuevamente `db/schema_fitcore.sql`; recuerda que restablece las tablas y los datos de demostración.

## 5. Pruebas unitarias

Las pruebas unitarias de JUnit 5 no requieren iniciar XAMPP:

```bash
mvn test
```

## 6. Problemas frecuentes

- **No se puede conectar:** confirma que MySQL esté en `Running`, que el puerto de `.env` coincida con XAMPP y que la base `fitcore_db` exista.
- **Access denied:** revisa `DB_USERNAME` y `DB_PASSWORD`. En XAMPP local suele ser `root` sin contraseña, salvo que se haya cambiado.
- **Connection refused:** si XAMPP eligió otro puerto o el 3306 está ocupado, corrige `DB_PORT` y reinicia MySQL.
- **No aparecen tablas o registros:** vuelve a importar `db/schema_fitcore.sql` y revisa la pestaña **Estructura** de `fitcore_db`.
- **El puerto 3306 está ocupado:** identifica y detén el otro servicio MySQL o cambia el puerto de MySQL en XAMPP y usa ese mismo valor en `.env`.
