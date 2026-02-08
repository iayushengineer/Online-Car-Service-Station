@echo off
echo ==================================
echo CAR SERVICE DATABASE CLEANER
echo ==================================
echo.

echo 1. Stopping Spring Boot application if running...
taskkill /F /IM java.exe 2>nul
timeout /t 3 /nobreak >nul

echo 2. Cleaning Maven build...
call mvn clean 2>nul
IF ERRORLEVEL 1 (
    echo ERROR: Maven clean failed. Make sure Maven is in PATH.
    goto :error
)

echo 3. Deleting H2 database files...
REM Delete H2 files in current directory
del /f /q "*.mv.db" 2>nul
del /f /q "*.trace.db" 2>nul
del /f /q "*.lock.db" 2>nul

REM Delete H2 files in user home
del /f /q "%USERPROFILE%\*.mv.db" 2>nul
del /f /q "%USERPROFILE%\*.trace.db" 2>nul
del /f /q "%USERPROFILE%\*.lock.db" 2>nul

REM Delete specific database files
del /f /q "%USERPROFILE%\car_service_db.*" 2>nul
del /f /q "%USERPROFILE%\test.*" 2>nul

echo 4. Clearing Spring Boot cache...
rmdir /s /q .mvn 2>nul
rmdir /s /q .idea 2>nul
rmdir /s /q .settings 2>nul
rmdir /s /q .spring-boot-devtools.properties 2>nul

echo.
echo ==================================
echo ✅ CLEANUP COMPLETED SUCCESSFULLY!
echo ==================================
echo.
echo 📋 NEXT STEPS:
echo   1. Recompile: mvn clean compile
echo   2. Start app: mvn spring-boot:run
echo   3. Or in IDE: Run CarServiceApplication.java
echo.
echo 🔐 TEST CREDENTIALS:
echo   - Admin:    admin@cs.com    / Admin@123
echo   - Vendor:   vendor@cs.com   / Vendor@123
echo   - Employee: employee@cs.com / Employee@123
echo   - Customer: customer@cs.com / Customer@123
echo.
echo 🌐 ACCESS URLs:
echo   - API:      http://localhost:8080/api
echo   - H2 Console: http://localhost:8080/api/h2-console
echo ==================================
echo.
pause
exit /b 0

:error
echo.
echo ❌ Cleanup failed! Please check manually.
pause
exit /b 1