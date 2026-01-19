/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.time.LocalDateTime;
import java.util.Date;

/**
 *
 * @author T1092408
 */
public class JustificativaMesAnterior {

    private Integer idJustificativa;
    private Date dataJustificativa;
    private LocalDateTime dataHoraPreenchimento;
    private String justificativaRealizRealiz;
    private String justificativaOrcRealiz;
    private Item item;
    private Funcionario funcionario;
    private Integer statusGestor;
    private Integer statusEnvio;

    public JustificativaMesAnterior() {
    }

    public Integer getIdJustificativa() {
        return idJustificativa;
    }

    public void setIdJustificativa(Integer idJustificativa) {
        this.idJustificativa = idJustificativa;
    }

    public Date getDataJustificativa() {
        return dataJustificativa;
    }

    public void setDataJustificativa(Date dataJustificativa) {
        this.dataJustificativa = dataJustificativa;
    }

    public LocalDateTime getDataHoraPreenchimento() {
        return dataHoraPreenchimento;
    }

    public void setDataHoraPreenchimento(LocalDateTime dataHoraPreenchimento) {
        this.dataHoraPreenchimento = dataHoraPreenchimento;
    }

    public String getJustificativaRealizRealiz() {
        return justificativaRealizRealiz;
    }

    public void setJustificativaRealizRealiz(String justificativaRealizRealiz) {
        this.justificativaRealizRealiz = justificativaRealizRealiz;
    }

    public String getJustificativaOrcRealiz() {
        return justificativaOrcRealiz;
    }

    public void setJustificativaOrcRealiz(String justificativaOrcRealiz) {
        this.justificativaOrcRealiz = justificativaOrcRealiz;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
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
        return "JustificativaMes{" + "idJustificativa=" + idJustificativa + ", dataJustificativa=" + dataJustificativa + ", dataHoraPreenchimento=" + dataHoraPreenchimento + ", justificativaRealizRealiz=" + justificativaRealizRealiz + ", justificativaOrcRealiz=" + justificativaOrcRealiz + ", item=" + item + ", funcionario=" + funcionario + '}';
    }

}
