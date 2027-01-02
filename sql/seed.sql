USE vitalab;

INSERT INTO users (username, password_hash, password_salt, role, active, created_at) VALUES
('admin_lab', 'dd6xwnB4PgnBAIwCMfBxkt1q/KalDeUJOigv+iSbppc=', 'RAKz5sAzwd99qnobRpCtaw==', 'ADMINISTRATOR', TRUE, '2026-03-01 09:00:00'),
('tech_ivanova', 'dpL5yHBcymp/RORXnaLXsF6aVOqvxdwtU7otjDthVac=', '0hljhrTpx5DJ/qgrmp9W2A==', 'LABORATORY_TECHNICIAN', TRUE, '2026-03-01 09:15:00'),
('patient_petrov', 'KFtF1WWjUZxixdG6SO4XJ6R8/lLzPnbCKN1ZT9f3bdg=', 'h3pXhjzl8ZmckiNcilieVQ==', 'PATIENT', TRUE, '2026-03-01 09:30:00');

INSERT INTO patients (user_id, full_name, egn, phone, email, birth_date) VALUES
(3, 'Георги Петров Димитров', '8504126780', '+359888111222', 'g.petrov.test@example.com', '1985-04-12'),
(NULL, 'Елена Стоянова Николова', '9209254531', '+359888333444', 'e.nikolova.test@example.com', '1992-09-25');

INSERT INTO lab_tests (code, name, category, unit, ref_min, ref_max, price,
                       fasting_required, fasting_hours, specimen_type, incubation_days) VALUES
('HEM-01', 'Хемоглобин (HGB)', 'HEMATOLOGY', 'g/L', 120.000, 175.000, 8.50, FALSE, NULL, NULL, NULL),
('HEM-02', 'Левкоцити (WBC)', 'HEMATOLOGY', '10^9/L', 3.500, 10.500, 8.50, FALSE, NULL, NULL, NULL),
('BIO-01', 'Кръвна захар (Глюкоза)', 'BIOCHEMISTRY', 'mmol/L', 3.800, 6.100, 7.00, NULL, 8, NULL, NULL),
('BIO-02', 'Общ холестерол', 'BIOCHEMISTRY', 'mmol/L', 3.000, 5.200, 9.00, NULL, 8, NULL, NULL),
('MIC-01', 'Стерилна урина - посявка', 'MICROBIOLOGY', 'CFU/mL', NULL, NULL, 18.00, NULL, NULL, 'Урина', 0);

INSERT INTO orders (order_number, patient_id, created_by_user_id, status, created_at) VALUES
('ORD-2026-0001', 1, 2, 'COMPLETED', '2026-03-02 08:30:00'),
('ORD-2026-0002', 2, 2, 'IN_PROGRESS', '2026-03-02 10:15:00');

INSERT INTO order_items (order_id, lab_test_id, price_at_order) VALUES
(1, 1, 8.50),
(1, 3, 7.00),
(2, 2, 8.50),
(2, 4, 9.00);

INSERT INTO lab_results (order_item_id, measured_value, is_abnormal, technician_notes, entered_by_user_id, entered_at) VALUES
(1, '148.0', FALSE, 'В референтни граници', 2, '2026-03-02 12:00:00'),
(2, '6.8', TRUE, 'Леко повишена стойност на гладно', 2, '2026-03-02 12:05:00');
