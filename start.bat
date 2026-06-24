@echo off
chcp 65001 >nul
title Contacts 一键启动

echo ============================================
echo    Contacts Application - 一键启动中...
echo ============================================
echo.

echo [1/3] 启动后端服务 (Spring Boot :8080)...
start "Backend-Server" cmd /c "chcp 65001 >nul && cd /d "%~dp0backend" && mvn spring-boot:run"

echo [2/3] 启动前端服务 (Vite :8081)...
start "Frontend-Server" cmd /c "cd /d "%~dp0frontend" && npm run dev"

echo [3/3] 等待服务启动后自动打开浏览器...
REM 等待 5 秒让服务先启动起来
timeout /t 5 /nobreak >nul
start http://localhost:8081

echo.
echo ============================================
echo   启动完成！
echo   后端:  http://localhost:8080
echo   前端:  http://localhost:8081
echo ============================================
echo.
echo 按任意键关闭此窗口（不会影响已启动的服务）...
pause >nul
