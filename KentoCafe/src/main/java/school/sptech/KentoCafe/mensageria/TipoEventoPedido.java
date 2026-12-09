package school.sptech.KentoCafe.mensageria;

public enum TipoEventoPedido {
    PEDIDO_CRIADO("pedido.criado"),
    PEDIDO_CONCLUIDO("pedido.concluido"),
    PEDIDO_CANCELADO("pedido.cancelado");

    private final String routingKey;

    TipoEventoPedido(String routingKey) {
        this.routingKey = routingKey;
    }

    public String routingKey() {
        return routingKey;
    }
}
