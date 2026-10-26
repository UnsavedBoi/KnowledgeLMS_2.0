@echo off
title KnowledgeLMS 2.0 — Library Management System
cd /d "%~dp0"

set JAVA_HOME=C:\Program Files\Java\jdk-26.0.2.1
set JAVAFX_LIB=C:\Users\Parth Tripathi\OneDrive\Desktop\Coding\javafx-sdk-26\lib
set MYSQL_JAR=C:\Users\Parth Tripathi\OneDrive\Desktop\Coding\mysql-connector-j-26.7.0\mysql-connector-j-26.7.0\mysql-connector-j-26.7.0.jar

"%JAVA_HOME%\bin\java.exe" ^
  --module-path "%JAVAFX_LIB%" ^
  --add-modules javafx.controls,javafx.fxml,javafx.graphics ^
  -cp "KnowledgeLMS-2.0.jar;%MYSQL_JAR%" ^
  knowledgelms.MainApp

if errorlevel 1 (
  echo.
  echo ERROR: Failed to start KnowledgeLMS 2.0
  pause
)
