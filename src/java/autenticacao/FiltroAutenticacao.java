package autenticacao;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Filtro de autenticação para um sistema protegido por SSO (Single Sign-On).
 * <p>
 * Este filtro intercepta todas as requisições (`/*`) e verifica se o usuário está autenticado. Se a chave de autenticação estiver presente na sessão, a requisição é liberada. Se a requisição for para a rota de login (`/ProjetoDespesas/login`), ela também é permitida. Caso contrário, o usuário é redirecionado para a URL de login do SSO.
 * </p>
 */
public class FiltroAutenticacao implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession();
        //comentar as duas linhas abaixo antes de commitar ou implantar no servidor


//     session.setAttribute("chave", "F0169606");// diretoria disec
//     session.setAttribute("chave", "F6999653");// diretoria normal GER       
//     session.setAttribute("chave", "F0431849");// upe
//     session.setAttribute("chave", "F6013897");// upe GER 
//      session.setAttribute("chave", "F6768954");// dirco 
//    session.setAttribute("chave", "F3800867");// dined 
//     session.setAttribute("chave", "F6002434");// dined GER
//     session.setAttribute("chave", "F2257017");// direc ger
//     session.setAttribute("chave", "F3251507");// direc 
     

        // Obtém a chave de autenticação armazenada na sessão
        String chaveFuncionario = (String) session.getAttribute("chave");
        String uri = req.getRequestURI();

        // Se a chave estiver presente, permite a requisição prosseguir
        if (chaveFuncionario != null) {
            chain.doFilter(request, response);
        } // Se estiver na rota de login, permite a requisição para concluir autenticação
        else if (uri.equals("/ProjetoDespesas/login")) {
            chain.doFilter(request, response);
        } // Caso contrário, redireciona para a tela de login do SSO
        else {
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            httpResponse.sendRedirect(ConstantesSSO.URL_LOGIN);
        }
    }
}

