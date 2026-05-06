# Battlecode 2025 Scaffold - Java

## Deskripsi Singkat

Program ini mengimplementasikan tiga variasi strategi algoritma greedy pada bot Battlecode, yaitu **Main Bot**, **Alternatif Bot 1**, dan **Alternatif Bot 2**. Setiap bot menggunakan pendekatan greedy yang berbeda untuk menentukan aksi terbaik pada setiap giliran.

## Strategi Bot

### 1. Main Bot

Main Bot menggunakan strategi greedy yang berfokus pada **ekspansi wilayah dan pembangunan tower dari reruntuhan (ruin)**. Robot akan memindai area di sekitarnya untuk menemukan *ruin* yang dapat dibangun menjadi tower. Jika *ruin* ditemukan, robot akan memprioritaskan bergerak menuju lokasi tersebut dan menyelesaikan pembangunan tower dengan mengisi pola cat yang diperlukan.

Apabila tidak ditemukan *ruin*, robot akan melakukan eksplorasi peta dengan memilih arah yang memiliki nilai terbaik berdasarkan kondisi *tile* di sekitar, seperti *tile* kosong atau wilayah musuh. Selama pergerakan, robot juga akan mewarnai *tile* untuk memperluas wilayah tim.

Strategi ini bertujuan untuk **memaksimalkan ekspansi wilayah serta memperbanyak tower tim secara efisien**.


### 2. Alternatif Bot 1

Alternatif Bot 1 menggunakan strategi greedy yang lebih berfokus pada **pengelolaan sumber daya dan koordinasi unit**. Robot memprioritaskan pengisian ulang *paint* ketika sumber daya mulai menipis sebelum melanjutkan aksi lainnya.

Dalam strategi ini:

- **Soldier** berfokus pada pembangunan tower dan ekspansi wilayah.
- **Splasher** digunakan untuk menyerang wilayah musuh dengan serangan area yang memberikan dampak besar.
- **Mopper** bertugas membersihkan *paint* musuh serta mendukung unit lain.

Pendekatan greedy pada bot ini mempertimbangkan **prioritas aksi berdasarkan kondisi sumber daya dan situasi di sekitar robot**.


### 3. Alternatif Bot 2

Alternatif Bot 2 menggunakan strategi greedy yang lebih sederhana dan reaktif. Robot langsung memilih aksi pertama yang memberikan keuntungan lokal tanpa melakukan evaluasi mendalam terhadap semua kemungkinan aksi.

Contohnya:

- Menyerang *tile* non-sekutu yang terdekat  
- Bergerak menuju wilayah yang belum dikuasai  
- Menyerang musuh yang terdeteksi oleh sensor  

Jika tidak ditemukan aksi yang menguntungkan, robot akan bergerak secara acak untuk melanjutkan eksplorasi.

Strategi ini menekankan pada **kecepatan pengambilan keputusan dan respons instan terhadap kondisi di sekitar robot**.


## Requirement Program

Program ini memerlukan:

- **Java Development Kit (JDK) 17** atau lebih baru  
- **Battlecode Engine**  
- **Gradle** (biasanya sudah tersedia pada template Battlecode)


## Cara Compile / Build Program

1. Clone repository ini

```bash
git clone https://github.com/Hwiyeahh/Tubes1_Kapallaut
cd STIMA-battle
```

2. Build program

```bash
./gradlew build
```

3. Jalankan client

```bash
cd client
./"Stima Battle Client.exe"
```


## Author

- **Jonathan Alveraldo Bangun** (13524120)  
- **Safira Berlianti** (13524128)  
- **Salman Faiz Assidqi** (13524134)