@echo off
setlocal

set "THIS=%~f0"

for /f "delims=" %%I in ('where mvn 2^>nul') do (
  if /I not "%%~fI"=="%THIS%" (
    "%%~fI" %*
    exit /b %ERRORLEVEL%
  )
)

echo Maven nao foi encontrado no PATH.
exit /b 1
