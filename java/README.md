# com.xtm26 library

Module untuk aplikasi CLI/terminal dan system. Hanya memakai library bawaan Java (OpenJDK 25).

## Kebutuhan

- OpenJDK 25
- Maven 3.9 atau lebih baru

Termux (paket `openjdk-25` tidak tersedia untuk x86 32-bit):

```sh
pkg install openjdk-25 maven
export JAVA_HOME=$PREFIX/lib/jvm/java-25-openjdk
mvn -version
```

`mvn -version` harus menampilkan Java 25. Jika masih versi lain, sesuaikan `JAVA_HOME` dengan folder yang ada di `$PREFIX/lib/jvm`.

## Build dan jalankan

```sh
mvn clean package
java -jar target/tool.jar
```

Tanpa argumen, di terminal akan muncul menu (panah, Enter, q). Demo juga bisa dipanggil langsung:

```sh
java -jar target/tool.jar border table
java -jar target/tool.jar logger --level=verbose --log-file=logs/app.log
java -jar target/tool.jar -h
```

Demo: `help` `platform` `logger` `border` `table` `prompt` `keyboard` `signal` `clear` `failure`

### `UnsupportedClassVersionError` saat dijalankan

Pesan `class file version 69.0 ... up to 65.0` berarti jar sudah dibuild dengan Java 25, tetapi perintah `java` masih Java 21. Arahkan `java` ke JDK 25 (untuk zsh, tulis di `~/.zshrc`):

```sh
echo 'export JAVA_HOME=$PREFIX/lib/jvm/java-25-openjdk' >> ~/.bashrc
echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.bashrc
source ~/.bashrc
java -version
```

Jika folder itu tidak ada, pakai path `runtime:` yang ditampilkan `mvn -version`.

Saat compile akan muncul peringatan `sun.misc.Signal is internal proprietary API`. Ini memang diharapkan: JDK tidak punya API publik untuk menangkap sinyal terminal.

## Struktur

```
src/com/xtm26/
├── TestRun.java
├── stdio/
│   ├── input/    ArgumentParser, TerminalPromptInput
│   ├── output/   Logger, TerminalOutputBorder, TerminalOutputTable, TerminalColor, HelpPrinter
│   │   └── border/   BorderFrame, BorderStyle, BorderColor, BorderTitle, BorderSpacing, BorderCanvas
│   └── config/   input/  output/
├── string/
│   ├── character/  symbol/Symbol, escape/Escape, width/DisplayWidth, width/TextAlign
│   ├── naming/     KeyName
│   └── config/
└── system/
    ├── exception/  ExceptionHandler, LibraryException, Config/Input/TerminalException
    ├── foreign/    NativeFunction
    ├── loader/     ConfigLoader
    ├── platform/   PlatformDetector
    ├── process/    ProcessRunner
    ├── signal/     SignalBinding, keyboard/, window/
    ├── terminal/   TerminalWriter, ansi/, console/, window/
    └── config/
```

| Komponen border | Tugas |
|---|---|
| `BorderFrame` | Gabungan semua opsi satu kotak |
| `BorderStyle` | Jenis garis |
| `BorderColor` | Warna garis, judul, caption, header dan isi |
| `BorderTitle` | Teks dan posisi judul atau caption |
| `BorderSpacing` | Margin (luar) dan padding (dalam) |
| `BorderCanvas` | Penggambaran yang dipakai bersama oleh panel dan tabel |

## Dipakai di project lain

Pasang sekali ke repository Maven lokal:

```sh
mvn clean install
```

Lalu tambahkan di `pom.xml` project lain:

```xml
<dependency>
    <groupId>com.xtm26</groupId>
    <artifactId>library</artifactId>
    <version>1.0.0</version>
</dependency>
```

Contoh:

```java
import com.xtm26.stdio.input.TerminalPromptInput;
import com.xtm26.stdio.output.Logger;
import com.xtm26.stdio.output.TerminalOutputBorder;
import com.xtm26.system.exception.ExceptionHandler;

final class App {

    void main() {
        ExceptionHandler.Install();
        var Name = TerminalPromptInput.Ask("Your name", "World");
        Logger.Info("Hello %s", Name);
        TerminalOutputBorder.Print("Server", "Ready on port 8080");
    }
}
```

Beberapa module memanggil API native. Agar Java tidak menampilkan peringatan, jalankan dengan `--enable-native-access=ALL-UNNAMED`, atau tulis `Enable-Native-Access: ALL-UNNAMED` di manifest jar aplikasi Anda.

## Ringkasan API

| Class | Method utama |
|---|---|
| `Logger` | `Verbose` `Debug` `Info` `Warn` `Error` `Custom` `CustomDelay` `SetLevel` `SetFile` |
| `TerminalOutputBorder` | `Print` `Render` |
| `TerminalOutputTable` | `Print` `Render` `DefaultFrame` |
| `BorderFrame` | `Default` `Titled` `Captioned` `Styled` `Colored` `Aligned` |
| `TerminalPromptInput` | `Ask` `AskNumber` `AskSecret` `Confirm` `Select` |
| `ArgumentParser` | `Parse` |
| `HelpPrinter` | `Print` |
| `ConfigLoader` | `Load` `LoadLocal` |
| `ExceptionHandler` | `Install` `Guard` `Handle` `Trace` |
| `WindowSizeDetector` | `Detect` |
| `Clear` | `Screen` `Line` `Above` |
| `KeyPressReader` | `Open` `Read` |
| `KeyboardInterruptSignal` | `Register` `Watch` |
| `WindowResizeSignal` | `Register` |
| `PlatformDetector` | `Current` `IsWindows` `IsTerminal` |

## Mengubah konfigurasi

Buat file dengan nama yang sama di folder `config/` pada resource (classpath) project Anda, biasanya `src/main/resources/config/`. Cukup tulis key yang ingin diganti.

`config/logger.properties`

```properties
level=debug
file-enable=true
file-path=logs/app.log
```

`config/terminal-output-frame.properties`

```properties
style=plain
line-color=green
title-color=bold+yellow
caption-color=gray
header-color=bold
content-color=#ff8800
title-align=left
content-align=left
margin=1,2,1,2
padding=0,1,0,1
```

- `style`: `rounded`, `square`, `heavy`, `double`, `ascii` (sudut `+`), `plain` (hanya `-` dan `|`).
- Warna: nama (`red`, `cyan`, `gray`, `bold`, `dim`, dan lainnya), `#rrggbb`, kode SGR (`38;5;208`), atau `default`. Gabungkan dengan `+`.
- `margin` dan `padding`: empat angka dengan urutan atas, kanan, bawah, kiri. Margin vertikal dihitung per baris, horizontal per karakter.
- `align`: `left`, `center`, `right`. Perataan isi tabel diatur `cell-align` di `config/terminal-output-table.properties`.
- Lebar kotak mengikuti terminal dikurangi margin. `maximum-width` membatasi lebarnya (0 berarti tanpa batas).

Warna dari kode Java:

```java
var Frame = BorderFrame.Default()
        .Titled("Server")
        .Colored(BorderColor.From(ConfigLoader.LoadLocal(Colors.ServerColors)));
TerminalOutputBorder.Print("Ready", Frame);
```

`Colors.ServerColors` adalah enum milik Anda yang menunjuk ke `config/server-colors.properties` berisi `line-color`, `title-color`, `caption-color`, `header-color` dan `content-color`.

## Ukuran terminal

`WindowSizeDetector` mencoba berurutan: API native (`ioctl` atau `kernel32`), perintah `stty size` atau `mode con`, variabel `COLUMNS`/`LINES`, lalu default 80x24.

## Jika border tampil sebagai `+-|` padahal tidak diminta

Itu fallback ASCII karena encoding terminal tidak bisa menampilkan karakter garis. Di Linux atau Termux gunakan locale UTF-8 (`export LANG=C.UTF-8`). Di Windows jalankan `chcp 65001`.
