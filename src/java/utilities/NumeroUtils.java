package utilities;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NumeroUtils {

    /**
     * Esse método transforma um Double em uma String formatada
     *
     * Formata um Double em uma String inserindo um ponto a cada 3 caracteres e substituindo o ponto das casas decimais por uma virgula. ex: 1234567.89 -> 1.234.567,89
     *
     * @param num numero do tipo Double
     * @return string formatada
     */
    public static String doubleParaString(Double num) {
        String numeroFormatado = String.format("%.2f", num);
        String regex = "(?<=\\d)(?=(\\d{3})+(?!\\d))";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(numeroFormatado);
        return matcher.replaceAll("\\.");
    }

    /**
     * Esse método transforma uma String em um Double
     *
     * Recebe uma String numérica formatada (ex: '1.234.567,89'), remove os pontos, substitui a virgula por um ponto e transforma em um objeto do tipo Double
     *
     * @param numString String no formato 1.234.567,89 ou 1234567.89 ou 1234567,89
     * @return numero passado, mas no tipo Double
     */
    public static Double stringParaDouble(String numString) {

        // Corrige para evitar erro ao passar "null" como string
        if (numString == null || "null".equalsIgnoreCase(numString.trim())) {
            return null; // Retorna null corretamente
        }

        if (numString.isEmpty()) {
            return 0.0; // Retorna 0.0 para string vazia
        }

        String stringFormatada = numString.trim();
        int lastCommaIndex = stringFormatada.lastIndexOf(",");

        // Se contém vírgula mas não contém ponto, pode ser formato brasileiro OU americano sem centavos
        if (stringFormatada.contains(",") && !stringFormatada.contains(".")) {
            // Se há exatamente 2 dígitos após a vírgula, é um decimal brasileiro
//            System.out.println("stringFormatada.length(): " + stringFormatada.length());
//            System.out.println("lastCommaIndex: " + lastCommaIndex);
            if (stringFormatada.length() - lastCommaIndex >= 2 && stringFormatada.length() - lastCommaIndex <= 3) {
                stringFormatada = stringFormatada.replace(",", "."); // Ajusta corretamente para formato numérico
            } else {
                stringFormatada = stringFormatada.replace(",", ""); // Remove separador de milhar
            }
        } // Se contém vírgula e ponto (formato americano), removemos o separador de milhar
        else if (stringFormatada.contains(",") && stringFormatada.lastIndexOf(",") < stringFormatada.lastIndexOf(".")) {
            stringFormatada = stringFormatada.replace(",", ""); // Remove vírgula do separador de milhar
        } // Se contém ponto e vírgula (formato brasileiro), removemos o separador de milhar
        else if (stringFormatada.contains(".") && stringFormatada.contains(",")) {
            stringFormatada = stringFormatada.replace(".", "").replace(",", "."); // Ajusta corretamente para formato numérico
        } // Se contém ponto mas não contém vírgula, é um número brasileiro com separador de milhar
        else if (stringFormatada.contains(".") && !stringFormatada.contains(",")) {
            // Apenas remove o ponto se houver mais de três dígitos após ele (indicação de separador de milhar)
            if (stringFormatada.length() - stringFormatada.lastIndexOf(".") > 3) {
                stringFormatada = stringFormatada.replace(".", ""); // Remove separador de milhar
            }
        }

        return Double.parseDouble(stringFormatada);
    }
    
    public static int stringParaInt(String numString) {
        if (numString.isEmpty()) {
            return -1;
        }
        String stringFormatada = numString.trim();
        String stringSemPonto = stringFormatada.replaceAll("\\.", "");
        return Integer.parseInt(stringSemPonto);
    }

}