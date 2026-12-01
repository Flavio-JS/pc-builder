@echo off
rem Executa a aplicacao.
setlocal
cd /d "%~dp0.."

if not exist build\classes\pcbuilder\Main.class call scripts\compilar.bat

java -cp build\classes pcbuilder.Main
