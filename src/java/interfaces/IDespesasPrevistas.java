/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package interfaces;

import java.util.Date;
import java.time.LocalDateTime;
import models.Funcionario;
import models.Item;
import services.FuncionarioService;

public interface IDespesasPrevistas {

    // Getters
    Integer getIdDespesasPrevistas();
    String getEventoRubrica();
    Item getItem();
    String getNumContratoNota();
    String getDescricaoContrato();
    Date getDataVencimento();
    String getObservacao();
    Integer getMesPrevisto();
    LocalDateTime getDataHoraPreenchimento();
    Funcionario getFuncionario();
    Integer getStatusEnvio();
    Integer getStatusGestor();

    // Setters
    void setIdDespesasPrevistas(Integer idDespesasPrevistas);
    void setEventoRubrica(String eventoRubrica);
    void setItem(Item item);
    void setNumContratoNota(String numContratoNota);
    void setDescricaoContrato(String descricaoContrato);
    void setDataVencimento(Date dataVencimento);
    void setObservacao(String observacao);
    void setMesPrevisto(Integer mesPrevisto);
    void setDataHoraPreenchimento(LocalDateTime dataHoraPreenchimento);
    void setFuncionario(Funcionario funcionario);
    void setStatusEnvio(Integer statusEnvio);
    void setStatusGestor(Integer statusGestor);
}
