package school.sptech.KentoCafe.mensageria;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Component
public class PedidoEventosRabbitPublisher {

    private static final Logger log = LoggerFactory.getLogger(PedidoEventosRabbitPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public PedidoEventosRabbitPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /** AFTER_COMMIT: se a transação der rollback, nada é publicado. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publicar(PedidoEvento e) {
        try {
            PedidoEventoMessage msg = new PedidoEventoMessage(
                    UUID.randomUUID(), e.tipo().name(), Instant.now(), e.pedidoId(), e.nomeCliente(),
                    paraInstant(e.dtHrPedido()), paraInstant(e.dtHrPronto()),
                    e.quantidadeItens(), e.totalUnidades());
            rabbitTemplate.convertAndSend(MensageriaRabbitConfig.EXCHANGE, e.tipo().routingKey(), msg);
        } catch (Exception ex) {
            // O pedido já foi salvo: não derrubamos a requisição do cliente por causa do broker.
            log.error("Falha ao publicar {} do pedido {}", e.tipo(), e.pedidoId(), ex);
        }
    }

    private static Instant paraInstant(LocalDateTime dt) {
        return dt == null ? null : dt.atZone(ZoneId.systemDefault()).toInstant();
    }
}
