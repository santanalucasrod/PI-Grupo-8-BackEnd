package school.sptech.KentoCafe.mensageria;

import java.time.Instant;
import java.util.UUID;

public record PedidoAtrasadoMessage(
        UUID eventId,
        String tipo,
        Instant ocorridoEm,
        Long pedidoId,
        Instant prazoLimite,
        int totalUnidades) {
}
