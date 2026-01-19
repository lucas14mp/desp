package services;

import com.fasterxml.jackson.core.JsonProcessingException;
import conexao.Conexao;
import dao.ProjecaoUpeDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import models.Empresa;
import models.GrupoItem;
import models.Item;
import models.Orcado;
import models.OrcadoUpe;
import models.Projecao;
import models.ProjecaoUpe;
import models.Realizado;
import models.RealizadoUpe;
import static services.ProjecaoService.calcularSomaProjecaoAnterior;
import static services.ProjecaoService.obterProjecoesPorDependencia;
import utilities.SerializationUtil;

public class ProjecaoUpeService {

    public static void salvarProjecoes(List<ProjecaoUpe> projecoesUpe, String visao) throws SQLException {
        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();
            Integer diaAtual = dataHoraPreenchimento.getDayOfMonth();
            Integer mesAtual = dataHoraPreenchimento.getMonthValue();
            Integer anoAtual = dataHoraPreenchimento.getYear();

            for (ProjecaoUpe projecaoUpe : projecoesUpe) {
                projecaoUpe.setDataHoraPreenchimento(dataHoraPreenchimento);
                if (mesAtual == 12) {
                    if (diaAtual > 20) {
                        projecaoUpe.setAnoItem(anoAtual + 1);
                    } else {
                        projecaoUpe.setAnoItem(anoAtual);
                    }
                } else {
                    projecaoUpe.setAnoItem(anoAtual);
                }
                adicionarProjecaoUpe(projecaoUpe, visao);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(ProjecaoUpeService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarProjecoes(List<ProjecaoUpe> projecoesUpe, String visao) throws SQLException {
        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (ProjecaoUpe projecaoUpe : projecoesUpe) {
                projecaoUpe.setDataHoraPreenchimento(dataHoraPreenchimento);
                atualizarProjecaoUpe(projecaoUpe, visao);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(ProjecaoUpeService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static String obterDadosProjecaoUpePelaVisao(String visao) throws SQLException, JsonProcessingException {
        String json = null;
        int codVisao;
        switch (visao) {
            case "gerencial":
                codVisao = 1;

                List<ProjecaoUpe> listaProjecoesUpe = obterProjecoesUpePelaVisao(visao);
                List<Empresa> listaEmpresas = EmpresaService.obterEmpresasPeloCodVisao(codVisao);
                List<Map<String, Object>> empresas = new ArrayList<>();
                for (Empresa e : listaEmpresas) {
                    List<RealizadoUpe> listaRealizadosUpe = RealizadoUpeService.obterRealizadosPelaEmpresa(e.getItemUpe());

                    Map<String, Object> empresaMap = new HashMap<>();
                    empresaMap.put("prefixo", e.getPrefixo());
                    empresaMap.put("tipo", e.getTipo());
                    empresaMap.put("itemUpe", e.getItemUpe());
                    empresaMap.put("nomeEmpresa", e.getNomeEmpresa());

                    OrcadoUpe orcado = OrcadoUpeService.obterOrcadoPelaEmpresa(e.getItemUpe());
//                    System.out.println("item que nao tem orcado:  " + e.getItemUpe());
                    empresaMap.put("orcado", orcado.getValor());

                    Map<String, Object> projecaoMap = new HashMap<>();

                    // Utiliza um Stream para encontrar a primeira projeção na listaProjecoes
                    // onde o id do item da projeção é igual ao id do item fornecido.
                    // Se encontrar, retorna a projeção; caso contrário, retorna null.
                    ProjecaoUpe p = listaProjecoesUpe.stream()
                            .filter(projecaoUpe -> Objects.equals(projecaoUpe.getItemUpe(), e.getItemUpe()))
                            .findFirst()
                            .orElse(null);
                    /*
                    1. Se a projeção não for encontrada pois está entre o período 21/12/ano e 20/01/ano + 1, são enviados valores nulos para preenchimento.
                    2. Se a projeção não for encontrada pois não tem projeção no período anterior, logo é um item novo. São enviados valores nulos para preenchimento.
                     */
                    if (p != null) {
                        projecaoMap.put("janeiro", p.getJaneiro());
                        projecaoMap.put("fevereiro", p.getFevereiro());
                        projecaoMap.put("marco", p.getMarco());
                        projecaoMap.put("abril", p.getAbril());
                        projecaoMap.put("maio", p.getMaio());
                        projecaoMap.put("junho", p.getJunho());
                        projecaoMap.put("julho", p.getJulho());
                        projecaoMap.put("agosto", p.getAgosto());
                        projecaoMap.put("setembro", p.getSetembro());
                        projecaoMap.put("outubro", p.getOutubro());
                        projecaoMap.put("novembro", p.getNovembro());
                        projecaoMap.put("dezembro", p.getDezembro());
                        empresaMap.put("statusGestor", p.getStatusGestor());
                        empresaMap.put("nomeFuncionario", p.getFuncionario().getNome());
                        empresaMap.put("dataHoraPreenchimento", p.getDataHoraPreenchimento());
                        empresaMap.put("statusEnvio", p.getStatusEnvio());
                        empresaMap.put("idProjecao", p.getIdProjecao());
                        empresaMap.put("justificativa", p.getJustificativa()); 
                    } else {
                        projecaoMap.put("janeiro", null);
                        projecaoMap.put("fevereiro", null);
                        projecaoMap.put("marco", null);
                        projecaoMap.put("abril", null);
                        projecaoMap.put("maio", null);
                        projecaoMap.put("junho", null);
                        projecaoMap.put("julho", null);
                        projecaoMap.put("agosto", null);
                        projecaoMap.put("setembro", null);
                        projecaoMap.put("outubro", null);
                        projecaoMap.put("novembro", null);
                        projecaoMap.put("dezembro", null);
                        empresaMap.put("statusGestor", 0);
                        empresaMap.put("nomeFuncionario", "");
                        empresaMap.put("dataHoraPreenchimento", null);
                        empresaMap.put("statusEnvio", 0);
                        empresaMap.put("idProjecao", 0);
                        empresaMap.put("justificativa", "");
                    }
                    empresaMap.put("valoresProjecao", projecaoMap);
                    List<Map<String, Object>> valoresRealizado = new ArrayList<>();
                    for (RealizadoUpe realizado : listaRealizadosUpe) {
                        if (Objects.equals(realizado.getEmpresa().getItemUpe(), e.getItemUpe())) {
                            Map<String, Object> realizadoMap = new HashMap<>();
                            realizadoMap.put("mesRealizado", realizado.getMesRealizado());
                            realizadoMap.put("valorRealizado", realizado.getValor());
                            valoresRealizado.add(realizadoMap);
                        }
                    }

                    empresaMap.put("valoresRealizado", valoresRealizado);

                    empresaMap.put("totalProjetadoPeriodoAnterior", calcularSomaProjecoesUpe(visao, e.getItemUpe()));
                    empresas.add(empresaMap);
                }

                List<Item> listaItens = ItemService.obterItensPorDependencia(9510);
                List<Projecao> listaProjecoes = obterProjecoesPorDependencia(9510, listaItens);
                GrupoItem grupoItem = GrupoItemService.obterGrupoItemPeloId(40);
                List<Realizado> listaRealizados = RealizadoService.obterRealizadosPorDependencia(9510);

                List<Map<String, Object>> grupos = new ArrayList<>();

                if (grupoItem != null) {
                    Map<String, Object> grupoMap = new HashMap<>();
                    grupoMap.put("nomeGrupo", grupoItem.getNomeGrupo());
                    grupoMap.put("dependencia", 9510);
                    List<Map<String, Object>> itens = new ArrayList<>();

                    for (Item item : listaItens) {
                        if (Objects.equals(item.getGrupoItem().getIdGrupo(), grupoItem.getIdGrupo())) {
                            Map<String, Object> itemMap = new HashMap<>();
                            itemMap.put("numeroItem", item.getIdItem());
                            itemMap.put("nomeItem", item.getNomeItem());

                            Orcado orcado = OrcadoService.obterOrcadoPorItem(item.getIdItem());
                            itemMap.put("orcado", orcado.getValor());
                            Map<String, Object> valoresProjecaoMap = new HashMap<>();

                            // Utiliza um Stream para encontrar a primeira projeção na listaProjecoes
                            // onde o id do item da projeção é igual ao id do item fornecido.
                            // Se encontrar, retorna a projeção; caso contrário, retorna null.
                            Projecao projecaoEncontrada = listaProjecoes.stream()
                                    .filter(projecao -> Objects.equals(projecao.getItem().getIdItem(), item.getIdItem()))
                                    .findFirst()
                                    .orElse(null);
                            if (projecaoEncontrada != null) {
                                valoresProjecaoMap.put("janeiro", projecaoEncontrada.getJaneiro());
                                valoresProjecaoMap.put("fevereiro", projecaoEncontrada.getFevereiro());
                                valoresProjecaoMap.put("marco", projecaoEncontrada.getMarco());
                                valoresProjecaoMap.put("abril", projecaoEncontrada.getAbril());
                                valoresProjecaoMap.put("maio", projecaoEncontrada.getMaio());
                                valoresProjecaoMap.put("junho", projecaoEncontrada.getJunho());
                                valoresProjecaoMap.put("julho", projecaoEncontrada.getJulho());
                                valoresProjecaoMap.put("agosto", projecaoEncontrada.getAgosto());
                                valoresProjecaoMap.put("setembro", projecaoEncontrada.getSetembro());
                                valoresProjecaoMap.put("outubro", projecaoEncontrada.getOutubro());
                                valoresProjecaoMap.put("novembro", projecaoEncontrada.getNovembro());
                                valoresProjecaoMap.put("dezembro", projecaoEncontrada.getDezembro());
                                itemMap.put("statusGestor", projecaoEncontrada.getStatusGestor());
                                itemMap.put("nomeFuncionario", projecaoEncontrada.getFuncionario().getNome());
                                itemMap.put("dataHoraPreenchimento", projecaoEncontrada.getDataHoraPreenchimento());
                                itemMap.put("statusEnvio", projecaoEncontrada.getStatusEnvio());
                                itemMap.put("idProjecao", projecaoEncontrada.getIdProjecao());
                                itemMap.put("justificativa", projecaoEncontrada.getJustificativa());
                            } else {
                                /*
                            1. Se a projeção não for encontrada pois está entre o período 21/12/ano e 20/01/ano + 1, são enviados valores nulos para preenchimento.
                            2. Se a projeção não for encontrada pois não tem projeção no período anterior, logo é um item novo. São enviados valores nulos para preenchimento.
                                 */
                                valoresProjecaoMap.put("janeiro", null);
                                valoresProjecaoMap.put("fevereiro", null);
                                valoresProjecaoMap.put("marco", null);
                                valoresProjecaoMap.put("abril", null);
                                valoresProjecaoMap.put("maio", null);
                                valoresProjecaoMap.put("junho", null);
                                valoresProjecaoMap.put("julho", null);
                                valoresProjecaoMap.put("agosto", null);
                                valoresProjecaoMap.put("setembro", null);
                                valoresProjecaoMap.put("outubro", null);
                                valoresProjecaoMap.put("novembro", null);
                                valoresProjecaoMap.put("dezembro", null);
                                itemMap.put("statusGestor", 0);
                                itemMap.put("nomeFuncionario", "");
                                itemMap.put("dataHoraPreenchimento", null);
                                itemMap.put("statusEnvio", 0);
                                itemMap.put("idProjecao", 0);
                                itemMap.put("justificativa", "");
                            }
                            itemMap.put("valoresProjecao", valoresProjecaoMap);
                            List<Map<String, Object>> valoresRealizado = new ArrayList<>();
                            if (listaRealizados != null) {
                                for (Realizado realizado : listaRealizados) {
                                    if (Objects.equals(realizado.getItem().getIdItem(), item.getIdItem())) {
                                        Map<String, Object> realizadoMap = new HashMap<>();
                                        realizadoMap.put("mesRealizado", realizado.getMesRealizado());
                                        realizadoMap.put("valorRealizado", realizado.getValor());
                                        valoresRealizado.add(realizadoMap);
                                    }
                                }
                            } else {
                                // Não adicionar nada à lista valoresRealizado
                            }
                            itemMap.put("valoresRealizado", valoresRealizado);
                            itemMap.put("totalProjetadoPeriodoAnterior", calcularSomaProjecaoAnterior(item.getIdItem()));
                            itens.add(itemMap);
                        }
                    }

                    grupoMap.put("itens", itens);
                    grupos.add(grupoMap);
                }
                Map<String, Object> resultadoFinal = new HashMap<>();
                resultadoFinal.put("empresas", empresas);
                resultadoFinal.put("grupos", grupos);

                SerializationUtil serializationUtil = new SerializationUtil();
                serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
                json = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);

                break;
            case "societaria":
                codVisao = 0;
                // Implementação similar ao case "gerencial"
                listaProjecoesUpe = obterProjecoesUpePelaVisao(visao);
                listaEmpresas = EmpresaService.obterEmpresasPeloCodVisao(codVisao);

                empresas = new ArrayList<>();
                for (Empresa e : listaEmpresas) {
                    Map<String, Object> empresaMap = new HashMap<>();
                    empresaMap.put("ior", e.getIor());
                    empresaMap.put("tipo", e.getTipo());
                    empresaMap.put("itemUpe", e.getItemUpe());
                    empresaMap.put("nomeEmpresa", e.getNomeEmpresa());

                    Map<String, Object> projecaoMap = new HashMap<>();

                    ProjecaoUpe p = listaProjecoesUpe.stream()
                            .filter(projecaoUpe -> Objects.equals(projecaoUpe.getItemUpe(), e.getItemUpe()))
                            .findFirst()
                            .orElse(null);
                    if (p != null) {
                        projecaoMap.put("janeiro", p.getJaneiro());
                        projecaoMap.put("fevereiro", p.getFevereiro());
                        projecaoMap.put("marco", p.getMarco());
                        projecaoMap.put("abril", p.getAbril());
                        projecaoMap.put("maio", p.getMaio());
                        projecaoMap.put("junho", p.getJunho());
                        projecaoMap.put("julho", p.getJulho());
                        projecaoMap.put("agosto", p.getAgosto());
                        projecaoMap.put("setembro", p.getSetembro());
                        projecaoMap.put("outubro", p.getOutubro());
                        projecaoMap.put("novembro", p.getNovembro());
                        projecaoMap.put("dezembro", p.getDezembro());
                        empresaMap.put("statusGestor", p.getStatusGestor());
                        empresaMap.put("nomeFuncionario", p.getFuncionario().getNome());
                        empresaMap.put("dataHoraPreenchimento", p.getDataHoraPreenchimento());
                        empresaMap.put("statusEnvio", p.getStatusEnvio());
                        empresaMap.put("idProjecao", p.getIdProjecao());
                        empresaMap.put("justificativa", p.getJustificativa());
                    } else {
                        projecaoMap.put("janeiro", null);
                        projecaoMap.put("fevereiro", null);
                        projecaoMap.put("marco", null);
                        projecaoMap.put("abril", null);
                        projecaoMap.put("maio", null);
                        projecaoMap.put("junho", null);
                        projecaoMap.put("julho", null);
                        projecaoMap.put("agosto", null);
                        projecaoMap.put("setembro", null);
                        projecaoMap.put("outubro", null);
                        projecaoMap.put("novembro", null);
                        projecaoMap.put("dezembro", null);
                        empresaMap.put("statusGestor", 0);
                        empresaMap.put("nomeFuncionario", "");
                        empresaMap.put("dataHoraPreenchimento", null);
                        empresaMap.put("statusEnvio", 0);
                        empresaMap.put("idProjecao", 0);
                        empresaMap.put("justificativa", "");
                    }
                    empresaMap.put("valoresProjecao", projecaoMap);

                    empresaMap.put("totalProjetadoPeriodoAnterior", calcularSomaProjecoesUpe(visao, e.getItemUpe()));
                    empresas.add(empresaMap);
                }

                serializationUtil = new SerializationUtil();
                serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));

                json = serializationUtil.getObjectMapper().writeValueAsString(empresas);
                System.out.println("josn no service projecao upe: " + json);
                break;
            default:
                System.out.println("Visão inválida");
        }
        return json;
    }

    public static void atualizarProjecaoUpe(ProjecaoUpe projecaoUpe, String visao) throws SQLException {
        ProjecaoUpeDAO dao = new ProjecaoUpeDAO();
        dao.updateProjecaoUpe(projecaoUpe, visao);
    }

    public static void adicionarProjecaoUpe(ProjecaoUpe projecaoUpe, String visao) {
        ProjecaoUpeDAO dao = new ProjecaoUpeDAO();
        dao.addProjecaoUpe(projecaoUpe, visao);
    }

    public static List<ProjecaoUpe> obterProjecoesUpePelaVisao(String visao) {
        ProjecaoUpeDAO dao = new ProjecaoUpeDAO();
        List<ProjecaoUpe> listaSemStatusEnvio = dao.getProjecoesUpeByVisao(null, visao);
        return dao.verificarProjecoesUpe(listaSemStatusEnvio);
    }

    public static double calcularSomaProjecoesUpe(String visao, String itemUpe) throws SQLException {
        ProjecaoUpeDAO dao = new ProjecaoUpeDAO();
        return dao.calcularSomaProjecoesUpe(dao.getProjecoesUpeParaSomar(visao, itemUpe));
    }

//    public static List<ProjecaoUpe> adicionarStatusEnvioNasProjecoes(List<ProjecaoUpe> projecoesUpe) {
//        ProjecaoUpeDAO dao = new ProjecaoUpeDAO();
//        return dao.verificarProjecoesUpe(projecoesUpe);
//    }

    public static void validarStatusGestor(String visao) {
        ProjecaoUpeDAO dao = new ProjecaoUpeDAO();
        dao.validacaoStatusGestorUpe(visao);
    }

}
