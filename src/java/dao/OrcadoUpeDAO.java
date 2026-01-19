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
import models.OrcadoUpe;
import services.EmpresaService;

public class OrcadoUpeDAO {
//OK

    public OrcadoUpe getOrcadoUpeByEmpresa(String itemUpe) {
        Empresa empresa = EmpresaService.obterEmpresaPeloItemUpe(null, itemUpe);
        Integer prefixo = empresa.getPrefixo();
        String tipoEmpresa = empresa.getTipo();

        String sql = "SELECT \n"
                + "    t1.AA_REF_DSP,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE,\n"
                + "    SUM(t1.VL_DSP_ORCD) AS ORC\n"
                + "FROM \n"
                + "    DB2PDB.FATO_DSP_BCO_ITEM t1\n"
                + "JOIN \n"
                + "    DB2PDB.ITEM_ORCO t2 \n"
                + "    ON t1.CD_ITEM_ORCO = t2.CD_ITEM_ORCO \n"
                + "    AND t1.CD_TIP_DADO = t2.CD_TIP_DADO\n"
                + "WHERE \n"
                + "    t1.AA_REF_DSP = ?\n"
                + "    AND t2.CD_TIP_DADO = 75\n"
                + "    AND t1.CD_TIP_CNSO = 100\n"
                + "    AND t2.CD_GR_ITEM_ORCO = 52\n"
                + "    AND t1.CD_PRF_DEPE = ?\n"
                + "    AND t2.CD_CLSC_ITEM_ORCO = ?\n"
                + "GROUP BY \n"
                + "    t1.AA_REF_DSP,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE;";
        LocalDate hoje = LocalDate.now();
        int anoAtual = hoje.getYear();
        OrcadoUpe orcado = null;

        try ( Connection conn = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, anoAtual);
            pst.setInt(2, prefixo);

            if (tipoEmpresa.startsWith("Outras")) {
                pst.setString(3, "O");
            } else if (tipoEmpresa.startsWith("Pessoal")) {
                pst.setString(3, "P");
            } else {
                throw new IllegalArgumentException("Tipo de empresa desconhecido: " + tipoEmpresa);
            }

            try ( ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    orcado = new OrcadoUpe();
                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setValor(rs.getDouble("ORC"));
                    orcado.setEmpresa(empresa);
                } else {
                    System.out.println("Nenhum dado encontrado para os critérios fornecidos.");
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrcadoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return orcado;
    }
//OK

    public List<OrcadoUpe> getOrcadosJustificativaMesByEmpresa(Connection conn, Connection conndb2, String itemUpe, int mesOrcado, int anoOrcado) {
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
                conn = Conexao.conectarDB2();
            }
        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }

        Empresa empresa = EmpresaService.obterEmpresaPeloItemUpe(conn, itemUpe);
        Integer prefixo = empresa.getPrefixo();
        String tipoEmpresa = empresa.getTipo();
        String sql = "SELECT \n"
                + "    t1.MM_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO,\n"
                + "    t1.AA_REF_DSP,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE,\n"
                + "    SUM(DISTINCT t1.VL_DSP_ORCD) AS ORC\n"
                + "FROM \n"
                + "    DB2PDB.FATO_DSP_BCO_ITEM t1\n"
                + "JOIN \n"
                + "    DB2PDB.ITEM_ORCO t2 \n"
                + "    ON t1.CD_ITEM_ORCO = t2.CD_ITEM_ORCO \n"
                + "    AND t1.CD_TIP_DADO = t2.CD_TIP_DADO\n"
                + "WHERE \n"
                + "    t1.AA_REF_DSP = ?\n"
                + "    AND t1.MM_REF_DSP = ?\n"
                + "    AND t2.CD_TIP_DADO = 75\n"
                + "    AND t1.CD_TIP_CNSO = 100\n"
                + "    AND t2.CD_GR_ITEM_ORCO = 52\n"
                + "    AND t1.CD_PRF_DEPE = ?\n"
                + "    AND t2.CD_CLSC_ITEM_ORCO = ?\n"
                + "GROUP BY \n"
                + "    t1.AA_REF_DSP,\n"
                + "    t1.MM_REF_DSP,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE,\n"
                + "    t2.CD_CLSC_ITEM_ORCO;";

        List<OrcadoUpe> orcados = new ArrayList<>();

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoOrcado);
            pst.setInt(2, mesOrcado);
            pst.setInt(3, prefixo);
            pst.setString(4, tipoEmpresa.startsWith("Outras") ? "O" : "P");
            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    OrcadoUpe orcado = new OrcadoUpe();

                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setMesOrcado(rs.getInt("MM_REF_DSP"));
                    orcado.setValor(rs.getDouble("ORC"));
                    orcado.setEmpresa(empresa);
                    System.out.println("ORÇADOOOOOOOOO: " + orcado);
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

    public List<OrcadoUpe> getSomaOrcadosTrimestreByEmpresa(Connection conn, Connection conndb2, String itemUpe, int trimestre, int anoOrcado) {
        List<OrcadoUpe> orcados = new ArrayList<>();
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

        Empresa empresa = EmpresaService.obterEmpresaPeloItemUpe(null, itemUpe);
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
                + "    SUM( t1.VL_DSP_ORCD) AS VL_TOTAL\n"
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
            pst.setInt(1, anoOrcado);
            pst.setInt(2, mesInicio);
            pst.setInt(3, mesFim);
            pst.setInt(4, prefixo);
            pst.setString(5, tipoEmpresa.startsWith("Outras") ? "O" : "P");

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    OrcadoUpe orcado = new OrcadoUpe();
                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setValor(rs.getDouble("VL_TOTAL"));
                    orcado.setEmpresa(empresa);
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

    public List<OrcadoUpe> getSomaOrcadosSemestreByEmpresa(Connection conn, Connection conndb2, String itemUpe, int semestre, int anoOrcado) {
        List<OrcadoUpe> orcados = new ArrayList<>();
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
                + "    SUM(t1.VL_DSP_ORCD) AS VL_TOTAL\n"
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
                + "    AND t1.CD_PRF_DEPE = ?\n"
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
            pst.setInt(1, anoOrcado);
            pst.setInt(2, mesInicio);
            pst.setInt(3, mesFim);
            pst.setInt(4, prefixo);
            pst.setString(5, tipoEmpresa.startsWith("Outras") ? "O" : "P");

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    OrcadoUpe orcado = new OrcadoUpe();
                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setValor(rs.getDouble("VL_TOTAL"));
                    orcado.setEmpresa(empresa);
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

    public List<OrcadoUpe> getSomaOrcadosAnoByEmpresa(Connection conn, Connection conndb2, String itemUpe, int anoOrcado) {
        List<OrcadoUpe> orcados = new ArrayList<>();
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

        String sql = "SELECT \n"
                + "    t1.AA_REF_DSP,\n"
                + "    t2.CD_CLSC_ITEM_ORCO,\n"
                + "    t1.CD_UOR_BB,\n"
                + "    t1.CD_PRF_DEPE,\n"
                + "    SUM(t1.VL_DSP_ORCD) AS VL_TOTAL\n"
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
                + "    t1.CD_PRF_DEPE";

        try ( PreparedStatement pst = conndb2.prepareStatement(sql)) {
            pst.setInt(1, anoOrcado);
            pst.setInt(2, prefixo);
            pst.setString(3, tipoEmpresa.startsWith("Outras") ? "O" : "P");

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    OrcadoUpe orcado = new OrcadoUpe();
                    orcado.setAnoOrcado(rs.getInt("AA_REF_DSP"));
                    orcado.setValor(rs.getDouble("VL_TOTAL"));
                    orcado.setEmpresa(empresa);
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

}
