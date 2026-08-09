@echo off
cd /d "%~dp0"
if not exist out mkdir out
if not exist lib mkdir lib
if not exist lib\mysql-connector-j.jar (
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar' -OutFile 'lib/mysql-connector-j.jar'"
)

dir /b /s src\main\java\*.java > temp_java_files.txt
for /f "delims=" %%f in (temp_java_files.txt) do set JAVA_FILES=%%f
for /f "delims=" %%f in ('dir /b /s src\main\java\*.java') do set JAVA_FILES=!JAVA_FILES! "%%f"

javac -cp "lib\mysql-connector-j.jar" -d out %JAVA_FILES%
if errorlevel 1 (
    echo Error al compilar la aplicacion.
    exit /b 1
)

echo Aplicacion compilada correctamente.
java -cp "out;lib\mysql-connector-j.jar" com.agenda.App