-- Untuk database yang sudah ada (jalankan sekali). Mengganti tabel PENGGUNA lama.
USE reeminder_salad;
DROP TABLE IF EXISTS PENGGUNA;
DROP TABLE IF EXISTS PENGATURAN;

-- Pengaturan aplikasi: satu password bersama untuk semua staff (disimpan sebagai hash SHA-256).
-- Login: username = nama atau ID staff di tabel STAFF. Staff baru otomatis bisa login.
CREATE TABLE PENGATURAN (
    Kunci VARCHAR(30) PRIMARY KEY,
    Nilai VARCHAR(100) NOT NULL
);

INSERT INTO PENGATURAN (Kunci, Nilai) VALUES
('password_staff', SHA2('reeminder123', 256));

-- Ganti password bersama kapan saja:
-- UPDATE PENGATURAN SET Nilai = SHA2('password_baru', 256) WHERE Kunci = 'password_staff';
