package com.cyberguard.exceptions;

public class DaoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DaoException(Throwable cause) {
        super("Erreur d'accès à la base de données. Vérifiez que MySQL est démarré et que db.properties est correct.", cause);
    }
}
