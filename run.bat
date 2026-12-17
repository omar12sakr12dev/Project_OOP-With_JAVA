@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "PATH=%JAVA_HOME%\bin;%PATH%"
where javac >nul 2>&1
if errorlevel 1 (
    for /d %%J in ("%USERPROFILE%\.jdks\*") do (
        if exist "%%~fJ\bin\javac.exe" if exist "%%~fJ\bin\java.exe" (
            set "PATH=%%~fJ\bin;%PATH%"
            goto build
        )
    )
)
:build
if not exist out mkdir out
javac -encoding UTF-8 -d out -sourcepath src src\Main.java src\model\*.java src\payment\*.java src\discount\*.java test\BookingTest.java
if errorlevel 1 goto failed
java -cp out BookingTest
if errorlevel 1 goto failed
java -cp out Main
if errorlevel 1 goto failed
pause
exit /b 0
:failed
echo Build or run failed. Check the output above and ensure a JDK is on PATH.
pause
exit /b 1
