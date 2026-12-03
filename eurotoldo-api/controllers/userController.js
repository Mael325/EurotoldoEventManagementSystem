const bcrypt = require("bcryptjs");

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
        active: user.active,
        createdAt: user.createdAt,
        updatedAt: user.updatedAt
    };
}

function parseUserId(value) {

    const id = Number(value);

    if (!Number.isInteger(id) || id <= 0) {
        return null;
    }

    return id;
}

function isValidUsername(username) {

    return /^[a-z0-9._-]{4,30}$/.test(
            username
    );
}

function isValidFullName(fullName) {

    return typeof fullName === "string"
            && fullName.trim().length >= 3;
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

function databaseError(
        response,
        error,
        operation) {

    if (error && error.code === 11000) {
        return response.status(409).json({
            message: "El ID o nombre de usuario ya existe."
        });
    }

    console.error(
            `Error al ${operation}:`,
            error.message
    );

    return response.status(500).json({
        message: `No se pudo ${operation}.`
    });
}

async function getUsers(request, response) {

    try {
        const users = getUsersCollection(request);

        await prepareUsersCollection(users);

        const registeredUsers = await users
                .find({})
                .sort({id: 1})
                .toArray();

        return response.status(200).json(
                registeredUsers.map(publicUser)
        );

    } catch (error) {
        return databaseError(
                response,
                error,
                "consultar los usuarios"
        );
    }
}

async function getUserById(request, response) {

    try {
        const id = parseUserId(
                request.params.id
        );

        if (id === null) {
            return response.status(400).json({
                message: "El ID del usuario no es válido."
            });
        }

        const users = getUsersCollection(request);
        const user = await users.findOne({id});

        if (!user) {
            return response.status(404).json({
                message: "Usuario no encontrado."
            });
        }

        return response.status(200).json(
                publicUser(user)
        );

    } catch (error) {
        return databaseError(
                response,
                error,
                "buscar el usuario"
        );
    }
}

async function createUser(request, response) {

    try {
        const {
            id,
            username,
            password,
            fullName
        } = request.body;

        const numericId = parseUserId(id);

        const normalizedUsername
                = normalizeUsername(username);

        if (numericId === null) {
            return response.status(400).json({
                message: "El ID del usuario no es válido."
            });
        }

        if (!isValidUsername(
                normalizedUsername)) {

            return response.status(400).json({
                message: "El usuario debe tener entre "
                        + "4 y 30 caracteres y usar solamente "
                        + "letras, números, punto, guion "
                        + "o guion bajo."
            });
        }

        if (!isValidFullName(fullName)) {
            return response.status(400).json({
                message: "El nombre completo no es válido."
            });
        }

        if (typeof password !== "string"
                || password.length < 8) {

            return response.status(400).json({
                message: "La contraseña debe tener "
                        + "al menos 8 caracteres."
            });
        }

        const users = getUsersCollection(request);

        await prepareUsersCollection(users);

        const existingUser = await users.findOne({
            $or: [
                {id: numericId},
                {username: normalizedUsername}
            ]
        });

        if (existingUser) {
            return response.status(409).json({
                message: "El ID o nombre de usuario ya existe."
            });
        }

        const now = new Date();

        const user = {
            id: numericId,
            username: normalizedUsername,
            passwordHash: await bcrypt.hash(
                    password,
                    HASH_ROUNDS
            ),
            fullName: fullName.trim(),
            role: "OPERATOR",
            active: true,
            createdAt: now,
            updatedAt: now
        };

        await users.insertOne(user);

        return response.status(201).json({
            message: "Usuario operativo creado correctamente.",
            user: publicUser(user)
        });

    } catch (error) {
        return databaseError(
                response,
                error,
                "crear el usuario"
        );
    }
}

async function updateUser(request, response) {

    try {
        const id = parseUserId(
                request.params.id
        );

        if (id === null) {
            return response.status(400).json({
                message: "El ID del usuario no es válido."
            });
        }

        const normalizedUsername
                = normalizeUsername(
                        request.body.username
                );

        const fullName = request.body.fullName;

        if (!isValidUsername(
                normalizedUsername)) {

            return response.status(400).json({
                message: "El nombre de usuario no es válido."
            });
        }

        if (!isValidFullName(fullName)) {
            return response.status(400).json({
                message: "El nombre completo no es válido."
            });
        }

        const users = getUsersCollection(request);
        const currentUser = await users.findOne({id});

        if (!currentUser) {
            return response.status(404).json({
                message: "Usuario no encontrado."
            });
        }

        if (currentUser.role === "MANAGER") {
            return response.status(403).json({
                message: "La cuenta principal del gerente "
                        + "no se puede modificar desde aquí."
            });
        }

        const duplicateUsername
                = await users.findOne({
                    username: normalizedUsername,
                    id: {$ne: id}
                });

        if (duplicateUsername) {
            return response.status(409).json({
                message: "Ese nombre de usuario ya está registrado."
            });
        }

        await users.updateOne(
                {id},
                {
                    $set: {
                        username: normalizedUsername,
                        fullName: fullName.trim(),
                        updatedAt: new Date()
                    }
                }
        );

        const updatedUser = await users.findOne({id});

        return response.status(200).json({
            message: "Usuario actualizado correctamente.",
            user: publicUser(updatedUser)
        });

    } catch (error) {
        return databaseError(
                response,
                error,
                "actualizar el usuario"
        );
    }
}

async function setUserStatus(request, response) {

    try {
        const id = parseUserId(
                request.params.id
        );

        const active = request.body.active;

        if (id === null
                || typeof active !== "boolean") {

            return response.status(400).json({
                message: "El ID o estado del usuario no es válido."
            });
        }

        const users = getUsersCollection(request);
        const user = await users.findOne({id});

        if (!user) {
            return response.status(404).json({
                message: "Usuario no encontrado."
            });
        }

        if (user.role === "MANAGER") {
            return response.status(403).json({
                message: "La cuenta principal del gerente "
                        + "no se puede desactivar."
            });
        }

        await users.updateOne(
                {id},
                {
                    $set: {
                        active,
                        updatedAt: new Date()
                    }
                }
        );

        const updatedUser = await users.findOne({id});

        return response.status(200).json({
            message: active
                    ? "Usuario activado correctamente."
                    : "Usuario desactivado correctamente.",
            user: publicUser(updatedUser)
        });

    } catch (error) {
        return databaseError(
                response,
                error,
                "cambiar el estado del usuario"
        );
    }
}

async function changeUserPassword(
        request,
        response) {

    try {
        const id = parseUserId(
                request.params.id
        );

        const password = request.body.password;

        if (id === null) {
            return response.status(400).json({
                message: "El ID del usuario no es válido."
            });
        }

        if (typeof password !== "string"
                || password.length < 8) {

            return response.status(400).json({
                message: "La nueva contraseña debe tener "
                        + "al menos 8 caracteres."
            });
        }

        const users = getUsersCollection(request);
        const user = await users.findOne({id});

        if (!user) {
            return response.status(404).json({
                message: "Usuario no encontrado."
            });
        }

        const passwordHash = await bcrypt.hash(
                password,
                HASH_ROUNDS
        );

        await users.updateOne(
                {id},
                {
                    $set: {
                        passwordHash,
                        updatedAt: new Date()
                    }
                }
        );

        return response.status(200).json({
            message: "Contraseña actualizada correctamente."
        });

    } catch (error) {
        return databaseError(
                response,
                error,
                "cambiar la contraseña"
        );
    }
}

async function deleteUser(request, response) {

    try {
        const id = parseUserId(
                request.params.id
        );

        if (id === null) {
            return response.status(400).json({
                message: "El ID del usuario no es válido."
            });
        }

        const users = getUsersCollection(request);
        const user = await users.findOne({id});

        if (!user) {
            return response.status(404).json({
                message: "Usuario no encontrado."
            });
        }

        if (user.role === "MANAGER") {
            return response.status(403).json({
                message: "La cuenta principal del gerente "
                        + "no se puede eliminar."
            });
        }

        await users.deleteOne({id});

        return response.status(200).json({
            message: "Usuario eliminado correctamente."
        });

    } catch (error) {
        return databaseError(
                response,
                error,
                "eliminar el usuario"
        );
    }
}

module.exports = {
    getUsers,
    getUserById,
    createUser,
    updateUser,
    setUserStatus,
    changeUserPassword,
    deleteUser
};
