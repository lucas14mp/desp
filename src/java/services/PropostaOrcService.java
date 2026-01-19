
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

//import com.ibm.db2.cmx.PushDownError.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import models.GrupoItem;
import models.Item;
import utilities.SerializationUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.SQLException;
import interfaces.IDespesasPrevistas;
import interfaces.IDispendio;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;
import com.fasterxml.jackson.core.type.TypeReference;
import conexao.Conexao;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import interfaces.IPremissa;
import models.Projecao;
import services.DispendioService;
import services.DespesasPrevistasService;
import java.util.concurrent.CompletableFuture;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import models.Dependencia;
import models.DespesasPrevistas;

/**
 *
 * @author T1092408
 */
public class PropostaOrcService {

    private static final Logger LOGGER = Logger.getLogger(PropostaOrcService.class.getName());
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(3); // controla threads

    public static void validarStatusGestor(int prefixo, List<Integer> fks, boolean isAudit) {
        // Validações iniciais
        if (prefixo <= 0) {
            LOGGER.warning("Prefixo inválido. Método não será executado.");
            return;
        }

        if (fks == null || fks.isEmpty()) {
            LOGGER.warning("Lista de FKs vazia ou nula. Método não será executado.");
            return;
        }

        // Busca itens com tratamento de SQLException
        List<Item> itens;
        try {
            itens = ItemService.obterItensPorDependencia(prefixo);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Erro ao buscar itens para o prefixo: " + prefixo, ex);
            return; // ou lance uma RuntimeException se for crítico
        }

        if (itens == null || itens.isEmpty()) {
            throw new IllegalStateException("Nenhum item encontrado para o prefixo informado: " + prefixo);
        }

        // Cria tarefas assíncronas
        CompletableFuture<Void> validarDespesasFuture = CompletableFuture.runAsync(() -> {
            try {
                DespesasPrevistasService.validarStatusGestorDespesasPrevistas(itens, isAudit);
            } catch (SQLException ex) {
                LOGGER.log(Level.SEVERE, "Erro na validação de despesas previstas", ex);
            }
        }, EXECUTOR);

        CompletableFuture<Void> validarPremissaFuture = CompletableFuture.runAsync(() -> {
            try {
                PremissaService.validarStatusGestor(prefixo, isAudit);
            } catch (SQLException ex) {
                LOGGER.log(Level.SEVERE, "Erro na validação de premissa", ex);
            }
        }, EXECUTOR);

        CompletableFuture<Void> validarDispendiosFuture = CompletableFuture.runAsync(() -> {
            try {
                DispendioService.validarStatusGestorPorFk(fks, isAudit);
            } catch (SQLException ex) {
                LOGGER.log(Level.SEVERE, "Erro na validação de dispendios", ex);
            }
        }, EXECUTOR);

        // Aguarda todas as tarefas terminarem
        CompletableFuture.allOf(validarDespesasFuture, validarPremissaFuture, validarDispendiosFuture).join();
    }

    public static void atualizarDispendios(List<IDispendio> dispendios, boolean isAudit) throws SQLException {
        System.out.println("entrei no atualizarDispendios no service ");
        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (IDispendio dispendio : dispendios) {
                dispendio.setDataHoraPreenchimento(dataHoraPreenchimento);
                DispendioService.atualizarDispendios(dispendio, isAudit);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(DispendioService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void salvarDespesasPrevistasEDispendios(List<IDespesasPrevistas> despesas, boolean isAudit) throws SQLException {
        System.out.println("passei no salvar do service ");
        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (IDespesasPrevistas despesa : despesas) {
                despesa.setDataHoraPreenchimento(dataHoraPreenchimento);
                DespesasPrevistasService.adicionarDespesasPrevistas(despesa, isAudit);

                // Agora que o ID foi gerado, salva dispendio com FK
                DispendioService.adicionarDispendios(despesa.getIdDespesasPrevistas(), isAudit, dataHoraPreenchimento, despesa.getFuncionario().getChave());

            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(DespesasPrevistasService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarDespesasPrevistas(List<IDespesasPrevistas> despesas, boolean isAudit) throws SQLException {
        System.out.println("oi 1");
        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (IDespesasPrevistas despesa : despesas) {
                System.out.println("oi atualizarDespesasPrevistas");
                despesa.setDataHoraPreenchimento(dataHoraPreenchimento);
                DespesasPrevistasService.atualizarDespesasPrevistas(despesa, isAudit);
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(DespesasPrevistasService.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void deletarDespesasEDispendios(int idDespesasPrevistas, boolean isAudit) throws SQLException {
        Connection conn = null;
        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            // Primeiro, deletar os dispendios relacionados à despesa
            DispendioService.deletarDispendioPorFkDespesas(idDespesasPrevistas, isAudit);

            // Depois, deletar a própria despesa prevista
            DespesasPrevistasService.deletarDespesasPrevistas(idDespesasPrevistas, isAudit);

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            Logger.getLogger(DespesasPrevistasService.class.getName()).log(Level.SEVERE, null, ex);
            throw ex; // Propaga a exceção para tratamento externo, se necessário
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void salvarPremissas(List<IPremissa> premissas, boolean isAudit) throws SQLException {
        System.out.println("Entrando no método salvarPremissas no Service");
        Connection conn = null;

        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraPreenchimento = LocalDateTime.now();

            for (IPremissa premissa : premissas) {
                // Define data/hora atual para cada premissa
                premissa.setDataHoraPreenchimento(dataHoraPreenchimento);

                // Chama o DAO via Service para cada item
                PremissaService.adicionarPremissas(premissa, isAudit);
            }

            conn.commit();
            System.out.println("Todas as premissas foram salvas com sucesso!");
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
                System.err.println("Erro ao salvar premissas. Transação revertida.");
            }
            Logger.getLogger(PremissaService.class.getName()).log(Level.SEVERE, null, ex);
            throw ex; // Propaga para tratamento externo
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public static void atualizarPremissas(List<IPremissa> premissas, boolean isAudit) throws SQLException {
        System.out.println("Entrando no método atualizarPremissas no Service");
        Connection conn = null;

        try {
            conn = Conexao.conectar();
            conn.setAutoCommit(false);

            LocalDateTime dataHoraAtualizacao = LocalDateTime.now();

            for (IPremissa premissa : premissas) {
                // Define data/hora atual para cada premissa
                premissa.setDataHoraPreenchimento(dataHoraAtualizacao);

                // Chama o DAO via Service para cada item
                PremissaService.atualizarPremissas(premissa, isAudit);
            }

            conn.commit();
            System.out.println("Todas as premissas foram atualizadas com sucesso!");
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
                System.err.println("Erro ao atualizar premissas. Transação revertida.");
            }
            Logger.getLogger(PremissaService.class.getName()).log(Level.SEVERE, null, ex);
            throw ex; // Propaga para tratamento externo
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    /**
     * Obtém os dados de despesas previstas por dependência para os próximos três anos.
     *
     * @param dependencia ID da dependência
     * @return JSON contendo os dados organizados por grupo e item
     * @throws SQLException se ocorrer erro de acesso ao banco de dados
     *
     */
    public static String obterDadosDespesasPrevistasPorDependenciasDirco(boolean isAudit)
            throws Exception, SQLException, JsonProcessingException {

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CompletableFuture<String> futuro8550 = CompletableFuture.supplyAsync(() -> {
            try {
                return obterDadosDespesasPrevistasPorDependencia(8550, isAudit);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, executor);

        CompletableFuture<String> futuro5090 = CompletableFuture.supplyAsync(() -> {
            try {
                return obterDadosDespesasPrevistasPorDependencia(5090, isAudit);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, executor);

        CompletableFuture.allOf(futuro8550, futuro5090).join();

        String json8550 = futuro8550.get();
        String json5090 = futuro5090.get();

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> mapa8550 = mapper.readValue(json8550, new TypeReference<Map<String, Object>>() {
        });
        Map<String, Object> mapa5090 = mapper.readValue(json5090, new TypeReference<Map<String, Object>>() {
        });

        // ✅ Combina os grupos
        List<Map<String, Object>> gruposCombinados = new ArrayList<>();
        gruposCombinados.addAll((List<Map<String, Object>>) mapa8550.get("grupos"));
        gruposCombinados.addAll((List<Map<String, Object>>) mapa5090.get("grupos"));

        // ✅ Combina as premissas (agora é lista)
        List<Map<String, Object>> premissasCombinadas = new ArrayList<>();
        premissasCombinadas.addAll((List<Map<String, Object>>) mapa8550.get("premissas"));
        premissasCombinadas.addAll((List<Map<String, Object>>) mapa5090.get("premissas"));

        // ✅ Estrutura final
        Map<String, Object> resultadoFinal = new LinkedHashMap<>();
        resultadoFinal.put("grupos", gruposCombinados);
        resultadoFinal.put("premissas", premissasCombinadas);

        String jsonFinal = mapper.writeValueAsString(resultadoFinal);

        executor.shutdown();
        return jsonFinal;
    }

    public static String obterDadosDespesasPrevistasPorDependencia(int dependencia, boolean isAudit)
            throws SQLException, JsonProcessingException {

        int anoAtual = LocalDate.now().getYear();
        List<Integer> anos = Arrays.asList(anoAtual + 1, anoAtual + 2, anoAtual + 3);

        List<Item> listaItens = ItemService.obterItensPorDependenciaPropOrc(dependencia);
        List<IDespesasPrevistas> listaDespesasPrevistas
                = DespesasPrevistasService.obterDespesasPrevistasPorDependencia(dependencia, listaItens, isAudit);

        List<Integer> fkIds = listaDespesasPrevistas.stream()
                .map(IDespesasPrevistas::getIdDespesasPrevistas)
                .collect(Collectors.toList());
        System.out.println("fks coletada para pegar os dispendios" + fkIds);

        List<GrupoItem> listaGruposItem = GrupoItemService.obterGrupoItensPorDependencia(dependencia);

        IPremissa premissa = PremissaService.obterPremissaPorAnoEDependencia(dependencia, isAudit);

        Dependencia dependenciaObj = DependenciaService.obterDependenciaPeloPrefixo(null, dependencia);
        String nomeDependencia = dependenciaObj != null ? dependenciaObj.getNomeDependencia() : "";

        // Mapeia todas as despesas previstas por item
        Map<Integer, List<IDespesasPrevistas>> despesasPorItem = new HashMap<>();
        for (IDespesasPrevistas dp : listaDespesasPrevistas) {
            despesasPorItem.computeIfAbsent(dp.getItem().getIdItem(), k -> new ArrayList<>()).add(dp);
        }

        // Mapeia todos os dispendios por item e ano
        Map<Integer, Map<Integer, List<IDispendio>>> dispendiosPorItemAno = new HashMap<>();
        for (Integer ano : anos) {
            List<IDispendio> dispendiosAno = DispendioService.obterDispendiosPorAnoEDependencia(ano, fkIds, isAudit);
            for (IDispendio d : dispendiosAno) {
                int idItem = d.getDespesasPrevistas().getItem().getIdItem();
                dispendiosPorItemAno
                        .computeIfAbsent(idItem, k -> new HashMap<>())
                        .computeIfAbsent(ano, k -> new ArrayList<>())
                        .add(d);
            }
        }

        // Monta grupos
        List<Map<String, Object>> grupos = new ArrayList<>();
        for (GrupoItem grupo : listaGruposItem) {
            Map<String, Object> grupoMap = new LinkedHashMap<>();
            grupoMap.put("nomeGrupo", grupo.getNomeGrupo());
            grupoMap.put("dependencia", dependencia);

            List<Map<String, Object>> itens = new ArrayList<>();
            for (Item item : listaItens) {
                if (Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo())) {
                    List<IDespesasPrevistas> despesasItem = despesasPorItem.get(item.getIdItem());

                    if (despesasItem != null && !despesasItem.isEmpty()) {
                        for (IDespesasPrevistas dp : despesasItem) {
                            Map<String, Object> itemMap = new LinkedHashMap<>();
                            itemMap.put("numeroItem", item.getIdItem());
                            itemMap.put("nomeItem", item.getNomeItem());
                            itemMap.put("despesaPrevista", mapearDespesasPrevistas(dp));

                            Map<String, Object> dispendiosMap = new LinkedHashMap<>();
                            Map<Integer, List<IDispendio>> dispendiosDoItem = dispendiosPorItemAno.get(item.getIdItem());
                            if (dispendiosDoItem != null) {
                                for (Integer ano : anos) {
                                    List<IDispendio> listaDispendiosAno = dispendiosDoItem.get(ano);
                                    if (listaDispendiosAno != null) {
                                        Optional<IDispendio> dispendioRelacionado = listaDispendiosAno.stream()
                                                .filter(d -> d.getDespesasPrevistas().getIdDespesasPrevistas() == dp.getIdDespesasPrevistas())
                                                .findFirst();

                                        dispendioRelacionado.ifPresent(d
                                                -> dispendiosMap.put(String.valueOf(ano), mapearDispendioSimples(d))
                                        );
                                    }
                                }
                            }
                            itemMap.put("dispendios", dispendiosMap);
                            itens.add(itemMap);
                        }
                    } else {
                        Map<String, Object> itemMap = new LinkedHashMap<>();
                        itemMap.put("numeroItem", item.getIdItem());
                        itemMap.put("nomeItem", item.getNomeItem());
                        itemMap.put("despesaPrevista", null);
                        itemMap.put("dispendios", new LinkedHashMap<>());
                        itens.add(itemMap);
                    }
                }
            }

            grupoMap.put("itens", itens);
            grupos.add(grupoMap);
        }

        // ✅ Estrutura final
        Map<String, Object> resultadoFinal = new LinkedHashMap<>();
        resultadoFinal.put("grupos", grupos);

        // ✅ Premissas como lista
        List<Map<String, Object>> listaPremissas = new ArrayList<>();
        listaPremissas.add(mapearPremissa(premissa, nomeDependencia, dependencia));
        resultadoFinal.put("premissas", listaPremissas);

        // ✅ Serialização
        SerializationUtil serializationUtil = new SerializationUtil();
        ObjectMapper mapper = serializationUtil.getObjectMapper();
        mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));

        String jsonString = mapper.writeValueAsString(resultadoFinal);
        System.out.println(jsonString);
        return jsonString;
    }

    public static String obterDadosDespesasPrevistasTodasDependenciaa(boolean isAudit)
            throws SQLException, JsonProcessingException {
        System.out.println("estou passando aqui");

        int anoAtual = LocalDate.now().getYear();
        List<Integer> anos = Arrays.asList(anoAtual + 1, anoAtual + 2, anoAtual + 3);

        // Busca todos os dados
        List<Item> todosItens = ItemService.obterTodosItensPropOrc();
        List<IDespesasPrevistas> todasDespesasPrevistas = DespesasPrevistasService.obterDespesasPrevistasTodasDependencia(isAudit);
        List<Integer> fkIds = todasDespesasPrevistas.stream()
                .map(IDespesasPrevistas::getIdDespesasPrevistas)
                .collect(Collectors.toList());
        List<GrupoItem> todosGruposItem = GrupoItemService.obterTodosGrupos();
        List<IPremissa> premissas = PremissaService.obterPremissasPorAnoETodasDependencias(isAudit);

        // Agrupamentos
        Map<Integer, List<Item>> itensPorDependencia = todosItens.stream()
                .collect(Collectors.groupingBy(item -> item.getDependencia().getPrefixo()));

        Map<Dependencia, List<IDespesasPrevistas>> despesasPorDependencia = todasDespesasPrevistas.stream()
                .filter(d -> d != null && d.getItem() != null && d.getItem().getDependencia() != null)
                .collect(Collectors.groupingBy(d -> d.getItem().getDependencia()));

        Map<Integer, List<GrupoItem>> gruposPorDependencia = todosGruposItem.stream()
                .collect(Collectors.groupingBy(grupo -> grupo.getDependencia().getPrefixo()));

        System.out.println("Dependências em itensPorDependencia: " + itensPorDependencia.keySet());
        System.out.println("Dependências em despesasPorDependencia: " + despesasPorDependencia.keySet());

        Map<Integer, Map<Integer, Map<Integer, List<IDispendio>>>> dispendiosPorDependencia = new HashMap<>();
        System.out.println("estou passando aqui 2");
        for (Integer ano : anos) {
            System.out.println("estou passando aqui 3");
            List<IDispendio> dispendiosAno = DispendioService.obterDispendiosPorAnoEDependencia(ano, fkIds, isAudit);
            if (dispendiosAno == null || dispendiosAno.isEmpty()) {
                continue;
            }

            for (IDispendio disp : dispendiosAno) {
                System.out.println("estou passando aqui 4");
                if (disp == null || disp.getDespesasPrevistas() == null) {
                    continue;
                }

                IDespesasPrevistas dp = disp.getDespesasPrevistas();
                Item item = dp.getItem();
                if (item == null || item.getDependencia() == null) {
                    continue;
                }

                int dependencia = item.getDependencia().getPrefixo();
                int idItem = item.getIdItem();

                dispendiosPorDependencia
                        .computeIfAbsent(dependencia, k -> new HashMap<>())
                        .computeIfAbsent(idItem, k -> new HashMap<>())
                        .computeIfAbsent(ano, k -> new ArrayList<>())
                        .add(disp);
            }
        }

        // Mapa para nomes das dependências
        Map<Integer, String> nomesDependencias = new HashMap<>();
        for (Integer dependencia : itensPorDependencia.keySet()) {
            System.out.println("estou passando aqui 5");
            Dependencia depObj = DependenciaService.obterDependenciaPeloPrefixo(null, dependencia);
            nomesDependencias.put(dependencia, depObj != null ? depObj.getNomeDependencia() : "");
        }

        // Monta grupos
        List<Map<String, Object>> grupos = new ArrayList<>();
        for (Integer dependencia : itensPorDependencia.keySet()) {
            System.out.println("estou passando aqui 6");
            List<Item> itens = itensPorDependencia.get(dependencia);
            List<GrupoItem> gruposDependencia = gruposPorDependencia.getOrDefault(dependencia, new ArrayList<>());

            List<IDespesasPrevistas> despesas = despesasPorDependencia.entrySet().stream()
                    .filter(e -> Objects.equals(e.getKey().getPrefixo(), dependencia))
                    .flatMap(e -> e.getValue().stream())
                    .collect(Collectors.toList());

            Map<Integer, List<IDespesasPrevistas>> despesasPorItem = new HashMap<>();
            for (IDespesasPrevistas dp : despesas) {
                System.out.println("estou passando aqui 7");
                System.out.println("Agrupando despesa para item: " + dp.getItem().getIdItem());
                despesasPorItem.computeIfAbsent(dp.getItem().getIdItem(), k -> new ArrayList<>()).add(dp);
            }

            for (GrupoItem grupo : gruposDependencia) {
                System.out.println("estou passando aqui 8");
                Map<String, Object> grupoMap = new LinkedHashMap<>();
                grupoMap.put("nomeGrupo", grupo.getNomeGrupo());
                grupoMap.put("dependencia", nomesDependencias.get(dependencia));

                List<Map<String, Object>> itensGrupo = new ArrayList<>();
                for (Item item : itens) {
                    if (Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo())) {
                        List<IDespesasPrevistas> despesasItem = despesasPorItem.get(item.getIdItem());
                        System.out.println("estou passando aqui 10");

                        if (despesasItem != null && !despesasItem.isEmpty()) {
                            for (IDespesasPrevistas dp : despesasItem) {
                                Map<String, Object> itemMap = new LinkedHashMap<>();
                                itemMap.put("numeroItem", item.getIdItem());
                                itemMap.put("nomeItem", item.getNomeItem());
                                System.out.println("estou passando aqui 11");
                                itemMap.put("despesaPrevista", mapearDespesasPrevistas(dp));
                                System.out.println("estou passando aqui 12");

                                Map<String, Object> dispendiosMap = new LinkedHashMap<>();
                                Map<Integer, List<IDispendio>> dispendiosDoItem = dispendiosPorDependencia
                                        .getOrDefault(dependencia, new HashMap<>())
                                        .getOrDefault(item.getIdItem(), new HashMap<>());

                                for (Integer ano : anos) {
                                    List<IDispendio> listaDispendiosAno = dispendiosDoItem.get(ano);
                                    if (listaDispendiosAno != null) {
                                        Optional<IDispendio> dispendioRelacionado = listaDispendiosAno.stream()
                                                .filter(d -> d.getDespesasPrevistas().getIdDespesasPrevistas() == dp.getIdDespesasPrevistas())
                                                .findFirst();
                                        System.out.println("estou passando aqui 13");
                                        dispendioRelacionado.ifPresent(d
                                                -> dispendiosMap.put(String.valueOf(ano), mapearDispendioSimples(d))
                                        );
                                    }
                                }

                                itemMap.put("dispendios", dispendiosMap);
                                itensGrupo.add(itemMap);
                            }
                        } else {
                            System.out.println("estou passando aqui 14");
                            Map<String, Object> itemMap = new LinkedHashMap<>();
                            itemMap.put("numeroItem", item.getIdItem());
                            System.out.println("estou passando aqui 15: " + item.getIdItem());
                            itemMap.put("nomeItem", item.getNomeItem());
                            itemMap.put("despesaPrevista", null);
                            itemMap.put("dispendios", new LinkedHashMap<>());
                            itensGrupo.add(itemMap);
                        }
                    }
                }

                grupoMap.put("itens", itensGrupo);
                grupos.add(grupoMap);
            }
        }

        // Monta premissas com nome da dependência
        List<Map<String, Object>> listaPremissasMap = new ArrayList<>();
        for (IPremissa p : premissas) {
            System.out.println("estou passando aqui 16");
            Integer prefixo = p.getDependencia() != null ? p.getDependencia().getPrefixo() : null;
            String nomeDependencia = prefixo != null ? nomesDependencias.getOrDefault(prefixo, "") : "";
            listaPremissasMap.add(mapearPremissa(p, nomeDependencia, prefixo));
        }

        // Estrutura final
        Map<String, Object> resultadoFinal = new LinkedHashMap<>();
        resultadoFinal.put("grupos", grupos);
        resultadoFinal.put("premissas", listaPremissasMap);

        SerializationUtil serializationUtil = new SerializationUtil();
        ObjectMapper mapper = serializationUtil.getObjectMapper();
        mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));

        String jsonString = mapper.writeValueAsString(resultadoFinal);
        System.out.println("estou passando aqui 17");
        System.out.println("QUERO SABER OQ QUE TA VINDO" + jsonString);
        return jsonString;
    }

    public static String obterDadosDespesasPrevistasTodasDependencia(boolean isAudit)
            throws SQLException, JsonProcessingException {
        System.out.println("estou passando aqui");

        int anoAtual = LocalDate.now().getYear();
        List<Integer> anos = Arrays.asList(anoAtual + 1, anoAtual + 2, anoAtual + 3);

        // Busca todos os dados
        List<Item> todosItens = ItemService.obterTodosItensPropOrc();
        List<IDespesasPrevistas> todasDespesasPrevistas = DespesasPrevistasService.obterDespesasPrevistasTodasDependencia(isAudit);
        List<Integer> fkIds = todasDespesasPrevistas.stream()
                .map(IDespesasPrevistas::getIdDespesasPrevistas)
                .collect(Collectors.toList());
        List<GrupoItem> todosGruposItem = GrupoItemService.obterTodosGrupos();
        List<IPremissa> premissas = PremissaService.obterPremissasPorAnoETodasDependencias(isAudit);

        // ✅ Agrupamentos
        Map<Integer, List<Item>> itensPorDependencia = todosItens.stream()
                .collect(Collectors.groupingBy(item -> item.getDependencia().getPrefixo()));

        // ✅ Corrigido: Agrupa despesas pela dependência do Item
        Map<Dependencia, List<IDespesasPrevistas>> despesasPorDependencia = todasDespesasPrevistas.stream()
                .filter(d -> d != null && d.getItem() != null && d.getItem().getDependencia() != null)
                .collect(Collectors.groupingBy(d -> d.getItem().getDependencia()));

        Map<Integer, List<GrupoItem>> gruposPorDependencia = todosGruposItem.stream()
                .collect(Collectors.groupingBy(grupo -> grupo.getDependencia().getPrefixo()));

        // ✅ Debug para verificar agrupamentos
        System.out.println("Dependências em itensPorDependencia: " + itensPorDependencia.keySet());
        System.out.println("Dependências em despesasPorDependencia: "
                + despesasPorDependencia.keySet().stream().map(Dependencia::getPrefixo).collect(Collectors.toList()));

        // Dispendios agrupados por dependência, item e ano
        Map<Integer, Map<Integer, Map<Integer, List<IDispendio>>>> dispendiosPorDependencia = new HashMap<>();
        System.out.println("estou passando aqui 2");
        for (Integer ano : anos) {
            System.out.println("estou passando aqui 3");
            List<IDispendio> dispendiosAno = DispendioService.obterDispendiosPorAnoEDependencia(ano, fkIds, isAudit);
            if (dispendiosAno == null || dispendiosAno.isEmpty()) {
                continue;
            }

            for (IDispendio disp : dispendiosAno) {
                System.out.println("estou passando aqui 4");
                if (disp == null || disp.getDespesasPrevistas() == null) {
                    continue;
                }

                IDespesasPrevistas dp = disp.getDespesasPrevistas();
                Item item = dp.getItem();
                if (item == null || item.getDependencia() == null) {
                    continue;
                }

                int dependencia = item.getDependencia().getPrefixo();
                int idItem = item.getIdItem();

                dispendiosPorDependencia
                        .computeIfAbsent(dependencia, k -> new HashMap<>())
                        .computeIfAbsent(idItem, k -> new HashMap<>())
                        .computeIfAbsent(ano, k -> new ArrayList<>())
                        .add(disp);
            }
        }

        // Mapa para nomes das dependências
        Map<Integer, String> nomesDependencias = new HashMap<>();
        for (Integer dependencia : itensPorDependencia.keySet()) {
            System.out.println("estou passando aqui 5");
            Dependencia depObj = DependenciaService.obterDependenciaPeloPrefixo(null, dependencia);
            nomesDependencias.put(dependencia, depObj != null ? depObj.getNomeDependencia() : "");
        }

        // ✅ Monta grupos
        List<Map<String, Object>> grupos = new ArrayList<>();
        for (Integer dependencia : itensPorDependencia.keySet()) {
            System.out.println("estou passando aqui 6");
            List<Item> itens = itensPorDependencia.get(dependencia);
            List<GrupoItem> gruposDependencia = gruposPorDependencia.getOrDefault(dependencia, new ArrayList<>());

            // ✅ Corrigido: Busca despesas pela dependência
            List<IDespesasPrevistas> despesas = despesasPorDependencia.entrySet().stream()
                    .filter(e -> Objects.equals(e.getKey().getPrefixo(), dependencia))
                    .flatMap(e -> e.getValue().stream())
                    .collect(Collectors.toList());

            Map<Integer, List<IDespesasPrevistas>> despesasPorItem = new HashMap<>();
            for (IDespesasPrevistas dp : despesas) {
                System.out.println("estou passando aqui 7");
                System.out.println("Agrupando despesa para item: " + dp.getItem().getIdItem());
                despesasPorItem.computeIfAbsent(dp.getItem().getIdItem(), k -> new ArrayList<>()).add(dp);
            }

            for (GrupoItem grupo : gruposDependencia) {
                System.out.println("estou passando aqui 8");
                Map<String, Object> grupoMap = new LinkedHashMap<>();
                grupoMap.put("nomeGrupo", grupo.getNomeGrupo());
                grupoMap.put("dependencia", nomesDependencias.get(dependencia));

                List<Map<String, Object>> itensGrupo = new ArrayList<>();
                for (Item item : itens) {
                    if (Objects.equals(item.getGrupoItem().getIdGrupo(), grupo.getIdGrupo())) {
                        List<IDespesasPrevistas> despesasItem = despesasPorItem.get(item.getIdItem());
                        System.out.println("estou passando aqui 10");

                        if (despesasItem != null && !despesasItem.isEmpty()) {
                            for (IDespesasPrevistas dp : despesasItem) {
                                Map<String, Object> itemMap = new LinkedHashMap<>();
                                itemMap.put("numeroItem", item.getIdItem());
                                itemMap.put("nomeItem", item.getNomeItem());
                                System.out.println("estou passando aqui 11");
                                itemMap.put("despesaPrevista", mapearDespesasPrevistas(dp)); // ✅ Agora deve funcionar
                                System.out.println("Mapeando despesa: " + dp.getIdDespesasPrevistas());
                                System.out.println("estou passando aqui 12");

                                Map<String, Object> dispendiosMap = new LinkedHashMap<>();
                                Map<Integer, List<IDispendio>> dispendiosDoItem = dispendiosPorDependencia
                                        .getOrDefault(dependencia, new HashMap<>())
                                        .getOrDefault(item.getIdItem(), new HashMap<>());

                                for (Integer ano : anos) {
                                    List<IDispendio> listaDispendiosAno = dispendiosDoItem.get(ano);
                                    if (listaDispendiosAno != null) {
                                        Optional<IDispendio> dispendioRelacionado = listaDispendiosAno.stream()
                                                .filter(d -> d.getDespesasPrevistas().getIdDespesasPrevistas() == dp.getIdDespesasPrevistas())
                                                .findFirst();
                                        System.out.println("estou passando aqui 13");
                                        dispendioRelacionado.ifPresent(d
                                                -> dispendiosMap.put(String.valueOf(ano), mapearDispendioSimples(d))
                                        );
                                    }
                                }

                                itemMap.put("dispendios", dispendiosMap);
                                itensGrupo.add(itemMap);
                            }
                        } else {
                            System.out.println("estou passando aqui 14");
                            Map<String, Object> itemMap = new LinkedHashMap<>();
                            itemMap.put("numeroItem", item.getIdItem());
                            System.out.println("estou passando aqui 15: " + item.getIdItem());
                            itemMap.put("nomeItem", item.getNomeItem());
                            itemMap.put("despesaPrevista", null);
                            itemMap.put("dispendios", new LinkedHashMap<>());
                            itensGrupo.add(itemMap);
                        }
                    }
                }

                grupoMap.put("itens", itensGrupo);
                grupos.add(grupoMap);
            }
        }

        // Monta premissas com nome da dependência
        List<Map<String, Object>> listaPremissasMap = new ArrayList<>();
        for (IPremissa p : premissas) {
            System.out.println("estou passando aqui 16");
            Integer prefixo = p.getDependencia() != null ? p.getDependencia().getPrefixo() : null;
            String nomeDependencia = prefixo != null ? nomesDependencias.getOrDefault(prefixo, "") : "";
            listaPremissasMap.add(mapearPremissa(p, nomeDependencia, prefixo));
        }

        // Estrutura final
        Map<String, Object> resultadoFinal = new LinkedHashMap<>();
        resultadoFinal.put("grupos", grupos);
        resultadoFinal.put("premissas", listaPremissasMap);

        SerializationUtil serializationUtil = new SerializationUtil();
        ObjectMapper mapper = serializationUtil.getObjectMapper();
        mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));

        String jsonString = mapper.writeValueAsString(resultadoFinal);
        System.out.println("estou passando aqui 17");
        System.out.println("QUERO SABER OQ QUE TA VINDO" + jsonString);
        return jsonString;
    }

    public static Map<String, Object> mapearDespesasPrevistas(IDespesasPrevistas dp) {

        System.out.println("Mapeando despesa: " + dp.getIdDespesasPrevistas());

        Map<String, Object> map = new HashMap<>();

        map.put("idDespesasPrevistas", dp != null && dp.getIdDespesasPrevistas() != null ? dp.getIdDespesasPrevistas() : 0);
        map.put("eventoRubrica", dp != null ? dp.getEventoRubrica() : null);
        map.put("descricaoContrato", dp != null ? dp.getDescricaoContrato() : null);
        map.put("dataVencimento", dp != null ? dp.getDataVencimento() : null);
        map.put("observacao", dp != null ? dp.getObservacao() : null);
        map.put("mesPrevisto", dp != null ? dp.getMesPrevisto() : null);
        map.put("dataHoraPreenchimento", dp != null ? dp.getDataHoraPreenchimento() : null);
        map.put("chaveFuncionario", dp != null && dp.getFuncionario() != null ? dp.getFuncionario().getChave() : "");
        map.put("nomeFuncionario", dp != null && dp.getFuncionario() != null ? dp.getFuncionario().getNome() : "");
        map.put("statusEnvio", dp != null && dp.getStatusEnvio() != null ? dp.getStatusEnvio() : 0);

        // ✅ Novos campos
        map.put("numContratoNota", dp != null ? dp.getNumContratoNota() : null);
        map.put("item", dp != null && dp.getItem() != null ? dp.getItem().getIdItem() : 0); // ou objeto completo se necessário
        map.put("statusGestor", dp != null && dp.getStatusGestor() != null ? dp.getStatusGestor() : 0);
        System.out.println("MAPEAMENTO" + map);

        return map;
    }

    public static Map<String, Object> mapearDispendioSimples(IDispendio d) {
        Map<String, Object> map = new LinkedHashMap<>();

        map.put("id_dispendio", d != null ? d.getIdDispendio() : 0);
        map.put("indice_previsto", d != null ? d.getIndicePrevisto() : null);
        map.put("natureza_despesa", d != null ? d.getNaturezaDespesa() : null);
        map.put("situacao_despesa", d != null ? d.getSituacaoDespesa() : null);
        map.put("data_deliberacao", d != null ? d.getDataDeliberacao() : null);
        map.put("alcada_despesa", d != null ? d.getAlcadaDespesa() : null);
        map.put("hora_preenchimento", d != null ? d.getDataHoraPreenchimento() : null);
        map.put("ano_referencia", d != null ? d.getAnoReferencia() : null);
        map.put("chave_funcionario", d != null && d.getFuncionario() != null ? d.getFuncionario().getChave() : "");
        map.put("nome_funcionario", d != null && d.getFuncionario() != null ? d.getFuncionario().getNome() : "");
        map.put("fk_despesas_previstas", d != null && d.getDespesasPrevistas() != null ? d.getDespesasPrevistas().getIdDespesasPrevistas() : null);
        map.put("statusGestor", d != null && d.getStatusGestor() != null ? d.getStatusGestor() : 0);

        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("janeiro", d != null && d.getJaneiro() != null ? d.getJaneiro() : 0);
        valores.put("fevereiro", d != null && d.getFevereiro() != null ? d.getFevereiro() : 0);
        valores.put("marco", d != null && d.getMarco() != null ? d.getMarco() : 0);
        valores.put("abril", d != null && d.getAbril() != null ? d.getAbril() : 0);
        valores.put("maio", d != null && d.getMaio() != null ? d.getMaio() : 0);
        valores.put("junho", d != null && d.getJunho() != null ? d.getJunho() : 0);
        valores.put("julho", d != null && d.getJulho() != null ? d.getJulho() : 0);
        valores.put("agosto", d != null && d.getAgosto() != null ? d.getAgosto() : 0);
        valores.put("setembro", d != null && d.getSetembro() != null ? d.getSetembro() : 0);
        valores.put("outubro", d != null && d.getOutubro() != null ? d.getOutubro() : 0);
        valores.put("novembro", d != null && d.getNovembro() != null ? d.getNovembro() : 0);
        valores.put("dezembro", d != null && d.getDezembro() != null ? d.getDezembro() : 0);

        map.put("valores_dispendio", valores);
        return map;

    }

    public static Map<String, Object> mapearPremissa(IPremissa premissa, String nomeDependencia, int dependencia) {
        Map<String, Object> map = new HashMap<>();

        map.put("idPremissa", premissa != null && premissa.getIdPremissa() != null ? premissa.getIdPremissa() : 0);
        map.put("premissa", premissa != null ? premissa.getPremissa() : null);
        map.put("dataHoraPreenchimento", premissa != null ? premissa.getDataHoraPreenchimento() : null);
        map.put("statusGestor", premissa != null && premissa.getStatusGestor() != null ? premissa.getStatusGestor() : 0);

        // ✅ Dados do funcionário
        map.put("chaveFuncionario", premissa != null && premissa.getFuncionario() != null ? premissa.getFuncionario().getChave() : "");
        map.put("nomeFuncionario", premissa != null && premissa.getFuncionario() != null ? premissa.getFuncionario().getNome() : "");

        // ✅ Dados da dependência
        map.put("dependenciaPrefixo", dependencia);
        map.put("dependencia", nomeDependencia != null ? nomeDependencia : "");

        return map;
    }
}
