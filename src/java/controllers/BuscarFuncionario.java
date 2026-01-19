/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import models.Funcionario;
import services.FuncionarioService;
import com.google.gson.Gson;
import javax.servlet.http.HttpSession;

/**
 *
 * @author T1092055
 */
@WebServlet("/buscarFuncionario")
public class BuscarFuncionario extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        
         String chave = (String) session.getAttribute("chave");
         System.out.println("chave: " + chave);

        Funcionario funcionario = FuncionarioService.obterFuncionario(null, chave);
        System.out.println("funcionario: " + funcionario);
        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(funcionario));
    }

}
