/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import com.fasterxml.jackson.core.JsonProcessingException;
import conexao.Conexao;
import dao.ItemDAO;
import dao.JustificativaSemAnteriorDAO;
import dao.JustificativaSemAnteriorUpeDAO;
import dao.ProjetadoDAO;
import dao.ProjetadoUpeDAO;
import dao.RealizadoDAO;
import dao.RealizadoUpeDAO;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import models.Item;
import models.JustificativaSemAnterior;
import models.JustificativaSemAnteriorUpe;
import models.Projetado;
import models.ProjetadoUpe;
import models.Realizado;
import models.RealizadoUpe;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Collectors;
import models.Empresa;
import models.GrupoItem;
import utilities.ComparacoesUtil;
import utilities.NumeroUtils;
import utilities.SerializationUtil;
import dao.EmpresaDAO;
import java.text.ParseException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import utilities.DataHoraUtils;
import java.util.logging.Logger;
import java.util.logging.Level;


/**
 *
 * @author T1092408
 */
public class JustificativaSemAnteriorService {

    
    public static void salvarJustificativas(List<JustificativaSemAnterior> justificativas)throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();
            int mesAtual = dataHoraPreenchimento.getMonthValue();
            int anoAtual = dataHoraPreenchimento.getYear();

            for (JustificativaSemAnterior justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                Integer semestre = justificativa.getPeriodoReferencia();
                int anoReferencia;

                // Se estamos no 1º semestre e o período é 2, então é do ano anterior
                if (mesAtual <= 6 && semestre == 2) {
                    anoReferencia = anoAtual - 1;
                } else {
                    anoReferencia = anoAtual;
                }

                String dataAno = (semestre == 1)
                        ? anoReferencia + "-01-01"
                        : anoReferencia + "-07-01";

                justificativa.setDataJustificativa(DataHoraUtils.formatStringToDate(dataAno));
                adicionarJustificativaSemAnterior(justificativa);
            }

            conn.commit();
        } catch (SQLException | ParseException | IllegalArgumentException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaSemAnteriorService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
    
    public static void salvarJustificativasUpe(List<JustificativaSemAnteriorUpe> justificativas)throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();
            int mesAtual = dataHoraPreenchimento.getMonthValue();
            int anoAtual = dataHoraPreenchimento.getYear();

            for (JustificativaSemAnteriorUpe justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                Integer semestre = justificativa.getPeriodoReferencia();
                int anoReferencia;

                // Se estamos no 1º semestre e o período é 2, então é do ano anterior
                if (mesAtual <= 6 && semestre == 2) {
                    anoReferencia = anoAtual - 1;
                } else {
                    anoReferencia = anoAtual;
                }

                String dataAno = (semestre == 1)
                        ? anoReferencia + "-01-01"
                        : anoReferencia + "-07-01";

                justificativa.setDataJustificativa(DataHoraUtils.formatStringToDate(dataAno));
                adicionarJustificativaSemAnteriorUpe(justificativa);
            }

            conn.commit();
        } catch (SQLException | ParseException | IllegalArgumentException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaSemAnteriorService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarJustificativas(List<JustificativaSemAnterior> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaSemAnterior justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                atualizarJustificativaSemAnterior(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaSemAnteriorService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarJustificativasUpe(List<JustificativaSemAnteriorUpe> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaSemAnteriorUpe justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                atualizarJustificativaSemAnteriorUpe(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaSemAnteriorService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static String obterJustificativaSemAnteriorPorDependencia(int dependencia) throws SQLException, JsonProcessingException {
        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        int semestreAtual = (mesAtual <= 6) ? 1 : 2;

        int semestreAnterior;
        int anoSemestreAnterior;

        if (semestreAtual == 1) {
            semestreAnterior = 2;
            anoSemestreAnterior = anoAtual - 1;
        } else {
            semestreAnterior = 1;
            anoSemestreAnterior = anoAtual;
        }

        boolean incluirAnterior = (mesAtual == 1 || mesAtual == 7);

        Map<String, Object> resultadoFinal = new HashMap<>();
        // ---------- SEMESTRE ATUAL ----------
        List<Map<String, Object>> gruposAtual = montarDadosJsonSemAtualPorDependencia(semestreAtual, dependencia, anoAtual);
        resultadoFinal.put(semestreAtual + "° Semestre de " + anoAtual, gruposAtual);

        // ---------- SEMESTRE ANTERIOR ----------
        if (incluirAnterior) {
            List<Map<String, Object>> gruposAnterior = montarDadosJsonSemAnteriorPorDependencia(semestreAnterior, dependencia, anoSemestreAnterior);

            resultadoFinal.put(semestreAnterior + "° Semestre de " + anoSemestreAnterior, gruposAnterior);

        }

        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);
        System.out.println("jsonString no service: " +jsonString);
        return jsonString;

    }

    private static List<Map<String, Object>> montarDadosJsonSemAtualPorDependencia(int semestreAtual, int dependencia, int anoAtual) throws SQLException {
        List<Item> listaItens = ItemService.obterItensPorDependencia(dependencia);
        List<GrupoItem> listaGruposItem = GrupoItemService.obterGrupoItensPorDependencia(dependencia);
        List<JustificativaSemAnterior> listaJustificativas = obterJustificativasPorDependencia(listaItens, semestreAtual,anoAtual);
        List<String> parametros = ComparacoesUtil.getParametrosSemestre();

        if (listaItens == null || listaGruposItem == null) {
            throw new IllegalStateException("Itens ou grupos não encontrados para a dependência " + dependencia);
        }

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoSemestralRealizado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoSemestralRealizadoGlobal = compararRealizadosEProjetadosPorItemSemestreByDependencia(conn, conndb2, semestreAtual, dependencia, anoAtual, parametros, listaItens);

            for (Map<String, Object> comparacaoRealizado : comparacaoSemestralRealizadoGlobal) {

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
                    comparacaoSemestralRealizado.put(idItem, comparacaoRealizado);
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
                    JustificativaSemAnterior justificativaEncontrada = listaJustificativas.stream()
                            .filter(j -> Objects.equals(j.getItem().getIdItem(), item.getIdItem()))
                            .findFirst()
                            .orElse(null);

                    if (justificativaEncontrada != null) {
                        justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                        justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                        justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                        justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                        justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                        justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                        justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
                    } else {
                        justificativaMap.put("idJustificativa", 0);
                        justificativaMap.put("dataJustificativa", null);
                        justificativaMap.put("dataHoraPreenchimento", null);
                        justificativaMap.put("justificativaRealizRealiz", "");
                        justificativaMap.put("nomeFuncionario", "");
                        justificativaMap.put("statusGestor", 0);
                        justificativaMap.put("statusEnvio", 0);
                    }

                    itemMap.put("justificativa", justificativaMap);

                    itemMap.put("comparacaoRealizado", comparacaoSemestralRealizado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", semestreAtual);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    private static List<Map<String, Object>> montarDadosJsonSemAnteriorPorDependencia(int semestreAnterior, int dependencia, int ano) throws SQLException {
        List<Item> listaItens = ItemService.obterItensPorDependencia(dependencia);
        List<GrupoItem> listaGruposItem = GrupoItemService.obterGrupoItensPorDependencia(dependencia);
        List<JustificativaSemAnterior> listaJustificativas = obterJustificativasPorDependencia(listaItens, semestreAnterior, ano);

        if (listaItens == null || listaGruposItem == null) {
            throw new IllegalStateException("Itens ou grupos não encontrados para a dependência " + dependencia);
        }

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());


// Executa comparações uma única vez para todos os itens
        Map<Integer, Map<String, Object>> comparacaoSemestralRealizado = new HashMap<>();

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoSemestralRealizadoGlobal = compararRealizadosPorItemSemestreByDependencia(conn, conndb2, semestreAnterior, dependencia, ano);
//                PARTE 2 ()

            for (Map<String, Object> comparacaoRealizado : comparacaoSemestralRealizadoGlobal) {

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
                    comparacaoSemestralRealizado.put(idItem, comparacaoRealizado);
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
                    JustificativaSemAnterior justificativaEncontrada = listaJustificativas.stream()
                            .filter(j -> Objects.equals(j.getItem().getIdItem(), item.getIdItem()))
                            .findFirst()
                            .orElse(null);

                    if (justificativaEncontrada != null) {
                        justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                        justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                        justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                        justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                        justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                        justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                        justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
                    } else {
                        justificativaMap.put("idJustificativa", 0);
                        justificativaMap.put("dataJustificativa", null);
                        justificativaMap.put("dataHoraPreenchimento", null);
                        justificativaMap.put("justificativaRealizRealiz", "");
                        justificativaMap.put("nomeFuncionario", "");
                        justificativaMap.put("statusGestor", 0);
                        justificativaMap.put("statusEnvio", 0);
                    }

                    itemMap.put("justificativa", justificativaMap);

                    itemMap.put("comparacaoRealizado", comparacaoSemestralRealizado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", semestreAnterior);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    public static String obterJustificativaSemAnteriorTodasDependencias() throws SQLException, JsonProcessingException {
        // Cálculo de semestre atual e anterior
        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        int semestreAtual = (mesAtual <= 6) ? 1 : 2;

        int semestreAnterior;
        int anoSemestreAnterior;

        if (semestreAtual == 1) {
            semestreAnterior = 2;
            anoSemestreAnterior = anoAtual - 1;
        } else {
            semestreAnterior = 1;
            anoSemestreAnterior = anoAtual;
        }

        boolean incluirAnterior = (mesAtual == 1 || mesAtual == 7);
        
        List<Item> todosItens = ItemService.obterTodosItens();
        List<GrupoItem> todosGruposItem = GrupoItemService.obterTodosGrupos();
        List<JustificativaSemAnterior> listaJustificativasAtual = obterTodasJustificativas(semestreAtual,anoAtual);
        List<JustificativaSemAnterior> listaJustificativasAnterior = obterTodasJustificativas(semestreAnterior,anoSemestreAnterior);

        if (todosItens == null || todosGruposItem == null || listaJustificativasAtual == null || listaJustificativasAnterior == null) {
            throw new IllegalStateException("Dados não encontrados para alguma dependência");
        }

        // Agrupamentos
        Map<Integer, List<JustificativaSemAnterior>> justificativasPorDependenciaAtual = listaJustificativasAtual.stream()
                .collect(Collectors.groupingBy(j -> j.getItem().getDependencia().getPrefixo()));
        Map<Integer, List<JustificativaSemAnterior>> justificativasPorDependenciaAnterior = listaJustificativasAnterior.stream()
                .collect(Collectors.groupingBy(j -> j.getItem().getDependencia().getPrefixo()));
        Map<Integer, List<Item>> itensPorDependencia = todosItens.stream()
                .collect(Collectors.groupingBy(i -> i.getDependencia().getPrefixo()));
        Map<Integer, List<GrupoItem>> gruposPorDependencia = todosGruposItem.stream()
                .collect(Collectors.groupingBy(g -> g.getDependencia().getPrefixo()));

        Map<String, Object> resultadoFinal = new HashMap<>();

        // ---------- SEMESTRE ATUAL ----------
        List<Map<String, Object>> gruposAtual = new ArrayList<>();

        for (Map.Entry<Integer, List<Item>> entry : itensPorDependencia.entrySet()) {
            int dep = entry.getKey();
            List<Item> listaItens = entry.getValue();
            List<GrupoItem> listaGruposItem = gruposPorDependencia.getOrDefault(dep, new ArrayList<>());

            gruposAtual.addAll(montarDadosJsonSemAtualTodasDependencias(semestreAtual, listaGruposItem, listaItens, justificativasPorDependenciaAtual, dep, anoAtual));
        }

        resultadoFinal.put(semestreAtual + "° Semestre de " + anoAtual, gruposAtual);

        // ---------- SEMESTRE ANTERIOR ----------
        if (incluirAnterior) {
            List<Map<String, Object>> gruposAnterior = new ArrayList<>();

            for (Map.Entry<Integer, List<Item>> entry : itensPorDependencia.entrySet()) {
                int dep = entry.getKey();
                List<Item> listaItens = entry.getValue();
                List<GrupoItem> listaGruposItem = gruposPorDependencia.getOrDefault(dep, new ArrayList<>());
                gruposAnterior.addAll(montarDadosJsonSemAnteriorTodasDependencias(semestreAnterior, listaGruposItem, justificativasPorDependenciaAnterior, dep, anoSemestreAnterior));
            }

            resultadoFinal.put(semestreAnterior + "° Semestre de " + anoSemestreAnterior, gruposAnterior);
        }

        // Serialização
        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);
        System.out.println("jsonString no service: " +jsonString);
        return jsonString;
    }

    private static List<Map<String, Object>> montarDadosJsonSemAtualTodasDependencias(int semestreAtual, List<GrupoItem> listaGruposItem, List<Item> listaItens, Map<Integer, List<JustificativaSemAnterior>> justificativasPorDependencia, int dependencia, int anoAtual) throws SQLException {
        List<String> parametros = ComparacoesUtil.getParametrosSemestre();

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoSemestralRealizado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoSemestralRealizadoGlobal = compararRealizadosEProjetadosPorItemSemestreTodasDependencias(conn, conndb2, semestreAtual, anoAtual, parametros, listaItens);

            for (Map<String, Object> comparacaoRealizado : comparacaoSemestralRealizadoGlobal) {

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
                    comparacaoSemestralRealizado.put(idItem, comparacaoRealizado);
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

                    JustificativaSemAnterior justificativaEncontrada = justificativasPorDependencia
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
                        justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                        justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                        justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
                    } else {
                        justificativaMap.put("idJustificativa", 0);
                        justificativaMap.put("dataJustificativa", null);
                        justificativaMap.put("dataHoraPreenchimento", null);
                        justificativaMap.put("justificativaRealizRealiz", "");
                        justificativaMap.put("nomeFuncionario", "");
                        justificativaMap.put("statusGestor", 0);
                        justificativaMap.put("statusEnvio", 0);
                    }

                    itemMap.put("justificativa", justificativaMap);

                    // Adaptação para comparação semstre
                    itemMap.put("comparacaoRealizado", comparacaoSemestralRealizado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", semestreAtual);
                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    private static List<Map<String, Object>> montarDadosJsonSemAnteriorTodasDependencias(int semestreAnterior, List<GrupoItem> listaGruposItem, Map<Integer, List<JustificativaSemAnterior>> justificativasPorDependencia, int dependencia, int ano) throws SQLException {

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoSemestralRealizado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoSemestralRealizadoGlobal = compararRealizadosPorItemSemestreTodasDependencias(conn, conndb2, semestreAnterior, ano);
//                PARTE 2 ()

            for (Map<String, Object> comparacaoRealizado : comparacaoSemestralRealizadoGlobal) {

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
                    comparacaoSemestralRealizado.put(idItem, comparacaoRealizado);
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

                    JustificativaSemAnterior justificativaEncontrada = justificativasPorDependencia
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
                        justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                        justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                        justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
                    } else {
                        justificativaMap.put("idJustificativa", 0);
                        justificativaMap.put("dataJustificativa", null);
                        justificativaMap.put("dataHoraPreenchimento", null);
                        justificativaMap.put("justificativaRealizRealiz", "");
                        justificativaMap.put("nomeFuncionario", "");
                        justificativaMap.put("statusGestor", 0);
                        justificativaMap.put("statusEnvio", 0);
                    }

                    itemMap.put("justificativa", justificativaMap);

                    itemMap.put("comparacaoRealizado", comparacaoSemestralRealizado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", semestreAnterior);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    public static String obterJustificativaSemAnteriorGerencial() throws SQLException, JsonProcessingException {
        int codVisao = 1;
        String visao = "gerencial";

        // Dependência fixa
        int dependencia = 9510;

        Map<String, Object> resultadoFinal = new HashMap<>();

        // Cálculo de semestre atual e anterior
        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        int semestreAtual = (mesAtual <= 6) ? 1 : 2;

        int semestreAnterior;
        int anoSemestreAnterior;

        if (semestreAtual == 1) {
            semestreAnterior = 2;
            anoSemestreAnterior = anoAtual - 1;
        } else {
            semestreAnterior = 1;
            anoSemestreAnterior = anoAtual;
        }

        boolean incluirAnterior = (mesAtual == 1 || mesAtual == 7);

        // ---------- SEMESTRE ATUAL ----------
        Map<String, Object> gruposAtual = montarDadosJsonSemAtualGerencial(semestreAtual,
                codVisao, visao, dependencia, anoAtual
        );

        resultadoFinal.put(semestreAnterior + "° Semestre de " + anoAtual, gruposAtual);

        // ---------- SEMESTRE ANTERIOR ----------
        if (incluirAnterior) {
            Map<String, Object> gruposAnterior = montarDadosJsonSemAnteriorGerencial(semestreAnterior, codVisao,
                    dependencia, anoSemestreAnterior
            );

            resultadoFinal.put(anoSemestreAnterior + "° Semestre de " + anoSemestreAnterior, gruposAnterior);
        }

        // Serialização
        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);
        System.out.println("jsonString no service: " +jsonString);

        return jsonString;
    }

    private static Map<String, Object> montarDadosJsonSemAtualGerencial(int semestreAtual, int codVisao, String visao, int dependencia, int anoAtual) throws SQLException {

        List<Map<String, Object>> empresas = new ArrayList<>();
        List<String> todosItens = new ArrayList<>();
        List<String> parametros = ComparacoesUtil.getParametrosSemestre();
        // Obter dados

        double mi = 500000.0;

        List<Empresa> listaEmpresas = EmpresaService.obterEmpresasPeloCodVisao(codVisao);

        Map<String, Empresa> empresasFiltradasPorItemUpe = new LinkedHashMap<>();
        Map<String, Object> comparacoesAnuaisPorEmpresa = new LinkedHashMap<>();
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

        List<JustificativaSemAnteriorUpe> listaJustificativas = ObterJustificativasGerencial(todosItens, semestreAtual, anoAtual);

        // Etapa 1: Filtrar empresas com base nas comparações
        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            EmpresaDAO empresaDAO = new EmpresaDAO();

            List<Map<String, Object>> comparacaoRealizadoGlobal = compararRealizadosEProjetadosPorItemSemestreByEmpresa(conn, conndb2, semestreAtual, anoAtual, visao, parametros, todosItens);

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

            JustificativaSemAnteriorUpe justificativaEncontrada = listaJustificativas.stream()
                    .filter(j -> Objects.equals(j.getItemUpe(), empresa.getItemUpe()))
                    .findFirst()
                    .orElse(null);

            if (justificativaEncontrada != null) {
                justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
            } else {
                justificativaMap.put("idJustificativa", 0);
                justificativaMap.put("dataJustificativa", null);
                justificativaMap.put("dataHoraPreenchimento", null);
                justificativaMap.put("justificativaRealizRealiz", "");
                justificativaMap.put("nomeFuncionario", "");
                justificativaMap.put("statusGestor", 0);
                justificativaMap.put("statusEnvio", 0);
            }

            empresaMap.put("justificativa", justificativaMap);

            empresaMap.put("comparacaoRealizado", comparacoesAnuaisPorEmpresa.get(empresa.getItemUpe()));
            empresaMap.put("periodoReferencia", semestreAtual);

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
        List<JustificativaSemAnterior> listaJustificativasItens = obterJustificativasPorDependencia(listaItens, semestreAtual, anoAtual);

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoSemestralRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoSemestralOrcado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());


        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            List<Map<String, Object>> comparacaoSemestralRealizadoGlobal = compararRealizadosEProjetadosPorItemSemestreByDependencia(conn, conndb2, semestreAtual, dependencia, anoAtual, parametros, listaItens);

            ItemDAO itemDAO = new ItemDAO();

            for (Map<String, Object> comparacaoRealizado : comparacaoSemestralRealizadoGlobal) {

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
                    comparacaoSemestralRealizado.put(idItem, comparacaoRealizado);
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
                    JustificativaSemAnterior justificativaEncontrada = listaJustificativasItens.stream()
                            .filter(j -> Objects.equals(j.getItem().getIdItem(), item.getIdItem()))
                            .findFirst()
                            .orElse(null);

                    if (justificativaEncontrada != null) {
                        justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                        justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                        justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                        justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                        justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                        justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                        justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
                    } else {
                        justificativaMap.put("idJustificativa", 0);
                        justificativaMap.put("dataJustificativa", null);
                        justificativaMap.put("dataHoraPreenchimento", null);
                        justificativaMap.put("justificativaRealizRealiz", "");
                        justificativaMap.put("nomeFuncionario", "");
                        justificativaMap.put("statusGestor", 0);
                        justificativaMap.put("statusEnvio", 0);
                    }

                    itemMap.put("justificativa", justificativaMap);

                    itemMap.put("comparacaoRealizado", comparacaoSemestralRealizado.get(item.getIdItem()));
                    itemMap.put("comparacaoOrcado", comparacaoSemestralOrcado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", semestreAtual);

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

    private static Map<String, Object> montarDadosJsonSemAnteriorGerencial(int semestreAnterior, int codVisao, int dependencia, int ano) throws SQLException {

        List<Map<String, Object>> empresas = new ArrayList<>();
        List<String> todosItens = new ArrayList<>();
        // Obter dados
        
        double mi = 500000.0;

        List<Empresa> listaEmpresas = EmpresaService.obterEmpresasPeloCodVisao(codVisao);

        Map<String, Empresa> empresasFiltradasPorItemUpe = new LinkedHashMap<>();
        Map<String, Object> comparacoesAnuaisPorEmpresa = new LinkedHashMap<>();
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

        List<JustificativaSemAnteriorUpe> listaJustificativas = ObterJustificativasGerencial(todosItens, semestreAnterior, ano);

        // Etapa 1: Filtrar empresas com base nas comparações
        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            EmpresaDAO empresaDAO = new EmpresaDAO();

            List<Map<String, Object>> comparacaoRealizadoGlobal = compararRealizadosPorItemSemestreByEmpresa(conn, conndb2, semestreAnterior, ano, todosItens);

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

            JustificativaSemAnteriorUpe justificativaEncontrada = listaJustificativas.stream()
                    .filter(j -> Objects.equals(j.getItemUpe(), empresa.getItemUpe()))
                    .findFirst()
                    .orElse(null);

            if (justificativaEncontrada != null) {
                justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
            } else {
                justificativaMap.put("idJustificativa", 0);
                justificativaMap.put("dataJustificativa", null);
                justificativaMap.put("dataHoraPreenchimento", null);
                justificativaMap.put("justificativaRealizRealiz", "");
                justificativaMap.put("nomeFuncionario", "");
                justificativaMap.put("statusGestor", 0);
                justificativaMap.put("statusEnvio", 0);
            }

            empresaMap.put("justificativa", justificativaMap);

            empresaMap.put("comparacaoRealizado", comparacoesAnuaisPorEmpresa.get(empresa.getItemUpe()));
            empresaMap.put("periodoReferencia", semestreAnterior);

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
        List<JustificativaSemAnterior> listaJustificativasItens = obterJustificativasPorDependencia(listaItens, semestreAnterior, ano);

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoSemestralRealizado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            List<Map<String, Object>> comparacaoSemestralRealizadoGlobal = compararRealizadosPorItemSemestreByDependencia(conn, conndb2, semestreAnterior, dependencia, ano);

            ItemDAO itemDAO = new ItemDAO();

            for (Map<String, Object> comparacaoRealizado : comparacaoSemestralRealizadoGlobal) {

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
                    comparacaoSemestralRealizado.put(idItem, comparacaoRealizado);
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
                    JustificativaSemAnterior justificativaEncontrada = listaJustificativasItens.stream()
                            .filter(j -> Objects.equals(j.getItem().getIdItem(), item.getIdItem()))
                            .findFirst()
                            .orElse(null);

                    if (justificativaEncontrada != null) {
                        justificativaMap.put("idJustificativa", justificativaEncontrada.getIdJustificativa());
                        justificativaMap.put("dataJustificativa", justificativaEncontrada.getDataJustificativa());
                        justificativaMap.put("dataHoraPreenchimento", justificativaEncontrada.getDataHoraPreenchimento());
                        justificativaMap.put("justificativaRealizRealiz", justificativaEncontrada.getJustificativaRealizRealiz());
                        justificativaMap.put("nomeFuncionario", justificativaEncontrada.getFuncionario().getNome());
                        justificativaMap.put("statusGestor", justificativaEncontrada.getStatusGestor());
                        justificativaMap.put("statusEnvio", justificativaEncontrada.getStatusEnvio());
                    } else {
                        justificativaMap.put("idJustificativa", 0);
                        justificativaMap.put("dataJustificativa", null);
                        justificativaMap.put("dataHoraPreenchimento", null);
                        justificativaMap.put("justificativaRealizRealiz", "");
                        justificativaMap.put("nomeFuncionario", "");
                        justificativaMap.put("statusGestor", 0);
                        justificativaMap.put("statusEnvio", 0);
                    }

                    itemMap.put("justificativa", justificativaMap);

                    itemMap.put("comparacaoRealizado", comparacaoSemestralRealizado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", semestreAnterior);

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
    //pega os valores do semestre mesclado ok

    public static Map<Item, Double> getValoresSemMescladoByDependencia(Connection conn, Connection conndb2, int semestreAtual, int dependencia, int ano, List<String> parametros, List<Item> itens) throws SQLException {

        Map<Item, Double> valoresPorItem = new HashMap<>();
        RealizadoDAO realizado = new RealizadoDAO();
        ProjetadoDAO projetado = new ProjetadoDAO();

        int startMonth = (semestreAtual - 1) * 6 + 1;

        for (Item item : itens) {
            double somaItem = 0.0;

            for (int i = 0; i < 6; i++) {
                String parametro = parametros.get(i);
                int mes = startMonth + i;

                if (parametro.equalsIgnoreCase("realizado")) {
                    List<Realizado> realizados = realizado.getRealizadosJustificativaMesByDependencia(conn, conndb2, dependencia, mes, ano);
                    somaItem += realizados.stream()
                            .filter(r -> r.getItem().equals(item))
                            .mapToDouble(Realizado::getValor)
                            .sum();
                } else if (parametro.equalsIgnoreCase("projetado")) {
                    List<Projetado> projetados = projetado.getProjetadosJustificativaMesByDependencia(conn, conndb2, dependencia, Arrays.asList(item), mes, ano);
                    somaItem += projetados.stream()
                            .mapToDouble(Projetado::getValor)
                            .sum();
                }
            }

            valoresPorItem.put(item, somaItem);
        }

        return valoresPorItem;
    }

    //pega os valores do semestre só realizado ok
    public static List<Realizado> getValoresRealizadosSemByDependencia(Connection conn, Connection conndb2, int semestre, int dependencia, int ano) {
        RealizadoDAO realizado = new RealizadoDAO();
        // Retorna a lista de realizados por item
        return realizado.getSomaRealizadosSemestreByDependencia(conn, conndb2, dependencia, semestre, ano);
    }

    // faz a diferença entre os realizados (tem projetado tbm) ok
    public static List<Map<String, Object>> compararRealizadosEProjetadosPorItemSemestreByDependencia(Connection conn, Connection conndb2, int semestreAtual, int dependencia, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {

        // Determina o semestre e ano do período anterior
        int semestreAnterior;
        int anoDoSemestreAnterior;

        if (semestreAtual == 1) {
            semestreAnterior = 2;
            anoDoSemestreAnterior = anoAtual - 1;
        } else {
            semestreAnterior = 1;
            anoDoSemestreAnterior = anoAtual;
        }

        // Valores do semestre atual (realizado/projetado mesclado), por item
        Map<Item, Double> valoresSemestreAtual = getValoresSemMescladoByDependencia(conn, conndb2, semestreAtual, dependencia, anoAtual, parametros, itens);

        // Valores do semestre anterior (realizados), por item
        List<Realizado> realizadosSemestreAnterior = getValoresRealizadosSemByDependencia(conn, conndb2, semestreAnterior, dependencia, anoDoSemestreAnterior);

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
    public static List<Map<String, Object>> compararRealizadosPorItemSemestreByDependencia(Connection conn, Connection conndb2, int semestreReferencia, int dependencia, int anoReferencia) {
        // Determina o semestre e ano do período anterior
        int semestreAnterior;
        int anoDoSemestreAnterior;

        if (semestreReferencia == 1) {
            semestreAnterior = 2;
            anoDoSemestreAnterior = anoReferencia - 1;
        } else {
            semestreAnterior = 1;
            anoDoSemestreAnterior = anoReferencia;
        }

        // Realizados do semestre atual
        List<Realizado> realizadosAtual = getValoresRealizadosSemByDependencia(conn, conndb2, semestreReferencia, dependencia, anoReferencia);

        // Realizados do semestre anterior
        List<Realizado> realizadosAnterior = getValoresRealizadosSemByDependencia(conn, conndb2, semestreAnterior, dependencia, anoDoSemestreAnterior);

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

//------------------------------------------ parte todas dependencias ----------------------------------------------------------------------
    public static Map<Item, Double> getValoresSemMescladoTodasDependencias(Connection conn, Connection conndb2, int semestreAtual, int ano, List<String> parametros, List<Item> itens) throws SQLException {

        Map<Item, Double> valoresPorItem = new HashMap<>();
        RealizadoDAO realizado = new RealizadoDAO();
        ProjetadoDAO projetado = new ProjetadoDAO();

        int startMonth = (semestreAtual - 1) * 6 + 1;

        for (Item item : itens) {
            double somaItem = 0.0;

            for (int i = 0; i < 6; i++) {
                String parametro = parametros.get(i);
                int mes = startMonth + i;

                if (parametro.equalsIgnoreCase("realizado")) {
                    List<Realizado> realizados = realizado.getAllRealizadosJustificativaMes(conn, conndb2, mes, ano);
                    somaItem += realizados.stream()
                            .filter(r -> r.getItem().equals(item))
                            .mapToDouble(Realizado::getValor)
                            .sum();
                } else if (parametro.equalsIgnoreCase("projetado")) {
                    List<Projetado> projetados = projetado.getAllProjetadosJustificativaMes(conn, conndb2, mes, ano);
                    somaItem += projetados.stream()
                            .mapToDouble(Projetado::getValor)
                            .sum();
                }
            }

            valoresPorItem.put(item, somaItem);
        }

        return valoresPorItem;
    }

    //pega os valores do semestre só realizado ok
    public static List<Realizado> getValoresRealizadosSemTodasDependencias(Connection conn, Connection conndb2, int semestre, int ano) {
        RealizadoDAO realizado = new RealizadoDAO();
        // Retorna a lista de realizados por item
        return realizado.getSomaAllRealizadosSemestre(conn, conndb2, semestre, ano);
    }

    // faz a diferença entre os realizados (tem projetado tbm) ok
    public static List<Map<String, Object>> compararRealizadosEProjetadosPorItemSemestreTodasDependencias(Connection conn, Connection conndb2, int semestreAtual, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {

        // Determina o semestre e ano do período anterior
        int semestreAnterior;
        int anoDoSemestreAnterior;

        if (semestreAtual == 1) {
            semestreAnterior = 2;
            anoDoSemestreAnterior = anoAtual - 1;
        } else {
            semestreAnterior = 1;
            anoDoSemestreAnterior = anoAtual;
        }

        // Valores do semestre atual (realizado/projetado mesclado), por item
        Map<Item, Double> valoresSemestreAtual = getValoresSemMescladoTodasDependencias(conn, conndb2, semestreAtual, anoAtual, parametros, itens);

        // Valores do semestre anterior (realizados), por item
        List<Realizado> realizadosSemestreAnterior = getValoresRealizadosSemTodasDependencias(conn, conndb2, semestreAnterior, anoDoSemestreAnterior);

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
    public static List<Map<String, Object>> compararRealizadosPorItemSemestreTodasDependencias(Connection conn, Connection conndb2, int semestreReferencia, int anoReferencia) {
        // Determina o semestre e ano do período anterior
        int semestreAnterior;
        int anoDoSemestreAnterior;

        if (semestreReferencia == 1) {
            semestreAnterior = 2;
            anoDoSemestreAnterior = anoReferencia - 1;
        } else {
            semestreAnterior = 1;
            anoDoSemestreAnterior = anoReferencia;
        }

        // Realizados do semestre atual
        List<Realizado> realizadosAtual = getValoresRealizadosSemTodasDependencias(conn, conndb2, semestreReferencia, anoReferencia);

        // Realizados do semestre anterior
        List<Realizado> realizadosAnterior = getValoresRealizadosSemTodasDependencias(conn, conndb2, semestreAnterior, anoDoSemestreAnterior);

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

//--------------------------------------------------- parte  UPE ----------------------------------------------------------------------
    //pega os valores do semestre mesclado ok
    public static Map<String, Double> getValoresSemMescladoByEmpresa(Connection conn, Connection conndb2, int semestreAtual, int ano, String visao, List<String> parametros, List<String> itemUpe) throws SQLException {

        Map<String, Double> valoresPorItemNome = new HashMap<>();
        RealizadoUpeDAO realizadoDAO = new RealizadoUpeDAO();
        ProjetadoUpeDAO projetadoDAO = new ProjetadoUpeDAO();

        int startMonth = (semestreAtual - 1) * 6 + 1;

        for (String item : itemUpe) {
            double somaItem = 0.0;

            for (int i = 0; i < 6; i++) {
                int mes = startMonth + i;
                String parametro = parametros.get(i);

                if (parametro.equalsIgnoreCase("realizado")) {
                    List<RealizadoUpe> realizados = realizadoDAO.getRealizadosJustificativaMesByEmpresa(conn, conndb2, item, mes, ano);
                    somaItem += realizados.stream()
                            .filter(r -> r.getEmpresa() != null && r.getEmpresa().getItemUpe().equalsIgnoreCase(item))
                            .mapToDouble(RealizadoUpe::getValor)
                            .sum();
                } else if (parametro.equalsIgnoreCase("projetado")) {
                    List<ProjetadoUpe> projetados = projetadoDAO.getProjetadosJustificativaMesByEmpresa(conn, item, visao, mes, ano);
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
    public static List<RealizadoUpe> getValoresRealizadosSemByEmpresa(Connection conn, Connection conndb2, int semestre, int ano, List<String> itemUpe) {
        RealizadoUpeDAO realizadoDAO = new RealizadoUpeDAO();
        List<RealizadoUpe> resultado = new ArrayList<>();

        for (String item : itemUpe) {
            List<RealizadoUpe> realizados = realizadoDAO.getSomaRealizadosSemestreByEmpresa(conn, conndb2, item, semestre, ano);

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

    // faz a diferença entre os realizados (tem projetado tbm) ok
    public static List<Map<String, Object>> compararRealizadosEProjetadosPorItemSemestreByEmpresa(Connection conn, Connection conndb2, int semestreAtual, int anoAtual, String visao, List<String> parametros, List<String> itemUpe) throws SQLException {
        // Determina o semestre e ano do período anterior
        int semestreAnterior;
        int anoDoSemestreAnterior;

        if (semestreAtual == 1) {
            semestreAnterior = 2;
            anoDoSemestreAnterior = anoAtual - 1;
        } else {
            semestreAnterior = 1;
            anoDoSemestreAnterior = anoAtual;
        }

        // Valores do semestre atual (realizado/projetado mesclado), por nome do item
        Map<String, Double> valoresSemestreAtual = getValoresSemMescladoByEmpresa(conn, conndb2, semestreAtual, anoAtual, visao, parametros, itemUpe);

        // Valores do semestre anterior (realizados), por nome do item
        List<RealizadoUpe> realizadosSemestreAnterior = getValoresRealizadosSemByEmpresa(conn, conndb2, semestreAnterior, anoDoSemestreAnterior, itemUpe);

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

    // faz a diferença entre os realizados (só tem realiado) 
    public static List<Map<String, Object>> compararRealizadosPorItemSemestreByEmpresa(Connection conn, Connection conndb2, int semestreReferencia, int anoReferencia, List<String> itemUpe) {

        // Determina o semestre e ano do período anterior
        int semestreAnterior;
        int anoDoSemestreAnterior;

        if (semestreReferencia == 1) {
            semestreAnterior = 2;
            anoDoSemestreAnterior = anoReferencia - 1;
        } else {
            semestreAnterior = 1;
            anoDoSemestreAnterior = anoReferencia;
        }

        // Realizados do semestre atual
        List<RealizadoUpe> realizadosAtual = getValoresRealizadosSemByEmpresa(conn, conndb2, semestreReferencia, anoReferencia, itemUpe);

        // Realizados do semestre anterior
        List<RealizadoUpe> realizadosAnterior = getValoresRealizadosSemByEmpresa(conn, conndb2, semestreAnterior, anoDoSemestreAnterior, itemUpe);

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

//    -----------------------------------------------------------------------------------------------------------------------------
    public static void adicionarJustificativaSemAnterior(JustificativaSemAnterior justificativa) throws SQLException {
        JustificativaSemAnteriorDAO dao = new JustificativaSemAnteriorDAO();
        dao.addJustificativaSemAnterior(justificativa);
    }

    public static void adicionarJustificativaSemAnteriorUpe(JustificativaSemAnteriorUpe justificativa) {
        JustificativaSemAnteriorUpeDAO dao = new JustificativaSemAnteriorUpeDAO();
        dao.addJustificativaSemAnterior(justificativa);
    }

    public static void atualizarJustificativaSemAnterior(JustificativaSemAnterior justificativa) throws SQLException {
        JustificativaSemAnteriorDAO dao = new JustificativaSemAnteriorDAO();
        dao.updateJustificativaSemAnterior(justificativa);
    }

    public static void atualizarJustificativaSemAnteriorUpe(JustificativaSemAnteriorUpe justificativa) throws SQLException {
        JustificativaSemAnteriorUpeDAO dao = new JustificativaSemAnteriorUpeDAO();
        dao.updateJustificativaSemAnterior(justificativa);
    }

    public static List<JustificativaSemAnterior> obterJustificativasPorDependencia(List<Item> itens, int semestreReferencia, int anoReferencia) {
        JustificativaSemAnteriorDAO dao = new JustificativaSemAnteriorDAO();
        List<JustificativaSemAnterior> listaSemStatusEnvio = dao.getJustificativasRecentesPorPeriodoByDependencia(itens, semestreReferencia, anoReferencia);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static List<JustificativaSemAnterior> obterTodasJustificativas(int semestreReferencia, int anoReferencia) {
        JustificativaSemAnteriorDAO dao = new JustificativaSemAnteriorDAO();
        List<JustificativaSemAnterior> listaSemStatusEnvio = dao.getAllJustificativasRecentesPorPeriodo(semestreReferencia,anoReferencia);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static List<JustificativaSemAnteriorUpe> ObterJustificativasGerencial(List<String> itens, int semestreReferencia, int anoReferencia) {
        JustificativaSemAnteriorUpeDAO dao = new JustificativaSemAnteriorUpeDAO();
        List<JustificativaSemAnteriorUpe> listaSemStatusEnvio = dao.getJustificativasGerencialPorPeriodo(itens, semestreReferencia, anoReferencia);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

}
