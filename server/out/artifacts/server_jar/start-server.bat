@echo off
cd /d %~dp0
chcp 65001
java -jar server.jar
pause