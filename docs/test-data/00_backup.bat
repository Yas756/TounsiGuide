@echo off
rem Sauvegarde des 4 bases TounsiGuide AVANT tout effacement (a lancer en premier).
rem Cree docs\test-data\backup_AAAAMMJJ_HHMM\<base>.sql. Restaurer : mysql -uroot <base> < fichier.sql
setlocal
set MYSQL_BIN=C:\wamp64\bin\mysql\mysql8.4.7\bin
for /f %%i in ('powershell -NoProfile -Command "Get-Date -Format yyyyMMdd_HHmm"') do set STAMP=%%i
set OUT=%~dp0backup_%STAMP%
mkdir "%OUT%"
for %%D in (tounsiguide_identity tounsiguide_community tounsiguide_location tounsiguide_business) do (
  echo Sauvegarde de %%D ...
  "%MYSQL_BIN%\mysqldump.exe" -uroot --single-transaction --routines --databases %%D > "%OUT%\%%D.sql"
  if errorlevel 1 ( echo ECHEC pour %%D & exit /b 1 )
)
echo Sauvegarde terminee dans %OUT%
endlocal
