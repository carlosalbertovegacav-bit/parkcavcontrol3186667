/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import modelo.UsuarioDAO;
import modelo.UsuarioVO;

@WebServlet(name = "LoginServlet", urlPatterns = {"/LoginServlet"})
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // 1. Leer los datos enviados desde el formulario por POST
        String usuario = request.getParameter("usuario");
        String password = request.getParameter("password");

        // 2. Validar contra la base de datos usando UsuarioDAO
        UsuarioDAO dao = new UsuarioDAO();
        UsuarioVO usuarioValido = dao.validarLogin(usuario, password);

        if (usuarioValido != null) {
            // 3. Si coincide: guardar en sesión y pasar a menu.jsp
            HttpSession session = request.getSession();
            session.setAttribute("usuarioLogueado", usuarioValido);
            request.getRequestDispatcher("menu.jsp").forward(request, response);
        } else {
            // 4. Si no coincide: enviar mensaje "datos incorrectos" a principal.jsp
            request.setAttribute("mensajeError", "datos incorrectos");
            request.getRequestDispatcher("principal.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Si alguien entra escribiendo la URL directa, se redirige a principal.jsp
        response.sendRedirect("principal.jsp");
    }
}