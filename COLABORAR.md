# Guía para colaborar

Este proyecto se trabaja en equipo sobre la rama `main`, para mantener un único flujo de trabajo sencillo. Cada integrante puede modificar los archivos existentes y crear los archivos que hagan falta para completar el proyecto. Antes de subir cambios, hay que sincronizarse con el resto del equipo para evitar pisar trabajo reciente.

## 1. Requisitos

- Tener una cuenta de GitHub con acceso al repositorio.
- Instalar Git y un JDK compatible con el proyecto (Java 21).
- Tener Maven instalado o usar el Maven Wrapper cuando esté disponible.
- Conocer la URL HTTPS o SSH del repositorio.

```bash
https://github.com/Tasesho/Examen_OOP.git
```

## 2. Clonar el repositorio por primera vez

Abrir una terminal en la carpeta donde se guardará el proyecto y ejecutar:

```bash
git clone https://github.com/Tasesho/Examen_OOP.git
cd Examen_OOP
```

Configurar el nombre y correo que quedarán asociados a los commits (una vez por equipo de cómputo):

```bash
git config --global user.name "Tu nombre"
git config --global user.email "tu-correo@example.com"
```

Comprobar que se está trabajando en `main`:

```bash
git branch --show-current
```

## 3. Flujo de trabajo para cada aporte

Como el equipo trabaja directamente en `main`, seguir estos pasos cada vez que se empiece una tarea y antes de subir cambios:

1. **Actualizar la copia local** para recibir los últimos cambios publicados:

   ```bash
   git switch main
   git pull origin main
   ```

2. **Realizar el cambio**. Se pueden modificar los archivos existentes y crear los archivos o carpetas que se necesiten. Mantener los cambios relacionados con la tarea y avisar al equipo qué archivos se están editando, especialmente si se trabaja al mismo tiempo.

3. **Revisar el estado y el contenido** antes de preparar el commit:

   ```bash
   git status
   git diff
   ```

4. **Preparar los archivos**. Para incluir todos los cambios intencionales:

   ```bash
   git add .
   git status
   ```

   Revisar la lista: no incluir contraseñas, archivos temporales, compilados ni cambios que no correspondan a la tarea.

5. **Crear un commit** con un mensaje breve que describa el cambio:

   ```bash
   git commit -m "Describe el cambio realizado"
   ```

6. **Actualizar antes de publicar**, por si alguien subió cambios desde el último `pull`:

   ```bash
   git pull --rebase origin main
   ```

   Si aparecen conflictos, Git indicará los archivos afectados. Abrirlos, resolver cada sección marcada, guardar y luego ejecutar:

   ```bash
   git add <archivo-resuelto>
   git rebase --continue
   ```

   Repetir la resolución si aparece otro conflicto. Si no se puede resolver con seguridad, detenerse y pedir ayuda antes de continuar. No usar `git push --force`.

7. **Publicar el commit en `main`**:

   ```bash
   git push origin main
   ```

8. **Confirmar el resultado** con `git status` y avisar al equipo que los cambios ya están disponibles.

## 4. Trabajo simultáneo y cuidado con `main`

Como no se usarán ramas separadas, todos publican directamente en `main`. Antes de empezar una tarea, coordinar con el equipo los archivos que se tocarán; antes del `push`, ejecutar siempre `git pull --rebase origin main`. No mantener cambios locales sin commit durante mucho tiempo si otras personas modifican los mismos archivos. Si Git informa conflictos, resolverlos con calma y solicitar apoyo si no se entiende qué versión conservar.

Un `push` a `main` publica los commits en el repositorio compartido. Por eso, revisar `git status` y el contenido preparado antes de cada commit.

## 5. Revisión de los aportes

Subiré a `main` el código y los archivos que envíe el equipo, pero lo más probable es que luego sean revisados y corregidos para mantener consistencia, calidad y cumplimiento de los requisitos. Que un aporte se publique no significa necesariamente que quede sin cambios en la versión final.

## 6. Uso de inteligencia artificial

La IA puede servir para aclarar conceptos, revisar errores o proponer ideas. **Tengan cuidado al subir código generado explícitamente por IA**: deben entender cada línea, poder explicarla y adaptarla al diseño del proyecto. No entreguen texto o código que no sepan defender. Si en el examen final se detecta código generado por IA que el equipo no comprende o no puede justificar, podemos obtener la nota mínima.
