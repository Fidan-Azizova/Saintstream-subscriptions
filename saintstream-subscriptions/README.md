# SaintStream Subscriptions (BE-SB-001, 002, 003)

Java 17+, Spring Boot 3, JdbcTemplate, MySQL.

## İşə salmaq
1. MySQL Workbench-də əvvəl `database/01_schema.sql`, sonra `database/02_test_data.sql` işlədin.
   (01_schema.sql `saintstream_subs` bazasındakı cədvəlləri silib yenidən yaradır.)
2. MySQL şifrəsini environment variable kimi verin: `DB_PASSWORD=...` (IntelliJ: Run > Edit Configurations).
3. `mvn spring-boot:run` və ya IntelliJ-də `Application` sinfini Run edin.
4. Swagger: http://localhost:8080/swagger-ui/index.html

Test istifadəçiləri (şifrə: `password123`):
aysel@test.com (active), murad@test.com (trial), leyla@test.com (abunəliksiz).

## Postman
`postman/` qovluğundakı faylı Import edin və sorğuları sıra ilə göndərin (01 login tokeni özü saxlayır).

## Təhvildən əvvəl yoxlayın
- Plan adları, qiymətlər və xüsusiyyət dəyərləri NÜMUNƏDİR. `02_test_data.sql`-i Figma-dakı cədvəllə dəyişin.
- `users` və `pricing_plans` sizdə artıq varsa, öz cədvəllərinizi saxlayın. Kod bu sütunları gözləyir:
  users(id, username, email, password_hash, created_at);
  pricing_plans(id, name, description, monthly_price, yearly_price, is_popular).
- Əsas layihədə login/authMiddleware varsa, `AuthController` əvəzinə onu istifadə edin.
  AuthMiddleware `userId`-ni request-ə Integer kimi yazır.
  `login` ayrıca əlavə edilib, tapşırığa daxil deyil.

## Əvvəlki profil ZIP-indən fərqlər
- `billingCycle`: `MONTHLY/YEARLY` enum yox, tapşırıqdakı kimi `monthly/yearly`.
- Profil trial abunəliyi də göstərir (əvvəl yalnız `status = 'active'` idi).
- Vaxtı bitmiş abunəlik aktiv sayılmır.
- Qiymət `price` yox, billing cycle-a görə `monthly_price` / `yearly_price`.
- JSON sahələri tapşırıqdakı kimi: `billing_cycle`, `is_trial`, `created_at` və s.
- SubscriptionController-in boş (`return null`) metodları tam yazılıb.

## Tapşırıqda deyilməyən qərarlar
- Planlar endpointi açıqdır (token tələb etmir).
- Abunəlik yoxdursa cancel 404 qaytarır.
- Vaxtı bitmiş qeyd yeni subscribe zamanı history-yə `expired` kimi köçürülür.
- Trial ləğv edilib yenidən götürülə bilər, buna məhdudiyyət qoyulmayıb.
