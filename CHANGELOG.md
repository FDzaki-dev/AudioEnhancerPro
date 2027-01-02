# Changelog

## Batch 525: sumur tab kecil dengan bibir mengepung

- Tab terpilih: mulut sumur diperkecil, bibir gelap-atas/terang-bawah mengepungnya, lantai tunggal lebih gelap, pantulan tipis dan pendar aksen lembut (mockup rev20).
- NOT VERIFIED (CI/HP).

## Batch 524: ukuran dipangkas, gambar jadi WebP

- 82 gambar PNG (ornamen tema, ubin, ikon) dikonversi ke WebP kualitas 85, transparansi utuh: 4.25 MB -> 0.92 MB. Nama resource tidak berubah.
- NOT VERIFIED (CI/HP).

## Batch 523: rel navigasi dipoles (mockup rev7)

- Dinding rel lebih tebal dan melebur ke muka tanpa garis; bayangan halus dan tak lagi terpotong di sisi; kilap satin.
- Sumur tab terpilih memeluk tepi rel secara seragam, berbibir serong lembut, lebih dalam, pendar lebih redup.
- NOT VERIFIED (CI/HP).

## Batch 522: rel navigasi baru, kapsul 3D

- Bilah tab digambar ulang: badan cembung berdinding tebal dengan kilau tepi dan bayangan lunak; tab terpilih jadi sumur dalam berpendar dengan bilah aksen.
- Bentuk kapsul di semua tema; lapisan butiran lama di bilah dibuang (tidak ditumpuk). Tinggi tab 48 dp.
- NOT VERIFIED (CI/HP).

## Batch 521: lembar bawah kembali berdimensi, temuan CI dibereskan

- Lembar bawah memakai latar tema, gradasi, dan kilau tepi yang digambar sekali; kartu di dalamnya berbibir.
- Temuan SpotBugs, detekt, lint, dan peringatan Kotlin diperbaiki.
- NOT VERIFIED (CI/HP).

## Batch 520: lembar bawah lebih ringan digambar

- Isi di balik lembar tidak lagi digambar, dan kartu di dalam lembar tidak lagi menumpuk lapisan.
- NOT VERIFIED (CI/HP).

## Batch 519: gambar-ulang (overdraw) dikurangi

- Latar window sistem dibuang, latar bergambar jadi satu lapis, butiran di kartu dimatikan pada tema bergambar.
- NOT VERIFIED (CI/HP).

## Batch 518: teks abu-abu lebih terbaca

- Teks keterangan di semua tema dibuat lebih terang.
- Latar bergambar diredupkan supaya teks di luar kartu jelas.
- NOT VERIFIED (CI/HP).

## Batch 517: tema Misty Pine baru

- Latar hutan pinus berkabut, benda hutan berbeda di tiap panel dan ubin, knob irisan kayu, tombol mint.
- NOT VERIFIED (CI/HP).

## Batch 516: latar tambang vulkanik realistis

- Latar Obsidian diganti gambar render: lorong batu, penyangga kayu, rel, kristal, dan sungai lava.
- NOT VERIFIED (CI/HP).

## Batch 515: latar tambang menyatu dan tema Aurora Glass baru

- Latar Obsidian dilukis ulang sebagai satu lorong dengan satu titik perspektif.
- Aurora Glass mendapat kaca patri berbeda di tiap panel, latar kaca mengalir, dan tombol berkeping kaca.
- NOT VERIFIED (CI/HP).

## Batch 514: latar tambang vulkanik

- Latar tema Obsidian kini lorong tambang dengan dinding batu, rel, dan aliran lava.
- NOT VERIFIED (CI/HP).

## Batch 513: bentuk kontrol Obsidian dilengkapi

- Tombol, tab, sakelar, dan trek slider bersiku pahatan; isian dan tombol utama bergradasi lava.
- NOT VERIFIED (CI/HP).

## Batch 512: gambar tema Obsidian tidak lagi berulang atau menimpa teks

- Tiap ubin mendapat formasi batu berbeda, di ruang sendiri di samping teks.
- Bulan, ombak, dan garis gelombang lama diganti pecahan kaca dan garis lurus.
- NOT VERIFIED (CI/HP).

## Batch 511: tema bawaan menjadi Obsidian

- Warna, panel bersiku pahatan, kristal, batu, riak, knob, dan thumb mengikuti pratinjau rev.6.
- NOT VERIFIED (CI/HP).

## Batch 510: skin widget lengkap untuk semua tema

- Serene M3, Cosmic Dusk, Synthwave Noir, Subzero Cartography sesuai mockup yang disetujui. Total 11 skin.
- NOT VERIFIED (CI/HP).

**Berkas**: >2 berkas karena skin baru butuh enum, gambar, warna, teks, dan tes.

## Batch 509: Aurora Cathedral, Misty Pine, Studio Equalizer versi ACC

- Tiga skin widget digambar ulang sesuai mockup yang disetujui.
- Serene M3, Cosmic Dusk, Synthwave Noir, Subzero Cartography dicabut sampai desainnya disetujui.
- NOT VERIFIED (CI/HP).

**Berkas**: >2 berkas karena pencabutan 4 skin menyentuh enum, gambar, warna, dan tes.

## Batch 508: skin widget untuk semua tema

- Tujuh skin baru: Aurora Cathedral, Misty Pine, Studio Equalizer, Serene M3, Cosmic Dusk, Synthwave Noir, Subzero Cartography. Total 11, sama dengan jumlah tema.
- Masing-masing punya pratinjau Aktif dan Nonaktif di hub Skin Widget.
- NOT VERIFIED (CI/HP).

**Berkas**: >2 berkas karena tiap skin butuh enum, gambar, warna aksen, dan tes penjaga jumlah.

## Batch 507: sudut skin widget tak lagi terpotong

- Obsidian Tide, Racing Green, Amber Deck kini berjarak aman dari tepi, mengikuti sudut bulat launcher (Android 12+).
- NOT VERIFIED (CI/HP).

## Batch 506: tiga skin widget beridentitas sendiri

- Obsidian Tide (air pasang, nautilus), Racing Green (roda bersayap, lampu gigi), Amber Deck (VU meter, gulungan pita).
- Emblem asimetris di ruang kosong; desain sudah disetujui lewat mockup.
- NOT VERIFIED (CI/HP).

**Berkas**: >2 berkas karena skin digambar Canvas (WidgetSkinArt) dan gambar lama dihapus.

## Batch 505: pratinjau skin widget

- Hub Skin Widget menampilkan pratinjau Nonaktif dan Aktif dari layout widget asli, lalu 4 ubin pilihan skin.
- NOT VERIFIED (CI/HP).

**Berkas**: provider (render bersama) + layar.

## Batch 504: hub Skin Widget

- Tab Tampilan punya hub "Skin Widget" sendiri, terpisah dari pemilih tema app.
- 4 skin: Cosmic Violet (bawaan, tak berubah), Obsidian Cyan, Racing Green, Amber Deck. Berlaku untuk semua widget.
- NOT VERIFIED (CI/HP).

**Berkas**: >2 berkas karena skin baru butuh resource, prefs, provider, dan UI sekaligus.

## Batch 503: Old Money "klub Inggris"

- Palet hijau racing, emas kuningan, dan claret; teks lebih terang; bevel lebih tegas.
- Kartu bergaya jilid kulit: jahitan, siku kuningan, segel berpita, medali daun salam.
- NOT VERIFIED (CI/HP).

## Batch 502: elevasi tombol garis di komponen bersama

- Semua tombol sekunder (garis) kini bermuka dan bersisi semburat warna aksen di setiap tema.
- Tombol Cek Update kembali ke bentuk semula; soket hitam B501 dibuang.
- NOT VERIFIED (CI/HP).

## Batch 501: tombol Cek Update menonjol

- Tombol "Cek Update Sekarang" kini berisi warna aksen di dalam soket cekung.
- Ekor komet di kartu diturunkan agar tidak menimpa teks.
- NOT VERIFIED (CI/HP).

## Batch 500: Cosmic Dusk, planet bercincin dan komet

- "Cosmic Orange" kini bernama "Cosmic Dusk". Pilihan tema tersimpan tidak berubah.
- Cincin konsentris dan siku di ubin/kartu diganti planet bercincin dan sapuan komet.
- NOT VERIFIED (CI/HP).

## Batch 499: Cosmic Orange berpalet senja kosmos

- Dasar indigo malam dengan teal mint dan lavender; jingga aprikot hanya sebagai aksen kecil.
- Nebula, planet, orbit, kartu, dan knob mengikuti palet baru.
- NOT VERIFIED (CI/HP).

## Batch 498: sapuan aurora dihaluskan, teks lebih kontras

- Sapuan kuas Aurora Borealis kini bertepi lembut, jauh lebih tipis, dan memudar ke kiri.
- Teks deskripsi tema Aurora Borealis lebih terang.
- NOT VERIFIED (CI/HP).

## Batch 497: sapuan kuas Aurora Borealis

- Kartu dan ubin mendapat sapuan kuas aurora dengan serat dan cipratan; warnanya mengikuti fase.
- NOT VERIFIED (CI/HP).

## Batch 496: tirai Aurora Borealis

- Latar kini bertirai aurora tiga pita dan dua lapis pegunungan.
- Label ubin "Gaya Aurora Cathedral" menjadi "Aurora Cathedral".
- NOT VERIFIED (CI/HP).

## Batch 495: Obsidian Tide

- Latar bulan, jalur pantulan, pecahan obsidian, dan ombak berbuih.
- Kartu berkilap kaca, berserpih obsidian, bergaris pasang; label seksi bulan sabit dan ombak.
- NOT VERIFIED (CI/HP).

## Batch 494: Tape Deck 1978 dan ubin tema bawaan

- Retro: pipi kayu, reel kaset, kisi speaker, garis balap; kartu beralur, bersekrup, berlampu pilot.
- Tema bawaan kini tampil di pemilih. Midnight Glass menjadi Obsidian Tide, Retro Hardware menjadi Tape Deck 1978.
- NOT VERIFIED (CI/HP).

## Batch 493: Serene M3 dimaksimalkan

- Latar lukisan taman malam: bulan ensō, gunung tinta, bambu, pasir tersisir, batu, daun gugur.
- Kartu bersapuan kuas, daun bambu, riak, dan tumpukan batu; label seksi ensō.
- NOT VERIFIED (CI/HP).

## Batch 492: Serene M3 jadi taman zen, label tema baru

- Latar riak pasir dan batu; kartu berriak di pojok dengan batu kecil.
- Aurora Glass kini bernama Aurora Cathedral, Neumorphism kini Misty Pine. Pilihan tema tersimpan tidak berubah.
- NOT VERIFIED (CI/HP).

## Batch 491: Old Money jadi ruang klub

- Latar baru: kain garis kapur dan medali bercincin ganda.
- Kartu bersudut emas ganda dengan segel burgundy, label seksi bergaris ganda. Dua peringatan deprecated dibereskan.
- NOT VERIFIED (CI/HP).

## Batch 490: Studio Equalizer jadi rak konsol

- Latar baru: skala dB dan penganalisis spektrum 31 pita.
- Kartu berbaut rak dengan tangga LED, label seksi berbatang level. Tema lain tidak berubah.
- NOT VERIFIED (CI/HP).

## Batch 489: Neumorphism jadi hutan pinus berembun

- Latar baru: punggung pinus berlapis, kabut, dan bulan bercincin.
- Kartu bentuk daun bertepi hijau pinus dengan ranting dan titik embun, label seksi berdaun, permukaan sedikit bernuansa pinus. Tema lain tidak berubah.
- NOT VERIFIED (CI/HP).

## Batch 488: Aurora Glass jadi jendela katedral

- Latar baru: kaca kipas di puncak layar dengan tirai aurora bernada mint, periwinkle, dan mawar mutiara.
- Kartu bertepi lengkung prisma dengan batu kunci, label seksi berpermata, palet lebih dalam dan kalem. Tema lain tidak berubah.
- NOT VERIFIED (CI/HP).

## Batch 487: paket dirampingkan

- Dua arsip riwayat raksasa dikeluarkan dan catatan proyek diringkas; ZIP jauh lebih kecil.
- Perbaikan 1 temuan SpotBugs dari palet Subzero. NOT VERIFIED (CI/HP).

## Batch 486: Subzero Cartography multi-nada

- Nada kalem (teal, periwinkle, lavender, sage, pasir, koral) untuk ubin, slider fitur, kontur latar, penanda, bar header, dan spektrum. Permukaan gelap dan tema lain tidak berubah.
- NOT VERIFIED (CI/HP).

## Batch 485: log diagnostik dirapikan

- Peringatan palsu saat perekam log dimatikan hilang; tampil/hilangnya kartu spektrum kini tercatat.
- NOT VERIFIED (CI/HP).

## Batch 484: saklar perekam log di latar belakang

- Pengaturan > Data > Log Debug: saklar "Rekam log di latar belakang", bawaan mati.
- NOT VERIFIED (CI/HP).

**Rincian**: lebih dari 2 berkas karena kontrak pengaturan baru (prefs, layanan, UI, teks 2 bahasa).

## Batch 483: prioritas audio dikembalikan

- Prioritas CPU `URGENT_AUDIO` yang dicabut di Batch 482 dipasang lagi agar pemindahan efek tidak melambat saat HP sibuk.
- NOT VERIFIED (CI/HP).

## Batch 482: hemat baterai, sisa temuan audit dibereskan

- Spektrum hanya bekerja selagi kartunya tampil, dan tidak menyala saat Enhancer mati.
- Perekam log diagnostik berhenti di latar belakang; prioritas CPU berlebih di layar dicabut.
- NOT VERIFIED (CI/HP).

**Rincian**: `onSpectrumVisible` -> `BoosterViewModel.setSpectrumVisible`; `DebugLogRing` hidup 2 menit sejak layanan dibuat + selagi UI tampak (+30 dtk), lanjut dengan `logcat -T`. Lebih dari 2 berkas kode atas permintaan eksplisit user (bereskan semua temuan sekaligus).

## Batch 481: memori dilepas saat aplikasi ditutup

- Cache gambar tampilan (batas total 72 MB) kini dibuang begitu aplikasi tak terlihat, tidak lagi tertahan selama Enhancer jalan.
- NOT VERIFIED (CI/HP).

**Rincian**: `onStop` (bukan saat rotasi) memanggil `clearDepthBitmapCache`/`clearReliefBitmapCache`; tanpa `recycle`. 3 berkas kode karena butuh antarmuka pelepas pada dua cache privat. Hasil audit lengkap di `PROJECT_STATE.md` [RESUME POINT] Batch 481.

## Batch 480: Subzero Cartography diperdalam, label tab tidak patah

- Latar kini lembar peta kontur; kartu berkontur dengan dinding berstrata teal.
- Label tab menyusut agar kata tak terpotong; tombol, sakelar, dan lencana bersudut siku.
- Tes dan SpotBugs yang merah di CI run 272 dibereskan. NOT VERIFIED (CI/HP).

## Batch 479: build tema Subzero Cartography diperbaiki

- Kesalahan kompilasi urutan deklarasi tipografi (CI run 509) diperbaiki.
- NOT VERIFIED (CI/HP).

## Batch 478: tema baru Subzero Cartography

- Tema ke-11: instrumen pemetaan laut dalam, biru-abu gelap dan teal redam, sudut siku.
- Kartu status bertakik peta; spektrum dan kurva EQ duduk di jendela sonar berkontur.
- NOT VERIFIED (CI/HP).

**Rincian**: hex persis `docs/05_Theme_Subzero_Cartography.md`; lempeng datar 3 dinding + kunci rim (`ReliefTokens.flat`); ornamen VERNIER, motif knob SONAR, latar kisi + vernier + penanda bidik; `anchorShape` hanya untuk kartu status layanan.

## Batch 477: sisa masalah sentuhan dibereskan

- Lembar Equalizer kini bisa digulir dari area kosong kurva.
- Menyentuh untuk menghentikan gulir tidak lagi memindahkan tab.
- Lembar bawah hanya tertutup oleh ketukan di latar gelap, bukan geseran.
- NOT VERIFIED (CI/HP).

## Batch 476: pendar saat menyentuh kartu dimatikan

- Efek pendar/ripple saat menyentuh kartu dan tombol kini mati di seluruh aplikasi.
- Gestur Kembali yang dimulai di atas bilah tab tidak lagi ikut memindahkan tab.
- NOT VERIFIED (CI/HP).

## Batch 475: identitas Synthwave Noir diperkuat

- Matahari senja terbelah dan cakrawala neon pindah ke header, tidak lagi tertutup kartu.
- Kartu mendapat garis senja di tepi atas dan tiga irisan matahari di pojok bawah.
- NOT VERIFIED (CI/HP).

## Batch 474: build tema Synthwave Noir diperbaiki

- Kesalahan kompilasi pada latar Synthwave Noir (CI run 505) diperbaiki.
- NOT VERIFIED (CI/HP).

## Batch 473: tema baru Synthwave Noir

- Tema ke-9: neon malam kalem magenta-violet, sudut tajam 2 dp, judul berjarak renggang.
- Latar kisi cakrawala terpahat dengan matahari terbelah; knob bermotif matahari yang sama.
- NOT VERIFIED (CI/HP).

## Batch 472: Pengaturan lebih ringkas

- Deskripsi pada kartu bersakelar di Pengaturan kini selebar kartu.
- Label sudut Aurora tidak lagi terpotong di huruf besar.
- NOT VERIFIED (CI/HP).

## Batch 471: kartu, sakelar, dan bilah tab dirapikan

- Deskripsi pada ubin sakelar kini selebar kartu, jadi jauh lebih pendek.
- Garis ganda di bawah kartu hilang; kartu lebih melengkung dengan bayangan lembut.
- Tombol geser sakelar kini bulat, lebih besar, dan terbaca saat mati.
- Tab terpilih tidak lagi tampak seperti lubang hitam.
- NOT VERIFIED (CI/HP).

## Batch 470: kartu lebih timbul, teks lebih terbaca

- Kartu kini melengkung dengan kilau tepi atas-bawah dan dinding yang menggelap.
- Teks deskripsi di tema Aurora Borealis lebih terang.
- NOT VERIFIED (CI/HP).

## Batch 469: sakelar tidak lagi menyembul

- Tombol geser sakelar kini seluruhnya berada di dalam lintasannya.
- NOT VERIFIED (CI/HP).

## Batch 468: garis ganda pada tab terpilih dihapus

- Tepi bawah tab terpilih kini hanya satu garis.
- NOT VERIFIED (CI/HP).

## Batch 467: penyempurnaan bilah tab

- Tab terpilih mendapat bibir atas-bawah, bayangan lebih halus, dan sudut yang serasi dengan bilah.
- Kilau tepi dilunakkan, dinding dan bayangan bawah diperhalus, label tidak aktif lebih terang.
- NOT VERIFIED (CI/HP).

## Batch 466: bilah tab dirapikan

- Kilap bilah kini memudar halus tanpa garis belah di tengah.
- Tab terpilih diberi jarak lebih lega dari tepi bilah.
- NOT VERIFIED (CI/HP).

## Batch 465: bilah tab jauh lebih timbul

- Tepi atas bilah berkilau, permukaannya melengkung mengilap, dan dindingnya gelap tebal dengan bayangan di bawah.
- Tab terpilih lebih dalam dan label tampak terangkat.
- NOT VERIFIED (CI/HP).

## Batch 464: bilah tab lebih cembung dan realistis

- Bilah tab mendapat permukaan bergradasi, kilau tepi atas, dan dinding lebih tebal.
- Tab terpilih kini cekung lebih dalam dengan bayangan bertangga.
- NOT VERIFIED (CI/HP).

## Batch 463: tab terpilih kini cekung

- Bilah tab sekarang timbul, dan tab yang dipilih tampak tertekan ke dalam.
- NOT VERIFIED (CI/HP).

## Batch 462: kedalaman 3D kembali lurus ke bawah

- Dinding kartu dan tombol timbul kini tegak ke bawah, tidak lagi miring ke samping.
- Bayangan cekung hanya dari sisi atas, dan tombol yang ditekan turun lurus.
- NOT VERIFIED (CI/HP).

## Batch 461: tampilan 3D mengikuti spesifikasi relief baru

- Kartu dan tombol timbul kini berdinding miring ke kanan-bawah dengan garis ujung terang.
- Bagian cekung mendapat garis tepi yang mengikuti bentuknya, dan tombol turun lebih pendek saat ditekan.
- Kartu yang semua pojoknya bulat tetap tanpa bingkai di permukaan.
- NOT VERIFIED (CI/HP).

## Batch 460: kartu tanpa sudut tidak lagi berbingkai

- Kartu, ubin, dan tombol timbul yang semua pojoknya bulat kini tanpa garis bingkai di permukaan.
- Elemen yang masih punya sudut tidak berubah.
- NOT VERIFIED (CI/HP).

## Batch 459: perbaikan gagal build

- Memperbaiki galat kompilasi pada penanda thumb tema dari Batch 458.
- NOT VERIFIED (CI/HP).

## Batch 458: panel lurus dan aksen sesuai tema

- Panel, kartu, dan ubin tidak lagi tampak bergeser ke samping.
- Permata seragam diganti penanda kecil sesuai karakter tiap tema.
- NOT VERIFIED (CI/HP).

## Batch 457: permata kontras dan bersekat

- Knob, slider, dan sakelar kini batu potong terang dengan sekat antar bidang.
- Tombol mendapat sekat potongan di kedua ujung.
- NOT VERIFIED (CI/HP).

## Batch 456: permata dirancang ulang lebih halus

- Knob, slider, dan sakelar kini berpermukaan batu potong samar sewarna tema.
- Permata tempelan dihapus; tombol hanya diberi kilau tepi tipis.
- NOT VERIFIED (CI/HP).

## Batch 455: aksen permata pada kontrol

- Tombol, tombol daya, slider, dan sakelar mendapat permata berdudukan emas.
- Ringkasan CI kini lebih rapi dan bisa dilipat.
- NOT VERIFIED (CI/HP).

## Batch 454: perbaikan gagal build dan nama log seragam

- Memulihkan fungsi yang terhapus di Batch 453 sehingga build gagal.
- Artifact log kegagalan kini `AEP_log-fail-*_batch-<B>_run-<N>`.
- NOT VERIFIED (CI/HP).

## Batch 453: pembaruan dipasang tanpa dialog konfirmasi

- Android 12+: pembaruan dipasang tanpa dialog, tanpa Shizuku.
- Pemberitahuan singkat muncul sebelum pemasangan.
- Nama workflow CI dan artifact laporan diringkas.
- NOT VERIFIED (CI/HP).

## Batch 452: polling status berhenti saat app di latar belakang

- Badge status, tombol daya, dan tampilan Timer Tidur kini hanya memperbarui diri tiap detik selagi layar terlihat.
- Timer Tidur itu sendiri dijalankan Service, tidak berubah.
- NOT VERIFIED (CI/HP).

## Batch 451: tab horizontal jadi bawaan, butiran elemen kecil, kolom isian tembus tipis

- Layar utama bawaan kini mode tab horizontal. Pilihan yang pernah Anda simpan di Pengaturan tetap dipakai.
- Butiran tema kini juga ada di kotak ikon cekung, lintasan sakelar, serta trek dan thumb slider (tanpa alur ukir atau ornamen). Sakelar tuas Retro tidak berubah.
- Kolom isian di tema berkedalaman sedikit tembus (opasitas 82%).
- NOT VERIFIED (CI/HP).

## Batch 450: penerapan efek saat geser slider dijarangkan

- Saat slider digeser, efek audio kini diterapkan paling cepat tiap 40 ms (sebelumnya tanpa jeda). Nilai terakhir tetap selalu diterapkan.
- Temuan CI run 245 dibereskan (detekt typed: impor `clipPath` tak terpakai).
- NOT VERIFIED (CI/HP). Pengaruh ke rasa geser belum diukur.

## Batch 449: thumb slider mengikuti jari

- Selagi digeser, thumb bergerak mulus mengikuti jari, tidak lagi meloncat per langkah. Nilai yang diterapkan tetap berkelipatan seperti sebelumnya.
- NOT VERIFIED (CI/HP).

## Batch 448: geser slider di lembar bawah dan sakelar tuas Retro

- Lembar bawah kini digambar di jendela utama, bukan jendela terpisah, untuk mengurangi slider yang tertinggal dari jari. Isian slider juga digambar lebih ringan.
- Tema Retro Hardware memakai sakelar tuas logam dengan lampu hijau sage.
- NOT VERIFIED (CI/HP). Hilangnya lag belum diukur.

## Batch 447: Retro Hardware tahap 3, meteran jarum dan monitor gelombang

- Di tema Retro Hardware, kartu Spectrum Visualizer kini berisi meteran jarum analog dan layar dua gelombang yang warnanya mengikuti preset. Bila kartu disembunyikan, nyalakan lagi di Pengaturan.
- Temuan CI run 242 dibereskan (SpotBugs: penghitung loop pecahan).
- NOT VERIFIED (CI/HP).

## Batch 446: etalase preset Retro berkarakter

- Tiap preset tampil sebagai cuplikan layarnya sendiri: Walnut (serat kayu, meteran VU), E-Ink (raster tinta, halaman kertas), OLED (asap, satu garis menyala), Sage (osiloskop fosfor), Amber (bar LED).
- Sakelar diganti pilihan tunggal dengan bingkai dan centang.
- Temuan CI run 241 dibereskan: 2 tes hub Tampilan dan 1 peringatan `Name shadowed: context`.
- NOT VERIFIED (CI/HP).

## Batch 445: preset Retro pindah ke tab Tampilan

- Deretan preset di atas layar dihapus. Preset kini dipilih lewat ubin dan halaman sendiri, sama seperti Fase warna Aurora.
- NOT VERIFIED (CI/HP).

## Batch 444: Retro Hardware tahap 2

- Sasis (plat seri, stempel QC, sekrup, ventilasi, scanline) dan 5 preset layar tersimpan.
- NOT VERIFIED (CI/HP).

## Batch 443: bereskan temuan CI run 238

- Konstanta widget dipindah ke atas pemakainya; 2 warna widget tak terpakai dihapus. Tampilan dan perilaku tidak berubah.
- NOT VERIFIED (CI).

## Batch 442: tema Retro Hardware (tahap 1)

- Tema baru: sasis arang, aksen studio, sudut rapat, knob bulat.
- Belum ada: 5 preset layar dan 8 primitif perangkat keras. NOT VERIFIED (CI/HP).

## Batch 441: bentuk widget Aurora Borealis

- Pelat bersudut 12 dp dengan siku HUD, panel dan tombol daya terpotong dua sudut, batang equalizer miring.
- NOT VERIFIED (CI/HP).

## Batch 440: widget Aurora Borealis: Cosmic Violet

- Widget beranda memakai warna violet kosmik dengan tirai aurora (violet, cyan, magenta). Perilaku tidak berubah.
- NOT VERIFIED (CI/HP).

## Batch 439: widget menyesuaikan ukuran

- Widget sempit: bar hias disembunyikan agar teks muat. Teks status mengecil atau membesar mengikuti tinggi widget.
- Teks widget tidak lagi dipotong "...".
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 438: Spectrum Visualizer bisa disembunyikan sepenuhnya

- Sakelarnya pindah ke Pengaturan. Bila mati, kartu spektrum tidak tampil di layar utama.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 437: Spectrum Visualizer bisa disembunyikan

- Sakelar di judul kartu untuk menampilkan atau menyembunyikan spektrum. Pilihan tersimpan.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 436: tidak menyala sendiri saat app dibuka, slider mengikuti ketukan

- Sesudah Anda menekan Matikan, membuka app tidak menyalakan Enhancer lagi. Kalau terakhir menyala, tetap menyala.
- Slider: ketuk di mana saja untuk melompat ke titik itu; geser dari titik mana pun. Gulir vertikal tidak mengubah nilai.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 435: sakelar lebih mudah diketuk, label tab tidak terpotong

- Sakelar: tampilan tetap 46x26 dp, area sentuh 48 dp. Baris berisi sakelar bisa sedikit lebih tinggi.
- Label tab membungkus dan rata tengah bila huruf diperbesar.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 434: repositori dirapikan

- README berisi pintasan dan bagian yang bisa diciutkan.
- Ringkasan GitHub Actions lebih pendek; rinciannya bisa diciutkan.
- Entri changelog lama dipindah ke arsip. Aplikasi tidak berubah.

## Batch 433: pil preset lebih mudah disentuh dan jelas saat terpilih

- `SkeuomorphicComponents.kt` (`SkeuPresetPill`, tema berkedalaman): tampak 32 dp dengan area sentuh 48 dp; ikon centang saat terpilih; label tidak dibatasi satu baris.
- Jarak antarbaris pil bertambah.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 432: hiasan latar lembar bawah dikembalikan

- Percobaan v431 (latar polos): GPU tengah 15,6 ms, dengan hiasan 15,8 ms. Hiasan bukan penyebab lag.
- `SkeuomorphicComponents.kt`: kembali seperti v430.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 431: percobaan sementara, latar lembar bawah polos

- `SkeuomorphicComponents.kt`: hiasan latar lembar bawah dimatikan lewat `SHEET_DECOR_ENABLED = false`. Kartu, dialog, dan slider tetap.
- Tujuan: membandingkan waktu GPU saat slider digeser. Bukan perubahan tampilan permanen.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 430: kartu di lembar bawah tidak lagi memakai layer luring

- Dasar: log 22 Des 07:45, geser slider di lembar bawah 89% frame > 16,7 ms (GPU p50 15,1 ms).
- `SkeuomorphicComponents.kt`: di dalam sheet, kartu tema berornamen memakai klip biasa. Ini percobaan atas satu dugaan penyebab.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 429: spektrum tidak digambar ulang saat datanya tidak berubah

- `BoosterViewModel.kt`: level spektrum ditulis ke state hanya bila isinya berbeda.
- Hanya satu kemungkinan penyumbang gambar saat diam (log 22 Des 06:43); belum dibuktikan lewat log baru.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 428: data frame dipisah per jendela, tombol hapus preset 48 dp

- `DebugLogExporter.kt`: bagian "frame UI" menambah baris "jendela utama" dan "lembar bawah/dialog".
- `SkeuomorphicComponents.kt`: perekam sheet/dialog menandai frame-nya; pil berikon akhiran tanpa padding vertikal/akhir tambahan.
- `BoosterScreen.kt`: area sentuh hapus preset 32 -> 48 dp (ikon tetap 16 dp). Pil preset buatan sendiri jadi setinggi 48 dp.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 427: perapian interaksi kecil di layar utama

- `BoosterScreen.kt`: judul dan subjudul membungkus, tidak lagi dipotong "...".
- Tombol hapus preset buatan sendiri: area sentuh 16 -> 32 dp (ikon tetap 16 dp; belum 48 dp agar pil tidak membesar jauh).
- Tombol hapus preset dan judul Equalizer yang bisa dibuka-tutup diberi peran tombol untuk pembaca layar.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 426: Log Debug kini merekam frame di lembar bawah dan dialog

Sebelumnya bagian frame pada Log Debug hanya memantau layar utama, sehingga gesekan slider di lembar bawah tidak terekam. Tampilan dan perilaku tidak berubah.

- `SkeuomorphicComponents.kt`: perekam frame dipasang di jendela `SkeuBottomSheet` dan `SkeuAlertDialog`; sentuhan di sheet ikut ditandai.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 425: saklar "Sembunyikan dari Recents"

Di Pengaturan tab pertama kini ada saklar untuk memilih apakah Boomly disembunyikan dari daftar aplikasi terbaru selagi aktif. Bawaannya menyala, sama seperti perilaku sebelumnya.

- `PrefsHelper.kt`: kunci `hide_from_recents`.
- `AudioEnhancerService.kt`: `syncExcludeFromRecents` mengikuti saklar.
- `SettingsScreen.kt` + strings ID/EN: saklar, berlaku langsung.
- `PrefsHelperTest.kt`: +1 tes.
- NOT VERIFIED (kompilasi/CI/HP).

## Batch 424: bilah tab tidak ikut digambar ulang tanpa perlu

Perapian anti-jank pada bilah tab layar utama dan Pengaturan. Tampilan dan perilaku tidak berubah.

- `SkeuomorphicComponents.kt`: label bilah tab memakai tipe stabil `SkeuTabLabels` `@Immutable`.
- `BoosterScreen.kt`: label dan lambda pilih tab di-`remember`.
- `SettingsScreen.kt`: label dibungkus tipe yang sama.
- Dasar: CI run 219 (B423) semua hijau. NOT VERIFIED (kompilasi/CI/HP; dampak fps belum diukur).

## Batch 423: kurva EQ tidak ikut digambar ulang tanpa perlu

Perapian anti-jank pada kurva Equalizer. Tampilan dan perilaku tidak berubah.

- `EqCurveEditor.kt`: parameter `List` mentah diganti tipe stabil (`EqBandFrequencies` `@Immutable`, `SnapshotStateList<Short>`) agar composable bisa di-skip.
- `BoosterScreen.kt`: pemanggil membungkus frekuensi dengan `remember`.
- Dasar: CI run 218 (B422) semua hijau. NOT VERIFIED (kompilasi/CI/HP; dampak fps belum diukur).

## Batch 422: perbaikan temuan CI run 217 (B421)

Laporan run 217 (B421, mencakup B413-B421): ArchUnit 12/0, SpotBugs 0, detekt 0, detekt typed 0, kompilator 0 semuanya lulus; temuan hanya 2 warning lint dan 2 tes gagal (472/474), semuanya dari B421.

- Tes `KontrolNavigationTest.destination replaces the main content and back returns to the hub`: cabang `TAMPILAN_PAGE_AURORA` menyela rantai `else if` halaman utama. Cabang kini di awal `TampilanDestination()` (`AuroraPhaseDestination()` lalu `return`); rantai utama persis seperti sebelumnya.
- Tes `SpaceBackdropTest.every depth theme carries its own knob decor...` (9 vs 8): `buildBorealSkeuTokens` menyalin dgn `knobDecor = phasedKnob` (bukan profil kedalaman ke-9); tes mengecualikan `phasedKnob`. Tes `BorealPhaseMaskTest` disesuaikan dgn letak cabang baru.
- Lint `PluralsCandidate` ID+EN: `aurora_phase_nav_multi` kini `<plurals>` (ID one/other sama; EN one/other) dan dipakai lewat `pluralStringResource`.
- Tanpa perubahan perilaku untuk pengguna.
- NOT VERIFIED (CI; sintaks `kotlinc` bersih).

## Batch 421: pilihan manual fase warna Aurora Borealis (kunci 1 fase atau beberapa)

Permintaan user: "Bisalah di tab bagian gaya tema Aurora Borealis dikasih hub khusus kalau mau lock-in manual 1/lebih phase warna tertentu".

- `BoosterViewModel.kt`: `BorealPhaseMask` (murni; bitmask 4 bit: `normalize`, `contains`, `count`, `first`, `toggle` yang menolak mematikan fase terakhir, `next` yang melompati fase mati); `auroraPhaseMask` (dimuat dari prefs) + `toggleAuroraPhase(phase)` (simpan ke prefs, fase yang baru dinyalakan langsung dipratinjau); `onUiStarted` maju ke fase TERPILIH berikutnya (1 fase = terkunci), start dingin dan kunci Reduced Motion = fase terpilih pertama (default tetap Fase 0).
- `PrefsHelper.kt`: `getAuroraPhaseMask`/`setAuroraPhaseMask` (kunci `aurora_phase_mask`, default semua fase, dinormalkan saat baca dan tulis).
- `BoosterScreen.kt`: ubin hub ke-3 "Fase warna Aurora" HANYA saat tema Aurora Borealis (padat; ringkasan "Berganti di 4 fase" / "Berganti di n fase" / "Terkunci: nama"; ikon berwarna fase aktif); halaman tujuan `TAMPILAN_PAGE_AURORA` (`AuroraPhaseDestination`): penjelasan singkat + 4 ubin fase bersakelar berwarna fasenya; parameter baru `auroraPhaseMask`, `auroraPhase`, `onAuroraPhaseToggle`.
- `MainActivity.kt`: meneruskan state dan callback ke layar. strings ID+EN (nama fase `translatable="false"`).
- Tes: `BorealPhaseMaskTest.kt` baru (9 tes: normalisasi, bit, toggle, next, prefs, ViewModel, hub hanya Aurora + tujuan, string); `BorealPhaseTest.kt` dan `TampilanNavigationTest.kt` disesuaikan (hub 3 ubin padat).
- Tinggi hub Tampilan: 3 ubin padat tetap di bawah tab Izin (4 ubin padat) yang terbukti muat di HP user.
- Alasan 5 berkas kode: kontrak data baru (pref + state ViewModel + parameter layar).
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih).

## Batch 420: Aurora Borealis Fase 5 — siklus 4 fase warna TANPA timer

Arahan user: "Next Option 3 tanpa timer" (lalu "Segera"). Spesifikasi meminta ganti fase tiap 20 dtk; guard proyek melarang timer/polling/animasi tema, jadi fase maju SATU langkah tiap UI terlihat lagi (event-driven).

- `Theme.kt`: `BorealPhaseCycle` (`COUNT = 4`, `next`, `isLocked`); `BorealPhaseAccents` = 4 palet spesifikasi bagian 2B (Boreal Emerald, Glacial Cyan, Cosmic Violet, Solar Magenta); `borealSkeuTokensFor(phase)` (glow, garis tepi kartu, ornamen HUD, motif knob via `copy`) dan `borealColorsFor(phase)` (primary/secondary/tertiary, wadah gelap berbasis aksen, `surfaceTint`); 4 set dibuat SEKALI saat startup, fase 0 = objek lama apa adanya (nol regresi tampilan awal); `AudioEnhancerTheme(auroraPhase)` membaca fase hanya untuk Aurora Borealis (tema lain selalu 0, tak rekomposisi).
- `ReliefEngine.kt`: `reliefTokensFor(style, auroraPhase = 0)` dan `rememberReliefTokens(style, auroraPhase)`; aksen relief Aurora = `active-1` fase aktif.
- `BoosterViewModel.kt`: `auroraPhase` + `onUiStopped(changingConfigurations)` (rotasi bukan "terlihat lagi") + `onUiStarted(phaseLocked)`; start dingin = Fase 0; terkunci Fase 0 bila terkunci.
- `MainActivity.kt`: `auroraPhase = viewModel.auroraPhase` ke tema; `onStart`/`onStop` memanggil ViewModel; `auroraPhaseLocked()` = `ANIMATOR_DURATION_SCALE == 0` atau hemat baterai (Reduced Motion spesifikasi).
- Tes: `BorealPhaseTest.kt` baru (5 tes: putaran fase, kunci, palet persis spesifikasi + fase 0 identik, pengkabelan tema/relief/Activity, larangan timer/polling/animasi); `ReliefEngineTest.kt` dan `SpaceBackdropTest.kt` disesuaikan (kabel `borealColorsFor(phase)`/`borealSkeuTokensFor(phase)`, hitungan `ornament =` jadi 3).
- Tetap konstan di semua fase: permukaan, teks, error, kanvas ramai (kisi + bintang), glyph. Biaya: frame pertama tiap pergantian fase memanggang ulang pelat kartu yang terlihat (LRU 32 MB menahan ke-4 set).
- Alasan 4 berkas kode: kontrak tema baru (`auroraPhase`) melintasi Activity -> ViewModel -> Theme -> Relief.
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih).

## Batch 419: Aurora Borealis Fase 4 selesai — penanda item `✦` Sorotan, `⬡` Modul, `❖` Sekunder

Arahan user: "2" (sisa Fase 4 dengan usul saya). Semua hanya tema HUD (Aurora Borealis) dan memakai slot yang sama dengan elemen lama = 0 dp tinggi/lebar tambahan (pelajaran B415/B416).

- `BoosterScreen.kt`: (a) `UpdateBannerIcon` menggantikan ikon `SystemUpdate` 18 dp di banner update dengan `✦` (`Paint.hasGlyph` sekali; tanpa glyph = ikon lama); (b) `BorealHexShape` (`GenericShape` level atas, dibuat sekali) = bentuk lencana ikon `KontrolNavTile` di tema HUD, kotak lencana 40/52 dp SAMA, tema lain tetap kotak membulat; (c) glyph `▸` (B418) dan `✦` diberi `clearAndSetSemantics` agar TalkBack tak membacanya. Impor `GenericShape`, `Shape`, `clearAndSetSemantics`.
- `SkeuomorphicComponents.kt`: `borealSecondaryPrefix()` = `❖ ` bila HUD + glyph ada, selain itu string kosong.
- `PermissionDashboard.kt`: deskripsi `PermissionRow` (layar tujuan Izin, bisa digulir) diawali `borealSecondaryPrefix()`; tema lain persis seperti sebelumnya.
- `SpaceBackdropTest.kt` +1 tes (HUD saja, slot sama, fallback, segi enam 1 moveTo + 5 lineTo, awalan kosong di tema lain, dipakai di tempatnya, tanpa animasi/ellipsis, glyph dekoratif).
- Alasan 4 berkas: satu paket penanda item (3 penanda tersebar di 3 berkas kode utama + tes).
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih). Aurora Fase 4 selesai; Fase 5 (siklus warna) butuh keputusan user.

## Batch 418: Aurora Borealis Fase 4 — penanda item `▸` (Aksi) di ubin navigasi hub

Arahan user: "Next". Penempatan dipilih yang TIDAK mengubah ukuran apa pun (pelajaran B415/B416): panah ubin navigasi diganti glyph di slot yang sama.

- `BoosterScreen.kt`: `NavTileChevron` (private) dipanggil `KontrolNavTile`. Tema HUD (Aurora Borealis) dan font HP punya glyph (`Paint.hasGlyph("▸")`, diperiksa sekali per tema lewat `remember(hud)`) -> `▸` 20 sp tebal sewarna aksen ubin di `Box` 24 dp (28 dp non-padat), slot SAMA dgn ikon lama = 0 dp tinggi/lebar tambahan. Selain itu = ikon `KeyboardArrowRight` lama (tanpa pengganti ASCII, tanpa risiko tofu). Ubin sakelar (`trailing`) tak berubah. Berlaku di semua hub yang memakai `KontrolNavTile` (Kontrol, Tampilan, Bantuan, Izin, Pengaturan Data).
- `SpaceBackdropTest.kt` +1 tes (hanya HUD, slot sama, fallback ikon, 1 baris, tanpa animasi/ellipsis; ikon panah tak lagi di badan ubin).
- Sisa Fase 4: `❖` Sekunder, `✦` Sorotan, `⬡` Modul (butuh keputusan penempatan). Fase 5 butuh keputusan user.
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih).

## Batch 417: Aurora Borealis Fase 4 — lencana sudut `「 ✦ POLAR-DARK // v2.0 」`

Arahan user: "Udah gak kliping. Next" (B416 terbukti di HP; lanjut item tak-terblokir berikutnya). Setelah pelajaran B415/B416, penempatan dipilih yang TIDAK menambah tinggi layar.

- `BoosterScreen.kt`: `AuroraGlyphBadge` (internal) = lencana sudut statis rata kanan, 1 baris (`maxLines = 1`, `softWrap = false`), hanya tema HUD (Aurora Borealis). Probe tofu TERPISAH `AURORA_BADGE_PROBE` (`「`, `」`, `✦`) lewat `Paint.hasGlyph`; bila hilang, pengganti ASCII `[ * POLAR-DARK // v2.0 ]`. Teks memakai escape `\u002F` untuk "//" supaya tes penjaga yang membuang komentar `//` per baris tak memotongnya. Impor `TextAlign` ditambah.
- `SettingsScreen.kt`: satu pemanggilan di baris judul Pengaturan yang sudah ada (`Modifier.weight(1f).padding(start = 8.dp)`) = 0 dp tinggi tambahan. Tema lain: tanpa gambar dan tanpa tata letak.
- `SpaceBackdropTest.kt` +1 tes (hanya HUD, tanpa animasi/ellipsis, 1 baris, probe `「 」`, pengganti ASCII, escape `//`, satu pemanggilan di baris judul).
- Sisa Fase 4: penanda item `❖ ✦ ▸ ⬡` (butuh probe glyph baru untuk `▸` dan `⬡`). Fase 5 tetap butuh keputusan user.
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih).

## Batch 416: koreksi hub/ubin kebesaran — kliping dan gulir vertikal di mode tab horizontal

Keluhan user (video HP, tema Aurora Borealis): "Ubin/hub kebesaran sampai kliping dan bisa scrolling vertikal!!". Akar yang terbaca dari video: tinggi di atas bilah tab (header + toggle + status + visualizer) ditambah ubin melebihi layar 812 dp; pembatas ramai B415 menambah ±35 dp (teks 16 dp + dua jarak), dan ubin sakelar "Warna ikut wallpaper" membungkus judul 2 baris + deskripsi 4 baris (±142 dp).

- `BoosterScreen.kt`: `AuroraGlyphDivider` kini hanya `if (!useHorizontalLayout)` (mode gulir vertikal default, yang memang menggulir); mode tab horizontal (viewport-fit) tanpa pembatas. `TampilanHub`: kedua ubin `compact = true` (judul 14 sp, padding 8 dp, lencana 40 dp) dan jarak ubin 12 -> 6 dp, sama dgn tab Bantuan/Izin.
- `SpaceBackdropTest.kt` +asersi (divider tak dipakai di mode tab horizontal); `TampilanNavigationTest.kt` +1 tes (ubin padat + jarak 6 dp).
- Tanpa string baru, tanpa perubahan layanan/izin. Tema lain tak terpengaruh oleh perubahan divider (sudah tak menggambar apa pun).
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih). Bila tab masih meluap di HP: kandidat berikutnya = ringkas header/visualizer di mode tab (bukan gulir internal tab).

## Batch 415: Aurora Borealis Fase 4 — pembatas ramai (pemisah antar-grup di layar utama)

Arahan user: "Segera" (lanjut item tak-terblokir berikutnya di RESUME POINT: Aurora Fase 4). Penempatan memakai usul PROJECT_STATE (pemisah antar-grup di layar utama).

- `BoosterScreen.kt`: `AuroraGlyphDivider` (internal) = 9 glyph `◈ ❖ ✦ ❖ ◈ ❖ ✦ ❖ ◈` dipisah 8 hairline gradasi (terang selalu mendekati `❖`), dari pola spesifikasi 13 glyph yang dipersingkat agar muat di layar sempit; hanya tema HUD (Aurora Borealis), statis, `softWrap = false`, pengganti ASCII `o + *` bila font tak punya glyph. Glyph SAMA dgn `AURORA_GLYPH_PROBE` (tak ada risiko tofu baru). Dipanggil SEKALI di layar utama tepat sebelum kartu spektrum visualizer.
- `SpaceBackdropTest.kt`: tes kit glyph mencakup divider (hanya HUD, tanpa animasi/ellipsis, pengganti ASCII) + asersi penempatan (sebelum kartu visualizer, satu pemanggilan) + semua glyph pola ada di probe tofu.
- Tema lain: 0 perubahan (komposabel keluar lebih awal, tanpa tata letak). Tanpa timer/animasi.
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih).

## Batch 414: fase "Memasang update…" punya umpan balik — tombol pasang tak lagi diam membatu

Keluhan user (bersama laporan Uji mesin B413: semua PASS, `SHIZUKU uid=2000 bind=ok dispatch=ok`, jadi jalur pasang senyap Shizuku sehat): "Kenapa button silent install itu gak ada efek responsif nya/diam membatu. Tahu-tahu udah ke-update aja!!".

- Penyebab (terbaca dari kode): fase memasang tak punya state. "Pasang Sekarang" (`reinstallDownloadedUpdate`) tak mengubah apa pun di layar; "Unduh & Pasang" dengan APK dari cache tertahan di "Mengunduh update… 0%" selama `pm install`; ripple tombol banner sengaja mati dan tak ada getaran; lalu sistem mengganti aplikasi tanpa tanda.
- `BoosterViewModel.kt`: state baru `updateInstalling`, dinyalakan SINKRON di awal `installUpdateApk` dan dilepas di `finally` (isi lama pindah ke `installUpdateApkNow`, perilaku sama); `downloadAndInstallUpdate` melepas progres unduhan sebelum memasang; ketukan ganda saat memasang diabaikan (kedua tombol).
- `BoosterScreen.kt` (`UpdateBanner`): parameter `installing`; tombol disembunyikan saat unduh/pasang, bilah tak-tentu + "Memasang update… Boomly akan dimulai ulang sendiri setelah selesai."; getaran saat diketuk.
- `SettingsScreen.kt`: tombol nonaktif + indikator + "Memasang update…" saat memasang; getaran saat diketuk.
- `MainActivity.kt`: meneruskan `viewModel.updateInstalling` ke dua layar. strings ID+EN: `update_installing_button`, `update_installing_label`.
- `UpdateCheckPolicyTest.kt` +1 tes penjaga (state, finally, progres dilepas sebelum memasang, banner, Pengaturan, MainActivity, string). Tes `ShizukuInstallerTest` (teks `viewModelScope.launch { installUpdateApk(file) }`) tetap valid.
- Alasan 5 berkas: kontrak UI (state baru melintasi ViewModel -> MainActivity -> 2 layar). `ShizukuInstaller.kt` dan jalur pemasangan TIDAK diubah.
- NOT VERIFIED (CI/HP; sintaks `kotlinc` bersih).

## Batch 413: Uji mesin diperluas — pembuatan efek nyata + uji layanan Shizuku (14 uji)

Permintaan user: pilihan 1 dari RESUME POINT ("Option 1 dikerjakan") setelah laporan CI run 208 (B412) hijau semua (ArchUnit 12/0, SpotBugs 0, detekt 0, detekt typed 0, lint 0 isu, tes 453/453, kompilator 0).

- `EngineProbe.kt`: `EngineProbeId` +`EFFECTS_LIVE`, +`SHIZUKU` (urutan: setelah `EFFECTS`).
  - `EFFECTS_LIVE`: membuat Equalizer, BassBoost, Virtualizer, LoudnessEnhancer (dan DynamicsProcessing bila API >= 28) di sesi dari `AudioManager.generateAudioSessionId()` (bukan sesi 0, bukan sesi pemutar) dengan prioritas 0 (`LIVE_PRIORITY`), memeriksa `hasControl()`, tak pernah menyalakan, SELALU `release()` di `finally`. Gagal membuat = WARN `failed=<JENIS>:<galat>` (dukungan perangkat); `LinkageError` = FAIL.
  - `SHIZUKU`: tak memicu dialog. Binder mati / izin Shizuku belum ada = WARN. Bila siap: ikat `ShizukuGrantService` dgn tag SENDIRI `boomly-engine-probe` + akhiran proses `probe` (proses terpisah dari izin DUMP/pasang senyap), tunggu sambungan <= `CONNECT_TIMEOUT_MS`, cek `uid` ∈ {2000, 0}, `pingBinder()`, lalu kirim `CODE_GRANT` dgn token antarmuka SALAH (`WRONG_TOKEN`): layanan harus menolak dgn `SecurityException` dari `enforceInterface` SEBELUM `pm grant` jalan (terbukti kelas layanan dibuat lewat nama, `onTransact` menerima transaksi, dan tak ada perintah dijalankan). Dilepas `unbindUserService(..., remove=true)` di `finally`.
  - `isShellUid(uid)` (JVM murni, dites).
- `PermissionDashboard.kt`: pemetaan judul 2 id baru; halaman Uji mesin kini `Dispatchers.IO` (uji Shizuku menunggu sambungan sampai 8 dtk).
- `strings.xml` ID+EN: `engine_probe_effects_live`, `engine_probe_shizuku`; `engine_probe_intro` disesuaikan.
- `EngineProbeTest.kt`: tes "read only" diganti tes yang tetap menjaga prefs pengguna; +3 tes (efek hidup: sesi kosong/prioritas 0/tak dinyalakan/dilepas; uji Shizuku: tag sendiri, hanya `CODE_GRANT` + token salah, tak memakai REVOKE/INSTALL/COMPILE/DESTROY/requestPermission, `WRONG_TOKEN != DESCRIPTOR`; `isShellUid`); tes judul/string otomatis mencakup 2 id baru; tes halaman memeriksa `Dispatchers.IO`.
- Alasan 4 berkas: dua `EngineProbeId` baru WAJIB punya judul, pemetaan, string ID+EN, dan tes (kontrak dijaga tes). Layanan shell (`ShizukuGrant.kt`), `SERVICE_VERSION` (3), dan `proguard-rules.pro` TIDAK diubah.
- NOT VERIFIED (kompilasi/CI/HP; sandbox tanpa `kotlinc`/Gradle).

## Batch 412: hilangkan 2 warning lint terakhir (`PluralsCandidate`) — laporan CI jadi ✅ semua

Laporan run 207 (B411): label ✅/❌ tampil; semua ✅ (ArchUnit 12/0, SpotBugs 0, detekt 0, detekt typed 0, tes 453/453, kompilator 0) KECUALI `lintDebug: ❌ 2 isu (0 error, 2 warning)` = string "%d preset(s)".

- `kontrol_nav_presets_count` (ID+EN) dijadikan `<plurals>` (EN: "1 preset ready" / "N presets ready"; ID: "N preset siap pakai" untuk one/other) dan pemakainya di `BoosterScreen.kt` (subjudul ubin Preset Cepat) diganti `pluralStringResource(R.plurals.kontrol_nav_presets_count, n, n)`. Teks yang tampil sama kecuali EN "1 preset ready" (dulu "1 presets ready").
- Alasan: target proyek lint 0 isu; tanpa perubahan perilaku lain. Tes `KontrolNavigationTest` tak berubah (mencari `name="kontrol_nav_presets_count"`, tetap ada).
- NOT VERIFIED (CI).

## Batch 411: laporan CI diberi label ✅/❌ (bukan hanya LULUS/GAGAL)

Permintaan user (bersama laporan run 206): "Sekaligus beri label ✅/❌ dibanding hanya LULUS/GAGAL doang!!".

- `.github/scripts/build-report.sh` (hanya skrip laporan; workflow tidak disentuh): baris RINGKASAN sekarang `✅ LULUS (...)` bila 0 temuan dan `❌ ...` bila ada temuan/gagal: detekt, detekt typed, ArchUnit (`❌ N PELANGGARAN`), SpotBugs, lintDebug (`❌ N isu`; warning pun dihitung karena target proyek = 0), tes unit (`❌ GAGAL`), peringatan kompilator Kotlin. `NOT VERIFIED` diberi `❔` (alat tak jalan / laporan tak ada; BUKAN berarti bersih). Kata LULUS/GAGAL/NOT VERIFIED dipertahankan, hanya ditambah ikon. `bash -n` lolos; tak ada skrip/tes lain yang membaca baris ringkasan itu.
- Hasil laporan run 206 (B410): ArchUnit 12/0, SpotBugs 0, detekt 0, detekt typed 0, tes 453/453, peringatan kompilator 0; sisa HANYA 2 warning lint `PluralsCandidate` lama ("%d preset(s)" di `strings.xml`). Error API 28, `NullableToStringCall`, dan `Name shadowed` B410 terbukti hilang.
- Tanpa perubahan kode aplikasi. NOT VERIFIED (label baru baru terlihat di laporan run berikutnya).

## Batch 410: perbaikan temuan CI run 205 (B409) — error lint API 28, 2 temuan detekt typed, 1 peringatan kompilator

CI run 205 (B409): ArchUnit 12/0, SpotBugs 0, detekt 0, **tes unit 453/453 lulus** (3 tes merah B405 sudah hijau). Sisa temuan semuanya dari berkas B406/B408:

- **lint Error** (`EngineProbe.kt`): `AudioEffect.EFFECT_TYPE_DYNAMICS_PROCESSING` butuh API 28 sedangkan `minSdk` = 24 (asumsi saya sebelumnya salah). Uji efek sekarang memeriksa tipe itu hanya bila `SDK_INT >= P`; di perangkat lebih lama daftar yang diperiksa 4 efek (bukan 5).
- **detekt typed** 2x `NullableToStringCall` (`EngineProbe.kt:53`): pesan galat `eq` memakai `${expected ?: "null"}` / `${actual ?: "null"}`.
- **Peringatan kompilator** `Name shadowed: edge` (`SkeuomorphicComponents.kt:1223`): kuas garis tepi knob B406 diganti nama `edgeBrush`.
- Tidak diubah: 2 `PluralsCandidate` lama (string "%d preset(s)").
- Alasan 2 berkas: batch khusus perbaikan CI. NOT VERIFIED (CI).

## Batch 409: perbaikan temuan CI run 201 (B405) — 3 tes merah, 1 import, 2 string tak terpakai

Hasil laporan CI run 201: ArchUnit 12/0, SpotBugs 0, detekt 0, tes unit 441/444, detekt typed 1, lint 4 warning. Batch ini hanya membersihkan temuan (tanpa fitur baru, tanpa perubahan perilaku).

- **3 tes merah** (`BantuanNavigationTest`, `KontrolNavigationTest`, `TampilanNavigationTest`): mencari `private fun KontrolNavTile(` padahal sejak B403 fungsi itu `internal` (dipakai lintas berkas); penanda diganti `internal fun KontrolNavTile(`.
- **detekt typed**: hapus import `automirrored.filled.ArrowForward` tak terpakai di `BoosterScreen.kt`.
- **lint UnusedResources**: hapus string `perm_dash_title` dan `perm_dash_overall_ready` (ID+EN), sisa hub Izin lama sebelum B402.
- Tidak diubah: 2 warning `PluralsCandidate` lama (satu di `strings.xml:381`, string berisi "%d preset"; mengubahnya = ganti pemakai ke `pluralStringResource`, di luar lingkup batch bersih-bersih).
- Alasan 5 berkas: batch khusus perbaikan CI (presedan B383/B392) = 3 tes + `BoosterScreen.kt` + string ID/EN.
- NOT VERIFIED (CI). Perubahan hanya penghapusan/penggantian teks, tanpa logika.

## Batch 408: tab Izin — hub ke menu "Uji mesin (R8)" (instrumentasi mekanisme mesin saat R8 shrinking aktif)

Permintaan user: "Tambahkan di tab izin. Hub yang mengarah ke menu khusus instrumentasi engine app, untuk menguji apakah ada kecacatan mekanisme saat R8 shrinking diaktifkan".

- **Ubin ke-4** di hub tab Izin (`PermissionDashboard.kt`, `IZIN_PAGE_ENGINE = 4`) membuka halaman penuh Uji mesin (judul di `BoosterScreen.kt`). Tombol "Jalankan uji" memanggil `EngineProbe.runAll` di `Dispatchers.Default`; hasil = ringkasan (lulus/gagal/peringatan) + satu baris per uji (judul, detail netral bahasa, status) + tombol "Salin laporan" (teks siap tempel).
- **12 uji** (`EngineProbe.kt`, baru): mode R8 (nama dikaburkan atau tidak; WARN bila tidak, karena hasil tak mewakili rilis), komponen manifest (semua Activity/Service/Receiver/Provider bisa dimuat lewat nama), kelas yang dicari lewat nama (ShizukuGrantService, ScheduleWorker, ServiceWatchdogWorker: nama runtime = nama sumber), konstruktor refleksi (layanan Shizuku, Worker, ViewModel), nilai emas hitungan mesin (label frekuensi/posisi, kurva kompresor+kejernihan, pembatas gain+bypass idle, jadwal), baca-tulis penyimpanan (berkas prefs sementara, dihapus lagi), efek audio sistem, status mesin, sumber daya.
- Hanya MEMBACA: tak menyentuh service, efek aktif, atau pengaturan pengguna.
- **Tes**: `EngineProbeTest` baru (6 tes: nilai emas lolos di build tanpa R8, mode WARN, ringkasan+format laporan, judul dua bahasa+pemetaan, hanya-baca, thread+keep rule) dan `IzinNavigationTest` diperbarui (hub 4 ubin padat, konstanta halaman).
- Alasan 5 berkas kode: fitur baru (berkas probe + tesnya) + kontrak halaman Izin berubah (`IZIN_PAGE_ENGINE`) + judul di `BoosterScreen.kt`; resource: 22 string ID+EN.
- NOT VERIFIED (kompilasi/CI/HP). Sintaks `kotlinc` 1.9.25: tanpa galat sintaks; galat sisa = tipe Android/Compose tak ter-resolve tanpa classpath.

## Batch 407: pulihkan tab yang terakhir diakses (layar utama + Pengaturan)

Permintaan user: "tambahkan mekanisme pulihkan tab yang terakhir diakses".

- **Penyimpanan** (`PrefsHelper.kt`): dua key baru, `last_main_tab` (tab layar utama: Kontrol/Tampilan/Bantuan/Izin) dan `last_settings_tab` (tab Pengaturan: Aplikasi/Waktu/Audio/Data), dengan getter/setter `getLastMainTab`/`setLastMainTab`/`getLastSettingsTab`/`setLastSettingsTab`. Nilai absen atau di luar `0..lastIndex` (mis. jumlah tab berubah di versi baru) dibaca sebagai tab pertama, indeks negatif ditulis 0.
- **Layar utama** (`BoosterScreen.kt`): `selectedTabIndex` dimulai dari tab tersimpan; `rememberSaveable` tetap menang saat rotasi/proses dipulihkan sistem. Setiap perubahan tab ditulis di `Dispatchers.IO` lewat `LaunchedEffect`. Tampak di mode tab horizontal (mode vertikal menampilkan keempat halaman berurutan, tak ada tab terpilih).
- **Pengaturan** (`SettingsScreen.kt`): `settingsTab` dimulai dari tab tersimpan dengan pola yang sama.
- Halaman DI DALAM tab (ubin Kontrol/Tampilan/Bantuan/Izin/Data) sengaja tidak dipulihkan: tab terpulihkan selalu mulai dari ubin navigasinya (perilaku B399-B404 tak berubah). Tombol Kembali, gestur geser tab, dan intent pintasan/widget tidak diubah.
- **Tes** +3 di `PrefsHelperTest` (Robolectric): default tab pertama, round-trip dua key mandiri, nilai di luar rentang jatuh ke tab pertama.
- Alasan 4 berkas kode: kontrak data `PrefsHelper` bertambah dua key + dua layar pemakai + tes.
- NOT VERIFIED (kompilasi/CI/HP). Sintaks `kotlinc` 1.9.25 dibandingkan baseline v406: tak ada galat sintaks baru.

## Batch 406: siluet knob dipertajam — garis tepi terang, wajah lebih terang dari latar, ukiran lebih pekat, bentuk lebih ekstrem

Laporan user (setelah B405): "Siluet nya kurang tajam/menyatu dengan background gelap. Tuning lagi sampai mentok!!".

- **Garis tepi (keyline)** di semua knob berkedalaman: kontur bentuk knob digaris 1,5 dp (thumb 1,2 dp), terang `rimLight` 98 % di sisi cahaya kiri-atas, memudar ke aksen tema di kanan-bawah (kuas gradien dibuat sekali di cache gambar). Berlaku juga bagi knob tanpa motif gambar (tombol daya Cosmic Orange).
- **Lapisan wajah**: kilau vertikal `rimLight` (alpha 17-20 % di atas, 3 % di bawah) mengisi bentuk knob supaya wajahnya lebih terang daripada latar gelap.
- **Ukiran lebih pekat**: alur gelap `rimShade` 55 -> 85 %, bibir terang `rimLight` 20 -> 36 %, garis dasar 1 -> 1,25 dp; alpha aksen tiap tema dinaikkan ke 85-98 % (Glass 90, Aurora 98, Neumo 98, Studio 90, Serene 98, Old Money 85, Cosmic Orange 90, Borealis 98).
- **Bentuk lebih ekstrem** (`Theme.kt`): Aurora Glass alas 6 -> 2 %; Studio D sisi rata 8 -> 3 %; Old Money lencana potong 14/36 -> 20/44 %; Cosmic Orange ekor komet 8 -> 3 %; Borealis potong 26 -> 34 %. Paku bahu Old Money digeser (14, 12,5 dp) agar tak menyentuh bingkai.
- Lapis gambar per knob sekarang <= 6 `drawPath` (2 siluet + motif), semua statis dari array tetap; tanpa animasi/layer/blur. Berkas tes tidak diubah (penjaga B405 tetap berlaku).
- NOT VERIFIED (kompilasi/CI/HP). Sintaks `kotlinc` 1.9.25 dibandingkan baseline v404: tak ada galat sintaks baru.

## Batch 405: knob tiap tema dirombak — siluet unik + motif ukiran di dalam (tak lagi bentuk polos yang hampa)

Permintaan user: "redesign bentuk knob dari masing-masing tema agar tidak generik & hampa!!". Dulu knob hanya bentuk dasar + titik/ikon di tengah, dan beberapa tema mirip (Cosmic Orange dan Serene sama-sama potong-sudut; Old Money dan Aurora Borealis nyaris persegi).

- **Siluet baru** (`Theme.kt`): Aurora Glass = jendela lengkung (50 % atas, alas 6 %); Studio Equalizer = tutup fader "D"; Old Money = lencana/perisai (bahu terpotong, bawah meruncing); Cosmic Orange = komet/tetesan (satu ekor lancip ke kanan-bawah); Aurora Borealis = pelat instrumen (kiri-atas dan kanan-bawah terpotong). Midnight Glass (lingkaran), Neumorphism (daun 32/6) dan Serene (oktagon) tetap.
- **Motif ukiran per tema** (`DepthStyle.knobDecor`, `DepthKnobDecor`/`DepthKnobMotif` baru): Glass = manik kaca (cincin cekung + kilau sabit), Aurora = lengkung dalam + batu kunci, Neumorphism = tulang daun + urat cabang, Studio = alur genggam fader + garis tepi muka modul, Serene = bezel oktagon dalam + 4 paku mata angin, Old Money = bingkai lencana + 2 paku gading + belah ketupat, Cosmic Orange = cincin orbit + satelit di thumb (tombol daya tetap memakai orbit ornamen B349), Aurora Borealis = siku HUD sian + 4 tanda silang zamrud.
- **Gambar** (`SkeuomorphicComponents.kt`): `depthKnobMotif` membangun geometri SEKALI di cache gambar (`buildKnobMotif`); fase gambar hanya mengulang <= 4 lapis `drawPath` dari array tetap (garis ukir = lapis gelap `rimShade` + bibir terang `rimLight` bergeser 0,8 dp). Tanpa animasi, layer luring, blur, atau alokasi per frame. Tombol daya 64 dp memakai motif penuh (di dalam isi `reliefPush`, ikut bergeser saat ditekan, di belakang ikon); thumb slider 22 dp memakai versi ringkas (tengah dikosongkan untuk titik aksen fitur); thumb switch 16 dp tetap polos.
- **Tes** baru 1 (`SpaceBackdropTest`): 8 dekor = 8 motif berbeda, dekor di atas profil pemakainya, bentuk Space/Old Money/Borealis tak kembali ke bentuk lama, motif dibangun di blok cache dan statis, urutan terhadap `reliefPush`/`reliefRaised`.
- Alasan >2 berkas kode: kontrak data `DepthStyle` bertambah satu field (`Theme.kt`) + penggambaran (`SkeuomorphicComponents.kt`) + tes penjaga.
- NOT VERIFIED (kompilasi/CI/HP). Sintaks kedua berkas dicek `kotlinc` 1.9.25: tak ada galat sintaks baru dibanding v404 (galat sisa = referensi Compose/Android tak ter-resolve tanpa classpath).

## Batch 404: tab Data di Pengaturan tanpa gulir vertikal — 3 ubin padat ke halaman Cadangkan Preset, Log Debug, dan Statistik

Permintaan user ("Next: tab data" + video HP v403): tab Izin dan Bantuan sudah cocok; tab Data Pengaturan masih 3 kartu tertumpuk yang digulir.

- **Tab Data** kini hub 3 ubin `KontrolNavTile(compact = true)`: Cadangkan Preset, Log Debug, Statistik Pemakaian (ringkasan statistik = total waktu aktif + jumlah dinyalakan, dari state yang sama).
- **Halaman penuh** per ubin (`dataPage`, `rememberSaveable`): judul bagian + kartu lama dipindah UTUH (ekspor/impor preset + status, ekspor log debug + status, statistik + reset). Launcher dan state tetap di tingkat tab, jadi tahan rotasi dan tak berubah perilakunya. Kembali (sistem atau panah judul) menutup halaman dulu; pindah tab mereset halaman.
- **Gulir tab Pengaturan** `verticalScroll(tabScroll, enabled = tabScroll.maxValue > 0)`: hidup hanya bila isi melebihi layar (jaring pengaman), tanpa efek regang saat isi muat. Isi tab Aplikasi/Waktu/Audio tidak diubah.
- **String** baru ID + EN (2); **tes** baru `SettingsDataNavigationTest` (4).
- NOT VERIFIED (CI/HP).

## Batch 403: tab Izin tanpa gulir vertikal — 3 ubin padat ke halaman Izin inti, opsional, dan otomatis

Permintaan user ("Lanjut" + video HP v402): tab Bantuan sudah muat tetapi tepi bawahnya masih memberi efek regang tipis, dan tab Izin masih dashboard panjang yang digulir.

- **Tab Izin** kini hub 3 ubin `KontrolNavTile(compact = true)`: Izin inti, Izin opsional, Izin otomatis (ringkasan "N dari M izin siap" per kelompok dari daftar izin yang sama; ubin inti berwarna galat bila izin inti kurang; pesan keseluruhan tampil hanya bila belum semua siap).
- **Halaman penuh** `IzinDestination`: tombol kembali + judul kelompok + kartu kelompok dipindah UTUH (baterai/notifikasi, DUMP/rekam audio/pasang aplikasi, izin otomatis + tombol info aplikasi). `izinPage` lewat `rememberSaveable` + `BackHandler`; geser tab diabaikan selagi halaman terbuka. Pendengar Shizuku tetap berpasangan start/stop.
- **Margin Bantuan**: padding vertikal ubin padat 10 -> 8 dp dan jarak `BantuanHub` 8 -> 6 dp (3 ubin kini punya sisa ruang, bukan pas-pasan). `KontrolNavTile` menjadi `internal`; tampilan tab Kontrol/Tampilan tidak berubah.
- **Tes** baru `IzinNavigationTest` (4); 3 asersi `BantuanNavigationTest` disesuaikan. Tanpa string baru.
- NOT VERIFIED (CI/HP).

## Batch 402: ubin tab Bantuan dipadatkan — 3 ubin muat tanpa terpotong dan tanpa gulir vertikal

Laporan user (screenshot tema Aurora Borealis, tab Bantuan B401): ubin kebesaran, ubin ke-3 (Penjelasan lengkap) terpotong di tepi bawah, dan layar masih bisa digulir vertikal.

- **Akar masalah**: ubin navigasi B401 memakai ukuran tab Kontrol/Tampilan (padding 16 dp, lencana 52 dp, judul `titleMedium`); judul "Izin baterai & autostart" dan ringkasannya membungkus jadi 4 baris, sehingga 3 ubin melebihi sisa layar di bawah header + Visualizer + bilah tab dan pengaman gulir (`maxValue > 0`) hidup.
- **`KontrolNavTile`** +param `compact` (bawaan `false`: tab Kontrol/Tampilan tidak berubah sama sekali). Varian padat: padding 12 x 10 dp, lencana 40 dp, ikon 22 dp, jarak 10 dp, judul 14 sp (`titleMedium.copy`, jadi keluarga font tema tetap), panah 24 dp.
- **`BantuanHub`**: 3 ubin `compact = true`, jarak antar-ubin 12 -> 8 dp.
- **Tes** baru 1 (`BantuanNavigationTest`). Tanpa string baru.
- NOT VERIFIED (CI/HP).

## Batch 401: tab Bantuan tanpa gulir vertikal — 3 ubin navigasi ke halaman Izin baterai, Izin DUMP, dan penjelasan fitur

Permintaan user (lanjutan B399/B400, video HP: tab Bantuan masih kartu baterai panjang + kartu DUMP + tombol teks): tab Bantuan juga tidak boleh gulir vertikal.

- **Tab Bantuan** kini `BantuanHub` = 3 ubin navigasi (`KontrolNavTile`): Izin baterai & autostart (ringkasan nyata dari status: tanpa batas / dibatasi / latar belakang dibatasi Android), Izin DUMP (ringkasan: efek ikut sesi pemutar lewat Shizuku), dan Penjelasan lengkap tiap fitur (membuka layar Bantuan yang sudah ada; panah ikon vektor tetap).
- **Halaman penuh** `BantuanDestination`: tombol kembali + judul + kartu baterai (dipindah UTUH: tombol Autostart, status/izin baterai, peringatan latar belakang, catatan recents) atau `DumpAccessCard` (tak berubah; pendengar Shizuku tetap hanya hidup selagi kartu tampil). `bantuanPage` lewat `rememberSaveable`; Kembali sistem menutup halaman; geser tab diabaikan selagi halaman penuh terbuka.
- Tab Izin (dashboard pemantau izin) belum diubah. **String** baru ID + EN (6); **tes** baru `BantuanNavigationTest` (5), 1 asersi `TampilanNavigationTest` disesuaikan.
- NOT VERIFIED (CI/HP).

---

Entri Batch 400 ke bawah: lihat riwayat Git.
