package school.sptech.KentoCafe.mensageria;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MensageriaRabbitConfig {

    public static final String EXCHANGE = "cafeteria.pedidos";
    public static final String EXCHANGE_DLX = "cafeteria.pedidos.dlx";
    public static final String FILA_ATRASADOS = "backend.pedidos.atrasados";
    public static final String FILA_ATRASADOS_DLQ = "backend.pedidos.atrasados.dlq";
    public static final String RK_ATRASADO = "pedido.atrasado";

    @Bean
    TopicExchange pedidosExchange() {
        return new TopicExchange(EXCHANGE, true, false);   // declaração idempotente, igual à do monitor
    }

    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(EXCHANGE_DLX, true, false);
    }

    @Bean
    Queue filaAtrasados() {
        return QueueBuilder.durable(FILA_ATRASADOS)
                .deadLetterExchange(EXCHANGE_DLX)
                .deadLetterRoutingKey(FILA_ATRASADOS)
                .build();
    }

    @Bean
    Queue filaAtrasadosDlq() {
        return QueueBuilder.durable(FILA_ATRASADOS_DLQ).build();
    }

    @Bean
    Binding bindingAtrasados() {
        return BindingBuilder.bind(filaAtrasados()).to(pedidosExchange()).with(RK_ATRASADO);
    }

    @Bean
    Binding bindingDlq() {
        return BindingBuilder.bind(filaAtrasadosDlq()).to(deadLetterExchange()).with(FILA_ATRASADOS);
    }

    /** Usa o ObjectMapper do Spring Boot (datas em ISO-8601) e infere o tipo pelo parâmetro do listener. */
    @Bean
    MessageConverter messageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        typeMapper.setTrustedPackages("*");
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
