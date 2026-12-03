@echo off
chcp 65001 >nul
set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8
cd /d "%~dp0.."
javac -encoding UTF-8 -d out api\*.java game\*.java characters\*.java tools\BalanceSim.java
if errorlevel 1 (echo 컴파일 실패 & pause & exit /b 1)
java -cp out BalanceSim %1 %2 %3
pause
