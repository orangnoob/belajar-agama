# Audit Aplikasi Ruang Ilmu

Repository: orangnoob/belajar-agama
Branch: main
Source audited: Agama.html
Source blob: e8ffed9e5eaaa42d980f3f0b70caacce9aaf33e7

## Repository baseline
- Repository saat ini hanya berisi Agama.html (100,360 bytes).
- Tidak ditemukan project Android, Gradle wrapper, manifest web app, atau workflow GitHub Actions pada root yang diperiksa.
- Nama file aktual adalah Agama.html, bukan AI.html.

## Inventaris fitur yang wajib dipertahankan
- Beranda/dashboard pembelajaran.
- Pemilihan kategori agama: Islam dan Kekristenan.
- Materi pembelajaran bertingkat: 3 level dengan 4 pelajaran per level (12 pelajaran).
- Halaman materi dan fitur melanjutkan pembelajaran.
- Area baca Al-Qur'an dan Alkitab.
- Navigasi bagian/bacaan, penanda ayat/bacaan tersimpan, pengaturan ukuran huruf, toggle terjemahan Indonesia, salin bacaan, dan tautan sumber eksternal.
- Ayat/bacaan harian.
- Kuis/asesmen: 5 soal per level, opsi jawaban diacak, umpan balik dan penjelasan, timer, skor, skor terbaik, pengulangan, dan shortcut keyboard.
- Pelacakan progres: materi selesai, kelulusan asesmen, skor tertinggi, streak belajar, lencana, dan riwayat asesmen.
- Ekspor progres ke JSON.
- Reset progres dengan dialog konfirmasi.
- Persistensi data lokal melalui browser storage/localStorage.
- Layout responsif dan styling yang sudah ada.

## Ketergantungan dan risiko integrasi Android
- HTML, CSS, dan JavaScript berada dalam satu file.
- Menggunakan Google Fonts (fonts.googleapis.com dan fonts.gstatic.com).
- Memuat/merujuk sumber eksternal Quran.com, Bible.com, dan namespace SVG W3.
- Tidak ditemukan Service Worker pada source yang diperiksa.
- Perlu validasi WebView untuk konektivitas HTTPS, navigasi tautan eksternal, pemilih file/unduhan bila dibutuhkan, clipboard, back navigation, dan persistensi data.
- Data localStorage harus tetap berada pada penyimpanan aplikasi dan tidak dihapus saat aplikasi diperbarui.
- Tidak boleh mengganti implementasi konten atau alur belajar tanpa bukti kebutuhan; source web harus disalin apa adanya ke assets.

## Strategi implementasi
- Jadikan Agama.html sebagai source of truth dan salin tanpa modifikasi ke app/src/main/assets/Agama.html.
- Gunakan aplikasi native Kotlin minimal dengan WebView untuk mempertahankan fitur website.
- Aktifkan JavaScript dan DOM storage secara eksplisit; batasi akses file lokal dan izinkan konten HTTPS.
- Tangani tombol Back, tautan eksternal, dan konfigurasi orientasi/tema dengan aman.
- Tambahkan launcher icon dan AndroidX SplashScreen.
- Build debug APK melalui GitHub Actions pada push ke main dan workflow_dispatch.

## Kriteria penerimaan
- Semua fitur pada inventaris di atas tetap tersedia.
- Build Gradle debug berhasil di GitHub Actions.
- Tidak ada perubahan pada source Agama.html saat proses pembungkusan awal.
- APK debug tersedia sebagai workflow artifact.
