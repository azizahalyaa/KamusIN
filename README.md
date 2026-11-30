# KamusIN

KamusIN adalah kamus desktop Indonesia ke Inggris berbasis Java Swing. Aplikasi membaca entri dari JSONL, menggabungkan arti untuk kata yang sama, dan menampilkan saran saat pengguna mengetik.

## Menjalankan di Windows

Siapkan JDK 9 atau lebih baru untuk kompilasi. Hasil kompilasinya bisa dijalankan dengan Java 8 atau lebih baru. Buka PowerShell dari folder utama KamusIN.

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 8 -encoding UTF-8 -d out $files
if ($LASTEXITCODE -eq 0) { java -cp out Main }
```

Tunggu sampai dataset siap, lalu ketik kata bahasa Indonesia dan tekan **Cari** atau **Enter**. Coba `rumah` untuk pencarian biasa.

## Kata pemicu Easter egg

Cari salah satu kata di bawah untuk membuka mini-app di jendela tersendiri. Entri yang ada di kamus tetap menampilkan definisinya. Kata pemicu juga bisa dibuka jika frasanya tidak ada di dataset.

| Kata yang dicari | Mini-app |
| --- | --- |
| `awas` | Foto Sule muncul dengan animasi dan klip suara. Tombol **Putar ulang** mengulang keduanya. |
| `kalkulator` | Kalkulator dengan tombol angka dan empat operasi dasar. |
| `pengukur waktu` | Pengukur waktu dengan tombol mulai, jeda, dan reset. |
| `konversi satuan` | Konversi meter ke sentimeter dan kilometer. |
| `kalender` | Kalender dengan tombol bulan sebelumnya dan berikutnya. |
| `ular` | Permainan ular dengan tombol panah, makanan, dan skor. |
| `tiga segaris` | Tic-tac-toe untuk dua pemain. |
| `ingat pasangan` | Permainan mencocokkan kartu. |
| `suit` atau `batu gunting kertas` | Batu, gunting, kertas melawan komputer. |
| `papan gambar` | Kanvas untuk menggambar dengan tetikus. |
| `pemilih warna` | Pemilih warna dengan nilai RGB dan heksadesimal. |
| `sandi morse` | Konversi huruf A–Z dan angka ke Morse. |
| `konversi biner` | Konversi teks ke representasi biner UTF-8. |
| `pembuat kata sandi` | Generator kata sandi dengan panjang yang bisa dipilih. |
| `uji mengetik` | Tes mengetik dengan durasi, kecepatan, dan jumlah karakter benar. |

## Menjalankan tes

```powershell
.\tests\run.cmd --unit
.\tests\run.cmd
```

Perintah pertama menjalankan unit test untuk HashMap, Red-Black Tree, parser JSON, dan layanan kamus dengan data uji kecil. Perintah kedua juga menguji pencarian dan jendela mini-app di Swing dengan dataset di `resources/`. Jendela akan terbuka dan tertutup otomatis selama tes.

## Dataset

File `resources/kamus-indonesia.jsonl` sudah ada di repo. Isinya berasal dari [Kamus Indonesia Kaikki](https://kaikki.org/dictionary/Indonesian/index.html), hasil ekstraksi Wiktionary edisi bahasa Inggris dengan Wiktextract. Snapshot ini memakai dump 1 Oktober 2026 yang diekstrak pada 30 Oktober 2026.

Aplikasi membaca `word`, `lang_code`, `pos`, dan `senses[].glosses[]` dari setiap baris JSONL. Jika `kamus-indonesia.jsonl` tidak ada, aplikasi mencari `resources/kaikki.org-dictionary-Indonesian.jsonl`.

Teks entri berasal dari kontributor [Wiktionary](https://en.wiktionary.org/) dan digunakan di bawah lisensi [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). File Kaikki disimpan dengan nama `kamus-indonesia.jsonl`. Referensi ekstraksi ada di [Wiktextract, Tatu Ylonen (LREC 2022)](https://aclanthology.org/2022.lrec-1.140/).

## Struktur proyek

- `src/ui/` menangani tampilan dan alur pencarian.
- `src/service/` membaca dataset dan menyediakan pencarian kata serta saran.
- `src/structure/` berisi HashMap untuk pencarian kata yang tepat dan Red-Black Tree untuk saran berdasarkan awalan.
- `src/model/` menyimpan entri, kelas kata, dan artinya.
- `src/easteregg/` berisi mini-app dan pemetaan kata pemicunya.
- `tests/` berisi unit test, tes Swing, dan runner Windows.
