package services;

import dao.RealizadoUpeDAO;
import java.util.List;
import models.RealizadoUpe;
import java.sql.Connection;

public class RealizadoUpeService {

    public static List<RealizadoUpe> obterRealizadosPelaEmpresa(String itemUpe) {
        RealizadoUpeDAO dao = new RealizadoUpeDAO();
        return dao.getRealizadosByEmpresa(itemUpe);
    }
    
    public static List<RealizadoUpe> obterRealizadosJustificativaMesByEmpresa(Connection conn, Connection conndb2, String itemUpe, int mesRealizado, int anoRealizado) {
        RealizadoUpeDAO dao = new RealizadoUpeDAO();
        return dao.getRealizadosJustificativaMesByEmpresa(conn, conndb2, itemUpe, mesRealizado, anoRealizado);
    }
}
