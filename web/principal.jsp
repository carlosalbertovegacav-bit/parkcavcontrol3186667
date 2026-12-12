<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String mensajeError = (String) request.getAttribute("mensajeError");
    String mensajeExito = (String) request.getAttribute("mensajeExito");
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ParcavControl - Ingresar</title>
    <!-- Framework Materialize e íconos -->
    <link href="https://fonts.googleapis.com/icon?family=Material+Icons" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/materialize/1.0.0/css/materialize.min.css">
    <style>
        body {
            background-color: #070d19;
            color: #f8fafc;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            margin: 0;
            padding: 16px;
        }
        .login-box {
            width: 100%;
            max-width: 420px;
        }
        .card-oscuro {
            background-color: #0e1626;
            border: 1px solid #1e293b;
            border-radius: 12px;
            padding: 24px;
        }
        .input-oscuro {
            background-color: #162033 !important;
            border: 1px solid #26334d !important;
            border-radius: 8px !important;
            padding: 0 12px !important;
            box-sizing: border-box !important;
            color: #ffffff !important;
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
        .error-msg {
            background-color: rgba(239, 68, 68, 0.15);
            border: 1px solid #ef4444;
            color: #fca5a5;
            padding: 10px;
            border-radius: 8px;
            text-align: center;
            margin-bottom: 14px;
        }
        .opciones-extra {
            display: flex;
            justify-content: space-between;
            flex-wrap: wrap;
            gap: 8px;
            margin-top: 14px;
            font-size: 0.85rem;
        }
        .opciones-extra a {
            color: #22c55e;
        }
    </style>
</head>
<body>
    <div class="login-box">
        <div class="center-align" style="margin-bottom: 18px;">
            <h4 style="margin: 0; font-weight: 700;">ParcavControl</h4>
            <span style="color: #94a3b8; font-size: 0.9rem;">Sistema de gestión de parqueaderos</span>
        </div>

        <div class="card-oscuro">
            <h5 style="margin-top: 0; font-weight: 600;">Bienvenido de nuevo</h5>
            <p style="color: #94a3b8; font-size: 0.88rem;">Ingrese sus credenciales para continuar</p>

            <!-- Mensaje cuando el login falla -->
            <% if (mensajeError != null) { %>
                <div class="error-msg"><%= mensajeError %></div>
            <% } %>
            <% if (mensajeExito != null) { %>
    <div style="background-color: rgba(34, 197, 94, 0.15); border: 1px solid #22c55e; color: #86efac; padding: 10px; border-radius: 8px; text-align: center; margin-bottom: 14px;">
        <%= mensajeExito %>
    </div>
<% } %>

            <!-- Formulario POST hacia LoginServlet -->
            <form method="post" action="LoginServlet">
                <label for="usuario" style="color: #cbd5e1;">USUARIO (DOCUMENTO)</label>
                <input type="text" id="usuario" name="usuario" class="input-oscuro" placeholder="Ej: 123456" required>

                <label for="password" style="color: #cbd5e1;">CONTRASEÑA</label>
                <input type="password" id="password" name="password" class="input-oscuro" placeholder="••••••••" required>

                <button type="submit" class="btn waves-effect waves-light btn-verde">
                    Ingresar al sistema
                </button>
            </form>

            <!-- Opciones solicitadas: recuperar clave, registrarse, olvido su clave -->
            <div class="opciones-extra">
                <a href="recuperar.jsp">¿Olvidó su clave?</a>
                <a href="recuperar.jsp">Recuperar clave</a>
                <a href="registro.jsp">Registrarse</a>
            </div>
        </div>
    </div>

    <script src="https://cdnjs.cloudflare.com/ajax/libs/materialize/1.0.0/js/materialize.min.js"></script>
</body>
</html>
