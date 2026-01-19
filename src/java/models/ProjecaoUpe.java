package models;

import java.time.LocalDateTime;

public class ProjecaoUpe {

    private Integer idProjecao;
    private String itemUpe; // isso aqui deveria ser um obj?
    private LocalDateTime dataHoraPreenchimento;
    private Double janeiro;
    private Double fevereiro;
    private Double marco;
    private Double abril;
    private Double maio;
    private Double junho;
    private Double julho;
    private Double agosto;
    private Double setembro;
    private Double outubro;
    private Double novembro;
    private Double dezembro;
    private Funcionario funcionario;
    private String justificativa;
    private Integer anoItem;
    private Integer statusGestor;
    private Integer statusEnvio;

    // Construtor
    public ProjecaoUpe() {

    }

    public Integer getIdProjecao() {
        return idProjecao;
    }

    public void setIdProjecao(Integer idProjecao) {
        this.idProjecao = idProjecao;
    }

    
    public String getItemUpe() {
        return itemUpe;
    }

    public void setItemUpe(String itemUpe) {
        this.itemUpe = itemUpe;
    }

    public Double getJaneiro() {
        return janeiro;
    }

    public void setJaneiro(Double janeiro) {
        this.janeiro = janeiro;
    }

    public Double getFevereiro() {
        return fevereiro;
    }

    public void setFevereiro(Double fevereiro) {
        this.fevereiro = fevereiro;
    }

    public Double getMarco() {
        return marco;
    }

    public void setMarco(Double marco) {
        this.marco = marco;
    }

    public Double getAbril() {
        return abril;
    }

    public void setAbril(Double abril) {
        this.abril = abril;
    }

    public Double getMaio() {
        return maio;
    }

    public void setMaio(Double maio) {
        this.maio = maio;
    }

    public Double getJunho() {
        return junho;
    }

    public void setJunho(Double junho) {
        this.junho = junho;
    }

    public Double getJulho() {
        return julho;
    }

    public void setJulho(Double julho) {
        this.julho = julho;
    }

    public Double getAgosto() {
        return agosto;
    }

    public void setAgosto(Double agosto) {
        this.agosto = agosto;
    }

    public Double getSetembro() {
        return setembro;
    }

    public void setSetembro(Double setembro) {
        this.setembro = setembro;
    }

    public Double getOutubro() {
        return outubro;
    }

    public void setOutubro(Double outubro) {
        this.outubro = outubro;
    }

    public Double getNovembro() {
        return novembro;
    }

    public void setNovembro(Double novembro) {
        this.novembro = novembro;
    }

    public Double getDezembro() {
        return dezembro;
    }

    public void setDezembro(Double dezembro) {
        this.dezembro = dezembro;
    }

    public LocalDateTime getDataHoraPreenchimento() {
        return dataHoraPreenchimento;
    }

    public void setDataHoraPreenchimento(LocalDateTime dataHoraPreenchimento) {
        this.dataHoraPreenchimento = dataHoraPreenchimento;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public void setJustificativa(String justificativa) {
        this.justificativa = justificativa;
    }

    public Integer getAnoItem() {
        return anoItem;
    }

    public void setAnoItem(Integer anoItem) {
        this.anoItem = anoItem;
    }

    public Integer getStatusGestor() {
        return statusGestor;
    }

    public void setStatusGestor(Integer statusGestor) {
        this.statusGestor = statusGestor;
    }

    public Integer getStatusEnvio() {
        return statusEnvio;
    }

    public void setStatusEnvio(Integer statusEnvio) {
        this.statusEnvio = statusEnvio;
    }

    @Override
    public String toString() {
        return "ProjecaoUpe{"
                + "itemUpe='" + itemUpe + '\''
                + ", dataHoraPreenchimento=" + dataHoraPreenchimento
                + ", janeiro=" + janeiro
                + ", fevereiro=" + fevereiro
                + ", marco=" + marco
                + ", abril=" + abril
                + ", maio=" + maio
                + ", junho=" + junho
                + ", julho=" + julho
                + ", agosto=" + agosto
                + ", setembro=" + setembro
                + ", outubro=" + outubro
                + ", novembro=" + novembro
                + ", dezembro=" + dezembro
                + ", funcionario=" + funcionario
                + ", justificativa='" + justificativa + '\''
                + ", anoItem=" + anoItem
                + ", statusGestor=" + statusGestor
                + ", statusEnvio=" + statusEnvio
                + '}';
    }

}

