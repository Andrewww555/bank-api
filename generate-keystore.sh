#!/bin/bash
# Скрипт для генерации самоподписанного SSL сертификата для разработки
# Для Linux/Mac

echo "Генерация самоподписанного SSL сертификата..."
echo

# Проверяем наличие keytool
if ! command -v keytool &> /dev/null; then
    echo "ОШИБКА: keytool не найден. Убедитесь, что JDK установлен."
    exit 1
fi

# Генерируем keystore
keytool -genkeypair \
    -alias tomcat \
    -keyalg RSA \
    -keysize 2048 \
    -storetype PKCS12 \
    -keystore src/main/resources/keystore.p12 \
    -validity 365 \
    -storepass changeit \
    -keypass changeit \
    -dname "CN=localhost, OU=Development, O=Bank API, L=City, ST=State, C=RU"

if [ $? -eq 0 ]; then
    echo
    echo "Сертификат успешно создан!"
    echo "Файл: src/main/resources/keystore.p12"
    echo "Пароль: changeit"
    echo
    echo "ВАЖНО: Это самоподписанный сертификат только для разработки!"
    echo "Для продакшена используйте Let's Encrypt (бесплатный SSL сертификат)."
    echo
else
    echo
    echo "ОШИБКА при создании сертификата!"
    echo
    exit 1
fi


