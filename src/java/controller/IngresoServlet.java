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
import java.util.List;
import modelo.IngresoDAO;
import modelo.IngresoVO;
import modelo.UsuarioVO;

/**
 * Servlet controlador para registrar nuevos ingresos de vehículos mediante POST.
 */
@WebServlet(name = "IngresoServlet", urlPatterns = {"/IngresoServlet"})
public class IngresoServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        UsuarioVO usuarioLogueado = (session != null) ? (UsuarioVO) session.getAttribute("usuarioLogueado") : null;

        if (usuarioLogueado == null) {
            response.sendRedirect("principal.jsp");
            return;
        }

        String placa = request.getParameter("placa");
        String tipoVehiculo = request.getParameter("tipoVehiculo");
        String asignacion = request.getParameter("asignacion");
        String conductor = request.getParameter("conductor");

        IngresoDAO dao = new IngresoDAO();

        if (placa == null || placa.trim().isEmpty()) {
            request.setAttribute("mensajeErrorIngreso", "Debe ingresar la placa del vehículo.");
        } else {
            String resultado = dao.registrarIngreso(
                    placa,
                    tipoVehiculo != null ? tipoVehiculo : "CARRO",
                    asignacion != null ? asignacion : "AUTOMATICO",
                    conductor,
                    usuarioLogueado.getIdUsuario()
            );

            if ("OK".equals(resultado)) {
                request.setAttribute("mensajeExitoIngreso", "Ingreso registrado correctamente en la base de datos.");
            } else {
                request.setAttribute("mensajeErrorIngreso", resultado);
            }
        }

        // Cargar lista actualizada de últimos ingresos y regresar a menu.jsp en módulo ingresos
        List<IngresoVO> ultimosIngresos = dao.listarUltimosIngresos(5);
        request.setAttribute("ultimosIngresos", ultimosIngresos);
        request.setAttribute("moduloForzado", "ingresos");
        request.getRequestDispatcher("menu.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        IngresoDAO dao = new IngresoDAO();
        List<IngresoVO> ultimosIngresos = dao.listarUltimosIngresos(5);
        request.setAttribute("ultimosIngresos", ultimosIngresos);
        request.setAttribute("moduloForzado", "ingresos");
        request.getRequestDispatcher("menu.jsp").forward(request, response);
    }
}