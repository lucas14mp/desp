package models;

import interfaces.IDespesasPrevistas;
import java.time.LocalDateTime;
import java.util.Date;
import interfaces.IDispendio;

public class DispendioAudit implements IDispendio {

    private Integer idDispendio;
    private Item item;
    private LocalDateTime dataHoraPreenchimento;
    private String naturezaDespesa;
    private String situacaoDespesa;
    private String alcadaDespesa;
    private Date dataDeliberacao;
    private Double indicePrevisto;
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
    private DespesasPrevistasAudit despesasPrevistasAudit;
    private Integer statusGestor;
    private Integer statusEnvio;
    private Integer anoReferencia;

    public DispendioAudit() {
    }

    // Getters obrigatórios da interface
    @Override
    public Integer getIdDispendio() {
        return idDispendio;
    }

    @Override
    public Item getItem() {
        return this.item;
    }

    @Override
    public LocalDateTime getDataHoraPreenchimento() {
        return dataHoraPreenchimento;
    }

    @Override
    public String getNaturezaDespesa() {
        return naturezaDespesa;
    }

    @Override
    public String getSituacaoDespesa() {
        return situacaoDespesa;
    }

    @Override
    public String getAlcadaDespesa() {
        return alcadaDespesa;
    }

    @Override
    public Date getDataDeliberacao() {
        return dataDeliberacao;
    }

    @Override
    public Double getIndicePrevisto() {
        return indicePrevisto;
    }

    @Override
    public Double getJaneiro() {
        return janeiro;
    }

    @Override
    public Double getFevereiro() {
        return fevereiro;
    }

    @Override
    public Double getMarco() {
        return marco;
    }

    @Override
    public Double getAbril() {
        return abril;
    }

    @Override
    public Double getMaio() {
        return maio;
    }

    @Override
    public Double getJunho() {
        return junho;
    }

    @Override
    public Double getJulho() {
        return julho;
    }

    @Override
    public Double getAgosto() {
        return agosto;
    }

    @Override
    public Double getSetembro() {
        return setembro;
    }

    @Override
    public Double getOutubro() {
        return outubro;
    }

    @Override
    public Double getNovembro() {
        return novembro;
    }

    @Override
    public Double getDezembro() {
        return dezembro;
    }

    @Override
    public Funcionario getFuncionario() {
        return funcionario;
    }

    @Override
    public Integer getStatusGestor() {
        return statusGestor;
    }

    @Override
    public Integer getStatusEnvio() {
        return statusEnvio;
    }

    @Override
    public Integer getAnoReferencia() {
        return anoReferencia;
    }

    @Override
    public IDespesasPrevistas getDespesasPrevistas() {
        return despesasPrevistasAudit;
    }

    // Setters
    @Override
    public void setIdDispendio(Integer idDispendio) {
        this.idDispendio = idDispendio;
    }

    @Override
    public void setItem(Item item) {
        this.item = item;
    }

    @Override
    public void setDataHoraPreenchimento(LocalDateTime dataHoraPreenchimento) {
        this.dataHoraPreenchimento = dataHoraPreenchimento;
    }

    @Override
    public void setNaturezaDespesa(String naturezaDespesa) {
        this.naturezaDespesa = naturezaDespesa;
    }

    @Override
    public void setSituacaoDespesa(String situacaoDespesa) {
        this.situacaoDespesa = situacaoDespesa;
    }

    @Override
    public void setAlcadaDespesa(String alcadaDespesa) {
        this.alcadaDespesa = alcadaDespesa;
    }

    @Override
    public void setDataDeliberacao(Date dataDeliberacao) {
        this.dataDeliberacao = dataDeliberacao;
    }

    public void setIndicePrevisto(Double indicePrevisto) {
        this.indicePrevisto = indicePrevisto;
    }

    @Override
    public void setJaneiro(Double janeiro) {
        this.janeiro = janeiro;
    }

    @Override
    public void setFevereiro(Double fevereiro) {
        this.fevereiro = fevereiro;
    }

    @Override
    public void setMarco(Double marco) {
        this.marco = marco;
    }

    @Override
    public void setAbril(Double abril) {
        this.abril = abril;
    }

    @Override
    public void setMaio(Double maio) {
        this.maio = maio;
    }

    @Override
    public void setJunho(Double junho) {
        this.junho = junho;
    }

    @Override
    public void setJulho(Double julho) {
        this.julho = julho;
    }

    @Override
    public void setAgosto(Double agosto) {
        this.agosto = agosto;
    }

    @Override
    public void setSetembro(Double setembro) {
        this.setembro = setembro;
    }

    @Override
    public void setOutubro(Double outubro) {
        this.outubro = outubro;
    }

    @Override
    public void setNovembro(Double novembro) {
        this.novembro = novembro;
    }

    @Override
    public void setDezembro(Double dezembro) {
        this.dezembro = dezembro;
    }

    @Override
    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }

    @Override
    public void setDespesasPrevistas(IDespesasPrevistas despesasPrevistas) {
        this.despesasPrevistasAudit = (DespesasPrevistasAudit) despesasPrevistas;
    }

    @Override
    public void setStatusGestor(Integer statusGestor) {
        this.statusGestor = statusGestor;
    }

    @Override
    public void setStatusEnvio(Integer statusEnvio) {
        this.statusEnvio = statusEnvio;
    }

    @Override
    public void setAnoReferencia(Integer anoReferencia) {
        this.anoReferencia = anoReferencia;
    }

    // Getter específico da classe
    public DespesasPrevistasAudit getDespesasPrevistasAudit() {
        return despesasPrevistasAudit;
    }

}
