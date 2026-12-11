# Reeminder Salad - Aplikasi Java Swing + JDBC (Laporan II, Tahap 6)

6 tabel di laporan = 6 modul (masing-masing: Model, DAO, Controller, View):

| Tabel | Model | DAO | Controller | View |
|---|---|---|---|---|
| PELANGGAN | Pelanggan | PelangganDAO | PelangganController | PelangganView |
| STAFF | Staff | StaffDAO | StaffController | StaffView |
| MENU | Menu | MenuDAO | MenuController | MenuView |
| PESANAN | Pesanan | PesananDAO | PesananController | PesananView |
| DETAIL_PESANAN | DetailPesanan | DetailPesananDAO | DetailPesananController | DetailPesananView |
| PEMBAYARAN | Pembayaran | PembayaranDAO | PembayaranController | PembayaranView |

Pendukung: `config/DBConnection`, `interfaces/CrudRepository` + `Searchable`, `util/ValidationUtil` + `FormatUtil`,
`view/Dashboard` (main), `view/CrudView` (kerangka form CRUD), `view/UI` (tema Fresh Green: hijau hutan, krem, aksen lime), `view/LaporanView` (query analitis).


1. Jalankan `sql/reeminder_salad.sql` di MySQL Workbench (lewati jika database sudah ada).
2. NetBeans: New Project > Java with Ant > Java Application (tanpa Main Class), salin folder `src/`.
3. Libraries > Add JAR/Folder > `mysql-connector-j-9.7.0.jar`.
4. Ganti password di `src/config/DBConnection.java`.
5. Run `view/Dashboard.java` (atau `view/LoginView.java`). Aplikasi selalu diawali halaman **Login**.


- Username = **nama atau ID staff** yang ada di tabel STAFF (mis. `Angel`, `S02`). Password = **satu password bersama** untuk semua staff: `reeminder123`.
- Staff baru yang ditambahkan lewat menu Staff otomatis bisa login dengan password yang sama.
- Password bersama disimpan sebagai hash SHA-256 di tabel `PENGATURAN`. Database lama: jalankan `sql/pengguna.sql`.
- Ganti password: `UPDATE PENGATURAN SET Nilai = SHA2('password_baru',256) WHERE Kunci='password_staff';`


- PK/FK/UNIQUE/CHECK di database tetap menjadi penjaga utama; aplikasi menampilkan pesannya dengan ramah.
- Pesanan, Detail Pesanan, dan Pembayaran memakai ComboBox untuk memilih foreign key.
- Detail Pesanan: PK gabungan (IDPesanan, KodeMenu), Kuantitas > 0, HargaSatuan >= 0.
- Pembayaran: IDPesanan UNIQUE, NominalDiskon default 0, tombol "Hitung Total" = SUM(Kuantitas x HargaSatuan) - diskon. Diskon bisa diisi dalam persen (27.000 x 10% = 2.700, total 24.300) atau langsung nominal Rp.
- Jangan commit password asli ke GitHub.
