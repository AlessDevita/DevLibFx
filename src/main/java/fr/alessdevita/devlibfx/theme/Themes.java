package fr.alessdevita.devlibfx.theme;

public enum Themes {
    DARK_THEME(DarkTheme.class),
    LIGHT_THEME(LightTheme.class);

    private final  Class<? extends ITheme> themeClass;

    Themes(final Class<? extends ITheme> themeClass) {
        this.themeClass = themeClass;
    }

    public Class<? extends ITheme> getThemeClass() {
        return this.themeClass;
    }
}
