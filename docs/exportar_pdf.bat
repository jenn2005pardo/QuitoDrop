@echo off
set EDGE="C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
if not exist %EDGE% set EDGE="C:\Program Files\Microsoft\Edge\Application\msedge.exe"
if not exist %EDGE% (
    echo Abre INFORME_PROGRESO_2.html en tu navegador y presiona Ctrl+P para guardar como PDF.
    start "" "%~dp0INFORME_PROGRESO_2.html"
    exit /b 0
)
%EDGE% --headless=new --disable-gpu --no-pdf-header-footer --print-to-pdf="%~dp0Informe_Progreso_2_QuitoDrop.pdf" "%~dp0INFORME_PROGRESO_2.html"
if exist "%~dp0Informe_Progreso_2_QuitoDrop.pdf" (
    echo PDF generado correctamente: %~dp0Informe_Progreso_2_QuitoDrop.pdf
) else (
    echo Abriendo el informe HTML para guardar como PDF con Ctrl+P...
    start "" "%~dp0INFORME_PROGRESO_2.html"
)
pause
