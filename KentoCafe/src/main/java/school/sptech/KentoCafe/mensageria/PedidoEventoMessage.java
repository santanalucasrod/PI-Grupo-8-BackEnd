package school.sptech.KentoCafe.mensageria;

import java.time.Instant;
import java.util.UUID;

/**
 * Contrato com o monitor. Datas em Instant (UTC) de propósito: LocalDateTime não carrega fuso
 * e o monitor roda em outra EC2.
 */
public record PedidoEventoMessage(
        UUID eventId,
        String tipo,              // PEDIDO_CRIADO | PEDIDO_CONCLUIDO | PEDIDO_CANCELADO
        Instant ocorridoEm,
        Long pedidoId,
        String nomeCliente,
        Instant dtHrPedido,
        Instant dtHrPronto,
        Integer quantidadeItens,
        Integer totalUnidades) {
}
