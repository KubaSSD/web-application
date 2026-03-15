@echo off
echo Uruchamianie wszystkich testow...
call mvnw.cmd clean test
if %ERRORLEVEL% EQU 0 (
    echo.
    echo WSZYSTKIE TESTY ZALICZONE POMYSLNIE!
) else (
    echo.
    echo WYSTAPILY BLEDY W TESTACH!
)
pause