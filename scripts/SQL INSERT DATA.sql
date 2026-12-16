

-- 1. Zipcode (3 rækker)
INSERT INTO Zipcode (zipcode, city) VALUES
('9000', 'Aalborg'),
('9200', 'Aalborg SV'),
('9400', 'Nørresundby');

-- 2. Person (6 rækker: 3 patienter + 3 medarbejdere)
INSERT INTO Person (first_name, last_name, phone, email) VALUES
('Mette', 'Hansen', '20112233', 'mette@example.com'),       -- ID 1 (Patient 1)
('Søren', 'Jensen', '40556677', 'soeren@example.com'),      -- ID 2 (Patient 2)
('Lene', 'Nielsen', '60889900', NULL),                     -- ID 3 (Patient 3)
('Pia', 'Sørensen', '98123456', 'pia@skonne-fodder.dk'),     -- ID 4 (Behandler 1)
('Hanne', 'Kristensen', '98654321', 'hanne@skonne-fodder.dk'), -- ID 5 (Receptionist)
('Thomas', 'Møller', '98112233', 'thomas@skonne-fodder.dk'); -- ID 6 (Behandler 2)

-- 3. Patient (3 rækker: matcher person_id 1, 2, 3)
INSERT INTO Patient (patient_id, cpr, address, zipcode) VALUES
(1, '1204851234', 'Boulevarden 12', '9000'),
(2, '0509924321', 'Hobrovej 140', '9200'),
(3, '2211789988', 'Vestergade 5', '9400');

-- 4. Employee (3 rækker: matcher person_id 4, 5, 6)
INSERT INTO Employee (employee_id, type) VALUES
(4, 'Behandler'),
(5, 'Receptionist'),
(6, 'Behandler');

-- 5. Treatment (3 rækker)
INSERT INTO Treatment (name, duration_min, price) VALUES
('Almindelig Fodbehandling', 45, 450.00),
('Luksus Fodbehandling', 60, 600.00),
('Bøjlebehandling (nedgroet negl)', 30, 300.00);

-- 6. Product (3 rækker med salgs- og indkøbspriser)
INSERT INTO Product (name, price, purchase_price, qty) VALUES
('Fodcreme Plejende 200ml', 129.00, 65.00, 20),
('Negleolie 15ml', 89.00, 40.00, 12),
('Aflastningsindlæg Silikone', 199.00, 95.00, 5);

-- 7. Reservation (3 rækker)
INSERT INTO Reservation (date, start_time, status, patient_id, employee_id, treatment_id) VALUES
('2026-12-15', '09:00:00', 'COMPLETED', 1, 4, 1), 	  -- ID 1: Patient 1 hos Behandler Pia
('2026-12-20', '11:00:00', 'CANCELLED', 2, 4, 2),     -- ID 2: Patient 2 hos Behandler Pia
('2026-12-20', '14:00:00', 'CONFIRMED', 3, 6, 3),     -- ID 3: Patient 3 hos Behandler Thomas
('2026-12-20', '09:00:00', 'CONFIRMED', 1, 4, 1); 	  -- ID 1: Patient 1 hos Behandler Pia

-- 8. SMS_Message (3 rækker: 1:1 relation til hver reservation)
INSERT INTO SMS_Message (message_text, sent_at, status, reservation_id, employee_id) VALUES
('Husk din aftale hos Skønne Fødder d. 25/11 kl. 09:00.', '2026-11-24 09:00:00', 'Sendt', 1, 5),
('Husk din aftale hos Skønne Fødder d. 26/11 kl. 11:00.', '2026-11-25 09:00:00', 'Sendt', 2, 5),
('Husk din aftale hos Skønne Fødder d. 27/11 kl. 14:00.', NULL, 'Afventer', 3, 5);

-- 9. Waitlist (3 rækker)
INSERT INTO Waitlist (patient_id, treatment_id, employee_id) VALUES 
(3, 3, 4),    -- Patient 3 ønsker Bøjlebehandling hos Pia
(1, 2, 4), -- Patient 1 ønsker Luksusbehandling hos valgfri behandler
(2, 1, 6); -- Patient 2 ønsker valgfri behandling hos Thomas

-- 10. JournalEntry (3 rækker knyttet til reservationer)
INSERT INTO JournalEntry (notes, reservation_id) VALUES
('Klient klager over hård hud på højre hæl. Beskåret og smurt med plejende creme.', 1),
('Forbereder bøjlebehandling. Patient har ømhed omkring venstre storetå.', 3),
('Opfølgende kontrol: Hud og negle fremstår pæne. Anbefalet plejende fodcreme.', 1);

-- 11. Invoice (3 rækker)
INSERT INTO Invoice (invoice_date, payment_status, patient_id) VALUES
('2026-11-25', 'Betalt', 1),     -- ID 1 (Patient 1)
('2026-11-26', 'Udestående', 2), -- ID 2 (Patient 2)
('2026-11-27', 'Betalt', 3);     -- ID 3 (Patient 3)

-- 12. InvoiceLine (4 rækker for behandlinger og produkter)
INSERT INTO InvoiceLine (qty, unit_price, invoice_id, treatment_id, product_id) VALUES
(1, 450.00, 1, 1, NULL), -- Invoice 1: 1x Almindelig Fodbehandling
(1, 129.00, 1, NULL, 1), -- Invoice 1: 1x Fodcreme
(1, 600.00, 2, 2, NULL), -- Invoice 2: 1x Luksus Fodbehandling
(2, 89.00, 3, NULL, 2);  -- Invoice 3: 2x Negleolie









