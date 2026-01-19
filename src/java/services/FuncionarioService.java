package services;

import dao.FuncionarioDAO;
import models.Funcionario;
import java.sql.Connection;

public class FuncionarioService {

    public static void criarFuncionario(Funcionario funcionario) {
        FuncionarioDAO dao = new FuncionarioDAO();
        dao.addFuncionario(funcionario);
    }

    public static Funcionario obterFuncionario(Connection conn, String chave) {
        FuncionarioDAO dao = new FuncionarioDAO();
        return dao.getFuncionarioByChave(conn, chave);
    }

    public static boolean funcionarioExiste(String chave) {
        FuncionarioDAO dao = new FuncionarioDAO();
        return dao.funcionarioExiste(chave);
    }
}
