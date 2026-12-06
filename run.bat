@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
where javac >nul 2>&1
if errorlevel 1 (
    echo A JDK is required. Set JAVA_HOME to your JDK folder or add its bin folder to PATH.
    pause
    exit /b 1
)
if not defined JAVAFX_HOME (
    echo Set JAVAFX_HOME to your JavaFX SDK folder first.
    echo Example: set "JAVAFX_HOME=C:\javafx-sdk-17"
    pause
    exit /b 1
)
if not exist "%JAVAFX_HOME%\lib\javafx.controls.jar" (
    echo JavaFX was not found. JAVAFX_HOME must point to the SDK folder containing lib.
    pause
    exit /b 1
)
if not exist out mkdir out
javac -encoding UTF-8 --module-path "%JAVAFX_HOME%\lib" --add-modules javafx.controls -d out src\*.java
if errorlevel 1 (
    echo Compilation failed. Check the JDK and JavaFX versions.
    pause
    exit /b 1
)
java --module-path "%JAVAFX_HOME%\lib" --add-modules javafx.controls -cp out StudentOrganizer
if errorlevel 1 pause
endlocal
