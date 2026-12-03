const CATEGORY_COLLECTION = "categories";
const MAINTENANCE_COLLECTION = "maintenance";
const DAMAGE_COLLECTION = "damages";

const numericTypes = [
    "int",
    "long",
    "double",
    "decimal"
];

async function ensureCollection(
        database,
        name,
        validationSchema) {

    const exists = await database
        .listCollections(
            {name},
            {nameOnly: true}
        )
        .hasNext();

    if (exists) {
        return;
    }

    await database.createCollection(
        name,
        {
            validator: {
                $jsonSchema: validationSchema
            },
            validationLevel: "moderate",
            validationAction: "error"
        }
    );
}

async function prepareCategories(database) {

    await ensureCollection(
        database,
        CATEGORY_COLLECTION,
        {
            bsonType: "object",
            required: [
                "id",
                "name",
                "description"
            ],
            properties: {
                id: {
                    bsonType: numericTypes,
                    description: "Identificador de categoría"
                },
                name: {
                    bsonType: "string",
                    minLength: 2
                },
                description: {
                    bsonType: "string",
                    minLength: 3
                },
                active: {
                    bsonType: "bool"
                },
                createdAt: {
                    bsonType: "date"
                },
                updatedAt: {
                    bsonType: "date"
                }
            }
        }
    );

    const categories = database.collection(
        CATEGORY_COLLECTION
    );

    await categories.createIndex(
        {id: 1},
        {
            unique: true,
            name: "unique_category_id"
        }
    );

    await categories.createIndex(
        {name: 1},
        {
            unique: true,
            name: "unique_category_name"
        }
    );

    if (await categories.countDocuments() === 0) {

        const now = new Date();

        await categories.insertMany([
            {
                id: 1,
                name: "Carpas",
                description:
                    "Carpas y estructuras para eventos.",
                active: true,
                createdAt: now,
                updatedAt: now
            },
            {
                id: 2,
                name: "Mesas",
                description:
                    "Mesas para invitados y servicios.",
                active: true,
                createdAt: now,
                updatedAt: now
            },
            {
                id: 3,
                name: "Sillas",
                description:
                    "Sillas para diferentes tipos de eventos.",
                active: true,
                createdAt: now,
                updatedAt: now
            },
            {
                id: 4,
                name: "Textiles",
                description:
                    "Manteles, cobertores y elementos textiles.",
                active: true,
                createdAt: now,
                updatedAt: now
            },
            {
                id: 5,
                name: "Decoración e iluminación",
                description:
                    "Candelabros, luces y elementos decorativos.",
                active: true,
                createdAt: now,
                updatedAt: now
            },
            {
                id: 6,
                name: "Otros",
                description:
                    "Equipos que no pertenecen a otra categoría.",
                active: true,
                createdAt: now,
                updatedAt: now
            }
        ]);
    }
}

async function prepareMaintenance(database) {

    await ensureCollection(
        database,
        MAINTENANCE_COLLECTION,
        {
            bsonType: "object",
            required: [
                "id",
                "equipmentId",
                "type",
                "description",
                "status",
                "scheduledDate"
            ],
            properties: {
                id: {
                    bsonType: numericTypes
                },
                equipmentId: {
                    bsonType: numericTypes
                },
                type: {
                    bsonType: "string",
                    enum: [
                        "PREVENTIVE",
                        "CORRECTIVE"
                    ]
                },
                description: {
                    bsonType: "string",
                    minLength: 3
                },
                status: {
                    bsonType: "string",
                    enum: [
                        "SCHEDULED",
                        "IN_PROGRESS",
                        "COMPLETED",
                        "CANCELLED"
                    ]
                },
                scheduledDate: {
                    bsonType: [
                        "date",
                        "string"
                    ]
                },
                completedDate: {
                    bsonType: [
                        "date",
                        "string",
                        "null"
                    ]
                },
                technician: {
                    bsonType: [
                        "string",
                        "null"
                    ]
                },
                cost: {
                    bsonType: numericTypes,
                    minimum: 0
                },
                createdAt: {
                    bsonType: "date"
                },
                updatedAt: {
                    bsonType: "date"
                }
            }
        }
    );

    const maintenance = database.collection(
        MAINTENANCE_COLLECTION
    );

    await maintenance.createIndex(
        {id: 1},
        {
            unique: true,
            name: "unique_maintenance_id"
        }
    );

    await maintenance.createIndex(
        {equipmentId: 1},
        {name: "maintenance_equipment"}
    );

    await maintenance.createIndex(
        {status: 1},
        {name: "maintenance_status"}
    );
}

async function prepareDamages(database) {

    await ensureCollection(
        database,
        DAMAGE_COLLECTION,
        {
            bsonType: "object",
            required: [
                "id",
                "reservationId",
                "equipmentId",
                "damagedQuantity",
                "description",
                "chargeAmount",
                "inspectedAt",
                "inspectedBy"
            ],
            properties: {
                id: {
                    bsonType: numericTypes
                },
                reservationId: {
                    bsonType: numericTypes
                },
                equipmentId: {
                    bsonType: numericTypes
                },
                damagedQuantity: {
                    bsonType: numericTypes,
                    minimum: 1
                },
                description: {
                    bsonType: "string",
                    minLength: 3
                },
                chargeAmount: {
                    bsonType: numericTypes,
                    minimum: 0
                },
                status: {
                    bsonType: "string",
                    enum: [
                        "REPORTED",
                        "CHARGED",
                        "RESOLVED"
                    ]
                },
                inspectedAt: {
                    bsonType: [
                        "date",
                        "string"
                    ]
                },
                inspectedBy: {
                    bsonType: "string",
                    minLength: 2
                },
                createdAt: {
                    bsonType: "date"
                },
                updatedAt: {
                    bsonType: "date"
                }
            }
        }
    );

    const damages = database.collection(
        DAMAGE_COLLECTION
    );

    await damages.createIndex(
        {id: 1},
        {
            unique: true,
            name: "unique_damage_id"
        }
    );

    await damages.createIndex(
        {reservationId: 1},
        {name: "damage_reservation"}
    );

    await damages.createIndex(
        {equipmentId: 1},
        {name: "damage_equipment"}
    );
}

async function initializeDatabase(database) {

    await prepareCategories(database);
    await prepareMaintenance(database);
    await prepareDamages(database);

    console.log(
        "Colecciones listas: "
        + "categories, maintenance y damages"
    );
}

module.exports = {
    initializeDatabase
};
