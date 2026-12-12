package edu.uio.sazonpro.shared.exception;

import java.sql.SQLException;

/** Traduce una SQLException de MySQL: violaciones de integridad (SQLState 23xxx) -> 409; el resto -> 500. */
public final class ErroresSql {
    private ErroresSql() { }

    public static RuntimeException traducir(SQLException e, String mensaje) {
        String estado = e.getSQLState();
        if (estado == null || !estado.startsWith("23")) {
            return new AccesoDatosException(mensaje, e);
        }
        return new ConflictoException(mensaje + switch (e.getErrorCode()) {
            case 1062 -> ": ya existe un registro con esos datos";           // UNIQUE
            case 1451, 1452 -> ": hay registros relacionados o la referencia no existe"; // FK
            default -> ": los datos no cumplen las reglas de la base de datos"; // CHECK / NOT NULL
        });
    }
}
