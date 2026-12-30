export const repo = "https://github.com/MatrixTM26/xtm26";
export const mail = "anonymous.matrixtm26.dev@gmail.com";

const planned = (id, name, icon, tone) => ({ id, name, icon, tone, ready: false });

export const languages = [
    {
        id: "java",
        name: "Java",
        icon: "fa-brands fa-java",
        tone: "#e76f51",
        ready: true,
        purpose: "Reusable modules for command-line, terminal and system applications, written from scratch so every project can share the same foundation.",
        stack: ["OpenJDK 25", "Maven 3.9+", "JDK libraries only", "Properties configuration", "Native calls"],
        features: [
            ["fa-solid fa-keyboard", "Interactive input", "Text, number, secret, confirmation and menu prompts, plus argument parsing."],
            ["fa-solid fa-table-cells-large", "Terminal output", "Leveled logging, colors, framed panels, tables and help screens."],
            ["fa-solid fa-font", "Text handling", "Measures, wraps and truncates text and manages ANSI sequences."],
            ["fa-solid fa-gears", "System tools", "Detects the platform and terminal size, and runs external processes."],
            ["fa-solid fa-bolt", "Signals and keys", "Responds to key presses, interrupts and window resizing."],
            ["fa-solid fa-shield-halved", "Reliability", "Central exception handling and configuration loading."]
        ]
    },
    planned("c", "C", "fa-solid fa-c", "#6c8ebf"),
    planned("cpp", "C++", "fa-solid fa-plus", "#3a7bd5"),
    planned("c-sharp", "C#", "fa-solid fa-hashtag", "#8e6cc0"),
    planned("go", "Go", "fa-brands fa-golang", "#2bb3c0"),
    planned("javascript", "JavaScript", "fa-brands fa-js", "#e9c46a"),
    planned("python", "Python", "fa-brands fa-python", "#4f9d69"),
    planned("rust", "Rust", "fa-brands fa-rust", "#c97b4a"),
    planned("typescript", "TypeScript", "fa-solid fa-code", "#4a8fe7")
];
