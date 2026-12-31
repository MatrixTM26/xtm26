export const repo = "https://github.com/MatrixTM26/xtm26";
export const mail = "anonymous.matrixtm26.dev@gmail.com";

const list = (text) => text.split(";").map((entry) => entry.split(":"));
const language = (id, name, icon, tone, groups = []) => ({ id, name, icon, tone, groups });

export const languages = [
    language(
        "java",
        "Java",
        "fa-brands fa-java",
        "#e76f51",
        [
            ["stdio", "fa-solid fa-terminal", list("ArgumentParser:Parses command-line arguments;TerminalPromptInput:Asks for text, numbers, secrets and choices;Logger:Writes leveled logs to terminal and file;TerminalColor:Colors terminal text;TerminalOutputBorder:Draws framed panels;TerminalOutputTable:Draws tables;HelpPrinter:Prints help screens;Border toolkit:Frame, style, color, title and spacing options")],
            ["string", "fa-solid fa-font", list("DisplayWidth:Measures and fits text width;TextAlign:Aligns text inside free space;Escape:Builds and strips ANSI sequences;Symbol:Shared character constants;KeyName:Maps enum names to keys")],
            ["system", "fa-solid fa-microchip", list("ExceptionHandler:Handles errors in one place;ConfigLoader:Loads properties files;PlatformDetector:Identifies the running platform;ProcessRunner:Runs external processes;NativeFunction:Calls native libraries;KeyPressReader:Reads single key presses;KeyboardInterruptSignal:Catches interrupts;WindowResizeSignal:Reacts to window resizing;SignalBinding:Binds and restores signals;TerminalWriter:Writes to the terminal;AnsiSupport:Decides when to use ANSI colors;WindowsConsole:Accesses the Windows console;WindowSizeDetector:Detects terminal size;Clear:Clears the screen or lines")]
        ]
    ),
    language("c", "C", "fa-solid fa-c", "#6c8ebf"),
    language("cpp", "C++", "fa-solid fa-plus", "#3a7bd5"),
    language("c-sharp", "C#", "fa-solid fa-hashtag", "#8e6cc0"),
    language("go", "Go", "fa-brands fa-golang", "#2bb3c0"),
    language("javascript", "JavaScript", "fa-brands fa-js", "#e9c46a"),
    language("python", "Python", "fa-brands fa-python", "#4f9d69"),
    language("rust", "Rust", "fa-brands fa-rust", "#c97b4a"),
    language("typescript", "TypeScript", "fa-solid fa-code", "#4a8fe7")
];

export const count = (item) => item.groups.reduce((total, [, , modules]) => total + modules.length, 0);
