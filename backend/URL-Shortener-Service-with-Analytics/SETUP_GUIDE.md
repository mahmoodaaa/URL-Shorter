# 🚀 دليل الإعداد والتشغيل - URL Shortener Service

## 📌 الخطوات بالعربي

### 1️⃣ إعداد قاعدة البيانات

#### تثبيت PostgreSQL
```bash
# Windows: قم بتنزيل من الموقع الرسمي
https://www.postgresql.org/download/windows/
```

#### إنشاء قاعدة البيانات
افتح PostgreSQL Command Line أو pgAdmin وقم بتنفيذ:

```sql
-- إنشاء قاعدة البيانات
CREATE DATABASE url_shortener_db;

-- إنشاء المستخدم (اختياري)
CREATE USER postgres WITH PASSWORD 'admin123';

-- منح الصلاحيات
GRANT ALL PRIVILEGES ON DATABASE url_shortener_db TO postgres;
```

---

### 2️⃣ تحميل GeoIP Database

1. اذهب إلى: https://dev.maxmind.com/geoip/geolite2-free-geolocation-data
2. قم بإنشاء حساب مجاني
3. حمل ملف `GeoLite2-City.mmdb`
4. ضعه في المسار: `src/main/resources/geoip/GeoLite2-City.mmdb`

> **ملاحظة**: الملف موجود بالفعل في المشروع، لكن يفضل تحديثه للحصول على بيانات أحدث.

---

### 3️⃣ تعديل إعدادات المشروع

افتح ملف `application.properties` وعدل:

```properties
# معلومات قاعدة البيانات
spring.datasource.url=jdbc:postgresql://localhost:5432/url_shortener_db
spring.datasource.username=postgres
spring.datasource.password=admin123

# غير الباسورد لقاعدة البيانات حسب إعداداتك
```

---

### 4️⃣ تشغيل المشروع

#### الطريقة الأولى: باستخدام Maven
```bash
cd backend/URL-Shortener-Service-with-Analytics
mvn clean install
mvn spring-boot:run
```

#### الطريقة الثانية: من IDE
1. افتح المشروع في IntelliJ IDEA أو Eclipse
2. انتظر حتى يحمل Maven كل المكتبات
3. شغل الملف: `UrlShortenerServiceWithAnalyticsApplication.java`

---

### 5️⃣ التحقق من التشغيل

#### افتح المتصفح:
```
http://localhost:8080
```

#### افتح Swagger UI لتجربة الـ API:
```
http://localhost:8080/swagger-ui.html
```

---

## 🧪 اختبار الـ API

### 1. تسجيل مستخدم جديد
```bash
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "fullName": "محمود أحمد",
  "email": "mahmoud@test.com",
  "password": "123456"
}
```

**النتيجة المتوقعة:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "fullName": "محمود أحمد",
    "email": "mahmoud@test.com",
    "role": "USER"
  }
}
```

احفظ الـ `token` لاستخدامه في الطلبات القادمة!

---

### 2. إنشاء رابط مختصر
```bash
POST http://localhost:8080/api/urls
Authorization: Bearer <ضع-التوكن-هنا>
Content-Type: application/json

{
  "originalUrl": "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
  "customAlias": "my-video",
  "title": "My Favorite Video"
}
```

**النتيجة:**
```json
{
  "id": 1,
  "originalUrl": "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
  "shortCode": "my-video",
  "shortUrl": "http://localhost:8080/my-video",
  "title": "My Favorite Video",
  "clickCount": 0,
  "isActive": true
}
```

---

### 3. فتح الرابط المختصر
```bash
GET http://localhost:8080/my-video
```

سيتم:
1. إعادة التوجيه للرابط الأصلي
2. تسجيل التحليلات تلقائياً

---

### 4. عرض التحليلات
```bash
GET http://localhost:8080/api/analytics/urls/1
Authorization: Bearer <ضع-التوكن-هنا>
```

**النتيجة:**
```json
{
  "urlId": 1,
  "shortCode": "my-video",
  "totalClicks": 5,
  "clicksByCountry": {
    "Palestine": 3,
    "Jordan": 2
  },
  "clicksByDevice": {
    "MOBILE": 3,
    "DESKTOP": 2
  },
  "clicksByBrowser": {
    "Chrome": 4,
    "Firefox": 1
  }
}
```

---

## 🎯 Endpoints Summary

| Method | Endpoint | الوصف | يحتاج Token؟ |
|--------|----------|-------|-------------|
| POST | `/api/auth/register` | تسجيل مستخدم جديد | ❌ |
| POST | `/api/auth/login` | تسجيل الدخول | ❌ |
| POST | `/api/urls` | إنشاء رابط مختصر | ✅ |
| GET | `/api/urls` | عرض جميع روابطي | ✅ |
| GET | `/api/urls/{id}` | عرض رابط معين | ✅ |
| DELETE | `/api/urls/{id}` | حذف رابط | ✅ |
| GET | `/api/analytics/urls/{id}` | عرض التحليلات | ✅ |
| GET | `/{shortCode}` | فتح الرابط المختصر | ❌ |

---

## 🐛 حل المشاكل الشائعة

### مشكلة: البرنامج لا يشتغل
```
Error: Could not connect to database
```

**الحل:**
- تأكد من تشغيل PostgreSQL
- تأكد من صحة username و password في `application.properties`
- تأكد من إنشاء قاعدة البيانات `url_shortener_db`

---

### مشكلة: GeoIP لا يعمل
```
WARN: GeoIP database not found
```

**الحل:**
- تأكد من وجود ملف `GeoLite2-City.mmdb` في المسار الصحيح
- إذا لم يكن موجود، حمله من موقع MaxMind

---

### مشكلة: Port 8080 محجوز
```
Error: Port 8080 already in use
```

**الحل:**
غير البورت في `application.properties`:
```properties
server.port=8081
```

---

## 📱 التكامل مع Frontend (React)

### مثال على استخدام API من React:

```javascript
// Register User
const register = async (userData) => {
  const response = await fetch('http://localhost:8080/api/auth/register', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(userData)
  });
  const data = await response.json();
  localStorage.setItem('token', data.token);
  return data;
};

// Create Short URL
const createShortUrl = async (urlData) => {
  const token = localStorage.getItem('token');
  const response = await fetch('http://localhost:8080/api/urls', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(urlData)
  });
  return response.json();
};

// Get Analytics
const getAnalytics = async (urlId) => {
  const token = localStorage.getItem('token');
  const response = await fetch(`http://localhost:8080/api/analytics/urls/${urlId}`, {
    headers: { 'Authorization': `Bearer ${token}` }
  });
  return response.json();
};
```

---

## ✅ Checklist قبل التشغيل

- [ ] PostgreSQL مثبت ويعمل
- [ ] قاعدة البيانات `url_shortener_db` تم إنشاؤها
- [ ] ملف `application.properties` تم تعديله
- [ ] ملف GeoIP موجود في المسار الصحيح
- [ ] Maven تم تحميل المكتبات
- [ ] البورت 8080 غير مستخدم

---

## 🎓 ملاحظات مهمة

1. **الأمان**: في Production، غير `jwt.secret` لقيمة أقوى
2. **CORS**: عدل `allowed-origins` في SecurityConfig حسب عنوان Frontend
3. **Database**: استخدم connection pooling في Production
4. **GeoIP**: حدث قاعدة البيانات شهرياً للحصول على دقة أفضل
5. **Logging**: في Production، غير `logging.level` إلى `INFO` أو `WARN`

---

## 📞 للدعم

إذا واجهت أي مشكلة:
1. تحقق من logs في الـ console
2. تأكد من أن جميع dependencies محملة
3. راجع الـ README.md الرئيسي

**بالتوفيق! 🚀**

