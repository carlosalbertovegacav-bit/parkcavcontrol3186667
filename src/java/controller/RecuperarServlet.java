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
import java.io.IOException;
import modelo.UsuarioDAO;

@WebServlet(name = "RecuperarServlet", urlPatterns = {"/RecuperarServlet"})
public class RecuperarServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String documento = request.getParameter("documento");
        String correo = request.getParameter("correo");
        String nuevaClave = request.getParameter("nuevaClave");
        String confirmarClave = request.getParameter("confirmarClave");

        if (nuevaClave == null || !nuevaClave.equals(confirmarClave)) {
            request.setAttribute("mensajeError", "Las contraseñas nuevas no coinciden.");
            request.getRequestDispatcher("recuperar.jsp").forward(request, response);
            return;
        }

        UsuarioDAO dao = new UsuarioDAO();
        boolean actualizado = dao.actualizarClave(documento, correo, nuevaClave);

        if (actualizado) {
            request.setAttribute("mensajeExito", "Contraseña actualizada correctamente. Inicia sesión con tu nueva clave.");
            request.getRequestDispatcher("principal.jsp").forward(request, response);
        } else {
            request.setAttribute("mensajeError", "No se encontró un usuario activo con ese documento y correo.");
            request.getRequestDispatcher("recuperar.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("recuperar.jsp");
    }
}