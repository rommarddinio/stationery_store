@echo off
cd /d %~dp0
chcp 65001
javaw -jar client.jar
exit