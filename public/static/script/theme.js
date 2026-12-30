const Key = "theme";

export function readTheme() {
    const saved = localStorage.getItem(Key);
    if (saved) return saved;
    return matchMedia("(prefers-color-scheme: light)").matches ? "light" : "dark";
}

export function applyTheme(theme) {
    document.documentElement.dataset.theme = theme;
    localStorage.setItem(Key, theme);
}
