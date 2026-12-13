# Base de Datos - TintaSur (`tintasur_db`)

Esta carpeta contiene el script SQL oficial para levantar la base de datos relacional del proyecto **TintaSur** (DSY1102) en MySQL (XAMPP).

## Tablas incluidas
- `cliente`: Almacena los clientes registrados (`rut` como clave primaria, `nombre_completo`, `telefono`).
- `sesion`: Almacena las sesiones de `TATUAJE` y `PERFORACION`, vinculadas mediante llave foranea (`rut_cliente`) a `cliente`.

## Instrucciones de ejecucion en XAMPP
1. Iniciar los servicios **Apache** y **MySQL** en el panel de XAMPP.
2. Ingresar a `http://localhost/phpmyadmin` y abrir la pestana **SQL**.
3. Ejecutar el archivo `tintasur_mysql.sql`.
