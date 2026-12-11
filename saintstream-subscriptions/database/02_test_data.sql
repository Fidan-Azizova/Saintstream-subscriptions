USE saintstream_subs;

-- Bütün test istifadəçilərinin şifrəsi: password123
INSERT INTO users (username, email, password_hash) VALUES
('aysel', 'aysel@test.com', '$2a$10$Lme.N8nq8gTcaG89oy5Klu4GJvyhXDlddewGk2dK1PbhMqNP1ZXtC'),
('murad', 'murad@test.com', '$2a$10$Lme.N8nq8gTcaG89oy5Klu4GJvyhXDlddewGk2dK1PbhMqNP1ZXtC'),
('leyla', 'leyla@test.com', '$2a$10$Lme.N8nq8gTcaG89oy5Klu4GJvyhXDlddewGk2dK1PbhMqNP1ZXtC');

-- DİQQƏT: plan adları, qiymətlər və dəyərlər NÜMUNƏDİR. Figma-dakı cədvəllə əvəz edin.
INSERT INTO pricing_plans (name, description, monthly_price, yearly_price, is_popular) VALUES
('Basic',    'Essential movies and shows for one screen', 9.99,  99.99,  FALSE),
('Standard', 'More content and HD streaming for two screens', 12.99, 129.99, TRUE),
('Premium',  'Everything, in the best quality, for the whole family', 14.99, 149.99, FALSE);

INSERT INTO plan_features (plan_id, feature_name, feature_value, order_number) VALUES
(1, 'Price', '$9.99/month', 1),
(1, 'Content', 'Access to a wide selection of movies and shows', 2),
(1, 'Devices', 'Watch on 1 device at a time', 3),
(1, 'Free Trial', '7 Days', 4),
(1, 'Cancel Anytime', 'Yes', 5),
(1, 'HDR', 'No', 6),
(1, 'Dolby Atmos', 'No', 7),
(1, 'Ad-Free', 'Yes', 8),
(1, 'Offline Viewing', 'No', 9),
(1, 'Family Sharing', 'No', 10),
(2, 'Price', '$12.99/month', 1),
(2, 'Content', 'Access to most movies and shows, including new releases', 2),
(2, 'Devices', 'Watch on 2 devices simultaneously', 3),
(2, 'Free Trial', '7 Days', 4),
(2, 'Cancel Anytime', 'Yes', 5),
(2, 'HDR', 'Yes', 6),
(2, 'Dolby Atmos', 'Yes', 7),
(2, 'Ad-Free', 'Yes', 8),
(2, 'Offline Viewing', 'Yes, for select titles', 9),
(2, 'Family Sharing', 'Yes, up to 5 family members', 10),
(3, 'Price', '$14.99/month', 1),
(3, 'Content', 'Access to all movies and shows, including exclusive content', 2),
(3, 'Devices', 'Watch on 4 devices simultaneously', 3),
(3, 'Free Trial', '7 Days', 4),
(3, 'Cancel Anytime', 'Yes', 5),
(3, 'HDR', 'Yes', 6),
(3, 'Dolby Atmos', 'Yes', 7),
(3, 'Ad-Free', 'Yes', 8),
(3, 'Offline Viewing', 'Yes, for all titles', 9),
(3, 'Family Sharing', 'Yes, up to 6 family members', 10);

-- leyla (id=3) abunəliksizdir: subscribe testi üçün
INSERT INTO user_subscriptions (user_id, plan_id, billing_cycle, is_trial, status, started_at, expires_at) VALUES
(1, 2, 'monthly', FALSE, 'active', NOW(), NOW() + INTERVAL 30 DAY),
(2, 3, 'monthly', TRUE,  'trial',  NOW(), NOW() + INTERVAL 7 DAY);
