# Modelo Entidad-Relación (MER) y Normalización 3FN — FitCore 24/7

## Diagrama Entidad-Relación

```text
+-----------------------+          +-----------------------------------+
|         SOCIO         |          |            SUSCRIPCION            |
+-----------------------+          +-----------------------------------+
| PK rut (VARCHAR 12)   |1        N| PK id (INT AUTO_INCREMENT)        |
|    nombre_completo    |----------| UK codigo (CHAR 8)                |
|    telefono (CHAR 9)  |          | FK rut_socio (VARCHAR 12)         |
+-----------------------+          |    tipo_plan (ENUM)               |
                                   |    duracion_meses (TINYINT)       |
                                   |    modalidad_pago (ENUM)          |
                                   |    estado (ENUM)                  |
                                   +-----------------------------------+
                                              |1              |1
                                              | (0..1)        | (0..1)
                        +---------------------+               +------------------------+
                        v                                     v
      +-----------------------------------+   +----------------------------------------+
      |        PLAN_SOLO_GIMNASIO         |   |         PLAN_CON_ENTRENAMIENTO         |
      +-----------------------------------+   +----------------------------------------+
      | PK,FK id_suscripcion (INT)        |   | PK,FK id_suscripcion (INT)             |
      |       zona_acceso (ENUM)          |   |       sesiones_semanales (TINYINT)     |
      |       pases_invitado (TINYINT)    |   |       especialidad (ENUM)              |
      +-----------------------------------+   +----------------------------------------+
```

## Justificación de Tercera Forma Normal (3FN)

1. **Primera Forma Normal (1FN):** Todos los atributos son atómicos (`rut`, `nombre_completo`, `telefono`, `codigo`, `duracion_meses`, etc.) y cada tabla tiene clave primaria definida sin grupos repetitivos.
2. **Segunda Forma Normal (2FN):** No existen claves primarias compuestas; todos los atributos no clave dependen funcionalmente de la totalidad de su respectiva clave primaria (`rut` en `socio`, `id` en `suscripcion` e `id_suscripcion` en las subtablas).
3. **Tercera Forma Normal (3FN):**
   - **Separación de `socio` y `suscripcion`:** Los datos personales del socio dependen únicamente de `rut` y no del `id` de la suscripción, eliminando dependencias transitivas y redundancia.
   - **Estrategia Tabla por Subclase (*Joined Table*):** `plan_solo_gimnasio` y `plan_con_entrenamiento` almacenan exclusivamente los atributos propios de cada subtipo, evitando columnas con valores `NULL` forzados.
   - **Atributos calculados fuera de la tabla:** El costo mensual y el total del período se derivan determinísticamente desde `tipo_plan`, `modalidad_pago`, `duracion_meses` y los atributos propios de cada subclase, por lo que se calculan en el modelo OOP (`calcularCostoMensual()`, `calcularTotalPeriodo()`) sin duplicar información derivable en SQL.
