# Proyecto TintaSur - DSY1102

Sistema de escritorio para administrar los clientes y sesiones de tatuajes y perforaciones del estudio TintaSur. Está desarrollado en Java con JavaFX, Maven y conectado a una base de datos MySQL en XAMPP.

## Carpetas del repositorio

* `database/`: contiene el script `tintasur_mysql.sql` para crear la base de datos `tintasur_db`, las tablas (`cliente` y `sesion`) y algunos datos de prueba.
* `src/`: código fuente del proyecto en Java (modelos, conexión JDBC, patrón DAO y vistas JavaFX).

## Reglas principales del sistema

* Cada cliente se identifica por su RUT y cada sesión tiene un código único (`SES-XXXX`).
* El estudio tiene un límite máximo de sesiones activas (en estado `AGENDADA` o `EN_PROCESO`) al mismo tiempo:
  * Máximo **8** sesiones de tatuajes.
  * Máximo **12** sesiones de perforaciones.
* Dependiendo de si es tatuaje o perforación, se guardan distintos datos (zona y tamaño en cm para tatuajes; zona y material de la joya para perforaciones).

## Cómo ejecutar el proyecto

1. Abrir el panel de **XAMPP** y encender **Apache** y **MySQL**.
2. Entrar a **phpMyAdmin**, abrir la pestaña SQL y ejecutar el archivo `database/tintasur_mysql.sql`.
3. Abrir el proyecto en **NetBeans**, compilar las dependencias de Maven y ejecutar la aplicación.
