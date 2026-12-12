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
import modelo.UsuarioVO;
import modelo.VehiculoConsultaDAO;
import modelo.VehiculoConsultaVO;

/**
 * Servlet controlador para consultar vehículos por placa o nombre de conductor.
 */
@WebServlet(name = "VehiculoServlet", urlPatterns = {"/VehiculoServlet"})
public class VehiculoServlet extends HttpServlet {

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

        String criterio = request.getParameter("criterioBusqueda");
        String tipoBusqueda = request.getParameter("tipoBusqueda");

        VehiculoConsultaDAO dao = new VehiculoConsultaDAO();
        List<VehiculoConsultaVO> listaVehiculos = dao.buscarVehiculos(criterio, tipoBusqueda);

        request.setAttribute("listaVehiculosConsulta", listaVehiculos);
        request.setAttribute("criterioBusquedaPrevio", criterio != null ? criterio : "");
        request.setAttribute("tipoBusquedaPrevio", tipoBusqueda != null ? tipoBusqueda : "TODOS");
        request.setAttribute("moduloForzado", "vehiculos");

        request.getRequestDispatcher("menu.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("moduloForzado", "vehiculos");
        request.getRequestDispatcher("menu.jsp").forward(request, response);
    }
}