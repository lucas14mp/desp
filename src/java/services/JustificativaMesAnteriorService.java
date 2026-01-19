/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import models.JustificativaMesAnterior;
import dao.JustificativaMesAnteriorDAO;
import dao.JustificativaMesAnteriorUpeDAO;
import models.JustificativaMesAnteriorUpe;
import models.Orcado;
import models.OrcadoUpe;
import java.util.Collections;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.Date;
import models.RealizadoUpe;
import models.Empresa;
import com.fasterxml.jackson.core.JsonProcessingException;
import conexao.Conexao;
import dao.EmpresaDAO;
import dao.ItemDAO;
import dao.OrcadoUpeDAO;
import dao.RealizadoUpeDAO;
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
import models.Realizado;
import utilities.SerializationUtil;
import java.sql.Connection;
import java.time.format.TextStyle;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.Locale;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.stream.Collectors;

/**
 *
 * @author T1092408
 */
public class JustificativaMesAnteriorService {

    public static void salvarJustificativas(List<JustificativaMesAnterior> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();
            justificativas.forEach(j -> j.setDataHoraPreenchimento(dataHoraPreenchimento));

            // Calcula o primeiro dia do mês anterior
            LocalDate primeiroDiaMesAnterior = LocalDate.now().minusMonths(1).withDayOfMonth(1);
            Date dataJustificativa = java.sql.Date.valueOf(primeiroDiaMesAnterior);

            for (JustificativaMesAnterior justificativa : justificativas) {
                justificativa.setDataJustificativa(dataJustificativa);
                adicionarJustificativaMesAnterior(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaMesAnteriorService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void salvarJustificativasUpe(List<JustificativaMesAnteriorUpe> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();
            justificativas.forEach(j -> j.setDataHoraPreenchimento(dataHoraPreenchimento));

            // Calcula o primeiro dia do mês anterior
            LocalDate primeiroDiaMesAnterior = LocalDate.now().minusMonths(1).withDayOfMonth(1);
            Date dataJustificativa = java.sql.Date.valueOf(primeiroDiaMesAnterior);

            for (JustificativaMesAnteriorUpe justificativa : justificativas) {
                justificativa.setDataJustificativa(dataJustificativa);
                adicionarJustificativaMesAnteriorUpe(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaMesAnteriorService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarJustificativas(List<JustificativaMesAnterior> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaMesAnterior justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                atualizarJustificativaMesAnterior(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaMesAnteriorService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarJustificativasUpe(List<JustificativaMesAnteriorUpe> justificativas)
            throws SQLException, ParseException {

        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (JustificativaMesAnteriorUpe justificativa : justificativas) {
                justificativa.setDataHoraPreenchimento(dataHoraPreenchimento);

                atualizarJustificativaMesAnteriorUpe(justificativa);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(JustificativaMesAnteriorService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static String obterJustificativaMesAnteriorPorDependencia(int dependencia) throws SQLException, JsonProcessingException {

        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();
        LocalDate mesAnteriorData = hoje.minusMonths(1);

        List<Item> listaItens = ItemService.obterItensPorDependencia(dependencia);
        List<GrupoItem> listaGruposItem = GrupoItemService.obterGrupoItensPorDependencia(dependencia);
        List<JustificativaMesAnterior> listaJustificativas = obterJustificativasPorDependencia(dependencia, listaItens);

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
                    mesAtual, anoAtual);
//                PARTE 2 ()
            List<Map<String, Object>> comparacaoMensalOrcadoGlobal = compararOrcadoComRealizadoPorItemByDependencia(conn, conndb2, dependencia, mesAtual, anoAtual);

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
                    JustificativaMesAnterior justificativaEncontrada = listaJustificativas.stream()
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

        String nomeMesAnterior = mesAnteriorData.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
        int anoMesAnterior = mesAnteriorData.getYear();

        String chaveMesAnoAnterior = nomeMesAnterior.substring(0, 1).toUpperCase() + nomeMesAnterior.substring(1) + " de " + anoMesAnterior;

        Map<String, Object> resultadoFinal = new HashMap<>();
        resultadoFinal.put(chaveMesAnoAnterior, grupos);

        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);

        System.out.println("jsonString no service: " +jsonString);

        return jsonString;
    }

    public static String obterJustificativaMesAnteriorTodasDependencias() throws SQLException, JsonProcessingException {

        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();
        LocalDate mesAnteriorData = hoje.minusMonths(1);
        // Busca todos os dados de uma vez
        List<Item> todosItens = ItemService.obterTodosItens();
        List<GrupoItem> todosGruposItem = GrupoItemService.obterTodosGrupos();
        List<JustificativaMesAnterior> listaJustificativas = obterTodasJustificativas();

        List<Map<String, Object>> gruposLista = new ArrayList<>();

        double mi = 500000.0;

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacoesRealizadoPorItem = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacoesOrcadoPorItem = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

// Agrupamentos
        Map<Integer, List<JustificativaMesAnterior>> justificativasPorDependencia = listaJustificativas.stream()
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

                List<Map<String, Object>> comparacaoMensalRealizadoGlobal = compararRealizadosPorAnoPorItemTodasDependencias(conn, conndb2, mesAtual, anoAtual);
//                PARTE 2 () Connection conn, Connection conndb2, List<Item> itens, int mesAtual, int anoAtual)

                List<Map<String, Object>> comparacaoMensalOrcadoGlobal = compararOrcadoComRealizadoPorItemTodasDependencias(conn, conndb2, mesAtual, anoAtual);

                for (Map<String, Object> comparacaoRealizado : comparacaoMensalRealizadoGlobal) {

                    Item item = (Item) comparacaoRealizado.get("item");

                    if (item == null) {
                        System.out.println("Item veio null na comparação: " + comparacaoRealizado);
                        continue; // pula para o próximo item
                    }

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
                        comparacoesOrcadoPorItem.put(idItem, comparacaoOrcado);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }

// Agora filtra os grupos com base nos itens válidos
        for (GrupoItem grupo : todosGruposItem) {
            int dependencia = grupo.getDependencia().getPrefixo();
            List<Item> itensValidos = itensFiltradosPorDependencia.getOrDefault(dependencia, Collections.emptyList());

            boolean grupoTemItens = itensValidos.stream()
                    .filter(Objects::nonNull) // ignora itens nulos
                    .filter(item -> item.getGrupoItem() != null) // ignora itens com grupo nulo
                    .anyMatch(item -> Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo()));

            if (grupoTemItens) {
                gruposFiltradosPorDependencia.computeIfAbsent(dependencia, k -> new ArrayList<>()).add(grupo);
            }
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
                    if (item != null && item.getGrupoItem() != null && Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo())) {
                        Map<String, Object> itemMap = new HashMap<>();
                        itemMap.put("numeroItem", item.getIdItem());
                        itemMap.put("nomeItem", item.getNomeItem());

                        Map<String, Object> justificativaMap = new HashMap<>();

                        JustificativaMesAnterior justificativaEncontrada = listaJustificativas.stream()
                                .filter(j -> Objects.equals(j.getItem().getIdItem(), item.getIdItem()))
                                .findFirst()
                                .orElse(null);

                        System.out.println("CHEGOU AQUI NA JUST");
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
                }// acaba aqui
                grupoMap.put("itens", itens);
                gruposLista.add(grupoMap);
            }
        }

        // Serialização com padrão de data
        SerializationUtil serializationUtil = new SerializationUtil();

        serializationUtil.getObjectMapper()
                .setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));

        String nomeMesAnterior = mesAnteriorData.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
        int anoMesAnterior = mesAnteriorData.getYear();

        String chaveMesAnoAnterior = nomeMesAnterior.substring(0, 1).toUpperCase() + nomeMesAnterior.substring(1) + " de " + anoMesAnterior;

        Map<String, Object> resultadoFinal = new HashMap<>();

        resultadoFinal.put(chaveMesAnoAnterior, gruposLista);

        String jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);

        System.out.println("jsonString no service: " +jsonString);

        return jsonString;
    }

    public static String obterJustificativaMesAnteriorGerencial() throws SQLException, JsonProcessingException {

        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();
        LocalDate mesAnteriorData = hoje.minusMonths(1);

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

        List<JustificativaMesAnteriorUpe> listaJustificativas = obterJustificativasGerencial(todosItens);

        // Etapa 1: Filtrar empresas com base nas comparações
        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            EmpresaDAO empresaDAO = new EmpresaDAO();

            List<Map<String, Object>> comparacaoRealizadoGlobal = compararRealizadosPorItemByEmpresa(conn, conndb2, todosItens, mesAtual, anoAtual);

            List<Map<String, Object>> comparacaoOrcadoGlobal = compararOrcadoComRealizadoPorItemByEmpresa(conn, conndb2, todosItens, mesAtual, anoAtual);

            for (Map<String, Object> comparacaoMensal : comparacaoRealizadoGlobal) {

                Double diferencaRealizado = (Double) comparacaoMensal.get("diferenca");
                Double percentualRealizado = (Double) comparacaoMensal.get("percentual");

                boolean passouLimiteRealizado = diferencaRealizado != null && percentualRealizado != null
                        && (diferencaRealizado > mi || Math.abs(percentualRealizado) > 5.0);

                if (passouLimiteRealizado) {
                    if (!itensUpeAdicionados.contains(comparacaoMensal.get("itemUpe").toString())) {
                        empresasFiltradasPorItemUpe.put(comparacaoMensal.get("itemUpe").toString(), empresaDAO.getEmpresaByItemUpe(conn, comparacaoMensal.get("itemUpe").toString()));
                        itensUpeAdicionados.add(comparacaoMensal.get("itemUpe").toString());
                    }
                    comparacoesRealizadoPorEmpresa.put(comparacaoMensal.get("itemUpe").toString(), comparacaoMensal);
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
            empresaMap.put("nomeEmpresa", empresa.getNomeEmpresa());
            empresaMap.put("itemUpe", empresa.getItemUpe());
            empresaMap.put("prefixo", empresa.getPrefixo());
            empresaMap.put("tipo", empresa.getTipo());

            Map<String, Object> justificativaMap = new HashMap<>();
            JustificativaMesAnteriorUpe justificativaEncontrada = listaJustificativas.stream()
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

        List<JustificativaMesAnterior> listaJustificativasItens = obterJustificativasPorDependencia(dependencia, listaItens);

        Map<Integer, List<Item>> itensFiltradosPorDependencia = new HashMap<>();
        Map<Integer, List<GrupoItem>> gruposFiltradosPorDependencia = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoMensalRealizado = new HashMap<>();
        Map<Integer, Map<String, Object>> comparacaoMensalOrcado = new HashMap<>();
        Map<Integer, Set<Integer>> idsAdicionadosPorDependencia = new HashMap<>();

        Set<Integer> idsAdicionados = idsAdicionadosPorDependencia
                .computeIfAbsent(dependencia, k -> new HashSet<>());

        try ( Connection conndb2 = Conexao.conectarDB2();  Connection conn = Conexao.conectar()) {

            List<Map<String, Object>> comparacaoMensalRealizadoGlobal = compararRealizadosPorItemByDependencia(conn, conndb2, dependencia,
                    mesAtual, anoAtual);
            List<Map<String, Object>> comparacaoMensalOrcadoGlobal = compararOrcadoComRealizadoPorItemByDependencia(conn, conndb2, dependencia, mesAtual, anoAtual);

            ItemDAO itemDAO = new ItemDAO();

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
                    JustificativaMesAnterior justificativaEncontrada = listaJustificativasItens.stream()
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
                    itemMap.put("comparacaoRealizado", comparacaoMensalRealizado.get(item.getIdItem()));
                    itemMap.put("comparacaoOrcado", comparacaoMensalOrcado.get(item.getIdItem()));

                    itens.add(itemMap);
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }
        // Data atual e mês anterior

        String nomeMesAnterior = mesAnteriorData.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
        int anoMesAnterior = mesAnteriorData.getYear();

// Capitaliza o nome do mês
        String chaveMesAnoAnterior = nomeMesAnterior.substring(0, 1).toUpperCase() + nomeMesAnterior.substring(1) + " de " + anoMesAnterior;

// Monta o JSON com a chave do mês anterior
        Map<String, Object> resultadoFinal = new HashMap<>();
        Map<String, Object> dadosMesAnterior = new HashMap<>();
        dadosMesAnterior.put("empresas", empresas);
        dadosMesAnterior.put("grupos", grupos);

        resultadoFinal.put(chaveMesAnoAnterior, dadosMesAnterior);

// Serialização
        SerializationUtil serializationUtil = new SerializationUtil();
        serializationUtil.getObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        jsonString = serializationUtil.getObjectMapper().writeValueAsString(resultadoFinal);

        System.out.println("jsonString no service: " +jsonString);

        return jsonString;
    }

//------------------------------------------ parte por dependencia ----------------------------------------------------------------------
    public static List<Map<String, Object>> compararRealizadosPorItemByDependencia(
            Connection conn, Connection conndb2, int dependencia, int mesAtual, int anoAtual) {

        // Calcular mês e ano anteriores à data atual
        int mesReferencia = mesAtual == 1 ? 12 : mesAtual - 1;
        int anoReferencia = mesAtual == 1 ? anoAtual - 1 : anoAtual;

        // Ano anterior ao ano de referência
        int anoAnterior = anoReferencia - 1;

        // Realizados do mês anterior (ano atual ou anterior, dependendo do mês)
        List<Realizado> realizadosAnoAtual = RealizadoService.obterRealizadosJustificativaMesByDependencia(
                conn, conndb2, dependencia, mesReferencia, anoReferencia);

        // Realizados do mesmo mês, mas do ano anterior
        List<Realizado> realizadosAnoAnterior = RealizadoService.obterRealizadosJustificativaMesByDependencia(
                conn, conndb2, dependencia, mesReferencia, anoAnterior);

        // Mapear valores realizados por ID do item
        Map<Integer, Double> mapaRealizadoAtual = new HashMap<>();
        Map<Integer, Item> mapaItens = new HashMap<>();
        for (Realizado r : realizadosAnoAtual) {
            int idItem = r.getItem().getIdItem();
            mapaRealizadoAtual.merge(idItem, r.getValor(), Double::sum);
            mapaItens.putIfAbsent(idItem, r.getItem());
        }

        Map<Integer, Double> mapaRealizadoAnterior = new HashMap<>();
        for (Realizado r : realizadosAnoAnterior) {
            int idItem = r.getItem().getIdItem();
            mapaRealizadoAnterior.merge(idItem, r.getValor(), Double::sum);
            mapaItens.putIfAbsent(idItem, r.getItem());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<Integer, Item> entry : mapaItens.entrySet()) {
            int idItem = entry.getKey();
            Item item = entry.getValue();

            double valorAtual = mapaRealizadoAtual.getOrDefault(idItem, 0.0);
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

    public static List<Map<String, Object>> compararOrcadoComRealizadoPorItemByDependencia(
            Connection conn, Connection conndb2, int dependencia, int mesAtual, int anoAtual) throws SQLException {

        // Calcular mês e ano anteriores à data atual
        int mesAnterior = mesAtual == 1 ? 12 : mesAtual - 1;
        int anoMesAnterior = mesAtual == 1 ? anoAtual - 1 : anoAtual;

        // Obter dados realizados e orçados
        List<Realizado> realizados = RealizadoService.obterRealizadosJustificativaMesByDependencia(conn, conndb2, dependencia, mesAnterior, anoMesAnterior);
        List<Orcado> orcados = OrcadoService.obterOrcadosJustificativaMesByDependencia(conn, conndb2, dependencia, mesAnterior, anoMesAnterior);

        // Mapear valores realizados por ID do item
        Map<Integer, Double> mapaRealizado = new HashMap<>();
        Map<Integer, Item> mapaItens = new HashMap<>();
        for (Realizado r : realizados) {
            int idItem = r.getItem().getIdItem();
            mapaRealizado.merge(idItem, r.getValor(), Double::sum);
            mapaItens.putIfAbsent(idItem, r.getItem());
        }

        // Mapear valores orçados por ID do item
        Map<Integer, Double> mapaOrcado = new HashMap<>();
        for (Orcado o : orcados) {
            int idItem = o.getItem().getIdItem();
            mapaOrcado.merge(idItem, o.getValor(), Double::sum);
            mapaItens.putIfAbsent(idItem, o.getItem());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<Integer, Item> entry : mapaItens.entrySet()) {
            int idItem = entry.getKey();
            Item item = entry.getValue();

            double valorRealizado = mapaRealizado.getOrDefault(idItem, 0.0);
            double valorOrcado = mapaOrcado.getOrDefault(idItem, 0.0);
            double diferenca = valorOrcado - valorRealizado;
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
    public static List<Map<String, Object>> compararRealizadosPorAnoPorItemTodasDependencias(
            Connection conn, Connection conndb2, int mesAtual, int anoAtual) {

        // Calcular mês e ano anteriores à data atual
        int mesReferencia = mesAtual == 1 ? 12 : mesAtual - 1;
        int anoReferencia = mesAtual == 1 ? anoAtual - 1 : anoAtual;

        // Ano anterior ao ano de referência
        int anoAnterior = anoReferencia - 1;

        List<Realizado> realizadosAnoAtual = RealizadoService.obterRealizadosJustificativaMesTodasDependencias(
                conn, conndb2, mesReferencia, anoReferencia);

        List<Realizado> realizadosAnoAnterior = RealizadoService.obterRealizadosJustificativaMesTodasDependencias(
                conn, conndb2, mesReferencia, anoAnterior);

        // Mapear valores realizados por ID do item
        Map<Integer, Double> mapaAtual = new HashMap<>();
        Map<Integer, Item> mapaItens = new HashMap<>();
        for (Realizado r : realizadosAnoAtual) {
            int idItem = r.getItem().getIdItem();
            mapaAtual.merge(idItem, r.getValor(), Double::sum);
            mapaItens.putIfAbsent(idItem, r.getItem());
        }

        Map<Integer, Double> mapaAnterior = new HashMap<>();
        for (Realizado r : realizadosAnoAnterior) {
            int idItem = r.getItem().getIdItem();
            mapaAnterior.merge(idItem, r.getValor(), Double::sum);
            mapaItens.putIfAbsent(idItem, r.getItem());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<Integer, Item> entry : mapaItens.entrySet()) {
            int idItem = entry.getKey();
            Item item = entry.getValue();

            double valorAtual = mapaAtual.getOrDefault(idItem, 0.0);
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

    public static List<Map<String, Object>> compararOrcadoComRealizadoPorItemTodasDependencias(
            Connection conn, Connection conndb2, int mesAtual, int anoAtual) throws SQLException {

        // Calcular mês e ano anteriores à data atual
        int mesAnterior = mesAtual == 1 ? 12 : mesAtual - 1;
        int anoMesAnterior = mesAtual == 1 ? anoAtual - 1 : anoAtual;

        List<Realizado> realizados = RealizadoService.obterRealizadosJustificativaMesTodasDependencias(conn, conndb2, mesAnterior, anoMesAnterior);
        List<Orcado> orcados = OrcadoService.obterOrcadosJustificativaMesTodasDependencias(conn, conndb2, mesAnterior, anoMesAnterior);

        // Mapear valores realizados por ID do item
        Map<Integer, Double> mapaRealizado = new HashMap<>();
        Map<Integer, Item> mapaItens = new HashMap<>();
        for (Realizado r : realizados) {
            int idItem = r.getItem().getIdItem();
            mapaRealizado.merge(idItem, r.getValor(), Double::sum);
            mapaItens.putIfAbsent(idItem, r.getItem());
        }

        // Mapear valores orçados por ID do item
        Map<Integer, Double> mapaOrcado = new HashMap<>();
        for (Orcado o : orcados) {
            int idItem = o.getItem().getIdItem();
            mapaOrcado.merge(idItem, o.getValor(), Double::sum);
            mapaItens.putIfAbsent(idItem, o.getItem());
        }

        // Lista de comparações por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();

        for (Map.Entry<Integer, Item> entry : mapaItens.entrySet()) {
            int idItem = entry.getKey();
            Item item = entry.getValue();

            double valorRealizado = mapaRealizado.getOrDefault(idItem, 0.0);
            double valorOrcado = mapaOrcado.getOrDefault(idItem, 0.0);
            double diferenca = valorOrcado - valorRealizado;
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

    public static List<Map<String, Object>> compararRealizadosPorItemByEmpresa(
            Connection conn, Connection conndb2, List<String> itensUpe, int mesAtual, int anoAtual) throws SQLException {

        // Calcular mês e ano de referência (mês anterior ao atual)
        int mesReferencia = mesAtual == 1 ? 12 : mesAtual - 1;
        int anoReferencia = mesAtual == 1 ? anoAtual - 1 : anoAtual;

        // Ano anterior ao ano de referência
        int anoAnterior = anoReferencia - 1;

        // Obter realizados do mês anterior (ano atual ou anterior, dependendo do mês)
        List<RealizadoUpe> realizadosAnoAtual = getRealizadosJustificativaMesByEmpresa(conn, conndb2, itensUpe, mesReferencia, anoReferencia);

        // Obter realizados do mesmo mês, mas do ano anterior
        List<RealizadoUpe> realizadosAnoAnterior = getRealizadosJustificativaMesByEmpresa(conn, conndb2, itensUpe, mesReferencia, anoAnterior);

        // Mapear valores por itemUpe
        Map<String, Double> mapaAtual = new HashMap<>();
        for (RealizadoUpe r : realizadosAnoAtual) {
            String item = r.getEmpresa().getItemUpe();
            mapaAtual.merge(item, r.getValor(), Double::sum);
        }

        Map<String, Double> mapaAnterior = new HashMap<>();
        for (RealizadoUpe r : realizadosAnoAnterior) {
            String item = r.getEmpresa().getItemUpe();
            mapaAnterior.merge(item, r.getValor(), Double::sum);
        }

        // Comparar por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();
        for (String itemUpe : itensUpe) {
            double valorAtual = mapaAtual.getOrDefault(itemUpe, 0.0);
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

    public static List<Map<String, Object>> compararOrcadoComRealizadoPorItemByEmpresa(
            Connection conn, Connection conndb2, List<String> itensUpe, int mesAtual, int anoAtual) throws SQLException {

        // Calcular mês e ano anteriores à data atual
        int mesAnterior = mesAtual == 1 ? 12 : mesAtual - 1;
        int anoMesAnterior = mesAtual == 1 ? anoAtual - 1 : anoAtual;

        // Obter realizados do mês anterior (ano atual ou anterior, dependendo do mês)
        List<RealizadoUpe> realizados = getRealizadosJustificativaMesByEmpresa(conn, conndb2, itensUpe, mesAnterior, anoMesAnterior);

        // Obter orçados do mesmo mês, mas do ano anterior
        List<OrcadoUpe> orcados = getOrcadosJustificativaMesByEmpresa(conn, conndb2, itensUpe, mesAnterior, anoMesAnterior);

        // Mapear valores por itemUpe
        Map<String, Double> mapaRealizado = new HashMap<>();
        for (RealizadoUpe r : realizados) {
            String item = r.getEmpresa().getItemUpe();
            mapaRealizado.merge(item, r.getValor(), Double::sum);
        }

        Map<String, Double> mapaOrcado = new HashMap<>();
        for (OrcadoUpe o : orcados) {
            String item = o.getEmpresa().getItemUpe();
            mapaOrcado.merge(item, o.getValor(), Double::sum);
        }

        // Comparar por item
        List<Map<String, Object>> comparacoes = new ArrayList<>();
        for (String itemUpe : itensUpe) {
            double valorOrcado = mapaOrcado.getOrDefault(itemUpe, 0.0);
            double valorRealizado = mapaRealizado.getOrDefault(itemUpe, 0.0);
            double diferenca = valorOrcado - valorRealizado;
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
    public static void adicionarJustificativaMesAnterior(JustificativaMesAnterior justificativa) throws SQLException {
        JustificativaMesAnteriorDAO dao = new JustificativaMesAnteriorDAO();
        dao.addJustificativaMes(justificativa);
    }

    public static void adicionarJustificativaMesAnteriorUpe(JustificativaMesAnteriorUpe justificativa) {
        JustificativaMesAnteriorUpeDAO dao = new JustificativaMesAnteriorUpeDAO();
        dao.addJustificativaMes(justificativa);
    }

    public static void atualizarJustificativaMesAnterior(JustificativaMesAnterior justificativa) throws SQLException {
        JustificativaMesAnteriorDAO dao = new JustificativaMesAnteriorDAO();
        dao.updateJustificativaMes(justificativa);
    }

    public static void atualizarJustificativaMesAnteriorUpe(JustificativaMesAnteriorUpe justificativa) throws SQLException {
        JustificativaMesAnteriorUpeDAO dao = new JustificativaMesAnteriorUpeDAO();
        dao.updateJustificativaMes(justificativa);
    }

    public static List<JustificativaMesAnterior> obterJustificativasPorDependencia(int dependencia, List<Item> itens) {
        JustificativaMesAnteriorDAO dao = new JustificativaMesAnteriorDAO();
        List<JustificativaMesAnterior> listaSemStatusEnvio = dao.getJustificativasByDependencia(dependencia, itens);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static List<JustificativaMesAnterior> obterTodasJustificativas() {
        JustificativaMesAnteriorDAO dao = new JustificativaMesAnteriorDAO();
        List<JustificativaMesAnterior> listaSemStatusEnvio = dao.getAllJustificativasMes();
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static List<JustificativaMesAnteriorUpe> obterJustificativasGerencial(List<String> itens) {
        JustificativaMesAnteriorUpeDAO dao = new JustificativaMesAnteriorUpeDAO();
        List<JustificativaMesAnteriorUpe> listaSemStatusEnvio = dao.getJustificativasGerencial(itens);
        return dao.verificarJustificativas(listaSemStatusEnvio);
    }

    public static boolean verificarJustificativasNoPeriodo(List<JustificativaMesAnterior> justificativas) {
        LocalDateTime agora = LocalDateTime.now();

        // Início: dia 01 do mês atual às 00:00
        LocalDateTime inicioPeriodo = LocalDateTime.of(agora.getYear(), agora.getMonth(), 1, 0, 0);

        // Fim: dia 01 do mês + 1 às 00:00
        LocalDateTime fimPeriodo = inicioPeriodo.plusMonths(1);

        for (JustificativaMesAnterior justificativa : justificativas) {
            LocalDateTime data = justificativa.getDataHoraPreenchimento();
            if ((data.isEqual(inicioPeriodo) || data.isAfter(inicioPeriodo))
                    && data.isBefore(fimPeriodo)) {
                return true;
            }
        }

        return false;
    }

    public static boolean verificarJustificativasNoPeriodoUpe(List<JustificativaMesAnteriorUpe> justificativas) {
        LocalDateTime agora = LocalDateTime.now();

        // Início: dia 01 do mês atual às 00:00
        LocalDateTime inicioPeriodo = LocalDateTime.of(agora.getYear(), agora.getMonth(), 1, 0, 0);

        // Fim: dia 01 do mês + 1 às 00:00
        LocalDateTime fimPeriodo = inicioPeriodo.plusMonths(1);

        for (JustificativaMesAnteriorUpe justificativa : justificativas) {
            LocalDateTime data = justificativa.getDataHoraPreenchimento();
            if ((data.isEqual(inicioPeriodo) || data.isAfter(inicioPeriodo))
                    && data.isBefore(fimPeriodo)) {
                return true;
            }
        }

        return false;
    }

}
