# OTP Service #
Микросервис на Java с архитектурой из четырех слоев, предоставляющий API для:
   - Регистрации и авторизации пользователей
   - Генерации одноразовых паролей
   - Доставки OTP через Email, SMS, Telegram и вывод в файл
   - Верификации кодов
   - Управления пользователями с ролями (ADMIN, USER)
   - JWT-авторизации

## Установка ##

1. Клонирование репозитория
```Bash
git clone https://github.com/yourusername/otp-service.git
cd otp-service
```


2. Конфигурация базы данных
   Создайте базу данных PostgreSQL:
```SQL
CREATE DATABASE otp_service;
```
Обновите src/main/resources/application.properties:
```Properties

db.url=jdbc:postgresql://localhost:5432/otp_service
db.user=postgres
db.password=your_password
db.driver=org.postgresql.Driver
```
3. Конфигурация каналов доставки
   Email (src/main/resources/email.properties):
```Properties

mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true
email.username=your-email@gmail.com
email.password=your-app-password
email.from=noreply@otpservice.com
```
SMS (src/main/resources/sms.properties):
```Properties

sms.api.url=https://api.twilio.com/2010-04-01
sms.account.sid=your-account-sid
sms.auth.token=your-auth-token
sms.from.number=+1234567890
```
Telegram (src/main/resources/telegram.properties):
```Properties

telegram.bot.token=your-bot-token
telegram.api.url=https://api.telegram.org/bot
```
4. Сборка и запуск
 ```Bash

n clean install
mvn exec:java -Dexec.mainClass="com.otp.Application"
```
Приложение запустится на http://localhost:8080
### Структура проекта ###
```CSS

Копировать код

otp-service/
├── pom.xml
├── README.md
├── src/main/java/com/otp/
│   ├── api/
│   │   ├── OtpController.java
│   │   ├── UserController.java
│   │   └── AuthController.java
│   ├── service/
│   │   ├── OtpService.java
│   │   └── UserService.java
│   ├── dao/
│   │   ├── UserDao.java
│   │   └── OtpDao.java
│   ├── model/
│   │   ├── User.java
│   │   ├── Otp.java
│   │   └── AuthRequest.java
│   ├── notification/
│   │   ├── NotificationService.java
│   │   ├── EmailNotificationService.java
│   │   ├── SmsNotificationService.java
│   │   └── TelegramNotificationService.java
│   ├── security/
│   │   └── JwtTokenProvider.java
│   └── Application.java
└── src/main/resources/
├── application.properties
├── email.properties
├── sms.properties
├── telegram.properties
└── logback.xml
```
## API Endpoints ##
### Авторизация ###
1. Регистрация пользователя
```CSS

POST /auth/register
Content-Type: application/json

{
"login": "user@example.com",
"password": "securePassword123",
"role": "USER"
}

Response 201:
{
"id": 1,
"login": "user@example.com",
"role": "USER",
"message": "User registered successfully"
}
```
2. Вход в систему
```CSS

POST /auth/login
Content-Type: application/json

{
"login": "user@example.com",
"password": "securePassword123"
}

Response 200:
{
"token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
"user_id": 1,
"login": "user@example.com",
"role": "USER"
}
```
### OTP операции ###
3. Запрос OTP кода
```CSS

POST /otp/request
Content-Type: application/json
Authorization: Bearer {token}

{
"recipient": "user@example.com",
"channel": "email"
}

Response 200:
{
"message": "OTP sent successfully",
"channel": "email",
"recipient": "user@example.com",
"expires_in_seconds": 300
}
```
4. Верификация OTP кода
```CSS

POST /otp/verify
Content-Type: application/json
Authorization: Bearer {token}

{
"recipient": "user@example.com",
"code": "123456"
}

Response 200:
{
"valid": true,
"message": "OTP verified successfully"
}
```
5. Проверка статуса OTP
```CSS

GET /otp/status/{recipient}
Authorization: Bearer {token}

Response 200:
{
"recipient": "user@example.com",
"attempts_left": 3,
"expires_in_seconds": 245,
"is_verified": false
}
```
### Управление пользователями ###
6. Получить список всех пользователей (ADMIN)
```CSS

GET /users
Authorization: Bearer {admin-token}

Response 200:
[{
"id": 1,
"login": "user1@example.com",
"role": "USER"
},
{
"id": 2,
"login": "user2@example.com",
"role": "USER"
}]
```
7. Получить пользователя по ID
```CSS

GET /users/{id}
Authorization: Bearer {token}

Response 200:
{
"id": 1,
"login": "user@example.com",
"role": "USER"
}
```
8. Удалить пользователя (ADMIN)
```CSS

DELETE /users/{id}
Authorization: Bearer {admin-token}

Response 200:
{
"message": "User deleted successfully"
}
```
### Примеры использования ###

Регистрация:
```Bash

curl -X POST http://localhost:8080/auth/register \
-H "Content-Type: application/json" \
-d '{
"login": "test@example.com",
"password": "Test123!",
"role": "USER"
}'
```
Вход:
```Bash

curl -X POST http://localhost:8080/auth/login \
-H "Content-Type: application/json" \
-d '{
"login": "test@example.com",
"password": "Test123!"
}'
```
Запрос OTP:
```Bash

curl -X POST http://localhost:8080/otp/request \
-H "Content-Type: application/json" \
-H "Authorization: Bearer YOUR_JWT_TOKEN" \
-d '{
"recipient": "test@example.com",
"channel": "email"
}'
```
Верификация OTP:
```Bash

curl -X POST http://localhost:8080/otp/verify \
-H "Content-Type: application/json" \
-H "Authorization: Bearer YOUR_JWT_TOKEN" \
-d '{
"recipient": "test@example.com",
"code": "123456"
}'
```

