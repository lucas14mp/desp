package services;

import dao.OrcadoUpeDAO;
import java.sql.SQLException;
import java.util.List;
import models.OrcadoUpe;
import java.sql.Connection;

public class OrcadoUpeService {
    
    public static OrcadoUpe obterOrcadoPelaEmpresa(String itemUpe) {
        OrcadoUpeDAO dao = new OrcadoUpeDAO();
        return dao.getOrcadoUpeByEmpresa(itemUpe);
    }
    
    public static List<OrcadoUpe> obterOrcadosJustificativaMesByEmpresa(Connection conn, Connection conndb2, String itemUpe, int mesOrcado, int anoOrcado) throws SQLException {
        OrcadoUpeDAO dao = new OrcadoUpeDAO();
        return dao.getOrcadosJustificativaMesByEmpresa(conn, conndb2, itemUpe, mesOrcado, anoOrcado);
    }
}
