package fr.alessdevita.devlibfx.auth.premium.exceptions;

import fr.alessdevita.devlibfx.auth.premium.responses.ErrorResponse;

public class AuthenticationUnavailableException extends Exception {

    public AuthenticationUnavailableException(ErrorResponse error) {

    }
}