/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import dao.ProjetadoDAO;
import dao.RealizadoDAO;
import java.time.temporal.IsoFields;
import dao.JustificativaTriAnoDAO;
import dao.JustificativaTriAnoUpeDAO;
import dao.OrcadoDAO;
import dao.OrcadoUpeDAO;
import dao.ProjetadoUpeDAO;
import dao.RealizadoUpeDAO;
import dao.ItemDAO;
import dao.EmpresaDAO;
import models.Projetado;
import utilities.ComparacoesUtil;
import models.JustificativaTriAno;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import models.JustificativaTriAnoUpe;
import models.OrcadoUpe;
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
import utilities.NumeroUtils;
import models.GrupoItem;
import models.Item;
import models.Orcado;
import models.Realizado;
import utilities.SerializationUtil;
import java.sql.Connection;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;

public class JustificativaTriAnoService {

    public static void salvarJustificativas(List<JustificativaTriAno> justificativas)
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

            for (JustificativaTriAno justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                int trimestre = justificativa.getPeriodoReferencia();
                int anoReferencia = anoAtual;

                // Se estamos no 1º trimestre e o trimestre informado é maior, então é do ano anterior
                if (trimestreAtual == 1 && trimestre > trimestreAtual) {
                    anoReferencia -= 1;
                }
                System.out.println("trimestre->" + trimestre);

                int primeiroMesTrimestre = (trimestre - 1) * 3 + 1;
                String dataTrimestre = anoReferencia + "-" + String.format("%02d", primeiroMesTrimestre) + "-01";

                justificativa.setDataJustificativa(DataHoraUtils.formatStringToDate(dataTrimestre));
                adicionarJustificativaTriAno(justificativa);
            }

            conn.commit();
        } catch (SQLException | ParseException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaTriAnoService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void salvarJustificativasUpe(List<JustificativaTriAnoUpe> justificativas)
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

            for (JustificativaTriAnoUpe justificativa : justificativas) {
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
                adicionarJustificativaTriAnoUpe(justificativa);
            }

            conn.commit();
        } catch (SQLException | ParseException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaTriAnoService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarJustificativas(List<JustificativaTriAno> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaTriAno justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                atualizarJustificativaTriAno(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaTriAnoService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarJustificativasUpe(List<JustificativaTriAnoUpe> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaTriAnoUpe justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                atualizarJustificativaTriAnoUpe(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaTriAnoService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static String obterJustificativaTriAnoPorDependencia(int dependencia) throws SQLException, JsonProcessingException {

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
        resultadoFinal.put(trimestreAtual + "° Trimestre de " + anoAtual, gruposAtual);

        // ---------- TRIMESTRE ANTERIOR ----------
        if (incluirAnterior) {
            List<Map<String, Object>> gruposAnterior = montarDadosJsonTriAnteriorPorDependencia(trimestreAnterior, dependencia, anoTrimestreAnterior);
            resultadoFinal.put(trimestreAnterior + "° Trimestre de " + anoTrimestreAnterior, gruposAnterior);
        }

        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);
        System.out.println("jsonString no service: " + jsonString);
        return jsonString;

    }
//    montando json

    private static List<Map<String, Object>> montarDadosJsonTriAtualPorDependencia(int trimestreAtual, int dependencia, int anoAtual) throws SQLException {
        List<Item> listaItens = ItemService.obterItensPorDependencia(dependencia);
        List<GrupoItem> listaGruposItem = GrupoItemService.obterGrupoItensPorDependencia(dependencia);
        List<JustificativaTriAno> listaJustificativas = obterJustificativasPorDependencia(listaItens, trimestreAtual, anoAtual);
        List<String> parametros = ComparacoesUtil.getParametrosTri();

        if (listaItens == null || listaGruposItem == null) {
            throw new IllegalStateException("Itens ou grupos não encontrados para a dependência " + dependencia);
        }

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoTrimestralRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoTrimestralOrcado = new HashMap<>();

        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoTrimestralRealizadoGlobal = compararRealizadosEProjetadosPorItemTrimestreByDependencia(conn, conndb2, trimestreAtual, dependencia, anoAtual, parametros, listaItens);
//                PARTE 2 ()
            List<Map<String, Object>> comparacaoTrimestralOrcadoGlobal = compararProjetadosEOrcadosPorItemTrimestreByDependencia(conn, conndb2, trimestreAtual, dependencia, anoAtual, parametros, listaItens);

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

            for (Map<String, Object> comparacaoOrcado : comparacaoTrimestralOrcadoGlobal) {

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
                    comparacaoTrimestralOrcado.put(idItem, comparacaoOrcado);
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
                    JustificativaTriAno justificativaEncontrada = listaJustificativas.stream()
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

                    itemMap.put("comparacaoRealizado", comparacaoTrimestralRealizado.get(item.getIdItem()));
                    itemMap.put("comparacaoOrcado", comparacaoTrimestralOrcado.get(item.getIdItem()));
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
//        logica para mandar o tri anterior e  ano dele 
        List<Item> listaItens = ItemService.obterItensPorDependencia(dependencia);
        List<GrupoItem> listaGruposItem = GrupoItemService.obterGrupoItensPorDependencia(dependencia);
        List<JustificativaTriAno> listaJustificativas = obterJustificativasPorDependencia(listaItens, trimestreAnterior, ano);

        if (listaItens == null || listaGruposItem == null) {
            throw new IllegalStateException("Itens ou grupos não encontrados para a dependência " + dependencia);
        }

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        // Executa comparações uma única vez para todos os itens
        Map<Integer, Map<String, Object>> comparacaoTrimestralRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoTrimestralOrcado = new HashMap<>();

        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoTrimestralRealizadoGlobal = compararRealizadosPorItemTrimestreByDependencia(conn, conndb2, trimestreAnterior, dependencia, ano);
//                PARTE 2 ()
            List<Map<String, Object>> comparacaoTrimestralOrcadoGlobal = compararRealizadosEOrcadosPorItemTrimestreByDependencia(conn, conndb2, trimestreAnterior, dependencia, ano);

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

            for (Map<String, Object> comparacaoOrcado : comparacaoTrimestralOrcadoGlobal) {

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
                    comparacaoTrimestralOrcado.put(idItem, comparacaoOrcado);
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
                    JustificativaTriAno justificativaEncontrada = listaJustificativas.stream()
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

                    itemMap.put("comparacaoRealizado", comparacaoTrimestralRealizado.get(item.getIdItem()));
                    itemMap.put("comparacaoOrcado", comparacaoTrimestralOrcado.get(item.getIdItem()));
                    itemMap.put("periodoReferencia", trimestreAnterior);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    public static String obterJustificativaTriAnoTodasDependencias() throws SQLException, JsonProcessingException {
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
        List<JustificativaTriAno> listaJustificativasAtual = obterTodasJustificativas(trimestreAtual, anoAtual);
        List<JustificativaTriAno> listaJustificativasAnterior = null;

        if (todosItens == null || todosGruposItem == null || listaJustificativasAtual == null) {
            throw new IllegalStateException("Dados não encontrados para alguma dependência");
        }

        // Agrupamentos
        Map<Integer, List<JustificativaTriAno>> justificativasPorDependenciaAtual = listaJustificativasAtual.stream()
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
            listaJustificativasAnterior = obterTodasJustificativas(trimestreAnterior, anoTrimestreAnterior);

            if (listaJustificativasAnterior == null) {
                throw new IllegalStateException("Dados não encontrados para alguma dependência");
            }

            Map<Integer, List<JustificativaTriAno>> justificativasPorDependenciaAnterior = listaJustificativasAnterior.stream()
                    .collect(Collectors.groupingBy(j -> j.getItem().getDependencia().getPrefixo()));

            List<Map<String, Object>> gruposAnterior = new ArrayList<>();

            for (Map.Entry<Integer, List<Item>> entry : itensPorDependencia.entrySet()) {
                int dep = entry.getKey();
                List<Item> listaItens = entry.getValue();
                List<GrupoItem> listaGruposItem = gruposPorDependencia.getOrDefault(dep, new ArrayList<>());
                gruposAnterior.addAll(montarDadosJsonTriAnteriorTodasDependencias(
                        trimestreAnterior, listaGruposItem, listaItens, justificativasPorDependenciaAnterior, dep, anoTrimestreAnterior
                ));
            }

            resultadoFinal.put(trimestreAnterior + "° Trimestre de " + anoTrimestreAnterior, gruposAnterior);
        }

        // Serialização
        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);
        System.out.println("jsonString no service: " + jsonString);
        return jsonString;
    }

    private static List<Map<String, Object>> montarDadosJsonTriAtualTodasDependencias(int trimestreAtual, List<GrupoItem> listaGruposItem, List<Item> listaItens, Map<Integer, List<JustificativaTriAno>> justificativasPorDependencia, int dependencia, int anoAtual) throws SQLException {
        List<String> parametros = ComparacoesUtil.getParametrosTri();

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoTrimestralRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoTrimestralOrcado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();
        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoTrimestralRealizadoGlobal = compararRealizadosEProjetadosPorItemTrimestreTodasDependencias(conn, conndb2, trimestreAtual, anoAtual, parametros, listaItens);

            List<Map<String, Object>> comparacaoTrimestralOrcadoGlobal = compararProjetadosEOrcadosPorItemTrimestreTodasDependencias(conn, conndb2, trimestreAtual, anoAtual, parametros, listaItens);

            for (Map<String, Object> comparacaoRealizado : comparacaoTrimestralRealizadoGlobal) {

                Item item = (Item) comparacaoRealizado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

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

            for (Map<String, Object> comparacaoOrcado : comparacaoTrimestralOrcadoGlobal) {

                Item item = (Item) comparacaoOrcado.get("item");
                int idItem = item.getIdItem(); // ou item.getId(), dependendo do nome do método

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
                    comparacaoTrimestralOrcado.put(idItem, comparacaoOrcado);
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
        Map<Integer, JustificativaTriAno> justificativasMap = new HashMap<>();
        justificativasPorDependencia.getOrDefault(dependencia, Collections.emptyList())
                .forEach(j -> justificativasMap.put(j.getItem().getIdItem(), j));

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

//                    JustificativaTriAno justificativaEncontrada = justificativasPorDependencia
//                            .getOrDefault(dependencia, new ArrayList<>())
//                            .stream()
//                            .filter(j -> Objects.equals(j.getItem().getIdItem(), item.getIdItem()))
//                            .findFirst()
//                            .orElse(null);
                    JustificativaTriAno justificativaEncontrada = justificativasMap.get(item.getIdItem());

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

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    private static List<Map<String, Object>> montarDadosJsonTriAnteriorTodasDependencias(int trimestreAnterior, List<GrupoItem> listaGruposItem, List<Item> listaItens, Map<Integer, List<JustificativaTriAno>> justificativasPorDependencia, int dependencia, int ano) throws SQLException {
        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoTrimestralRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoTrimestralOrcado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();
        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoTrimestralRealizadoGlobal = compararRealizadosPorItemTrimestreTodasDependencias(conn, conndb2, trimestreAnterior, ano);
//                PARTE 2 ()
            List<Map<String, Object>> comparacaoTrimestralOrcadoGlobal = compararRealizadosEOrcadosPorItemTrimestreTodasDependencias(conn, conndb2, trimestreAnterior, ano);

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

            for (Map<String, Object> comparacaoOrcado : comparacaoTrimestralOrcadoGlobal) {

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
                    comparacaoTrimestralOrcado.put(idItem, comparacaoOrcado);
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

                    JustificativaTriAno justificativaEncontrada = justificativasPorDependencia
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

                    itemMap.put("comparacaoRealizado", comparacaoTrimestralRealizado);
                    itemMap.put("comparacaoOrcado", comparacaoTrimestralOrcado);
                    itemMap.put("periodoReferencia", trimestreAnterior);

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        return grupos;
    }

    public static String obterJustificativaTriAnoGerencial() throws SQLException, JsonProcessingException {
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
        if ((trimestreAnterior == 1 && mesAtual == 4)
                || (trimestreAnterior == 2 && mesAtual == 7)
                || (trimestreAnterior == 3 && mesAtual == 10)
                || (trimestreAnterior == 4 && mesAtual == 1)) {
            incluirAnterior = true;
        }

        // ---------- TRIMESTRE ATUAL ----------
        Map<String, Object> gruposAtual = montarDadosJsonTriAtualGerencial(trimestreAtual,
                codVisao, visao, dependencia, anoAtual
        );

        resultadoFinal.put(trimestreAtual + "° Trimestre de " + anoAtual, gruposAtual);

        // ---------- TRIMESTRE ANTERIOR ----------
        if (incluirAnterior) {
            Map<String, Object> gruposAnterior = montarDadosJsonTriAnteriorGerencial(trimestreAnterior, codVisao,
                    dependencia, anoTrimestreAnterior
            );

            resultadoFinal.put(trimestreAnterior + "° Trimestre de " + anoTrimestreAnterior, gruposAnterior);
        }

        // Serialização
        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);
        System.out.println("jsonString no service: " + jsonString);

        return jsonString;
    }

    private static Map<String, Object> montarDadosJsonTriAtualGerencial(int trimestreAtual, int codVisao, String visao, int dependencia, int anoAtual) throws SQLException {

        List<Map<String, Object>> empresas = new ArrayList<>();
        List<String> todosItens = new ArrayList<>();
        List<String> parametros = ComparacoesUtil.getParametrosTri();
        // Obter dados

        double mi = 500000.0;

        List<Empresa> listaEmpresas = EmpresaService.obterEmpresasPeloCodVisao(codVisao);

        Map<String, Empresa> empresasFiltradasPorItemUpe = new LinkedHashMap<>();
        Map<String, Object> comparacoesRealizadoPorEmpresa = new LinkedHashMap<>();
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

        List<JustificativaTriAnoUpe> listaJustificativas = ObterJustificativasGerencial(todosItens, trimestreAtual, anoAtual);

        // Etapa 1: Filtrar empresas com base nas comparações
        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            EmpresaDAO empresaDAO = new EmpresaDAO();

            List<Map<String, Object>> comparacaoRealizadoGlobal = compararRealizadosEProjetadosPorItemTrimestreByEmpresa(conn, conndb2, trimestreAtual, anoAtual, visao, parametros, todosItens);
            List<Map<String, Object>> comparacaoOrcadoGlobal = compararProjetadosEOrcadosPorItemTrimestreByEmpresa(conn, conndb2, trimestreAtual, anoAtual, visao, parametros, todosItens);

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

            JustificativaTriAnoUpe justificativaEncontrada = listaJustificativas.stream()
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

            empresaMap.put("comparacaoRealizado", comparacoesRealizadoPorEmpresa.get(empresa.getItemUpe()));
            empresaMap.put("comparacaoOrcado", comparacoesOrcadoPorEmpresa.get(empresa.getItemUpe()));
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
        List<JustificativaTriAno> listaJustificativasItens = obterJustificativasPorDependencia(listaItens, trimestreAtual, anoAtual);

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacoesRealizadoPorItem = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacoesOrcadoPorItem = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            List<Map<String, Object>> comparacaoTrimestralRealizadoGlobal = compararRealizadosEProjetadosPorItemTrimestreByDependencia(conn, conndb2, trimestreAtual, dependencia, anoAtual, parametros, listaItens);
            List<Map<String, Object>> comparacaoTrimestralOrcadoGlobal = compararProjetadosEOrcadosPorItemTrimestreByDependencia(conn, conndb2, trimestreAtual, dependencia, anoAtual, parametros, listaItens);

            ItemDAO itemDAO = new ItemDAO();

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
                    comparacoesRealizadoPorItem.put(idItem, comparacaoRealizado);
                }
            }

            for (Map<String, Object> comparacaoOrcado : comparacaoTrimestralOrcadoGlobal) {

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
                    comparacoesOrcadoPorItem.put(idItem, comparacaoOrcado);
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
                    JustificativaTriAno justificativaEncontrada = listaJustificativasItens.stream()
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

                    itemMap.put("comparacaoRealizado", comparacoesRealizadoPorItem.get(item.getIdItem()));
                    itemMap.put("comparacaoOrcado", comparacoesOrcadoPorItem.get(item.getIdItem()));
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

    private static Map<String, Object> montarDadosJsonTriAnteriorGerencial(int trimestreAnterior, int codVisao, int dependencia, int ano) throws SQLException {

        List<Map<String, Object>> empresas = new ArrayList<>();
        List<String> todosItens = new ArrayList<>();
        // Obter dados

        double mi = 500000.0;

        List<Empresa> listaEmpresas = EmpresaService.obterEmpresasPeloCodVisao(codVisao);

        Map<String, Empresa> empresasFiltradasPorItemUpe = new LinkedHashMap<>();
        Map<String, Object> comparacoesRealizadoPorEmpresa = new LinkedHashMap<>();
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

        List<JustificativaTriAnoUpe> listaJustificativas = ObterJustificativasGerencial(todosItens, trimestreAnterior, ano);

        // Etapa 1: Filtrar empresas com base nas comparações
        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            EmpresaDAO empresaDAO = new EmpresaDAO();

            List<Map<String, Object>> comparacaoRealizadoGlobal = compararRealizadosPorItemTrimestreByEmpresa(conn, conndb2, trimestreAnterior, ano, todosItens);
            List<Map<String, Object>> comparacaoOrcadoGlobal = compararRealizadosEOrcadosPorItemTrimestreByEmpresa(conn, conndb2, trimestreAnterior, ano, todosItens);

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

            JustificativaTriAnoUpe justificativaEncontrada = listaJustificativas.stream()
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

            empresaMap.put("comparacaoRealizado", comparacoesRealizadoPorEmpresa.get(empresa.getItemUpe()));
            empresaMap.put("comparacaoOrcado", comparacoesOrcadoPorEmpresa.get(empresa.getItemUpe()));
            empresaMap.put("periodoReferencia", trimestreAnterior);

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
        List<JustificativaTriAno> listaJustificativasItens = obterJustificativasPorDependencia(listaItens, trimestreAnterior, ano);

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacoesRealizadoPorItem = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacoesOrcadoPorItem = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            List<Map<String, Object>> comparacaoTrimestralRealizadoGlobal = compararRealizadosPorItemTrimestreByDependencia(conn, conndb2, trimestreAnterior, dependencia, ano);
            List<Map<String, Object>> comparacaoTrimestralOrcadoGlobal = compararRealizadosEOrcadosPorItemTrimestreByDependencia(conn, conndb2, trimestreAnterior, dependencia, ano);

            ItemDAO itemDAO = new ItemDAO();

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
                    comparacoesRealizadoPorItem.put(idItem, comparacaoRealizado);
                }
            }

            for (Map<String, Object> comparacaoOrcado : comparacaoTrimestralOrcadoGlobal) {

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
                    comparacoesOrcadoPorItem.put(idItem, comparacaoOrcado);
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
                    JustificativaTriAno justificativaEncontrada = listaJustificativasItens.stream()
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

                    itemMap.put("comparacaoRealizado", comparacoesRealizadoPorItem.get(item.getIdItem()));
                    itemMap.put("comparacaoOrcado", comparacoesOrcadoPorItem.get(item.getIdItem()));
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

    //pega o orçado     
    public static List<Orcado> getValoresTriOrcadosByDependencia(Connection conn, Connection conndb2, int trimestre, int dependencia, int ano) {
        OrcadoDAO orcado = new OrcadoDAO();
        // Retorna a lista de realizados por item
        return orcado.getSomaOrcadosTrimestreByDependencia(conn, conndb2, dependencia, trimestre, ano);
    }

    // faz a diferença entre os realizados (tem projetado tbm) 
    public static List<Map<String, Object>> compararRealizadosEProjetadosPorItemTrimestreByDependencia(Connection conn, Connection conndb2, int trimestreAtual, int dependencia, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {

        int anoAnterior = anoAtual - 1;

        // Valores do trimestre atual (realizado/projetado mesclado), por item
        Map<Item, Double> valoresTrimestreAtual = getValoresTrisMescladoByDependencia(conn, conndb2, trimestreAtual, dependencia, anoAtual, parametros, itens);

        // Valores do trimestre anterior (realizados), por item
        List<Realizado> realizadosTrimestreAnterior = getValoresRealizadosSemByDependencia(conn, conndb2, trimestreAtual, dependencia, anoAnterior);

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

    // faz a diferença entre os realizados (só tem realiado) 
    public static List<Map<String, Object>> compararRealizadosPorItemTrimestreByDependencia(Connection conn, Connection conndb2, int trimestreAnterior, int dependencia, int ano) {
        int anoAnterior = ano - 1;

        // Realizados do trimestre atual
        List<Realizado> realizadosAtual = getValoresRealizadosSemByDependencia(conn, conndb2, trimestreAnterior, dependencia, ano);

        // Realizados do mesmo trimestre no ano anterior
        List<Realizado> realizadosAnterior = getValoresRealizadosSemByDependencia(conn, conndb2, trimestreAnterior, dependencia, anoAnterior);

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

    // diferenca doo orçado com projetado
    public static List<Map<String, Object>> compararProjetadosEOrcadosPorItemTrimestreByDependencia(Connection conn, Connection conndb2, int trimestreAtual, int dependencia, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {

        // Valores do trimestre atual (realizado/projetado mesclado), por item
        Map<Item, Double> valoresTrimestreAtual = getValoresTrisMescladoByDependencia(conn, conndb2, trimestreAtual, dependencia, anoAtual, parametros, itens);

        // Valores orçados do mesmo trimestre, por item
        List<Orcado> orcadosTrimestre = getValoresTriOrcadosByDependencia(conn, conndb2, trimestreAtual, dependencia, anoAtual);

        // Mapeia os valores orçados por ID do item
        Map<Integer, Double> mapaOrcado = new HashMap<>();
        for (Orcado o : orcadosTrimestre) {
            int idItem = o.getItem().getIdItem();
            mapaOrcado.put(idItem, o.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<Item, Double> entry : valoresTrimestreAtual.entrySet()) {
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

    // diferenca doo orçado com realizado
    public static List<Map<String, Object>> compararRealizadosEOrcadosPorItemTrimestreByDependencia(Connection conn, Connection conndb2, int trimestreAnterior, int dependencia, int ano) {

        // Busca os valores realizados e orçados do trimestre atual
        List<Realizado> realizados = getValoresRealizadosSemByDependencia(conn, conndb2, trimestreAnterior, dependencia, ano);
        List<Orcado> orcados = getValoresTriOrcadosByDependencia(conn, conndb2, trimestreAnterior, dependencia, ano);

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

    //pega o orçado ok
    public static List<Orcado> getValoresTriOrcadosTodasDependencias(Connection conn, Connection conndb2, int trimestre, int ano) {
        OrcadoDAO orcado = new OrcadoDAO();
        // Retorna a lista de realizados por item
        return orcado.getSomaAllOrcadosTrimestre(conn, conndb2, trimestre, ano);
    }

    // faz a diferença entre os realizados (tem projetado tbm) 
    public static List<Map<String, Object>> compararRealizadosEProjetadosPorItemTrimestreTodasDependencias(Connection conn, Connection conndb2, int trimestreAtual, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {

        int anoAnterior = anoAtual - 1;

        // Valores do trimestre atual (realizado/projetado mesclado), por item
        Map<Item, Double> valoresTrimestreAtual = getValoresTrisMescladoTodasDependencias(conn, conndb2, trimestreAtual, anoAtual, parametros, itens);

        // Valores do trimestre anterior (realizados), por item
        List<Realizado> realizadosTrimestreAnterior = getValoresTriRealizadosTodasDependencias(conn, conndb2, trimestreAtual, anoAnterior);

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
    public static List<Map<String, Object>> compararRealizadosPorItemTrimestreTodasDependencias(Connection conn, Connection conndb2, int trimestreAnterior, int ano) {

        int anoAnterior = ano - 1;

        // Realizados do trimestre atual
        List<Realizado> realizadosAtual = getValoresTriRealizadosTodasDependencias(conn, conndb2, trimestreAnterior, ano);

        // Realizados do trimestre anterior
        List<Realizado> realizadosAnterior = getValoresTriRealizadosTodasDependencias(conn, conndb2, trimestreAnterior, anoAnterior);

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

    // diferenca doo orçado com projetado
    public static List<Map<String, Object>> compararProjetadosEOrcadosPorItemTrimestreTodasDependencias(Connection conn, Connection conndb2, int trimestreAtual, int anoAtual, List<String> parametros, List<Item> itens) throws SQLException {

        // Valores do trimestre atual (realizado/projetado mesclado), por item
        Map<Item, Double> valoresTrimestreAtual = getValoresTrisMescladoTodasDependencias(conn, conndb2, trimestreAtual, anoAtual, parametros, itens);

        // Valores orçados do mesmo trimestre, por item
        List<Orcado> orcadosTrimestre = getValoresTriOrcadosTodasDependencias(conn, conndb2, trimestreAtual, anoAtual);

        // Mapeia os valores orçados por ID do item
        Map<Integer, Double> mapaOrcado = new HashMap<>();
        for (Orcado o : orcadosTrimestre) {
            int idItem = o.getItem().getIdItem();
            mapaOrcado.put(idItem, o.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<Item, Double> entry : valoresTrimestreAtual.entrySet()) {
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

    // diferenca doo orçado com realizado
    public static List<Map<String, Object>> compararRealizadosEOrcadosPorItemTrimestreTodasDependencias(Connection conn, Connection conndb2, int trimestreAnterior, int ano) {

        // Busca os valores realizados e orçados do trimestre atual
        List<Realizado> realizados = getValoresTriRealizadosTodasDependencias(conn, conndb2, trimestreAnterior, ano);
        List<Orcado> orcados = getValoresTriOrcadosTodasDependencias(conn, conndb2, trimestreAnterior, ano);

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
    //pega os valores do trimestre mesclado
    public static Map<String, Double> getValoresTrisMescladoByEmpresa(Connection conn, Connection conndb2, int trimestreAtual, int ano, String visao,
            List<String> parametros, List<String> itensUpe) throws SQLException {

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
    public static List<RealizadoUpe> getValoresRealizadosTriByEmpresa(Connection conn, Connection conndb2, int trimestre, int ano, List<String> itensUpe) {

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

    //pega o orçado 
    public static List<OrcadoUpe> getValoresOrcadosTriByEmpresa(Connection conn, Connection conndb2, int trimestre, int ano, List<String> itensUpe) {

        OrcadoUpeDAO orcadoDAO = new OrcadoUpeDAO();
        List<OrcadoUpe> resultado = new ArrayList<>();

        for (String item : itensUpe) {
            List<OrcadoUpe> orcados = orcadoDAO.getSomaOrcadosTrimestreByEmpresa(conn, conndb2, item, trimestre, ano);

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

    // faz a diferença entre os realizados (tem projetado tbm) 
    public static List<Map<String, Object>> compararRealizadosEProjetadosPorItemTrimestreByEmpresa(Connection conn, Connection conndb2, int trimestreAtual, int anoAtual, String visao, List<String> parametros, List<String> itensUpe) throws SQLException {

        int anoAnterior = anoAtual - 1;

        // Valores do trimestre atual (realizado/projetado mesclado), por item
        Map<String, Double> valoresTrimestreAtual = getValoresTrisMescladoByEmpresa(conn, conndb2, trimestreAtual, anoAtual, visao, parametros, itensUpe);

        // Valores do trimestre anterior (realizados), por item
        List<RealizadoUpe> realizadosTrimestreAnterior = getValoresRealizadosTriByEmpresa(conn, conndb2, trimestreAtual, anoAnterior, itensUpe);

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
            resultadoItem.put("valorRealizado", valorAtual);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

    // faz a diferença entre os realizados (só tem realiado) 
    public static List<Map<String, Object>> compararRealizadosPorItemTrimestreByEmpresa(Connection conn, Connection conndb2, int trimestreAnterior, int ano, List<String> itensUpe) {

        int anoAnterior = ano - 1;

        // Realizados do trimestre atual
        List<RealizadoUpe> realizadosAtual = getValoresRealizadosTriByEmpresa(conn, conndb2, trimestreAnterior, ano, itensUpe);

        // Realizados do trimestre anterior
        List<RealizadoUpe> realizadosAnterior = getValoresRealizadosTriByEmpresa(conn, conndb2, trimestreAnterior, anoAnterior, itensUpe);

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

    // diferenca doo orçado com projetado
    public static List<Map<String, Object>> compararProjetadosEOrcadosPorItemTrimestreByEmpresa(Connection conn, Connection conndb2, int trimestreAtual, int anoAtual, String visao, List<String> parametros, List<String> itensUpe) throws SQLException {

        // Valores do trimestre atual (realizado/projetado mesclado), por item
        Map<String, Double> valoresTrimestreAtual = getValoresTrisMescladoByEmpresa(conn, conndb2, trimestreAtual, anoAtual, visao, parametros, itensUpe);

        // Valores orçados do mesmo trimestre, por item
        List<OrcadoUpe> orcadosTrimestre = getValoresOrcadosTriByEmpresa(conn, conndb2, trimestreAtual, anoAtual, itensUpe);

        // Mapeia os valores orçados por itemUpe
        Map<String, Double> mapaOrcado = new HashMap<>();
        for (OrcadoUpe o : orcadosTrimestre) {
            String itemUpe = o.getEmpresa().getItemUpe();
            mapaOrcado.put(itemUpe, o.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<String, Double> entry : valoresTrimestreAtual.entrySet()) {
            String itemUpe = entry.getKey();
            double valorAtual = entry.getValue();
            double valorOrcado = mapaOrcado.getOrDefault(itemUpe, 0.0);
            double diferenca = valorAtual - valorOrcado;
            double percentual = valorOrcado != 0 ? (diferenca / valorOrcado) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("itemUpe", itemUpe);
            resultadoItem.put("valorOrcado", valorOrcado);
            resultadoItem.put("valorRealizado", valorAtual);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

    // diferenca do orçado com realizado
    public static List<Map<String, Object>> compararRealizadosEOrcadosPorItemTrimestreByEmpresa(Connection conn, Connection conndb2, int trimestreAnterior, int ano, List<String> itensUpe) {

        // Realizados do trimestre atual por item
        List<RealizadoUpe> realizados = getValoresRealizadosTriByEmpresa(conn, conndb2, trimestreAnterior, ano, itensUpe);

        // Orcados do trimestre atual por item
        List<OrcadoUpe> orcados = getValoresOrcadosTriByEmpresa(conn, conndb2, trimestreAnterior, ano, itensUpe);

        // Mapeia os valores orçados por itemUpe
        Map<String, Double> mapaOrcado = new HashMap<>();
        for (OrcadoUpe o : orcados) {
            String itemUpe = o.getEmpresa().getItemUpe();
            mapaOrcado.put(itemUpe, o.getValor());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (RealizadoUpe r : realizados) {
            String itemUpe = r.getEmpresa().getItemUpe();
            double valorRealizado = r.getValor();
            double valorOrcado = mapaOrcado.getOrDefault(itemUpe, 0.0);
            double diferenca = valorRealizado - valorOrcado;
            double percentual = valorOrcado != 0 ? (diferenca / valorOrcado) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("itemUpe", itemUpe);
            resultadoItem.put("valorOrcado", valorOrcado);
            resultadoItem.put("valorRealizado", valorRealizado);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

//    -----------------------------------------------------------------------------------------------------------------------------
    public static void atualizarJustificativaTriAno(JustificativaTriAno justificativa) throws SQLException {
        JustificativaTriAnoDAO dao = new JustificativaTriAnoDAO();
        dao.updateJustificativaTriAno(justificativa);
    }

    public static void atualizarJustificativaTriAnoUpe(JustificativaTriAnoUpe justificativa) throws SQLException {
        JustificativaTriAnoUpeDAO dao = new JustificativaTriAnoUpeDAO();
        dao.updateJustificativaTriAno(justificativa);
    }

    public static void adicionarJustificativaTriAno(JustificativaTriAno justificativa) throws SQLException {
        JustificativaTriAnoDAO dao = new JustificativaTriAnoDAO();
        dao.addJustificativaTriAno(justificativa);
    }

    public static void adicionarJustificativaTriAnoUpe(JustificativaTriAnoUpe justificativa) {
        JustificativaTriAnoUpeDAO dao = new JustificativaTriAnoUpeDAO();
        dao.addJustificativaTriAnoUpe(justificativa);
    }

    public static List<JustificativaTriAno> obterJustificativasPorDependencia(List<Item> itens, int trimestreReferencia, int anoReferencia) {
        JustificativaTriAnoDAO dao = new JustificativaTriAnoDAO();
        List<JustificativaTriAno> listaSemStatusEnvio = dao.getJustificativasRecentesPorPeriodoByDependencia(itens, trimestreReferencia, anoReferencia);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static List<JustificativaTriAno> obterTodasJustificativas(int trimestreReferencia, int anoReferencia) {
        JustificativaTriAnoDAO dao = new JustificativaTriAnoDAO();
        List<JustificativaTriAno> listaSemStatusEnvio = dao.getAllJustificativasRecentesPorPeriodo(trimestreReferencia, anoReferencia);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static List<JustificativaTriAnoUpe> ObterJustificativasGerencial(List<String> itens, int trimestreReferencia, int anoReferencia) {
        JustificativaTriAnoUpeDAO dao = new JustificativaTriAnoUpeDAO();
        List<JustificativaTriAnoUpe> listaSemStatusEnvio = dao.getJustificativasGerencialPorPeriodo(itens, trimestreReferencia, anoReferencia);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

}
