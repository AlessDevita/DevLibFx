package fr.alessdevita.devlibfx.auth.premium.exceptions;

import fr.alessdevita.devlibfx.auth.premium.responses.ErrorResponse;

public class UserMigratedException extends RequestException {
    public UserMigratedException(ErrorResponse error) {
        super(error);
    }
}