package ordemservico.modelo;

/**
 * Representa uma ordem de serviço da loja: um aparelho que entrou pra conserto,
 * com os dados do cliente e o que está sendo feito nele.
 */
public class OrdemServico {

    private int id;
    private String cliente;
    private String telefone;
    private String aparelho;
    private String defeito;
    private String pecaUsada;
    private double valor;
    private String status;
    private String dataEntrada;
    private String dataSaida;

    public OrdemServico() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getAparelho() {
        return aparelho;
    }

    public void setAparelho(String aparelho) {
        this.aparelho = aparelho;
    }

    public String getDefeito() {
        return defeito;
    }

    public void setDefeito(String defeito) {
        this.defeito = defeito;
    }

    public String getPecaUsada() {
        return pecaUsada;
    }

    public void setPecaUsada(String pecaUsada) {
        this.pecaUsada = pecaUsada;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(String dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public String getDataSaida() {
        return dataSaida;
    }

    public void setDataSaida(String dataSaida) {
        this.dataSaida = dataSaida;
    }
}
