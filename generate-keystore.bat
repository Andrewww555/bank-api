@echo off
REM Скрипт для генерации самоподписанного SSL сертификата для разработки
REM Для Windows

echo Генерация самоподписанного SSL сертификата...
echo.

REM Проверяем наличие keytool
where keytool >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ОШИБКА: keytool не найден. Убедитесь, что JDK установлен и добавлен в PATH.
    pause
    exit /b 1
)

REM Генерируем keystore
keytool -genkeypair ^
    -alias tomcat ^
    -keyalg RSA ^
    -keysize 2048 ^
    -storetype PKCS12 ^
    -keystore src\main\resources\keystore.p12 ^
    -validity 365 ^
    -storepass changeit ^
    -keypass changeit ^
    -dname "CN=localhost, OU=Development, O=Bank API, L=City, ST=State, C=RU"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo Сертификат успешно создан!
    echo Файл: src\main\resources\keystore.p12
    echo Пароль: changeit
    echo.
    echo ВАЖНО: Это самоподписанный сертификат только для разработки!
    echo Для продакшена используйте Let's Encrypt (бесплатный SSL сертификат).
    echo.
) else (
    echo.
    echo ОШИБКА при создании сертификата!
    echo.
)

pause


