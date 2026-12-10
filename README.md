# BOOGOR — Sports Venue Booking System

**Tugas Besar Pemrograman Berorientasi Objek (PBO)**

## Identitas Kelompok

| Keterangan | Detail |
|---|---|
| Program Studi | D3 Teknik Informatika |
| Kelas | D3 TI 2C |
| Institusi | Politeknik Negeri Indramayu |

### Anggota Kelompok

1. Rheihanne Alena
2. Kamila Putri Herlambang
3. All Hartawan

---

## Deskripsi Proyek

**BOOGOR** merupakan aplikasi pemesanan lapangan olahraga berbasis desktop yang dikembangkan menggunakan konsep *Object-Oriented Programming* (OOP) dengan pendekatan **3-Tier Architecture Pattern**.

Aplikasi ini dirancang untuk membantu proses pengelolaan data lapangan, pemesanan jadwal, dan transaksi secara terstruktur melalui pemisahan Client-Tier, Application-Tier, dan Data-Tier.

Selain itu, BOOGOR dilengkapi dengan **Realtime WebSocket Server** untuk mendukung komunikasi dan pembaruan informasi secara real-time antara server dan client.

## Arsitektur Sistem

BOOGOR menerapkan 3-Tier Architecture Pattern yang terdiri dari tiga lapisan utama serta satu komponen pendukung komunikasi real-time.

### 1. Client-Tier (Java Swing)

**Repository:** [client-tier-swing](https://github.com/kamilaap/client-tier-swing)

Berfungsi sebagai antarmuka aplikasi yang digunakan oleh admin untuk berinteraksi dengan sistem.

**Presentation Layer (MVC Pattern):**
- `model`
- `view`
- `controller`
- `worker` (background thread)
- `api`

### 2. Application-Tier (PHP Native)

**Repository:** [application-tier-php](https://github.com/kamilaap/application-tier-php)

Berfungsi sebagai penghubung antara Client-Tier dan Data-Tier. Lapisan ini menangani proses bisnis, validasi data, dan pengolahan permintaan melalui REST API.

**Business Logic Layer (Service Layer Pattern):**
- `services`
- `core/App`
- `core/Controller`
- `controllers`

**Data Access Layer (DAO Pattern):**
- `core/Model`
- `models`
- `config`

### 3. Data-Tier (DBMS MySQL)

**Repository:** [data-tier-mysql](https://github.com/kamilaap/data-tier-mysql)

Berfungsi sebagai lapisan penyimpanan dan pengelolaan seluruh data aplikasi.

**Data Source Layer:**
- Database Engine
- Database Schema
- Tables
- Relationships

### 4. Realtime WebSocket Server (Node.js)

**Repository:** [realtime-websocket-server](realtime-websocket-server)

Realtime WebSocket Server merupakan komponen pendukung yang menangani komunikasi dua arah secara real-time antara server dan client. Komponen ini dikembangkan menggunakan Node.js dengan protokol WebSocket.

Berbeda dengan REST API yang menggunakan pola *request-response*, WebSocket memungkinkan koneksi tetap terbuka sehingga server dapat mengirimkan informasi terbaru kepada client tanpa harus menunggu permintaan baru.

**Komponen utama:**
- WebSocket Server
- WebSocket Connection
- Event Handling
- Realtime Notification
- Client Communication

**Penerapan pada BOOGOR:**
- Notifikasi ketika terdapat pemesanan lapangan baru.
- Pembaruan status pembayaran setelah diverifikasi admin.
- Pembaruan status maintenance lapangan.
- Informasi perubahan status pemesanan.

WebSocket Server terintegrasi dengan Application-Tier dan Client-Tier untuk mendukung penyampaian informasi secara langsung. Komponen ini bukan merupakan tier keempat, melainkan server pendukung dalam arsitektur sistem BOOGOR.

---

## Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Java Swing | Membangun antarmuka aplikasi desktop |
| PHP Native | Mengelola proses bisnis dan REST API |
| Node.js | Menjalankan WebSocket Server |
| MySQL | Menyimpan dan mengelola database |
| JDBC | Menghubungkan aplikasi Java dengan layanan data melalui koneksi yang digunakan |
| REST API | Komunikasi data antara Client-Tier dan Application-Tier |
| WebSocket | Komunikasi dan pembaruan informasi secara real-time |

## Design Pattern

1. **MVC (Model-View-Controller)** — Memisahkan pengelolaan data, tampilan, dan kontrol pada Client-Tier.
2. **Service Layer Pattern** — Memisahkan logika bisnis dari komponen lainnya.
3. **DAO (Data Access Object) Pattern** — Mengelola proses akses dan manipulasi database.
4. **3-Tier Architecture Pattern** — Memisahkan sistem menjadi Client-Tier, Application-Tier, dan Data-Tier.

## Fitur Utama

- Pengelolaan data lapangan olahraga.
- Pengelolaan jadwal dan ketersediaan lapangan.
- Pemesanan lapangan olahraga.
- Pengelolaan transaksi pemesanan.
- Pengelolaan data pengguna.
- Komunikasi dan pembaruan data secara real-time menggunakan WebSocket.

## Referensi

Pengembangan arsitektur sistem mengacu pada repository berikut:

1. **Client-Tier:** https://github.com/fachrulpbm/client-tier-swing
2. **Application-Tier:** https://github.com/fachrulpbm/application-tier-php
3. **Data-Tier:** https://github.com/fachrulpbm/data-tier-mysql

---

**Mata Kuliah:** Pemrograman Berorientasi Objek (PBO)  
**Program Studi:** D3 Teknik Informatika  
**Politeknik Negeri Indramayu**
