    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import dao.JustificativaAnoDAO;
import dao.JustificativaAnoUpeDAO;
import models.JustificativaAno;
import models.JustificativaAnoUpe;
import dao.ProjetadoDAO;
import dao.RealizadoDAO;
import dao.OrcadoDAO;
import dao.OrcadoUpeDAO;
import dao.ProjetadoUpeDAO;
import dao.RealizadoUpeDAO;
import dao.ItemDAO;
import dao.EmpresaDAO;
import models.Projetado;
import utilities.ComparacoesUtil;
import java.time.LocalDate;
import java.time.ZoneId;
import models.OrcadoUpe;
import models.ProjetadoUpe;
import models.RealizadoUpe;
import models.Empresa;
import com.fasterxml.jackson.core.JsonProcessingException;
import conexao.Conexao;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import models.GrupoItem;
import models.Item;
import models.Orcado;
import models.Realizado;
import utilities.SerializationUtil;
import java.sql.Connection;
import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Collectors;
import java.text.ParseException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import utilities.DataHoraUtils;
import java.util.logging.Logger;
import java.util.logging.Level;

public class JustificativaAnoService {

    public static void salvarJustificativas(List<JustificativaAno> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaAno justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                Integer anoReferencia = justificativa.getPeriodoReferencia();
                // Monta a data com base no ano de referência
                String dataAno = anoReferencia + "-01-01";
                justificativa.setDataJustificativa(DataHoraUtils.formatStringToDate(dataAno));

                adicionarJustificativaAno(justificativa);
            }

            conn.commit();
        } catch (SQLException | ParseException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaAnoService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
    
    public static void salvarJustificativasUpe(List<JustificativaAnoUpe> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaAnoUpe justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                Integer anoReferencia = justificativa.getPeriodoReferencia();
                // Monta a data com base no ano de referência
                String dataAno = anoReferencia + "-01-01";
                justificativa.setDataJustificativa(DataHoraUtils.formatStringToDate(dataAno));

                adicionarJustificativaAnoUpe(justificativa);
            }

            conn.commit();
        } catch (SQLException | ParseException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaAnoService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

   

    public static void atualizarJustificativas(List<JustificativaAno> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaAno justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                atualizarJustificativaAno(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaAnoService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarJustificativasUpe(List<JustificativaAnoUpe> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaAnoUpe justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                atualizarJustificativaAnoUpe(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaAnoService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static String obterJustificativaAnoPorDependencia(int dependencia) throws SQLException, JsonProcessingException {
        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        // Define se deve incluir o ano anterior (apenas em janeiro)
        boolean incluirAnterior = (mesAtual == 1);
        int anoAnterior = anoAtual - 1;

        Map<String, Object> resultadoFinal = new HashMap<>();

        // ---------- ANO ATUAL ----------
        List<Map<String, Object>> gruposAtual = montarDadosJsonAnoAtualPorDependencia(anoAtual, dependencia);
        resultadoFinal.put("" + anoAtual, gruposAtual);

        // ---------- ANO ANTERIOR ----------
        if (incluirAnterior) {
            List<Map<String, Object>> gruposAnterior = montarDadosJsonAnoAnteriorPorDependencia(dependencia, anoAnterior);
            resultadoFinal.put("" + anoAnterior, gruposAnterior);
        }

        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);
        System.out.println("jsonString no service: " +jsonString);
        return jsonString;
    }

    private static List<Map<String, Object>> montarDadosJsonAnoAtualPorDependencia(int anoAtual, int dependencia) throws SQLException {
        List<Item> listaItens = ItemService.obterItensPorDependencia(dependencia);
        List<GrupoItem> listaGruposItem = GrupoItemService.obterGrupoItensPorDependencia(dependencia);
        List<JustificativaAno> listaJustificativas = obterJustificativasPorDependencia(listaItens, anoAtual);
        List<String> parametros = ComparacoesUtil.getParametrosAno();

        if (listaItens == null || listaGruposItem == null) {
            throw new IllegalStateException("Itens ou grupos não encontrados para a dependência " + dependencia);
        }

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoAnualRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoAnualOrcado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoAnualRealizadoGlobal = compararRealizadosEProjetadosPorItemAnoByDependencia(conn, conndb2, dependencia, anoAtual, parametros, listaItens);
//                PARTE 2 ()
            List<Map<String, Object>> comparacaoAnualOrcadoGlobal = compararProjetadosEOrcadosPorItemAnoByDependencia(conn, conndb2, dependencia, anoAtual, parametros, listaItens);

            for (Map<String, Object> comparacaoRealizado : comparacaoAnualRealizadoGlobal) {

                Item item = (Item) comparacaoRealizado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

//                PARTE 1 ()              
                Double diferencaRealizado = (Double) comparacaoRealizado.get("diferenca");
                Double percentualRealizado = (Double) comparacaoRealizado.get("percentual");

                boolean passouLimiteRealizado = diferencaRealizado != null && percentualRealizado != null
                        && (diferencaRealizado > mi || Math.abs(percentualRealizado) > 5.0);

                if (passouLimiteRealizado) {
                    if (!idsAdicionados.contains(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        idsAdicionados.add(idItem);
                    }
                    comparacaoAnualRealizado.put(idItem, comparacaoRealizado);
                }
            }

            for (Map<String, Object> comparacaoOrcado : comparacaoAnualOrcadoGlobal) {

                Item item = (Item) comparacaoOrcado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

//                PARTE 1 ()              
                Double diferencaOrcado = (Double) comparacaoOrcado.get("diferenca");
                Double percentualOrcado = (Double) comparacaoOrcado.get("percentual");

                boolean passouLimiteOrcado = diferencaOrcado != null && percentualOrcado != null
                        && (diferencaOrcado > mi || Math.abs(percentualOrcado) > 5.0);

                if (passouLimiteOrcado) {
                    if (!idsAdicionados.contains(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        idsAdicionados.add(idItem);
                    }
                    comparacaoAnualOrcado.put(idItem, comparacaoOrcado);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }

        for (GrupoItem grupo : listaGruposItem) {
            List<Item> itensValidos = itensFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());

            boolean grupoTemItens = itensValidos.stream()
                    .anyMatch(item -> Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo()));

            if (grupoTemItens) {
                gruposFiltradosPorDependencia.computeIfAbsent(dependencia, k -> new ArrayList<>()).add(grupo);
            }
        }

        // Etapa 3: Montar o JSON final
        List<Map<String, Object>> grupos = new ArrayList<>();
        List<Item> listaItensFiltrados = itensFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());
        List<GrupoItem> listaGruposFiltrados = gruposFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());

        for (GrupoItem grupo : listaGruposFiltrados) {
            Map<String, Object> grupoMap = new HashMap<>();
            grupoMap.put("nomeGrupo", grupo.getNomeGrupo());
            grupoMap.put("dependencia", dependencia);

            List<Map<String, Object>> itens = new ArrayList<>();

            for (Item item : listaItensFiltrados) {
                if (Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo())) {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("numeroItem", item.getIdItem());
                    itemMap.put("nomeItem", item.getNomeItem());

                    Map<String, Object> justificativaMap = new HashMap<>();
                    JustificativaAno justificativaEncontrada = listaJustificativas.stream()
                            .filter(j -> Objects.equals(j.getItem().getIdItem(), item.getIdItem()))
                            .findFirst()
                            .orElse(null);

                    if (justificativaEncontrada != null) {
                        justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                        justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                        justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                        justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                        justificativaMap.put("justificativaOrcRealiz", justificativaEncontrada.getJustificativaOrcRealiz());
                        justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                        justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                        justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
                    } else {
                        justificativaMap.put("idJustificativa", 0);
                        justificativaMap.put("dataJustificativa", null);
                        justificativaMap.put("dataHoraPreenchimento", null);
                        justificativaMap.put("justificativaRealizRealiz", "");
                        justificativaMap.put("justificativaOrcRealiz", "");
                        justificativaMap.put("nomeFuncionario", "");
                        justificativaMap.put("statusGestor", 0);
                        justificativaMap.put("statusEnvio", 0);
                    }

                    itemMap.put("justificativa", justificativaMap);

                    itemMap.put("comparacaoRealizado", comparacaoAnualRealizado.get(item.getIdItem()));
                    itemMap.put("comparacaoOrcado", comparacaoAnualOrcado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", anoAtual);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    private static List<Map<String, Object>> montarDadosJsonAnoAnteriorPorDependencia(int anoAnterior, int dependencia) throws SQLException {
        List<Item> listaItens = ItemService.obterItensPorDependencia(dependencia);
        List<GrupoItem> listaGruposItem = GrupoItemService.obterGrupoItensPorDependencia(dependencia);
        List<JustificativaAno> listaJustificativas = obterJustificativasPorDependencia(listaItens, anoAnterior);

        if (listaItens == null || listaGruposItem == null) {
            throw new IllegalStateException("Itens ou grupos não encontrados para a dependência " + dependencia);
        }

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();

// Executa comparações uma única vez para todos os itens
        Map<Integer, Map<String, Object>> comparacaoAnualRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoAnualOrcado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoAnualRealizadoGlobal = compararRealizadosPorItemAnoByDependencia(conn, conndb2, dependencia, anoAnterior);
//                PARTE 2 ()
            List<Map<String, Object>> comparacaoAnualOrcadoGlobal = compararRealizadosEOrcadosPorItemAnoByDependencia(conn, conndb2, dependencia, anoAnterior);

            for (Map<String, Object> comparacaoRealizado : comparacaoAnualRealizadoGlobal) {

                Item item = (Item) comparacaoRealizado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

//                PARTE 1 ()              
                Double diferencaRealizado = (Double) comparacaoRealizado.get("diferenca");
                Double percentualRealizado = (Double) comparacaoRealizado.get("percentual");

                boolean passouLimiteRealizado = diferencaRealizado != null && percentualRealizado != null
                        && (diferencaRealizado > mi || Math.abs(percentualRealizado) > 5.0);

                if (passouLimiteRealizado) {
                    if (!idsAdicionados.contains(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        idsAdicionados.add(idItem);
                    }
                    comparacaoAnualRealizado.put(idItem, comparacaoRealizado);
                }
            }

            for (Map<String, Object> comparacaoOrcado : comparacaoAnualOrcadoGlobal) {

                Item item = (Item) comparacaoOrcado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

//                PARTE 1 ()              
                Double diferencaOrcado = (Double) comparacaoOrcado.get("diferenca");
                Double percentualOrcado = (Double) comparacaoOrcado.get("percentual");

                boolean passouLimiteOrcado = diferencaOrcado != null && percentualOrcado != null
                        && (diferencaOrcado > mi || Math.abs(percentualOrcado) > 5.0);

                if (passouLimiteOrcado) {
                    if (!idsAdicionados.contains(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        idsAdicionados.add(idItem);
                    }
                    comparacaoAnualOrcado.put(idItem, comparacaoOrcado);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }
// Etapa 1: Verifica item a item se passou o limite

// Etapa 2: Filtrar grupos com base nos itens válidos
        for (GrupoItem grupo : listaGruposItem) {
            List<Item> itensValidos = itensFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());

            boolean grupoTemItens = itensValidos.stream()
                    .anyMatch(item -> Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo()));

            if (grupoTemItens) {
                gruposFiltradosPorDependencia.computeIfAbsent(dependencia, k -> new ArrayList<>()).add(grupo);
            }
        }

        // Etapa 3: Montar o JSON final
        List<Map<String, Object>> grupos = new ArrayList<>();
        List<Item> listaItensFiltrados = itensFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());
        List<GrupoItem> listaGruposFiltrados = gruposFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());

        for (GrupoItem grupo : listaGruposFiltrados) {
            Map<String, Object> grupoMap = new HashMap<>();
            grupoMap.put("nomeGrupo", grupo.getNomeGrupo());
            grupoMap.put("dependencia", dependencia);

            List<Map<String, Object>> itens = new ArrayList<>();

            for (Item item : listaItensFiltrados) {
                if (Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo())) {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("numeroItem", item.getIdItem());
                    itemMap.put("nomeItem", item.getNomeItem());

                    Map<String, Object> justificativaMap = new HashMap<>();
                    JustificativaAno justificativaEncontrada = listaJustificativas.stream()
                            .filter(j -> Objects.equals(j.getItem().getIdItem(), item.getIdItem()))
                            .findFirst()
                            .orElse(null);

                    if (justificativaEncontrada != null) {
                        justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                        justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                        justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                        justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                        justificativaMap.put("justificativaOrcRealiz", justificativaEncontrada.getJustificativaOrcRealiz());
                        justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                        justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                        justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
                    } else {
                        justificativaMap.put("idJustificativa", 0);
                        justificativaMap.put("dataJustificativa", null);
                        justificativaMap.put("dataHoraPreenchimento", null);
                        justificativaMap.put("justificativaRealizRealiz", "");
                        justificativaMap.put("justificativaOrcRealiz", "");
                        justificativaMap.put("nomeFuncionario", "");
                        justificativaMap.put("statusGestor", 0);
                        justificativaMap.put("statusEnvio", 0);
                    }

                    itemMap.put("justificativa", justificativaMap);

                    itemMap.put("comparacaoRealizado", comparacaoAnualRealizado.get(item.getIdItem()));
                    itemMap.put("comparacaoOrcado", comparacaoAnualOrcado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", anoAnterior);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    public static String obterJustificativaAnoTodasDependencias() throws SQLException, JsonProcessingException {

        // Cálculo de trimestre atual e anterior
        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        // Define se deve incluir o ano anterior (apenas em janeiro)
        boolean incluirAnterior = (mesAtual == 1);
        int anoAnterior = anoAtual - 1;

        List<Item> todosItens = ItemService.obterTodosItens();
        List<GrupoItem> todosGruposItem = GrupoItemService.obterTodosGrupos();
        List<JustificativaAno> listaJustificativasAtual = obterTodasJustificativas(anoAtual);
        List<JustificativaAno> listaJustificativasAnterior = obterTodasJustificativas(anoAnterior);

        if (todosItens == null || todosGruposItem == null || listaJustificativasAtual == null || listaJustificativasAnterior == null) {
            throw new IllegalStateException("Dados não encontrados para alguma dependência");
        }

        // Agrupamentos
        Map<Integer, List<JustificativaAno>> justificativasPorDependenciaAtual = listaJustificativasAtual.stream()
                .collect(Collectors.groupingBy(j -> j.getItem().getDependencia().getPrefixo()));
        Map<Integer, List<JustificativaAno>> justificativasPorDependenciaAnterior = listaJustificativasAnterior.stream()
                .collect(Collectors.groupingBy(j -> j.getItem().getDependencia().getPrefixo()));
        Map<Integer, List<Item>> itensPorDependencia = todosItens.stream()
                .collect(Collectors.groupingBy(i -> i.getDependencia().getPrefixo()));
        Map<Integer, List<GrupoItem>> gruposPorDependencia = todosGruposItem.stream()
                .collect(Collectors.groupingBy(g -> g.getDependencia().getPrefixo()));

        Map<String, Object> resultadoFinal = new HashMap<>();

        // ---------- ANO ATUAL ----------
        List<Map<String, Object>> gruposAtual = new ArrayList<>();

        for (Map.Entry<Integer, List<Item>> entry : itensPorDependencia.entrySet()) {
            int dep = entry.getKey();
            List<Item> listaItens = entry.getValue();
            List<GrupoItem> listaGruposItem = gruposPorDependencia.getOrDefault(dep, new ArrayList<>());

            gruposAtual.addAll(montarDadosJsonAnoAtualTodasDependencias(anoAtual, listaGruposItem, listaItens, justificativasPorDependenciaAtual, dep));
        }

        resultadoFinal.put("" + anoAtual, gruposAtual);

        // ---------- ANO ANTERIOR ----------
        if (incluirAnterior) {
            List<Map<String, Object>> gruposAnterior = new ArrayList<>();

            for (Map.Entry<Integer, List<Item>> entry : itensPorDependencia.entrySet()) {
                int dep = entry.getKey();
                List<Item> listaItens = entry.getValue();
                List<GrupoItem> listaGruposItem = gruposPorDependencia.getOrDefault(dep, new ArrayList<>());
                gruposAnterior.addAll(montarDadosJsonAnoAnteriorTodasDependencias(anoAnterior, listaGruposItem, justificativasPorDependenciaAnterior, dep));
            }

            resultadoFinal.put("" + anoAnterior, gruposAnterior);
        }

        // Serialização
        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);
        System.out.println("jsonString no service: " +jsonString);
        return jsonString;
    }

    private static List<Map<String, Object>> montarDadosJsonAnoAtualTodasDependencias(int anoAtual, List<GrupoItem> listaGruposItem, List<Item> listaItens, Map<Integer, List<JustificativaAno>> justificativasPorDependencia, int dependencia) throws SQLException {
        List<String> parametros = ComparacoesUtil.getParametrosAno();

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoAnualRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoAnualOrcado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoAnualRealizadoGlobal = compararRealizadosEProjetadosPorItemAnoTodasDependencias(conn, conndb2, anoAtual, parametros, listaItens);
//                PARTE 2 ()
            List<Map<String, Object>> comparacaoAnualOrcadoGlobal = compararProjetadosEOrcadosPorItemAnoTodasDependencias(conn, conndb2, anoAtual, parametros, listaItens);

            for (Map<String, Object> comparacaoRealizado : comparacaoAnualRealizadoGlobal) {

                Item item = (Item) comparacaoRealizado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

//                PARTE 1 ()              
                Double diferencaRealizado = (Double) comparacaoRealizado.get("diferenca");
                Double percentualRealizado = (Double) comparacaoRealizado.get("percentual");

                boolean passouLimiteRealizado = diferencaRealizado != null && percentualRealizado != null
                        && (diferencaRealizado > mi || Math.abs(percentualRealizado) > 5.0);

                if (passouLimiteRealizado) {
                    if (!idsAdicionados.contains(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        idsAdicionados.add(idItem);
                    }
                    comparacaoAnualRealizado.put(idItem, comparacaoRealizado);
                }
            }

            for (Map<String, Object> comparacaoOrcado : comparacaoAnualOrcadoGlobal) {

                Item item = (Item) comparacaoOrcado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

//                PARTE 1 ()              
                Double diferencaOrcado = (Double) comparacaoOrcado.get("diferenca");
                Double percentualOrcado = (Double) comparacaoOrcado.get("percentual");

                boolean passouLimiteOrcado = diferencaOrcado != null && percentualOrcado != null
                        && (diferencaOrcado > mi || Math.abs(percentualOrcado) > 5.0);

                if (passouLimiteOrcado) {
                    if (!idsAdicionados.contains(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        idsAdicionados.add(idItem);
                    }
                    comparacaoAnualOrcado.put(idItem, comparacaoOrcado);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }
// Etapa 1: Verifica item a item se passou o limite

// Etapa 2: Filtrar grupos com base nos itens válidos
        for (GrupoItem grupo : listaGruposItem) {
            List<Item> itensValidos = itensFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());

            boolean grupoTemItens = itensValidos.stream()
                    .anyMatch(item -> Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo()));

            if (grupoTemItens) {
                gruposFiltradosPorDependencia.computeIfAbsent(dependencia, k -> new ArrayList<>()).add(grupo);
            }
        }

        // Etapa 3: Montar o JSON final
        List<Map<String, Object>> grupos = new ArrayList<>();
        List<Item> listaItensFiltrados = itensFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());
        List<GrupoItem> listaGruposFiltrados = gruposFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());

        for (GrupoItem grupo : listaGruposFiltrados) {
            Map<String, Object> grupoMap = new HashMap<>();
            grupoMap.put("nomeGrupo", grupo.getNomeGrupo());
            grupoMap.put("dependencia", dependencia);

            List<Map<String, Object>> itens = new ArrayList<>();

            for (Item item : listaItensFiltrados) {
                if (Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo())) {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("numeroItem", item.getIdItem());
                    itemMap.put("nomeItem", item.getNomeItem());

                    Map<String, Object> justificativaMap = new HashMap<>();

                    JustificativaAno justificativaEncontrada = justificativasPorDependencia
                            .getOrDefault(dependencia, new ArrayList<>())
                            .stream()
                            .filter(j -> Objects.equals(j.getItem().getIdItem(), item.getIdItem()))
                            .findFirst()
                            .orElse(null);

                    if (justificativaEncontrada != null) {
                        justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                        justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                        justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                        justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                        justificativaMap.put("justificativaOrcRealiz", justificativaEncontrada.getJustificativaOrcRealiz());
                        justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                        justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                        justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
                    } else {
                        justificativaMap.put("idJustificativa", 0);
                        justificativaMap.put("dataJustificativa", null);
                        justificativaMap.put("dataHoraPreenchimento", null);
                        justificativaMap.put("justificativaRealizRealiz", "");
                        justificativaMap.put("justificativaOrcRealiz", "");
                        justificativaMap.put("nomeFuncionario", "");
                        justificativaMap.put("statusGestor", 0);
                        justificativaMap.put("statusEnvio", 0);
                    }

                    itemMap.put("justificativa", justificativaMap);

                    // Adaptação para comparação trimestral
                    itemMap.put("comparacaoRealizado", comparacaoAnualRealizado.get(item.getIdItem()));
                    itemMap.put("comparacaoOrcado", comparacaoAnualOrcado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", anoAtual);
                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    private static List<Map<String, Object>> montarDadosJsonAnoAnteriorTodasDependencias(int anoAnterior, List<GrupoItem> listaGruposItem, Map<Integer, List<JustificativaAno>> justificativasPorDependencia, int dependencia) throws SQLException {

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoAnualRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoAnualOrcado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoAnualRealizadoGlobal = compararRealizadosPorItemAnoTodasDependencias(conn, conndb2, anoAnterior);
//                PARTE 2 ()
            List<Map<String, Object>> comparacaoAnualOrcadoGlobal = compararRealizadosEOrcadosPorItemAnoTodasDependencias(conn, conndb2, anoAnterior);

            for (Map<String, Object> comparacaoRealizado : comparacaoAnualRealizadoGlobal) {

                Item item = (Item) comparacaoRealizado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

//                PARTE 1 ()              
                Double diferencaRealizado = (Double) comparacaoRealizado.get("diferenca");
                Double percentualRealizado = (Double) comparacaoRealizado.get("percentual");

                boolean passouLimiteRealizado = diferencaRealizado != null && percentualRealizado != null
                        && (diferencaRealizado > mi || Math.abs(percentualRealizado) > 5.0);

                if (passouLimiteRealizado) {
                    if (!idsAdicionados.contains(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        idsAdicionados.add(idItem);
                    }
                    comparacaoAnualRealizado.put(idItem, comparacaoRealizado);
                }
            }

            for (Map<String, Object> comparacaoOrcado : comparacaoAnualOrcadoGlobal) {

                Item item = (Item) comparacaoOrcado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

//                PARTE 1 ()              
                Double diferencaOrcado = (Double) comparacaoOrcado.get("diferenca");
                Double percentualOrcado = (Double) comparacaoOrcado.get("percentual");

                boolean passouLimiteOrcado = diferencaOrcado != null && percentualOrcado != null
                        && (diferencaOrcado > mi || Math.abs(percentualOrcado) > 5.0);

                if (passouLimiteOrcado) {
                    if (!idsAdicionados.contains(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        idsAdicionados.add(idItem);
                    }
                    comparacaoAnualOrcado.put(idItem, comparacaoOrcado);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }

// Etapa 2: Filtrar grupos com base nos itens válidos
        for (GrupoItem grupo : listaGruposItem) {
            List<Item> itensValidos = itensFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());

            boolean grupoTemItens = itensValidos.stream()
                    .anyMatch(item -> Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo()));

            if (grupoTemItens) {
                gruposFiltradosPorDependencia.computeIfAbsent(dependencia, k -> new ArrayList<>()).add(grupo);
            }
        }

        // Etapa 3: Montar o JSON final
        List<Map<String, Object>> grupos = new ArrayList<>();
        List<Item> listaItensFiltrados = itensFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());
        List<GrupoItem> listaGruposFiltrados = gruposFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());

        for (GrupoItem grupo : listaGruposFiltrados) {
            Map<String, Object> grupoMap = new HashMap<>();
            grupoMap.put("nomeGrupo", grupo.getNomeGrupo());
            grupoMap.put("dependencia", dependencia);

            List<Map<String, Object>> itens = new ArrayList<>();

            for (Item item : listaItensFiltrados) {
                if (Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo())) {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("numeroItem", item.getIdItem());
                    itemMap.put("nomeItem", item.getNomeItem());

                    Map<String, Object> justificativaMap = new HashMap<>();

                    JustificativaAno justificativaEncontrada = justificativasPorDependencia
                            .getOrDefault(dependencia, new ArrayList<>())
                            .stream()
                            .filter(j -> Objects.equals(j.getItem().getIdItem(), item.getIdItem()))
                            .findFirst()
                            .orElse(null);

                    if (justificativaEncontrada != null) {
                        justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                        justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                        justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                        justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                        justificativaMap.put("justificativaOrcRealiz", justificativaEncontrada.getJustificativaOrcRealiz());
                        justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                        justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                        justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
                    } else {
                        justificativaMap.put("idJustificativa", 0);
                        justificativaMap.put("dataJustificativa", null);
                        justificativaMap.put("dataHoraPreenchimento", null);
                        justificativaMap.put("justificativaRealizRealiz", "");
                        justificativaMap.put("justificativaOrcRealiz", "");
                        justificativaMap.put("nomeFuncionario", "");
                        justificativaMap.put("statusGestor", 0);
                        justificativaMap.put("statusEnvio", 0);
                    }

                    itemMap.put("justificativa", justificativaMap);

                    itemMap.put("comparacaoRealizado", comparacaoAnualRealizado.get(item.getIdItem()));
                    itemMap.put("comparacaoOrcado", comparacaoAnualOrcado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", anoAnterior);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    public static String obterJustificativaAnoGerencial() throws SQLException, JsonProcessingException {
        int codVisao = 1;
        String visao = "gerencial";

        // Dependência fixa
        int dependencia = 9510;

        Map<String, Object> resultadoFinal = new HashMap<>();

        // Cálculo de trimestre atual e anterior
        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        // Define se deve incluir o ano anterior (apenas em janeiro)
        boolean incluirAnterior = (mesAtual == 1);
        int anoAnterior = anoAtual - 1;

        // ---------- ANO ATUAL ----------
        Map<String, Object> gruposAtual = montarDadosJsonAnoAtualGerencial(anoAtual, codVisao, visao, dependencia);

        resultadoFinal.put("" + anoAtual, gruposAtual);

        // ---------- ANO ANTERIOR ----------
        if (incluirAnterior) {
            Map<String, Object> gruposAnterior = montarDadosJsonAnoAnteriorGerencial(anoAnterior, codVisao, visao, dependencia);

            resultadoFinal.put("" + anoAnterior, gruposAnterior);
        }

        // Serialização
        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);
        System.out.println("jsonString no service: " +jsonString);

        return jsonString;
    }

    private static Map<String, Object> montarDadosJsonAnoAtualGerencial(int anoAtual, int codVisao, String visao, int dependencia) throws SQLException {

        List<Map<String, Object>> empresas = new ArrayList<>();
        List<String> todosItens = new ArrayList<>();
        List<String> parametros = ComparacoesUtil.getParametrosAno();
        // Obter dados

        double mi = 500000.0;

        List<Empresa> listaEmpresas = EmpresaService.obterEmpresasPeloCodVisao(codVisao);

        Map<String, Empresa> empresasFiltradasPorItemUpe = new LinkedHashMap<>();
        Map<String, Object> comparacoesAnuaisPorEmpresa = new LinkedHashMap<>();
        Map<String, Object> comparacoesAnuaisOrcadoPorEmpresa = new LinkedHashMap<>();

        Set<String> itensUpeAdicionados = new HashSet<>();

        for (Empresa empresa : listaEmpresas) {
            Map<String, Object> empresaMap = new HashMap<>();
            empresaMap.put("prefixo", empresa.getPrefixo());
            empresaMap.put("tipo", empresa.getTipo());
            empresaMap.put("itemUpe", empresa.getItemUpe());
            empresaMap.put("nomeEmpresa", empresa.getNomeEmpresa());
            // Obter item da empresa e adicionar à lista de todos os itens
            String itemEmpresa = empresa.getItemUpe(); // Supondo que getItemUpe() retorna um único item
            todosItens.add(itemEmpresa);

        }

        List<JustificativaAnoUpe> listaJustificativas = ObterJustificativasGerencial(todosItens, anoAtual);

        // Etapa 1: Filtrar empresas com base nas comparações
        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            EmpresaDAO empresaDAO = new EmpresaDAO();

            List<Map<String, Object>> comparacaoRealizadoGlobal = compararRealizadosEProjetadosPorItemAnoByEmpresa(conn, conndb2, anoAtual, visao, parametros, todosItens);
            List<Map<String, Object>> comparacaoOrcadoGlobal = compararProjetadosEOrcadosPorItemAnoByEmpresa(conn, conndb2, anoAtual, visao, parametros, todosItens);

            for (Map<String, Object> comparacaoRealizado : comparacaoRealizadoGlobal) {

                Double diferencaRealizado = (Double) comparacaoRealizado.get("diferenca");
                Double percentualRealizado = (Double) comparacaoRealizado.get("percentual");

                boolean passouLimiteRealizado = diferencaRealizado != null && percentualRealizado != null
                        && (diferencaRealizado > mi || Math.abs(percentualRealizado) > 5.0);

                if (passouLimiteRealizado) {
                    if (!itensUpeAdicionados.contains(comparacaoRealizado.get("itemUpe").toString())) {
                        empresasFiltradasPorItemUpe.put(comparacaoRealizado.get("itemUpe").toString(), empresaDAO.getEmpresaByItemUpe(conn, comparacaoRealizado.get("itemUpe").toString()));
                        itensUpeAdicionados.add(comparacaoRealizado.get("itemUpe").toString());
                    }
                    comparacoesAnuaisPorEmpresa.put(comparacaoRealizado.get("itemUpe").toString(), comparacaoRealizado);
                }
            }

            for (Map<String, Object> comparacaoOrcado : comparacaoOrcadoGlobal) {

                Double diferencaOrcado = (Double) comparacaoOrcado.get("diferenca");
                Double percentualOrcado = (Double) comparacaoOrcado.get("percentual");

                boolean passouLimiteOrcado = diferencaOrcado != null && percentualOrcado != null
                        && (diferencaOrcado > mi || Math.abs(percentualOrcado) > 5.0);

                if (passouLimiteOrcado) {
                    if (!itensUpeAdicionados.contains(comparacaoOrcado.get("itemUpe").toString())) {
                        empresasFiltradasPorItemUpe.put(comparacaoOrcado.get("itemUpe").toString(), empresaDAO.getEmpresaByItemUpe(conn, comparacaoOrcado.get("itemUpe").toString()));
                        itensUpeAdicionados.add(comparacaoOrcado.get("itemUpe").toString());
                    }
                    comparacoesAnuaisOrcadoPorEmpresa.put(comparacaoOrcado.get("itemUpe").toString(), comparacaoOrcado);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }

        for (Empresa empresa : empresasFiltradasPorItemUpe.values()) {
            Map<String, Object> empresaMap = new HashMap<>();
            empresaMap.put("prefixo", empresa.getPrefixo());
            empresaMap.put("tipo", empresa.getTipo());
            empresaMap.put("itemUpe", empresa.getItemUpe());
            empresaMap.put("nomeEmpresa", empresa.getNomeEmpresa());
            // Obter item da empresa e adicionar à lista de todos os itens
            String itemEmpresa = empresa.getItemUpe(); // Supondo que getItemUpe() retorna um único item
            todosItens.add(itemEmpresa);

            Map<String, Object> justificativaMap = new HashMap<>();

            JustificativaAnoUpe justificativaEncontrada = listaJustificativas.stream()
                    .filter(j -> Objects.equals(j.getItemUpe(), empresa.getItemUpe()))
                    .findFirst()
                    .orElse(null);

            if (justificativaEncontrada != null) {
                justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                justificativaMap.put("justificativaOrcRealiz", justificativaEncontrada.getJustificativaOrcRealiz());
                justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
            } else {
                justificativaMap.put("idJustificativa", 0);
                justificativaMap.put("dataJustificativa", null);
                justificativaMap.put("dataHoraPreenchimento", null);
                justificativaMap.put("justificativaRealizRealiz", "");
                justificativaMap.put("justificativaOrcRealiz", "");
                justificativaMap.put("nomeFuncionario", "");
                justificativaMap.put("statusGestor", 0);
                justificativaMap.put("statusEnvio", 0);
            }

            empresaMap.put("justificativa", justificativaMap);

            empresaMap.put("comparacaoRealizado", comparacoesAnuaisPorEmpresa.get(empresa.getItemUpe()));
            empresaMap.put("comparacaoOrcado", comparacoesAnuaisOrcadoPorEmpresa.get(empresa.getItemUpe()));
            empresaMap.put("periodoReferencia", anoAtual);

            empresas.add(empresaMap);
        }
        // Grupos e Itens (baseados na dependência 9510)
        List<Item> listaItens = ItemService.obterItensPorDependencia(dependencia);
        List<GrupoItem> listaGruposItem = new ArrayList<>();
        try {
            GrupoItem grupo = GrupoItemService.obterGrupoItemPeloId(40); // supondo que você já tenha o id
            if (grupo != null) {
                listaGruposItem.add(grupo);
            }
        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }
        List<JustificativaAno> listaJustificativasItens = obterJustificativasPorDependencia(listaItens, anoAtual);

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoAnualRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoAnualOrcado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            List<Map<String, Object>> comparacaoAnualRealizadoGlobal = compararRealizadosEProjetadosPorItemAnoByDependencia(conn, conndb2, dependencia, anoAtual, parametros, listaItens);
            List<Map<String, Object>> comparacaoAnualOrcadoGlobal = compararProjetadosEOrcadosPorItemAnoByDependencia(conn, conndb2, dependencia, anoAtual, parametros, listaItens);

            ItemDAO itemDAO = new ItemDAO();

            for (Map<String, Object> comparacaoRealizado : comparacaoAnualRealizadoGlobal) {

                Item item = (Item) comparacaoRealizado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

//                PARTE 1 ()              
                Double diferencaRealizado = (Double) comparacaoRealizado.get("diferenca");
                Double percentualRealizado = (Double) comparacaoRealizado.get("percentual");

                boolean passouLimiteRealizado = diferencaRealizado != null && percentualRealizado != null
                        && (diferencaRealizado > mi || Math.abs(percentualRealizado) > 5.0);

                if (passouLimiteRealizado) {
                    if (!idsAdicionados.contains(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        idsAdicionados.add(idItem);
                    }
                    comparacaoAnualRealizado.put(idItem, comparacaoRealizado);
                }
            }

            for (Map<String, Object> comparacaoOrcado : comparacaoAnualOrcadoGlobal) {

                Item item = (Item) comparacaoOrcado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

//                PARTE 1 ()              
                Double diferencaOrcado = (Double) comparacaoOrcado.get("diferenca");
                Double percentualOrcado = (Double) comparacaoOrcado.get("percentual");

                boolean passouLimiteOrcado = diferencaOrcado != null && percentualOrcado != null
                        && (diferencaOrcado > mi || Math.abs(percentualOrcado) > 5.0);

                if (passouLimiteOrcado) {
                    if (!idsAdicionados.contains(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        idsAdicionados.add(idItem);
                    }
                    comparacaoAnualOrcado.put(idItem, comparacaoOrcado);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }

        for (GrupoItem grupo : listaGruposItem) {
            List<Item> itensValidos = itensFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());

            boolean grupoTemItens = itensValidos.stream()
                    .anyMatch(item -> Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo()));

            if (grupoTemItens) {
                gruposFiltradosPorDependencia.computeIfAbsent(dependencia, k -> new ArrayList<>()).add(grupo);
            }
        }

        List<Map<String, Object>> grupos = new ArrayList<>();
        List<Item> listaItensFiltrados = itensFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());
        List<GrupoItem> listaGruposFiltrados = gruposFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());
        // Grupos e Itens (baseados na dependência 9510)
        for (GrupoItem grupo : listaGruposFiltrados) {
            Map<String, Object> grupoMap = new HashMap<>();
            grupoMap.put("nomeGrupo", grupo.getNomeGrupo());
            grupoMap.put("dependencia", dependencia);

            List<Map<String, Object>> itens = new ArrayList<>();

            for (Item item : listaItensFiltrados) {
                if (Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo())) {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("numeroItem", item.getIdItem());
                    itemMap.put("nomeItem", item.getNomeItem());

                    Map<String, Object> justificativaMap = new HashMap<>();
                    JustificativaAno justificativaEncontrada = listaJustificativasItens.stream()
                            .filter(j -> Objects.equals(j.getItem().getIdItem(), item.getIdItem()))
                            .findFirst()
                            .orElse(null);

                    if (justificativaEncontrada != null) {
                        justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                        justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                        justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                        justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                        justificativaMap.put("justificativaOrcRealiz", justificativaEncontrada.getJustificativaOrcRealiz());
                        justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                        justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                        justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
                    } else {
                        justificativaMap.put("idJustificativa", 0);
                        justificativaMap.put("dataJustificativa", null);
                        justificativaMap.put("dataHoraPreenchimento", null);
                        justificativaMap.put("justificativaRealizRealiz", "");
                        justificativaMap.put("justificativaOrcRealiz", "");
                        justificativaMap.put("nomeFuncionario", "");
                        justificativaMap.put("statusGestor", 0);
                        justificativaMap.put("statusEnvio", 0);
                    }

                    itemMap.put("justificativa", justificativaMap);

                    itemMap.put("comparacaoRealizado", comparacaoAnualRealizado.get(item.getIdItem()));
                    itemMap.put("comparacaoOrcado", comparacaoAnualOrcado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", anoAtual);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("empresas", empresas);
        resultado.put("grupos", grupos);
        return resultado;

    }

    private static Map<String, Object> montarDadosJsonAnoAnteriorGerencial(int anoAnterior, int codVisao, String visao, int dependencia) throws SQLException {

        List<Map<String, Object>> empresas = new ArrayList<>();
        List<String> todosItens = new ArrayList<>();
        // Obter dados

        double mi = 500000.0;

        List<Empresa> listaEmpresas = EmpresaService.obterEmpresasPeloCodVisao(codVisao);

        Map<String, Empresa> empresasFiltradasPorItemUpe = new LinkedHashMap<>();
        Map<String, Object> comparacoesAnuaisPorEmpresa = new LinkedHashMap<>();
        Map<String, Object> comparacoesOrcadoPorEmpresa = new LinkedHashMap<>();
        Set<String> itensUpeAdicionados = new HashSet<>();

        for (Empresa empresa : listaEmpresas) {
            Map<String, Object> empresaMap = new HashMap<>();
            empresaMap.put("prefixo", empresa.getPrefixo());
            empresaMap.put("tipo", empresa.getTipo());
            empresaMap.put("itemUpe", empresa.getItemUpe());
            empresaMap.put("nomeEmpresa", empresa.getNomeEmpresa());
            // Obter item da empresa e adicionar à lista de todos os itens
            String itemEmpresa = empresa.getItemUpe(); // Supondo que getItemUpe() retorna um único item
            todosItens.add(itemEmpresa);
        }

        List<JustificativaAnoUpe> listaJustificativas = ObterJustificativasGerencial(todosItens, anoAnterior);

        // Etapa 1: Filtrar empresas com base nas comparações
        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            EmpresaDAO empresaDAO = new EmpresaDAO();

            List<Map<String, Object>> comparacaoRealizadoGlobal = compararRealizadosPorItemAnoByEmpresa(conn, conndb2, anoAnterior, todosItens);
            List<Map<String, Object>> comparacaoOrcadoGlobal = compararRealizadosEOrcadosPorItemAnoByEmpresa(conn, conndb2, anoAnterior, todosItens);

            for (Map<String, Object> comparacaoRealizado : comparacaoRealizadoGlobal) {

                Double diferencaRealizado = (Double) comparacaoRealizado.get("diferenca");
                Double percentualRealizado = (Double) comparacaoRealizado.get("percentual");

                boolean passouLimiteRealizado = diferencaRealizado != null && percentualRealizado != null
                        && (diferencaRealizado > mi || Math.abs(percentualRealizado) > 5.0);

                if (passouLimiteRealizado) {
                    if (!itensUpeAdicionados.contains(comparacaoRealizado.get("itemUpe").toString())) {
                        empresasFiltradasPorItemUpe.put(comparacaoRealizado.get("itemUpe").toString(), empresaDAO.getEmpresaByItemUpe(conn, comparacaoRealizado.get("itemUpe").toString()));
                        itensUpeAdicionados.add(comparacaoRealizado.get("itemUpe").toString());
                    }
                    comparacoesAnuaisPorEmpresa.put(comparacaoRealizado.get("itemUpe").toString(), comparacaoRealizado);
                }
            }

            for (Map<String, Object> comparacaoOrcado : comparacaoOrcadoGlobal) {

                Double diferencaOrcado = (Double) comparacaoOrcado.get("diferenca");
                Double percentualOrcado = (Double) comparacaoOrcado.get("percentual");

                boolean passouLimiteOrcado = diferencaOrcado != null && percentualOrcado != null
                        && (diferencaOrcado > mi || Math.abs(percentualOrcado) > 5.0);

                if (passouLimiteOrcado) {
                    if (!itensUpeAdicionados.contains(comparacaoOrcado.get("itemUpe").toString())) {
                        empresasFiltradasPorItemUpe.put(comparacaoOrcado.get("itemUpe").toString(), empresaDAO.getEmpresaByItemUpe(conn, comparacaoOrcado.get("itemUpe").toString()));
                        itensUpeAdicionados.add(comparacaoOrcado.get("itemUpe").toString());
                    }
                    comparacoesOrcadoPorEmpresa.put(comparacaoOrcado.get("itemUpe").toString(), comparacaoOrcado);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }

        for (Empresa empresa : empresasFiltradasPorItemUpe.values()) {
            Map<String, Object> empresaMap = new HashMap<>();
            empresaMap.put("prefixo", empresa.getPrefixo());
            empresaMap.put("tipo", empresa.getTipo());
            empresaMap.put("itemUpe", empresa.getItemUpe());
            empresaMap.put("nomeEmpresa", empresa.getNomeEmpresa());
            // Obter item da empresa e adicionar à lista de todos os itens
            String itemEmpresa = empresa.getItemUpe(); // Supondo que getItemUpe() retorna um único item
            todosItens.add(itemEmpresa);

            Map<String, Object> justificativaMap = new HashMap<>();

            JustificativaAnoUpe justificativaEncontrada = listaJustificativas.stream()
                    .filter(j -> Objects.equals(j.getItemUpe(), empresa.getItemUpe()))
                    .findFirst()
                    .orElse(null);

            if (justificativaEncontrada != null) {
                justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                justificativaMap.put("justificativaOrcRealiz", justificativaEncontrada.getJustificativaOrcRealiz());
                justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
            } else {
                justificativaMap.put("idJustificativa", 0);
                justificativaMap.put("dataJustificativa", null);
                justificativaMap.put("dataHoraPreenchimento", null);
                justificativaMap.put("justificativaRealizRealiz", "");
                justificativaMap.put("justificativaOrcRealiz", "");
                justificativaMap.put("nomeFuncionario", "");
                justificativaMap.put("statusGestor", 0);
                justificativaMap.put("statusEnvio", 0);
            }
            empresaMap.put("justificativa", justificativaMap);

            empresaMap.put("comparacaoRealizado", comparacoesAnuaisPorEmpresa.get(empresa.getItemUpe()));
            empresaMap.put("comparacaoOrcado", comparacoesOrcadoPorEmpresa.get(empresa.getItemUpe()));
            empresaMap.put("periodoReferencia", anoAnterior);

            empresas.add(empresaMap);
        }
        // Grupos e Itens (baseados na dependência 9510)
        List<Item> listaItens = ItemService.obterItensPorDependencia(dependencia);
        List<GrupoItem> listaGruposItem = new ArrayList<>();
        try {
            GrupoItem grupo = GrupoItemService.obterGrupoItemPeloId(40); // supondo que você já tenha o id
            if (grupo != null) {
                listaGruposItem.add(grupo);
            }
        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }
        List<JustificativaAno> listaJustificativasItens = obterJustificativasPorDependencia(listaItens, anoAnterior);

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoAnualRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoAnualOrcado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            List<Map<String, Object>> comparacaoAnualRealizadoGlobal = compararRealizadosPorItemAnoTodasDependencias(conn, conndb2, anoAnterior);
            List<Map<String, Object>> comparacaoAnualOrcadoGlobal = compararRealizadosEOrcadosPorItemAnoTodasDependencias(conn, conndb2, anoAnterior);

            ItemDAO itemDAO = new ItemDAO();

            for (Map<String, Object> comparacaoRealizado : comparacaoAnualRealizadoGlobal) {

                Item item = (Item) comparacaoRealizado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

//                PARTE 1 ()              
                Double diferencaRealizado = (Double) comparacaoRealizado.get("diferenca");
                Double percentualRealizado = (Double) comparacaoRealizado.get("percentual");

                boolean passouLimiteRealizado = diferencaRealizado != null && percentualRealizado != null
                        && (diferencaRealizado > mi || Math.abs(percentualRealizado) > 5.0);

                if (passouLimiteRealizado) {
                    if (!idsAdicionados.contains(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        idsAdicionados.add(idItem);
                    }
                    comparacaoAnualRealizado.put(idItem, comparacaoRealizado);
                }
            }

            for (Map<String, Object> comparacaoOrcado : comparacaoAnualOrcadoGlobal) {

                Item item = (Item) comparacaoOrcado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

//                PARTE 1 ()              
                Double diferencaOrcado = (Double) comparacaoOrcado.get("diferenca");
                Double percentualOrcado = (Double) comparacaoOrcado.get("percentual");

                boolean passouLimiteOrcado = diferencaOrcado != null && percentualOrcado != null
                        && (diferencaOrcado > mi || Math.abs(percentualOrcado) > 5.0);

                if (passouLimiteOrcado) {
                    if (!idsAdicionados.contains(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        idsAdicionados.add(idItem);
                    }
                    comparacaoAnualOrcado.put(idItem, comparacaoOrcado);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }

        for (GrupoItem grupo : listaGruposItem) {
            List<Item> itensValidos = itensFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());

            boolean grupoTemItens = itensValidos.stream()
                    .anyMatch(item -> Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo()));

            if (grupoTemItens) {
                gruposFiltradosPorDependencia.computeIfAbsent(dependencia, k -> new ArrayList<>()).add(grupo);
            }
        }

        List<Map<String, Object>> grupos = new ArrayList<>();
        List<Item> listaItensFiltrados = itensFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());
        List<GrupoItem> listaGruposFiltrados = gruposFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());
        // Grupos e Itens (baseados na dependência 9510)
        for (GrupoItem grupo : listaGruposFiltrados) {
            Map<String, Object> grupoMap = new HashMap<>();
            grupoMap.put("nomeGrupo", grupo.getNomeGrupo());
            grupoMap.put("dependencia", dependencia);

            List<Map<String, Object>> itens = new ArrayList<>();

            for (Item item : listaItensFiltrados) {
                if (Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo())) {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("numeroItem", item.getIdItem());
                    itemMap.put("nomeItem", item.getNomeItem());

                    Map<String, Object> justificativaMap = new HashMap<>();
                    JustificativaAno justificativaEncontrada = listaJustificativasItens.stream()
                            .filter(j -> Objects.equals(j.getItem().getIdItem(), item.getIdItem()))
                            .findFirst()
                            .orElse(null);

                    if (justificativaEncontrada != null) {
                        justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                        justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                        justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                        justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                        justificativaMap.put("justificativaOrcRealiz", justificativaEncontrada.getJustificativaOrcRealiz());
                        justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                        justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                        justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
                    } else {
                        justificativaMap.put("idJustificativa", 0);
                        justificativaMap.put("dataJustificativa", null);
                        justificativaMap.put("dataHoraPreenchimento", null);
                        justificativaMap.put("justificativaRealizRealiz", "");
                        justificativaMap.put("justificativaOrcRealiz", "");
                        justificativaMap.put("nomeFuncionario", "");
                        justificativaMap.put("statusGestor", 0);
                        justificativaMap.put("statusEnvio", 0);
                    }

                    itemMap.put("justificativa", justificativaMap);

                    itemMap.put("comparacaoRealizado", comparacaoAnualRealizado.get(item.getIdItem()));
                    itemMap.put("comparacaoOrcado", comparacaoAnualOrcado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", anoAnterior);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("empresas", empresas);
        resultado.put("grupos", grupos);
        return resultado;

    }

//------------------------------------------ parte por dependencia ----------------------------------------------------------------------
    //pega os valores do ano mesclado ok
    public static Map<Item, Double> getValoresAnoMescladoByDependencia(Connection conn, Connection conndb2, int dependencia, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {

        Map<Item, Double> valoresPorItem = new HashMap<>();
        RealizadoDAO realizado = new RealizadoDAO();
        ProjetadoDAO projetado = new ProjetadoDAO();

        for (Item item : itens) {
            double somaItem = 0.0;

            for (int mes = 1; mes <= 12; mes++) {
                String parametro = parametros.get(mes - 1); // índice 0 a 11

                if (parametro.equalsIgnoreCase("realizado")) {
                    List<Realizado> realizados = realizado.getRealizadosJustificativaMesByDependencia(conn, conndb2, dependencia, mes, anoAtual);
                    somaItem += realizados.stream()
                            .filter(r -> r.getItem().equals(item))
                            .mapToDouble(Realizado::getValor)
                            .sum();
                } else if (parametro.equalsIgnoreCase("projetado")) {
                    List<Projetado> projetados = projetado.getProjetadosJustificativaMesByDependencia(conn, conndb2, dependencia, Arrays.asList(item), mes, anoAtual);
                    somaItem += projetados.stream()
                            .mapToDouble(Projetado::getValor)
                            .sum();
                }
            }

            valoresPorItem.put(item, somaItem);
        }

        return valoresPorItem;
    }

    //pega os valores do ano só realizado ok
    public static List<Realizado> getValoresRealizadosAnoByDependencia(Connection conn, Connection conndb2, int dependencia, int ano) {
        RealizadoDAO realizado = new RealizadoDAO();
        // Retorna a lista de realizados por item
        return realizado.getSomaRealizadosAnoByDependencia(conn, conndb2, dependencia, ano);
    }

    //pega o orçado ok
    public static List<Orcado> getValoresOrcadosAnoByDependencia(Connection conn, Connection conndb2, int dependencia, int ano) {
        OrcadoDAO orcado = new OrcadoDAO();
        // Retorna a lista de realizados por item
        return orcado.getSomaOrcadosAnoByDependencia(conn, conndb2, dependencia, ano);
    }

    // faz a diferença entre os realizados (tem projetado tbm)ok
    public static List<Map<String, Object>> compararRealizadosEProjetadosPorItemAnoByDependencia(Connection conn, Connection conndb2, int dependencia, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {

        int anoAnterior = anoAtual - 1;

        // Valores do ano atual (realizado/projetado mesclado), por item
        Map<Item, Double> valoresSemestreAtual = getValoresAnoMescladoByDependencia(conn, conndb2, dependencia, anoAtual, parametros, itens);

        // Valores do ano anterior (realizados), por item
        List<Realizado> realizadosSemestreAnterior = getValoresRealizadosAnoByDependencia(conn, conndb2, dependencia, anoAnterior);

        // Mapeia os valores anteriores por ID do item
        Map<Integer, Double> mapaAnterior = new HashMap<>();
        for (Realizado r : realizadosSemestreAnterior) {
            int idItem = r.getItem().getIdItem();
            mapaAnterior.put(idItem, r.getValor());
        }

        // Lista de resultados por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<Item, Double> entry : valoresSemestreAtual.entrySet()) {
            Item item = entry.getKey();
            double valorAtual = entry.getValue();
            double valorAnterior = mapaAnterior.getOrDefault(item.getIdItem(), 0.0);
            double diferenca = valorAtual - valorAnterior;
            double percentual = valorAnterior != 0 ? (diferenca / valorAnterior) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("item", item);
            resultadoItem.put("valorAnterior", valorAnterior);
            resultadoItem.put("valorAtual", valorAtual);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

    // faz a diferença entre os realizados (só tem realiado) ok
    public static List<Map<String, Object>> compararRealizadosPorItemAnoByDependencia(Connection conn, Connection conndb2, int dependencia, int anoReferencia) {// ano anoReferencia = anoatual-1
        int anoAnterior = anoReferencia - 1;

        // Realizados do ano anterior
        List<Realizado> realizadosAtual = getValoresRealizadosAnoByDependencia(conn, conndb2, dependencia, anoReferencia);

        // Realizados do ano antes-anterior
        List<Realizado> realizadosAnterior = getValoresRealizadosAnoByDependencia(conn, conndb2, dependencia, anoAnterior);

        // Mapeia os valores por item (ID) para o ano anterior
        Map<Integer, Double> mapaAnterior = new HashMap<>();
        for (Realizado r : realizadosAnterior) {
            int idItem = r.getItem().getIdItem();
            mapaAnterior.put(idItem, r.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Realizado rAtual : realizadosAtual) {
            Item item = rAtual.getItem();
            int idItem = item.getIdItem();
            double valorAtual = rAtual.getValor();
            double valorAnterior = mapaAnterior.getOrDefault(idItem, 0.0);
            double diferenca = valorAtual - valorAnterior;
            double percentual = valorAnterior != 0 ? (diferenca / valorAnterior) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("item", item);
            resultadoItem.put("valorAnterior", valorAnterior);
            resultadoItem.put("valorAtual", valorAtual);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

    // diferenca do orçado com projetado ok
    public static List<Map<String, Object>> compararProjetadosEOrcadosPorItemAnoByDependencia(Connection conn, Connection conndb2, int dependencia, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {

        // Valores do ano atual (realizado/projetado mesclado), por item
        Map<Item, Double> valoresSemestreAtual = getValoresAnoMescladoByDependencia(conn, conndb2, dependencia, anoAtual, parametros, itens);

        // Valores orçados do mesmo ano, por item
        List<Orcado> orcadosSemestre = getValoresOrcadosAnoByDependencia(conn, conndb2, dependencia, anoAtual);

        // Mapeia os valores orçados por ID do item
        Map<Integer, Double> mapaOrcado = new HashMap<>();
        for (Orcado o : orcadosSemestre) {
            int idItem = o.getItem().getIdItem();
            mapaOrcado.put(idItem, o.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<Item, Double> entry : valoresSemestreAtual.entrySet()) {
            Item item = entry.getKey();
            double valorAtual = entry.getValue();
            double valorOrcado = mapaOrcado.getOrDefault(item.getIdItem(), 0.0);
            double diferenca = valorAtual - valorOrcado;
            double percentual = valorOrcado != 0 ? (diferenca / valorOrcado) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("item", item);
            resultadoItem.put("valorOrcado", valorOrcado);
            resultadoItem.put("valorRealizado", valorAtual);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

    // diferenca do orçado com realizado ok
    public static List<Map<String, Object>> compararRealizadosEOrcadosPorItemAnoByDependencia(Connection conn, Connection conndb2, int dependencia, int anoAnterior) {
        // Busca os valores realizados e orçados do semestre atual
        List<Realizado> realizados = getValoresRealizadosAnoByDependencia(conn, conndb2, dependencia, anoAnterior);
        List<Orcado> orcados = getValoresOrcadosAnoByDependencia(conn, conndb2, dependencia, anoAnterior);

        // Mapeia os valores orçados por ID do item
        Map<Integer, Double> mapaOrcado = new HashMap<>();
        for (Orcado o : orcados) {
            int idItem = o.getItem().getIdItem();
            mapaOrcado.put(idItem, o.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Realizado r : realizados) {
            Item item = r.getItem();
            int idItem = item.getIdItem();
            double valorRealizado = r.getValor();
            double valorOrcado = mapaOrcado.getOrDefault(idItem, 0.0);
            double diferenca = valorRealizado - valorOrcado;
            double percentual = valorOrcado != 0 ? (diferenca / valorOrcado) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("item", item);
            resultadoItem.put("valorOrcado", valorOrcado);
            resultadoItem.put("valorRealizado", valorRealizado);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

//------------------------------------------ parte todas dependencias ----------------------------------------------------------------------
    //pega os valores do semestre mesclado ok
    public static Map<Item, Double> getValoresAnoMescladoTodasDependencias(Connection conn, Connection conndb2, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {

        Map<Item, Double> valoresPorItem = new HashMap<>();
        RealizadoDAO realizado = new RealizadoDAO();
        ProjetadoDAO projetado = new ProjetadoDAO();

        for (Item item : itens) {
            double somaItem = 0.0;

            for (int mes = 1; mes <= 12; mes++) {
                String parametro = parametros.get(mes - 1); // índice 0 a 11

                if (parametro.equalsIgnoreCase("realizado")) {
                    List<Realizado> realizados = realizado.getAllRealizadosJustificativaMes(conn, conndb2, mes, anoAtual);
                    somaItem += realizados.stream()
                            .filter(r -> r.getItem().equals(item))
                            .mapToDouble(Realizado::getValor)
                            .sum();
                } else if (parametro.equalsIgnoreCase("projetado")) {
                    List<Projetado> projetados = projetado.getAllProjetadosJustificativaMes(conn, conndb2, mes, anoAtual);
                    somaItem += projetados.stream()
                            .filter(p -> p.getItem().equals(item))
                            .mapToDouble(Projetado::getValor)
                            .sum();
                }
            }

            valoresPorItem.put(item, somaItem);
        }

        return valoresPorItem;
    }

    //pega os valores do semestre só realizado ok
    public static List<Realizado> getValoresRealizadosAnoTodasDependencias(Connection conn, Connection conndb2, int ano) {
        RealizadoDAO realizado = new RealizadoDAO();
        // Retorna a lista de realizados por item
        return realizado.getSomaAllRealizadosJustificativaAno(conn, conndb2, ano);
    }

    //pega o orçado ok
    public static List<Orcado> getValoresOrcadosAnoTodasDependencias(Connection conn, Connection conndb2, int ano) {
        OrcadoDAO orcado = new OrcadoDAO();
        // Retorna a lista de realizados por item
        return orcado.getSomaAllOrcadosAno(conn, conndb2, ano);
    }

    // faz a diferença entre os realizados (tem projetado tbm) ok
    public static List<Map<String, Object>> compararRealizadosEProjetadosPorItemAnoTodasDependencias(Connection conn, Connection conndb2, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {
        int anoAnterior = anoAtual - 1;

        // Valores do semestre atual (realizado/projetado mesclado), por item
        Map<Item, Double> valoresSemestreAtual = getValoresAnoMescladoTodasDependencias(conn, conndb2, anoAtual, parametros, itens);

        // Valores do semestre anterior (realizados), por item
        List<Realizado> realizadosSemestreAnterior = getValoresRealizadosAnoTodasDependencias(conn, conndb2, anoAnterior);

        // Mapeia os valores anteriores por ID do item
        Map<Integer, Double> mapaAnterior = new HashMap<>();
        for (Realizado r : realizadosSemestreAnterior) {
            int idItem = r.getItem().getIdItem();
            mapaAnterior.put(idItem, r.getValor());
        }

        // Lista de resultados por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<Item, Double> entry : valoresSemestreAtual.entrySet()) {
            Item item = entry.getKey();
            double valorAtual = entry.getValue();
            double valorAnterior = mapaAnterior.getOrDefault(item.getIdItem(), 0.0);
            double diferenca = valorAtual - valorAnterior;
            double percentual = valorAnterior != 0 ? (diferenca / valorAnterior) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("item", item);
            resultadoItem.put("valorAnterior", valorAnterior);
            resultadoItem.put("valorAtual", valorAtual);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

    // faz a diferença entre os realizados (só tem realiado) ok
    public static List<Map<String, Object>> compararRealizadosPorItemAnoTodasDependencias(Connection conn, Connection conndb2, int anoReferencia) {
        int anoAnterior = anoReferencia - 1;

        // Realizados do semestre atual
        List<Realizado> realizadosAtual = getValoresRealizadosAnoTodasDependencias(conn, conndb2, anoReferencia);

        // Realizados do semestre anterior
        List<Realizado> realizadosAnterior = getValoresRealizadosAnoTodasDependencias(conn, conndb2, anoAnterior);

        // Mapeia os valores por item (ID) para o ano anterior
        Map<Integer, Double> mapaAnterior = new HashMap<>();
        for (Realizado r : realizadosAnterior) {
            int idItem = r.getItem().getIdItem();
            mapaAnterior.put(idItem, r.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Realizado rAtual : realizadosAtual) {
            Item item = rAtual.getItem();
            int idItem = item.getIdItem();
            double valorAtual = rAtual.getValor();
            double valorAnterior = mapaAnterior.getOrDefault(idItem, 0.0);
            double diferenca = valorAtual - valorAnterior;
            double percentual = valorAnterior != 0 ? (diferenca / valorAnterior) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("item", item);
            resultadoItem.put("valorAnterior", valorAnterior);
            resultadoItem.put("valorAtual", valorAtual);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

    // diferenca do orçado com projetado ok
    public static List<Map<String, Object>> compararProjetadosEOrcadosPorItemAnoTodasDependencias(Connection conn, Connection conndb2, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {

        // Valores do semestre atual (realizado/projetado mesclado), por item
        Map<Item, Double> valoresSemestreAtual = getValoresAnoMescladoTodasDependencias(conn, conndb2, anoAtual, parametros, itens);

        // Valores orçados do mesmo semestre, por item
        List<Orcado> orcadosSemestre = getValoresOrcadosAnoTodasDependencias(conn, conndb2, anoAtual);

        // Mapeia os valores orçados por ID do item
        Map<Integer, Double> mapaOrcado = new HashMap<>();
        for (Orcado o : orcadosSemestre) {
            int idItem = o.getItem().getIdItem();
            mapaOrcado.put(idItem, o.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<Item, Double> entry : valoresSemestreAtual.entrySet()) {
            Item item = entry.getKey();
            double valorAtual = entry.getValue();
            double valorOrcado = mapaOrcado.getOrDefault(item.getIdItem(), 0.0);
            double diferenca = valorAtual - valorOrcado;
            double percentual = valorOrcado != 0 ? (diferenca / valorOrcado) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("item", item);
            resultadoItem.put("valorOrcado", valorOrcado);
            resultadoItem.put("valorRealizado", valorAtual);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

    // diferenca do orçado com realizado ok
    public static List<Map<String, Object>> compararRealizadosEOrcadosPorItemAnoTodasDependencias(Connection conn, Connection conndb2, int anoAnterior) {
        // Busca os valores realizados e orçados do semestre atual
        List<Realizado> realizados = getValoresRealizadosAnoTodasDependencias(conn, conndb2, anoAnterior);
        List<Orcado> orcados = getValoresOrcadosAnoTodasDependencias(conn, conndb2, anoAnterior);

        // Mapeia os valores orçados por ID do item
        Map<Integer, Double> mapaOrcado = new HashMap<>();
        for (Orcado o : orcados) {
            int idItem = o.getItem().getIdItem();
            mapaOrcado.put(idItem, o.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Realizado r : realizados) {
            Item item = r.getItem();
            int idItem = item.getIdItem();
            double valorRealizado = r.getValor();
            double valorOrcado = mapaOrcado.getOrDefault(idItem, 0.0);
            double diferenca = valorRealizado - valorOrcado;
            double percentual = valorOrcado != 0 ? (diferenca / valorOrcado) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("item", item);
            resultadoItem.put("valorOrcado", valorOrcado);
            resultadoItem.put("valorRealizado", valorRealizado);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

//--------------------------------------------------- parte  UPE ----------------------------------------------------------------------
    //pega os valores do semestre mesclado ok
    public static Map<String, Double> getValoresAnoMescladoByEmpresa(Connection conn, Connection conndb2, int anoAtual, String visao, List<String> parametros, List<String> itemUpe) throws SQLException {

        Map<String, Double> valoresPorItemNome = new HashMap<>();
        RealizadoUpeDAO realizadoDAO = new RealizadoUpeDAO();
        ProjetadoUpeDAO projetadoDAO = new ProjetadoUpeDAO();

        for (String item : itemUpe) {
            double somaItem = 0.0;

            for (int mes = 1; mes <= 12; mes++) {
                String parametro = parametros.get(mes - 1); // índice 0 a 11

                if (parametro.equalsIgnoreCase("realizado")) {
                    List<RealizadoUpe> realizados = realizadoDAO.getRealizadosJustificativaMesByEmpresa(conn, conndb2, item, mes, anoAtual);
                    somaItem += realizados.stream()
                            .filter(r -> r.getEmpresa() != null && r.getEmpresa().getItemUpe().equalsIgnoreCase(item))
                            .mapToDouble(RealizadoUpe::getValor)
                            .sum();
                } else if (parametro.equalsIgnoreCase("projetado")) {
                    List<ProjetadoUpe> projetados = projetadoDAO.getProjetadosJustificativaMesByEmpresa(conn, item, visao, mes, anoAtual);
                    somaItem += projetados.stream()
                            .filter(p -> p.getEmpresa() != null && p.getEmpresa().getItemUpe().equalsIgnoreCase(item))
                            .mapToDouble(ProjetadoUpe::getValor)
                            .sum();
                }
            }

            valoresPorItemNome.put(item, somaItem);
        }

        return valoresPorItemNome;
    }

    //pega os valores do semestre só realizado ok
    public static List<RealizadoUpe> getValoresRealizadosAnoByEmpresa(Connection conn, Connection conndb2, int ano, List<String> itemUpe) {
        RealizadoUpeDAO realizadoDAO = new RealizadoUpeDAO();
        List<RealizadoUpe> resultado = new ArrayList<>();

        for (String item : itemUpe) {
            List<RealizadoUpe> realizados = realizadoDAO.getSomaRealizadosAnoByEmpresa(conn, conndb2, item, ano);

            double soma = realizados.stream()
                    .filter(r -> r.getEmpresa() != null && r.getEmpresa().getItemUpe().equalsIgnoreCase(item))
                    .mapToDouble(RealizadoUpe::getValor)
                    .sum();

            if (!realizados.isEmpty()) {
                RealizadoUpe resumo = new RealizadoUpe();
                resumo.setEmpresa(realizados.get(0).getEmpresa());
                resumo.setAnoRealizado(ano);
                resumo.setValor(soma);
                resultado.add(resumo);
            }
        }

        return resultado;
    }

    //pega o orçado ok
    public static List<OrcadoUpe> getValoresOrcadosAnoByEmpresa(Connection conn, Connection conndb2, int ano, List<String> itemUpe) {
        OrcadoUpeDAO orcadoDAO = new OrcadoUpeDAO();
        List<OrcadoUpe> resultado = new ArrayList<>();

        for (String item : itemUpe) {
            List<OrcadoUpe> orcados = orcadoDAO.getSomaOrcadosAnoByEmpresa(conn, conndb2, item, ano);

            double soma = orcados.stream()
                    .filter(o -> o.getEmpresa() != null && o.getEmpresa().getItemUpe().equalsIgnoreCase(item))
                    .mapToDouble(OrcadoUpe::getValor)
                    .sum();

            if (!orcados.isEmpty()) {
                OrcadoUpe resumo = new OrcadoUpe();
                resumo.setEmpresa(orcados.get(0).getEmpresa());
                resumo.setAnoOrcado(ano);
                resumo.setValor(soma);
                resultado.add(resumo);
            }
        }

        return resultado;
    }

    // faz a diferença entre os realizados (tem projetado tbm) ok
    public static List<Map<String, Object>> compararRealizadosEProjetadosPorItemAnoByEmpresa(Connection conn, Connection conndb2, int anoAtual, String visao, List<String> parametros, List<String> itemUpe) throws SQLException {

        int anoAnterior = anoAtual - 1;

        // Valores do semestre atual (realizado/projetado mesclado), por nome do item
        Map<String, Double> valoresSemestreAtual = getValoresAnoMescladoByEmpresa(conn, conndb2, anoAtual, visao, parametros, itemUpe);

        // Valores do semestre anterior (realizados), por nome do item
        List<RealizadoUpe> realizadosSemestreAnterior = getValoresRealizadosAnoByEmpresa(conn, conndb2, anoAnterior, itemUpe);

        // Mapeia os valores anteriores por nome do item
        Map<String, Double> mapaAnterior = new HashMap<>();
        for (RealizadoUpe r : realizadosSemestreAnterior) {
            String nomeItem = r.getEmpresa().getItemUpe();
            mapaAnterior.put(nomeItem, r.getValor());
        }

        // Lista de resultados por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<String, Double> entry : valoresSemestreAtual.entrySet()) {
            String nomeItem = entry.getKey();
            double valorAtual = entry.getValue();
            double valorAnterior = mapaAnterior.getOrDefault(nomeItem, 0.0);
            double diferenca = valorAtual - valorAnterior;
            double percentual = valorAnterior != 0 ? (diferenca / valorAnterior) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("itemUpe", nomeItem);
            resultadoItem.put("valorAnterior", valorAnterior);
            resultadoItem.put("valorAtual", valorAtual);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

    // faz a diferença entre os realizados (só tem realiado) ok
    public static List<Map<String, Object>> compararRealizadosPorItemAnoByEmpresa(Connection conn, Connection conndb2, int anoReferencia, List<String> itemUpe) {

        int anoAnterior = anoReferencia - 1;

        // Realizados do semestre atual
        List<RealizadoUpe> realizadosAtual = getValoresRealizadosAnoByEmpresa(conn, conndb2, anoReferencia, itemUpe);

        // Realizados do semestre anterior
        List<RealizadoUpe> realizadosAnterior = getValoresRealizadosAnoByEmpresa(conn, conndb2, anoAnterior, itemUpe);

        // Mapeia os valores por itemUpe para o ano anterior
        Map<String, Double> mapaAnterior = new HashMap<>();
        for (RealizadoUpe r : realizadosAnterior) {
            String item = r.getEmpresa().getItemUpe();
            mapaAnterior.put(item, r.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (RealizadoUpe rAtual : realizadosAtual) {
            String item = rAtual.getEmpresa().getItemUpe();
            double valorAtual = rAtual.getValor();
            double valorAnterior = mapaAnterior.getOrDefault(item, 0.0);
            double diferenca = valorAtual - valorAnterior;
            double percentual = valorAnterior != 0 ? (diferenca / valorAnterior) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("itemUpe", item);
            resultadoItem.put("valorAnterior", valorAnterior);
            resultadoItem.put("valorAtual", valorAtual);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

    // diferenca doo orçado com projetado 
    public static List<Map<String, Object>> compararProjetadosEOrcadosPorItemAnoByEmpresa(Connection conn, Connection conndb2, int anoAtual, String visao, List<String> parametros, List<String> itemUpe) throws SQLException {

        // Valores do semestre atual (realizado/projetado mesclado), por nome do item
        Map<String, Double> valoresSemestreAtual = getValoresAnoMescladoByEmpresa(conn, conndb2, anoAtual, visao, parametros, itemUpe);

        // Valores orçados do mesmo semestre, por nome do item
        List<OrcadoUpe> orcadosSemestre = getValoresOrcadosAnoByEmpresa(conn, conndb2, anoAtual, itemUpe);

        // Mapeia os valores orçados por nome do item
        Map<String, Double> mapaOrcado = new HashMap<>();
        for (OrcadoUpe o : orcadosSemestre) {
            String nomeItem = o.getEmpresa().getItemUpe();
            mapaOrcado.put(nomeItem, o.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<String, Double> entry : valoresSemestreAtual.entrySet()) {
            String nomeItem = entry.getKey();
            double valorAtual = entry.getValue();
            double valorOrcado = mapaOrcado.getOrDefault(nomeItem, 0.0);
            double diferenca = valorAtual - valorOrcado;
            double percentual = valorOrcado != 0 ? (diferenca / valorOrcado) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("itemUpe", nomeItem);
            resultadoItem.put("valorOrcado", valorOrcado);
            resultadoItem.put("valorRealizado", valorAtual);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

    // diferenca do orçado com realizado 
    public static List<Map<String, Object>> compararRealizadosEOrcadosPorItemAnoByEmpresa(Connection conn, Connection conndb2, int anoAnterior, List<String> itemUpe) {

        // Busca os valores realizados e orçados do semestre atual
        List<RealizadoUpe> realizados = getValoresRealizadosAnoByEmpresa(conn, conndb2, anoAnterior, itemUpe);
        List<OrcadoUpe> orcados = getValoresOrcadosAnoByEmpresa(conn, conndb2, anoAnterior, itemUpe);

        // Mapeia os valores orçados por nome do item
        Map<String, Double> mapaOrcado = new HashMap<>();
        for (OrcadoUpe o : orcados) {
            String nomeItem = o.getEmpresa().getItemUpe();
            mapaOrcado.put(nomeItem, o.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (RealizadoUpe r : realizados) {
            String nomeItem = r.getEmpresa().getItemUpe();
            double valorRealizado = r.getValor();
            double valorOrcado = mapaOrcado.getOrDefault(nomeItem, 0.0);
            double diferenca = valorRealizado - valorOrcado;
            double percentual = valorOrcado != 0 ? (diferenca / valorOrcado) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("itemUpe", nomeItem);
            resultadoItem.put("valorOrcado", valorOrcado);
            resultadoItem.put("valorRealizado", valorRealizado);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

//    -----------------------------------------------------------------------------------------------------------------------------
    public static void atualizarJustificativaAno(JustificativaAno justificativa) throws SQLException {
        JustificativaAnoDAO dao = new JustificativaAnoDAO();
        dao.updateJustificativaAno(justificativa);
    }

    public static void atualizarJustificativaAnoUpe(JustificativaAnoUpe justificativa) throws SQLException {
        JustificativaAnoUpeDAO dao = new JustificativaAnoUpeDAO();
        dao.updateJustificativaAno(justificativa);
    }

    public static void adicionarJustificativaAno(JustificativaAno justificativa) throws SQLException {
        JustificativaAnoDAO dao = new JustificativaAnoDAO();
        dao.addJustificativaAno(justificativa);

    }

    public static void adicionarJustificativaAnoUpe(JustificativaAnoUpe justificativa) {
        JustificativaAnoUpeDAO dao = new JustificativaAnoUpeDAO();
        dao.addJustificativaAnoUpe(justificativa);
    }

    public static List<JustificativaAno> obterJustificativasPorDependencia(List<Item> itens, int anoReferencia) {
        JustificativaAnoDAO dao = new JustificativaAnoDAO();
        List<JustificativaAno> listaSemStatusEnvio = dao.getJustificativasRecentesPorPeriodoByDependencia(itens, anoReferencia);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static List<JustificativaAno> obterTodasJustificativas(int anoReferencia) {
        JustificativaAnoDAO dao = new JustificativaAnoDAO();
        List<JustificativaAno> listaSemStatusEnvio = dao.getAllJustificativasRecentesPorPeriodo(anoReferencia);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static List<JustificativaAnoUpe> ObterJustificativasGerencial(List<String> itens, int anoReferencia) {
        JustificativaAnoUpeDAO dao = new JustificativaAnoUpeDAO();
        List<JustificativaAnoUpe> listaSemStatusEnvio = dao.getJustificativasGerencialPorPeriodo(itens, anoReferencia);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }
}
