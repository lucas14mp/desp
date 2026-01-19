package interfaces;

import java.time.LocalDateTime;
import java.util.Date;
import models.Item;
import models.Funcionario;

public interface IDispendio {

    // Getters
    Integer getIdDispendio();
    Item getItem();
    LocalDateTime getDataHoraPreenchimento();
    String getNaturezaDespesa();
    String getSituacaoDespesa();
    String getAlcadaDespesa();
    Date getDataDeliberacao();
    Double getIndicePrevisto();
    Double getJaneiro();
    Double getFevereiro();
    Double getMarco();
    Double getAbril();
    Double getMaio();
    Double getJunho();
    Double getJulho();
    Double getAgosto();
    Double getSetembro();
    Double getOutubro();
    Double getNovembro();
    Double getDezembro();
    Funcionario getFuncionario();
    Integer getStatusGestor();
    Integer getStatusEnvio();
    Integer getAnoReferencia();
    IDespesasPrevistas getDespesasPrevistas();

    // Setters
    void setIdDispendio(Integer idDispendio);
    void setItem(Item item);
    void setDataHoraPreenchimento(LocalDateTime dataHoraPreenchimento);
    void setNaturezaDespesa(String naturezaDespesa);
    void setSituacaoDespesa(String situacaoDespesa);
    void setAlcadaDespesa(String alcadaDespesa);
    void setDataDeliberacao(Date dataDeliberacao);
    void setIndicePrevisto(Double indicePrevisto);
    void setJaneiro(Double janeiro);
    void setFevereiro(Double fevereiro);
    void setMarco(Double marco);
    void setAbril(Double abril);
    void setMaio(Double maio);
    void setJunho(Double junho);
    void setJulho(Double julho);
    void setAgosto(Double agosto);
    void setSetembro(Double setembro);
    void setOutubro(Double outubro);
    void setNovembro(Double novembro);
    void setDezembro(Double dezembro);
    void setFuncionario(Funcionario funcionario);
    void setStatusGestor(Integer statusGestor);
    void setStatusEnvio(Integer statusEnvio);
    void setAnoReferencia(Integer anoReferencia);
    void setDespesasPrevistas(IDespesasPrevistas despesasPrevistas);

//    public IDespesasPrevistas getDespesasPrevistas();
}
