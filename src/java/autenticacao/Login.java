package autenticacao;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import models.Funcionario;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.MediaType;
import org.json.JSONObject;
import services.DependenciaService;
import services.FuncionarioService;

@WebServlet("/login")
public class Login extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            String code = req.getParameter("code"); // Pega o code que é passado via url
            String accessToken = getAccessToken(code); // Pega o acess_token
            String informacoesJSON = getInformacoesUsuarioJSON(accessToken); // pega as informacoes do usuario mandadas pela API
            System.out.println("informacoesJSON: " + informacoesJSON);
            Funcionario funcionario = instanciarObjetoFuncionario(informacoesJSON); // instancia o objeto funcionario
            if (!FuncionarioService.funcionarioExiste(funcionario.getChave())) {
                FuncionarioService.criarFuncionario(funcionario);
            }
            HttpSession session = req.getSession(); // Gera um session para o usuário
            cadastrarUsuarioNaSessao(funcionario, session);
            //botao validar nao estava aparecendo para um gerente, esses sysout sao para testar
            System.out.println("LOG DESPESAS:");
            System.out.println(funcionario.getChave());
            res.sendRedirect("/ProjetoDespesas");
        } catch (RuntimeException e) {
            e.printStackTrace();
        } catch (SQLException ex) {
            Logger.getLogger(Login.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private String getAccessToken(String code) {
        OkHttpClient cliente = new OkHttpClient();
        String reqBodyString = "grant_type=" + ConstantesSSO.GRANT_TYPE
                + "&code=" + code
                + "&redirect_uri=" + ConstantesSSO.REDIRECT_URI;

        RequestBody reqBody = RequestBody.create(
                MediaType.parse("application/x-www-form-urlencoded"),
                reqBodyString
        );

        Request request = new Request.Builder()
                .url(ConstantesSSO.URL_ACCESS_TOKEN)
                .addHeader("Authorization", "Basic " + ConstantesSSO.CLIENT_ID_BASE64)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .post(reqBody)
                .build();
        try {
            Response response = cliente.newCall(request).execute();
            if (response.isSuccessful()) {
                String responseBody = response.body().string();
                return converterValorJsonParaString(responseBody, "access_token");
            }
            response.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "";
    }

    private String getInformacoesUsuarioJSON(String accessToken) {
        String informacoesJSON = "";
        OkHttpClient cliente = new OkHttpClient();
        Request request = new Request.Builder()
                .url(ConstantesSSO.URL_USER_INFO)
                .addHeader("Authorization", "Bearer " + accessToken)
                .post(RequestBody.create(MediaType.parse("application/x-www-form-urlencoded"), new byte[0]))
                .build();
        try {
            Response response = cliente.newCall(request).execute();
            if (response.isSuccessful()) {
                informacoesJSON = response.body().string();
            }
            response.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return informacoesJSON;
    }

    private Funcionario instanciarObjetoFuncionario(String json) throws SQLException {
        Funcionario funcionario = new Funcionario();
        funcionario.setChave(converterValorJsonParaString(json, "chave_usuario"));
        funcionario.setUorEquipe(Integer.parseInt(converterValorJsonParaString(json, "codigo_uor_equipe")));
        funcionario.setNome(converterValorJsonParaString(json, "nome_usuario"));
        int dependenciaId = Integer.parseInt(converterValorJsonParaString(json, "prefixo_dependencia"));
        funcionario.setDependencia(DependenciaService.obterDependenciaPeloPrefixo(null, dependenciaId));
        funcionario.setNomeGuerra(converterValorJsonParaString(json, "display_name"));
        funcionario.setUorDependencia(Integer.parseInt(converterValorJsonParaString(json, "codigo_uor_dependencia")));
        funcionario.setCargo(converterValorJsonParaString(json, "nome_comissao"));
        return funcionario;
    }
    
    private void cadastrarUsuarioNaSessao(Funcionario funcionario, HttpSession session) {
        session.setAttribute("chave", funcionario.getChave());
        session.setAttribute("uorEquipe", funcionario.getUorEquipe());
        session.setAttribute("nome", funcionario.getNome());
        session.setAttribute("dependencia", funcionario.getDependencia());
        session.setAttribute("nomeGuerra", funcionario.getNomeGuerra());
        session.setAttribute("uorDependencia", funcionario.getUorDependencia());
        session.setAttribute("cargo", funcionario.getCargo());
    }

    private String converterValorJsonParaString(String respBodyString, String chave) {
        JSONObject jsonObject = new JSONObject(respBodyString);
        return jsonObject.getString(chave);
    }
}
