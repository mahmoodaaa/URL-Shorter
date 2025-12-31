# 🚨 Exception Handling Guide

## 📋 نظام معالجة الأخطاء في المشروع

تم تصميم نظام شامل لمعالجة جميع الأخطاء بشكل موحد واحترافي.

---

## 🏗️ البنية الهرمية للـ Exceptions

```
RuntimeException
    ↓
ApiBaseException (abstract)
    ↓
    ├── RecordNotFoundExciption (404 NOT FOUND)
    ├── ConflictException (409 CONFLICT)
    ├── UnauthorizedException (401 UNAUTHORIZED)
    ├── UrlExpiredException (410 GONE)
    └── BadRequestException (400 BAD REQUEST)
```

---

## 📦 Exception Classes

### 1. `ApiBaseException` (Abstract Base)
```java
public abstract class ApiBaseException extends RuntimeException {
    private final HttpStatus statusCode;
    
    public ApiBaseException(String message, HttpStatus statusCode) {
        super(message);
        this.statusCode = statusCode;
    }
}
```

**الغرض:** Base class لجميع الـ Custom Exceptions

---

### 2. `RecordNotFoundExciption` - 404 NOT FOUND
```java
throw new RecordNotFoundExciption("Short URL not found: " + shortCode);
throw new RecordNotFoundExciption("URL not found with ID: " + urlId);
```

**متى نستخدمه:**
- ✅ عند عدم إيجاد URL مختصر
- ✅ عند عدم إيجاد User
- ✅ عند عدم إيجاد Analytics record

**مثال من الكود:**
```java
// في UrlServiceImpl
public Url getUrlByShortCode(String shortCode) {
    return urlRepository.findByShortCode(shortCode)
            .orElseThrow(() -> new RecordNotFoundExciption(
                "Short URL not found: " + shortCode
            ));
}
```

---

### 3. `ConflictException` - 409 CONFLICT
```java
throw new ConflictException("Email already registered: " + email);
throw new ConflictException("Custom alias already exists: " + alias);
```

**متى نستخدمه:**
- ✅ عند تسجيل email موجود مسبقاً
- ✅ عند إنشاء custom alias موجود
- ✅ عند محاولة إنشاء short code duplicate

**مثال من الكود:**
```java
// في AuthServiceImpl
if (userRepository.existsByEmail(request.getEmail())) {
    throw new ConflictException("Email already registered: " + request.getEmail());
}

// في UrlServiceImpl
if (urlRepository.existsByCustomAlias(customAlias)) {
    throw new ConflictException("Custom alias already exists: " + customAlias);
}
```

---

### 4. `UnauthorizedException` - 401 UNAUTHORIZED
```java
throw new UnauthorizedException("Invalid email or password");
throw new UnauthorizedException("User not found with email: " + email);
```

**متى نستخدمه:**
- ✅ عند فشل تسجيل الدخول
- ✅ عند محاولة الوصول بدون token صالح
- ✅ عند انتهاء صلاحية الـ token

**مثال من الكود:**
```java
// في AuthServiceImpl
public AuthResponse login(LoginRequest request) {
    try {
        // Authentication logic...
    } catch (Exception e) {
        throw new UnauthorizedException("Invalid email or password");
    }
}
```

---

### 5. `UrlExpiredException` - 410 GONE
```java
throw new UrlExpiredException(shortCode, "has expired");
```

**متى نستخدمه:**
- ✅ عند محاولة الوصول لرابط منتهي الصلاحية

**مثال من الكود:**
```java
// في RedirectController
if (url.isExpired()) {
    throw new UrlExpiredException(shortCode, "has expired");
}
```

---

### 6. `BadRequestException` - 400 BAD REQUEST
```java
throw new BadRequestException("Invalid URL format");
throw new BadRequestException("Short code must be alphanumeric");
```

**متى نستخدمه:**
- ✅ عند إدخال بيانات غير صالحة
- ✅ عند محاولة إجراء عملية غير مسموحة

---

## 🎯 Error Response Format

### Successful Response
```json
{
  "success": true,
  "message": "URL created successfully",
  "data": {
    "id": 1,
    "shortCode": "abc123",
    "originalUrl": "https://example.com"
  },
  "status": "OK",
  "timestamp": "2025-11-25 10:30:45"
}
```

### Error Response (404 - Not Found)
```json
{
  "success": false,
  "message": "Short URL not found: xyz789",
  "data": {
    "message": "Short URL not found: xyz789",
    "path": "/xyz789",
    "exceptionType": "RecordNotFoundExciption",
    "status": "NOT_FOUND",
    "timestamp": "2025-11-25 10:30:45"
  },
  "status": "NOT_FOUND",
  "timestamp": "2025-11-25 10:30:45"
}
```

### Error Response (409 - Conflict)
```json
{
  "success": false,
  "message": "Email already registered: test@example.com",
  "data": {
    "message": "Email already registered: test@example.com",
    "path": "/api/auth/register",
    "exceptionType": "ConflictException",
    "status": "CONFLICT",
    "timestamp": "2025-11-25 10:30:45"
  },
  "status": "CONFLICT",
  "timestamp": "2025-11-25 10:30:45"
}
```

### Validation Error Response (400 - Bad Request)
```json
{
  "success": false,
  "message": "Validation failed. Please check your input.",
  "data": {
    "errors": [
      "email: Email should be valid",
      "password: Password must be at least 6 characters",
      "fullName: Full name is required"
    ],
    "uri": "/api/auth/register",
    "timestamp": "2025-11-25 10:30:45"
  },
  "status": "BAD_REQUEST",
  "timestamp": "2025-11-25 10:30:45"
}
```

### URL Expired Response (410 - Gone)
```json
{
  "success": false,
  "message": "Short URL 'abc123' has expired",
  "data": {
    "message": "Short URL 'abc123' has expired",
    "path": "/abc123",
    "exceptionType": "UrlExpiredException",
    "status": "GONE",
    "timestamp": "2025-11-25 10:30:45"
  },
  "status": "GONE",
  "timestamp": "2025-11-25 10:30:45"
}
```

---

## 🔍 GlobalExceptionHandler - شرح مفصل

### Handlers الموجودة:

#### 1. **Validation Errors Handler**
```java
@ExceptionHandler(MethodArgumentNotValidException.class)
```
- يمسك أخطاء الـ Bean Validation
- يجمع جميع الأخطاء في قائمة
- يرجع response بكل الأخطاء

#### 2. **RecordNotFoundExciption Handler**
```java
@ExceptionHandler(RecordNotFoundExciption.class)
```
- يمسك أخطاء 404 Not Found
- يسجل warning في الـ logs

#### 3. **ConflictException Handler**
```java
@ExceptionHandler(ConflictException.class)
```
- يمسك أخطاء 409 Conflict
- يستخدم عند وجود duplicate entries

#### 4. **UnauthorizedException Handler**
```java
@ExceptionHandler(UnauthorizedException.class)
```
- يمسك أخطاء 401 Unauthorized
- يستخدم في Authentication failures

#### 5. **UrlExpiredException Handler**
```java
@ExceptionHandler(UrlExpiredException.class)
```
- يمسك أخطاء 410 Gone
- خاص بالـ URLs المنتهية الصلاحية

#### 6. **BadRequestException Handler**
```java
@ExceptionHandler(BadRequestException.class)
```
- يمسك أخطاء 400 Bad Request
- للـ invalid input data

#### 7. **Spring Security Exceptions**
```java
@ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
```
- يمسك أخطاء Spring Security Authentication
- يحولها لـ response موحد

#### 8. **ApiBaseException Handler** (Fallback)
```java
@ExceptionHandler(ApiBaseException.class)
```
- يمسك أي Custom Exception يرث من ApiBaseException

#### 9. **Global Exception Handler** (Last Resort)
```java
@ExceptionHandler(Exception.class)
```
- يمسك أي exception غير متوقع
- يرجع 500 Internal Server Error
- يسجل الـ stack trace في الـ logs

---

## 🎓 Best Practices

### ✅ DO:
```java
// استخدم الـ Exception المناسب
throw new RecordNotFoundExciption("Short URL not found: " + shortCode);

// أضف رسالة واضحة
throw new ConflictException("Email already registered: " + email);

// تحقق من الشروط قبل الرمي
if (url.isExpired()) {
    throw new UrlExpiredException(shortCode, "has expired");
}
```

### ❌ DON'T:
```java
// لا ترمي Exception عام
throw new Exception("Something went wrong");

// لا ترمي بدون رسالة واضحة
throw new RecordNotFoundExciption("");

// لا تستخدم Exception خاطئ
throw new ConflictException("URL not found"); // يجب استخدام RecordNotFoundExciption
```

---

## 📊 HTTP Status Codes المستخدمة

| Code | Status | Exception | الاستخدام |
|------|--------|-----------|-----------|
| 200 | OK | - | Success |
| 201 | CREATED | - | Resource created |
| 400 | BAD REQUEST | BadRequestException, Validation | Invalid input |
| 401 | UNAUTHORIZED | UnauthorizedException | Authentication failed |
| 404 | NOT FOUND | RecordNotFoundExciption | Resource not found |
| 409 | CONFLICT | ConflictException | Duplicate entry |
| 410 | GONE | UrlExpiredException | Resource expired |
| 500 | INTERNAL SERVER ERROR | Exception | Unexpected error |

---

## 🧪 أمثلة اختبار

### Test 1: URL Not Found
```bash
curl http://localhost:8080/invalid-code
```

**Response:**
```json
{
  "success": false,
  "message": "Short URL not found: invalid-code",
  "status": "NOT_FOUND"
}
```

### Test 2: Email Already Exists
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email": "existing@example.com", "password": "123456", "fullName": "Test"}'
```

**Response:**
```json
{
  "success": false,
  "message": "Email already registered: existing@example.com",
  "status": "CONFLICT"
}
```

### Test 3: Validation Error
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email": "invalid-email", "password": "12"}'
```

**Response:**
```json
{
  "success": false,
  "message": "Validation failed. Please check your input.",
  "data": {
    "errors": [
      "email: Email should be valid",
      "password: Password must be at least 6 characters",
      "fullName: Full name is required"
    ]
  },
  "status": "BAD_REQUEST"
}
```

---

## 🔧 كيف تضيف Exception جديد

### الخطوة 1: أنشئ Exception Class
```java
package com.example.URL_Shortener_Service.with.Analytics.exception;

import org.springframework.http.HttpStatus;

public class CustomException extends ApiBaseException {
    public CustomException(String message) {
        super(message, HttpStatus.FORBIDDEN); // 403
    }
}
```

### الخطوة 2: أضف Handler في GlobalExceptionHandler
```java
@ExceptionHandler(CustomException.class)
public ResponseEntity<ApiResponse<ErrorDetails>> handleCustomException(
        CustomException ex, WebRequest request) {
    
    log.warn("Custom exception: {}", ex.getMessage());

    ErrorDetails error = ErrorDetails.builder()
            .message(ex.getMessage())
            .path(request.getDescription(false).replace("uri=", ""))
            .exceptionType(ex.getClass().getSimpleName())
            .status(ex.getStatusCode())
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.status(ex.getStatusCode())
            .body(ApiResponse.failure(ex.getStatusCode(), ex.getMessage(), error));
}
```

### الخطوة 3: استخدمه في الكود
```java
if (someCondition) {
    throw new CustomException("Custom error message");
}
```

---

## 📝 ملاحظات مهمة

1. **Logging**: كل exception يتم تسجيله في الـ logs مع المستوى المناسب:
   - `log.warn()` للأخطاء المتوقعة (404, 409, 401)
   - `log.error()` للأخطاء غير المتوقعة (500)

2. **Response Format**: كل الـ responses تستخدم `ApiResponse<T>` wrapper

3. **Exception Hierarchy**: استخدام `ApiBaseException` يسهل إضافة exceptions جديدة

4. **Path Cleaning**: نستخدم `.replace("uri=", "")` لتنظيف المسار

5. **Timestamp**: كل response يحتوي على timestamp بصيغة موحدة

---

## ✅ Checklist

- [x] ApiBaseException كـ base class
- [x] Custom exceptions لكل حالة
- [x] GlobalExceptionHandler شامل
- [x] ApiResponse wrapper موحد
- [x] ErrorDetails و ValidationError DTOs
- [x] Logging مناسب
- [x] HTTP Status Codes صحيحة
- [x] رسائل خطأ واضحة

---

**المشروع الآن يحتوي على نظام exception handling احترافي وشامل! 🎉**

