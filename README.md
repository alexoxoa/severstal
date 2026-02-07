# Severstal Supply API — тестовое задание

Я сделала небольшой backend по тестовому заданию. Фронтенда нет, только API.

## Что было сделано
- Модели: поставщик, цена на период, поставка, позиции поставки, пользователь и роли.
- Поставщик задает цены на период.
- Приемка поставки с несколькими видами продукции.
- Отчет за период по поставщикам с итогами веса и стоимости.
- PostgreSQL и Flyway, есть стартовые данные.
- JWT авторизация, роли admin и supplier.
- Docker и Docker Compose для запуска.

## Стек
- Java 21, Spring Boot 3
- Spring Data JPA (Hibernate)
- PostgreSQL, Flyway
- Spring Security, JWT

## Типы продукции
APPLE_GALA, APPLE_GRANNY, PEAR_BARTLETT, PEAR_ANJOU

## Эндпоинты
- POST /api/auth/register — регистрация поставщика
- POST /api/auth/login — логин
- POST /api/prices — задать цену (ROLE_SUPPLIER)
- POST /api/deliveries — принять поставку
- GET /api/reports/deliveries?from=YYYY-MM-DD&to=YYYY-MM-DD — отчет

## Примеры запросов


# регистрация поставщика
curl -X POST http://localhost:8080/api/auth/register \
-H "Content-Type: application/json" \
-d '{
"username": "supplier_new",
"password": "pass1234",
"supplierName": "Supplier New",
"contactInfo": "contact@new.example.com"
}'



# login
curl -X POST http://localhost:8080/api/auth/login \
-H "Content-Type: application/json" \
-d '{"username":"admin","password":"admin"}'



# принять поставку
curl -X POST http://localhost:8080/api/deliveries \
-H "Authorization: Bearer <TOKEN>" \
-H "Content-Type: application/json" \
-d '{
"deliveryDate": "2026-02-07",
"items": [
{"productType": "APPLE_GALA", "weightKg": 120.5},
{"productType": "PEAR_BARTLETT", "weightKg": 55.75}
]
}'



# отчет
curl -X GET "http://localhost:8080/api/reports/deliveries?from=2026-02-01&to=2026-02-28" \
-H "Authorization: Bearer <TOKEN>"


## Запуск (Docker)
1. Проверь .env.
2. docker compose up --build
3. API на http://localhost:8080.

## Стартовые пользователи
- admin / admin — ROLE_ADMIN
- supplier_a / supplier_a — ROLE_SUPPLIER
- supplier_b / supplier_b — ROLE_SUPPLIER
- supplier_c / supplier_c — ROLE_SUPPLIER

Пароли в миграции захэшированы через pgcrypto.