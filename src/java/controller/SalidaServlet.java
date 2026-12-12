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
import modelo.SalidaDAO;
import modelo.SalidaVO;
import modelo.UsuarioVO;

/**
 * Servlet controlador para consultar ingresos activos por placa y confirmar salidas.
 */
@WebServlet(name = "SalidaServlet", urlPatterns = {"/SalidaServlet"})
public class SalidaServlet extends HttpServlet {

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

        String accion = request.getParameter("accion");
        SalidaDAO dao = new SalidaDAO();

        if ("consultar".equals(accion)) {
            String placa = request.getParameter("placaConsulta");
            if (placa == null || placa.trim().isEmpty()) {
                request.setAttribute("mensajeErrorSalida", "Ingresa una placa para consultar el vehículo.");
            } else {
                SalidaVO liquidacion = dao.consultarIngresoActivoPorPlaca(placa);
                if (liquidacion != null) {
                    request.setAttribute("liquidacionSalida", liquidacion);
                } else {
                    request.setAttribute("mensajeErrorSalida",
                            "No se encontró un ingreso activo para la placa " + placa.trim().toUpperCase() + ".");
                }
            }
        } else if ("confirmar".equals(accion)) {
            String idIngresoStr = request.getParameter("idIngreso");
            String idPlazaStr = request.getParameter("idPlaza");
            String codigoPlaza = request.getParameter("codigoPlaza");
            String placa = request.getParameter("placa");
            String metodoPago = request.getParameter("metodoPago");

            try {
                long idIngreso = Long.parseLong(idIngresoStr);
                int idPlaza = Integer.parseInt(idPlazaStr);

                String resultado = dao.confirmarSalida(idIngreso, idPlaza, metodoPago);
                if ("OK".equals(resultado)) {
                    String plazaTexto = (codigoPlaza != null && !codigoPlaza.trim().isEmpty())
                            ? codigoPlaza.trim()
                            : ("#" + idPlaza);
                    request.setAttribute("mensajeExitoSalida",
                            "Salida registrada para la placa " + placa + ". Plaza " + plazaTexto + " liberada (DISPONIBLE).");
                } else {
                    request.setAttribute("mensajeErrorSalida", resultado);
                }
            } catch (NumberFormatException ex) {
                request.setAttribute("mensajeErrorSalida", "Datos inválidos al confirmar la salida.");
            }
        }

        request.setAttribute("moduloForzado", "salidas");
        request.getRequestDispatcher("menu.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("moduloForzado", "salidas");
        request.getRequestDispatcher("menu.jsp").forward(request, response);
    }
}