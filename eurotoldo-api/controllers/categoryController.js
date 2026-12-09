const COLLECTION_NAME = "categories";

function getCategoriesCollection(request) {
    return request.app.locals.database.collection(COLLECTION_NAME);
}

function parseId(value) {
    const id = Number(value);
    return Number.isInteger(id) && id > 0 ? id : null;
}

function prepareCategory(body, id) {
    if (body === null
            || typeof body !== "object"
            || Array.isArray(body)) {
        return null;
    }

    const name = typeof body.name === "string"
        ? body.name.trim() : "";
    const description = typeof body.description === "string"
        ? body.description.trim() : "";

    if (id === null || name.length < 2 || description.length < 3) {
        return null;
    }

    return { id, name, description };
}

async function getCategories(request, response) {
    try {
        const categories = await getCategoriesCollection(request)
            .find({}, { projection: { _id: 0 } })
            .sort({ name: 1 })
            .toArray();

        response.json(categories);
    } catch (error) {
        console.error("Error al consultar categorías:", error.message);
        response.status(500).json({
            message: "No se pudieron consultar las categorías."
        });
    }
}

async function getCategoryById(request, response) {
    try {
        const id = parseId(request.params.id);

        if (id === null) {
            return response.status(400).json({
                message: "El ID de la categoría no es válido."
            });
        }

        const category = await getCategoriesCollection(request)
            .findOne({ id }, { projection: { _id: 0 } });

        if (!category) {
            return response.status(404).json({
                message: "Categoría no encontrada."
            });
        }

        response.json(category);
    } catch (error) {
        console.error("Error al buscar la categoría:", error.message);
        response.status(500).json({
            message: "No se pudo buscar la categoría."
        });
    }
}

async function createCategory(request, response) {
    try {
        const id = parseId(request.body.id);
        const category = prepareCategory(request.body, id);

        if (category === null) {
            return response.status(400).json({
                message: "Los datos de la categoría no son válidos."
            });
        }

        const collection = getCategoriesCollection(request);
        const duplicate = await collection.findOne({
            $or: [
                { id },
                { name: { $regex: `^${escapeRegex(category.name)}$`, $options: "i" } }
            ]
        });

        if (duplicate) {
            return response.status(409).json({
                message: "Ya existe una categoría con ese ID o nombre."
            });
        }

        const now = new Date();
        const document = {
            ...category,
            active: true,
            createdAt: now,
            updatedAt: now
        };

        await collection.insertOne(document);
        response.status(201).json({
            message: "Categoría registrada correctamente.",
            category: document
        });
    } catch (error) {
        console.error("Error al registrar la categoría:", error.message);
        response.status(500).json({
            message: "No se pudo registrar la categoría."
        });
    }
}

async function updateCategory(request, response) {
    try {
        const id = parseId(request.params.id);
        const category = prepareCategory(request.body, id);

        if (category === null) {
            return response.status(400).json({
                message: "Los datos de la categoría no son válidos."
            });
        }

        const collection = getCategoriesCollection(request);
        const duplicate = await collection.findOne({
            id: { $ne: id },
            name: { $regex: `^${escapeRegex(category.name)}$`, $options: "i" }
        });

        if (duplicate) {
            return response.status(409).json({
                message: "Ya existe una categoría con ese nombre."
            });
        }

        const result = await collection.updateOne(
            { id },
            {
                $set: {
                    name: category.name,
                    description: category.description,
                    updatedAt: new Date()
                }
            }
        );

        if (result.matchedCount === 0) {
            return response.status(404).json({
                message: "Categoría no encontrada."
            });
        }

        response.json({ message: "Categoría actualizada correctamente." });
    } catch (error) {
        console.error("Error al actualizar la categoría:", error.message);
        response.status(500).json({
            message: "No se pudo actualizar la categoría."
        });
    }
}

async function deleteCategory(request, response) {
    try {
        const id = parseId(request.params.id);

        if (id === null) {
            return response.status(400).json({
                message: "El ID de la categoría no es válido."
            });
        }

        const category = await getCategoriesCollection(request).findOne({ id });

        if (!category) {
            return response.status(404).json({
                message: "Categoría no encontrada."
            });
        }

        const inUse = await request.app.locals.database
            .collection("equipment")
            .findOne({ "category.id": id });

        if (inUse) {
            return response.status(409).json({
                message: "No se puede eliminar una categoría utilizada por equipos."
            });
        }

        await getCategoriesCollection(request).deleteOne({ id });
        response.json({ message: "Categoría eliminada correctamente." });
    } catch (error) {
        console.error("Error al eliminar la categoría:", error.message);
        response.status(500).json({
            message: "No se pudo eliminar la categoría."
        });
    }
}

function escapeRegex(value) {
    return value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
}

module.exports = {
    getCategories,
    getCategoryById,
    createCategory,
    updateCategory,
    deleteCategory
};
