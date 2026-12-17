@echo off
title InsureWise Web App Server
echo Starting InsureWise Web App at http://127.0.0.1:8090 ...
start "" "http://127.0.0.1:8090"
"C:\Program Files\Android\Android Studio\jbr\bin\jwebserver.exe" -p 8090 -d "%~dp0."
