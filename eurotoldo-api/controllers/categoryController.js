async function getCategories(request, response) {
    try {
        const database = request.app.locals.database;
        const categories = await database.collection("categories")
            .find({}, { projection: { _id: 0 } })
            .sort({ id: 1 })
            .toArray();

        return response.json(categories);
    } catch (error) {
        console.error("Error al consultar categorías:", error.message);
        return response.status(500).json({
            message: "No se pudieron consultar las categorías."
        });
    }
}

const { getNextSequenceId } = require("../utils/idGenerator");

async function createCategory(request, response) {
    const body = request.body || {};
    const name = typeof body.name === "string" ? body.name.trim() : "";
    const description = typeof body.description === "string"
        ? body.description.trim()
        : "";

    if (name.length < 2 || description.length < 3) {
        return response.status(400).json({
            message: "El nombre debe tener al menos 2 caracteres y la descripción, 3."
        });
    }

    try {
        const categories = request.app.locals.database.collection("categories");
        const id = await getNextSequenceId(categories);
        const now = new Date();

        await categories.insertOne({
            id, name, description,
            active: true,
            createdAt: now,
            updatedAt: now
        });

        return response.status(201).json({ id, name, description });
    } catch (error) {
        if (error.code === 11000) {
            const message = error.keyPattern?.name
                ? "Ya existe una categoría con ese nombre."
                : "Conflicto de identificador. Vuelve a intentarlo.";
            return response.status(409).json({ message });
        }

        console.error("Error al crear categoría:", error.message);
        return response.status(500).json({
            message: "No se pudo crear la categoría."
        });
    }
}

async function getCategoryById(request, response) {
    const rawId = request.params.id;
    const id = Number(rawId);

    if (!/^[1-9]\d*$/.test(rawId) || !Number.isSafeInteger(id)) {
        return response.status(400).json({
            message: "El ID debe ser un entero positivo."
        });
    }

    try {
        const categories = request.app.locals.database.collection("categories");
        const category = await categories.findOne(
            { id },
            { projection: { _id: 0 } }
        );

        if (!category) {
            return response.status(404).json({
                message: "Categoría no encontrada."
            });
        }

        return response.json(category);
    } catch (error) {
        console.error("Error al buscar la categoría:", error.message);
        return response.status(500).json({
            message: "No se pudo consultar la categoría."
        });
    }
}

async function updateCategory(request, response) {
    const rawId = request.params.id;
    const id = Number(rawId);

    if (!/^[1-9]\d*$/.test(rawId) || !Number.isSafeInteger(id)) {
        return response.status(400).json({
            message: "El ID debe ser un entero positivo."
        });
    }

    const body = request.body || {};
    const name = typeof body.name === "string" ? body.name.trim() : "";
    const description = typeof body.description === "string"
        ? body.description.trim()
        : "";

    if (name.length < 2 || description.length < 3) {
        return response.status(400).json({
            message: "El nombre debe tener al menos 2 caracteres y la descripción, 3."
        });
    }

    try {
        const categories = request.app.locals.database.collection("categories");
        const result = await categories.updateOne(
            { id },
            { $set: { name, description, updatedAt: new Date() } }
        );

        if (result.matchedCount === 0) {
            return response.status(404).json({
                message: "Categoría no encontrada."
            });
        }

        return response.status(200).json({ id, name, description });
    } catch (error) {
        if (error.code === 11000) {
            return response.status(409).json({
                message: "Ya existe una categoría con ese nombre."
            });
        }

        console.error("Error al actualizar categoría:", error.message);
        return response.status(500).json({
            message: "No se pudo actualizar la categoría."
        });
    }
}

async function deleteCategory(request, response) {
    const rawId = request.params.id;
    const id = Number(rawId);

    if (!/^[1-9]\d*$/.test(rawId) || !Number.isSafeInteger(id)) {
        return response.status(400).json({
            message: "El ID debe ser un entero positivo."
        });
    }

    try {
        const database = request.app.locals.database;
        const categories = database.collection("categories");
        const category = await categories.findOne({ id });

        if (!category) {
            return response.status(404).json({
                message: "Categoría no encontrada."
            });
        }

        const equipment = await database.collection("equipment").findOne(
            { "category.id": id },
            { projection: { _id: 1 } }
        );

        if (equipment) {
            return response.status(409).json({
                message: "No se puede eliminar: hay equipos que usan esta categoría."
            });
        }

        const result = await categories.deleteOne({ id });

        if (result.deletedCount === 0) {
            return response.status(404).json({
                message: "Categoría no encontrada."
            });
        }

        return response.status(200).json({
            message: "Categoría eliminada correctamente."
        });
    } catch (error) {
        console.error("Error al eliminar categoría:", error.message);
        return response.status(500).json({
            message: "No se pudo eliminar la categoría."
        });
    }
}

module.exports = {
    getCategories,
    createCategory,
    getCategoryById,
    updateCategory,
    deleteCategory
};

