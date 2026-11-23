@echo off
echo ============================================
echo   Compiling UniMart (Chitkara University)
echo ============================================

if not exist "bin" mkdir bin

rem Generate sources.txt with forward slashes and quotes to handle spaces and backslash escapes
powershell -NoProfile -Command "Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { '\"' + ($_.FullName -replace '\\', '/') + '\"' } | Set-Content sources.txt"

javac -d bin -cp "lib/*" @sources.txt

if %errorlevel% neq 0 (
    if exist sources.txt del sources.txt
    echo.
    echo   Compilation FAILED!
    echo ============================================
    pause
    exit /b 1
)

if exist sources.txt del sources.txt
echo.
echo   Compilation SUCCESSFUL!
echo ============================================
