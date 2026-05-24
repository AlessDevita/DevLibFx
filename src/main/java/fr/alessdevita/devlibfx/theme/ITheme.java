package fr.alessdevita.devlibfx.theme;

import javafx.scene.paint.Color;

public interface ITheme {
    Color getBackgroundColor();
    Color getTextColor();
    Color getButtonColor();
    Color getButtonHoverColor();
    Color getButtonPressedColor();
    Color getButtonDisabledColor();
    Color getTextHighlightColor();
    Color getTextFillColor();
    Color getSelectionBackgroundColor();
    Color getSelectionForegroundColor();
    Color getSelectionBorderColor();
    Color getSelectionBackgroundFillColor();
    Color getSelectionForegroundFillColor();
}