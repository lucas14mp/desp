/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utilities;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author T1092408
 */
public class ComparacoesUtil {

    public static List<String> getParametrosTri() {
        LocalDate today = LocalDate.now();
        int currentQuarter = today.get(IsoFields.QUARTER_OF_YEAR);
        int currentMonth = today.getMonthValue();

        List<String> parametroTri = new ArrayList<>();
        List<Integer> mesesDoTrimestre = new ArrayList<>();

        switch (currentQuarter) {
            case 1:
                mesesDoTrimestre = List.of(1, 2, 3); // jan, fev, mar
                break;
            case 2:
                mesesDoTrimestre = List.of(4, 5, 6); // abr, mai, jun
                break;
            case 3:
                mesesDoTrimestre = List.of(7, 8, 9); // jul, ago, set
                break;
            case 4:
                mesesDoTrimestre = List.of(10, 11, 12); // out, nov, dez
                break;
        }

        for (int mes : mesesDoTrimestre) {
            if (mes < currentMonth) {
                parametroTri.add("realizado");
            } else {
                parametroTri.add("projetado");
            }
        }

        System.out.println("parametroTri: " + parametroTri);
        return parametroTri;
    }

    public static List<String> getParametrosSemestre() {
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonthValue();
        int currentSemester = (currentMonth <= 6) ? 1 : 2;

        List<String> parametroSemestre = new ArrayList<>();
        List<Integer> mesesDoSemestre = new ArrayList<>();

        switch (currentSemester) {
            case 1:
                mesesDoSemestre = List.of(1, 2, 3, 4, 5, 6); // jan a jun
                break;
            case 2:
                mesesDoSemestre = List.of(7, 8, 9, 10, 11, 12); // jul a dez
                break;
        }

        for (int mes : mesesDoSemestre) {
            if (mes < currentMonth) {
                parametroSemestre.add("realizado");
            } else {
                parametroSemestre.add("projetado");
            }
        }

        System.out.println("parametroSemestre: " + parametroSemestre);
        return parametroSemestre;
    }

    public static List<String> getParametrosAno() {
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonthValue();

        List<String> parametroAno = new ArrayList<>();

        for (int mes = 1; mes <= 12; mes++) {
            if (mes < currentMonth) {
                parametroAno.add("realizado");
            } else {
                parametroAno.add("projetado");
            }
        }

        System.out.println("parametroAno: " + parametroAno);
        return parametroAno;
    }

}
