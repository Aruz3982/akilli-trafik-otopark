@echo off
rem Kaynak kodu derler ve calistirilabilir jar dosyasini olusturur.
cd /d "%~dp0"
if exist out rmdir /s /q out
javac --release 17 -encoding UTF-8 -sourcepath src -d out src\trafikotopark\Main.java
if errorlevel 1 (echo Derleme basarisiz. & exit /b 1)
jar cfe TrafikOtopark.jar trafikotopark.Main -C out .
if errorlevel 1 exit /b 1
echo Hazir: TrafikOtopark.jar
