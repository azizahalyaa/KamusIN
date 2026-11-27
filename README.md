# KamusIN

Kamus interaktif Bahasa Indonesia–Inggris berbasis Java Swing.

## Fitur
- Membaca dataset JSONL Kaikki/Wiktionary secara baris per baris.
- Menggabungkan entri kata yang memiliki beberapa part of speech/sense.
- HashMap manual dengan separate chaining untuk pencarian kata.
- Red-Black Tree manual untuk indeks alfabetis dan saran prefix.
- GUI Java Swing dan 14 mini-app Easter Eggs.
- Tidak membutuhkan library eksternal; parser JSON ringan sudah disertakan.

## Persiapan dataset
Letakkan dataset di salah satu lokasi berikut:
- `resources/kamus-indonesia.jsonl` (disarankan), atau
- `resources/kaikki.org-dictionary-Indonesian.jsonl`

Dataset tidak disertakan di repository karena ukuran file besar. Pastikan dataset yang digunakan memiliki satu objek JSON per baris, dengan field `word`, `lang_code`, `pos`, dan `senses[].glosses[]`.

## Menjalankan di Windows (PowerShell)
Jalankan perintah dari folder utama KamusIN:

```powershell
New-Item -ItemType Directory -Force out
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
java -cp out Main
```

Java 8 atau lebih baru.

## Struktur
- `src/model`: model kata dan arti
- `src/structure`: HashMap manual dan Red-Black Tree manual
- `src/service`: parser JSON dan layanan pemuatan/pencarian dataset
- `src/ui`: antarmuka Swing
- `src/easteregg`: mini-app
- `resources`: tempat dataset JSONL

## Pembagian kerja tim (5 orang)
1. Dataset, parser, dan model (`service/MiniJson.java`, `DictionaryService.java`, `model/`)
2. HashMap manual (`structure/ManualHashMap.java`)
3. Red-Black Tree (`structure/RedBlackTree.java`)
4. GUI dan integrasi (`ui/`, `Main.java`)
5. Easter Eggs (`easteregg/`)

## Atribusi dataset
Dataset Kaikki/Wiktionary merupakan hasil pemrosesan data Wiktionary. Periksa halaman sumber dataset yang digunakan untuk ketentuan atribusi dan lisensi CC BY-SA/GFDL. Cantumkan URL sumber, tanggal pengambilan, dan atribusi sesuai ketentuan sumber pada laporan akhir kelompok.
