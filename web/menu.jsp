<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.ArrayList, java.sql.Connection, java.sql.PreparedStatement, java.sql.ResultSet, modelo.Conexion, modelo.UsuarioVO, modelo.IngresoVO, modelo.IngresoDAO, modelo.SalidaVO, modelo.VehiculoConsultaVO, modelo.VehiculoConsultaDAO" %>
<%
    // 1. Verificar que exista un usuario autenticado en la sesión
    UsuarioVO usuarioLogueado = (UsuarioVO) session.getAttribute("usuarioLogueado");
    if (usuarioLogueado == null) {
        response.sendRedirect("principal.jsp");
        return;
    }

    // 2. Obtener el módulo seleccionado (desde Servlet o desde la URL ?modulo=...)
    String modulo = (String) request.getAttribute("moduloForzado");
    if (modulo == null || modulo.isEmpty()) {
        modulo = request.getParameter("modulo");
    }
    if (modulo == null || modulo.isEmpty()) {
        modulo = "ingresos";
    }

    // 3. Cargar datos para el módulo de Ingresos
    IngresoDAO ingresoDAO = new IngresoDAO();
    List<IngresoVO> ultimosIngresos = (List<IngresoVO>) request.getAttribute("ultimosIngresos");
    if (ultimosIngresos == null) {
        ultimosIngresos = ingresoDAO.listarUltimosIngresos(5);
    }

    List<String[]> plazasDisponibles = new ArrayList<>();
    try (Connection conPlz = Conexion.getConnection();
         PreparedStatement psPlz = conPlz.prepareStatement(
             "SELECT p.id_plaza, p.codigo, z.nombre AS zona "
             + "FROM Plaza p INNER JOIN Zona z ON p.id_zona = z.id_zona "
             + "WHERE p.estado = 'DISPONIBLE' ORDER BY p.id_plaza ASC");
         ResultSet rsPlz = psPlz.executeQuery()) {
        while (rsPlz.next()) {
            plazasDisponibles.add(new String[]{
                String.valueOf(rsPlz.getInt("id_plaza")),
                rsPlz.getString("codigo"),
                rsPlz.getString("zona")
            });
        }
    } catch (Exception exPlz) {
        System.err.println("Error al consultar plazas disponibles: " + exPlz.getMessage());
    }

    String msgExitoIngreso = (String) request.getAttribute("mensajeExitoIngreso");
    String msgErrorIngreso = (String) request.getAttribute("mensajeErrorIngreso");

    // 4. Cargar datos para el módulo de Salidas
    SalidaVO liquidacionSalida = (SalidaVO) request.getAttribute("liquidacionSalida");
    String msgExitoSalida = (String) request.getAttribute("mensajeExitoSalida");
    String msgErrorSalida = (String) request.getAttribute("mensajeErrorSalida");

    // 5. Cargar datos para el módulo de Vehículos
    String criterioBusqueda = (String) request.getAttribute("criterioBusquedaPrevio");
    if (criterioBusqueda == null) {
        criterioBusqueda = "";
    }
    String tipoBusqueda = (String) request.getAttribute("tipoBusquedaPrevio");
    if (tipoBusqueda == null || tipoBusqueda.isEmpty()) {
        tipoBusqueda = "TODOS";
    }
    List<VehiculoConsultaVO> listaVehiculosConsulta = (List<VehiculoConsultaVO>) request.getAttribute("listaVehiculosConsulta");
    if (listaVehiculosConsulta == null && "vehiculos".equals(modulo)) {
        VehiculoConsultaDAO vehiculoConsultaDAO = new VehiculoConsultaDAO();
        listaVehiculosConsulta = vehiculoConsultaDAO.buscarVehiculos("", "TODOS");
    }

    // 6. Definir título y subtítulo según el módulo activo
    String tituloModulo = "Control de Ingresos";
    String subtituloModulo = "Registro y asignación de espacios";

    switch (modulo) {
        case "dashboard":
            tituloModulo = "Dashboard General";
            subtituloModulo = "Resumen de ocupación y métricas del parqueadero";
            break;
        case "ingresos":
            tituloModulo = "Control de Ingresos";
            subtituloModulo = "Registro y asignación de espacios";
            break;
        case "salidas":
            tituloModulo = "Control de Salidas y Pagos";
            subtituloModulo = "Liquidación de tiempo, cobro de tarifa y liberación de plaza";
            break;
        case "espacios":
            tituloModulo = "Gestión de Espacios y Zonas";
            subtituloModulo = "Disponibilidad de plazas por sede";
            break;
        case "vehiculos":
            tituloModulo = "Consulta de Vehículos";
            subtituloModulo = "Búsqueda por placa o conductor, tiempos y estado actual";
            break;
        case "usuarios":
            tituloModulo = "Gestión de Usuarios";
            subtituloModulo = "Administración de clientes, operadores y roles";
            break;
        case "reportes":
            tituloModulo = "Reportes Operativos";
            subtituloModulo = "Historial de ingresos, salidas y recaudos";
            break;
        case "admin":
            tituloModulo = "Administración del Sistema";
            subtituloModulo = "Configuración de sedes, zonas y tarifas";
            break;
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ParcavControl - <%= tituloModulo %></title>
    <link href="https://fonts.googleapis.com/icon?family=Material+Icons" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/materialize/1.0.0/css/materialize.min.css">
    <style>
        body {
            background-color: #070d19;
            color: #f8fafc;
            margin: 0;
            display: flex;
            min-height: 100vh;
        }
        .sidebar {
            width: 240px;
            background-color: #0b1220;
            border-right: 1px solid #1e293b;
            padding: 18px 12px;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
        }
        .sidebar a {
            display: flex;
            align-items: center;
            gap: 10px;
            color: #94a3b8;
            padding: 10px 12px;
            border-radius: 8px;
            margin-bottom: 6px;
            transition: background-color 0.2s, color 0.2s;
        }
        .sidebar a.activo, .sidebar a:hover {
            background-color: rgba(22, 163, 74, 0.16);
            color: #4ade80;
            font-weight: 600;
        }
        .contenido {
            flex: 1;
            padding: 24px;
        }
        .card-panel-oscuro {
            background-color: #0e1626;
            border: 1px solid #1e293b;
            border-radius: 12px;
            padding: 20px;
            margin-bottom: 20px;
        }
        .input-oscuro {
            background-color: #162033 !important;
            border: 1px solid #26334d !important;
            border-radius: 8px !important;
            padding: 0 12px !important;
            box-sizing: border-box !important;
            color: #ffffff !important;
        }
        .select-oscuro {
            background-color: #162033;
            border: 1px solid #26334d;
            border-radius: 8px;
            color: #ffffff;
            padding: 10px 12px;
            margin-bottom: 16px;
        }
        .btn-verde {
            width: 100%;
            background-color: #16a34a !important;
            border-radius: 8px;
            text-transform: none;
            font-weight: 600;
            height: 44px;
            line-height: 44px;
        }
        .stat-card {
            background-color: #0e1626;
            border: 1px solid #1e293b;
            border-radius: 12px;
            padding: 18px;
            text-align: center;
        }
        .stat-num {
            font-size: 2rem;
            font-weight: 700;
            color: #ffffff;
        }
        .tabla-oscuro {
            width: 100%;
            border-collapse: collapse;
        }
        .tabla-oscuro th {
            color: #94a3b8;
            font-size: 0.78rem;
            text-transform: uppercase;
            border-bottom: 1px solid #1e293b;
            padding: 10px 12px;
            text-align: left;
        }
        .tabla-oscuro td {
            padding: 12px;
            border-bottom: 1px solid #131e33;
            font-size: 0.88rem;
            color: #e2e8f0;
        }
        .badge-parqueadero {
            background-color: rgba(34, 197, 94, 0.16);
            color: #4ade80;
            border: 1px solid #22c55e;
            padding: 4px 10px;
            border-radius: 999px;
            font-size: 0.75rem;
            font-weight: 700;
            display: inline-block;
        }
        .badge-salida {
            background-color: rgba(148, 163, 184, 0.15);
            color: #cbd5e1;
            border: 1px solid #475569;
            padding: 4px 10px;
            border-radius: 999px;
            font-size: 0.75rem;
            font-weight: 700;
            display: inline-block;
        }
    </style>
</head>
<body>
    <!-- Menú lateral -->
    <aside class="sidebar">
        <div>
            <h6 style="color: #ffffff; font-weight: 700; padding-left: 10px; margin-bottom: 2px;">ParcavControl</h6>
            <p style="color: #64748b; font-size: 0.8rem; padding-left: 10px; margin-top: 0;">Sede Principal</p>

            <a href="menu.jsp?modulo=dashboard" class="<%= "dashboard".equals(modulo) ? "activo" : "" %>">
                <i class="material-icons">dashboard</i>Dashboard
            </a>
            <a href="menu.jsp?modulo=ingresos" class="<%= "ingresos".equals(modulo) ? "activo" : "" %>">
                <i class="material-icons">login</i>Ingresos
            </a>
            <a href="menu.jsp?modulo=salidas" class="<%= "salidas".equals(modulo) ? "activo" : "" %>">
                <i class="material-icons">logout</i>Salidas
            </a>
            <a href="menu.jsp?modulo=espacios" class="<%= "espacios".equals(modulo) ? "activo" : "" %>">
                <i class="material-icons">local_parking</i>Espacios
            </a>
            <a href="menu.jsp?modulo=vehiculos" class="<%= "vehiculos".equals(modulo) ? "activo" : "" %>">
                <i class="material-icons">directions_car</i>Vehículos
            </a>
            <a href="menu.jsp?modulo=usuarios" class="<%= "usuarios".equals(modulo) ? "activo" : "" %>">
                <i class="material-icons">people</i>Usuarios
            </a>
            <a href="menu.jsp?modulo=reportes" class="<%= "reportes".equals(modulo) ? "activo" : "" %>">
                <i class="material-icons">assessment</i>Reportes
            </a>
            <a href="menu.jsp?modulo=admin" class="<%= "admin".equals(modulo) ? "activo" : "" %>">
                <i class="material-icons">settings</i>Administración
            </a>
        </div>

        <div style="padding: 10px; border-top: 1px solid #1e293b; font-size: 0.8rem; color: #94a3b8;">
            <div>Sesión activa:</div>
            <div style="color: #f8fafc; font-weight: 600;"><%= usuarioLogueado.getNombre() %> <%= usuarioLogueado.getApellido() %></div>
            <div style="color: #64748b;">Doc: <%= usuarioLogueado.getDocumento() %></div>
        </div>
    </aside>

    <!-- Área principal -->
    <main class="contenido">
        <div class="card-panel-oscuro" style="display: flex; justify-content: space-between; align-items: center;">
            <div>
                <h5 style="margin: 0; font-weight: 700;"><%= tituloModulo %></h5>
                <span style="color: #94a3b8; font-size: 0.88rem;"><%= subtituloModulo %> · Usuario: <%= usuarioLogueado.getNombre() %> <%= usuarioLogueado.getApellido() %></span>
            </div>
            <a href="principal.jsp" class="btn-small red darken-2 waves-effect">Cerrar sesión</a>
        </div>

        <% if ("ingresos".equals(modulo)) { %>
            <div class="row">
                <!-- Formulario de registro de ingreso -->
                <div class="col s12 m5">
                    <div class="card-panel-oscuro">
                        <h6 style="margin-top: 0; font-weight: 700;">Registrar ingreso</h6>
                        <p style="color: #94a3b8; font-size: 0.85rem;">Complete los datos del vehículo que ingresa</p>

                        <% if (msgExitoIngreso != null) { %>
                            <div style="background-color: rgba(34, 197, 94, 0.15); border: 1px solid #22c55e; color: #86efac; padding: 10px; border-radius: 8px; margin-bottom: 12px; font-size: 0.9rem;">
                                <%= msgExitoIngreso %>
                            </div>
                        <% } %>

                        <% if (msgErrorIngreso != null) { %>
                            <div style="background-color: rgba(239, 68, 68, 0.15); border: 1px solid #ef4444; color: #fca5a5; padding: 10px; border-radius: 8px; margin-bottom: 12px; font-size: 0.9rem;">
                                <%= msgErrorIngreso %>
                            </div>
                        <% } %>

                        <form method="post" action="IngresoServlet">
                            <label style="color: #cbd5e1;">PLACA DEL VEHÍCULO</label>
                            <input type="text" name="placa" class="input-oscuro" placeholder="ABC123" required>

                            <label style="color: #cbd5e1;">TIPO DE VEHÍCULO</label>
                            <select name="tipoVehiculo" class="browser-default select-oscuro">
                                <option value="CARRO">Automóvil</option>
                                <option value="CAMIONETA">Camioneta</option>
                                <option value="MOTO">Motocicleta</option>
                                <option value="BICICLETA">Bicicleta</option>
                            </select>

                            <label style="color: #cbd5e1;">ASIGNACIÓN DE ESPACIO</label>
                            <select id="asignacionSelect" name="asignacion" class="browser-default select-oscuro" onchange="togglePlazaManual()">
                                <option value="AUTOMATICO">Automático</option>
                                <option value="MANUAL">Manual</option>
                            </select>

                            <div id="bloquePlazaManual" style="display: none;">
                                <label style="color: #cbd5e1;">SELECCIONAR PLAZA DISPONIBLE</label>
                                <select name="idPlazaManual" class="browser-default select-oscuro">
                                    <option value="">-- Elija una plaza --</option>
                                    <% for (String[] plaza : plazasDisponibles) { %>
                                        <option value="<%= plaza[0] %>"><%= plaza[1] %> (<%= plaza[2] %>)</option>
                                    <% } %>
                                </select>
                            </div>

                            <label style="color: #cbd5e1;">CONDUCTOR (OPCIONAL)</label>
                            <input type="text" name="conductor" class="input-oscuro" placeholder="Nombre del conductor">

                            <button type="submit" class="btn waves-effect waves-light btn-verde" style="margin-top: 8px;">
                                Registrar ingreso
                            </button>
                        </form>
                    </div>
                </div>

                <!-- Estadísticas y últimos ingresos desde MySQL -->
                <div class="col s12 m7">
                    <div class="row">
                        <div class="col s6">
                            <div class="stat-card">
                                <div class="stat-num"><%= ultimosIngresos != null ? ultimosIngresos.size() : 0 %></div>
                                <div style="color: #94a3b8; font-size: 0.85rem;">Ingresos recientes</div>
                            </div>
                        </div>
                        <div class="col s6">
                            <div class="stat-card">
                                <div class="stat-num" style="color: #4ade80;"><%= plazasDisponibles.size() %></div>
                                <div style="color: #94a3b8; font-size: 0.85rem;">Plazas disponibles</div>
                            </div>
                        </div>
                    </div>

                    <div class="card-panel-oscuro">
                        <h6 style="margin-top: 0; font-weight: 700;">Últimos ingresos</h6>
                        <% if (ultimosIngresos != null && !ultimosIngresos.isEmpty()) {
                            for (IngresoVO ing : ultimosIngresos) { %>
                                <div style="background-color: #131e33; border: 1px solid #1e293b; border-radius: 8px; padding: 12px; margin-bottom: 10px; display: flex; justify-content: space-between; align-items: center;">
                                    <div>
                                        <strong style="color: #4ade80;"><%= ing.getPlaca() %></strong>
                                        <span style="color: #94a3b8; margin-left: 8px;"><%= ing.getTipoVehiculo() %></span>
                                        <div style="font-size: 0.82rem; color: #cbd5e1;">
                                            <%= ing.getConductor() %> · Plaza <%= ing.getCodigoPlaza() %>
                                        </div>
                                    </div>
                                    <div style="font-size: 0.8rem; color: #94a3b8;">
                                        <%= ing.getFechaHoraEntrada() != null ? ing.getFechaHoraEntrada().toString().replace('T', ' ') : "" %>
                                    </div>
                                </div>
                        <%  }
                        } else { %>
                            <p style="color: #94a3b8; font-size: 0.88rem;">No hay ingresos registrados aún.</p>
                        <% } %>
                    </div>
                </div>
            </div>

        <% } else if ("salidas".equals(modulo)) { %>
            <div class="row">
                <!-- Columna izquierda: Consultar placa -->
                <div class="col s12 m5">
                    <div class="card-panel-oscuro">
                        <h6 style="margin-top: 0; font-weight: 700;">Consultar vehículo por placa</h6>
                        <p style="color: #94a3b8; font-size: 0.85rem;">Busca el ingreso activo para calcular permanencia y tarifa</p>

                        <% if (msgExitoSalida != null) { %>
                            <div style="background-color: rgba(34, 197, 94, 0.15); border: 1px solid #22c55e; color: #86efac; padding: 12px; border-radius: 8px; margin-bottom: 12px; font-size: 0.9rem;">
                                <strong>Salida registrada:</strong> <%= msgExitoSalida %>
                            </div>
                        <% } %>

                        <% if (msgErrorSalida != null) { %>
                            <div style="background-color: rgba(239, 68, 68, 0.15); border: 1px solid #ef4444; color: #fca5a5; padding: 12px; border-radius: 8px; margin-bottom: 12px; font-size: 0.9rem;">
                                <%= msgErrorSalida %>
                            </div>
                        <% } %>

                        <form method="post" action="SalidaServlet">
                            <input type="hidden" name="accion" value="consultar">

                            <label style="color: #cbd5e1;">PLACA A CONSULTAR</label>
                            <input type="text" name="placaConsulta" class="input-oscuro"
                                   value="<%= liquidacionSalida != null ? liquidacionSalida.getPlaca() : "" %>"
                                   placeholder="Ej: ABC123" required>

                            <button type="submit" class="btn waves-effect waves-light btn-verde" style="margin-top: 8px;">
                                Consultar placa
                            </button>
                        </form>
                    </div>
                </div>

                <!-- Columna derecha: Datos del vehículo, liquidación y confirmar salida -->
                <div class="col s12 m7">
                    <div class="card-panel-oscuro">
                        <h6 style="margin-top: 0; font-weight: 700;">Detalle de salida y liquidación</h6>

                        <% if (liquidacionSalida != null) { %>
                            <div class="row" style="margin-top: 12px; margin-bottom: 8px;">
                                <div class="col s12 m6" style="margin-bottom: 12px;">
                                    <div style="color: #94a3b8; font-size: 0.8rem;">CONDUCTOR</div>
                                    <div style="font-weight: 600; font-size: 1rem;"><%= liquidacionSalida.getConductor() %></div>
                                </div>
                                <div class="col s12 m6" style="margin-bottom: 12px;">
                                    <div style="color: #94a3b8; font-size: 0.8rem;">TIPO DE VEHÍCULO</div>
                                    <div style="font-weight: 600; font-size: 1rem;"><%= liquidacionSalida.getTipoVehiculo() %></div>
                                </div>
                                <div class="col s12 m6" style="margin-bottom: 12px;">
                                    <div style="color: #94a3b8; font-size: 0.8rem;">PLAZA OCUPADA</div>
                                    <div style="font-weight: 700; font-size: 1rem; color: #4ade80;"><%= liquidacionSalida.getCodigoPlaza() %></div>
                                </div>
                                <div class="col s12 m6" style="margin-bottom: 12px;">
                                    <div style="color: #94a3b8; font-size: 0.8rem;">HORA DE INGRESO</div>
                                    <div style="font-weight: 600; font-size: 0.95rem;">
                                        <%= liquidacionSalida.getFechaHoraEntrada() != null ? liquidacionSalida.getFechaHoraEntrada().toString().replace('T', ' ') : "" %>
                                    </div>
                                </div>
                                <div class="col s12 m6" style="margin-bottom: 12px;">
                                    <div style="color: #94a3b8; font-size: 0.8rem;">TIEMPO DE PERMANENCIA</div>
                                    <div style="font-weight: 700; font-size: 1rem;">
                                        <%= liquidacionSalida.getTiempoFormateado() %> (<%= liquidacionSalida.getTiempoTotalHoras() %> h)
                                    </div>
                                </div>
                                <div class="col s12 m6" style="margin-bottom: 12px;">
                                    <div style="color: #94a3b8; font-size: 0.8rem;">TARIFA TOTAL</div>
                                    <div style="font-weight: 700; font-size: 1.35rem; color: #4ade80;">
                                        $ <%= liquidacionSalida.getValorTotal() %>
                                    </div>
                                </div>
                            </div>

                            <form method="post" action="SalidaServlet" style="margin-top: 8px;">
                                <input type="hidden" name="accion" value="confirmar">
                                <input type="hidden" name="idIngreso" value="<%= liquidacionSalida.getIdIngreso() %>">
                                <input type="hidden" name="idPlaza" value="<%= liquidacionSalida.getIdPlaza() %>">
                                <input type="hidden" name="codigoPlaza" value="<%= liquidacionSalida.getCodigoPlaza() %>">
                                <input type="hidden" name="placa" value="<%= liquidacionSalida.getPlaca() %>">

                                <label style="color: #cbd5e1;">MÉTODO DE PAGO</label>
                                <select name="metodoPago" class="browser-default select-oscuro">
                                    <option value="EFECTIVO">Efectivo</option>
                                    <option value="TARJETA">Tarjeta</option>
                                    <option value="TRANSFERENCIA">Transferencia</option>
                                    <option value="NEQUI">Nequi</option>
                                </select>

                                <button type="submit" class="btn waves-effect waves-light btn-verde">
                                    Confirmar salida
                                </button>
                            </form>
                        <% } else { %>
                            <p style="color: #94a3b8; font-size: 0.88rem;">
                                Consulta una placa en el panel izquierdo para ver los datos del vehículo, tiempo de permanencia y tarifa total.
                            </p>
                        <% } %>
                    </div>
                </div>
            </div>

        <% } else if ("vehiculos".equals(modulo)) { %>
            <!-- Barra de búsqueda por placa o conductor -->
            <div class="card-panel-oscuro">
                <h6 style="margin-top: 0; font-weight: 700;">Buscar vehículos</h6>
                <p style="color: #94a3b8; font-size: 0.85rem;">Filtra por placa o por nombre del conductor y consulta su estado actual</p>

                <form method="post" action="VehiculoServlet" class="row" style="margin-bottom: 0;">
                    <div class="col s12 m4">
                        <label style="color: #cbd5e1;">BUSCAR POR</label>
                        <select name="tipoBusqueda" class="browser-default select-oscuro">
                            <option value="TODOS" <%= "TODOS".equals(tipoBusqueda) ? "selected" : "" %>>Placa o Conductor</option>
                            <option value="PLACA" <%= "PLACA".equals(tipoBusqueda) ? "selected" : "" %>>Solo Placa</option>
                            <option value="CONDUCTOR" <%= "CONDUCTOR".equals(tipoBusqueda) ? "selected" : "" %>>Solo Nombre de Conductor</option>
                        </select>
                    </div>

                    <div class="col s12 m5">
                        <label style="color: #cbd5e1;">PLACA O NOMBRE DEL CONDUCTOR</label>
                        <input type="text" name="criterioBusqueda" class="input-oscuro"
                               value="<%= criterioBusqueda %>"
                               placeholder="Ej: ABC123 o Laura Gomez">
                    </div>

                    <div class="col s12 m3" style="padding-top: 18px;">
                        <button type="submit" class="btn waves-effect waves-light btn-verde">
                            Buscar
                        </button>
                    </div>
                </form>
            </div>

            <!-- Tabla de resultados -->
            <div class="card-panel-oscuro">
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px;">
                    <h6 style="margin: 0; font-weight: 700;">Resultados de consulta</h6>
                    <span style="color: #94a3b8; font-size: 0.85rem;">
                        <%= listaVehiculosConsulta != null ? listaVehiculosConsulta.size() : 0 %> registro(s)
                    </span>
                </div>

                <% if (listaVehiculosConsulta != null && !listaVehiculosConsulta.isEmpty()) { %>
                    <div style="overflow-x: auto;">
                        <table class="tabla-oscuro">
                            <thead>
                                <tr>
                                    <th>Placa</th>
                                    <th>Tipo Vehículo</th>
                                    <th>Conductor</th>
                                    <th>Fecha y Hora Ingreso</th>
                                    <th>Fecha y Hora Salida</th>
                                    <th>Estado</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% for (VehiculoConsultaVO v : listaVehiculosConsulta) {
                                    boolean enParqueadero = "EN PARQUEADERO".equals(v.getEstadoOperacion());
                                %>
                                    <tr>
                                        <td><strong style="color: #4ade80;"><%= v.getPlaca() %></strong></td>
                                        <td><%= v.getTipoVehiculo() != null ? v.getTipoVehiculo() : "-" %></td>
                                        <td><%= v.getConductor() != null ? v.getConductor() : "No registrado" %></td>
                                        <td>
                                            <%= v.getFechaHoraIngreso() != null
                                                ? v.getFechaHoraIngreso().toString().replace('T', ' ')
                                                : "Sin ingreso" %>
                                        </td>
                                        <td>
                                            <%= v.getFechaHoraSalida() != null
                                                ? v.getFechaHoraSalida().toString().replace('T', ' ')
                                                : (enParqueadero ? "Aún en parqueadero" : "Sin salida") %>
                                        </td>
                                        <td>
                                            <% if (enParqueadero) { %>
                                                <span class="badge-parqueadero">EN PARQUEADERO</span>
                                            <% } else { %>
                                                <span class="badge-salida">SALIDA</span>
                                            <% } %>
                                        </td>
                                    </tr>
                                <% } %>
                            </tbody>
                        </table>
                    </div>
                <% } else { %>
                    <p style="color: #94a3b8; font-size: 0.9rem;">No se encontraron vehículos con ese criterio de búsqueda.</p>
                <% } %>
            </div>

        <% } else if ("espacios".equals(modulo)) { %>
            <div class="card-panel-oscuro">
                <h6 style="margin-top: 0; font-weight: 700;">Mapa de plazas disponibles</h6>
                <p style="color: #94a3b8;">Consulta en tiempo real el estado (<code>DISPONIBLE</code> / <code>OCUPADA</code>) de la tabla <code>Plaza</code> por zona.</p>
            </div>

        <% } else if ("usuarios".equals(modulo)) { %>
            <div class="card-panel-oscuro">
                <h6 style="margin-top: 0; font-weight: 700;">Usuarios y roles del sistema</h6>
                <p style="color: #94a3b8;">Gestión de registros de la tabla <code>Usuario</code> y sus asignaciones en <code>Usuario_Rol</code>.</p>
            </div>

        <% } else { %>
            <div class="card-panel-oscuro">
                <h6 style="margin-top: 0; font-weight: 700;"><%= tituloModulo %></h6>
                <p style="color: #94a3b8;">Módulo listo para conectar con su Servlet, DAO y VO correspondientes en <code>parkcavcontrol</code>.</p>
            </div>
        <% } %>
    </main>

    <script src="https://cdnjs.cloudflare.com/ajax/libs/materialize/1.0.0/js/materialize.min.js"></script>
    <script>
        function togglePlazaManual() {
            var sel = document.getElementById("asignacionSelect");
            var bloque = document.getElementById("bloquePlazaManual");
            if (!sel || !bloque) return;
            bloque.style.display = (sel.value === "MANUAL") ? "block" : "none";
        }
        document.addEventListener("DOMContentLoaded", togglePlazaManual);
    </script>
</body>
</html>