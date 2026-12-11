[README (1).md](https://github.com/user-attachments/files/36200325/README.1.md)

# SaintStream Subscriptions API

SaintStream film platformasının abunəlik və profil hissəsi: planların müqayisəsi, abunə olmaq, abunəliyə baxmaq, ləğv etmək və istifadəçi profili.

## Texnologiyalar
- Java 17+
- Spring Boot 3 (Web, JDBC)
- MySQL 8
- JWT (Bearer Token), BCrypt
- Swagger (springdoc-openapi)

## Layihə strukturu
```
database/                 SQL faylları (cədvəllər və test datası)
postman/                  Postman kolleksiyası
src/main/java/com/saintstream/
  config/                 CORS, Swagger, qorunan route-lar
  controller/             HTTP endpointlər
  service/                biznes məntiqi
  repository/             SQL sorğuları
  security/               JWT və AuthMiddleware
  dto/                    sorğu və cavab modelləri
  exception/              xətaların idarəsi
```

## Quraşdırma
1. MySQL-də ardıcıl işlədin:
   - `database/01_schema.sql` (`saintstream_subs` bazasındakı cədvəlləri silib yenidən yaradır)
   - `database/02_test_data.sql`
2. Environment variable-ları təyin edin:

| Dəyişən | İzah | Default |
|---|---|---|
| `DB_USER` | MySQL istifadəçisi | `root` |
| `DB_PASSWORD` | MySQL şifrəsi | boş |
| `JWT_SECRET` | Token açarı, ən azı 32 simvol | yalnız development üçün açar |

3. Layihəni işə salın:
```bash
mvn spring-boot:run
```

- API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui/index.html`

## Verilənlər bazası
| Cədvəl | Təyinatı |
|---|---|
| `users` | İstifadəçilər |
| `pricing_plans` | Planlar, aylıq və illik qiymət |
| `plan_features` | Hər planın 10 xüsusiyyəti |
| `user_subscriptions` | Cari abunəlik (`user_id` UNIQUE) |
| `subscription_history` | Ləğv edilmiş və vaxtı bitmiş abunəliklər |

## Endpointlər
| Metod | URL | Token | Təsvir |
|---|---|---|---|
| POST | `/api/auth/login` | yox | Token almaq |
| GET | `/api/subscriptions/plans?billing=monthly` | yox | Planlar və xüsusiyyətləri (`monthly` / `yearly`) |
| POST | `/api/subscriptions/subscribe` | bəli | Abunə olmaq |
| GET | `/api/subscriptions/my` | bəli | Aktiv abunəlik |
| DELETE | `/api/subscriptions/cancel` | bəli | Abunəliyi ləğv etmək |
| GET | `/api/users/profile` | bəli | Profil və abunəlik |

Qorunan endpointlərə header əlavə olunur: `Authorization: Bearer <token>`

## Nümunə

`POST /api/subscriptions/subscribe`
```json
{
  "planId": 2,
  "billingCycle": "monthly",
  "isTrial": false
}
```

Cavab (201):
```json
{
  "success": true,
  "message": "Subscription activated successfully",
  "data": {
    "id": 3,
    "plan_id": 2,
    "billing_cycle": "monthly",
    "is_trial": false,
    "status": "active",
    "started_at": "2026-12-11T10:00:00",
    "expires_at": "2027-01-10T10:00:00"
  }
}
```

## Qaydalar
- Bir istifadəçinin eyni anda yalnız bir abunəliyi ola bilər.
- Müddət: trial 7 gün, aylıq 30 gün, illik 365 gün.
- Aktiv abunəlik yoxdursa, `/my` 404 qaytarır, `/profile` isə `subscription: null`.
- Ləğv edilən abunəlik `subscription_history`-ə köçürülür.

## Xəta kodları
| Kod | Səbəb |
|---|---|
| 400 | `planId` yoxdur, `billingCycle` / `billing` yanlışdır, JSON səhvdir |
| 401 | Token yoxdur, səhvdir və ya vaxtı keçib; login məlumatı yanlışdır |
| 404 | Plan və ya aktiv abunəlik tapılmadı |
| 409 | Artıq aktiv abunəlik var |

Xəta cavabının forması:
```json
{ "success": false, "message": "Plan not found" }
```

## Test
`postman/SaintStream-Subscriptions.postman_collection.json` faylını Postman-a import edib sorğuları sıra ilə göndərin.

Test istifadəçiləri (şifrə: `password123`):

| Email | Vəziyyət |
|---|---|
| aysel@test.com | active |
| murad@test.com | trial |
| leyla@test.com | abunəliyi yoxdur |

> Qeyd: test datasındakı plan adları, qiymətlər və xüsusiyyət dəyərləri nümunədir.
