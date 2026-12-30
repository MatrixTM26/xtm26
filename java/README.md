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
│   ├── output/   Logger, TerminalOutputBorder, TerminalColor, HelpPrinter
│   └── config/   input/  output/
├── string/
│   ├── character/  symbol/Symbol, escape/Escape, width/DisplayWidth
│   ├── naming/     KeyName
│   └── config/
└── system/
    ├── exception/  ExceptionHandler, LibraryException, Config/Input/TerminalException
    ├── foreign/    NativeFunction
    ├── loader/     ConfigLoader
    ├── platform/   PlatformDetector
    ├── process/    ProcessRunner
    ├── signal/     SignalBinding, keyboard/, window/
    ├── terminal/   ansi/AnsiSupport, window/WindowSizeDetector, window/Clear
    └── config/
```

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
| `TerminalOutputBorder` | `Print` `Render` `Table` `Frame.Default()` |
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
style=double
border-color=green
expand=false
```

Nilai `style`: `rounded`, `square`, `heavy`, `double`, `ascii`.

## Ukuran terminal

`WindowSizeDetector` mencoba berurutan: API native (`ioctl` atau `kernel32`), perintah `stty size` atau `mode con`, variabel `COLUMNS`/`LINES`, lalu default 80x24.

## Jika border tampil sebagai `+-|`

Itu fallback ASCII karena encoding terminal tidak bisa menampilkan karakter garis. Di Linux atau Termux gunakan locale UTF-8 (`export LANG=C.UTF-8`). Di Windows jalankan `chcp 65001`.
