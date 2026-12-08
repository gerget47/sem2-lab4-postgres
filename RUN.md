# Лабораторная работа 4

Выполнил Игорь Гергет

## Запуск

Нужны JDK 21 и Docker

```powershell
docker compose up -d
.\mvnw.cmd spring-boot:run
```

API доступно на `http://localhost:8080`, маршруты описаны в `spec.yaml`

Flyway применяет миграции при запуске, Hibernate проверяет схему

## Тесты

В Linux или WSL с установленными `curl` и `jq`

```bash
bash .test/run-test.sh
```
