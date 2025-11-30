Банковское API — Дипломный проект
RESTful-сервис для управления банковскими операциями с асинхронной обработкой событий через Apache Kafka.
Проект реализован на Spring Boot, использует MySQL в качестве основной базы данных и Kafka для обмена событиями в реальном времени.

🛠 Технологии
Backend: Java 21, Spring Boot 3+
База данных: MySQL 8
Message Broker: Apache Kafka (через Confluent Platform)
Сборка: Apache Maven
Контейнеризация: Docker, Docker Compose
Документация API: Swagger UI (OpenAPI 3)

🧱 Архитектура
+----------------+ +----------------+ +------------------+
| | | | | |
| REST Client | ----> | Bank API | ----> | MySQL (bankdb) |
| (Swagger / curl)| | (Spring Boot) | <---- | |
| | | | +------------------+
+----------------+ +--------+-------+
|
| (produce)
v
+------------------+
| |
| Kafka Topic |
| (bank-events) |
| |
+--------+---------+
|
| (consume)
v
+------------------+
| |
| Kafka Consumer |
| (логирование) |
| |
+------------------+

🚀 Быстрый запуск
Требования
Docker Desktop (https://www.docker.com/products/docker-desktop/) (запущен и инициализирован)
Git
(Опционально) Java 21 и Maven — только если вы хотите собирать JAR вручную
Шаги
Клонируйте репозиторий
git clone <ваш-репозиторий>
cd <папка-проекта>/demo
Соберите приложение
mvn clean package -DskipTests
Запустите инфраструктуру
docker-compose up --build
💡 При первом запуске Docker может загрузить образы MySQL и Kafka — это займёт 2–5 минут.

🌐 Доступные endpoints
После запуска:

Swagger UI (документация API):
http://localhost:8080/swagger-ui.html
Прямой вызов Kafka-эвента (пример):
curl -X POST "http://localhost:8080/kafka/publish?message=Test+transaction"
База данных MySQL доступна на хосте:
Хост: localhost
Порт: 3307
БД: bankdb
Пользователь: user
Пароль: userpass
📡 Kafka в действии
Откройте терминал с запущенным docker-compose.
Отправьте сообщение через Swagger или curl.
В логах контейнера bank-api вы увидите:
Received message: Test transaction
Это подтверждает, что:

Сообщение отправлено в топик bank-events
Потребитель (KafkaConsumer) его успешно обработал
📂 Структура проекта
demo/
├── src/main/java/com/example/demo/ # Исходный код
│ ├── kafka/ # KafkaProducer, KafkaConsumer, KafkaController
│ └── ... # Другие компоненты (контроллеры, сервисы, репозитории)
├── src/main/resources/
│ └── application.properties # Конфигурация Spring Boot
├── Dockerfile # Сборка образа приложения
├── docker-compose.yml # Описание инфраструктуры (MySQL, Kafka, Zookeeper, BankAPI)
├── pom.xml # Зависимости Maven
└── README.md # Этот файл

📝 Примечания
Проект использует профиль по умолчанию; все настройки можно переопределить через docker-compose.yml.
Для продакшена рекомендуется:
Заменить ddl-auto=validate (вместо update)
Убрать show-sql=true
Использовать .env-файлы для секретов
Kafka и Zookeeper запускаются через официальные образы Confluent Platform.
✨ Автор
[Зубанов Андрей]

Дипломный проект по курсу "Разработка серверных приложений", 2025 г.