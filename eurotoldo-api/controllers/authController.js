const bcrypt = require("bcryptjs");
const jwt = require("jsonwebtoken");

const USERS_COLLECTION = "users";
const HASH_ROUNDS = 12;

function getUsersCollection(request) {

    return request.app.locals.database.collection(
            USERS_COLLECTION
    );
}

function normalizeUsername(username) {

    return String(username || "")
            .trim()
            .toLowerCase();
}

function publicUser(user) {

    return {
        id: user.id,
        username: user.username,
        fullName: user.fullName,
        role: user.role,
        active: user.active
    };
}

async function prepareUsersCollection(collection) {

    await collection.createIndex(
            {username: 1},
            {unique: true}
    );

    await collection.createIndex(
            {id: 1},
            {unique: true}
    );
}

async function setupManager(request, response) {

    try {
        const users = getUsersCollection(request);

        await prepareUsersCollection(users);

        const registeredUsers
                = await users.countDocuments();

        if (registeredUsers > 0) {
            return response.status(409).json({
                message: "El gerente inicial ya fue registrado."
            });
        }

        const {
            id,
            username,
            password,
            fullName
        } = request.body;

        const numericId = Number(id);
        const normalizedUsername
                = normalizeUsername(username);

        if (!Number.isInteger(numericId)
                || numericId <= 0) {

            return response.status(400).json({
                message: "El ID del usuario no es válido."
            });
        }

        if (!/^[a-z0-9._-]{4,30}$/.test(
                normalizedUsername)) {

            return response.status(400).json({
                message: "El nombre de usuario no es válido."
            });
        }

        if (typeof fullName !== "string"
                || fullName.trim().length < 3) {

            return response.status(400).json({
                message: "El nombre completo no es válido."
            });
        }

        if (typeof password !== "string"
                || password.length < 8) {

            return response.status(400).json({
                message: "La contraseña debe tener al menos 8 caracteres."
            });
        }

        const passwordHash = await bcrypt.hash(
                password,
                HASH_ROUNDS
        );

        const manager = {
            id: numericId,
            username: normalizedUsername,
            passwordHash,
            fullName: fullName.trim(),
            role: "MANAGER",
            active: true,
            createdAt: new Date(),
            updatedAt: new Date()
        };

        await users.insertOne(manager);

        return response.status(201).json({
            message: "Gerente registrado correctamente.",
            user: publicUser(manager)
        });

    } catch (error) {
        console.error(
                "Error al registrar el gerente:",
                error.message
        );

        return response.status(500).json({
            message: "No se pudo registrar el gerente."
        });
    }
}

async function login(request, response) {

    try {
        const users = getUsersCollection(request);

        const username = normalizeUsername(
                request.body.username
        );

        const password = request.body.password;

        if (!username || typeof password !== "string") {
            return response.status(400).json({
                message: "Ingrese el usuario y la contraseña."
            });
        }

        const user = await users.findOne({username});

        if (!user || user.active !== true) {
            return response.status(401).json({
                message: "Usuario o contraseña incorrectos."
            });
        }

        const passwordMatches = await bcrypt.compare(
                password,
                user.passwordHash
        );

        if (!passwordMatches) {
            return response.status(401).json({
                message: "Usuario o contraseña incorrectos."
            });
        }

        if (!process.env.JWT_SECRET) {
            throw new Error(
                    "JWT_SECRET no está configurado."
            );
        }

        const token = jwt.sign(
                {
                    username: user.username,
                    fullName: user.fullName,
                    role: user.role
                },
                process.env.JWT_SECRET,
                {
                    subject: String(user._id),
                    expiresIn: "8h"
                }
        );

        return response.status(200).json({
            message: "Inicio de sesión correcto.",
            token,
            user: publicUser(user)
        });

    } catch (error) {
        console.error(
                "Error al iniciar sesión:",
                error.message
        );

        return response.status(500).json({
            message: "No se pudo iniciar sesión."
        });
    }
}

module.exports = {
    setupManager,
    login
};
