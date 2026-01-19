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
import java.util.stream.Collectors;
import models.Dependencia;
import models.GrupoItem;
import models.Item;
import models.Orcado;
import services.DependenciaService;
import services.ItemService;

public class OrcadoDAO {

    /**
     * Recupera uma lista de todos os objetos Orcado, que representam os valores orçados de itens orçamentários para o ano atual.
     *
     * @return uma lista de objetos Orcado contendo os valores orçados.
     */
    public List<Orcado> getAllOrcados() {
        List<Orcado> orcados = new ArrayList<>();
        String sql = "SELECT\n"
                + "    ? AS AA_REF_DSP,\n"
                + "    99 AS MM_REF_DSP,\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    SUM(t3.VL_DSP_ORCD) AS ORC,\n"
                + "    t2.CD_PRF_DEPE AS GESTOR\n"
                + "FROM\n"
                + "    DB2PDB.ITEM_ORCO t1\n"
                + "    INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "    INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "    t3.AA_REF_DSP >= ?\n"
                + "    AND t3.MM_REF_DSP <= 12\n"
                + "    AND t3.CD_TIP_CNSO = 100\n"
                + "    AND t3.CD_TIP_DADO = 75\n"
                + "GROUP BY\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE;";

        try ( Connection conn = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {
            LocalDate now = LocalDate.now();
            int anoAtual = now.getYear();
            pst.setInt(1, anoAtual);
            pst.setInt(2, anoAtual);
            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Orcado orcado = new Orcado();
                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setValor(rs.getDouble("ORC"));
                    orcado.setItem(ItemService.obterItemPorId(null, null, rs.getInt("CD_ITEM_ORCO")));
                    orcados.add(orcado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrcadoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return orcados;
    }

    /**
     * Recupera um objeto Orcado, que representa o valor orçado de um item orçamentário para o ano atual.
     *
     * @param idItem o ID do item para o qual o valor orçado será obtido.
     * @return um objeto Orcado contendo o valor orçado para o ano atual.
     */
    public Orcado getOrcadoByItem(int idItem) {
        String sql = "SELECT\n"
                + "	? AS AA_REF_DSP,\n"
                + "	SUM(t3.VL_DSP_ORCD) AS ORC,\n"
                + "	t1.CD_ITEM_ORCO,\n"
                + "	t1.NM_ITEM_ORCO,\n"
                + "	t2.CD_GR_ITEM_ORCO,\n"
                + "	t2.NM_GR_ITEM_ORCO,\n"
                + "	t2.CD_PRF_DEPE,\n"
                + "	99 AS MM_REF_DSP\n"
                + "FROM\n"
                + "	DB2PDB.ITEM_ORCO t1\n"
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON\n"
                + "	t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO\n"
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON\n"
                + "	t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO\n"
                + "WHERE\n"
                + "	t3.AA_REF_DSP = ?\n"
                + "	AND t3.MM_REF_DSP <= 12\n"
                + "	AND t3.CD_TIP_CNSO = 100\n"
                + "	AND t3.CD_TIP_DADO = 75\n"
                + "	AND t1.CD_ITEM_ORCO = ?\n"
                + "GROUP BY\n"
                + "	t1.CD_ITEM_ORCO,\n"
                + "	t1.NM_ITEM_ORCO,\n"
                + "	t2.CD_GR_ITEM_ORCO,\n"
                + "	t2.NM_GR_ITEM_ORCO,\n"
                + "	t2.CD_PRF_DEPE;";

        LocalDate hoje = LocalDate.now();
        int anoAtual = hoje.getYear();
        Orcado orcado = null;

        try ( Connection conn = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, anoAtual);
            pst.setInt(2, anoAtual);
            pst.setInt(3, idItem);

            try ( ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    orcado = new Orcado();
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

                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setValor(rs.getDouble("ORC"));
                    orcado.setItem(item);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrcadoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return orcado;
    }

    public List<Orcado> getOrcadosJustificativaMesByDependencia(Connection conn, Connection conndb2, int idDependencia, int mesOrcado, int anoOrcado) {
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
        List<Orcado> orcados = new ArrayList<>();
        String sql = "SELECT\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t3.MM_REF_DSP,\n"
                + "    SUM(t3.VL_DSP_ORCD) AS ORC,\n"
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
            pst.setInt(1, mesOrcado);
            pst.setInt(2, anoOrcado);
            pst.setInt(3, idDependencia);
            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Orcado orcado = new Orcado();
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

                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setMesOrcado(rs.getInt("MM_REF_DSP"));
                    orcado.setValor(rs.getDouble("ORC"));
                    orcado.setItem(item);
                    orcados.add(orcado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrcadoDAO.class.getName()).log(Level.SEVERE, null, ex);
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

        return orcados;
    }

    public List<Orcado> getAllOrcadosJustificativaMes(Connection conn, Connection conndb2, int mesOrcado, int anoOrcado) {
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

        List<Orcado> orcados = new ArrayList<>();
        String sql = "SELECT\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t3.MM_REF_DSP,\n"
                + "    SUM(t3.VL_DSP_ORCD) AS ORC,\n"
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
                + "GROUP BY\n"
                + "    t3.AA_REF_DSP,\n"
                + "    t3.MM_REF_DSP,\n"
                + "    t1.CD_ITEM_ORCO,\n"
                + "    t1.NM_ITEM_ORCO,\n"
                + "    t2.CD_GR_ITEM_ORCO,\n"
                + "    t2.NM_GR_ITEM_ORCO,\n"
                + "    t2.CD_PRF_DEPE;";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, mesOrcado);
            pst.setInt(2, anoOrcado);
            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Orcado orcado = new Orcado();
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

                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setMesOrcado(rs.getInt("MM_REF_DSP"));
                    orcado.setValor(rs.getDouble("ORC"));
                    orcado.setItem(item);
                    orcados.add(orcado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrcadoDAO.class.getName()).log(Level.SEVERE, null, ex);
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
        return orcados;
    }

    public List<Orcado> getSomaOrcadosTrimestreByDependencia(Connection conn, Connection conndb2, int idDependencia, int trimestre, int anoOrcado) {
        List<Orcado> orcadosPorItem = new ArrayList<>();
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

        // Cálculo do mês inicial e final com base no trimestre
        int mesInicio = (trimestre - 1) * 3 + 1;
        int mesFim = mesInicio + 2;

        String sql = "SELECT "
                + "    t1.CD_ITEM_ORCO, "
                + "    t1.NM_ITEM_ORCO, "
                + "    t2.CD_GR_ITEM_ORCO, "
                + "    t2.NM_GR_ITEM_ORCO, "
                + "    t2.CD_PRF_DEPE, "
                + "    t3.AA_REF_DSP, "
                + "    SUM(t3.VL_DSP_ORCD) AS VL_TOTAL "
                + "FROM "
                + "    DB2PDB.ITEM_ORCO t1 "
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO "
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO "
                + "WHERE "
                + "    t3.CD_TIP_CNSO = 100 "
                + "    AND t3.CD_TIP_DADO = 75 "
                + "    AND t3.AA_REF_DSP = ? "
                + "    AND t3.MM_REF_DSP BETWEEN ? AND ? "
                + "    AND t2.CD_PRF_DEPE = ? "
                + "GROUP BY "
                + "    t1.CD_ITEM_ORCO, "
                + "    t1.NM_ITEM_ORCO, "
                + "    t2.CD_GR_ITEM_ORCO, "
                + "    t2.NM_GR_ITEM_ORCO, "
                + "    t2.CD_PRF_DEPE, "
                + "    t3.AA_REF_DSP";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoOrcado);
            pst.setInt(2, mesInicio);
            pst.setInt(3, mesFim);
            pst.setInt(4, idDependencia);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Orcado orcado = new Orcado();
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

                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setValor(rs.getDouble("VL_TOTAL"));
                    orcado.setItem(item);

                    orcadosPorItem.add(orcado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrcadoDAO.class.getName()).log(Level.SEVERE, null, ex);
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

        return orcadosPorItem;
    }

    public List<Orcado> getSomaAllOrcadosTrimestre(Connection conn, Connection conndb2, int trimestre, int anoOrcado) {
        List<Orcado> orcados = new ArrayList<>();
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

        // Cálculo do mês inicial e final com base no trimestre
        int mesInicio = (trimestre - 1) * 3 + 1;
        int mesFim = mesInicio + 2;

        String sql = "SELECT "
                + "    t1.CD_ITEM_ORCO, "
                + "    t1.NM_ITEM_ORCO, "
                + "    t2.CD_GR_ITEM_ORCO, "
                + "    t2.NM_GR_ITEM_ORCO, "
                + "    t2.CD_PRF_DEPE, "
                + "    t3.AA_REF_DSP, "
                + "    SUM(t3.VL_DSP_ORCD) AS VL_TOTAL "
                + "FROM "
                + "    DB2PDB.ITEM_ORCO t1 "
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO "
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO "
                + "WHERE "
                + "    t3.CD_TIP_CNSO = 100 "
                + "    AND t3.CD_TIP_DADO = 75 "
                + "    AND t3.AA_REF_DSP = ? "
                + "    AND t3.MM_REF_DSP BETWEEN ? AND ? "
                + "GROUP BY "
                + "    t1.CD_ITEM_ORCO, "
                + "    t1.NM_ITEM_ORCO, "
                + "    t2.CD_GR_ITEM_ORCO, "
                + "    t2.NM_GR_ITEM_ORCO, "
                + "    t2.CD_PRF_DEPE, "
                + "    t3.AA_REF_DSP";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoOrcado);
            pst.setInt(2, mesInicio);
            pst.setInt(3, mesFim);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Orcado orcado = new Orcado();
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();

                    Dependencia dependencia = null;
                    try {
                        dependencia = DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("CD_PRF_DEPE"));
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

                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setValor(rs.getDouble("VL_TOTAL"));
                    orcado.setItem(item);

                    orcados.add(orcado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrcadoDAO.class.getName()).log(Level.SEVERE, null, ex);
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

        return orcados;
    }

    public List<Orcado> getSomaOrcadosSemestreByDependencia(Connection conn, Connection conndb2, int idDependencia, int semestre, int anoOrcado) {
        List<Orcado> orcadosPorItem = new ArrayList<>();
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

        int mesInicio = (semestre == 1) ? 1 : 7;
        int mesFim = mesInicio + 5;

        String sql = "SELECT "
                + "    t1.CD_ITEM_ORCO, "
                + "    t1.NM_ITEM_ORCO, "
                + "    t2.CD_GR_ITEM_ORCO, "
                + "    t2.NM_GR_ITEM_ORCO, "
                + "    t2.CD_PRF_DEPE, "
                + "    t3.AA_REF_DSP, "
                + "    SUM(t3.VL_DSP_ORCD) AS VL_TOTAL "
                + "FROM "
                + "    DB2PDB.ITEM_ORCO t1 "
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO "
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO "
                + "WHERE "
                + "    t3.CD_TIP_CNSO = 100 "
                + "    AND t3.CD_TIP_DADO = 75 "
                + "    AND t3.AA_REF_DSP = ? "
                + "    AND t3.MM_REF_DSP BETWEEN ? AND ? "
                + "    AND t2.CD_PRF_DEPE = ? "
                + "GROUP BY "
                + "    t1.CD_ITEM_ORCO, "
                + "    t1.NM_ITEM_ORCO, "
                + "    t2.CD_GR_ITEM_ORCO, "
                + "    t2.NM_GR_ITEM_ORCO, "
                + "    t2.CD_PRF_DEPE, "
                + "    t3.AA_REF_DSP";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoOrcado);
            pst.setInt(2, mesInicio);
            pst.setInt(3, mesFim);
            pst.setInt(4, idDependencia);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Orcado orcado = new Orcado();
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

                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setValor(rs.getDouble("VL_TOTAL"));
                    orcado.setItem(item);

                    orcadosPorItem.add(orcado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrcadoDAO.class.getName()).log(Level.SEVERE, null, ex);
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

        return orcadosPorItem;
    }

    public List<Orcado> getSomaAllOrcadosSemestre(Connection conn, Connection conndb2, int semestre, int anoOrcado) {
        List<Orcado> orcados = new ArrayList<>();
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

        int mesInicio = (semestre == 1) ? 1 : 7;
        int mesFim = mesInicio + 5;

        String sql = "SELECT "
                + "    t1.CD_ITEM_ORCO, "
                + "    t1.NM_ITEM_ORCO, "
                + "    t2.CD_GR_ITEM_ORCO, "
                + "    t2.NM_GR_ITEM_ORCO, "
                + "    t2.CD_PRF_DEPE, "
                + "    t3.AA_REF_DSP, "
                + "    SUM(t3.VL_DSP_ORCD) AS VL_TOTAL "
                + "FROM "
                + "    DB2PDB.ITEM_ORCO t1 "
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO "
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO "
                + "WHERE "
                + "    t3.CD_TIP_CNSO = 100 "
                + "    AND t3.CD_TIP_DADO = 75 "
                + "    AND t3.AA_REF_DSP = ? "
                + "    AND t3.MM_REF_DSP BETWEEN ? AND ? "
                + "GROUP BY "
                + "    t1.CD_ITEM_ORCO, "
                + "    t1.NM_ITEM_ORCO, "
                + "    t2.CD_GR_ITEM_ORCO, "
                + "    t2.NM_GR_ITEM_ORCO, "
                + "    t2.CD_PRF_DEPE, "
                + "    t3.AA_REF_DSP";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoOrcado);
            pst.setInt(2, mesInicio);
            pst.setInt(3, mesFim);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Orcado orcado = new Orcado();
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();

                    Dependencia dependencia = null;
                    try {
                        dependencia = DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("CD_PRF_DEPE"));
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

                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setValor(rs.getDouble("VL_TOTAL"));
                    orcado.setItem(item);

                    orcados.add(orcado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrcadoDAO.class.getName()).log(Level.SEVERE, null, ex);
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

        return orcados;
    }

    public List<Orcado> getSomaOrcadosAnoByDependencia(Connection conn, Connection conndb2, int idDependencia, int anoOrcado) {
       List<Orcado> orcadosPorItem = new ArrayList<>();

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

        
        String sql = "SELECT "
                + "    t1.CD_ITEM_ORCO, "
                + "    t1.NM_ITEM_ORCO, "
                + "    t2.CD_GR_ITEM_ORCO, "
                + "    t2.NM_GR_ITEM_ORCO, "
                + "    t2.CD_PRF_DEPE, "
                + "    t3.AA_REF_DSP, "
                + "    SUM(t3.VL_DSP_ORCD) AS VL_TOTAL "
                + "FROM "
                + "    DB2PDB.ITEM_ORCO t1 "
                + "INNER JOIN DB2PDB.GR_ITEM_ORCO t2 ON t1.CD_GR_ITEM_ORCO = t2.CD_GR_ITEM_ORCO "
                + "INNER JOIN DB2PDB.FATO_DSP_BCO_ITEM t3 ON t1.CD_ITEM_ORCO = t3.CD_ITEM_ORCO "
                + "WHERE "
                + "    t3.CD_TIP_CNSO = 100 "
                + "    AND t3.CD_TIP_DADO = 75 "
                + "    AND t3.AA_REF_DSP = ? "
                + "    AND t3.MM_REF_DSP BETWEEN 1 AND 12 "
                + "    AND t2.CD_PRF_DEPE = ? "
                + "GROUP BY "
                + "    t1.CD_ITEM_ORCO, "
                + "    t1.NM_ITEM_ORCO, "
                + "    t2.CD_GR_ITEM_ORCO, "
                + "    t2.NM_GR_ITEM_ORCO, "
                + "    t2.CD_PRF_DEPE, "
                + "    t3.AA_REF_DSP";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoOrcado);
            pst.setInt(2, idDependencia);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Orcado orcado = new Orcado();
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

                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setValor(rs.getDouble("VL_TOTAL"));
                    orcado.setItem(item);

                    orcadosPorItem.add(orcado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrcadoDAO.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (verificaConexao2 && conndb2 != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (verificaConexao && conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }

        return orcadosPorItem;
    }

    public List<Orcado> getSomaAllOrcadosAno(Connection conn, Connection conndb2, int anoOrcado) {
        List<Orcado> orcados = new ArrayList<>();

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
        
        String sql = "SELECT\n"
                + "    t3.AA_REF_DSP,\n"
                + "    SUM(t3.VL_DSP_ORCD) AS VL_TOTAL,\n"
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
            pst.setInt(1, anoOrcado);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Orcado orcado = new Orcado();
                    Item item = new Item();
                    GrupoItem grupoItem = new GrupoItem();

                    Dependencia dependencia = null;
                    try {
                        dependencia = DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("CD_PRF_DEPE"));
                    } catch (Exception e) {
                        // Dependência opcional
                    }

                    grupoItem.setIdGrupo(rs.getInt("CD_GR_ITEM_ORCO"));
                    grupoItem.setNomeGrupo(rs.getString("NM_GR_ITEM_ORCO"));
                    grupoItem.setDependencia(dependencia);

                    item.setIdItem(rs.getInt("CD_ITEM_ORCO"));
                    item.setNomeItem(rs.getString("NM_ITEM_ORCO"));
                    item.setGrupoItem(grupoItem);
                    item.setDependencia(dependencia);

                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setValor(rs.getDouble("VL_TOTAL"));
                    orcado.setItem(item);

                    orcados.add(orcado);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrcadoDAO.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (verificaConexao2 && conndb2 != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }

            }
            if (verificaConexao && conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }

        return orcados;
    }

}
