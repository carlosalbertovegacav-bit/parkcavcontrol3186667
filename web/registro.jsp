<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String mensajeError = (String) request.getAttribute("mensajeError");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ParcavControl - Crear cuenta</title>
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
            padding: 20px 16px;
        }
        .form-box { width: 100%; max-width: 460px; }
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
            <span style="color: #94a3b8; font-size: 0.9rem;">Registro de nuevo usuario</span>
        </div>

        <div class="card-oscuro">
            <h5 style="margin-top: 0; font-weight: 600;">Crear cuenta</h5>
            <p style="color: #94a3b8; font-size: 0.88rem;">Complete sus datos para registrarse en el sistema</p>

            <% if (mensajeError != null) { %>
                <div class="error-msg"><%= mensajeError %></div>
            <% } %>

            <form method="post" action="RegistroServlet">
                <label style="color: #cbd5e1;">NOMBRES</label>
                <input type="text" name="nombre" class="input-oscuro" placeholder="Ej: Laura" required>

                <label style="color: #cbd5e1;">APELLIDOS</label>
                <input type="text" name="apellido" class="input-oscuro" placeholder="Ej: Gómez" required>

                <label style="color: #cbd5e1;">DOCUMENTO (USUARIO DE INGRESO)</label>
                <input type="text" name="documento" class="input-oscuro" placeholder="Ej: 1098765432" required>

                <label style="color: #cbd5e1;">CORREO ELECTRÓNICO</label>
                <input type="email" name="correo" class="input-oscuro" placeholder="usuario@parcav.co" required>

                <label style="color: #cbd5e1;">TELÉFONO</label>
                <input type="text" name="telefono" class="input-oscuro" placeholder="Ej: 3001234567">

                <label style="color: #cbd5e1;">CONTRASEÑA</label>
                <input type="password" name="password" class="input-oscuro" placeholder="••••••••" required>

                <label style="color: #cbd5e1;">CONFIRMAR CONTRASEÑA</label>
                <input type="password" name="confirmarPassword" class="input-oscuro" placeholder="••••••••" required>

                <button type="submit" class="btn waves-effect waves-light btn-verde" style="margin-top: 8px;">
                    Registrarse
                </button>
            </form>

            <div class="center-align" style="margin-top: 16px; font-size: 0.88rem; color: #94a3b8;">
                ¿Ya tienes cuenta? <a href="principal.jsp" class="link-verde">Iniciar sesión</a>
            </div>
        </div>
    </div>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/materialize/1.0.0/js/materialize.min.js"></script>
</body>
</html>
