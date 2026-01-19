package dao;

import conexao.Conexao;
import models.Dependencia;
import models.GrupoItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import services.DependenciaService;
 
public class GrupoItemDAO {

    public GrupoItem getGrupoItemById(int id) throws SQLException {
        String sql = "SELECT CD_GR_ITEM_ORCO, NM_GR_ITEM_ORCO, CD_PRF_DEPE FROM DB2PDB.GR_ITEM_ORCO WHERE CD_GR_ITEM_ORCO = ?";
        try (Connection conn = Conexao.conectarDB2(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    GrupoItem grupoItem = new GrupoItem();
                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(null, rs.getInt("CD_PRF_DEPE"));
                    grupoItem.setDependencia(dependencia);

                    return grupoItem;
                }
            }
        }
        return null;
    }

    public List<GrupoItem> getGrupoItensByDependencia(int dependencia) {
        List<GrupoItem> grupoItens = new ArrayList<>();
        String sql = "SELECT CD_GR_ITEM_ORCO, NM_GR_ITEM_ORCO, CD_PRF_DEPE FROM DB2PDB.GR_ITEM_ORCO WHERE CD_PRF_DEPE = ?";
        try (Connection conn = Conexao.conectarDB2(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, dependencia);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    GrupoItem grupoItem = new GrupoItem();
                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(DependenciaService.obterDependenciaPeloPrefixo(null, rs.getInt("CD_PRF_DEPE")));
                    grupoItens.add(grupoItem);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(GrupoItemDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return grupoItens;
    }

    public List<GrupoItem> getAllGrupoItems() {
        List<GrupoItem> grupoItems = new ArrayList<>();
        String sql = "SELECT CD_GR_ITEM_ORCO, NM_GR_ITEM_ORCO, CD_PRF_DEPE FROM DB2PDB.GR_ITEM_ORCO";

    try (Connection conn = Conexao.conectarDB2(); PreparedStatement pst = conn.prepareStatement(sql)) {
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    GrupoItem grupoItem = new GrupoItem();
                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(null, rs.getInt("CD_PRF_DEPE"));
                    grupoItem.setDependencia(dependencia);

                    grupoItems.add(grupoItem);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(GrupoItemDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return grupoItems;
    }
}
