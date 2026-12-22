@echo off
cd /d "%~dp0"
if "%SMARTBANK_DB_PASSWORD%"=="" (
 echo Set SMARTBANK_DB_PASSWORD to your MySQL app-user password first.
 pause
 exit /b 1
)
mvn clean package
if errorlevel 1 pause & exit /b 1
mvn exec:java
pause
