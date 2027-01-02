package com.xtm26.system.platform;

import module java.base;

import com.xtm26.ConfigLoader;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.system.exception.ExceptionHandler;
import com.xtm26.system.loader.LibrarySettings;

public final class SessionInfo {
    private enum Resource {
        System,
        Config,
        Platform,
        SessionInfo
    }

    private enum Setting {
        UserProperty,
        UserVariables,
        UnknownUser,
        RootUser,
        HomeProperty,
        HomeVariables,
        HostVariables,
        HostFile,
        HostFallback,
        PathDepth
    }

    private static final ConfigLoader.Config Settings = LibrarySettings.Load(Resource.System, Resource.Config, Resource.Platform, Resource.SessionInfo);
    private static volatile String Host;

    private SessionInfo() {
    }

    public static String UserName() {
        var Name = System.getProperty(Settings.Text(Setting.UserProperty), Symbol.Empty);
        var Unknown = Name.isEmpty() || Name.equals(Settings.Text(Setting.UnknownUser));
        return Unknown ? Variable(Setting.UserVariables).orElse(Name) : Name;
    }

    public static boolean IsRoot() {
        return UserName().equals(Settings.Text(Setting.RootUser));
    }

    public static String HostName() {
        if (Host == null) {
            Host = Variable(Setting.HostVariables)
                .or(SessionInfo::HostFromFile)
                .or(SessionInfo::HostFromNetwork)
                .orElseGet(() -> Settings.Text(Setting.HostFallback));
        }
        return Host;
    }

    public static String Directory() {
        var Location = Path.of(Symbol.Empty).toAbsolutePath();
        var Home = Variable(Setting.HomeVariables)
            .orElseGet(() -> System.getProperty(Settings.Text(Setting.HomeProperty), Symbol.Empty));
        var Inside = !Home.isEmpty() && Location.startsWith(Home);
        var Head = Inside ? Symbol.Tilde : Objects.toString(Location.getRoot(), Symbol.Empty);
        var Names = new ArrayList<String>();
        var Rest = Inside ? Path.of(Home).relativize(Location) : Location;
        Rest.forEach(Part -> Names.add(Part.toString()));
        Names.removeIf(String::isEmpty);

        var Depth = Settings.Number(Setting.PathDepth);
        if (Names.size() > Depth) {
            Names.subList(0, Names.size() - Depth).clear();
            Names.addFirst(Symbol.Ellipsis);
        }
        var Tail = String.join(File.separator, Names);
        if (Tail.isEmpty()) {
            return Head;
        }
        return Head.isEmpty() || Head.endsWith(File.separator) ? Head + Tail : Head + File.separator + Tail;
    }

    private static Optional<String> Variable(Setting Names) {
        return Settings.Items(Names).stream()
            .map(System::getenv)
            .filter(Objects::nonNull)
            .filter(Value -> !Value.isBlank())
            .findFirst();
    }

    private static Optional<String> HostFromFile() {
        try {
            var Text = Files.readString(Path.of(Settings.Text(Setting.HostFile))).strip();
            return Optional.of(Text).filter(Value -> !Value.isEmpty());
        } catch (IOException _) {
            return Optional.empty();
        }
    }

    private static Optional<String> HostFromNetwork() {
        try {
            return Optional.of(InetAddress.getLocalHost().getHostName());
        } catch (UnknownHostException Failure) {
            ExceptionHandler.Trace(Failure);
            return Optional.empty();
        }
    }
}
