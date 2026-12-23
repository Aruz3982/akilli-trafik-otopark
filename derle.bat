@echo off
rem Kaynak kodu derler ve TrafikOtopark.jar dosyasini olusturur.
cd /d "%~dp0"
if exist out rmdir /s /q out
javac --release 17 -encoding UTF-8 -d out src\*.java
if errorlevel 1 (echo Derleme basarisiz. & exit /b 1)
jar cfe TrafikOtopark.jar Main -C out .
if errorlevel 1 (echo Jar olusturulamadi. & exit /b 1)
rmdir /s /q out
echo Hazir: TrafikOtopark.jar
