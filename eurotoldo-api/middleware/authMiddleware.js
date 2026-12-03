const jwt = require("jsonwebtoken");

function authenticateToken(request, response, next) {

    const authorization = request.headers.authorization;

    if (!authorization
            || !authorization.startsWith("Bearer ")) {

        return response.status(401).json({
            message: "Debe iniciar sesión."
        });
    }

    const token = authorization.substring(7);

    try {
        const user = jwt.verify(
                token,
                process.env.JWT_SECRET
        );

        request.user = user;
        next();

    } catch (error) {
        return response.status(401).json({
            message: "La sesión no es válida o expiró."
        });
    }
}

function requireManager(request, response, next) {

    if (request.user.role !== "MANAGER") {
        return response.status(403).json({
            message: "Esta operación es exclusiva del gerente."
        });
    }

    next();
}

module.exports = {
    authenticateToken,
    requireManager
};
