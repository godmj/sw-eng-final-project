@echo off
chcp 65001 >nul
cd /d "%~dp0"
set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8
echo [1/2] 컴파일 중...
javac -encoding UTF-8 -d out api\*.java game\*.java characters\*.java
if errorlevel 1 (
  echo 컴파일 오류가 있어요. 위 메시지를 확인하세요.
  pause
  exit /b 1
)
echo [2/2] 게임 서버 시작: http://localhost:8080  (끄려면 이 창을 닫거나 Ctrl+C)
start "" http://localhost:8080
java -cp out game.WebServer
pause
