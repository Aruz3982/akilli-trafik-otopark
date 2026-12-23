@echo off
cd /d "%~dp0"
if not exist TrafikOtopark.jar call "%~dp0derle.bat"
start "" javaw -jar TrafikOtopark.jar
