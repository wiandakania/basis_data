-- Database Reeminder Healthy Bar (sesuai Laporan II)
CREATE DATABASE IF NOT EXISTS reeminder_salad;
USE reeminder_salad;

CREATE TABLE PELANGGAN (
    IDPelanggan VARCHAR(10) PRIMARY KEY,
    NamaPelanggan VARCHAR(100) NOT NULL,
    StatusMember VARCHAR(20) NOT NULL
);

CREATE TABLE STAFF (
    IDStaff VARCHAR(10) PRIMARY KEY,
    NamaStaff VARCHAR(100) NOT NULL
);

CREATE TABLE MENU (
    KodeMenu VARCHAR(10) PRIMARY KEY,
    NamaMenu VARCHAR(100) NOT NULL
);

CREATE TABLE PESANAN (
    IDPesanan VARCHAR(10) PRIMARY KEY,
    Tanggal DATE NOT NULL,
    IDPelanggan VARCHAR(10) NOT NULL,
    IDStaff VARCHAR(10) NOT NULL,
    CONSTRAINT fk_pesanan_pelanggan
        FOREIGN KEY (IDPelanggan) REFERENCES PELANGGAN(IDPelanggan),
    CONSTRAINT fk_pesanan_staff
        FOREIGN KEY (IDStaff) REFERENCES STAFF(IDStaff)
);

CREATE TABLE DETAIL_PESANAN (
    IDPesanan VARCHAR(10) NOT NULL,
    KodeMenu VARCHAR(10) NOT NULL,
    Kuantitas INT NOT NULL,
    HargaSatuan DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (IDPesanan, KodeMenu),
    CONSTRAINT fk_detail_pesanan
        FOREIGN KEY (IDPesanan) REFERENCES PESANAN(IDPesanan),
    CONSTRAINT fk_detail_menu
        FOREIGN KEY (KodeMenu) REFERENCES MENU(KodeMenu),
    CONSTRAINT ck_kuantitas CHECK (Kuantitas > 0),
    CONSTRAINT ck_harga CHECK (HargaSatuan >= 0)
);

CREATE TABLE PEMBAYARAN (
    IDPembayaran VARCHAR(10) PRIMARY KEY,
    IDPesanan VARCHAR(10) NOT NULL UNIQUE,
    JenisPembayaran VARCHAR(20) NOT NULL,
    JenisDiskon VARCHAR(50) NOT NULL,
    NominalDiskon DECIMAL(12,2) NOT NULL DEFAULT 0,
    TotalPembayaran DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_pembayaran_pesanan
        FOREIGN KEY (IDPesanan) REFERENCES PESANAN(IDPesanan),
    CONSTRAINT ck_nominal_diskon CHECK (NominalDiskon >= 0),
    CONSTRAINT ck_total_bayar CHECK (TotalPembayaran >= 0)
);

INSERT INTO PELANGGAN (IDPelanggan, NamaPelanggan, StatusMember) VALUES
('C1238', 'Agus', 'Ada'),
('C1517', 'Dewi', 'Ada'),
('C1177', 'Wahyu', 'Ada'),
('C0439', 'Sekar', 'Ada');

INSERT INTO STAFF (IDStaff, NamaStaff) VALUES
('S01', 'Angel'),
('S02', 'Cahaya');

INSERT INTO MENU (KodeMenu, NamaMenu) VALUES
('SB1', 'Salad Box Small'),
('SB2', 'Salad Box Large'),
('FS2', 'Fruit Salad 300ml'),
('SW1', 'Wheat Chicken Sandwich'),
('SW2', 'Cheese Wheat Chicken Sandwich'),
('SP1', 'Grilled Chicken Salad Wrap'),
('SB3', 'Salad Box Medium');   -- belum pernah dipesan (aman dipakai untuk uji DELETE)

INSERT INTO PESANAN (IDPesanan, Tanggal, IDPelanggan, IDStaff) VALUES
('101', '2026-10-26', 'C1238', 'S01'),
('102', '2026-10-26', 'C1517', 'S02'),
('103', '2026-10-27', 'C1177', 'S02'),
('104', '2026-10-27', 'C0439', 'S01');

INSERT INTO DETAIL_PESANAN (IDPesanan, KodeMenu, Kuantitas, HargaSatuan) VALUES
('101', 'SB1', 1, 24000),
('101', 'SW2', 1, 32500),
('102', 'FS2', 1, 27000),
('103', 'SW1', 2, 30000),
('103', 'SP1', 1, 30000),
('103', 'SW2', 1, 32500),
('104', 'SB2', 1, 33000);

INSERT INTO PEMBAYARAN (IDPembayaran, IDPesanan, JenisPembayaran, JenisDiskon, NominalDiskon, TotalPembayaran) VALUES
('PB01', '101', 'Transfer', 'Tidak Ada', 0, 56500),
('PB02', '102', 'Tunai',    'Tidak Ada', 0, 27000),
('PB03', '103', 'Transfer', 'Tidak Ada', 0, 122500),
('PB04', '104', 'Tunai',    'Tidak Ada', 0, 33000);

-- Pengaturan aplikasi: satu password bersama untuk semua staff (disimpan sebagai hash SHA-256).
-- Login: username = nama atau ID staff di tabel STAFF. Staff baru otomatis bisa login.
CREATE TABLE PENGATURAN (
    Kunci VARCHAR(30) PRIMARY KEY,
    Nilai VARCHAR(100) NOT NULL
);

INSERT INTO PENGATURAN (Kunci, Nilai) VALUES
('password_staff', SHA2('reeminder123', 256));
