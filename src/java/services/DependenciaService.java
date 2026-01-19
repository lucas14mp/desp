package services;

import dao.DependenciaDAO;
import models.Dependencia;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class DependenciaService {

    public static Dependencia obterDependenciaPeloPrefixo(Connection conn, int prefixo) throws SQLException {
        DependenciaDAO dao = new DependenciaDAO();
        return dao.getDependenciaByPrefixo(conn, prefixo);
    }

    public static List<Integer> obterTodasDependencias() throws SQLException {
        DependenciaDAO dao = new DependenciaDAO();
        List<Dependencia> lista = dao.getTodasDependencias();
        return lista.stream().map(Dependencia::getPrefixo).collect(Collectors.toList());
    }
}
