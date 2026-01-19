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
import models.Empresa;
import models.RealizadoUpe;
import services.EmpresaService;

public class RealizadoUpeDAO {

    public List<RealizadoUpe> getRealizadosByEmpresa(String itemUpe) {
        Empresa empresa = EmpresaService.obterEmpresaPeloItemUpe(null, itemUpe);
        Integer prefixo = empresa.getPrefixo();
        String tipoEmpresa = empresa.getTipo();

        String sql = "SELECT \n"
                + "    t1.MM_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO,\n"
                + "    t1.AA_REF_DSP,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE,\n"
                + "    SUM(DISTINCT t1.VL_DSP_RLZD) AS VL_DSP_RLZD_TOTAL\n"
                + "FROM \n"
                + "    DB2PDB.FATO_DSP_BCO_ITEM t1\n"
                + "JOIN \n"
                + "    DB2PDB.ITEM_ORCO t2 \n"
                + "    ON t1.CD_ITEM_ORCO = t2.CD_ITEM_ORCO \n"
                + "    AND t1.CD_TIP_DADO = t2.CD_TIP_DADO\n"
                + "WHERE \n"
                + "	t1.AA_REF_DSP = ?\n"
                + "	AND t1.MM_REF_DSP <= ?\n"
                + "    AND t2.CD_TIP_DADO = 75\n"
                + "    AND t1.CD_TIP_CNSO = 100\n"
                + "    AND t2.CD_GR_ITEM_ORCO = 52\n"
                + "    AND t1.CD_PRF_DEPE = ?\n"
                + "    AND t2.CD_CLSC_ITEM_ORCO = ?\n"
                + "GROUP BY \n"
                + "    t1.MM_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO,\n"
                + "    t1.AA_REF_DSP,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE\n"
                + "ORDER BY \n"
                + "    t1.MM_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO;";

        LocalDate hoje = LocalDate.now();
        int diaAtual = hoje.getDayOfMonth();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();
        int mesRealizado, anoRealizado;
        if (diaAtual > 20) {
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

        List<RealizadoUpe> realizados = new ArrayList<>();

        try ( Connection conn = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, anoRealizado);
            pst.setInt(2, mesRealizado);
            pst.setInt(3, prefixo);
            pst.setString(4, tipoEmpresa.startsWith("Outras") ? "O" : "P");

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    RealizadoUpe realizado = new RealizadoUpe();
                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setMesRealizado(rs.getInt("MM_REF_DSP"));
                    realizado.setValor(rs.getDouble("VL_DSP_RLZD_TOTAL"));
                    realizado.setEmpresa(empresa);
                    realizados.add(realizado);
                }
            }
            
//            System.out.println("Ano: " + anoRealizado);
//            System.out.println("Mês início: " + mesRealizado);
//            System.out.println("Prefixo: " + prefixo);
//            System.out.println("Tipo empresa: " + (tipoEmpresa.startsWith("Outras") ? "O" : "P"));
        } catch (SQLException ex) {
            Logger.getLogger(OrcadoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }

        return realizados;
    }

    public List<RealizadoUpe> getRealizadosJustificativaMesByEmpresa(Connection conn, Connection conndb2, String itemUpe, int mesRealizado, int anoRealizado) {

        //VERIFICANDO SE A CONEXÃO ESTÁ NULA, SE SIM ELE ABRE A CONEXÃO AQUY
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

        Empresa empresa = EmpresaService.obterEmpresaPeloItemUpe(conn, itemUpe);
        Integer prefixo = empresa.getPrefixo();
        String tipoEmpresa = empresa.getTipo();
//aqui é so o mes
        String sql = "SELECT \n"
                + "    t1.MM_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO,\n"
                + "    t1.AA_REF_DSP,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE,\n"
                + "    SUM(DISTINCT t1.VL_DSP_RLZD) AS VL_DSP_RLZD_TOTAL\n"
                + "FROM \n"
                + "    DB2PDB.FATO_DSP_BCO_ITEM t1\n"
                + "JOIN \n"
                + "    DB2PDB.ITEM_ORCO t2 \n"
                + "    ON t1.CD_ITEM_ORCO = t2.CD_ITEM_ORCO \n"
                + "    AND t1.CD_TIP_DADO = t2.CD_TIP_DADO\n"
                + "WHERE \n"
                + "	t1.AA_REF_DSP = ?\n"
                + "	AND t1.MM_REF_DSP = ?\n"
                + "    AND t2.CD_TIP_DADO = 75\n"
                + "    AND t1.CD_TIP_CNSO = 100\n"
                + "    AND t2.CD_GR_ITEM_ORCO = 52\n"
                + "    AND t1.CD_PRF_DEPE = ?\n"
                + "    AND t2.CD_CLSC_ITEM_ORCO = ?\n"
                + "GROUP BY \n"
                + "    t1.MM_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO,\n"
                + "    t1.AA_REF_DSP,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE\n"
                + "ORDER BY \n"
                + "    t1.MM_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO;";

        List<RealizadoUpe> realizados = new ArrayList<>();
        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoRealizado);
            pst.setInt(2, mesRealizado);
            pst.setInt(3, prefixo);
            pst.setString(4, tipoEmpresa.startsWith("Outras") ? "O" : "P");

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    RealizadoUpe realizado = new RealizadoUpe();
                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setMesRealizado(rs.getInt("MM_REF_DSP"));
                    realizado.setValor(rs.getDouble("VL_DSP_RLZD_TOTAL"));
                    realizado.setEmpresa(empresa);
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

    public List<RealizadoUpe> getSomaRealizadosTrimestreByEmpresa(Connection conn, Connection conndb2, String itemUpe, int trimestre, int anoRealizado) {
        List<RealizadoUpe> realizados = new ArrayList<>();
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

        Empresa empresa = EmpresaService.obterEmpresaPeloItemUpe(conn, itemUpe);
        Integer prefixo = empresa.getPrefixo();
        String tipoEmpresa = empresa.getTipo();

        // Cálculo do mês inicial e final com base no trimestre
        int mesInicio = (trimestre - 1) * 3 + 1;
        int mesFim = mesInicio + 2;

        String sql = "SELECT \n"
                + "    t1.AA_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE,\n"
                + "    SUM( t1.VL_DSP_RLZD) AS VL_TOTAL\n"
                + "FROM \n"
                + "    DB2PDB.FATO_DSP_BCO_ITEM t1\n"
                + "JOIN \n"
                + "    DB2PDB.ITEM_ORCO t2 \n"
                + "    ON t1.CD_ITEM_ORCO = t2.CD_ITEM_ORCO \n"
                + "    AND t1.CD_TIP_DADO = t2.CD_TIP_DADO\n"
                + "WHERE \n"
                + "    t2.CD_TIP_DADO = 75\n"
                + "    AND t1.CD_TIP_CNSO = 100\n"
                + "    AND t1.AA_REF_DSP = ?\n"
                + "    AND t1.MM_REF_DSP BETWEEN ? AND ?\n"
                + "    AND t1.CD_PRF_DEPE = ?   \n"
                + "    AND t2.CD_GR_ITEM_ORCO = 52\n"
                + "    AND t2.CD_CLSC_ITEM_ORCO = ?\n"
                + "GROUP BY \n"
                + "    t1.AA_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE\n"
                + "ORDER BY \n"
                + "    t2.CD_CLSC_ITEM_ORCO;";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoRealizado);
            pst.setInt(2, mesInicio);
            pst.setInt(3, mesFim);
            pst.setInt(4, prefixo);
            pst.setString(5, tipoEmpresa.startsWith("Outras") ? "O" : "P");

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    RealizadoUpe realizado = new RealizadoUpe();
                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setValor(rs.getDouble("VL_TOTAL"));
                    realizado.setEmpresa(empresa);
                    realizados.add(realizado);
                }
            }
//
//            System.out.println("Ano: " + anoRealizado);
//            System.out.println("Mês início: " + mesInicio);
//            System.out.println("Mês fim: " + mesFim);
//            System.out.println("Prefixo: " + prefixo);
//            System.out.println("Tipo empresa: " + (tipoEmpresa.startsWith("Outras") ? "O" : "P"));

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
        System.out.println("realizados DAOOOOOOOOO" + realizados);
        return realizados;
    }

    public List<RealizadoUpe> getSomaRealizadosSemestreByEmpresa(Connection conn, Connection conndb2, String itemUpe, int semestre, int anoRealizado) {
        List<RealizadoUpe> realizados = new ArrayList<>();
        //VERIFICANDO SE A CONEXÃO ESTÁ NULA, SE SIM ELE ABRE A CONEXÃO AQUY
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

        Empresa empresa = EmpresaService.obterEmpresaPeloItemUpe(conn, itemUpe);
        Integer prefixo = empresa.getPrefixo();
        String tipoEmpresa = empresa.getTipo();

        int mesInicio = (semestre == 1) ? 1 : 7;
        int mesFim = mesInicio + 5;

        String sql = "SELECT \n"
                + "    t1.AA_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE,\n"
                + "    SUM( t1.VL_DSP_RLZD) AS VL_TOTAL\n"
                + "FROM \n"
                + "    DB2PDB.FATO_DSP_BCO_ITEM t1\n"
                + "JOIN \n"
                + "    DB2PDB.ITEM_ORCO t2 \n"
                + "    ON t1.CD_ITEM_ORCO = t2.CD_ITEM_ORCO \n"
                + "    AND t1.CD_TIP_DADO = t2.CD_TIP_DADO\n"
                + "WHERE \n"
                + "    t2.CD_TIP_DADO = 75\n"
                + "    AND t1.CD_TIP_CNSO = 100\n"
                + "    AND t1.AA_REF_DSP = ?\n"
                + "    AND t1.MM_REF_DSP BETWEEN ? AND ?\n"
                + "    AND t1.CD_PRF_DEPE = ?   \n"
                + "    AND t2.CD_GR_ITEM_ORCO = 52\n"
                + "    AND t2.CD_CLSC_ITEM_ORCO = ?\n"
                + "GROUP BY \n"
                + "    t1.AA_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE\n"
                + "ORDER BY \n"
                + "    t2.CD_CLSC_ITEM_ORCO;";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoRealizado);
            pst.setInt(2, mesInicio);
            pst.setInt(3, mesFim);
            pst.setInt(4, prefixo);
            pst.setString(5, tipoEmpresa.startsWith("Outras") ? "O" : "P");

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    RealizadoUpe realizado = new RealizadoUpe();

                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setValor(rs.getDouble("VL_TOTAL"));
                    realizado.setEmpresa(empresa);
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

    public List<RealizadoUpe> getSomaRealizadosAnoByEmpresa(Connection conn, Connection conndb2, String itemUpe, int anoRealizado) {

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

        Empresa empresa = EmpresaService.obterEmpresaPeloItemUpe(conn, itemUpe);
        Integer prefixo = empresa.getPrefixo();
        String tipoEmpresa = empresa.getTipo();

        String sql = "SELECT \n"
                + "    t1.AA_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE,\n"
                + "    SUM(t1.VL_DSP_RLZD) AS VL_TOTAL\n"
                + "FROM \n"
                + "    DB2PDB.FATO_DSP_BCO_ITEM t1\n"
                + "JOIN \n"
                + "    DB2PDB.ITEM_ORCO t2 \n"
                + "    ON t1.CD_ITEM_ORCO = t2.CD_ITEM_ORCO \n"
                + "    AND t1.CD_TIP_DADO = t2.CD_TIP_DADO\n"
                + "WHERE \n"
                + "    t2.CD_TIP_DADO = 75\n"
                + "    AND t1.CD_TIP_CNSO = 100\n"
                + "    AND t1.AA_REF_DSP = ?\n"
                + "    AND t1.CD_PRF_DEPE = ?\n"
                + "    AND t2.CD_GR_ITEM_ORCO = 52\n"
                + "    AND t2.CD_CLSC_ITEM_ORCO = ?\n"
                + "GROUP BY \n"
                + "    t1.AA_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE;";

        List<RealizadoUpe> realizados = new ArrayList<>();

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoRealizado);
            pst.setInt(2, prefixo);
            pst.setString(3, tipoEmpresa.startsWith("Outras") ? "O" : "P");

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    RealizadoUpe realizado = new RealizadoUpe();
                    realizado.setAnoRealizado(rs.getInt("AA_REF_DSP"));
                    realizado.setValor(rs.getDouble("VL_TOTAL"));
                    realizado.setEmpresa(empresa);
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
        }

        return realizados;
    }

}
