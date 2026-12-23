@echo off
rem Local run of partner-management-service with mocked dependencies (cmd.exe).
rem Thin wrapper: runs run-local.sh with Git Bash for every command (Git for Windows required).
rem Arguments, environment and the exit code pass through unchanged; run-local.sh validates.
setlocal DisableDelayedExpansion

set "BASH="

rem 1. bash.exe next to the git on PATH (Git\cmd\git.exe -> Git\bin\bash.exe)
for /f "delims=" %%G in ('where git 2^>nul') do (
  if not defined BASH if exist "%%~dpG..\bin\bash.exe" for %%B in ("%%~dpG..\bin\bash.exe") do set "BASH=%%~fB"
)
rem 2. well-known install locations (never C:\Windows\System32\bash.exe, which is WSL)
if not defined BASH if exist "%ProgramFiles%\Git\bin\bash.exe" set "BASH=%ProgramFiles%\Git\bin\bash.exe"
if not defined BASH if defined ProgramFiles(x86) if exist "%ProgramFiles(x86)%\Git\bin\bash.exe" set "BASH=%ProgramFiles(x86)%\Git\bin\bash.exe"
if not defined BASH if exist "%LOCALAPPDATA%\Programs\Git\bin\bash.exe" set "BASH=%LOCALAPPDATA%\Programs\Git\bin\bash.exe"

if not defined BASH (
  echo run-local: Git Bash not found. Install Git for Windows ^(https://git-scm.com/download/win^) 1>&2
  echo run-local: or add its bin directory to PATH. WSL bash is not supported. 1>&2
  exit /b 2
)

cd /d "%~dp0"
"%BASH%" "%~dp0run-local.sh" %*
exit /b %ERRORLEVEL%
