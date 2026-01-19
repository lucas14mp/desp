/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import dao.JustificativaTriAnteriorDAO;
import dao.JustificativaTriAnteriorUpeDAO;
import models.JustificativaTriAnterior;
import models.JustificativaTriAnteriorUpe;
import dao.ProjetadoDAO;
import dao.RealizadoDAO;
import dao.EmpresaDAO;
import dao.ItemDAO;
import java.time.temporal.IsoFields;
import dao.ProjetadoUpeDAO;
import dao.RealizadoUpeDAO;
import models.Projetado;
import utilities.ComparacoesUtil;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import models.ProjetadoUpe;
import models.RealizadoUpe;
import models.Empresa;
import utilities.DataHoraUtils;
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
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import models.GrupoItem;
import models.Item;
import models.Realizado;
import utilities.SerializationUtil;
import java.sql.Connection;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;

public class JustificativaTriAnteriorService {
   
     public static void salvarJustificativas(List<JustificativaTriAnterior> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();
            int mesAtual = dataHoraPreenchimento.getMonthValue();
            int anoAtual = dataHoraPreenchimento.getYear();

            // Trimestre atual com base no mês atual
            int trimestreAtual = (mesAtual - 1) / 3 + 1;

            for (JustificativaTriAnterior justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                int trimestre = justificativa.getPeriodoReferencia();
                int anoReferencia = anoAtual;

                // Se estamos no 1º trimestre e o trimestre informado é maior, então é do ano anterior
                if (trimestreAtual == 1 && trimestre > trimestreAtual) {
                    anoReferencia -= 1;
                }

                int primeiroMesTrimestre = (trimestre - 1) * 3 + 1;
                String dataTrimestre = anoReferencia + "-" + String.format("%02d", primeiroMesTrimestre) + "-01";

                justificativa.setDataJustificativa(DataHoraUtils.formatStringToDate(dataTrimestre));
                adicionarJustificativaTriAnterior(justificativa);
            }

            conn.commit();
        } catch (SQLException | ParseException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaTriAnteriorService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
    
    public static void salvarJustificativasUpe(List<JustificativaTriAnteriorUpe> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();
            int mesAtual = dataHoraPreenchimento.getMonthValue();
            int anoAtual = dataHoraPreenchimento.getYear();

            // Trimestre atual com base no mês atual
            int trimestreAtual = (mesAtual - 1) / 3 + 1;

            for (JustificativaTriAnteriorUpe justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                int trimestre = justificativa.getPeriodoReferencia();
                int anoReferencia = anoAtual;

                // Se estamos no 1º trimestre e o trimestre informado é maior, então é do ano anterior
                if (trimestreAtual == 1 && trimestre > trimestreAtual) {
                    anoReferencia -= 1;
                }

                int primeiroMesTrimestre = (trimestre - 1) * 3 + 1;
                String dataTrimestre = anoReferencia + "-" + String.format("%02d", primeiroMesTrimestre) + "-01";

                justificativa.setDataJustificativa(DataHoraUtils.formatStringToDate(dataTrimestre));
                adicionarJustificativaTriAnteriorUpe(justificativa);
            }

            conn.commit();
        } catch (SQLException | ParseException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaTriAnteriorService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
    public static void atualizarJustificativas(List<JustificativaTriAnterior> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaTriAnterior justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                atualizarJustificativaTriAnterior(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaTriAnteriorService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarJustificativasUpe(List<JustificativaTriAnteriorUpe> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaTriAnteriorUpe justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                atualizarJustificativaTriAnteriorUpe(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaTriAnteriorService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static String obterJustificativaTriAnteriorPorDependencia(int dependencia) throws SQLException, JsonProcessingException {
        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int trimestreAtual = hoje.get(IsoFields.QUARTER_OF_YEAR);
        int anoAtual = hoje.getYear();
        int trimestreAnterior = trimestreAtual - 1;
        int anoTrimestreAnterior = anoAtual;
        if (trimestreAnterior == 0) {
            trimestreAnterior = 4;
            anoTrimestreAnterior -= 1;
        }

        boolean incluirAnterior = false;
        if (trimestreAnterior == 1 && mesAtual == 4) {
            incluirAnterior = true;
        } else if (trimestreAnterior == 2 && mesAtual == 7) {
            incluirAnterior = true;
        } else if (trimestreAnterior == 3 && mesAtual == 10) {
            incluirAnterior = true;
        } else if (trimestreAnterior == 4 && mesAtual == 1) {
            incluirAnterior = true;
        }

        Map<String, Object> resultadoFinal = new HashMap<>();
        // ---------- TRIMESTRE ATUAL ----------
        List<Map<String, Object>> gruposAtual = montarDadosJsonTriAtualPorDependencia(trimestreAtual, dependencia, anoAtual);
        resultadoFinal.put( trimestreAtual + "° Trimestre de "  +  anoAtual, gruposAtual);

        // ---------- TRIMESTRE ANTERIOR ----------
        if (incluirAnterior) {
            List<Map<String, Object>> gruposAnterior = montarDadosJsonTriAnteriorPorDependencia(trimestreAnterior, dependencia, anoTrimestreAnterior);
            resultadoFinal.put(trimestreAnterior + "° Trimestre de " + anoTrimestreAnterior, gruposAnterior);
        }

        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);
        System.out.println("jsonString no service: " +jsonString);
        return jsonString;

    }

    private static List<Map<String, Object>> montarDadosJsonTriAtualPorDependencia(int trimestreAtual, int dependencia, int anoAtual) throws SQLException {
        List<Item> listaItens = ItemService.obterItensPorDependencia(dependencia);
        List<GrupoItem> listaGruposItem = GrupoItemService.obterGrupoItensPorDependencia(dependencia);
        List<JustificativaTriAnterior> listaJustificativas = obterJustificativasPorDependencia(listaItens, trimestreAtual,anoAtual );
        List<String> parametros = ComparacoesUtil.getParametrosTri();

        if (listaItens == null || listaGruposItem == null) {
            throw new IllegalStateException("Itens ou grupos não encontrados para a dependência " + dependencia);
        }

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoTrimestralRealizado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoTrimestralRealizadoGlobal = compararRealizadosEProjetadosPorItemTrimestreAnteriorByDependencia(conn, conndb2, trimestreAtual, dependencia, anoAtual, parametros, listaItens);

            for (Map<String, Object> comparacaoRealizado : comparacaoTrimestralRealizadoGlobal) {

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
                    comparacaoTrimestralRealizado.put(idItem, comparacaoRealizado);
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
                    JustificativaTriAnterior justificativaEncontrada = listaJustificativas.stream()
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

                    itemMap.put("comparacaoRealizado", comparacaoTrimestralRealizado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", trimestreAtual);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    private static List<Map<String, Object>> montarDadosJsonTriAnteriorPorDependencia(int trimestreAnterior, int dependencia, int ano) throws SQLException {
        List<Item> listaItens = ItemService.obterItensPorDependencia(dependencia);
        List<GrupoItem> listaGruposItem = GrupoItemService.obterGrupoItensPorDependencia(dependencia);
        List<JustificativaTriAnterior> listaJustificativas = obterJustificativasPorDependencia(listaItens, trimestreAnterior, ano);

        if (listaItens == null || listaGruposItem == null) {
            throw new IllegalStateException("Itens ou grupos não encontrados para a dependência " + dependencia);
        }

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        // Executa comparações uma única vez para todos os itens
        Map<Integer, Map<String, Object>> comparacaoTrimestralRealizado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoTrimestralRealizadoGlobal = compararRealizadosPorItemTrimestreAnteriorByDependencia(conn, conndb2, trimestreAnterior, dependencia, ano);

            for (Map<String, Object> comparacaoRealizado : comparacaoTrimestralRealizadoGlobal) {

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
                    comparacaoTrimestralRealizado.put(idItem, comparacaoRealizado);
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
                    JustificativaTriAnterior justificativaEncontrada = listaJustificativas.stream()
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

                    itemMap.put("comparacaoRealizado", comparacaoTrimestralRealizado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", trimestreAnterior);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    public static String obterJustificativaTriAnteriorTodasDependencias() throws SQLException, JsonProcessingException {
        // Cálculo de trimestre atual e anterior
        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int trimestreAtual = hoje.get(IsoFields.QUARTER_OF_YEAR);
        int anoAtual = hoje.getYear();

        int trimestreAnterior = trimestreAtual - 1;
        int anoTrimestreAnterior = anoAtual;
        if (trimestreAnterior == 0) {
            trimestreAnterior = 4;
            anoTrimestreAnterior -= 1;
        }

        boolean incluirAnterior = false;
        if (trimestreAnterior == 1 && mesAtual == 4) {
            incluirAnterior = true;
        } else if (trimestreAnterior == 2 && mesAtual == 7) {
            incluirAnterior = true;
        } else if (trimestreAnterior == 3 && mesAtual == 10) {
            incluirAnterior = true;
        } else if (trimestreAnterior == 4 && mesAtual == 1) {
            incluirAnterior = true;
        }
        
        List<Item> todosItens = ItemService.obterTodosItens();
        List<GrupoItem> todosGruposItem = GrupoItemService.obterTodosGrupos();
        List<JustificativaTriAnterior> listaJustificativasAtual = obterTodasJustificativas(trimestreAtual,anoAtual);
        List<JustificativaTriAnterior> listaJustificativasAnterior = obterTodasJustificativas(trimestreAnterior,anoTrimestreAnterior);

        if (todosItens == null || todosGruposItem == null || listaJustificativasAtual == null || listaJustificativasAnterior == null) {
            throw new IllegalStateException("Dados não encontrados para alguma dependência");
        }

        // Agrupamentos
        Map<Integer, List<JustificativaTriAnterior>> justificativasPorDependenciaAtual = listaJustificativasAtual.stream()
                .collect(Collectors.groupingBy(j -> j.getItem().getDependencia().getPrefixo()));
        Map<Integer, List<JustificativaTriAnterior>> justificativasPorDependenciaAnterior = listaJustificativasAnterior.stream()
                .collect(Collectors.groupingBy(j -> j.getItem().getDependencia().getPrefixo()));
        Map<Integer, List<Item>> itensPorDependencia = todosItens.stream()
                .collect(Collectors.groupingBy(i -> i.getDependencia().getPrefixo()));
        Map<Integer, List<GrupoItem>> gruposPorDependencia = todosGruposItem.stream()
                .collect(Collectors.groupingBy(g -> g.getDependencia().getPrefixo()));

        Map<String, Object> resultadoFinal = new HashMap<>();

        // ---------- TRIMESTRE ATUAL ----------
        List<Map<String, Object>> gruposAtual = new ArrayList<>();

        for (Map.Entry<Integer, List<Item>> entry : itensPorDependencia.entrySet()) {
            int dep = entry.getKey();
            List<Item> listaItens = entry.getValue();
            List<GrupoItem> listaGruposItem = gruposPorDependencia.getOrDefault(dep, new ArrayList<>());

            gruposAtual.addAll(montarDadosJsonTriAtualTodasDependencias(trimestreAtual, listaGruposItem, listaItens, justificativasPorDependenciaAtual, dep, anoAtual));
        }

        resultadoFinal.put(trimestreAtual + "° Trimestre de " + anoAtual, gruposAtual);

        // ---------- TRIMESTRE ANTERIOR ----------
        if (incluirAnterior) {
            List<Map<String, Object>> gruposAnterior = new ArrayList<>();

            for (Map.Entry<Integer, List<Item>> entry : itensPorDependencia.entrySet()) {
                int dep = entry.getKey();
                List<Item> listaItens = entry.getValue();
                List<GrupoItem> listaGruposItem = gruposPorDependencia.getOrDefault(dep, new ArrayList<>());
                gruposAnterior.addAll(montarDadosJsonTriAnteriorTodasDependencias(trimestreAnterior, listaGruposItem, listaItens, justificativasPorDependenciaAnterior, dep, anoTrimestreAnterior));
            }

            resultadoFinal.put(trimestreAnterior + "° Trimestre de " + anoTrimestreAnterior, gruposAnterior);
        }

        // Serialização
        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);
        System.out.println("jsonString no service: " +jsonString);
        return jsonString;
    }

    private static List<Map<String, Object>> montarDadosJsonTriAtualTodasDependencias(int trimestreAtual, List<GrupoItem> listaGruposItem, List<Item> listaItens, Map<Integer, List<JustificativaTriAnterior>> justificativasPorDependencia, int dependencia, int anoAtual) throws SQLException {
        List<String> parametros = ComparacoesUtil.getParametrosTri();

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoTrimestralRealizado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();
        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoTrimestralRealizadoGlobal = compararRealizadosEProjetadosPorItemTrimestreAnteriorTodasDependencias(conn, conndb2, trimestreAtual, anoAtual, parametros, listaItens);

            for (Map<String, Object> comparacaoRealizado : comparacaoTrimestralRealizadoGlobal) {

                Item item = (Item) comparacaoRealizado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do mét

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
                    comparacaoTrimestralRealizado.put(idItem, comparacaoRealizado);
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

                    JustificativaTriAnterior justificativaEncontrada = justificativasPorDependencia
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

                    itemMap.put("comparacaoRealizado", comparacaoTrimestralRealizado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", trimestreAtual);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    private static List<Map<String, Object>> montarDadosJsonTriAnteriorTodasDependencias(int trimestreAnterior, List<GrupoItem> listaGruposItem, List<Item> listaItens, Map<Integer, List<JustificativaTriAnterior>> justificativasPorDependencia, int dependencia, int ano) throws SQLException {
        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoTrimestralRealizado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();
        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoTrimestralRealizadoGlobal = compararRealizadosPorItemTrimestreAnteriorTodasDependencias(conn, conndb2, trimestreAnterior, ano);

            for (Map<String, Object> comparacaoRealizado : comparacaoTrimestralRealizadoGlobal) {

                Item item = (Item) comparacaoRealizado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do mét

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
                    comparacaoTrimestralRealizado.put(idItem, comparacaoRealizado);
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

                    JustificativaTriAnterior justificativaEncontrada = justificativasPorDependencia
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

                    itemMap.put("comparacaoRealizado", comparacaoTrimestralRealizado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", trimestreAnterior);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    public static String obterJustificativaTriAnteriorGerencial() throws SQLException, JsonProcessingException {
        int codVisao = 1;
        String visao = "gerencial";

        // Dependência fixa
        int dependencia = 9510;

        Map<String, Object> resultadoFinal = new HashMap<>();

        // Cálculo de trimestre atual e anterior
        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int trimestreAtual = hoje.get(IsoFields.QUARTER_OF_YEAR);
        int anoAtual = hoje.getYear();
        
        int trimestreAnterior = trimestreAtual - 1;
        int anoTrimestreAnterior = anoAtual;
        if (trimestreAnterior == 0) {
            trimestreAnterior = 4;
            anoTrimestreAnterior -= 1;
        }

        boolean incluirAnterior = false;
        if (trimestreAnterior == 1 && mesAtual == 4) {
            incluirAnterior = true;
        } else if (trimestreAnterior == 2 && mesAtual == 7) {
            incluirAnterior = true;
        } else if (trimestreAnterior == 3 && mesAtual == 10) {
            incluirAnterior = true;
        } else if (trimestreAnterior == 4 && mesAtual == 1) {
            incluirAnterior = true;
        }

        // ---------- TRIMESTRE ATUAL ----------
        Map<String, Object> gruposAtual = montarDadosJsonTriAtualGerencial(trimestreAtual,
                codVisao, visao, dependencia, anoAtual
        );

        resultadoFinal.put(trimestreAtual + "° Trimestre de " + anoAtual, gruposAtual);

        // ---------- TRIMESTRE ANTERIOR ----------
        if (incluirAnterior) {
            Map<String, Object> gruposAnterior = montarDadosJsonTriAnteriorGerencial(trimestreAnterior, codVisao, visao,
                    dependencia, anoTrimestreAnterior
            );

            resultadoFinal.put(trimestreAnterior + "° Trimestre de " + anoTrimestreAnterior, gruposAnterior);
        }

        // Serialização
        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);
        System.out.println("jsonString no service: " +jsonString);

        return jsonString;
    }

    private static Map<String, Object> montarDadosJsonTriAtualGerencial(int trimestreAtual, int codVisao, String visao, int dependencia, int anoAtual) throws SQLException {

        List<Map<String, Object>> empresas = new ArrayList<>();
        List<String> todosItens = new ArrayList<>();
        List<String> parametros = ComparacoesUtil.getParametrosTri();
        Set<String> itensUpeAdicionados = new HashSet<>();

        // Obter dados
        double mi = 500000.0;

        List<Empresa> listaEmpresas = EmpresaService.obterEmpresasPeloCodVisao(codVisao);

        Map<String, Empresa> empresasFiltradasPorItemUpe = new LinkedHashMap<>();
        Map<String, Object> comparacoesRealizadoPorEmpresa = new LinkedHashMap<>();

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

        List<JustificativaTriAnteriorUpe> listaJustificativas = ObterJustificativasGerencial(todosItens, trimestreAtual, anoAtual);

        // Etapa 1: Filtrar empresas com base nas comparações
        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            EmpresaDAO empresaDAO = new EmpresaDAO();

            List<Map<String, Object>> comparacaoRealizadoGlobal = compararRealizadosEProjetadosPorItemTrimestreAnteriorByEmpresa(conn, conndb2, trimestreAtual, anoAtual, visao, parametros, todosItens);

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
                    comparacoesRealizadoPorEmpresa.put(comparacaoRealizado.get("itemUpe").toString(), comparacaoRealizado);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }

        for (Empresa empresa : listaEmpresas) {
            Map<String, Object> empresaMap = new HashMap<>();
            empresaMap.put("prefixo", empresa.getPrefixo());
            empresaMap.put("tipo", empresa.getTipo());
            empresaMap.put("itemUpe", empresa.getItemUpe());
            empresaMap.put("nomeEmpresa", empresa.getNomeEmpresa());
            // Obter item da empresa e adicionar à lista de todos os itens
            String itemEmpresa = empresa.getItemUpe(); // Supondo que getItemUpe() retorna um único item
            todosItens.add(itemEmpresa);

            Map<String, Object> justificativaMap = new HashMap<>();

            JustificativaTriAnteriorUpe justificativaEncontrada = listaJustificativas.stream()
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

            empresaMap.put("comparacaoRealizado", comparacoesRealizadoPorEmpresa.get(empresa.getItemUpe()));
            empresaMap.put("periodoReferencia", trimestreAtual);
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
        List<JustificativaTriAnterior> listaJustificativasItens = obterJustificativasPorDependencia(listaItens, trimestreAtual,anoAtual);

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacoesRealizadoPorItem = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            List<Map<String, Object>> comparacaoTrimestralRealizadoGlobal = compararRealizadosEProjetadosPorItemTrimestreAnteriorByDependencia(conn, conndb2, trimestreAtual, dependencia, anoAtual, parametros, listaItens);
            
            ItemDAO itemDAO = new ItemDAO();

            for (Map<String, Object> comparacaoRealizado : comparacaoTrimestralRealizadoGlobal) {

                Item item = (Item) comparacaoRealizado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do mét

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
                    comparacoesRealizadoPorItem.put(idItem, comparacaoRealizado);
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
                    JustificativaTriAnterior justificativaEncontrada = listaJustificativasItens.stream()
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

                    itemMap.put("comparacaoRealizado", comparacoesRealizadoPorItem.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", trimestreAtual);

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

    private static Map<String, Object> montarDadosJsonTriAnteriorGerencial(int trimestreAnterior, int codVisao, String visao, int dependencia, int ano) throws SQLException {

        List<Map<String, Object>> empresas = new ArrayList<>();
        List<String> todosItens = new ArrayList<>();
        // Obter dados

        double mi = 500000.0;

        List<Empresa> listaEmpresas = EmpresaService.obterEmpresasPeloCodVisao(codVisao);

        Map<String, Empresa> empresasFiltradasPorItemUpe = new LinkedHashMap<>();
        Map<String, Object> comparacoesRealizadoPorEmpresa = new LinkedHashMap<>();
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

        List<JustificativaTriAnteriorUpe> listaJustificativas = ObterJustificativasGerencial(todosItens,trimestreAnterior, ano);

        // Etapa 1: Filtrar empresas com base nas comparações
        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            EmpresaDAO empresaDAO = new EmpresaDAO();

            List<Map<String, Object>> comparacaoRealizadoGlobal = compararRealizadosPorItemTrimestreAnteriorByEmpresa(conn, conndb2, trimestreAnterior, ano, todosItens);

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
                    comparacoesRealizadoPorEmpresa.put(comparacaoRealizado.get("itemUpe").toString(), comparacaoRealizado);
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

            JustificativaTriAnteriorUpe justificativaEncontrada = listaJustificativas.stream()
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

            empresaMap.put("comparacaoRealizado", comparacoesRealizadoPorEmpresa.get(empresa.getItemUpe()));
            empresaMap.put("periodoReferencia", trimestreAnterior);

            empresas.add(empresaMap);
        }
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
        List<JustificativaTriAnterior> justificativasGrupos = obterJustificativasPorDependencia(listaItens, trimestreAnterior, ano);
        // Grupos e Itens (baseados na dependência 9510)

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacoesRealizadoPorItem = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            List<Map<String, Object>> comparacaoTrimestralRealizadoGlobal = compararRealizadosPorItemTrimestreAnteriorByDependencia(conn, conndb2, trimestreAnterior, dependencia, ano);

            ItemDAO itemDAO = new ItemDAO();

            for (Map<String, Object> comparacaoRealizado : comparacaoTrimestralRealizadoGlobal) {

                Item item = (Item) comparacaoRealizado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do mét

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
                    comparacoesRealizadoPorItem.put(idItem, comparacaoRealizado);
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
                    JustificativaTriAnterior justificativaEncontrada = justificativasGrupos.stream()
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

                    itemMap.put("comparacaoRealizado", comparacoesRealizadoPorItem.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", trimestreAnterior);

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
    //pega os valores do trimestre mesclado
    public static Map<Item, Double> getValoresTrisMescladoByDependencia(Connection conn, Connection conndb2, int trimestreAtual, int dependencia, int ano, List<String> parametros, List<Item> itens) throws SQLException {

        Map<Item, Double> valoresPorItem = new HashMap<>();
        RealizadoDAO realizado = new RealizadoDAO();
        ProjetadoDAO projetado = new ProjetadoDAO();

        int startMonth = (trimestreAtual - 1) * 3 + 1;

        for (Item item : itens) {
            double somaItem = 0.0;

            for (int i = 0; i < 3; i++) {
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

    //pega os valores do trimestre só realizado
    public static List<Realizado> getValoresRealizadosSemByDependencia(Connection conn, Connection conndb2, int trimestre, int dependencia, int ano) {
        RealizadoDAO realizado = new RealizadoDAO();
        // Retorna a lista de realizados por item
        return realizado.getSomaRealizadosTrimestreByDependencia(conn, conndb2, dependencia, trimestre, ano);
    }

    // faz a diferença entre os realizados (tem projetado tbm) 
    public static List<Map<String, Object>> compararRealizadosEProjetadosPorItemTrimestreAnteriorByDependencia(Connection conn, Connection conndb2, int trimestreAtual, int dependencia, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {

        // Determina o trimestre e ano do período anterior
        int trimestreAnterior;
        int anoDoTrimestreAnterior;

        if (trimestreAtual == 1) {
            trimestreAnterior = 4;
            anoDoTrimestreAnterior = anoAtual - 1;
        } else {
            trimestreAnterior = trimestreAtual - 1;
            anoDoTrimestreAnterior = anoAtual;
        }

        // Valores do trimestre atual (realizado/projetado mesclado), por item
        Map<Item, Double> valoresTrimestreAtual = getValoresTrisMescladoByDependencia(
                conn, conndb2, trimestreAtual, dependencia, anoAtual, parametros, itens);

        // Valores do trimestre anterior (realizados), por item
        List<Realizado> realizadosTrimestreAnterior = getValoresRealizadosSemByDependencia(
                conn, conndb2, trimestreAnterior, dependencia, anoDoTrimestreAnterior);

        // Mapeia os valores anteriores por ID do item
        Map<Integer, Double> mapaAnterior = new HashMap<>();
        for (Realizado r : realizadosTrimestreAnterior) {
            int idItem = r.getItem().getIdItem();
            mapaAnterior.put(idItem, r.getValor());
        }

        // Lista de resultados por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();
        //É AQUI
        for (Map.Entry<Item, Double> entry : valoresTrimestreAtual.entrySet()) {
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

    // faz a diferença entre os realizados (só tem realiado) 
    public static List<Map<String, Object>> compararRealizadosPorItemTrimestreAnteriorByDependencia(Connection conn, Connection conndb2, int trimestreReferencia, int dependencia, int anoReferencia) {

        // Determina o trimestre e ano do período anterior
        int trimestreAnterior;
        int anoDoTrimestreAnterior;

        if (trimestreReferencia == 1) {
            trimestreAnterior = 4;
            anoDoTrimestreAnterior = anoReferencia - 1;
        } else {
            trimestreAnterior = trimestreReferencia - 1;
            anoDoTrimestreAnterior = anoReferencia;
        }

        // Realizados do trimestre de referência
        List<Realizado> realizadosAtual = getValoresRealizadosSemByDependencia(
                conn, conndb2, trimestreReferencia, dependencia, anoReferencia);

        // Realizados do trimestre anterior
        List<Realizado> realizadosAnterior = getValoresRealizadosSemByDependencia(
                conn, conndb2, trimestreAnterior, dependencia, anoDoTrimestreAnterior);

        // Mapeia os valores por item (ID) para o trimestre anterior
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
    //pega os valores do trimestre mesclado
    public static Map<Item, Double> getValoresTrisMescladoTodasDependencias(Connection conn, Connection conndb2, int trimestreAtual, int ano, List<String> parametros, List<Item> itens) throws SQLException {

        Map<Item, Double> valoresPorItem = new HashMap<>();
        RealizadoDAO realizado = new RealizadoDAO();
        ProjetadoDAO projetado = new ProjetadoDAO();

        int startMonth = (trimestreAtual - 1) * 3 + 1;

        for (Item item : itens) {
            double somaItem = 0.0;

            for (int i = 0; i < 3; i++) {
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
                            .filter(p -> p.getItem().equals(item))
                            .mapToDouble(Projetado::getValor)
                            .sum();
                }
            }

            valoresPorItem.put(item, somaItem);
        }

        return valoresPorItem;
    }

    //pega os valores do trimestre só realizado
    public static List<Realizado> getValoresTriRealizadosTodasDependencias(Connection conn, Connection conndb2, int trimestre, int ano) {
        RealizadoDAO realizado = new RealizadoDAO();
        // Retorna a lista de realizados por item
        return realizado.getSomaAllRealizadosTrimestre(conn, conndb2, trimestre, ano);
    }

    // faz a diferença entre os realizados (tem projetado tbm) 
    public static List<Map<String, Object>> compararRealizadosEProjetadosPorItemTrimestreAnteriorTodasDependencias(Connection conn, Connection conndb2, int trimestreAtual, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {

        // Determina o trimestre e ano do período anterior
        int trimestreAnterior;
        int anoDoTrimestreAnterior;

        if (trimestreAtual == 1) {
            trimestreAnterior = 4;
            anoDoTrimestreAnterior = anoAtual - 1;
        } else {
            trimestreAnterior = trimestreAtual - 1;
            anoDoTrimestreAnterior = anoAtual;
        }

        // Valores do trimestre atual (realizado/projetado mesclado), por item
        Map<Item, Double> valoresTrimestreAtual = getValoresTrisMescladoTodasDependencias(
                conn, conndb2, trimestreAtual, anoAtual, parametros, itens);

        // Valores do trimestre anterior (realizados), por item
        List<Realizado> realizadosTrimestreAnterior = getValoresTriRealizadosTodasDependencias(
                conn, conndb2, trimestreAnterior, anoDoTrimestreAnterior);

        // Mapeia os valores anteriores por ID do item
        Map<Integer, Double> mapaAnterior = new HashMap<>();
        for (Realizado r : realizadosTrimestreAnterior) {
            int idItem = r.getItem().getIdItem();
            mapaAnterior.put(idItem, r.getValor());
        }

        // Lista de resultados por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<Item, Double> entry : valoresTrimestreAtual.entrySet()) {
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

    // faz a diferença entre os realizados (só tem realizado) 
    public static List<Map<String, Object>> compararRealizadosPorItemTrimestreAnteriorTodasDependencias(Connection conn, Connection conndb2, int trimestreReferencia, int anoReferencia) {

        // Determina o trimestre e ano do período anterior
        int trimestreAnterior;
        int anoDoTrimestreAnterior;

        if (trimestreReferencia == 1) {
            trimestreAnterior = 4;
            anoDoTrimestreAnterior = anoReferencia - 1;
        } else {
            trimestreAnterior = trimestreReferencia - 1;
            anoDoTrimestreAnterior = anoReferencia;
        }

        // Realizados do trimestre de referência
        List<Realizado> realizadosAtual = getValoresTriRealizadosTodasDependencias(
                conn, conndb2, trimestreReferencia, anoReferencia);

        // Realizados do trimestre anterior
        List<Realizado> realizadosAnterior = getValoresTriRealizadosTodasDependencias(
                conn, conndb2, trimestreAnterior, anoDoTrimestreAnterior);

        // Mapeia os valores por item (ID) para o trimestre anterior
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
    //pega os valores do trimestre mesclado
    public static Map<String, Double> getValoresTrisMescladoByEmpresa(Connection conn, Connection conndb2, int trimestreAtual, int ano, String visao, List<String> parametros, List<String> itensUpe) throws SQLException {

        Map<String, Double> valoresPorItemNome = new HashMap<>();
        RealizadoUpeDAO realizadoDAO = new RealizadoUpeDAO();
        ProjetadoUpeDAO projetadoDAO = new ProjetadoUpeDAO();

        int startMonth = (trimestreAtual - 1) * 3 + 1;

        for (String item : itensUpe) {
            double somaItem = 0.0;

            for (int i = 0; i < 3; i++) {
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

    //pega os valores do trimestre só realizado
    public static List<RealizadoUpe> getValoresTriRealizadosByEmpresa(Connection conn, Connection conndb2, int trimestre, int ano, List<String> itensUpe) {

        RealizadoUpeDAO realizadoDAO = new RealizadoUpeDAO();
        List<RealizadoUpe> resultado = new ArrayList<>();

        for (String item : itensUpe) {
            List<RealizadoUpe> realizados = realizadoDAO.getSomaRealizadosTrimestreByEmpresa(conn, conndb2, item, trimestre, ano);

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

    // faz a diferença entre os realizados (tem projetado tbm) 
    public static List<Map<String, Object>> compararRealizadosEProjetadosPorItemTrimestreAnteriorByEmpresa(Connection conn, Connection conndb2, int trimestreAtual, int anoAtual, String visao, List<String> parametros, List<String> itensUpe) throws SQLException {

        // Determina o trimestre e ano do período anterior
        int trimestreAnterior;
        int anoDoTrimestreAnterior;

        if (trimestreAtual == 1) {
            trimestreAnterior = 4;
            anoDoTrimestreAnterior = anoAtual - 1;
        } else {
            trimestreAnterior = trimestreAtual - 1;
            anoDoTrimestreAnterior = anoAtual;
        }

        // Valores do trimestre atual (realizado/projetado mesclado), por item
        Map<String, Double> valoresTrimestreAtual = getValoresTrisMescladoByEmpresa(
                conn, conndb2, trimestreAtual, anoAtual, visao, parametros, itensUpe);

        // Valores do trimestre anterior (realizados), por item
        List<RealizadoUpe> realizadosTrimestreAnterior = getValoresTriRealizadosByEmpresa(
                conn, conndb2, trimestreAnterior, anoDoTrimestreAnterior, itensUpe);

        // Mapeia os valores anteriores por nome do item
        Map<String, Double> mapaAnterior = new HashMap<>();
        for (RealizadoUpe r : realizadosTrimestreAnterior) {
            String nomeItem = r.getEmpresa().getItemUpe();
            mapaAnterior.put(nomeItem, r.getValor());
        }

        // Lista de resultados por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<String, Double> entry : valoresTrimestreAtual.entrySet()) {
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
    public static List<Map<String, Object>> compararRealizadosPorItemTrimestreAnteriorByEmpresa(
            Connection conn, Connection conndb2, int trimestreReferencia, int anoReferencia, List<String> itensUpe) {

        // Determina o trimestre e ano do período anterior
        int trimestreAnterior;
        int anoDoTrimestreAnterior;

        if (trimestreReferencia == 1) {
            trimestreAnterior = 4;
            anoDoTrimestreAnterior = anoReferencia - 1;
        } else {
            trimestreAnterior = trimestreReferencia - 1;
            anoDoTrimestreAnterior = anoReferencia;
        }

        // Realizados do trimestre de referência
        List<RealizadoUpe> realizadosAtual = getValoresTriRealizadosByEmpresa(
                conn, conndb2, trimestreReferencia, anoReferencia, itensUpe);

        // Realizados do trimestre anterior
        List<RealizadoUpe> realizadosAnterior = getValoresTriRealizadosByEmpresa(
                conn, conndb2, trimestreAnterior, anoDoTrimestreAnterior, itensUpe);

        // Mapeia os valores anteriores por itemUpe
        Map<String, Double> mapaAnterior = new HashMap<>();
        for (RealizadoUpe r : realizadosAnterior) {
            String itemUpe = r.getEmpresa().getItemUpe();
            mapaAnterior.put(itemUpe, r.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (RealizadoUpe rAtual : realizadosAtual) {
            String itemUpe = rAtual.getEmpresa().getItemUpe();
            double valorAtual = rAtual.getValor();
            double valorAnterior = mapaAnterior.getOrDefault(itemUpe, 0.0);
            double diferenca = valorAtual - valorAnterior;
            double percentual = valorAnterior != 0 ? (diferenca / valorAnterior) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("itemUpe", itemUpe);
            resultadoItem.put("valorAnterior", valorAnterior);
            resultadoItem.put("valorAtual", valorAtual);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

    public static void adicionarJustificativaTriAnterior(JustificativaTriAnterior justificativa) throws SQLException {
        JustificativaTriAnteriorDAO dao = new JustificativaTriAnteriorDAO();
        dao.addJustificativaTriAnterior(justificativa);
    }

    public static void adicionarJustificativaTriAnteriorUpe(JustificativaTriAnteriorUpe justificativa) {
        JustificativaTriAnteriorUpeDAO dao = new JustificativaTriAnteriorUpeDAO();
        dao.addJustificativaTriAnterior(justificativa);
    }

    public static void atualizarJustificativaTriAnterior(JustificativaTriAnterior justificativa) throws SQLException {
        JustificativaTriAnteriorDAO dao = new JustificativaTriAnteriorDAO();
        dao.updateJustificativaTriAnterior(justificativa);
    }

    public static void atualizarJustificativaTriAnteriorUpe(JustificativaTriAnteriorUpe justificativa) throws SQLException {
        JustificativaTriAnteriorUpeDAO dao = new JustificativaTriAnteriorUpeDAO();
        dao.updateJustificativaTriAnterior(justificativa);
    }

    public static List<JustificativaTriAnterior> obterJustificativasPorDependencia(List<Item> itens, int trimestreReferencia, int anoReferencia) {
        JustificativaTriAnteriorDAO dao = new JustificativaTriAnteriorDAO();
        List<JustificativaTriAnterior> listaSemStatusEnvio = dao.getJustificativasRecentesPorPeriodoByDependencia(itens, trimestreReferencia, anoReferencia);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static List<JustificativaTriAnterior> obterTodasJustificativas(int trimestreReferencia, int anoReferencia) {
        JustificativaTriAnteriorDAO dao = new JustificativaTriAnteriorDAO();
        List<JustificativaTriAnterior> listaSemStatusEnvio = dao.getAllJustificativasRecentesPorPeriodo(trimestreReferencia, anoReferencia);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static List<JustificativaTriAnteriorUpe> ObterJustificativasGerencial(List<String> itens, int trimestreReferencia, int anoReferencia) {
        JustificativaTriAnteriorUpeDAO dao = new JustificativaTriAnteriorUpeDAO();
        List<JustificativaTriAnteriorUpe> listaSemStatusEnvio = dao.getJustificativasGerencialPorPeriodo(itens, trimestreReferencia, anoReferencia);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }
}
