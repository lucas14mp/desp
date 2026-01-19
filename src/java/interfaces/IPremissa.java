/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package interfaces;

import java.time.LocalDateTime;
import models.Funcionario;
import models.Dependencia;

public interface IPremissa{
    
    
    // Getters
    Integer getIdPremissa();
    LocalDateTime getDataHoraPreenchimento();
    String getPremissa();
    Funcionario getFuncionario();
    Dependencia getDependencia();
    Integer getStatusGestor();

    // Setters
    void setIdPremissa(Integer idPremissa);
    void setDataHoraPreenchimento(LocalDateTime dataHoraPreenchimento);
    void setPremissa(String premissa);
    void setFuncionario(Funcionario funcionario);
    void setDependencia(Dependencia dependencia);
    void setStatusGestor(Integer statusGestor);

    
}
