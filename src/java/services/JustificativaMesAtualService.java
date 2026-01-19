/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import com.fasterxml.jackson.core.JsonProcessingException;
import conexao.Conexao;
import dao.EmpresaDAO;
import dao.ItemDAO;
import java.sql.Connection;
import dao.JustificativaMesAtualDAO;
import dao.JustificativaMesAtualUpeDAO;
import dao.OrcadoUpeDAO;
import dao.ProjetadoUpeDAO;
import dao.RealizadoUpeDAO;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import models.Empresa;
import models.GrupoItem;
import models.Item;
import models.JustificativaMesAtual;
import models.JustificativaMesAtualUpe;
import models.Orcado;
import models.OrcadoUpe;
import models.Projetado;
import models.ProjetadoUpe;
import models.Realizado;
import models.RealizadoUpe;
import utilities.SerializationUtil;
import java.util.logging.Logger;
import java.util.logging.Level;
import utilities.NumeroUtils;

public class JustificativaMesAtualService {

    public static void salvarJustificativas(List<JustificativaMesAtual> justificativas)
            throws SQLException, ParseException {
        System.out.println("adicionarJustificativaMesAtual / salvar service 1");

        Connection conn = null;
        try {
            System.out.println("adicionarJustificativaMesAtual / salvar service 2");
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();
            justificativas.forEach(j -> j.setDataHoraPreenchimento(dataHoraPreenchimento));

            // Calcula o primeiro dia do mês atual
            LocalDate primeiroDiaMesAtual = LocalDate.now().withDayOfMonth(1);
            Date dataJustificativa = java.sql.Date.valueOf(primeiroDiaMesAtual);
            System.out.println("adicionarJustificativaMesAtual / salvar service 3");
            System.out.println("Tamanho da lista justificativas: " + justificativas.size());

            for (JustificativaMesAtual justificativa : justificativas) {
                System.out.println("adicionarJustificativaMesAtual / salvar service 4");
                justificativa.setDataJustificativa(dataJustificativa);
                System.out.println("adicionarJustificativaMesAtual / salvar service  5");
                adicionarJustificativaMesAtual(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaMesAtualService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void salvarJustificativasUpe(List<JustificativaMesAtualUpe> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();
            justificativas.forEach(j -> j.setDataHoraPreenchimento(dataHoraPreenchimento));

            // Calcula o primeiro dia do mês atual
            LocalDate primeiroDiaMesAtual = LocalDate.now().withDayOfMonth(1);

            Date dataJustificativa = java.sql.Date.valueOf(primeiroDiaMesAtual);

            for (JustificativaMesAtualUpe justificativa : justificativas) {
                justificativa.setDataJustificativa(dataJustificativa);
                adicionarJustificativaMesAtualUpe(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaMesAtualService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarJustificativas(List<JustificativaMesAtual> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaMesAtual justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                atualizarJustificativaMesAtual(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaMesAtualService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarJustificativasUpe(List<JustificativaMesAtualUpe> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaMesAtualUpe justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                atualizarJustificativaMesAtualUpe(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaMesAtualService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static String obterJustificativaMesAtualPorDependencia(int dependencia) throws SQLException, JsonProcessingException {

        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        List<Item> listaItens = ItemService.obterItensPorDependencia(dependencia);
        List<GrupoItem> listaGruposItem = GrupoItemService.obterGrupoItensPorDependencia(dependencia);
        List<JustificativaMesAtual> listaJustificativas = obterJustificativasPorDependencia(dependencia, listaItens);

        if (listaItens == null || listaGruposItem == null) {
            throw new IllegalStateException("Itens ou grupos não encontrados para a dependência " + dependencia);
        }

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoMensalRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoMensalOrcado = new HashMap<>();

        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            ItemDAO itemDAO = new ItemDAO();

            List<Map<String, Object>> comparacaoMensalRealizadoGlobal = compararRealizadosPorItemByDependencia(conn, conndb2, dependencia,
                    listaItens, mesAtual, anoAtual);
//                PARTE 2 ()
            List<Map<String, Object>> comparacaoMensalOrcadoGlobal = compararOrcadoComProjetadoPorItemByDependencia(conn, conndb2, dependencia, listaItens, mesAtual, anoAtual);

            for (Map<String, Object> comparacaoRealizado : comparacaoMensalRealizadoGlobal) {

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
                    comparacaoMensalRealizado.put(idItem, comparacaoRealizado);
                }
            }

            for (Map<String, Object> comparacaoOrcado : comparacaoMensalOrcadoGlobal) {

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
                    comparacaoMensalOrcado.put(idItem, comparacaoOrcado);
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
        Map<Integer, JustificativaMesAtual> justificativasPorItem = new HashMap<>();
        for (JustificativaMesAtual justificativa : listaJustificativas) {
            justificativasPorItem.put(justificativa.getItem().getIdItem(), justificativa);
        }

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

                    JustificativaMesAtual justificativaEncontrada = justificativasPorItem.get(item.getIdItem());

                    Map<String, Object> justificativaMap = new HashMap<>();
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
                    itemMap.put("comparacaoRealizado", comparacaoMensalRealizado.get(item.getIdItem()));
                    itemMap.put("comparacaoOrcado", comparacaoMensalOrcado.get(item.getIdItem()));

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        // Serialização com padrão de data
        SerializationUtil serializationUtil = new SerializationUtil();

        serializationUtil.getObjectMapper()
                .setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));

        Map<String, Object> resultadoFinal = new HashMap<>();
        String nomeMes = hoje.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
        String chaveMesAno = nomeMes.substring(0, 1).toUpperCase() + nomeMes.substring(1) + " de " + anoAtual;

        resultadoFinal.put(chaveMesAno, grupos);

        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);

        System.out.println("jsonString no service: " + jsonString);

        return jsonString;
    }

    public static String obterJustificativaMesAtualTodasDependencias() throws SQLException, JsonProcessingException {
        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        // Busca todos os dados de uma vez
        List<Item> todosItens = ItemService.obterTodosItens();
        List<GrupoItem> todosGruposItem = GrupoItemService.obterTodosGrupos();
        List<JustificativaMesAtual> listaJustificativas = obterTodasJustificativas();
        List<Map<String, Object>> gruposLista = new ArrayList<>();

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacoesRealizadoPorItem = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacoesOrcadoPorItem = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

// Agrupamentos
        Map<Integer, List<JustificativaMesAtual>> justificativasPorDependencia = listaJustificativas.stream()
                .collect(Collectors.groupingBy(j -> j.getItem().getDependencia().getPrefixo()));
        Map<Integer, List<Item>> itensPorDependencia = todosItens.stream()
                .collect(Collectors.groupingBy(i -> i.getDependencia().getPrefixo()));
        Map<Integer, List<GrupoItem>> gruposPorDependencia = todosGruposItem.stream()
                .collect(Collectors.groupingBy(g -> g.getDependencia().getPrefixo()));

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            for (Map.Entry<Integer, List<Item>> entry : itensPorDependencia.entrySet()) {
                int dependencia = entry.getKey();
                List<Item> listaItens = entry.getValue();

                Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                        .computeIfAbsent(dependencia, k -> new HashSet<>());

                ItemDAO itemDAO = new ItemDAO();
                List<Map<String, Object>> comparacaoMensalRealizadoGlobal = compararRealizadosPorAnoPorItemTodasDependencias(conn, conndb2, listaItens, mesAtual, anoAtual);
//                PARTE 2 () Connection conn, Connection conndb2, List<Item> itens, int mesAtual, int anoAtual)
                List<Map<String, Object>> comparacaoMensalOrcadoGlobal = compararOrcadoComProjetadoPorItemTodasDependencias(conn, conndb2, listaItens, mesAtual, anoAtual);

                for (Map<String, Object> comparacaoRealizado : comparacaoMensalRealizadoGlobal) {
                    Item item = (Item) comparacaoRealizado.get("item");
                    int idItem = item.getIdItem();

                    Double diferencaRealizado = (Double) comparacaoRealizado.get("diferenca");
                    Double percentualRealizado = (Double) comparacaoRealizado.get("percentual");

                    boolean passouLimiteRealizado = diferencaRealizado != null && percentualRealizado != null
                            && (diferencaRealizado > mi || Math.abs(percentualRealizado) > 5.0);

                    // ✅ Otimização aqui
                    if (passouLimiteRealizado && idsAdicionados.add(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        comparacoesRealizadoPorItem.put(idItem, comparacaoRealizado);
                    }
                }
                for (Map<String, Object> comparacaoOrcado : comparacaoMensalOrcadoGlobal) {
                    Item item = (Item) comparacaoOrcado.get("item");
                    int idItem = item.getIdItem();

                    Double diferencaOrcado = (Double) comparacaoOrcado.get("diferenca");
                    Double percentualOrcado = (Double) comparacaoOrcado.get("percentual");

                    boolean passouLimiteOrcado = diferencaOrcado != null && percentualOrcado != null
                            && (diferencaOrcado > mi || Math.abs(percentualOrcado) > 5.0);

                    // ✅ Otimização aqui
                    if (passouLimiteOrcado && idsAdicionados.add(idItem)) {
                        itensFiltradosPorDependencia
                                .computeIfAbsent(dependencia, k -> new ArrayList<>())
                                .add(item);
                        comparacoesOrcadoPorItem.put(idItem, comparacaoOrcado);
                    }
                }
            }
            }catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }

            for (Map.Entry<Integer, List<Item>> entry : itensFiltradosPorDependencia.entrySet()) {
                int dependencia = entry.getKey();
                List<Item> itensValidos = entry.getValue();

                // Obtém todos os grupos da dependência
                List<GrupoItem> gruposDaDependencia = gruposPorDependencia.getOrDefault(dependencia, Collections.emptyList());

                // Filtra os grupos que têm pelo menos um item válido associado
                Set<Integer> idsGruposValidos = itensValidos.stream()
                        .map(item -> item.getGrupoItem().getIdGrupo())
                        .collect(Collectors.toSet());

                List<GrupoItem> gruposFiltrados = gruposDaDependencia.stream()
                        .filter(grupo -> idsGruposValidos.contains(grupo.getIdGrupo()))
                        .collect(Collectors.toList());

                gruposFiltradosPorDependencia.put(dependencia, gruposFiltrados);
            }

            Map<Integer, Map<Integer, JustificativaMesAtual>> justificativasPorDependenciaEItem = new HashMap<>();

            for (Map.Entry<Integer, List<JustificativaMesAtual>> entry : justificativasPorDependencia.entrySet()) {
                int dependencia = entry.getKey();
                Map<Integer, JustificativaMesAtual> mapaPorItem = new HashMap<>();
                for (JustificativaMesAtual justificativa : entry.getValue()) {
                    mapaPorItem.put(justificativa.getItem().getIdItem(), justificativa);
                }
                justificativasPorDependenciaEItem.put(dependencia, mapaPorItem);
            }

            for (Map.Entry<Integer, List<Item>> entry : itensFiltradosPorDependencia.entrySet()) {
                int dependencia = entry.getKey();
                List<Item> listaItens = entry.getValue();
                List<GrupoItem> listaGruposItem = gruposFiltradosPorDependencia.getOrDefault(dependencia, new ArrayList<>());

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

                            Map<String, Object> justificativaMap = new HashMap<>();

                            Map<Integer, JustificativaMesAtual> mapaPorItem = justificativasPorDependenciaEItem.get(dependencia);
                            JustificativaMesAtual justificativaEncontrada = mapaPorItem != null ? mapaPorItem.get(item.getIdItem()) : null;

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

                            itens.add(itemMap);
                        }
                    }
// acaba aqui
                    grupoMap.put("itens", itens);
                    gruposLista.add(grupoMap);
                }
            }

// Serialização com padrão de data
            SerializationUtil serializationUtil = new SerializationUtil();

            serializationUtil.getObjectMapper()
                    .setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));

            Map<String, Object> resultadoFinal = new HashMap<>();
            String nomeMes = hoje.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
            String chaveMesAno = nomeMes.substring(0, 1).toUpperCase() + nomeMes.substring(1) + " de " + anoAtual;

            resultadoFinal.put(chaveMesAno, gruposLista);

            String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);
            System.out.println("jsonString no service: " + jsonString);

            return jsonString;
        }

    

    public static String obterJustificativaMesAtualGerencial() throws SQLException, JsonProcessingException {

        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        String jsonString = null;

        double mi = 500000.0;
        String visao = "gerencial";
        int codVisao = 1;

        List<Map<String, Object>> empresas = new ArrayList<>();
        List<String> todosItens = new ArrayList<>();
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

        List<JustificativaMesAtualUpe> listaJustificativas = obterJustificativasGerencial(todosItens);

        // Etapa 1: Filtrar empresas com base nas comparações
        try (
                 Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {
            EmpresaDAO empresaDAO = new EmpresaDAO();

            List<Map<String, Object>> comparacaoRealizadoGlobal = compararRealizadosPorAnoPorItemByEmpresa(
                    conn, conndb2, todosItens, visao, mesAtual, anoAtual
            );

            List<Map<String, Object>> comparacaoOrcadoGlobal = compararOrcadoComProjetadoPorItemByEmpresa(
                    conn, conndb2, todosItens, visao, mesAtual, anoAtual
            );

            // Usar LinkedHashMap para manter a ordem de inserção
            for (Map<String, Object> comparacaoRealizado : comparacaoRealizadoGlobal) {
                Double diferencaRealizado = (Double) comparacaoRealizado.get("diferenca");
                Double percentualRealizado = (Double) comparacaoRealizado.get("percentual");

                boolean passouLimiteRealizado = diferencaRealizado != null && percentualRealizado != null
                        && (diferencaRealizado > mi || Math.abs(percentualRealizado) > 5.0);

                if (passouLimiteRealizado) {
                    String itemUpe = comparacaoRealizado.get("itemUpe").toString();
                    if (!itensUpeAdicionados.contains(itemUpe)) {
                        empresasFiltradasPorItemUpe.put(itemUpe, empresaDAO.getEmpresaByItemUpe(conn, itemUpe));
                        itensUpeAdicionados.add(itemUpe);
                    }
                    comparacoesRealizadoPorEmpresa.put(itemUpe, comparacaoRealizado);
                }
            }

            for (Map<String, Object> comparacaoOrcado : comparacaoOrcadoGlobal) {
                Double diferencaOrcado = (Double) comparacaoOrcado.get("diferenca");
                Double percentualOrcado = (Double) comparacaoOrcado.get("percentual");

                boolean passouLimiteOrcado = diferencaOrcado != null && percentualOrcado != null
                        && (diferencaOrcado > mi || Math.abs(percentualOrcado) > 5.0);

                if (passouLimiteOrcado) {
                    String itemUpe = comparacaoOrcado.get("itemUpe").toString();
                    if (!itensUpeAdicionados.contains(itemUpe)) {
                        empresasFiltradasPorItemUpe.put(itemUpe, empresaDAO.getEmpresaByItemUpe(conn, itemUpe));
                        itensUpeAdicionados.add(itemUpe);
                    }
                    comparacoesOrcadoPorEmpresa.put(itemUpe, comparacaoOrcado);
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

            JustificativaMesAtualUpe justificativaEncontrada = listaJustificativas.stream()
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

            empresas.add(empresaMap);
        }

        // Grupos e Itens (baseados na dependência 9510)
        int dependencia = 9510;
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

        List<JustificativaMesAtual> listaJustificativasItens = obterJustificativasPorDependencia(dependencia, listaItens);

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoMensalRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoMensalOrcado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            List<Map<String, Object>> comparacaoMensalRealizadoGlobal = compararRealizadosPorItemByDependencia(conn, conndb2, dependencia,
                    listaItens, mesAtual, anoAtual);
            List<Map<String, Object>> comparacaoMensalOrcadoGlobal = compararOrcadoComProjetadoPorItemByDependencia(conn, conndb2, dependencia, listaItens, mesAtual, anoAtual);

            ItemDAO itemDAO = new ItemDAO();

            for (Map<String, Object> comparacaoRealizado : comparacaoMensalRealizadoGlobal) {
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
                    comparacaoMensalRealizado.put(idItem, comparacaoRealizado);
                }
            }

                for (Map<String, Object> comparacaoOrcado : comparacaoMensalOrcadoGlobal) {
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
                        comparacaoMensalOrcado.put(idItem, comparacaoOrcado);
                    }
                }
                }catch (SQLException e) {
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
                Map<Integer, JustificativaMesAtual> justificativasPorItem = new HashMap<>();
                for (JustificativaMesAtual justificativa : listaJustificativasItens) {
                    justificativasPorItem.put(justificativa.getItem().getIdItem(), justificativa);
                }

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
//                    JustificativaMesAtual justificativaEncontrada = listaJustificativasItens.stream()
//                            .filter(j -> Objects.equals(j.getItem().getIdItem(), item.getIdItem()))
//                            .findFirst()
//                            .orElse(null);
                            JustificativaMesAtual justificativaEncontrada = justificativasPorItem.get(item.getIdItem());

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
                            itemMap.put("comparacaoRealizado", comparacaoMensalRealizado.get(item.getIdItem()));
                            itemMap.put("comparacaoOrcado", comparacaoMensalOrcado.get(item.getIdItem()));

                            itens.add(itemMap);
                        }
                    }

                    grupoMap.put("itens", itens);
                    grupos.add(grupoMap);
                }

                String nomeMesAtual = hoje.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));

                String chaveMesAnoAtual = nomeMesAtual.substring(0, 1).toUpperCase() + nomeMesAtual.substring(1) + " de " + anoAtual;

                Map<String, Object> resultadoFinal = new HashMap<>();
                Map<String, Object> dadosMesAtual = new HashMap<>();
                dadosMesAtual.put("empresas", empresas);
                dadosMesAtual.put("grupos", grupos);

                resultadoFinal.put(chaveMesAnoAtual, dadosMesAtual);

// Serialização
                SerializationUtil serializationUtil = new SerializationUtil();
                serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
                jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);

                return jsonString;
            }
//------------------------------------------ parte por dependencia ----------------------------------------------------------------------

// o nome do metodo ta realizados mas pega projetado tbm ok   
public static List<Map<String, Object>> compararRealizadosPorItemByDependencia(
            Connection conn, Connection conndb2, int dependencia, List<Item> itens, int mesAtual, int anoAtual) throws SQLException {

        int anoAnterior = anoAtual - 1;

        // Obter projetados do ano atual por item
        List<Projetado> projetadoAnoAtual = ProjetadoService.obterProjetadosJustificativaMesByDependencia(conn, conndb2, dependencia, itens, mesAtual, anoAtual);

        // Obter realizados do ano anterior por item
        List<Realizado> realizadosAnoAnterior = RealizadoService.obterRealizadosJustificativaMesByDependencia(conn, conndb2, dependencia, mesAtual, anoAnterior);

        // Mapear valores projetados por ID do item
        Map<Integer, Double> mapaProjetadoAtual = new HashMap<>();
        for (Projetado p : projetadoAnoAtual) {
            int idItem = p.getItem().getIdItem();
            mapaProjetadoAtual.merge(idItem, p.getValor(), Double::sum);
        }

        // Mapear valores realizados por ID do item
        Map<Integer, Double> mapaRealizadoAnterior = new HashMap<>();
        for (Realizado r : realizadosAnoAnterior) {
            int idItem = r.getItem().getIdItem();
            mapaRealizadoAnterior.merge(idItem, r.getValor(), Double::sum);
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Item item : itens) {
            int idItem = item.getIdItem();
            double valorAtual = mapaProjetadoAtual.getOrDefault(idItem, 0.0);
            double valorAnterior = mapaRealizadoAnterior.getOrDefault(idItem, 0.0);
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

    //  ok
    public static List<Map<String, Object>> compararOrcadoComProjetadoPorItemByDependencia(
            Connection conn, Connection conndb2, int dependencia, List<Item> itens, int mesAtual, int anoAtual) throws SQLException {

        // Obter dados projetados e orçados
        List<Projetado> projetados = ProjetadoService.obterProjetadosJustificativaMesByDependencia(conn, conndb2, dependencia, itens, mesAtual, anoAtual);
        List<Orcado> orcados = OrcadoService.obterOrcadosJustificativaMesByDependencia(conn, conndb2, dependencia, mesAtual, anoAtual);

        // Mapear valores projetados por ID do item
        Map<Integer, Double> mapaProjetado = new HashMap<>();
        for (Projetado p : projetados) {
            int idItem = p.getItem().getIdItem();
            mapaProjetado.merge(idItem, p.getValor(), Double::sum);
        }

        // Mapear valores orçados por ID do item
        Map<Integer, Double> mapaOrcado = new HashMap<>();
        for (Orcado o : orcados) {
            int idItem = o.getItem().getIdItem();
            mapaOrcado.merge(idItem, o.getValor(), Double::sum);
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Item item : itens) {
            int idItem = item.getIdItem();
            double valorProjetado = mapaProjetado.getOrDefault(idItem, 0.0);
            double valorOrcado = mapaOrcado.getOrDefault(idItem, 0.0);
            double diferenca = valorOrcado - valorProjetado;
            double percentual = valorOrcado != 0 ? (diferenca / valorOrcado) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("item", item);
            resultadoItem.put("valorOrcado", valorOrcado);
            resultadoItem.put("valorRealizado", valorProjetado);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }
//------------------------------------------ parte todas dependencias ----------------------------------------------------------------------
    // o nome do metodo ta realizados mas pega projetado tbm ok

    public static List<Map<String, Object>> compararRealizadosPorAnoPorItemTodasDependencias(
            Connection conn, Connection conndb2, List<Item> itens, int mesAtual, int anoAtual) throws SQLException {

        int anoAnterior = anoAtual - 1;

        // Obter valores projetados do mes atual (todas as dependências)
        List<Projetado> projetadoAnoAtual = ProjetadoService.obterProjetadosJustificativaMesTodasDependencias(conn, conndb2, mesAtual, anoAtual);

        // Obter valores realizados do mes do anoo anterior (todas as dependências)
        List<Realizado> realizadosAnoAnterior = RealizadoService.obterRealizadosJustificativaMesTodasDependencias(conn, conndb2, mesAtual, anoAnterior);

        // Mapear valores projetados por ID do item
        Map<Integer, Double> mapaProjetado = new HashMap<>();
        for (Projetado p : projetadoAnoAtual) {
            if (p.getItem() != null) {
                int idItem = p.getItem().getIdItem();
                mapaProjetado.merge(idItem, p.getValor(), Double::sum);
            }
        }

        // Mapear valores realizados por ID do item
        Map<Integer, Double> mapaRealizado = new HashMap<>();
        for (Realizado r : realizadosAnoAnterior) {
            if (r.getItem() != null) {
                int idItem = r.getItem().getIdItem();
                mapaRealizado.merge(idItem, r.getValor(), Double::sum);
            }
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Item item : itens) {
            int idItem = item.getIdItem();
            double valorAtual = mapaProjetado.getOrDefault(idItem, 0.0);
            double valorAnterior = mapaRealizado.getOrDefault(idItem, 0.0);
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

    public static List<Map<String, Object>> compararOrcadoComProjetadoPorItemTodasDependencias(
            Connection conn, Connection conndb2, List<Item> itens, int mesAtual, int anoAtual) throws SQLException {

        // Obter dados projetados e orçados de todas as dependências
        List<Projetado> projetados = ProjetadoService.obterProjetadosJustificativaMesTodasDependencias(conn, conndb2, mesAtual, anoAtual);
        List<Orcado> orcados = OrcadoService.obterOrcadosJustificativaMesTodasDependencias(conn, conndb2, mesAtual, anoAtual);

        // Mapear valores projetados por ID do item
        Map<Integer, Double> mapaProjetado = new HashMap<>();
        for (Projetado p : projetados) {
            if (p.getItem() != null) {
                int idItem = p.getItem().getIdItem();
                mapaProjetado.merge(idItem, p.getValor(), Double::sum);
            }
        }

        // Mapear valores orçados por ID do item
        Map<Integer, Double> mapaOrcado = new HashMap<>();
        for (Orcado o : orcados) {
            if (o.getItem() != null) {
                int idItem = o.getItem().getIdItem();
                mapaOrcado.merge(idItem, o.getValor(), Double::sum);
            }
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Item item : itens) {
            int idItem = item.getIdItem();
            double valorProjetado = mapaProjetado.getOrDefault(idItem, 0.0);
            double valorOrcado = mapaOrcado.getOrDefault(idItem, 0.0);
            double diferenca = valorOrcado - valorProjetado;
            double percentual = valorOrcado != 0 ? (diferenca / valorOrcado) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("item", item);
            resultadoItem.put("valorOrcado", valorOrcado);
            resultadoItem.put("valorRealizado", valorProjetado);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

//--------------------------------------------------- parte  UPE ----------------------------------------------------------------------
    public static List<ProjetadoUpe> getProjetadosJustificativaMesByEmpresa(Connection conn, List<String> itensUpe, String visao, int mesProjetado, int anoProjetado) {

        ProjetadoUpeDAO dao = new ProjetadoUpeDAO();
        List<ProjetadoUpe> todosProjetados = new ArrayList<>();

        for (String itemUpe : itensUpe) {
            List<ProjetadoUpe> projetados = dao.getProjetadosJustificativaMesByEmpresa(conn, itemUpe, visao, mesProjetado, anoProjetado);
            todosProjetados.addAll(projetados);
        }

        return todosProjetados;
    }

    public static List<RealizadoUpe> getRealizadosJustificativaMesByEmpresa(Connection conn, Connection conndb2, List<String> itensUpe, int mesRealizado, int anoRealizado) {

        RealizadoUpeDAO dao = new RealizadoUpeDAO();
        List<RealizadoUpe> todosRealizados = new ArrayList<>();

        for (String itemUpe : itensUpe) {
            List<RealizadoUpe> realizados = dao.getRealizadosJustificativaMesByEmpresa(conn, conndb2, itemUpe, mesRealizado, anoRealizado);
            todosRealizados.addAll(realizados);
        }

        return todosRealizados;
    }

    public static List<OrcadoUpe> getOrcadosJustificativaMesByEmpresa(Connection conn, Connection conndb2, List<String> itensUpe, int mesOrcado, int anoOrcado) throws SQLException {

        OrcadoUpeDAO dao = new OrcadoUpeDAO();
        List<OrcadoUpe> todosOrcados = new ArrayList<>();

        for (String itemUpe : itensUpe) {
            List<OrcadoUpe> orcados = dao.getOrcadosJustificativaMesByEmpresa(conn, conndb2, itemUpe, mesOrcado, anoOrcado);
            todosOrcados.addAll(orcados);
        }

        return todosOrcados;
    }

// o nome do metodo ta realizados mas pega projetado tbm
    public static List<Map<String, Object>> compararRealizadosPorAnoPorItemByEmpresa(
            Connection conn, Connection conndb2, List<String> itensUpe, String visao, int mesAtual, int anoAtual) throws SQLException {

        int anoAnterior = anoAtual - 1;

        // Usar os métodos que recebem lista de itensUpe
        List<ProjetadoUpe> projetadosAnoAtual = getProjetadosJustificativaMesByEmpresa(conn, itensUpe, visao, mesAtual, anoAtual);
        List<RealizadoUpe> realizadosAnoAnterior = getRealizadosJustificativaMesByEmpresa(conn, conndb2, itensUpe, mesAtual, anoAnterior);

        // Mapear valores projetados por itemUpe
        Map<String, Double> mapaProjetado = new HashMap<>();
        for (ProjetadoUpe p : projetadosAnoAtual) {
            String nomeItem = p.getEmpresa().getItemUpe();
            mapaProjetado.merge(nomeItem, p.getValor(), Double::sum);
        }

        // Mapear valores realizados por itemUpe
        Map<String, Double> mapaRealizado = new HashMap<>();
        for (RealizadoUpe r : realizadosAnoAnterior) {
            String nomeItem = r.getEmpresa().getItemUpe();
            mapaRealizado.merge(nomeItem, r.getValor(), Double::sum);
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (String itemUpe : itensUpe) {
            double valorAtual = mapaProjetado.getOrDefault(itemUpe, 0.0);
            double valorAnterior = mapaRealizado.getOrDefault(itemUpe, 0.0);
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

    public static List<Map<String, Object>> compararOrcadoComProjetadoPorItemByEmpresa(
            Connection conn, Connection conndb2, List<String> itensUpe, String visao, int mesAtual, int anoAtual) throws SQLException {

        // Obter dados projetados e orçados por itemUpe
        List<ProjetadoUpe> projetados = getProjetadosJustificativaMesByEmpresa(conn, itensUpe, visao, mesAtual, anoAtual);
        List<OrcadoUpe> orcados = getOrcadosJustificativaMesByEmpresa(conn, conndb2, itensUpe, mesAtual, anoAtual);

        // Mapear valores projetados por itemUpe
        Map<String, Double> mapaProjetado = new HashMap<>();
        for (ProjetadoUpe p : projetados) {
            String nomeItem = p.getEmpresa().getItemUpe();
            mapaProjetado.merge(nomeItem, p.getValor(), Double::sum);
        }

        // Mapear valores orçados por itemUpe
        Map<String, Double> mapaOrcado = new HashMap<>();
        for (OrcadoUpe o : orcados) {
            String nomeItem = o.getEmpresa().getItemUpe();
            mapaOrcado.merge(nomeItem, o.getValor(), Double::sum);
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (String itemUpe : itensUpe) {
            double valorProjetado = mapaProjetado.getOrDefault(itemUpe, 0.0);
            double valorOrcado = mapaOrcado.getOrDefault(itemUpe, 0.0);
            double diferenca = valorOrcado - valorProjetado;
            double percentual = valorOrcado != 0 ? (diferenca / valorOrcado) * 100 : 0;

            Map<String, Object> resultadoItem = new HashMap<>();
            resultadoItem.put("itemUpe", itemUpe);
            resultadoItem.put("valorOrcado", valorOrcado);
            resultadoItem.put("valorRealizado", valorProjetado);
            resultadoItem.put("diferenca", diferenca);
            resultadoItem.put("percentual", percentual);

            comparacoes.add(resultadoItem);
        }

        return comparacoes;
    }

//    -----------------------------------------------------------------------------------------------------------------------------
    public static void adicionarJustificativaMesAtual(JustificativaMesAtual justificativa) throws SQLException {
        JustificativaMesAtualDAO dao = new JustificativaMesAtualDAO();
        System.out.println("adicionarJustificativaMesAtual - service");
        dao.addJustificativaMes(justificativa);
    }

    public static void adicionarJustificativaMesAtualUpe(JustificativaMesAtualUpe justificativa) {
        JustificativaMesAtualUpeDAO dao = new JustificativaMesAtualUpeDAO();
        dao.addJustificativaMes(justificativa);
    }

    public static void atualizarJustificativaMesAtual(JustificativaMesAtual justificativa) throws SQLException {
        JustificativaMesAtualDAO dao = new JustificativaMesAtualDAO();
        dao.updateJustificativaMes(justificativa);
    }

    public static void atualizarJustificativaMesAtualUpe(JustificativaMesAtualUpe justificativa) throws SQLException {
        JustificativaMesAtualUpeDAO dao = new JustificativaMesAtualUpeDAO();
        dao.updateJustificativaMes(justificativa);
    }

    public static List<JustificativaMesAtual> obterJustificativasPorDependencia(int dependencia, List<Item> itens) {
        JustificativaMesAtualDAO dao = new JustificativaMesAtualDAO();
        List<JustificativaMesAtual> listaSemStatusEnvio = dao.getJustificativasByDependencia(dependencia, itens);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static List<JustificativaMesAtual> obterTodasJustificativas() {
        JustificativaMesAtualDAO dao = new JustificativaMesAtualDAO();
        List<JustificativaMesAtual> listaSemStatusEnvio = dao.getAllJustificativasMes();
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static List<JustificativaMesAtualUpe> obterJustificativasGerencial(List<String> itens) {
        JustificativaMesAtualUpeDAO dao = new JustificativaMesAtualUpeDAO();
        List<JustificativaMesAtualUpe> listaSemStatusEnvio = dao.getJustificativasGerencial(itens);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static boolean verificarJustificativasNoPeriodo(List<JustificativaMesAtual> justificativas) {
        LocalDateTime agora = LocalDateTime.now();

        // Início: dia 01 do mês atual às 00:00
        LocalDateTime inicioPeriodo = LocalDateTime.of(agora.getYear(), agora.getMonth(), 1, 0, 0);

        // Fim: dia 01 do mês + 1 às 00:00
        LocalDateTime fimPeriodo = inicioPeriodo.plusMonths(1);

        for (JustificativaMesAtual justificativa : justificativas) {
            LocalDateTime data = justificativa.getDataHoraPreenchimento();
            if ((data.isEqual(inicioPeriodo) || data.isAfter(inicioPeriodo))
                    && data.isBefore(fimPeriodo)) {
                return true;
            }
        }

        return false;
    }

    public static boolean verificarJustificativasNoPeriodoUpe(List<JustificativaMesAtualUpe> justificativas) {
        LocalDateTime agora = LocalDateTime.now();

        // Início: dia 01 do mês atual às 00:00
        LocalDateTime inicioPeriodo = LocalDateTime.of(agora.getYear(), agora.getMonth(), 1, 0, 0);

        // Fim: dia 01 do mês + 1 às 00:00
        LocalDateTime fimPeriodo = inicioPeriodo.plusMonths(1);

        for (JustificativaMesAtualUpe justificativa : justificativas) {
            LocalDateTime data = justificativa.getDataHoraPreenchimento();
            if ((data.isEqual(inicioPeriodo) || data.isAfter(inicioPeriodo))
                    && data.isBefore(fimPeriodo)) {
                return true;
            }
        }

        return false;
    }

}
