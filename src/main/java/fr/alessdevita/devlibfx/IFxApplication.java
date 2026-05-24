package fr.alessdevita.devlibfx;

import fr.alessdevita.devlibfx.panel.PanelManager;
import fr.alessdevita.devlibfx.theme.ITheme;
import fr.alessdevita.devlibfx.theme.Themes;
import javafx.stage.Stage;

public interface IFxApplication {
    void init(final Stage stage);
    PanelManager getPanelManager();
    default Class<? extends ITheme> getCurrentTheme() {
        return Themes.DARK_THEME.getThemeClass();
    }
}
