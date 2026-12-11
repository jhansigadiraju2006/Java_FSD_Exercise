@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"
if exist out rmdir /s /q out
if exist sources.txt del sources.txt
mkdir out
rem Quote every path and use forward slashes so folders with spaces (e.g. "Gadiraju Jhansi") work with javac @argfile
for /r src %%f in (*.java) do (
  set "p=%%f"
  set "p=!p:\=/!"
  echo "!p!">>sources.txt
)
javac --release 17 -encoding UTF-8 -d out @sources.txt
if errorlevel 1 exit /b 1
java -Dfile.encoding=UTF-8 -cp out com.ridehailing.app.ChennaiRideApp > output.txt
java -Dfile.encoding=UTF-8 -cp out com.ridehailing.check.SelfCheck >> output.txt
type output.txt
del sources.txt
endlocal
