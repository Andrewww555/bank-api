# Настройка HTTPS для Bank API

## Обзор

Этот проект настроен для работы с HTTPS. Для разработки используется самоподписанный сертификат, для продакшена рекомендуется использовать **Let's Encrypt** (бесплатный SSL сертификат).

## Вариант 1: Самоподписанный сертификат (для разработки)

### Windows:
1. Запустите `generate-keystore.bat` из корневой директории проекта
2. Сертификат будет создан в `src/main/resources/keystore.p12`

### Linux/Mac:
1. Сделайте скрипт исполняемым: `chmod +x generate-keystore.sh`
2. Запустите: `./generate-keystore.sh`
3. Сертификат будет создан в `src/main/resources/keystore.p12`

### Настройка в application.properties:
```properties
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=changeit
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=tomcat
server.port=8443
```

### Запуск приложения:
Приложение будет доступно по адресу: `https://localhost:8443`

**Важно:** Браузер покажет предупреждение о небезопасном соединении, так как сертификат самоподписанный. Это нормально для разработки.

## Вариант 2: Let's Encrypt (для продакшена) - БЕСПЛАТНО

Let's Encrypt - это бесплатный, автоматизированный и открытый центр сертификации.

### Шаги настройки:

1. **Установите Certbot:**
   - Ubuntu/Debian: `sudo apt-get install certbot`
   - CentOS/RHEL: `sudo yum install certbot`
   - Windows: используйте WSL или установите через pip

2. **Получите сертификат:**
   ```bash
   sudo certbot certonly --standalone -d yourdomain.com
   ```

3. **Конвертируйте сертификат в PKCS12 формат:**
   ```bash
   openssl pkcs12 -export \
     -in /etc/letsencrypt/live/yourdomain.com/fullchain.pem \
     -inkey /etc/letsencrypt/live/yourdomain.com/privkey.pem \
     -out keystore.p12 \
     -name tomcat \
     -password pass:changeit
   ```

4. **Обновите application.properties:**
   ```properties
   server.ssl.enabled=true
   server.ssl.key-store=/path/to/keystore.p12
   server.ssl.key-store-password=changeit
   server.ssl.key-store-type=PKCS12
   server.ssl.key-alias=tomcat
   server.port=8443
   ```

### Автоматическое обновление сертификата:
Let's Encrypt сертификаты действительны 90 дней. Настройте автоматическое обновление:
```bash
sudo certbot renew --dry-run
```

## Отключение HTTPS (только для разработки)

Если нужно временно отключить HTTPS, закомментируйте строки в `application.properties`:
```properties
# server.ssl.enabled=true
# server.ssl.key-store=classpath:keystore.p12
# server.ssl.key-store-password=changeit
# server.ssl.key-store-type=PKCS12
# server.ssl.key-alias=tomcat
# server.port=8443
```

И измените порт на стандартный HTTP:
```properties
server.port=8080
```

## Разграничение доступа по ролям

Доступ к эндпоинтам разграничен следующим образом:

- **Публичные эндпоинты** (без аутентификации):
  - `POST /customer` - создание клиента
  - `POST /managers` - создание менеджера

- **Эндпоинты для менеджеров** (требуют роль `ROLE_MANAGER`):
  - `GET /managers/{id}` - получение менеджера
  - `PUT /managers/{id}` - обновление менеджера

- **Эндпоинты для клиентов** (требуют роль `ROLE_CUSTOMER`):
  - `GET /customer/{id}` - получение клиента
  - `PUT /customer/{id}` - обновление клиента

### Аутентификация

Используется HTTP Basic Authentication. При запросе к защищенным эндпоинтам укажите:
- **Username:** email пользователя (Manager или Customer)
- **Password:** пароль пользователя (для Manager) или пустая строка (для Customer, пока не реализована полноценная аутентификация)

### Пример запроса с аутентификацией:

```bash
curl -u manager@example.com:password123 https://localhost:8443/managers/{id}
```

## Дополнительные ресурсы

- [Let's Encrypt Documentation](https://letsencrypt.org/docs/)
- [Spring Boot SSL Configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.webserver.configure-ssl)
- [Spring Security Documentation](https://docs.spring.io/spring-security/reference/index.html)


