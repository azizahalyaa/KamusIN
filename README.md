# KamusIN

**KamusIN** adalah proyek aplikasi kamus sederhana Indonesia–Inggris yang dikembangkan menggunakan Java. Proyek ini dibuat sebagai tugas kelompok mata kuliah Struktur Data.

> Status: tahap persiapan dan pengembangan awal. Fitur yang belum selesai ditandai sebagai rencana.

## Tujuan Proyek

KamusIN dirancang untuk:
- mencari kosakata Bahasa Indonesia dan menampilkan padanan Bahasa Inggris;
- menampilkan informasi kata seperti kelas kata, arti, dan contoh penggunaan jika tersedia;
- menerapkan struktur data **HashMap buatan sendiri** dan **Red-Black Tree**;
- menyediakan Easter egg berupa mini-aplikasi yang dapat dibuka melalui kata kunci tertentu.

## Teknologi

- Java
- Java Swing untuk antarmuka desktop
- JSONL/JSON sebagai sumber data kamus
- Gson untuk membaca data JSON (akan ditambahkan pada tahap integrasi dataset)

## Struktur Folder

```text
KamusIN/
├── lib/                 # Library eksternal, misalnya Gson
├── out/                 # Hasil kompilasi (tidak perlu di-commit)
├── resources/           # Dataset dan berkas pendukung
└── src/
    ├── datastructure/   # Implementasi HashMap dan Red-Black Tree
    ├── gimmicks/        # Easter egg dan mini-aplikasi
    ├── model/           # Model data kamus
    ├── service/         # Logika pencarian dan pemrosesan data
    ├── ui/              # Antarmuka Java Swing
    └── Main.java        # Titik masuk aplikasi
```

## Rencana Fitur

- [ ] Membaca dataset kamus dari JSONL.
- [ ] Mengelompokkan entri kata dan maknanya.
- [ ] Implementasi HashMap secara manual.
- [ ] Implementasi Red-Black Tree secara manual.
- [ ] Pencarian kata dan pemilihan makna.
- [ ] Menampilkan hasil terjemahan dan informasi kata.
- [ ] Easter egg berbasis kata kunci.
- [ ] Integrasi mini-aplikasi ke antarmuka KamusIN.

## Persiapan Menjalankan Proyek

Pastikan Java Development Kit (JDK) sudah terpasang. Periksa melalui terminal:

```powershell
java -version
javac -version
```

Kompilasi dan jalankan program awal dari direktori utama proyek:

```powershell
javac -d out src\Main.java
java -cp out Main
```

Jika proyek sudah menggunakan beberapa file Java dan library eksternal, perintah kompilasi akan disesuaikan dan dicatat kembali di bagian ini.

## Aturan Kolaborasi Git

Agar pekerjaan anggota kelompok tidak saling menimpa, **jangan melakukan push langsung ke branch `main`**.

### Alur kerja

1. Ambil perubahan terbaru dari `main`:

   ```bash
   git switch main
   git pull origin main
   ```

2. Buat branch untuk pekerjaan masing-masing:

   ```bash
   git switch -c feature/nama-fitur
   ```

3. Kerjakan perubahan, lalu periksa:

   ```bash
   git status
   ```

4. Simpan perubahan ke commit:

   ```bash
   git add .
   git commit -m "feat: deskripsi perubahan"
   ```

5. Push branch ke GitHub:

   ```bash
   git push -u origin feature/nama-fitur
   ```

6. Buat **Pull Request (PR)** dari branch tersebut menuju `main`.
7. Minta minimal satu anggota lain melakukan review.
8. Setelah disetujui dan tidak ada konflik, PR boleh di-merge ke `main`.

### Contoh nama branch

- `feature/dataset-loader`
- `feature/hashmap`
- `feature/red-black-tree`
- `feature/gui`
- `feature/easter-egg`
- `fix/perbaikan-pencarian`
- `docs/update-readme`

### Konvensi commit

Gunakan pesan commit yang singkat dan menjelaskan perubahan:

- `feat: menambahkan data model kamus`
- `feat: implementasi hashmap manual`
- `fix: memperbaiki pencarian kata`
- `docs: memperbarui readme`

## Catatan

- Jangan commit folder hasil kompilasi `out/`.
- Jangan commit file sementara atau konfigurasi pribadi editor.
- Jangan mengubah struktur atau kontrak kelas bersama tanpa berkoordinasi dengan anggota lain.
- Pastikan kode dapat dikompilasi sebelum membuat Pull Request.
- Dataset harus mencantumkan sumber dan ketentuan lisensinya sebelum dibagikan melalui repository.

## Anggota Kelompok

Tambahkan nama dan pembagian tugas anggota kelompok di bagian ini.
