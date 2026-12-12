<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String mensajeError = (String) request.getAttribute("mensajeError");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ParcavControl - Recuperar clave</title>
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
        .form-box { width: 100%; max-width: 430px; }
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
        .link-verde { color: #22c55e; font-weight: 600; }
    </style>
</head>
<body>
    <div class="form-box">
        <div class="center-align" style="margin-bottom: 16px;">
            <h4 style="margin: 0; font-weight: 700;">ParcavControl</h4>
            <span style="color: #94a3b8; font-size: 0.9rem;">Recuperación de contraseña</span>
        </div>

        <div class="card-oscuro">
            <h5 style="margin-top: 0; font-weight: 600;">Recuperar clave</h5>
            <p style="color: #94a3b8; font-size: 0.88rem;">Valide su documento y correo para asignar una nueva clave</p>

            <% if (mensajeError != null) { %>
                <div class="error-msg"><%= mensajeError %></div>
            <% } %>

            <form method="post" action="RecuperarServlet">
                <label style="color: #cbd5e1;">DOCUMENTO REGISTRADO</label>
                <input type="text" name="documento" class="input-oscuro" placeholder="Ej: 1020304050" required>

                <label style="color: #cbd5e1;">CORREO ELECTRÓNICO REGISTRADO</label>
                <input type="email" name="correo" class="input-oscuro" placeholder="carlos.mendoza@ejemplo.com" required>

                <label style="color: #cbd5e1;">NUEVA CONTRASEÑA</label>
                <input type="password" name="nuevaClave" class="input-oscuro" placeholder="••••••••" required>

                <label style="color: #cbd5e1;">CONFIRMAR NUEVA CONTRASEÑA</label>
                <input type="password" name="confirmarClave" class="input-oscuro" placeholder="••••••••" required>

                <button type="submit" class="btn waves-effect waves-light btn-verde" style="margin-top: 8px;">
                    Actualizar contraseña
                </button>
            </form>

            <div class="center-align" style="margin-top: 16px; font-size: 0.88rem; color: #94a3b8;">
                <a href="principal.jsp" class="link-verde">Volver a iniciar sesión</a>
            </div>
        </div>
    </div>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/materialize/1.0.0/js/materialize.min.js"></script>
</body>
</html>