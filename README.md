# Benedict's Footwear GUI

Aplikasi desktop toko alas kaki menggunakan JavaFX dan PostgreSQL.

## Setup Database
1. Buat database dengan menjalankan `database/01_create_database.sql` di PostgreSQL.
2. Jalankan `database/02_schema.sql` dan `database/03_seed.sql` pada database `benedicts_footwear`.
3. Sesuaikan konfigurasi database di `src/main/java/com/benedicts/footwear/util/DatabaseConnection.java`.

## Cara Menjalankan
```bash
mvn clean javafx:run
```

## Akun Awal
- Seller: `admin` / `admin123`
- Buyer: `ben` / `ben123`
- Buyer: `Rott` / `Jarotganteng`
