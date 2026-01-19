package services;

import dao.GrupoItemDAO;
import java.sql.SQLException;
import java.util.List;
import models.GrupoItem;

public class GrupoItemService {

    public static GrupoItem obterGrupoItemPeloId(int id) throws SQLException {
        GrupoItemDAO dao = new GrupoItemDAO();
        return dao.getGrupoItemById(id);
    }

    public static List<GrupoItem> obterGrupoItensPorDependencia(int dependencia) throws SQLException {
        GrupoItemDAO dao = new GrupoItemDAO();
        return dao.getGrupoItensByDependencia(dependencia);
    }

    public static List<GrupoItem> obterTodosGrupos() {
        GrupoItemDAO dao = new GrupoItemDAO();
        return dao.getAllGrupoItems();
    }
}
