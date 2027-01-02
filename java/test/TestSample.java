import java.util.List;

import com.xtm26.ConfigLoader;
import com.xtm26.stdio.input.TerminalShellPrompt;
import com.xtm26.stdio.output.Logger;
import com.xtm26.stdio.output.TerminalOutputBorder;
import com.xtm26.stdio.output.TerminalOutputTable;
import com.xtm26.stdio.output.border.BorderColor;
import com.xtm26.stdio.output.border.BorderFrame;
import com.xtm26.stdio.output.border.BorderSpacing;
import com.xtm26.system.exception.ExceptionHandler;
import com.xtm26.system.platform.PlatformDetector;
import com.xtm26.system.terminal.window.WindowSizeDetector;

final String Server = "config/server/server.properties";
final String Users = "resource/username.properties";

void main() {
    ExceptionHandler.Install();
    ConfigureLogger();

    var Username = ConfigLoader.Load(Users, "user-1");
    var Hostname = ConfigLoader.Load(Server, "host");
    var Port = ConfigLoader.Number(Server, "port");

    Logger.Info("Hello %s", Username);
    Logger.Debug("%s, %d columns", PlatformDetector.Current(), WindowSizeDetector.Detect().Columns());

    TerminalOutputBorder.Print("Host: %s%nPort: %d".formatted(Hostname, Port), ServerFrame());
    TerminalOutputTable.Print(List.of("Key", "Value"), List.of(List.of("host", Hostname), List.of("port", String.valueOf(Port))), TerminalOutputTable.DefaultFrame());

    var Shell = new TerminalShellPrompt(ConfigLoader.Number(Server, "history-size"), ConfigLoader.Items(Server, "exit-words"));
    Shell.Run(Command -> {
        Logger.Info("Command: %s", Command);
        return true;
    });
}

void ConfigureLogger() {
    Logger.SetLevel(ConfigLoader.Choice(Server, "log-level", Logger.Level.class));
    Logger.SetConsoleTime(ConfigLoader.Flag(Server, "log-console-time"));
    Logger.SetFileEnable(ConfigLoader.Flag(Server, "log-file-enable"));
    Logger.SetFilePath(ConfigLoader.Load(Server, "log-file-path"));
}

BorderFrame ServerFrame() {
    return BorderFrame.Default()
        .Titled(ConfigLoader.Load(Server, "box-title"))
        .Colored(BorderColor.TitleColor, ConfigLoader.Load(Server, "box-title-color"))
        .Colored(BorderColor.LineColor, ConfigLoader.Load(Server, "box-line-color"))
        .Margined(BorderSpacing.Of(ConfigLoader.Numbers(Server, "box-margin")))
        .Padded(BorderSpacing.Of(ConfigLoader.Numbers(Server, "box-padding")));
}
