# Buzzer Cerdas Cermat (Fabric 26.3, Java 25)

## Build jadi .jar
Cara termudah: upload semua isi folder ini ke repo GitHub (termasuk folder .github),
buka tab **Actions**, tunggu selesai, lalu unduh **mod-jar**.
Di PC (JDK 25 + Gradle 9.7.1): `gradle build`, hasil di `build/libs/`.

Pasang jar + Fabric API di folder `mods` (host dan semua teman).

## Main
1. Buat world **superflat**, aktifkan cheats, lalu buka LAN.
2. Berdiri di tanah lapang, ketik `/cc arena`.
   PERINGATAN: area sekitar 21 x 17 blok akan ditimpa.
3. Juri (kamu) mode Creative. Teman: `/gamemode adventure <nama>`.
4. Teman klik kanan kursi untuk duduk (Shift untuk berdiri).
5. Bacakan soal di dunia nyata, lalu pencet tombol emas (pertanyaan baru).
6. Teman klik kanan buzzer. Kamu pencet hijau (benar) atau merah (salah).

Kalau mau soal dibacakan dulu sampai habis, pencet tombol emas SETELAH selesai membaca.

## Command
- `/cc mulai`, `/cc benar [poin]`, `/cc salah`, `/cc tutup`
- `/cc nama merah Regu Garuda`
- `/cc skor biru 50` (boleh minus)
- `/cc waktu 15` (waktu menjawab), `/cc minus 0` (tanpa pengurangan)
- `/cc juara`, `/cc reset`
- `/cc kit` (ambil semua item)

Skor disimpan selama server/world terbuka. Jika ditutup, mulai dari nol.
