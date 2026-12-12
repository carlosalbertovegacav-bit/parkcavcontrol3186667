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
import modelo.UsuarioVO;

@WebServlet(name = "RegistroServlet", urlPatterns = {"/RegistroServlet"})
public class RegistroServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String nombre = request.getParameter("nombre");
        String apellido = request.getParameter("apellido");
        String documento = request.getParameter("documento");
        String correo = request.getParameter("correo");
        String telefono = request.getParameter("telefono");
        String password = request.getParameter("password");
        String confirmarPassword = request.getParameter("confirmarPassword");

        // Validar que ambas contraseñas coincidan
        if (password == null || !password.equals(confirmarPassword)) {
            request.setAttribute("mensajeError", "Las contraseñas no coinciden.");
            request.getRequestDispatcher("registro.jsp").forward(request, response);
            return;
        }

        // Llenar el objeto UsuarioVO
        UsuarioVO nuevoUsuario = new UsuarioVO();
        nuevoUsuario.setNombre(nombre);
        nuevoUsuario.setApellido(apellido);
        nuevoUsuario.setDocumento(documento);
        nuevoUsuario.setCorreo(correo);
        nuevoUsuario.setPasswordHash(password);

        // Guardar en MySQL mediante UsuarioDAO
        UsuarioDAO dao = new UsuarioDAO();
        String resultado = dao.registrarUsuario(nuevoUsuario, telefono);

        if ("OK".equals(resultado)) {
            request.setAttribute("mensajeExito", "Cuenta creada exitosamente. Ya puedes iniciar sesión.");
            request.getRequestDispatcher("principal.jsp").forward(request, response);
        } else {
            request.setAttribute("mensajeError", resultado);
            request.getRequestDispatcher("registro.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("registro.jsp");
    }
}