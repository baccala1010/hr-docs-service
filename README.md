# HR Documents Management System

Система учета сотрудников и генерации кадровых документов с полным циклом согласований.

## Возможности системы

- ✅ Управление сотрудниками, отделами и должностями
- ✅ Генерация кадровых документов (справки, договоры, приказы, NDA)
- ✅ Workflow согласований с несколькими этапами
- ✅ Шаблоны документов с поддержкой HTML → PDF
- ✅ Автоматическая нумерация документов
- ✅ Ролевая модель доступа (ADMIN, HR, MANAGER, EMPLOYEE)
- ✅ Аудит всех операций
- ✅ JWT аутентификация
- ✅ REST API с OpenAPI/Swagger документацией
- ✅ Хранение файлов в MinIO (S3-совместимое)

## Технологический стек

- **Backend**: Java 21, Spring Boot 3.2.1, Spring Security, Spring Data JPA
- **База данных**: PostgreSQL 15, Flyway миграции  
- **Безопасность**: JWT токены, BCrypt шифрование паролей
- **Файловое хранилище**: MinIO (S3-совместимое)
- **PDF генерация**: Thymeleaf + OpenHTMLToPDF
- **Документация**: OpenAPI 3.0/Swagger UI
- **Контейнеризация**: Docker, Docker Compose

## Быстрый старт

### Предварительные требования

- Java 21+
- Maven 3.6+
- Docker и Docker Compose

### Запуск через Docker Compose (рекомендуется)

1. Клонируйте репозиторий:
```bash
git clone <repository-url>
cd hr-docs-service
```

2. Соберите приложение:
```bash
mvn clean package -DskipTests
```

3. Запустите все сервисы:
```bash
docker-compose up --build
```

4. Дождитесь полного запуска всех сервисов (~2-3 минуты)

### Доступные эндпоинты

- **Приложение**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **MinIO Console**: http://localhost:9001 (minioadmin/minioadmin)
- **База данных**: localhost:5432 (hr_user/hr_password)

### Тестовые учетные данные

По умолчанию создается администратор:
- **Username**: admin
- **Password**: admin123

## API Documentation

### Аутентификация

#### Вход в систему
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

Ответ:
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "username": "admin",
  "email": "admin@company.com"
}
```

### Управление сотрудниками

#### Создание сотрудника
```bash
curl -X POST http://localhost:8080/api/v1/employees \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Иванов Иван Иванович",
    "iin": "123456789012",
    "email": "ivanov@company.com",
    "phone": "+7 777 123 45 67",
    "birthDate": "1990-01-15",
    "employedAt": "2024-01-01",
    "departmentId": "DEPARTMENT_UUID",
    "positionId": "POSITION_UUID",
    "employmentType": "FULL",
    "salaryBase": 500000,
    "salaryCurrency": "KZT",
    "workSchedule": "Пн-Пт 9:00-18:00"
  }'
```

#### Получение списка сотрудников
```bash
curl -X GET "http://localhost:8080/api/v1/employees?page=0&size=10" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

### Управление документами

#### Создание документа
```bash
curl -X POST http://localhost:8080/api/v1/documents \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "CERTIFICATE",
    "employeeId": "EMPLOYEE_UUID",
    "templateId": "TEMPLATE_UUID",
    "data": {
      "includeSalary": true
    }
  }'
```

#### Генерация PDF документа
```bash
curl -X POST http://localhost:8080/api/v1/documents/{documentId}/generate \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

#### Скачивание PDF файла
```bash
curl -X GET http://localhost:8080/api/v1/documents/{documentId}/file \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  --output document.pdf
```

## Ролевая модель

### Роли и права доступа

| Роль | Права |
|------|-------|
| **EMPLOYEE** | Просмотр своих данных и документов, создание заявлений на увольнение, запрос справок |
| **MANAGER** | Управление подчиненными, согласование их документов |
| **HR** | Полное управление сотрудниками, создание шаблонов, запуск генерации документов |
| **ADMIN** | Полный доступ, управление пользователями, системные настройки |

## Типы документов и шаблоны

### Поддерживаемые типы документов

1. **CERTIFICATE** - Справка с места работы
2. **CONTRACT** - Трудовой договор  
3. **NDA** - Соглашение о неразглашении
4. **ORDER** - Приказ (прием, перевод, увольнение, отпуск)
5. **RESIGNATION** - Заявление на увольнение

### Плейсхолдеры для шаблонов

#### Общие плейсхолдеры сотрудника:
- `{{employee.fullName}}` - Полное имя
- `{{employee.iin}}` - ИИН
- `{{employee.position}}` - Должность
- `{{employee.department}}` - Отдел
- `{{employee.hireDate}}` - Дата приема
- `{{employee.salaryBase}}` - Оклад
- `{{employee.salaryCurrency}}` - Валюта
- `{{employee.managerName}}` - Имя руководителя

#### Плейсхолдеры компании:
- `{{company.name}}` - Название компании
- `{{company.bin}}` - БИН компании
- `{{company.address}}` - Адрес компании

#### Специфичные плейсхолдеры:
- `{{certificate.includeSalary}}` - Включать ли оклад в справку
- `{{contract.number}}` - Номер договора
- `{{order.type}}` - Тип приказа
- `{{resignation.reason}}` - Причина увольнения

### Пример шаблона справки

```html
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Справка с места работы</title>
</head>
<body>
    <h2>СПРАВКА</h2>
    <p>Выдана {{employee.fullName}}, работающему(ей) в {{company.name}} 
       в должности {{employee.position}} с {{employee.hireDate}}.</p>
    
    <p>Отдел: {{employee.department}}</p>
    
    {{#if certificate.includeSalary}}
    <p>Оклад: {{employee.salaryBase}} {{employee.salaryCurrency}}</p>
    {{/if}}
    
    <p>Справка выдана по месту требования.</p>
    <p>Дата: {{now}}</p>
</body>
</html>
```

## Жизненный цикл документа

1. **DRAFT** - Создание черновика документа
2. **ON_APPROVAL** - Запуск процесса согласования
3. **APPROVED** - Документ согласован всеми участниками
4. **GENERATED** - PDF сгенерирован, присвоен номер
5. **SIGNED** - Документ подписан (опционально)
6. **CANCELLED** - Документ отменен

### Процесс согласования

1. HR/сотрудник создает документ
2. Система определяет маршрут согласования
3. Каждый согласующий может APPROVED/REJECTED с комментарием
4. При REJECTED документ возвращается в DRAFT
5. После финального APPROVED генерируется PDF с номером
6. Все действия логируются в аудит

## Нумерация документов

Система поддерживает автоматическую нумерацию с настраиваемыми паттернами:

- **Справки**: `CERT-{yyyyMMdd}-{seq}` (например: CERT-20240115-0001)
- **Договоры**: `CTR-{yyyy}-{seq}` (например: CTR-2024-0001)  
- **Приказы**: `ORD-{yyyy}-{seq}` (например: ORD-2024-0001)
- **NDA**: `NDA-{yyyy}-{seq}` (например: NDA-2024-0001)
- **Заявления**: `RSN-{yyyy}-{seq}` (например: RSN-2024-0001)

Нумерация обеспечивается транзакционно с пессимистической блокировкой.

## Сценарии приемки

### Сценарий 1: Создание сотрудника и генерация справки

```bash
# 1. Войти в систему
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | jq -r .accessToken)

# 2. Получить ID отдела и должности
DEPT_ID=$(curl -s -X GET http://localhost:8080/api/v1/departments \
  -H "Authorization: Bearer $TOKEN" | jq -r '.[0].id')

POS_ID=$(curl -s -X GET http://localhost:8080/api/v1/positions \
  -H "Authorization: Bearer $TOKEN" | jq -r '.[0].id')

# 3. Создать сотрудника
EMP_ID=$(curl -s -X POST http://localhost:8080/api/v1/employees \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{
    \"fullName\": \"Тестовый Сотрудник\",
    \"email\": \"test@company.com\",
    \"employedAt\": \"2024-01-01\",
    \"departmentId\": \"$DEPT_ID\",
    \"positionId\": \"$POS_ID\",
    \"salaryBase\": 300000
  }" | jq -r .id)

# 4. Создать справку
DOC_ID=$(curl -s -X POST http://localhost:8080/api/v1/documents \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{
    \"type\": \"CERTIFICATE\",
    \"employeeId\": \"$EMP_ID\",
    \"data\": {\"includeSalary\": true}
  }" | jq -r .id)

# 5. Сгенерировать PDF
curl -X POST http://localhost:8080/api/v1/documents/$DOC_ID/generate \
  -H "Authorization: Bearer $TOKEN"

# 6. Скачать PDF
curl -X GET http://localhost:8080/api/v1/documents/$DOC_ID/file \
  -H "Authorization: Bearer $TOKEN" \
  --output certificate.pdf

echo "Справка сохранена в файл certificate.pdf"
```

### Сценарий 2: Процесс согласования трудового договора

```bash
# 1. Создать договор
CONTRACT_ID=$(curl -s -X POST http://localhost:8080/api/v1/documents \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{
    \"type\": \"CONTRACT\",
    \"employeeId\": \"$EMP_ID\",
    \"data\": {
      \"salary\": 400000,
      \"effectiveFrom\": \"2024-02-01\"
    }
  }" | jq -r .id)

# 2. Запустить согласование
curl -X POST http://localhost:8080/api/v1/documents/$CONTRACT_ID/approvals \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "[\"$MANAGER_ID\", \"$HR_DIRECTOR_ID\"]"

# 3. Согласовать как менеджер
curl -X POST http://localhost:8080/api/v1/documents/approvals/{stepId}/approve \
  -H "Authorization: Bearer $MANAGER_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"comment\": \"Согласовано\"}"

# 4. Согласовать как HR директор
curl -X POST http://localhost:8080/api/v1/documents/approvals/{stepId}/approve \
  -H "Authorization: Bearer $HR_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"comment\": \"Финальное согласование\"}"

# 5. После финального согласования автоматически генерируется PDF с номером
```

## Конфигурация и настройки

### Переменные окружения

| Переменная | Описание | Значение по умолчанию |
|------------|----------|----------------------|
| `DB_USERNAME` | Пользователь БД | hr_user |
| `DB_PASSWORD` | Пароль БД | hr_password |
| `JWT_SECRET` | Секретный ключ JWT | mySecretKey123... |
| `MINIO_ENDPOINT` | URL MinIO | http://localhost:9000 |
| `MINIO_ACCESS_KEY` | Ключ доступа MinIO | minioadmin |
| `MINIO_SECRET_KEY` | Секретный ключ MinIO | minioadmin |

### Настройка паттернов нумерации

Паттерны нумерации можно изменить в базе данных:

```sql
UPDATE number_sequences 
SET pattern = 'CERT-{yyyy}-{MM}-{seq}' 
WHERE doc_type = 'CERTIFICATE';
```

## Разработка и тестирование

### Запуск в режиме разработки

```bash
# Запустить только БД и MinIO
docker-compose up postgres minio

# Запустить приложение через IDE или Maven
mvn spring-boot:run
```

### Запуск тестов

```bash
mvn test
```

### Интеграционные тесты

```bash
mvn verify -Dspring.profiles.active=test
```

## Мониторинг и логи

### Просмотр логов приложения

```bash
docker-compose logs -f app
```

### Health check

```bash
curl http://localhost:8080/actuator/health
```

### Аудит операций

Все критичные операции логируются в таблицу `audit_log`:

```sql
SELECT * FROM audit_log 
WHERE entity = 'Document' 
ORDER BY timestamp DESC;
```

## Расширение функциональности

### Добавление DOCX движка

Для поддержки DOCX шаблонов добавьте зависимость:

```xml
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-scratchpad</artifactId>
    <version>5.2.4</version>
</dependency>
```

И создайте сервис `DocxTemplateService` аналогично `PdfTemplateService`.

### Добавление нотификаций

1. Добавьте зависимость Spring Boot Mail
2. Создайте `NotificationService`
3. Интегрируйте с процессом согласований

### Мультиорганизация

Добавьте поле `tenant_id` во все основные таблицы и фильтруйте данные по организации.

## Устранение неполадок

### Приложение не запускается

1. Проверьте доступность БД: `docker-compose logs postgres`
2. Проверьте переменные окружения
3. Убедитесь что порты 8080, 5432, 9000 свободны

### Ошибки генерации PDF

1. Проверьте корректность HTML шаблона
2. Убедитесь что MinIO доступен
3. Проверьте логи: `docker-compose logs app`

### Проблемы с JWT

1. Проверьте секретный ключ JWT (должен быть минимум 32 символа)
2. Убедитесь что токен передается в заголовке Authorization
3. Проверьте время жизни токена в конфигурации

## Поддержка

Для получения поддержки создайте issue в репозитории с подробным описанием проблемы и логами.
