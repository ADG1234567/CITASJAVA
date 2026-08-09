# Agenda Java Swing

Aplicación de escritorio en Java con interfaz gráfica Swing para administrar citas.

## Requisitos

- Java JDK 17+
- MySQL en XAMPP corriendo
- MySQL disponible en localhost:3306 con usuario root y contraseña vacía

## Base de datos

1. Inicia MySQL desde XAMPP.
2. Ejecuta el script en [sql/agenda_db.sql](sql/agenda_db.sql) o deja que la aplicación lo cree automáticamente.

## Ejecutar

Desde la terminal:

```bash
javac -cp "lib/mysql-connector-j.jar" -d out $(find src/main/java -name "*.java")
java -cp "out;lib/mysql-connector-j.jar" com.agenda.App
```

En Windows PowerShell:

```powershell
Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object { $_.FullName } | javac -cp "lib/mysql-connector-j.jar" -d out
java -cp "out;lib/mysql-connector-j.jar" com.agenda.App
```

## Credenciales por defecto

- Usuario: admin
- Contraseña: 1234

## Funcionalidades

- Login con usuario y contraseña
- Cierre de sesión al cerrar la aplicación
- CRUD de citas
- Crear citas con fecha, hora, nombre y comentarios
- Editar citas
- Eliminar con confirmación
- Pantalla principal con todas las citas
- Barra superior con nombre de sesión y edición del perfil
