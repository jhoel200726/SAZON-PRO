package edu.uio.sazonpro.reserva.model;

/** Estados posibles de una reserva. */
public enum EstadoReserva {
    PENDIENTE, CONFIRMADA, COMPLETADA, CANCELADA;

    /** Convierte el texto recibido; si viene vacío, la reserva queda PENDIENTE. */
    public static EstadoReserva desde(String valor) {
        if (valor == null || valor.isBlank()) {
            return PENDIENTE;
        }
        try {
            return valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Estado inválido. Use PENDIENTE, CONFIRMADA, COMPLETADA o CANCELADA");
        }
    }

    /** Solo estas reservas ocupan la mesa. */
    public boolean ocupaMesa() {
        return this == PENDIENTE || this == CONFIRMADA;
    }
}
