package models;

import interfaces.IDespesasPrevistas;
import java.time.LocalDateTime;
import java.util.Date;

public class DespesasPrevistas implements IDespesasPrevistas {

    private Integer idDespesasPrevistas;
    private String eventoRubrica;
    private Item item;
    private String numContratoNota;
    private String descricaoContrato;
    private Date dataVencimento;
    private String observacao;
    private Integer mesPrevisto;
    private LocalDateTime dataHoraPreenchimento;
    private Funcionario funcionario;
    private Integer statusEnvio;
    private Integer statusGestor;

    // Getters
    @Override
    public Integer getIdDespesasPrevistas() {
        return idDespesasPrevistas;
    }

    @Override
    public String getEventoRubrica() {
        return eventoRubrica;
    }

    @Override
    public Item getItem() {
        return this.item;
    }

    @Override
    public String getNumContratoNota() {
        return numContratoNota;
    }

    @Override
    public String getDescricaoContrato() {
        return descricaoContrato;
    }

    @Override
    public Date getDataVencimento() {
        return dataVencimento;
    }

    @Override
    public String getObservacao() {
        return observacao;
    }

    @Override
    public Integer getMesPrevisto() {
        return mesPrevisto;
    }

    @Override
    public LocalDateTime getDataHoraPreenchimento() {
        return dataHoraPreenchimento;
    }

    @Override
    public Funcionario getFuncionario() {
        return funcionario;
    }

    @Override
    public Integer getStatusEnvio() {
        return statusEnvio;
    }

    @Override
    public Integer getStatusGestor() {
        return statusGestor;
    }

    // Setters
    public void setIdDespesasPrevistas(Integer idDespesasPrevistas) {
        this.idDespesasPrevistas = idDespesasPrevistas;
    }

    public void setEventoRubrica(String eventoRubrica) {
        this.eventoRubrica = eventoRubrica;
    }

    @Override
    public void setItem(Item item) {
        this.item = item;
    }

    public void setNumContratoNota(String numContratoNota) {
        this.numContratoNota = numContratoNota;
    }

    public void setDescricaoContrato(String descricaoContrato) {
        this.descricaoContrato = descricaoContrato;
    }

    public void setDataVencimento(Date dataVencimento) {
        this.dataVencimento = dataVencimento;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public void setMesPrevisto(Integer mesPrevisto) {
        this.mesPrevisto = mesPrevisto;
    }

    public void setDataHoraPreenchimento(LocalDateTime dataHoraPreenchimento) {
        this.dataHoraPreenchimento = dataHoraPreenchimento;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }

    public void setStatusEnvio(Integer statusEnvio) {
        this.statusEnvio = statusEnvio;
    }

    public void setStatusGestor(Integer statusGestor) {
        this.statusGestor = statusGestor;
    }

    @Override
    public String toString() {
        return "DespesasPrevistas{" + "idDespesasPrevistas=" + idDespesasPrevistas + ", eventoRubrica=" + eventoRubrica + ", item=" + item + ", numContratoNota=" + numContratoNota + ", descricaoContrato=" + descricaoContrato + ", dataVencimento=" + dataVencimento + ", observacao=" + observacao + ", mesPrevisto=" + mesPrevisto + ", dataHoraPreenchimento=" + dataHoraPreenchimento + ", funcionario=" + funcionario + ", statusEnvio=" + statusEnvio + ", statusGestor=" + statusGestor + '}';
    }
    
    
}
