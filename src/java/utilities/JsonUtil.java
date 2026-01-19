package utilities;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import interfaces.IDespesasPrevistas;
import interfaces.IDispendio;
import java.io.BufferedReader;
import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import models.DespesasPrevistas;
import models.DespesasPrevistasAudit;
import models.Dispendio;
import models.DispendioAudit;
import models.JustificativaAno;
import models.JustificativaAnoUpe;
import models.JustificativaMesAnterior;
import models.JustificativaMesAnteriorUpe;
import models.JustificativaMesAtual;
import models.JustificativaMesAtualUpe;
import models.JustificativaSemAno;
import models.JustificativaSemAnoUpe;
import models.JustificativaSemAnterior;
import models.JustificativaSemAnteriorUpe;
import models.JustificativaTriAno;
import models.JustificativaTriAnoUpe;
import models.JustificativaTriAnterior;
import models.JustificativaTriAnteriorUpe;
import models.Projecao;
import models.ProjecaoUpe;
import services.DependenciaService;
import services.FuncionarioService;
import services.ItemService;
import interfaces.IPremissa;
import models.Item;
import models.Premissa;

public class JsonUtil {

    public static String converterRequisicaoParaJson(HttpServletRequest req) throws IOException {
        BufferedReader reader = req.getReader();
//      BufferedReader reader = new BufferedReader(new InputStreamReader(req.getInputStream(), StandardCharsets.UTF_8));

        StringBuilder jsonBuilder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            jsonBuilder.append(line);
        }
        String json = jsonBuilder.toString();
        return json;
    }

    public static List<Projecao> converterJsonParaProjecoes(String json) throws IOException, SQLException, ParseException {
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        List<Projecao> projecoes = new ArrayList<>();

        for (JsonNode itemNode : rootNode) {
            Projecao p = new Projecao();

            p.setItem(ItemService.obterItemPorId(null, null, itemNode.get("numeroItem").asInt()));
            p.setIdProjecao(itemNode.get("idProjecao").asInt());
            p.setJustificativa(itemNode.get("justificativa").asText());
            p.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
            p.setJaneiro(NumeroUtils.stringParaDouble(itemNode.get("janeiro").asText()));
            p.setFevereiro(NumeroUtils.stringParaDouble(itemNode.get("fevereiro").asText()));
            p.setMarco(NumeroUtils.stringParaDouble(itemNode.get("marco").asText()));
            p.setAbril(NumeroUtils.stringParaDouble(itemNode.get("abril").asText()));
            p.setMaio(NumeroUtils.stringParaDouble(itemNode.get("maio").asText()));
            p.setJunho(NumeroUtils.stringParaDouble(itemNode.get("junho").asText()));
            p.setJulho(NumeroUtils.stringParaDouble(itemNode.get("julho").asText()));
            p.setAgosto(NumeroUtils.stringParaDouble(itemNode.get("agosto").asText()));
            p.setSetembro(NumeroUtils.stringParaDouble(itemNode.get("setembro").asText()));
            p.setOutubro(NumeroUtils.stringParaDouble(itemNode.get("outubro").asText()));
            p.setNovembro(NumeroUtils.stringParaDouble(itemNode.get("novembro").asText()));
            p.setDezembro(NumeroUtils.stringParaDouble(itemNode.get("dezembro").asText()));

            projecoes.add(p);
        }

        return projecoes;
    }

    public static List<ProjecaoUpe> converterJsonParaProjecoesUpe(String json) throws IOException, SQLException, ParseException {
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        List<ProjecaoUpe> projecoes = new ArrayList<>();

        for (JsonNode itemNode : rootNode) {
            ProjecaoUpe p = new ProjecaoUpe();

            p.setItemUpe(itemNode.get("itemUpe").asText());
            p.setIdProjecao(itemNode.get("idProjecao").asInt());
            p.setJustificativa(itemNode.get("justificativa").asText());
            p.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
            p.setJaneiro(NumeroUtils.stringParaDouble(itemNode.get("janeiro").asText()));
            p.setFevereiro(NumeroUtils.stringParaDouble(itemNode.get("fevereiro").asText()));
            p.setMarco(NumeroUtils.stringParaDouble(itemNode.get("marco").asText()));
            p.setAbril(NumeroUtils.stringParaDouble(itemNode.get("abril").asText()));
            p.setMaio(NumeroUtils.stringParaDouble(itemNode.get("maio").asText()));
            p.setJunho(NumeroUtils.stringParaDouble(itemNode.get("junho").asText()));
            p.setJulho(NumeroUtils.stringParaDouble(itemNode.get("julho").asText()));
            p.setAgosto(NumeroUtils.stringParaDouble(itemNode.get("agosto").asText()));
            p.setSetembro(NumeroUtils.stringParaDouble(itemNode.get("setembro").asText()));
            p.setOutubro(NumeroUtils.stringParaDouble(itemNode.get("outubro").asText()));
            p.setNovembro(NumeroUtils.stringParaDouble(itemNode.get("novembro").asText()));
            p.setDezembro(NumeroUtils.stringParaDouble(itemNode.get("dezembro").asText()));

            projecoes.add(p);
        }

        return projecoes;
    }

//    convertendo json para obj java 
//    parte normal 
    public static List<JustificativaMesAtual> converterJsonParaJustificativasMesAtual(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        List<JustificativaMesAtual> justificativas = new ArrayList<>();
        JsonNode justificativasNode = rootNode.get("justificativas");

        for (JsonNode itemNode : justificativasNode) {
            JustificativaMesAtual j = new JustificativaMesAtual();

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setJustificativaOrcRealiz(itemNode.get("justificativaOrcado").asText());
            j.setItem(ItemService.obterItemPorId(null, null, itemNode.get("idItem").asInt()));
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());

            justificativas.add(j);
        }

        return justificativas;
    }

    public static List<JustificativaMesAnterior> converterJsonParaJustificativasMesAnterior(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        List<JustificativaMesAnterior> justificativas = new ArrayList<>();
        JsonNode justificativasNode = rootNode.get("justificativas");

        for (JsonNode itemNode : justificativasNode) {
            JustificativaMesAnterior j = new JustificativaMesAnterior();

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setJustificativaOrcRealiz(itemNode.get("justificativaOrcado").asText());
            j.setItem(ItemService.obterItemPorId(null, null, itemNode.get("idItem").asInt()));
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());

            justificativas.add(j);
        }

        return justificativas;
    }

    public static List<JustificativaTriAno> converterJsonParaJustificativasTriAno(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        List<JustificativaTriAno> justificativas = new ArrayList<>();
        JsonNode justificativasNode = rootNode.get("justificativas");

        for (JsonNode itemNode : justificativasNode) {
            JustificativaTriAno j = new JustificativaTriAno();

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setJustificativaOrcRealiz(itemNode.get("justificativaOrcado").asText());
            j.setItem(ItemService.obterItemPorId(null, null, itemNode.get("idItem").asInt()));
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());
            j.setPeriodoReferencia(itemNode.get("periodoReferencia").asInt());

            justificativas.add(j);
        }

        return justificativas;
    }

    public static List<JustificativaTriAnterior> converterJsonParaJustificativasTriAnterior(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        List<JustificativaTriAnterior> justificativas = new ArrayList<>();
        JsonNode justificativasNode = rootNode.get("justificativas");

        for (JsonNode itemNode : justificativasNode) {
            JustificativaTriAnterior j = new JustificativaTriAnterior();

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setItem(ItemService.obterItemPorId(null, null, itemNode.get("idItem").asInt()));
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());
            j.setPeriodoReferencia(itemNode.get("periodoReferencia").asInt());

            justificativas.add(j);
        }

        return justificativas;
    }

    public static List<JustificativaSemAno> converterJsonParaJustificativasSemAno(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        List<JustificativaSemAno> justificativas = new ArrayList<>();
        JsonNode justificativasNode = rootNode.get("justificativas");

        for (JsonNode itemNode : justificativasNode) {
            JustificativaSemAno j = new JustificativaSemAno();

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setJustificativaOrcRealiz(itemNode.get("justificativaOrcado").asText());
            j.setItem(ItemService.obterItemPorId(null, null, itemNode.get("idItem").asInt()));
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());
            j.setPeriodoReferencia(itemNode.get("periodoReferencia").asInt());

            justificativas.add(j);
        }

        return justificativas;
    }

    public static List<JustificativaSemAnterior> converterJsonParaJustificativasSemAnterior(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        JsonNode justificativasNode = rootNode.get("justificativas");
        List<JustificativaSemAnterior> justificativas = new ArrayList<>();

        for (JsonNode itemNode : justificativasNode) {
            JustificativaSemAnterior j = new JustificativaSemAnterior();

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setItem(ItemService.obterItemPorId(null, null, itemNode.get("idItem").asInt()));
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());
            j.setPeriodoReferencia(itemNode.get("periodoReferencia").asInt());

            justificativas.add(j);
        }

        return justificativas;
    }

    public static List<JustificativaAno> converterJsonParaJustificativasAno(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        JsonNode justificativasNode = rootNode.get("justificativas");
        List<JustificativaAno> justificativas = new ArrayList<>();

        for (JsonNode itemNode : justificativasNode) {
            JustificativaAno j = new JustificativaAno();

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setJustificativaOrcRealiz(itemNode.get("justificativaOrcado").asText());
            j.setItem(ItemService.obterItemPorId(null, null, itemNode.get("idItem").asInt()));
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());
            j.setPeriodoReferencia(itemNode.get("periodoReferencia").asInt());

            justificativas.add(j);
        }

        return justificativas;
    }

//    parte Upe
    public static List<JustificativaMesAtualUpe> converterJsonParaJustificativasMesAtualUpe(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        JsonNode justificativasNode = rootNode.get("justificativas");
        List<JustificativaMesAtualUpe> justificativas = new ArrayList<>();

        for (JsonNode itemNode : justificativasNode) {
            JustificativaMesAtualUpe j = new JustificativaMesAtualUpe();
            System.out.println("Valor de idJustificativa: " + itemNode.get("idJustificativa").asText());

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setJustificativaOrcRealiz(itemNode.get("justificativaOrcado").asText());
            j.setItemUpe(itemNode.get("itemUpe").asText());
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());

            justificativas.add(j);
        }

        return justificativas;
    }

    public static List<JustificativaMesAnteriorUpe> converterJsonParaJustificativasMesAnteriorUpe(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        JsonNode justificativasNode = rootNode.get("justificativas");
        List<JustificativaMesAnteriorUpe> justificativas = new ArrayList<>();

        for (JsonNode itemNode : justificativasNode) {
            JustificativaMesAnteriorUpe j = new JustificativaMesAnteriorUpe();

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setJustificativaOrcRealiz(itemNode.get("justificativaOrcado").asText());
            j.setItemUpe(itemNode.get("itemUpe").asText());
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());

            justificativas.add(j);
        }

        return justificativas;
    }

    public static List<JustificativaTriAnoUpe> converterJsonParaJustificativasTriAnoUpe(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        JsonNode justificativasNode = rootNode.get("justificativas");
        List<JustificativaTriAnoUpe> justificativas = new ArrayList<>();

        for (JsonNode itemNode : justificativasNode) {
            JustificativaTriAnoUpe j = new JustificativaTriAnoUpe();

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setJustificativaOrcRealiz(itemNode.get("justificativaOrcado").asText());
            j.setItemUpe(itemNode.get("itemUpe").asText());
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());
            j.setPeriodoReferencia(itemNode.get("periodoReferencia").asInt());

            justificativas.add(j);
        }

        return justificativas;
    }

    public static List<JustificativaTriAnteriorUpe> converterJsonParaJustificativasTriAnteriorUpe(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        JsonNode justificativasNode = rootNode.get("justificativas");
        List<JustificativaTriAnteriorUpe> justificativas = new ArrayList<>();

        for (JsonNode itemNode : justificativasNode) {
            JustificativaTriAnteriorUpe j = new JustificativaTriAnteriorUpe();

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setItemUpe(itemNode.get("itemUpe").asText());
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());
            j.setPeriodoReferencia(itemNode.get("periodoReferencia").asInt());

            justificativas.add(j);
        }

        return justificativas;
    }

    public static List<JustificativaSemAnoUpe> converterJsonParaJustificativasSemAnoUpe(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        JsonNode justificativasNode = rootNode.get("justificativas");
        List<JustificativaSemAnoUpe> justificativas = new ArrayList<>();

        for (JsonNode itemNode : justificativasNode) {
            JustificativaSemAnoUpe j = new JustificativaSemAnoUpe();

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setJustificativaOrcRealiz(itemNode.get("justificativaOrcado").asText());
            j.setItemUpe(itemNode.get("itemUpe").asText());
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());
            j.setPeriodoReferencia(itemNode.get("periodoReferencia").asInt());

            justificativas.add(j);
        }

        return justificativas;
    }

    public static List<JustificativaSemAnteriorUpe> converterJsonParaJustificativasSemAnteriorUpe(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        JsonNode justificativasNode = rootNode.get("justificativas");
        List<JustificativaSemAnteriorUpe> justificativas = new ArrayList<>();

        for (JsonNode itemNode : justificativasNode) {
            JustificativaSemAnteriorUpe j = new JustificativaSemAnteriorUpe();

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setItemUpe(itemNode.get("itemUpe").asText());
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());
            j.setPeriodoReferencia(itemNode.get("periodoReferencia").asInt());
            justificativas.add(j);
        }

        return justificativas;
    }

    public static List<JustificativaAnoUpe> converterJsonParaJustificativasAnoUpe(String json)
            throws IOException, SQLException, ParseException {

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        JsonNode justificativasNode = rootNode.get("justificativas");
        List<JustificativaAnoUpe> justificativas = new ArrayList<>();

        for (JsonNode itemNode : justificativasNode) {
            JustificativaAnoUpe j = new JustificativaAnoUpe();

            j.setIdJustificativa(itemNode.get("idJustificativa").asInt());
            j.setJustificativaRealizRealiz(itemNode.get("justificativaRealizado").asText());
            j.setJustificativaOrcRealiz(itemNode.get("justificativaOrcado").asText());
            j.setItemUpe(itemNode.get("itemUpe").asText());
            j.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            j.setStatusGestor(itemNode.get("statusGestor").asInt());
            j.setStatusEnvio(itemNode.get("statusEnvio").asInt());
            j.setPeriodoReferencia(itemNode.get("periodoReferencia").asInt());

            justificativas.add(j);
        }

        return justificativas;
    }

    public static List<IDespesasPrevistas> converterJsonParaDespesas(String json, boolean isAudit) throws IOException, SQLException, ParseException {
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        List<IDespesasPrevistas> despesas = new ArrayList<>();

        for (JsonNode itemNode : rootNode) {
            IDespesasPrevistas d = isAudit ? new DespesasPrevistasAudit() : new DespesasPrevistas();

            d.setIdDespesasPrevistas(itemNode.get("idDespesasPrevistas").asInt());
            d.setEventoRubrica(itemNode.get("eventoRubrica").asText());

            int numeroItem = itemNode.get("numeroItem").asInt();
            if (numeroItem > 0) {
                Item item = new Item();
                item.setIdItem(numeroItem);
                d.setItem(item);
            } else {
                throw new IllegalArgumentException("Item inválido ou não informado.");
            }

            d.setNumContratoNota(itemNode.get("numContratoNota").asText());
            d.setDescricaoContrato(itemNode.get("descricaoContrato").asText());

            String dataVencimentoStr = itemNode.get("dataVencimento").asText();
            if (dataVencimentoStr != null && !dataVencimentoStr.isEmpty()) {
                Date dataVencimento = new SimpleDateFormat("yyyy-MM-dd").parse(dataVencimentoStr);
                d.setDataVencimento(dataVencimento);
            }

            d.setObservacao(itemNode.get("observacao").asText());
            d.setMesPrevisto(itemNode.get("mesPrevisto").asInt());

            d.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//          precisa por gestor e status
//            d.setStatusEnvio(itemNode.get("statusEnvio").asInt());
            d.setStatusGestor(itemNode.get("statusGestor").asInt());

            despesas.add(d);
        }

        return despesas;
    }

    public static List<IDispendio> converterJsonParaDispendios(String json, boolean isAudit) throws IOException, SQLException, ParseException {
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(json);
        List<IDispendio> dispendios = new ArrayList<>();

        for (JsonNode itemNode : rootNode) {
            IDispendio d = isAudit ? new DispendioAudit() : new Dispendio();

            d.setIdDispendio(itemNode.get("idDispendio").asInt());
            d.setNaturezaDespesa(itemNode.get("naturezaDespesa").asText());

            d.setSituacaoDespesa(itemNode.hasNonNull("situacaoDespesa") ? itemNode.get("situacaoDespesa").asText() : null);
            d.setAlcadaDespesa(itemNode.hasNonNull("alcadaDespesa") ? itemNode.get("alcadaDespesa").asText() : null);

            String dataDeliberacaoStr = itemNode.get("dataDeliberacao").asText();
            if (dataDeliberacaoStr != null && !dataDeliberacaoStr.isEmpty()) {
                Date dataDeliberacao = new SimpleDateFormat("yyyy-MM-dd").parse(dataDeliberacaoStr);
                d.setDataDeliberacao(dataDeliberacao);
            }

            d.setIndicePrevisto(itemNode.get("indicePrevisto").asDouble());
            d.setJaneiro(itemNode.get("janeiro").asDouble());
            d.setFevereiro(itemNode.get("fevereiro").asDouble());
            d.setMarco(itemNode.get("marco").asDouble());
            d.setAbril(itemNode.get("abril").asDouble());
            d.setMaio(itemNode.get("maio").asDouble());
            d.setJunho(itemNode.get("junho").asDouble());
            d.setJulho(itemNode.get("julho").asDouble());
            d.setAgosto(itemNode.get("agosto").asDouble());
            d.setSetembro(itemNode.get("setembro").asDouble());
            d.setOutubro(itemNode.get("outubro").asDouble());
            d.setNovembro(itemNode.get("novembro").asDouble());
            d.setDezembro(itemNode.get("dezembro").asDouble());

            d.setFuncionario(FuncionarioService.obterFuncionario(null, itemNode.get("chaveFuncionario").asText()));
//            sera que precisa?
//            d.setStatusGestor(itemNode.get("statusGestor").asInt());
//            d.setStatusEnvio(itemNode.get("statusEnvio").asInt());
            d.setAnoReferencia(itemNode.get("anoReferencia").asInt());

            // Se quiser associar a DespesaPrevista, pode fazer algo assim:
            if (itemNode.has("idDespesasPrevistas")) {
                Integer idDespesa = itemNode.get("idDespesasPrevistas").asInt();
                IDespesasPrevistas dp = isAudit ? new DespesasPrevistasAudit() : new DespesasPrevistas();
                dp.setIdDespesasPrevistas(idDespesa);
                d.setDespesasPrevistas(dp);
            }

            dispendios.add(d);
        }

        return dispendios;
    }

    public static List<IPremissa> converterJsonParaPremissas(String json) throws IOException, ParseException, SQLException {
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootArray = objectMapper.readTree(json);

        List<IPremissa> premissas = new ArrayList<>();

        if (rootArray.isArray()) {
            for (JsonNode rootNode : rootArray) {
                IPremissa premissa = new Premissa();

                premissa.setIdPremissa(rootNode.has("idPremissa") ? rootNode.get("idPremissa").asInt() : 0);
                premissa.setPremissa(rootNode.has("premissa") ? rootNode.get("premissa").asText() : null);
                premissa.setStatusGestor(rootNode.has("statusGestor") ? rootNode.get("statusGestor").asInt() : 0);

                String chaveFuncionario = rootNode.has("chaveFuncionario") ? rootNode.get("chaveFuncionario").asText() : "";
                if (!chaveFuncionario.isEmpty()) {
                    premissa.setFuncionario(FuncionarioService.obterFuncionario(null, chaveFuncionario));
                }

                int dependenciaPrefixo = rootNode.has("dependenciaPrefixo") ? rootNode.get("dependenciaPrefixo").asInt() : 0;
                if (dependenciaPrefixo > 0) {
                    premissa.setDependencia(DependenciaService.obterDependenciaPeloPrefixo(null, dependenciaPrefixo));
                }

                premissas.add(premissa);
            }
        } else {
            // Caso não seja array, tenta converter como objeto único
            IPremissa premissa = new Premissa();

            premissa.setIdPremissa(rootArray.has("idPremissa") ? rootArray.get("idPremissa").asInt() : 0);
            premissa.setPremissa(rootArray.has("premissa") ? rootArray.get("premissa").asText() : null);
            premissa.setStatusGestor(rootArray.has("statusGestor") ? rootArray.get("statusGestor").asInt() : 0);

            String chaveFuncionario = rootArray.has("chaveFuncionario") ? rootArray.get("chaveFuncionario").asText() : "";
            if (!chaveFuncionario.isEmpty()) {
                premissa.setFuncionario(FuncionarioService.obterFuncionario(null, chaveFuncionario));
            }

            int dependenciaPrefixo = rootArray.has("dependenciaPrefixo") ? rootArray.get("dependenciaPrefixo").asInt() : 0;
            if (dependenciaPrefixo > 0) {
                premissa.setDependencia(DependenciaService.obterDependenciaPeloPrefixo(null, dependenciaPrefixo));
            }

            premissas.add(premissa);
        }

        return premissas;
    }

}
