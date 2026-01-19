package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import models.Dependencia;
import models.GrupoItem;
import models.Item;
import models.Realizado;
import services.DependenciaService;
import services.ItemService;

public class RealizadoDAO {

    /**
     * Recupera uma lista de objetos Realizado, que representam os valores realizados de itens orçamentários em um determinado período.
     *
     * @return Uma lista de objetos Realizado contendo os valores realizados, o ano e mês de referência, e o item orçamentário correspondente.
     */
    public List<Realizado> getAllRealizados() {
        List<Realizado> realizados = new ArrayList<>();
        String sql = "SELECT\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t3.MM_REF_DSP,\n"
                + "    SUM(t3.VL_DSP_RLZD) AS REA,\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "    INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "    INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "    AND t3.MM_REF_DSP <= ?\n"
                + "    AND t3.AA_REF_DSP >= ?\n"
                + "GROUP BY\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t3.MM_REF_DSP,\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE;";

        LocalDate hoje = LocalDate.now();
        int diaAtual = hoje.getDayOfMonth();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();
        int mesRealizado, anoRealizado;
        if (diaAtual > 20) {
            if (mesAtual == 12) {
                return null;
            }
            mesRealizado = mesAtual;
            anoRealizado = anoAtual;
        } else {
            if (mesAtual == 1) {
                mesRealizado = 12;
                anoRealizado = anoAtual - 1;
            } else {
                mesRealizado = mesAtual - 1;
                anoRealizado = anoAtual;
            }
        }

        try ( Connection conn = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, mesRealizado);
            pst.setInt(2, anoRealizado);
            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Realizado realizado = new Realizado();
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(null, rs.getInt("CD_PRF_DEPE"));

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setGrupoItem(grupoItem);
                    item.setDependencia(dependencia);

                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setMesRealizado(rs.getInt("MM_REF_DSP"));
                    realizado.setValor(rs.getDouble("REA"));
                    realizado.setItem(item);
                    realizados.add(realizado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(RealizadoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return realizados;

    }

    /**
     * Recupera uma lista de objetos Realizado, que representam os valores realizados de itens orçamentários a partir do mês atual no ano atual..
     *
     * @param idItem o ID do item para o qual os realizados serão obtidos.
     * @return os valores realizados, de um item, do mês atual e dos meses passados do ano atual
     */
    public List<Realizado> getRealizadosDoAnoAtualByItem(int idItem) {
        List<Realizado> realizados = new ArrayList<>();
        String sql = "SELECT\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t3.MM_REF_DSP,\n"
                + "    t3.CD_ITEM_ORCO,\n"
                + "    SUM(t3.VL_DSP_RLZD) AS REA,\n"
                + "    t2.CD_PRF_DEPE AS GESTOR\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "    INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "    INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "    AND t3.MM_REF_DSP <= ?\n"
                + "    AND t3.AA_REF_DSP >= ?\n"
                + "    AND t1.CD_ITEM_ORCO = ?\n"
                + "GROUP BY\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t3.MM_REF_DSP,\n"
                + "    t3.CD_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE;";

        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        try ( Connection conn = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, mesAtual);
            pst.setInt(2, anoAtual);
            pst.setInt(3, idItem);
            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Realizado realizado = new Realizado();
                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setMesRealizado(rs.getInt("MM_REF_DSP"));
                    realizado.setValor(rs.getDouble("REA"));
                    realizado.setItem(ItemService.obterItemPorId(null, null, rs.getInt("CD_ITEM_ORCO")));
                    realizados.add(realizado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(RealizadoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return realizados;
    }

    public List<Realizado> getRealizadosDoAnoAtualByDependencia(int idDependencia) {
        List<Realizado> realizados = new ArrayList<>();
        String sql = "SELECT\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t3.MM_REF_DSP,\n"
                + "    SUM(t3.VL_DSP_RLZD) AS REA,\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON\n"
                + "    t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON\n"
                + "    t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "    AND t3.MM_REF_DSP <= ?\n"
                + "    AND t3.AA_REF_DSP >= ?\n"
                + "    AND t2.CD_PRF_DEPE = ?\n"
                + "GROUP BY\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t3.MM_REF_DSP,\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE;";

        LocalDate hoje = LocalDate.now();
        int diaAtual = hoje.getDayOfMonth();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();
        int mesRealizado, anoRealizado;
        if (diaAtual > 20) {
            if (mesAtual == 12) {
                return null;
            }
            mesRealizado = mesAtual;
            anoRealizado = anoAtual;
        } else {
            if (mesAtual == 1) {
                mesRealizado = 12;
                anoRealizado = anoAtual - 1;
            } else {
                mesRealizado = mesAtual - 1;
                anoRealizado = anoAtual;
            }
        }

        try ( Connection conn = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, mesRealizado);
            pst.setInt(2, anoRealizado);
            pst.setInt(3, idDependencia);
            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Realizado realizado = new Realizado();
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(null, rs.getInt("CD_PRF_DEPE"));

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setGrupoItem(grupoItem);
                    item.setDependencia(dependencia);

                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setMesRealizado(rs.getInt("MM_REF_DSP"));
                    realizado.setValor(rs.getDouble("REA"));
                    realizado.setItem(item);
                    realizados.add(realizado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(RealizadoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return realizados;
    }

    public List<Realizado> getRealizadosJustificativaMesByDependencia(Connection conn, Connection conndb2, int idDependencia, int mesRealizado, int anoRealizado) {
        System.out.println("CHEGOU NO DAO");//TIRA ESSE PRINT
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

        List<Realizado> realizados = new ArrayList<>();
        String sql = "SELECT\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t3.MM_REF_DSP,\n"
                + "    SUM(t3.VL_DSP_RLZD) AS REA,\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON\n"
                + "    t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON\n"
                + "    t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "    AND t3.MM_REF_DSP = ?\n"
                + "    AND t3.AA_REF_DSP = ?\n"
                + "    AND t2.CD_PRF_DEPE = ?\n"
                + "GROUP BY\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t3.MM_REF_DSP,\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE;";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, mesRealizado);
            pst.setInt(2, anoRealizado);
            pst.setInt(3, idDependencia);
            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Realizado realizado = new Realizado();
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("CD_PRF_DEPE"));

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setGrupoItem(grupoItem);
                    item.setDependencia(dependencia);

                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setMesRealizado(rs.getInt("MM_REF_DSP"));
                    realizado.setValor(rs.getDouble("REA"));
                    realizado.setItem(item);
                    realizados.add(realizado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(RealizadoDAO.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (verificaConexao && conndb2 != null) {
                try {
                    conndb2.close();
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
        return realizados;
    }

    public List<Realizado> getAllRealizadosJustificativaMes(Connection conn, Connection conndb2, int mesRealizado, int anoRealizado) {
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
        List<Realizado> realizados = new ArrayList<>();
        String sql = "SELECT\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t3.MM_REF_DSP,\n"
                + "    SUM(t3.VL_DSP_RLZD) AS REA,\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON\n"
                + "    t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON\n"
                + "    t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "    AND t3.MM_REF_DSP = ? \n"
                + "    AND t3.AA_REF_DSP = ?\n"
                + "GROUP BY\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t3.MM_REF_DSP,\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE;";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, mesRealizado);
            pst.setInt(2, anoRealizado);
            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Realizado realizado = new Realizado();
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("CD_PRF_DEPE"));

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setGrupoItem(grupoItem);
                    item.setDependencia(dependencia);

                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setMesRealizado(rs.getInt("MM_REF_DSP"));
                    realizado.setValor(rs.getDouble("REA"));
                    realizado.setItem(item);
                    realizados.add(realizado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(RealizadoDAO.class.getName()).log(Level.SEVERE, null, ex);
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
        return realizados;
    }
    
    public List<Realizado> getSomaRealizadosTrimestreByDependencia(Connection conn, Connection conndb2, int idDependencia, int trimestre, int anoRealizado) {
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
            e.printStackTrace();
        }

        List<Realizado> realizadosPorItem = new ArrayList<>();

        // Cálculo do mês inicial e final com base no trimestre
        int mesInicio = (trimestre - 1) * 3 + 1;
        int mesFim = mesInicio + 2;

        String sql = "SELECT\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    t3.AA_REF_DSP,\n"
                + "    SUM(t3.VL_DSP_RLZD) AS VL_TOTAL\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "    AND t3.AA_REF_DSP = ?\n"
                + "    AND t3.MM_REF_DSP BETWEEN ? AND ?\n"
                + "    AND t2.CD_PRF_DEPE = ?\n"
                + "GROUP BY\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    t3.AA_REF_DSP";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoRealizado);
            pst.setInt(2, mesInicio);
            pst.setInt(3, mesFim);
            pst.setInt(4, idDependencia);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Realizado realizado = new Realizado();
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("CD_PRF_DEPE"));

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setGrupoItem(grupoItem);
                    item.setDependencia(dependencia);

                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setValor(rs.getDouble("VL_TOTAL"));
                    realizado.setItem(item);

                    realizadosPorItem.add(realizado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(RealizadoDAO.class.getName()).log(Level.SEVERE, null, ex);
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

        return realizadosPorItem;
    }

    public List<Realizado> getSomaAllRealizadosTrimestre(Connection conn, Connection conndb2, int trimestre, int anoRealizado) {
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

        List<Realizado> realizados = new ArrayList<>();

        // Cálculo do mês inicial e final com base no trimestre
        int mesInicio = (trimestre - 1) * 3 + 1;
        int mesFim = mesInicio + 2;

        String sql = "SELECT\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    t3.AA_REF_DSP,\n"
                + "    SUM(t3.VL_DSP_RLZD) AS VL_TOTAL\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "    AND t3.AA_REF_DSP = ?\n"
                + "    AND t3.MM_REF_DSP BETWEEN ? AND ?\n"
                + "GROUP BY\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    t3.AA_REF_DSP";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoRealizado);
            pst.setInt(2, mesInicio);
            pst.setInt(3, mesFim);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Realizado realizado = new Realizado();
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();

                    Dependencia dependencia = null;
                    try {
                        dependencia = DependenciaService.obterDependenciaPeloPrefixo(null, rs.getInt("CD_PRF_DEPE"));
                    } catch (Exception e) {
                        // Logar ou ignorar
                    }

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setGrupoItem(grupoItem);
                    item.setDependencia(dependencia);

                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setValor(rs.getDouble("VL_TOTAL"));
                    realizado.setItem(item);

                    realizados.add(realizado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(RealizadoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }finally {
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

        return realizados;
    }

    public List<Realizado> getSomaRealizadosSemestreByDependencia(Connection conn, Connection conndb2, int idDependencia, int semestre, int anoRealizado) {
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
        List<Realizado> realizadosPorItem = new ArrayList<>();

        int mesInicio = (semestre == 1) ? 1 : 7;
        int mesFim = mesInicio + 5;

        String sql = "SELECT\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    t3.AA_REF_DSP,\n"
                + "    SUM(t3.VL_DSP_RLZD) AS VL_TOTAL\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "    AND t3.AA_REF_DSP = ?\n"
                + "    AND t3.MM_REF_DSP BETWEEN ? AND ?\n"
                + "    AND t2.CD_PRF_DEPE = ?\n"
                + "GROUP BY\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    t3.AA_REF_DSP";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoRealizado);
            pst.setInt(2, mesInicio);
            pst.setInt(3, mesFim);
            pst.setInt(4, idDependencia);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Realizado realizado = new Realizado();
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("CD_PRF_DEPE"));

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setGrupoItem(grupoItem);
                    item.setDependencia(dependencia);

                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
//                    orcado.setMesOrcado(semestre); // opcional: pode usar 1 ou 2 para indicar o semestre
                    realizado.setValor(rs.getDouble("VL_TOTAL"));
                    realizado.setItem(item);
                    realizadosPorItem.add(realizado);
                }

            }
        } catch (SQLException ex) {
            Logger.getLogger(RealizadoDAO.class.getName()).log(Level.SEVERE, null, ex);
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
        return realizadosPorItem;
    }

    public List<Realizado> getSomaAllRealizadosSemestre(Connection conn, Connection conndb2, int semestre, int anoRealizado) {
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

        List<Realizado> realizados = new ArrayList<>();

        int mesInicio = (semestre == 1) ? 1 : 7;
        int mesFim = mesInicio + 5;

        String sql = "SELECT\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    t3.AA_REF_DSP,\n"
                + "    SUM(t3.VL_DSP_RLZD) AS VL_TOTAL\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "    AND t3.AA_REF_DSP = ?\n"
                + "    AND t3.MM_REF_DSP BETWEEN ? AND ?\n"
                + "GROUP BY\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    t3.AA_REF_DSP";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoRealizado);
            pst.setInt(2, mesInicio);
            pst.setInt(3, mesFim);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Realizado realizado = new Realizado();
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();

                    Dependencia dependencia = null;
                    try {
                        dependencia = DependenciaService.obterDependenciaPeloPrefixo(null, rs.getInt("CD_PRF_DEPE"));
                    } catch (Exception e) {
                        // Logar ou ignorar
                    }

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setGrupoItem(grupoItem);
                    item.setDependencia(dependencia);

                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setValor(rs.getDouble("VL_TOTAL"));
                    realizado.setItem(item);

                    realizados.add(realizado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(RealizadoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }finally {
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

        return realizados;
    }

    public List<Realizado> getSomaRealizadosAnoByDependencia(Connection conn, Connection conndb2, int idDependencia, int anoRealizado) {
        List<Realizado> realizadosPorItem = new ArrayList<>();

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
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    t3.AA_REF_DSP,\n"
                + "    SUM(t3.VL_DSP_RLZD) AS VL_TOTAL\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "    AND t3.AA_REF_DSP = ?\n"
                + "    AND t3.MM_REF_DSP BETWEEN 1 AND 12\n"
                + "    AND t2.CD_PRF_DEPE = ?\n"
                + "GROUP BY\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE,\n"
                + "    t3.AA_REF_DSP";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoRealizado);
            pst.setInt(2, idDependencia);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Realizado realizado = new Realizado();
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("CD_PRF_DEPE"));

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setGrupoItem(grupoItem);
                    item.setDependencia(dependencia);

                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setValor(rs.getDouble("VL_TOTAL"));
                    realizado.setItem(item);

                    realizadosPorItem.add(realizado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(RealizadoDAO.class.getName()).log(Level.SEVERE, null, ex);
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

        return realizadosPorItem;
    }

    public List<Realizado> getSomaAllRealizadosJustificativaAno(Connection conn, Connection conndb2, int anoRealizado) {
        List<Realizado> realizados = new ArrayList<>();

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
                + "    t3.AA_REF_DSP,\n"
                + "    SUM(t3.VL_DSP_RLZD) AS VL_TOTAL,\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.AA_REF_DSP = ?\n"
                + "    AND t3.MM_REF_DSP BETWEEN 1 AND 12\n"
                + "    AND t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "GROUP BY\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoRealizado);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Realizado realizado = new Realizado();
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("CD_PRF_DEPE"));

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setGrupoItem(grupoItem);
                    item.setDependencia(dependencia);

                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setValor(rs.getDouble("VL_TOTAL"));
                    realizado.setItem(item);

                    realizados.add(realizado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(RealizadoDAO.class.getName()).log(Level.SEVERE, null, ex);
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

        return realizados;
    }

}