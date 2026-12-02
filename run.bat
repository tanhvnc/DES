@echo off
chcp 65001 >nul
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out src\*.java
if errorlevel 1 (
  echo Bien dich loi. Kiem tra da cai JDK chua: javac -version
  pause
  exit /b 1
)
if /i "%1"=="test" (
  java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out TestAll
  pause
) else (
  start "" javaw -cp out MainFrame
)
