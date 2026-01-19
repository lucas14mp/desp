package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import models.Dependencia;
import models.GrupoItem;
import models.Item;
import services.DependenciaService;
import services.GrupoItemService;

public class ItemDAO {

    public Item getItemById(Connection conn, Connection conndb2, int id) throws SQLException {

        boolean verificaConexao = false;
        boolean verificaConexao2 = false;
        try {
            if (conn == null || conn.isClosed()) {
                verificaConexao = true;
                conn = Conexao.conectar();
            }

            if (conndb2 == null || conndb2.isClosed()) {
                verificaConexao2 = true;
                conndb2 = Conexao.conectarDB2();
            }

        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }

        String sql = "SELECT\n"
                + " t1.CD_ITEM_ORCO,\n"
                + " t1.CD_GR_ITEM_ORCO,\n"
                + " t1.NM_ITEM_ORCO,\n"
                + " t2.CD_PRF_DEPE\n"
                + "FROM\n"
                + " DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON\n"
                + " t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON\n"
                + " t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + " t3.AA_REF_DSP = ?\n"//teste
                + " AND t3.MM_REF_DSP <= 12\n"
                + " AND t3.CD_TIP_CNSO = 100\n"
                + " AND t3.CD_TIP_DADO = 75\n"
                + " AND t1.CD_ITEM_ORCO = ?;";
        
        LocalDate hoje = LocalDate.now();
        int anoAtual = hoje.getYear();

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoAtual);
            pst.setInt(2, id);
            try ( ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    Item item = new Item();
                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    GrupoItem grupoItem = GrupoItemService.obterGrupoItemPeloId(rs.getInt("CD_GR_ITEM_ORCO"));
                    item.setGrupoItem(grupoItem);
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("CD_PRF_DEPE"));
                    item.setDependencia(dependencia);
                    return item;
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(FuncionarioDAO.class.getName()).log(Level.SEVERE, null, ex);
        } finally {

            if (verificaConexao && conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

            if (verificaConexao2 && conndb2 != null) {
                try {
                    conndb2.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

        }
        return null;
    }

    public Item getItemByIdPropOrc(Connection conn, Connection conndb2, int id) throws SQLException {
        boolean verificaConexao = false;
        boolean verificaConexao2 = false;
        try {
            if (conn == null || conn.isClosed()) {
                verificaConexao = true;
                conn = Conexao.conectar();
            }

            if (conndb2 == null || conndb2.isClosed()) {
                verificaConexao2 = true;
                conndb2 = Conexao.conectarDB2();
            }

        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }

        String sql = "SELECT\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.CD_GR_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE\n"
                + "FROM DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "   t3.CD_TIP_CNSO = 100\n"
                + "  AND t3.CD_TIP_DADO = 75\n"
                + "  AND t1.CD_ITEM_ORCO = ?;";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, id);
            try ( ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    Item item = new Item();
                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    GrupoItem grupoItem = GrupoItemService.obterGrupoItemPeloId(rs.getInt("CD_GR_ITEM_ORCO"));
                    item.setGrupoItem(grupoItem);
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("CD_PRF_DEPE"));
                    item.setDependencia(dependencia);
                    return item;
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(FuncionarioDAO.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (verificaConexao && conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (verificaConexao2 && conndb2 != null) {
                try {
                    conndb2.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return null;
    }

    public List<Item> getItensByDependencia(int idDependencia) throws SQLException {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    SUM(t3.VL_DSP_ORCD) AS ORCD,\n"
                + "    SUM(t3.VL_DSP_RLZD) AS RLZD,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON\n"
                + "    t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON\n"
                + "    t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.AA_REF_DSP = ?\n"
                + "    AND t3.MM_REF_DSP <= 12\n"
                + "    AND t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "    AND (t3.VL_DSP_RLZD <> 0 OR t3.VL_DSP_ORCD <> 0)\n"
                + "    AND t2.CD_PRF_DEPE = ?\n"
                + "GROUP BY\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO;";
        
        LocalDate hoje = LocalDate.now();
        int anoAtual = hoje.getYear();
        try ( Connection conn = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, anoAtual);
            pst.setInt(2, idDependencia);
            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(null, idDependencia);

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setDependencia(dependencia);
                    item.setGrupoItem(grupoItem);
                    System.out.println("item:   " + item) ;
                    items.add(item);
                }
            }
        }
        return items;
    }

    
    public List<Item> getItensByDependenciaPropOrc(int idDependencia) throws SQLException {
        List<Item> items = new ArrayList<>();

        // Montagem da SQL
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ")
           .append("    t1.CD_ITEM_ORCO, ")
           .append("    t1.NM_ITEM_ORCO, ")
           .append("    t2.CD_PRF_DEPE, ")
           .append("    SUM(t3.VL_DSP_ORCD) AS ORCD, ")
           .append("    SUM(t3.VL_DSP_RLZD) AS RLZD, ")
           .append("    t2.CD_GR_ITEM_ORCO, ")
           .append("    t2.NM_GR_ITEM_ORCO ")
           .append("FROM DB2PDB.ITEM_ORCO t1 ")
           .append("INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO ")
           .append("INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO ")
           .append("WHERE t3.CD_TIP_CNSO = 100 ")
           .append("  AND t3.CD_TIP_DADO = 75 ")
           .append("  AND t2.CD_PRF_DEPE = ? ");

        // Para dependências diferentes de 5090 e 8550 aplica filtro adicional por ano/mês/valores
        boolean aplicaFiltroAnoMesValores = (idDependencia != 5090 && idDependencia != 8550);
        if (aplicaFiltroAnoMesValores) {
            sql.append("  AND t3.AA_REF_DSP = ? ")
               .append("  AND t3.MM_REF_DSP <= 12 ")
               .append("  AND (t3.VL_DSP_RLZD <> 0 OR t3.VL_DSP_ORCD <> 0) ");
        }

        sql.append("GROUP BY ")
           .append("    t1.CD_ITEM_ORCO, t1.NM_ITEM_ORCO, ")
           .append("    t2.CD_PRF_DEPE, t2.CD_GR_ITEM_ORCO, t2.NM_GR_ITEM_ORCO");

        int anoAtual = java.time.LocalDate.now().getYear();

        try (Connection conn = Conexao.conectarDB2();
             PreparedStatement pst = conn.prepareStatement(sql.toString())) {

            // Define parâmetros conforme a quantidade de '?' na SQL final
            int idx = 1;
            pst.setInt(idx++, idDependencia);     // 1º parâmetro: sempre presente

            if (aplicaFiltroAnoMesValores) {
                pst.setInt(idx++, anoAtual);      // 2º parâmetro: só quando o filtro foi incluído
            }

            // Busca a Dependência apenas uma vez (evita custo dentro do loop)
            Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(null, idDependencia);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    GrupoItem grupoItem = new GrupoItem();
                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    Item item = new Item();
                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setDependencia(dependencia);
                    item.setGrupoItem(grupoItem);

                    // (Opcional) se precisar dos agregados:
//                     BigDecimal orcado = rs.getBigDecimal("ORCD");
//                     BigDecimal realizado = rs.getBigDecimal("RLZD");
//                     item.setValorOrcado(orcado);
//                     item.setValorRealizado(realizado);

                    items.add(item);
                }
            }
        }

        return items;
    }


    public List<Item> getAllItens() {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    SUM(t3.VL_DSP_ORCD) AS ORCD,\n"
                + "    SUM(t3.VL_DSP_RLZD) AS RLZD,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON\n"
                + "    t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON\n"
                + "    t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.AA_REF_DSP = ?\n"
                + "    AND t3.MM_REF_DSP <= ?\n"
                + "    AND t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "    AND (\n"
                + "        t2.CD_PRF_DEPE IN (5090, 8550)\n"
                + "        OR (t3.VL_DSP_RLZD <> 0 OR t3.VL_DSP_ORCD <> 0)\n"
                + "    )\n"
                + "    AND t2.CD_GR_ITEM_ORCO <> 52\n"
                + "GROUP BY\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO;";

        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        try ( Connection conn = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, anoAtual);
            pst.setInt(2, mesAtual);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(null, rs.getInt("CD_PRF_DEPE"));

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setDependencia(dependencia);
                    item.setGrupoItem(grupoItem);
                    items.add(item);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(ItemDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return items;
    }

    public List<Item> getAllItensPropOrc() {
        List<Item> items = new ArrayList<>();

        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ")
                .append("    t1.CD_ITEM_ORCO, ")
                .append("    t1.NM_ITEM_ORCO, ")
                .append("    t2.CD_PRF_DEPE, ")
                .append("    SUM(t3.VL_DSP_ORCD) AS ORCD, ")
                .append("    SUM(t3.VL_DSP_RLZD) AS RLZD, ")
                .append("    t2.CD_GR_ITEM_ORCO, ")
                .append("    t2.NM_GR_ITEM_ORCO ")
                .append("FROM DB2PDB.ITEM_ORCO t1 ")
                .append("INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO ")
                .append("INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO ")
                .append("WHERE t3.CD_TIP_CNSO = 100 AND t3.CD_TIP_DADO = 75 AND t2.CD_GR_ITEM_ORCO <> 52 ");

        // Aqui está a lógica especial:
        sql.append("AND ( ");
        sql.append("    t2.CD_PRF_DEPE IN (5090, 8550) "); // Dependências especiais
        sql.append("    OR ( ");
        sql.append("        t3.AA_REF_DSP = ? AND t3.MM_REF_DSP <= ? "); // Ano e mês para demais
        sql.append("        AND (t3.VL_DSP_RLZD <> 0 OR t3.VL_DSP_ORCD <> 0) ");
        sql.append("    ) ");
        sql.append(") ");

        sql.append("GROUP BY t1.CD_ITEM_ORCO, t1.NM_ITEM_ORCO, t2.CD_PRF_DEPE, t2.CD_GR_ITEM_ORCO, t2.NM_GR_ITEM_ORCO");

        try ( Connection conn = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql.toString())) {

            pst.setInt(1, anoAtual);
            pst.setInt(2, mesAtual);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(null, rs.getInt("CD_PRF_DEPE"));

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setDependencia(dependencia);
                    item.setGrupoItem(grupoItem);
                    items.add(item);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(ItemDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return items;
    }
}
