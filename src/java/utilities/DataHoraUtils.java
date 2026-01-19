package utilities;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import models.Projecao;
import models.ProjecaoUpe;

public class DataHoraUtils {

    public static ZonedDateTime convertToZonedDateTime(LocalDateTime localDateTime) {
        // Defina o fuso horário local
        ZoneId zoneId = ZoneId.of("America/Sao_Paulo");
        ZonedDateTime zonedDateTime = localDateTime.atZone(zoneId);
        System.out.println(zonedDateTime);
        return zonedDateTime;
    }

    public static Date formatStringToDate(String string) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date date = sdf.parse(string);
        return date;
    }

//Retorna uma string com os nomes dos meses a partir do mês inicial especificado. O mês inicial (1 para janeiro, 2 para fevereiro, etc.).
    public static String getColunas(int startMonth) {
        String[] months = {"janeiro", "fevereiro", "marco", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"};
        StringBuilder columns = new StringBuilder();
        for (int i = startMonth - 1; i < months.length; i++) {
            if (columns.length() > 0) {
                columns.append(", ");
            }
            columns.append(months[i]);
        }
        return columns.toString();
    }

//Define os valores de projeção para os meses a partir do mês inicial especificado, do objeto Projecao onde os valores serão definidos.O ResultSet contendo os valores dos meses. O mês inicial (1 para janeiro, 2 para fevereiro, etc.).
    public static void setProjecaoMeses(Projecao projecao, ResultSet rs, int startMonth) throws SQLException {
        String[] months = {"janeiro", "fevereiro", "marco", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"};
        for (int i = startMonth - 1; i < months.length; i++) {
            double value = rs.getDouble(months[i]);
            if (value != 0) {
                switch (months[i]) {
                    case "janeiro":
                        projecao.setJaneiro(value);
                        break;
                    case "fevereiro":
                        projecao.setFevereiro(value);
                        break;
                    case "marco":
                        projecao.setMarco(value);
                        break;
                    case "abril":
                        projecao.setAbril(value);
                        break;
                    case "maio":
                        projecao.setMaio(value);
                        break;
                    case "julho":
                        projecao.setJulho(value);
                        break;
                    case "junho":
                        projecao.setJunho(value);
                        break;
                    case "agosto":
                        projecao.setAgosto(value);
                        break;
                    case "setembro":
                        projecao.setSetembro(value);
                        break;
                    case "outubro":
                        projecao.setOutubro(value);
                        break;
                    case "novembro":
                        projecao.setNovembro(value);
                        break;
                    case "dezembro":
                        projecao.setDezembro(value);
                        break;
                }
            }

        }
    }
   
//Define os valores de projeção para os meses a partir do mês inicial especificado, do objeto Projecao onde os valores serão definidos.O ResultSet contendo os valores dos meses. O mês inicial (1 para janeiro, 2 para fevereiro, etc.).
    public static void setProjecaoUpeMeses(ProjecaoUpe projecaoUpe, ResultSet rs, int startMonth) throws SQLException {
        String[] months = {"janeiro", "fevereiro", "marco", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"};
        for (int i = startMonth - 1; i < months.length; i++) {
            double value = rs.getDouble(months[i]);
            if (value != 0) {
                switch (months[i]) {
                    case "janeiro":
                        projecaoUpe.setJaneiro(value);
                        break;
                    case "fevereiro":
                        projecaoUpe.setFevereiro(value);
                        break;
                    case "marco":
                        projecaoUpe.setMarco(value);
                        break;
                    case "abril":
                        projecaoUpe.setAbril(value);
                        break;
                    case "maio":
                        projecaoUpe.setMaio(value);
                        break;
                    case "julho":
                        projecaoUpe.setJulho(value);
                        break;
                    case "junho":
                        projecaoUpe.setJunho(value);
                        break;
                    case "agosto":
                        projecaoUpe.setAgosto(value);
                        break;
                    case "setembro":
                        projecaoUpe.setSetembro(value);
                        break;
                    case "outubro":
                        projecaoUpe.setOutubro(value);
                        break;
                    case "novembro":
                        projecaoUpe.setNovembro(value);
                        break;
                    case "dezembro":
                        projecaoUpe.setDezembro(value);
                        break;
                }
            }

        }
    }
}
