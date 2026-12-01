package br.com.linhafina.model;

public class OrdemServico {

    private int id;
    private String codigo;
    private Cliente cliente;
    private String descricaoServico;
    private double valor;
    private String dataEntrada;
    private String dataPrevistaEntrega;
    private String status;

    public OrdemServico() {
        this.cliente = new Cliente();
        this.status = "PENDENTE";
    }

    public OrdemServico(Cliente cliente, String descricaoServico, double valor,
                        String dataEntrada, String dataPrevistaEntrega) {
        this.cliente = cliente;
        this.descricaoServico = descricaoServico;
        this.valor = valor;
        this.dataEntrada = dataEntrada;
        this.dataPrevistaEntrega = dataPrevistaEntrega;
        this.status = "PENDENTE";
    }

    public String getStatusRotulo() {
        if ("EM_ANDAMENTO".equals(status)) {
            return "Em andamento";
        }
        if ("CONCLUIDA".equals(status)) {
            return "Concluída";
        }
        if ("CANCELADA".equals(status)) {
            return "Cancelada";
        }
        return "Pendente";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getDescricaoServico() {
        return descricaoServico;
    }

    public void setDescricaoServico(String descricaoServico) {
        this.descricaoServico = descricaoServico;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public String getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(String dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public String getDataPrevistaEntrega() {
        return dataPrevistaEntrega;
    }

    public void setDataPrevistaEntrega(String dataPrevistaEntrega) {
        this.dataPrevistaEntrega = dataPrevistaEntrega;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
