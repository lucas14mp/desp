package services;

import com.fasterxml.jackson.core.JsonProcessingException;
import conexao.Conexao;
import dao.ProjecaoDAO;
import models.Projecao;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import models.GrupoItem;
import models.Item;
import models.Orcado;
import models.Realizado;
import utilities.SerializationUtil;

public class ProjecaoService {

    public static void salvarProjecoes(List<Projecao> projecoes) throws SQLException {
        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();
            Integer diaAtual = dataHoraPreenchimento.getDayOfMonth();
            Integer mesAtual = dataHoraPreenchimento.getMonthValue();
            Integer anoAtual = dataHoraPreenchimento.getYear();

            for (Projecao projecao : projecoes) {
                projecao.setDataHoraPreenchimento(dataHoraPreenchimento);
                if (mesAtual == 12) {
                    if (diaAtual > 20) {
                        projecao.setAnoItem(anoAtual + 1);
                    } else {
                        projecao.setAnoItem(anoAtual);
                    }
                } else {
                    projecao.setAnoItem(anoAtual);
                }
                adicionarProjecao(projecao);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(ProjecaoService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarProjecoes(List<Projecao> projecoes) throws SQLException {
        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (Projecao projecao : projecoes) {
                projecao.setDataHoraPreenchimento(dataHoraPreenchimento);
                atualizarProjecao(projecao);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(ProjecaoService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static String obterDadosProjecaoPorDependencia(int dependencia) throws SQLException, JsonProcessingException {
        
        List<Item> listaItens = ItemService.obterItensPorDependencia(dependencia);
        List<Projecao> listaProjecoes = obterProjecoesPorDependencia(dependencia, listaItens);
        List<GrupoItem> listaGruposItem = GrupoItemService.obterGrupoItensPorDependencia(dependencia);
        List<Realizado> listaRealizados = RealizadoService.obterRealizadosPorDependencia(dependencia);

        List<Map<String, Object>> grupos = new ArrayList<>();
        for (GrupoItem grupo : listaGruposItem) {
            Map<String, Object> grupoMap = new HashMap<>();
            grupoMap.put("nomeGrupo", grupo.getNomeGrupo());
            grupoMap.put("dependencia", dependencia);
            List<Map<String, Object>> itens = new ArrayList<>();
            for (Item item : listaItens) {
                if (Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo())) {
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

        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));

        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(grupos);
        System.out.println(jsonString);

        return jsonString;
    }

    public static String obterDadosProjecaoTodasDependencias() throws SQLException, JsonProcessingException {
        // Pega todas as projeções de uma vez
        List<Projecao> listaProjecoes = obterTodasProjecoes();

        // Pega todos os itens, grupos e realizados sem filtrar por dependência
        List<Item> todosItens = ItemService.obterTodosItens();
        List<GrupoItem> todosGruposItem = GrupoItemService.obterTodosGrupos();
        List<Realizado> todosRealizados = RealizadoService.obterTodosRealizados();

        // Agrupa os dados por dependência para acesso rápido
     

        Map<Integer, List<Projecao>> projecoesPorDependencia = new HashMap<>();

        if (listaProjecoes != null) {
            projecoesPorDependencia = listaProjecoes.stream()
                    .filter(projecao -> projecao.getItem() != null
                    && projecao.getItem().getDependencia() != null
                    && projecao.getItem().getDependencia().getPrefixo() != null)
                    .collect(Collectors.groupingBy(projecao -> projecao.getItem().getDependencia().getPrefixo()));
        }

        Map<Integer, List<Item>> itensPorDependencia = todosItens.stream()
                .collect(Collectors.groupingBy(item -> item.getDependencia().getPrefixo()));
        Map<Integer, List<GrupoItem>> gruposPorDependencia = todosGruposItem.stream()
                .collect(Collectors.groupingBy(grupo -> grupo.getDependencia().getPrefixo()));
        Map<Integer, List<Realizado>> realizadosPorDependencia = todosRealizados.stream()
                .collect(Collectors.groupingBy(realizado -> realizado.getItem().getDependencia().getPrefixo()));
        List<Map<String, Object>> gruposLista = new ArrayList<>();

        // Itera sobre todas as dependências presentes nas projeções
        for (Map.Entry<Integer, List<Projecao>> entry : projecoesPorDependencia.entrySet()) {
            int dependencia = entry.getKey();
            List<Projecao> projecoes = entry.getValue();

            List<Item> listaItens = itensPorDependencia.getOrDefault(dependencia, new ArrayList<>());
            List<GrupoItem> listaGruposItem = gruposPorDependencia.getOrDefault(dependencia, new ArrayList<>());
            List<Realizado> listaRealizados = realizadosPorDependencia.getOrDefault(dependencia, new ArrayList<>());

            for (GrupoItem grupo : listaGruposItem) {
                Map<String, Object> grupoMap = new HashMap<>();
                grupoMap.put("nomeGrupo", grupo.getNomeGrupo());
                grupoMap.put("dependencia", dependencia);
                List<Map<String, Object>> itens = new ArrayList<>();
                for (Item item : listaItens) {
                    if (Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo())) {
                        Map<String, Object> itemMap = new HashMap<>();
                        itemMap.put("numeroItem", item.getIdItem());
                        itemMap.put("nomeItem", item.getNomeItem());
                        Orcado orcado = OrcadoService.obterOrcadoPorItem(item.getIdItem());
                        itemMap.put("orcado", orcado.getValor());

                        Projecao projecaoEncontrada = projecoes.stream()
                                .filter(projecao -> Objects.equals(projecao.getItem().getIdItem(), item.getIdItem()))
                                .findFirst()
                                .orElse(null);
//                        System.out.println("Item ID: " + item.getIdItem() + " - Prefixo: " + item.getDependencia().getPrefixo());
//                        projecoes.forEach(p -> System.out.println("Projecao ID: " + p.getIdProjecao() + " - Item ID: " + p.getItem().getIdItem() + " - Prefixo: " + p.getItem().getDependencia().getPrefixo()));
                        Map<String, Object> valoresProjecaoMap = new HashMap<>();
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
//                            System.out.println("ta entrando onde ta null");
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
                        List<Map<String, Object>> valoresRealizado = listaRealizados.stream()
                                .filter(realizado -> Objects.equals(realizado.getItem().getIdItem(), item.getIdItem()))
                                .map(realizado -> {
                                    Map<String, Object> realizadoMap = new HashMap<>();
                                    realizadoMap.put("mesRealizado", realizado.getMesRealizado());
                                    realizadoMap.put("valorRealizado", realizado.getValor());
                                    return realizadoMap;
                                })
                                .collect(Collectors.toList());
                        itemMap.put("valoresRealizado", valoresRealizado);
                        itemMap.put("totalProjetadoPeriodoAnterior", calcularSomaProjecaoAnterior(item.getIdItem()));
                        itens.add(itemMap);
                    }
                }
                grupoMap.put("itens", itens);
                gruposLista.add(grupoMap);
            }
        }
        SerializationUtil serializationUtil = new SerializationUtil();

        serializationUtil.getObjectMapper()
                .setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        return serializationUtil.getObjectMapper()
                .writeValueAsString(gruposLista);
    }

    public static boolean verificarProjecoesNoPeriodo(List<Projecao> projecoes) {
        LocalDateTime hoje = LocalDateTime.now();
        LocalDateTime inicioPeriodo = null;
        LocalDateTime fimPeriodo = null;

        if (hoje.getMonth() == Month.DECEMBER && hoje.getDayOfMonth() >= 21) {
            inicioPeriodo = LocalDateTime.of(hoje.getYear(), Month.DECEMBER.getValue(), 21, 0, 0);
            fimPeriodo = LocalDateTime.of(hoje.getYear() + 1, Month.JANUARY.getValue(), 20, 23, 59, 59);
        } else if (hoje.getMonth() == Month.JANUARY && hoje.getDayOfMonth() <= 20) {
            inicioPeriodo = LocalDateTime.of(hoje.getYear() - 1, Month.DECEMBER.getValue(), 21, 0, 0);
            fimPeriodo = LocalDateTime.of(hoje.getYear(), Month.JANUARY.getValue(), 20, 23, 59, 59);
        }

        if (inicioPeriodo != null && fimPeriodo != null) {
            for (Projecao projecao : projecoes) {
                LocalDateTime dataProjecao = projecao.getDataHoraPreenchimento();
                if ((dataProjecao.isEqual(inicioPeriodo) || dataProjecao.isAfter(inicioPeriodo))
                        && (dataProjecao.isEqual(fimPeriodo) || dataProjecao.isBefore(fimPeriodo))) {
                    return true;
                }
            }
        }

        return false;
    }

    public static void atualizarProjecao(Projecao projecao) throws SQLException {
        ProjecaoDAO dao = new ProjecaoDAO();
        dao.updateProjecao(projecao);
    }

    public static void adicionarProjecao(Projecao projecao) throws SQLException {
        ProjecaoDAO dao = new ProjecaoDAO();
        dao.addProjecao(projecao);
    }

    public static List<Projecao> obterProjecoesPorDependencia(int dependencia, List<Item> itens) throws SQLException {
        ProjecaoDAO dao = new ProjecaoDAO();
        List<Projecao> listaSemStatusEnvio = dao.getProjecoesByDependencia(null, null, dependencia, itens);
        return dao.verificarProjecoes(listaSemStatusEnvio);
    }

    public static List<Projecao> obterTodasProjecoes() {
//        System.out.println("to chamando service");
        ProjecaoDAO dao = new ProjecaoDAO();

        List<Projecao> listaSemStatusEnvio = dao.getAllProjecoes(null);
        return dao.verificarProjecoes(listaSemStatusEnvio);
    }

    public static double calcularSomaProjecaoAnterior(int idItem) throws SQLException {
        ProjecaoDAO dao = new ProjecaoDAO();
        return dao.calcularSomaProjecao(dao.getProjecaoAnteriorParaSomar(idItem));
    }

    public static void validarStatusGestor(int prefixo, List<Item> itens) {
        ProjecaoDAO dao = new ProjecaoDAO();
        dao.validacaoStatusGestor(prefixo, itens);
    }

    public static void aprovarJustificativa(int prefixoDependencia, String visao) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
