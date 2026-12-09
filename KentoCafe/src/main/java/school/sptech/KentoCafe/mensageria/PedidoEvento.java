package school.sptech.KentoCafe.mensageria;

// AJUSTE os imports para o pacote real das suas entidades:
import school.sptech.KentoCafe.entity.ItemPedido;
import school.sptech.KentoCafe.entity.Pedido;

import java.time.LocalDateTime;

/**
 * Evento interno (Spring). Não vai para o RabbitMQ diretamente: o publisher converte
 * em {@link PedidoEventoMessage} só DEPOIS do commit da transação.
 */
public record PedidoEvento(TipoEventoPedido tipo, Long pedidoId, String nomeCliente,
                           LocalDateTime dtHrPedido, LocalDateTime dtHrPronto,
                           int quantidadeItens, int totalUnidades) {

    public static PedidoEvento criado(Pedido p) {
        // Se getQuantidade() for Long, troque mapToInt por mapToLong(...).sum() e faça (int)
        int unidades = p.getItens().stream().mapToInt(ItemPedido::getQuantidade).sum();
        return new PedidoEvento(TipoEventoPedido.PEDIDO_CRIADO, p.getId(), p.getNomeCliente(),
                p.getDtHrPedido(), null, p.getItens().size(), unidades);
    }

    public static PedidoEvento concluido(Pedido p) {
        return new PedidoEvento(TipoEventoPedido.PEDIDO_CONCLUIDO, p.getId(), p.getNomeCliente(),
                p.getDtHrPedido(), p.getDtHrPronto(), 0, 0);
    }

    public static PedidoEvento cancelado(Pedido p) {
        return new PedidoEvento(TipoEventoPedido.PEDIDO_CANCELADO, p.getId(), p.getNomeCliente(),
                p.getDtHrPedido(), null, 0, 0);
    }
}
