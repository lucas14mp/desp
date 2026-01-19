package utilities;

import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

public class ResponseUtil {

    public static void sendJsonResponse(HttpServletResponse res, int status, String mensagem) throws IOException {
        res.setStatus(status);
        res.setHeader("Content-Type", "application/json");
        res.getWriter().write("{\"mensagem\": \"" + mensagem + "\"}");
    }

}
