package school.sptech.KentoCafe.mensageria;

import school.sptech.KentoCafe.service.PedidoService; // AJUSTE o pacote
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
public class PedidoAtrasadoListener {

    private final PedidoService pedidoService;

    public PedidoAtrasadoListener(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @RabbitListener(queues = MensageriaRabbitConfig.FILA_ATRASADOS)
    public void receber(PedidoAtrasadoMessage msg) {
        LocalDateTime atrasadoEm = LocalDateTime.ofInstant(msg.ocorridoEm(), ZoneId.systemDefault());
        pedidoService.marcarComoAtrasado(msg.pedidoId(), atrasadoEm);
    }
}
