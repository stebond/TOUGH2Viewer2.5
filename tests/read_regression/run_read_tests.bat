@echo off
rem Read regression test of TOUGH2Viewer: reads the example files with the loaders of the program and compares the results with the baseline.
rem
rem   run_read_tests.bat                      check all the cases (exit code 1 if something changed)
rem   run_read_tests.bat check FILTER         only the cases whose name contains FILTER (for instance 04_Voronoi)
rem   run_read_tests.bat update               write a new baseline (after a change that is wanted)
rem   run_read_tests.bat update FILTER        update only the cases that match FILTER
rem
rem Optional environment variables: T2V_EXAMPLES (folder of the examples), T2V_JAVA_OPTS (default -Xmx4g)
setlocal
set HERE=%~dp0
set ROOT=%HERE%..\..
if "%T2V_EXAMPLES%"=="" set T2V_EXAMPLES=C:\Dev\T2V_Example_Data\TOUGH
if "%T2V_JAVA_OPTS%"=="" set T2V_JAVA_OPTS=-Xmx4g
set MODE=%1
set FILTER=%2
set CP=%ROOT%\lib\*;%ROOT%\lib_java3d162\*;%ROOT%\lib_poi\*;%ROOT%\Lib_expressionEvaluator\*

if not exist "%HERE%build" mkdir "%HERE%build"
javac -encoding UTF-8 -source 1.8 -target 1.8 -nowarn -proc:none -cp "%CP%" -sourcepath "%ROOT%\src" -d "%HERE%build" "%HERE%src\Tough2ViewerPRJ\ReadRegression.java"
if errorlevel 1 (
  echo The program does not compile: fix the errors above first.
  exit /b 2
)

set ARGS="%T2V_EXAMPLES%" "%HERE%baseline.txt" "%HERE%report.txt"
if /i "%MODE%"=="update" set ARGS=%ARGS% --update
if not "%FILTER%"=="" set ARGS=%ARGS% --filter "%FILTER%"
if /i not "%MODE%"=="update" if not "%MODE%"=="" if /i not "%MODE%"=="check" set ARGS=%ARGS% --filter "%MODE%"

java %T2V_JAVA_OPTS% -Djava.awt.headless=true -cp "%HERE%build;%CP%;%ROOT%\src" Tough2ViewerPRJ.ReadRegression %ARGS%
exit /b %errorlevel%
