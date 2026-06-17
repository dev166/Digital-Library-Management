@echo off
cd /d "%~dp0"
"C:\Program Files\Common Files\Oracle\Java\javapath\javaw.exe" -cp "%~dp0out;%~dp0Lib\postgresql-42.7.3.jar" Main
