<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:E65100,100:FF9800&height=210&section=header&text=GOGO%20Family&fontSize=62&fontColor=ffffff&animation=fadeIn&fontAlignY=38&desc=POS%20Kasir%20%26%20Dapur%20Paralel%20%7C%20Java%20Swing%20%2B%20Multithreading%20%2B%20MySQL&descAlignY=62&descSize=17" alt="GOGO Family Header"/>
<img src="assets/header.svg" alt="GOGO Family Header" width="100%"/>

<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=21&pause=1000&color=E65100&center=true&vCenter=true&width=680&lines=Aplikasi+Kasir+%26+Dapur+berbasis+Java+Swing;2+Koki+Paralel+dengan+ExecutorService+%F0%9F%94%A5;Jam+Real-Time%2C+Sync+Omzet+%26+Koneksi+MySQL+%2B+Mode+Offline+%F0%9F%9B%A1%EF%B8%8F" alt="Typing SVG"/>

<br/>

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-E65100?style=for-the-badge)
![Concurrency](https://img.shields.io/badge/Thread-ExecutorService-2E7D32?style=for-the-badge)
![MySQL](https://img.shields.io/badge/Database-MySQL%20JDBC-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Status](https://img.shields.io/badge/Status-Selesai-success?style=for-the-badge)

</div>

---

## 👤 Identitas Mahasiswa

| 📌 Keterangan | 📝 Data |
|:--------------|:--------|
| **Nama** | *Iqbal Mauluddin* |
| **NIM** | *F1D02510011* |
| **Kelas** | *B* |
| **Mata Kuliah** | *Pemrograman Berorientasi Objek* |
| **Dosen Pengampu** | *Ibu Royana Afwani* |

---

## 📖 Tentang Program

**GOGO Family — Kasir & Dapur** adalah aplikasi desktop *Point of Sale (POS)* dan simulasi antrean dapur berbasis **Java Swing**, **Java Concurrency (`ExecutorService`)**, dan **JDBC MySQL**.

Aplikasi ini memungkinkan kasir menginput pesanan pelanggan secara cepat sementara **2 koki (worker thread)** memasak pesanan secara paralel di *background* tanpa membekukan tampilan GUI (*Event Dispatch Thread*), lengkap dengan jam *real-time*, perhitungan omzet yang *thread-safe*, serta dukungan **Mode Offline** otomatis jika server MySQL tidak aktif.

---

## 🍗 Daftar Menu GOGO Family

| No | Menu | Harga |
|:--:|:-----|------:|
| 1 | Ayam Goreng Dada | `Rp18.000` |
| 2 | Ayam Goreng Paha | `Rp16.000` |
| 3 | Ayam Geprek Sambal | `Rp20.000` |
| 4 | Ayam Crispy Pedas | `Rp19.000` |
| 5 | Paket GOGO Family | `Rp75.000` |

---

## ✨ Fitur Utama

- 🧑‍🍳 **2 Koki Paralel (`FixedThreadPool(2)`):** Memasak hingga 2 pesanan bersamaan dengan progress bar bertahap (`25%` → `100%`) tanpa membuat GUI *freeze*.
- 🕒 **Jam Digital Real-Time (`ScheduledExecutorService`):** Memperbarui waktu setiap 1 detik di header aplikasi melalui `SwingUtilities.invokeLater`.
- 🔒 **Omzet Thread-Safe (`synchronized`):** Menghindari *race condition* saat dua koki menyelesaikan pesanan dan menambah `totalOmzet` secara bersamaan.
- 🗄️ **Integrasi MySQL + Mode Offline Otomatis:** Memuat, menyimpan, memperbarui status (`Diproses` → `Selesai`), dan menghapus pesanan di `db_gogo_family`. Jika MySQL mati, aplikasi tetap berjalan lancar dalam *Mode Offline*.
- ⌨️ **Input Cepat & Validasi:** Tekan `Enter` di kolom nama pelanggan atau klik **Pesan & Masak**; otomatis memvalidasi nama kosong dengan dialog peringatan.
- 🎨 **Tampilan Modern (Nimbus Look-and-Feel):** Tema hangat khas oranye GOGO Family (`#E65100`), lengkap dengan *custom table renderer* (`StatusRenderer`) berwarna hijau/oranye.
- 🛡️ **Konfirmasi Keluar Aman:** Menggunakan `DO_NOTHING_ON_CLOSE` + `WindowAdapter` untuk konfirmasi sebelum menutup dan memanggil `shutdownNow()` pada semua *thread pool*.

---

## 🔀 Arsitektur & Alur Program

Klik bagian di bawah untuk membuka detailnya 👇

<details open>
<summary><b>📊 Diagram Alur Pesanan & Dapur (Flowchart)</b></summary>

<br/>

```mermaid
flowchart TD
    A(["🚀 Mulai Aplikasi"]) --> B["Inisialisasi GUI (Nimbus + EDT)"]
    B --> C["Jalankan jamPool (1 detik/tick)"]
    B --> D["muatDataDatabase() di dapurPool"]
    D --> E{"Koneksi MySQL berhasil?"}
    E -->|Ya ✅| F["Muat data tabel & hitung omzet"]
    E -->|Tidak ⚠️| G["Aktifkan Mode Offline"]
    F --> H[/"Kasir isi Nama, Menu, & Jumlah"/]
    G --> H
    H --> I{"Aksi Kasir?"}
    I -->|"Pesan & Masak / Enter"| J{"Nama kosong?"}
    J -->|Ya ❌| K["Tampilkan JOptionPane Peringatan"] --> H
    J -->|Tidak ✅| L["Simpan ke DB / ID Lokal & Tambah ke JTable"]
    L --> M["Submit ke dapurPool (2 Koki Paralel)"]
    M --> N["Simulasi masak 25%..100% + Update ProgressBar"]
    N --> O["Update DB 'Selesai' & tambahOmzet() (synchronized)"]
    O --> P["Update Status Tabel via SwingUtilities.invokeLater"] --> H
    I -->|"Hapus Pesanan"| Q["Hapus dari DB & JTable"] --> H
    I -->|"Klik Tombol Close (X)"| R{"Konfirmasi Keluar?"}
    R -->|Yes| S["shutdownNow() semua pool & System.exit(0)"]
    R -->|No| H
```

</details>

<details>
<summary><b>⚡ Diagram Concurrency (EDT vs Worker Threads)</b></summary>

<br/>

```mermaid
sequenceDiagram
    actor Kasir
    participant EDT as 🪟 Swing EDT (GUI)
    participant Dapur as 🧑‍🍳 dapurPool (2 Threads)
    participant Jam as 🕒 jamPool (1 Scheduled Thread)
    participant DB as 🗄️ MySQL / Shared State

    loop Setiap 1 Detik
        Jam->>EDT: SwingUtilities.invokeLater(update lblJam)
    end

    Kasir->>EDT: Klik "Pesan & Masak" / Tekan Enter
    EDT->>EDT: Tambah baris status "Diproses"
    EDT->>Dapur: submit(tugasMemasak)

    loop Progress 25% -> 100% (700ms/step)
        Dapur->>Dapur: Thread.sleep(700)
        Dapur->>EDT: invokeLater(update lblDapur & progressBar)
    end

    Dapur->>DB: updateStatusDatabase(id, "Selesai")
    Dapur->>DB: synchronized tambahOmzet(total)
    Dapur->>EDT: invokeLater(ubah status tabel -> "Selesai" & update lblOmzet)
```

</details>

<details>
<summary><b>🧱 Struktur Komponen GUI</b></summary>

<br/>

```mermaid
graph TD
    A["🪟 GogoFamily extends JFrame<br/>getContentPane() — BorderLayout(12, 12)"] --> B["🟧 NORTH: header (BorderLayout)<br/>Judul, Status DB, Omzet, Jam"]
    A --> C["⬜ WEST: form (GridLayout 9x1)<br/>txtNama, cbMenu, spJumlah, btnPesan, btnHapus"]
    A --> D["📋 CENTER: panelTabel (BorderLayout)<br/>JScrollPane → JTable + StatusRenderer"]
    A --> E["📊 SOUTH: footer (BorderLayout)<br/>lblDapur & JProgressBar (0-100)"]
```

</details>

<details>
<summary><b>🧠 Konsep PBO, Swing & Concurrency yang Diterapkan</b></summary>

<br/>

| No | Konsep Materi | Implementasi pada `GogoFamily.java` |
|:--:|:--------------|:------------------------------------|
| 1 | **Top-Level & Content Pane** | `GogoFamily extends JFrame`, tata letak diatur melalui `getContentPane().setLayout(...)` |
| 2 | **Look-and-Feel** | `UIManager.setLookAndFeel(...)` untuk tema **Nimbus** |
| 3 | **Layout Manager** | `BorderLayout`, `FlowLayout`, `GridLayout` |
| 4 | **Atomic Components** | `JLabel`, `JTextField`, `JComboBox`, `JSpinner`, `JButton`, `JTable`, `JProgressBar` |
| 5 | **Lambda Event Handling** | `ActionListener` dengan lambda pada `btnPesan`, `txtNama` (Enter), dan `btnHapus` |
| 6 | **Event Adapter & Close Op** | `JFrame.DO_NOTHING_ON_CLOSE` + `WindowAdapter` (`windowClosing`) + `JOptionPane` |
| 7 | **Thread Pool & Scheduler** | `Executors.newFixedThreadPool(2)` & `Executors.newSingleThreadScheduledExecutor()` |
| 8 | **Swing EDT Rule** | `SwingUtilities.invokeLater(...)` saat inisialisasi UI dan update dari *background thread* |
| 9 | **Synchronization** | `private synchronized void tambahOmzet(int nominal)` melindungi *shared resource* `totalOmzet` |
| 10 | **InterruptedException** | Penanganan `catch (InterruptedException ex)` + `Thread.currentThread().interrupt()` |

</details>

<details>
<summary><b>⚙️ Penjelasan Method Penting</b></summary>

<br/>

| Method | Fungsi |
|:-------|:-------|
| `GogoFamily()` | Constructor: mengatur judul frame, membangun GUI, menyalakan jam, dan memuat data DB |
| `buatGUI()` | Menyusun seluruh panel, komponen, renderer tabel, dan mendaftarkan *event listener* |
| `mulaiThreadJam()` | Menjalankan `jamPool.scheduleAtFixedRate` tiap 1 detik untuk memperbarui `lblJam` |
| `tambahOmzet(int)` | Method `synchronized` untuk menjumlahkan `totalOmzet` dan memperbarui `lblOmzet` di EDT |
| `prosesPesanan()` | Validasi input, simpan pesanan, tampilkan di tabel, dan kirim tugas masak ke `dapurPool` |
| `hapusPesanan()` | Menghapus baris terpilih dari database dan `DefaultTableModel` |
| `muatDataDatabase()` | Mengambil data pesanan dari MySQL di *background thread* atau beralih ke *Mode Offline* |
| `StatusRenderer` | *Inner class* `DefaultTableCellRenderer` untuk mewarnai sel status (`Diproses` / `Selesai`) |

</details>

---

## 🗄️ Setup Database (Opsional)

Aplikasi tetap bisa dijalankan tanpa MySQL (**Mode Offline**). Jika ingin mengaktifkan penyimpanan database MySQL, jalankan atau import file [db_gogo_family.sql](db_gogo_family.sql):

```sql
CREATE DATABASE IF NOT EXISTS db_gogo_family;
USE db_gogo_family;

CREATE TABLE IF NOT EXISTS pesanan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pelanggan VARCHAR(100) NOT NULL,
    menu VARCHAR(100) NOT NULL,
    jumlah INT NOT NULL,
    total INT NOT NULL,
    status VARCHAR(25) NOT NULL DEFAULT 'Diproses'
);
```

> 🔧 Konfigurasi default di kode: `jdbc:mysql://localhost:3306/db_gogo_family`, user `root`, password kosong (`""`).

---

## 🚀 Cara Menjalankan

<details open>
<summary><b>💻 Lewat Terminal / PowerShell (Windows)</b></summary>

<br/>

```powershell
# 1. Pastikan Java (JDK 8 atau lebih baru) sudah terpasang
java -version

# 2. Compile ke folder bin
javac -d bin src/GogoFamily.java

# 3. Jalankan dengan menyertakan MySQL Connector JAR di classpath
java -cp "bin;lib/mysql-connector-j-26.10.0.jar" GogoFamily
```

</details>

<details>
<summary><b>🧰 Lewat VS Code / IDE</b></summary>

<br/>

1. Buka folder project `Testing_thread` di **VS Code** (pastikan *Extension Pack for Java* aktif)
2. Pastikan `lib/mysql-connector-j-26.10.0.jar` sudah terbaca di *Referenced Libraries*
3. Buka [src/GogoFamily.java](src/GogoFamily.java), lalu klik **Run** / tekan `F5`

</details>

---

## 📁 Struktur Folder

```text
📦 Testing_thread
 ┣ 📂 .vscode
 ┃ ┗ ⚙️ settings.json
 ┣ 📂 assets
 ┃ ┣ 🖼️ header.svg
 ┃ ┗ 🖼️ footer.svg
 ┣ 📂 bin
 ┃ ┗ ☕ *.class
 ┣ 📂 lib
 ┃ ┗ 📦 mysql-connector-j-26.10.0.jar
 ┣ 📂 src
 ┃ ┗ ☕ GogoFamily.java
 ┣ 🗄️ db_gogo_family.sql
 ┗ 📄 README.md
```

---

<div align="center">

### 🙌 Terima Kasih!

*Dibuat dengan ☕, Java Swing, dan Multithreading oleh* **Iqbal Mauluddin**

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:FF9800,100:E65100&height=120&section=footer" alt="footer"/>
<img src="assets/footer.svg" alt="GOGO Family Footer" width="100%"/>

</div>
