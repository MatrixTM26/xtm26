# com.xtm26 library

Module untuk aplikasi CLI/terminal dan system. Hanya memakai library bawaan Java (OpenJDK 25).

## Kebutuhan

- OpenJDK 25
- Maven 3.9 atau lebih baru

Termux (paket `openjdk-25` tidak tersedia untuk x86 32-bit):

```sh
pkg install openjdk-25 maven
export JAVA_HOME=$PREFIX/lib/jvm/java-25-openjdk
export PATH=$JAVA_HOME/bin:$PATH
```

`java -version` dan `mvn -version` harus menampilkan 25.

## Build dan jalankan demo

```sh
mvn clean package
java -jar target/tool.jar
java -jar target/tool.jar shell
java -jar target/tool.jar -h
```

Demo: `help` `platform` `logger` `border` `table` `prompt` `shell` `keyboard` `signal` `clear` `failure`

Saat compile muncul peringatan `sun.misc.Signal is internal proprietary API`. Ini diharapkan: JDK tidak punya API publik untuk sinyal terminal.

## Dua jenis setting

| Jenis | Contoh | Cara pakai |
|---|---|---|
| Milik Anda (dinamis) | host, port, username, judul, warna, lokasi log | Tulis di file `.properties` project Anda, baca dengan `ConfigLoader`, lalu berikan ke method |
| Bawaan library (statis) | simbol, kode escape, garis border, deteksi platform dan ukuran terminal, clear, sinyal | Cukup `import` dan panggil. Tidak perlu `ConfigLoader` |

Nama key di file Anda bebas. Library tidak mencari file dengan nama tertentu di project Anda.

## ConfigLoader

```java
import com.xtm26.ConfigLoader;

var Username = ConfigLoader.Load("resource/username.properties", "user-1");
var Hostname = ConfigLoader.Load("config/server/server.properties", "host");
var LogFileEnable = ConfigLoader.Flag("config/server/server.properties", "log-file-enable");
var LogFilePath = ConfigLoader.Load("config/server/server.properties", "log-file-path");
```

| Method | Hasil |
|---|---|
| `Load(file, key)` | `String` |
| `Load(file, key, cadangan)` | `String`, memakai cadangan jika key tidak ada |
| `Number` `Flag` | `int`, `boolean` (`true`/`false`) |
| `Items` `Numbers` | daftar dipisah koma |
| `Choice(file, key, Type.class)` | nilai enum, misalnya `Logger.Level` |
| `Open(file)` | seluruh isi file, untuk dibaca berkali-kali |

- Path dicari dulu sebagai file (relatif ke folder tempat program dijalankan), lalu di classpath (`src/main/resources`).
- File atau key yang tidak ada menghasilkan `ConfigException` yang menyebut nama file dan key.
- File milik Anda dibaca ulang setiap dipanggil, jadi perubahan langsung terbaca.
- `key` boleh berupa `String` atau enum PascalCase (`LogFilePath` menjadi `log-file-path`).

## Module yang bisa diatur

### Logger

```java
Logger.SetLevel(ConfigLoader.Choice(File, "log-level", Logger.Level.class));
Logger.SetConsoleTime(ConfigLoader.Flag(File, "log-console-time"));
Logger.SetFileEnable(ConfigLoader.Flag(File, "log-file-enable"));
Logger.SetFilePath(ConfigLoader.Load(File, "log-file-path"));
Logger.Info("Server %s:%d", Hostname, Port);
```

Method lain: `SetVerbose` `SetTimeFormat` `SetColor(level, warna)` `SetBracketColor`.

### Border dan tabel

```java
var Frame = BorderFrame.Default()
        .Titled("Server")
        .Captioned("port 8080")
        .Styled(BorderStyle.Heavy)
        .Colored(BorderColor.LineColor, "#ff8800")
        .Colored(BorderColor.TitleColor, "bold+green")
        .Margined(BorderSpacing.Of(ConfigLoader.Numbers(File, "box-margin")))
        .Padded(new BorderSpacing(0, 2, 0, 2))
        .Limited(60);
TerminalOutputBorder.Print("Status: " + TerminalColor.Of("green").Paint("OK"), Frame);
TerminalOutputTable.Print(List.of("Key", "Value"), List.of(List.of("host", "127.0.0.1")), TerminalOutputTable.DefaultFrame());
```

- Gaya: `Rounded` `Square` `Heavy` `Double` `Ascii` `Plain`.
- Warna: nama (`red`, `cyan`, `gray`, `bold`, `dim`), `#rrggbb`, kode 256 warna (`38;5;208`), atau `default`. Gabungkan dengan `+`.
- Margin dan padding berurutan: atas, kanan, bawah, kiri.
- Lebar mengikuti terminal dikurangi margin. `Limited` membatasi lebarnya.

### Prompt terminal

```
┌──(user㉿host)-[~/project]
└─$ 
```

Sebagai root, tanda menjadi `#` dan warnanya merah, seperti Kali.

```java
new TerminalShellPrompt().Run(Command -> {
    Logger.Info("Command: %s", Command);
    return true;
});
```

Tampilan sendiri:

```java
var Shell = new TerminalShellPrompt(ConfigLoader.Number(File, "history-size"), ConfigLoader.Items(File, "exit-words"));
Shell.Run(
        () -> PromptFrame.Default()
                .Titled(ConfigLoader.Load(File, "shell-title"))
                .Noted("~/project")
                .Shaped(PromptSymbol.Mark, "> ")
                .Colored(PromptColor.TitleColor, "bold+magenta"),
        Command -> true);
```

- `Read(frame)` membaca satu baris. `Run` mengulang sampai handler mengembalikan `false`, kata keluar diketik, atau Ctrl+D pada baris kosong.
- Tombol: panah, Home, End, Ctrl+A, Ctrl+E, Backspace, Delete, riwayat dengan panah atas/bawah, Ctrl+C untuk membatalkan baris.

### Argumen dan bantuan

```java
var Parsed = ArgumentParser.Parse(Arguments, ConfigLoader.Items(File, "aliases"), Option.Help);
HelpPrinter.Print("Options", "config/help.properties", (Object[]) Option.values());
```

`aliases` berbentuk `-h:--help`, dipisah koma. `help.properties` berisi `nama-opsi=penjelasan`.

## Dipakai di project lain

Project Maven:

```sh
mvn clean install
```

```xml
<dependency>
    <groupId>com.xtm26</groupId>
    <artifactId>library</artifactId>
    <version>1.0.0</version>
</dependency>
```

Satu file tanpa Maven (lihat folder `test/` di luar library):

```sh
export CLASSPATH="../xtm26/target/tool.jar"
java TestSample.java
```

Agar ukuran terminal dibaca lewat API native (dan wajib untuk edit panah di Windows), tambahkan `--enable-native-access=ALL-UNNAMED`. Tanpa itu, Linux, Termux dan macOS memakai `stty`.

## Struktur

```
src/com/xtm26/
├── ConfigLoader        untuk file properties milik Anda
├── TestRun             demo
├── stdio/
│   ├── input/    ArgumentParser, TerminalPromptInput, TerminalShellPrompt, LineEditor, shell/
│   ├── output/   Logger, TerminalOutputBorder, TerminalOutputTable, TerminalColor, HelpPrinter, border/
│   └── config/
├── string/       Symbol, Escape, DisplayWidth, TextAlign, KeyName, config/
└── system/       exception/, foreign/, loader/LibrarySettings, platform/, process/, signal/, terminal/, config/
```

Folder `config/` di dalam library berisi setting statis. Satu-satunya literal karakter di Java adalah `-`, `/` dan `.` di `KeyName`, untuk menemukan file-file tersebut.

## Masalah umum

- `UnsupportedClassVersionError` (`69.0 ... up to 65.0`): `java` masih versi 21. Arahkan `PATH` ke JDK 25.
- Prompt atau border tampil sebagai ASCII: encoding terminal bukan UTF-8. Gunakan `export LANG=C.UTF-8`, atau `chcp 65001` di Windows.
- `package com.xtm26... does not exist`: `CLASSPATH` belum menunjuk ke `tool.jar`.
