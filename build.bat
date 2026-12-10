@echo off
setlocal enabledelayedexpansion
REM Builds RestaurantManagementSystem.jar (needs JDK 11+ and the MySQL driver jar inside lib\)
REM In PowerShell run it like this:  .\build.bat
if not exist lib\*.jar (
  echo Put mysql-connector-j-X.X.X.jar inside the lib folder first.
  exit /b 1
)
if exist out rmdir /s /q out
mkdir out
if exist sources.txt del sources.txt
for /r src %%f in (*.java) do (
  set "p=%%f"
  echo "!p:\=/!">> sources.txt
)
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
  echo Compilation FAILED.
  del sources.txt
  exit /b 1
)
del sources.txt
cd out
for %%j in (..\lib\*.jar) do jar xf %%j
cd ..
jar cfe RestaurantManagementSystem.jar restaurant.Application -C out .
echo Done: RestaurantManagementSystem.jar
