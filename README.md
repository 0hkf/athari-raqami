# أثري رقمي 🌟

> **Athari Raqami** — منصة المحافظ الرقمية للمعلمات

## 📌 نظرة عامة

منصة ويب تتيح للمعلمات عرض شهاداتهن الرقمية وإنجازاتهن، مع إمكانية تقييمها من قِبَل مديرات المدرسة.

---

## 🛠 المكدس التقني

| الطبقة | التقنية |
|---|---|
| Backend | Java Spring Boot 3.2 |
| Frontend | React 18 + Vite + TailwindCSS |
| Database | PostgreSQL 16 |
| Storage | AWS S3 |
| Auth | JWT (Access + Refresh Tokens) |

---

## 🚀 التشغيل

### 1. تشغيل قاعدة البيانات
```bash
docker-compose up -d
```

### 2. تشغيل الـ Backend

> ⚠️ أضف بياناتك في `backend/src/main/resources/application.yml` أولاً (AWS credentials)

```bash
cd backend
mvn spring-boot:run
```

الخادم يعمل على: `http://localhost:8080`

### 3. تشغيل الـ Frontend
```bash
cd frontend
npm install
npm run dev
```

الواجهة تعمل على: `http://localhost:5173`

---

## 📁 هيكل المشروع

```
athari-raqami/
├── backend/                     # Spring Boot API
│   └── src/main/java/com/athari/raqami/
│       ├── config/              # Security, S3, CORS
│       ├── controller/          # REST Controllers
│       ├── dto/                 # Request/Response objects
│       ├── entity/              # JPA Entities
│       ├── exception/           # Error handling
│       ├── repository/          # Database queries
│       ├── security/            # JWT + Spring Security
│       ├── service/             # Business logic
│       └── util/                # Email validator
├── frontend/                    # React UI
│   └── src/
│       ├── api/                 # Axios clients
│       ├── contexts/            # Auth context
│       └── pages/               # Route pages
└── docker-compose.yml           # PostgreSQL
```

---

## 🔑 API الرئيسية

| Method | Endpoint | الوصول |
|---|---|---|
| POST | `/api/auth/register` | عام |
| POST | `/api/auth/login` | عام |
| GET  | `/api/certificates` | مصادق |
| POST | `/api/certificates` | معلمة |
| POST | `/api/certificates/{id}/upload` | معلمة |
| POST | `/api/evaluations` | مديرة |
| GET  | `/api/search/teachers?q=` | عام |

---

## 🔒 الأمان

- BCrypt (cost 12) لتشفير كلمات المرور
- JWT Access Token (15 دقيقة) + Refresh Token (7 أيام)
- التسجيل مقيّد ببريد `@*.moe.gov.sa`
- RBAC كامل على مستوى الـ API endpoints

---

## ⚠️ الإعداد المطلوب قبل التشغيل

1. أنشئ حساب AWS وبكّت S3 باسم `athari-raqami-files`
2. أنشئ IAM User وانسخ الـ Access Key و Secret Key
3. أضف البيانات في `backend/src/main/resources/application.yml`:
```yaml
aws:
  credentials:
    access-key: YOUR_KEY_HERE
    secret-key: YOUR_SECRET_HERE
```
