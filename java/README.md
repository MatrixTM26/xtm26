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
java -jar target/tool.jar shell
java -jar target/tool.jar logger --level=verbose --log-file=logs/app.log
java -jar target/tool.jar -h
```

Demo: `help` `platform` `logger` `border` `table` `prompt` `shell` `keyboard` `signal` `clear` `failure`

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
│   ├── input/    ArgumentParser, TerminalPromptInput, TerminalShellPrompt, LineEditor
│   │   └── shell/    PromptFrame, PromptSymbol, PromptColor
│   ├── output/   Logger, TerminalOutputBorder, TerminalOutputTable, TerminalColor, ColorScheme, HelpPrinter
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

| Komponen | Tugas |
|---|---|
| `BorderFrame` | Gabungan semua opsi satu kotak |
| `BorderStyle` | Jenis garis |
| `BorderColor` | Bagian yang bisa diwarnai: garis, judul, caption, header, isi |
| `BorderTitle` | Teks dan posisi judul atau caption |
| `BorderSpacing` | Margin (jarak luar garis) dan padding (jarak dalam) |
| `BorderCanvas` | Penggambaran yang dipakai bersama oleh panel dan tabel |
| `PromptFrame` | Judul, catatan, simbol dan warna prompt terminal |
| `ColorScheme` | Peta warna per bagian, dipakai border dan prompt |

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
| `BorderFrame` | `Default` `From` `Titled` `Captioned` `Styled` `Colored` `Aligned` `Margined` `Padded` `Limited` |
| `TerminalColor` | `Of` `From` `Paint` |
| `TerminalPromptInput` | `Ask` `AskNumber` `AskSecret` `Confirm` `Select` |
| `TerminalShellPrompt` | `Read` `Run` |
| `PromptFrame` | `Default` `From` `Titled` `Noted` `Colored` `Shaped` |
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

## Kustomisasi border

Ada tiga tingkat. Semuanya bisa dipakai bersamaan.

**1. Default untuk seluruh project**: `config/terminal-output-frame.properties`

```properties
style=plain
line-color=green
title-color=bold+yellow
caption-color=gray
header-color=bold
content-color=#ff8800
title=
caption=
title-align=left
caption-align=right
content-align=left
margin=1,2,1,2
padding=0,1,0,1
maximum-width=0
```

**2. Tema per kotak dari file**: buat `config/alert.properties`, cukup isi yang berbeda dari default.

```properties
style=double
title=ALERT
line-color=red
margin=0,4,0,4
```

```java
enum Theme { Alert }

var Alert = BorderFrame.From(ConfigLoader.LoadLocal(Theme.Alert));
TerminalOutputBorder.Print("Disk penuh", Alert);
```

**3. Langsung dari kode** (nilai dinamis):

```java
var Frame = BorderFrame.Default()
        .Titled("Server", TextAlign.Left)
        .Captioned("port 8080")
        .Styled(BorderStyle.Heavy)
        .Colored(BorderColor.LineColor, "#ff8800")
        .Colored(BorderColor.TitleColor, "bold+green")
        .Margined(new BorderSpacing(1, 6, 1, 6))
        .Padded(new BorderSpacing(0, 2, 0, 2))
        .Limited(60);
TerminalOutputBorder.Print("Status: " + TerminalColor.Of("green").Paint("OK"), Frame);
```

- `style`: `rounded`, `square`, `heavy`, `double`, `ascii` (sudut `+`), `plain` (hanya `-` dan `|`).
- Warna: nama (`red`, `cyan`, `gray`, `bold`, `dim`, dan lainnya), `#rrggbb`, kode SGR (`38;5;208`), atau `default`. Gabungkan dengan `+`.
- `margin` (jarak luar garis) dan `padding` (jarak dalam): empat angka dengan urutan atas, kanan, bawah, kiri. Vertikal dihitung per baris, horizontal per karakter.
- `align`: `left`, `center`, `right`. Perataan isi tabel diatur `content-align` di `config/terminal-output-table.properties`.
- Lebar kotak mengikuti terminal dikurangi margin. `maximum-width` atau `Limited` membatasi lebarnya (0 berarti tanpa batas).
- Sebagian teks bisa diwarnai sendiri dengan `TerminalColor.Of(...).Paint(...)`, baik di isi maupun judul.

## Mode prompt terminal

```
--(xtm26) ~ (~/work)
|
--> input
```

```java
var Frame = PromptFrame.Default().Titled("xtm26").Noted("~/work");
new TerminalShellPrompt().Run(() -> Frame, Command -> {
    IO.println(Command);
    return true;
});
```

- `Run` memanggil handler untuk tiap baris. Kembalikan `false` untuk berhenti. Kata di `exit-words` dan Ctrl+D pada baris kosong juga keluar.
- `Read(Frame)` membaca satu baris saja. Hasilnya kosong (`Optional.empty`) jika input ditutup.
- Kunci: panah kiri/kanan, Home, End, Backspace, Delete, panah atas/bawah (riwayat), Ctrl+C (batalkan baris).
- Pada `Run`, `Frame` diminta ulang tiap baris, jadi judul dan catatan bisa berubah (jam, folder, user).

`config/terminal-shell-prompt.properties`

```properties
title=kali
note=
top=┌──
title-open=(
title-close=)
separator=-
note-open=[
note-close=]
middle=│
input=└─▶\u0020
symbol-color=blue
title-color=bold+red
note-color=yellow
input-color=default
history-size=100
exit-words=exit,quit
```

Beberapa shell dengan pengaturan berbeda: satu file `config/admin.properties` bisa berisi tampilan sekaligus `history-size` dan `exit-words`.

```java
enum Shell { Admin }

var Custom = ConfigLoader.LoadLocal(Shell.Admin);
new TerminalShellPrompt(Custom).Run(() -> PromptFrame.From(Custom), Command -> true);
```

Kosongkan `middle=` untuk menghilangkan baris tengah. Dari kode: `Shaped(PromptSymbol.Input, "$ ")` dan `Colored(PromptColor.TitleColor, "magenta")`.

## Mengubah konfigurasi

Buat file dengan nama yang sama di folder `config/` pada resource (classpath) project Anda, biasanya `src/main/resources/config/`. Cukup tulis key yang ingin diganti.

`config/logger.properties`

```properties
level=debug
file-enable=true
file-path=logs/app.log
```

`config/symbol.properties`

```properties
left-square-bracket=<
right-square-bracket=>
```

Nama file sama dengan nama file bawaan di folder `config/` library: `symbol`, `escape`, `logger`, `terminal-output-frame`, `terminal-output-table`, `terminal-prompt-input`, `terminal-shell-prompt`, `terminal-color`, `border-style`, dan lainnya.

Simbol, kode escape, teks menu dan pesan berasal dari file properties. Satu-satunya literal karakter di Java adalah `-`, `/` dan `.` di `KeyName`, karena dipakai untuk menemukan file properties itu sendiri.

## Ukuran terminal

`WindowSizeDetector` mencoba berurutan: API native (`ioctl` atau `kernel32`), perintah `stty size` atau `mode con`, variabel `COLUMNS`/`LINES`, lalu default 80x24.

## Jika border tampil sebagai `+-|` padahal tidak diminta

Itu fallback ASCII karena encoding terminal tidak bisa menampilkan karakter garis. Di Linux atau Termux gunakan locale UTF-8 (`export LANG=C.UTF-8`). Di Windows jalankan `chcp 65001`.
