package services;

import dao.ItemDAO;
import models.Item;
import java.sql.SQLException;
import java.util.List;
import java.sql.Connection;

public class ItemService {

    public static Item obterItemPorId(Connection conn, Connection conndb2, int idItem) throws SQLException {
        ItemDAO dao = new ItemDAO();
        return dao.getItemById(conn, conndb2, idItem);
    }
    
    public static Item obterItemPorIdPropOrc(Connection conn, Connection conndb2, int idItem) throws SQLException {
        ItemDAO dao = new ItemDAO();
        return dao.getItemByIdPropOrc(conn, conndb2, idItem);
    }

    public static List<Item> obterItensPorDependencia(int dependencia) throws SQLException {
        ItemDAO dao = new ItemDAO();
        return dao.getItensByDependencia(dependencia);
    }
    public static List<Item> obterItensPorDependenciaPropOrc(int dependencia) throws SQLException {
        ItemDAO dao = new ItemDAO();
        return dao.getItensByDependenciaPropOrc(dependencia);
    }

    public static List<Item> obterTodosItens() {
        ItemDAO dao = new ItemDAO();
        return dao.getAllItens();
    }
    
    public static List<Item> obterTodosItensPropOrc() {
        ItemDAO dao = new ItemDAO();
        return dao.getAllItensPropOrc();
    }
    
   
}
