-- =============================================
-- 1. Tabela Użytkowników (User)
-- Hasło dla wszystkich: "password"
-- =============================================
INSERT IGNORE INTO users (id, email, password, first_name, last_name, phone_number) VALUES
(1, 'wlasciciel@m2foru.com', '$2a$10$p0lXdQsB.cLh2lLCRtCmr.d2ioQGVufFzbUSy9OPhPzcJ13PZB5i.', 'Jan', 'Kowalski', '500100100'),
(2, 'najemca@m2foru.com', '$2a$10$p0lXdQsB.cLh2lLCRtCmr.d2ioQGVufFzbUSy9OPhPzcJ13PZB5i.', 'Anna', 'Nowak', '600200200'),
(3, 'marek.inwestor@m2foru.com', '$2a$10$p0lXdQsB.cLh2lLCRtCmr.d2ioQGVufFzbUSy9OPhPzcJ13PZB5i.', 'Marek', 'Zieliński', '700300400'),
(4, 'piotr.szukajacy@m2foru.com', '$2a$10$p0lXdQsB.cLh2lLCRtCmr.d2ioQGVufFzbUSy9OPhPzcJ13PZB5i.', 'Piotr', 'Wiśniewski', '800400500'),
(5, 'kasia.studentka@m2foru.com', '$2a$10$p0lXdQsB.cLh2lLCRtCmr.d2ioQGVufFzbUSy9OPhPzcJ13PZB5i.', 'Katarzyna', 'Wójcik', '501501501'),
(6, 'tomasz.developer@m2foru.com', '$2a$10$p0lXdQsB.cLh2lLCRtCmr.d2ioQGVufFzbUSy9OPhPzcJ13PZB5i.', 'Tomasz', 'Kamiński', '602602602'),
(7, 'eliza.projektant@m2foru.com', '$2a$10$p0lXdQsB.cLh2lLCRtCmr.d2ioQGVufFzbUSy9OPhPzcJ13PZB5i.', 'Eliza', 'Lewandowska', '703703703'),
(8, 'michal.rodzina@m2foru.com', '$2a$10$p0lXdQsB.cLh2lLCRtCmr.d2ioQGVufFzbUSy9OPhPzcJ13PZB5i.', 'Michał', 'Dąbrowski', '804804804'),
(9, 'julia.artystka@m2foru.com', '$2a$10$p0lXdQsB.cLh2lLCRtCmr.d2ioQGVufFzbUSy9OPhPzcJ13PZB5i.', 'Julia', 'Szymańska', '905905905'),
(10, 'adam.manager@m2foru.com', '$2a$10$p0lXdQsB.cLh2lLCRtCmr.d2ioQGVufFzbUSy9OPhPzcJ13PZB5i.', 'Adam', 'Woźniak', '506506506');

-- =============================================
-- 2. Tabela Adresów (Address)
-- =============================================
INSERT IGNORE INTO addresses (id, city, street, house_number, zip_code) VALUES
(1, 'Warszawa', 'Marszałkowska', '15A/4', '00-001'),
(2, 'Kraków', 'Floriańska', '5', '31-019'),
(3, 'Gdańsk', 'Długa', '12', '80-827'),
(4, 'Wrocław', 'Rynek', '7', '50-106'),
(5, 'Poznań', 'Półwiejska', '22', '61-888'),
(6, 'Sopot', 'Bohaterów Monte Cassino', '10', '81-704'),
(7, 'Łódź', 'Piotrkowska', '102', '90-004'),
(8, 'Zakopane', 'Krupówki', '1', '34-500'),
(9, 'Katowice', 'Mariacka', '3', '40-014'),
(10, 'Lublin', 'Krakowskie Przedmieście', '20', '20-002'),
(11, 'Gdynia', 'Świętojańska', '45', '81-300');

-- =============================================
-- 3. Tabela Grup Nieruchomości (PropertyGroup)
-- =============================================
INSERT IGNORE INTO property_groups (id, name, description) VALUES
(1, 'Mieszkania', 'Lokale mieszkalne w blokach i kamienicach'),
(2, 'Domy', 'Domy wolnostojące, szeregowe i bliźniaki'),
(3, 'Lokale użytkowe', 'Biura, magazyny i lokale handlowe'),
(4, 'Garaże', 'Miejsca postojowe i garaże zamknięte'),
(5, 'Magazyny', 'Hale i powierzchnie składowe');

-- =============================================
-- 4. Tabela Nieruchomości (Property)
-- Łącznie 11 nieruchomości
-- =============================================
INSERT IGNORE INTO properties (id, title, description, price, area, room_count, is_promoted, is_active, address_id, property_group_id, owner_id, tenant_id) VALUES
(1, 'Mieszkanie Centrum', 'Przytulne mieszkanie w centrum Warszawy.', 3500.00, 45.5, 2, TRUE, TRUE, 1, 1, 1, NULL),
(2, 'Apartament Kraków', 'Przestronny apartament na Starym Mieście.', 4200.00, 60.0, 3, FALSE, TRUE, 2, 1, 1, 2),
(3, 'Biuro przy Motławie', 'Nowoczesne biuro w sercu Gdańska.', 5000.00, 80.0, 4, TRUE, TRUE, 3, 3, 3, NULL),
(4, 'Dom szeregowy Krzyki', 'Dom do lekkiego odświeżenia.', 6500.00, 120.0, 5, FALSE, FALSE, 4, 2, 1, NULL),
(5, 'Studencka Kawalerka', 'Blisko uczelni, niskie opłaty.', 1800.00, 25.0, 1, FALSE, TRUE, 5, 1, 3, 5),
(6, 'Apartament Sopot', 'Luksusowy apartament blisko molo.', 8000.00, 75.0, 3, TRUE, TRUE, 6, 1, 6, NULL),
(7, 'Loft w Łodzi', 'Postindustrialne wnętrze, wysokie sufity.', 2900.00, 55.0, 2, FALSE, TRUE, 7, 1, 3, 9),
(8, 'Willa Góralska', 'Dom z widokiem na Giewont.', 12000.00, 200.0, 6, TRUE, TRUE, 8, 2, 6, 8),
(9, 'Lokal Gastronomiczny', 'Lokal przystosowany pod pizzerię.', 4500.00, 90.0, 3, FALSE, TRUE, 9, 3, 1, NULL),
(10, 'Garaż Centrum Lublin', 'Bezpieczny garaż podziemny.', 300.00, 15.0, 1, FALSE, TRUE, 10, 4, 1, 7),
(11, 'Mieszkanie Gdynia', 'Widok na morze, wysoki standard.', 3200.00, 48.0, 2, TRUE, TRUE, 11, 1, 3, NULL);

-- =============================================
-- 5. Tabela Zdjęć (Image)
-- =============================================
INSERT IGNORE INTO images (id, url, is_main, property_id) VALUES
(1, 'https://img.com/waw1_main.jpg', TRUE, 1),
(2, 'https://img.com/waw1_kitchen.jpg', FALSE, 1),
(3, 'https://img.com/krk1_main.jpg', TRUE, 2),
(4, 'https://img.com/gdansk_office.jpg', TRUE, 3),
(5, 'https://img.com/wroclaw_house.jpg', TRUE, 4),
(6, 'https://img.com/poznan_kawalerka.jpg', TRUE, 5),
(7, 'https://img.com/sopot_livingroom.jpg', TRUE, 6),
(8, 'https://img.com/sopot_balcony.jpg', FALSE, 6),
(9, 'https://img.com/lodz_loft.jpg', TRUE, 7),
(10, 'https://img.com/lodz_loft_bath.jpg', FALSE, 7),
(11, 'https://img.com/zakopane_exterior.jpg', TRUE, 8),
(12, 'https://img.com/katowice_knajpa.jpg', TRUE, 9),
(13, 'https://img.com/gdynia_view.jpg', TRUE, 11);

-- =============================================
-- 6. Tabela Ulubionych (User Favorite Properties)
-- =============================================
INSERT IGNORE INTO user_favorite_properties (user_id, property_id) VALUES
(4, 1), (4, 5), (2, 4),
(5, 7),
(7, 6),
(8, 8),
(9, 3),
(4, 11),
(1, 6);

-- =============================================
-- 7. Tabela Opinii (Review)
-- =============================================
INSERT IGNORE INTO reviews (id, rating, comment, created_at, property_id, user_id) VALUES
(1, 5.0, 'Wspaniałe mieszkanie, świetny kontakt!', '2023-10-15 10:00:00', 2, 2),
(2, 4.0, 'Lokalizacja super, ale głośno.', '2023-09-01 12:30:00', 1, 4),
(3, 5.0, 'Idealne dla studenta, polecam!', '2023-11-05 18:00:00', 5, 5),
(4, 2.0, 'Zimno w zimie, nieszczelne okna.', '2023-01-20 09:00:00', 7, 9),
(5, 4.5, 'Piękny dom, ale dojazd zimą trudny.', '2023-12-28 11:00:00', 8, 8),
(6, 5.0, 'Garaż suchy i bezpieczny.', '2023-06-01 10:00:00', 10, 7);

-- =============================================
-- 8. Tabela Płatności (Payment)
-- =============================================
INSERT IGNORE INTO payments (id, amount, date, type, is_paid, property_id) VALUES
(1, 4200.00, '2023-11-01', 'RENT', TRUE, 2),
(2, 4200.00, '2023-12-01', 'RENT', TRUE, 2),
(3, 200.00, '2023-12-05', 'WATER', FALSE, 2),
(4, 3500.00, '2023-12-01', 'DEPOSIT', TRUE, 1),
(5, 1800.00, '2023-12-10', 'RENT', TRUE, 5),
(6, 2900.00, '2023-12-10', 'RENT', TRUE, 7),
(7, 2900.00, '2024-01-10', 'RENT', FALSE, 7),
(8, 12000.00, '2023-12-01', 'DEPOSIT', TRUE, 8),
(9, 300.00, '2023-12-05', 'RENT', TRUE, 10),
(10, 500.00, '2023-12-15', 'REPAIR', FALSE, 8); 

-- =============================================
-- 9. Tabela Zgłoszeń/Alertów (Alert)
-- =============================================
INSERT IGNORE INTO alerts (id, title, description, status, created_at, property_id) VALUES
(1, 'Cieknący kran', 'Kran w łazience przecieka.', 'NEW', '2023-12-10 09:15:00', 2),
(2, 'Przegląd pieca', 'Coroczny przegląd.', 'IN_PROGRESS', '2023-11-20 14:00:00', 4),
(3, 'Brak prądu', 'Wybija korki przy włączaniu pralki.', 'NEW', '2024-01-05 20:00:00', 5),
(4, 'Zasypany podjazd', 'Prośba o odśnieżenie.', 'RESOLVED', '2023-12-03 07:00:00', 8),
(5, 'Domofon nie działa', 'Nie słychać gości.', 'IN_PROGRESS', '2024-01-10 12:00:00', 7),
(6, 'Wilgoć na ścianie', 'Pojawiła się plama w rogu.', 'NEW', '2024-01-15 10:00:00', 11);

-- =============================================
-- 10. Tabela Wydarzeń w Kalendarzu (CalendarEvent)
-- =============================================
INSERT IGNORE INTO calendar_events (id, title, description, event_date, property_id) VALUES
(1, 'Prezentacja mieszkania', 'Klient z OLX', '2023-12-20 17:00:00', 1),
(2, 'Wymiana liczników', 'Wizyta technika', '2023-12-22 10:00:00', 2),
(3, 'Odbiór kluczy', 'Nowy najemca wprowadza się', '2024-02-01 10:00:00', 6),
(4, 'Spotkanie wspólnoty', 'Zebranie roczne', '2024-03-15 18:00:00', 7),
(5, 'Inspekcja dachu', 'Sprawdzenie po wichurze', '2024-01-20 09:00:00', 8),
(6, 'Dzień otwarty', 'Dla potencjalnych kupców', '2024-02-10 12:00:00', 11);

-- =============================================
-- 11. Tabela Dokumentów (Document)
-- =============================================
INSERT IGNORE INTO documents (id, original_filename, storage_file_name, url, upload_date, property_id) VALUES
(1, 'umowa_najmu_krakow.pdf', 'file_001.pdf', '/files/file_001.pdf', '2023-01-01 10:00:00', 2),
(2, 'akt_notarialny.pdf', 'file_002.pdf', '/files/file_002.pdf', '2022-05-15 12:00:00', 1),
(3, 'regulamin_osiedla.pdf', 'file_003.pdf', '/files/file_003.pdf', '2023-09-01 09:00:00', 6),
(4, 'protokol_zdawczy_lodz.pdf', 'file_004.pdf', '/files/file_004.pdf', '2023-10-01 16:00:00', 7),
(5, 'ubezpieczenie_domu.pdf', 'file_005.pdf', '/files/file_005.pdf', '2023-01-01 00:00:00', 8),
(6, 'faktura_remont.pdf', 'file_006.pdf', '/files/file_006.pdf', '2023-11-20 14:30:00', 4);

-- =============================================
-- 12. Tabela Historii Zdarzeń (PropertyEvent)
-- =============================================
INSERT IGNORE INTO property_events (id, type, description, start_date, end_date, property_id, user_id) VALUES
(1, 'RENOVATION', 'Remont kuchni', '2023-06-01 08:00:00', '2023-08-30 18:00:00', 1, 1),
(2, 'LEASE', 'Umowa najmu 12mc', '2023-09-01 00:00:00', '2024-08-31 23:59:59', 2, 2),
(3, 'LEASE', 'Umowa studencka', '2023-10-01 00:00:00', '2024-06-30 23:59:59', 5, 5),
(4, 'FAILURE', 'Pęknięta rura w pionie', '2023-11-15 03:00:00', '2023-11-16 12:00:00', 7, NULL),
(5, 'LEASE', 'Wynajem sezonowy', '2023-12-01 00:00:00', '2024-02-28 23:59:59', 8, 8),
(6, 'CLEANING', 'Generalne sprzątanie po najemcy', '2023-12-01 08:00:00', '2023-12-02 20:00:00', 11, 3);

-- =============================================
-- 13. Tabela Zaproszeń/Aplikacji (Invitation)
-- =============================================
INSERT IGNORE INTO invitations (id, status, created_at, property_id, sender_id, receiver_id) VALUES
(1, 'PENDING', '2023-12-12 11:00:00', 1, 4, 1),
(2, 'ACCEPTED', '2023-08-20 15:30:00', 2, 2, 1),
(3, 'REJECTED', '2023-11-01 10:00:00', 5, 4, 3),
(4, 'PENDING', '2024-01-14 09:00:00', 6, 7, 6),
(5, 'ACCEPTED', '2023-09-25 14:00:00', 7, 9, 3),
(6, 'PENDING', '2024-01-18 19:30:00', 11, 4, 3);
