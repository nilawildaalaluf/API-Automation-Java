# QA_Automation - GoRest API Test (Rest Assured + TestNG)

Project ini berisi automation test untuk endpoint GoRest Users:
`https://gorest.co.in/public/v2/users`

## Tech Stack

- Java 17
- Maven
- Rest Assured
- TestNG
- Extent Reports

## Struktur Project

- `pom.xml` - dependency dan konfigurasi build
- `src/test/java/org/example/base/BaseTest.java` - setup request/response spec
- `src/test/java/org/example/config/ConfigManager.java` - baca konfigurasi test
- `src/test/java/org/example/tests/GoRestUserTest.java` - test case API Users
- `src/test/java/org/example/listeners/ExtentReportListener.java` - report listener
- `src/test/resources/config.properties` - base URL + token API
- `src/test/resources/testng.xml` - suite TestNG

## Prasyarat

1. JDK 17 terpasang
2. Maven terpasang (atau Maven Wrapper)
3. Internet aktif (akses ke `https://gorest.co.in` dan Maven Central)
4. GoRest Bearer Token valid

## Setup

### 1) Isi token GoRest

Edit file `src/test/resources/config.properties`:

```ini
base.url=https://gorest.co.in/public/v2
auth.token=PASTE_TOKEN_ANDA_DI_SINI
```

### 2) Set `JAVA_HOME` (Windows CMD)

> Sesuaikan path JDK di mesin Anda.

```bat
setx JAVA_HOME "C:\Program Files\Java\jdk-17"
setx PATH "%PATH%;%JAVA_HOME%\bin"
```

Tutup lalu buka terminal/IDE kembali setelah set environment variable.

## Cara Menjalankan Test

Jalankan dari root project (`C:\Automation\QA_Automation`):

```bat
mvn clean test
```

Atau jalankan suite TestNG yang sudah dikonfigurasi di Surefire:

```bat
mvn test
```

## Hasil Report

Setelah test selesai, buka report:

- `test-output/ExtentReport.html`

## Cakupan Test Saat Ini

`GoRestUserTest` mencakup skenario utama:

- GET list users
- GET user by id (valid/invalid)
- POST create user (valid/invalid/without token)
- PUT update user
- PATCH partial update
- DELETE user
- response time check
- validasi struktur JSON

## Troubleshooting

### 1) `JAVA_HOME environment variable is not defined correctly`

Set `JAVA_HOME` ke folder JDK yang benar, lalu restart terminal/IDE.

### 2) `SSLHandshakeException / PKIX path building failed`

Biasanya karena sertifikat TLS (proxy/corporate CA) belum dipercaya oleh Java.

Pilihan solusi:

- Gunakan jaringan tanpa SSL inspection (misalnya hotspot pribadi)
- Import sertifikat corporate CA ke Java truststore
- Atur proxy Maven di `~/.m2/settings.xml`

### 3) `Error unmarshaling return header / java.io.EOFException`

Cache Maven kemungkinan corrupt. Hapus cache lokal lalu download ulang:

```bat
rmdir /s /q "%USERPROFILE%\.m2\repository"
mvn -U clean test
```

### 4) `Cannot resolve symbol ExtentReports`

Lakukan Maven reload project di IDE:

- IntelliJ: klik kanan `pom.xml` -> **Maven** -> **Reload Project**

Jika masih gagal, jalankan lagi dependency refresh:

```bat
mvn -U dependency:resolve
```

## Catatan

- Endpoint `POST/PUT/PATCH/DELETE` butuh token aktif.
- Jika token invalid/expired, test terkait auth akan gagal dengan `401`.
- Hindari commit token asli ke repository.

