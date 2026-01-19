package services;

import dao.EmpresaDAO;
import java.util.List;
import models.Empresa;
import java.sql.Connection;

public class EmpresaService {
    
    public static List<Empresa> obterTodasEmpresas() {
        EmpresaDAO dao = new EmpresaDAO();
        return dao.getAllEmpresas();
    }
    
    public static Empresa obterEmpresaPeloItemUpe(Connection conn, String itemUpe) {
        EmpresaDAO dao = new EmpresaDAO();
        return dao.getEmpresaByItemUpe(conn, itemUpe);
    }
    
    public static List<Empresa> obterEmpresasPeloCodVisao(int codVisao) {
        EmpresaDAO dao = new EmpresaDAO();
        return dao.getEmpresasByCodVisao(codVisao);
    }
}
