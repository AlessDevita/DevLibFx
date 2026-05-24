package fr.alessdevita.devlibfx.auth.premium.exceptions;

import fr.alessdevita.devlibfx.auth.premium.responses.ErrorResponse;

public class InvalidCredentialsException extends RequestException {
    public InvalidCredentialsException(ErrorResponse error) { super(error); }
}