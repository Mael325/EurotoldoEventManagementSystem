require("dotenv").config();

const express = require("express");
const { MongoClient } = require("mongodb");
const { initializeDatabase } = require("./databaseSetup");

const authRoutes = require("./routes/authRoutes");
const userRoutes = require("./routes/userRoutes");
const customerRoutes = require("./routes/customerRoutes");
const equipmentRoutes = require("./routes/equipmentRoutes");
const eventRoutes = require("./routes/eventRoutes");
const reservationRoutes = require(
    "./routes/reservationRoutes"
);

const quoteRoutes = require("./routes/quoteRoutes");

const paymentRoutes = require("./routes/paymentRoutes");
const categoryRoutes = require("./routes/categoryRoutes");
const { authenticateToken } = require("./middleware/authMiddleware");

const app = express();
const port = process.env.PORT || 3000;

app.use(express.json());

const missingSettings = [
    "MONGO_URI",
    "DB_NAME",
    "JWT_SECRET"
].filter(name => !process.env[name]?.trim());

if (missingSettings.length > 0) {
    console.error(
        "Configuración incompleta en .env. Faltan:",
        missingSettings.join(", ")
    );
    process.exit(1);
}

const client = new MongoClient(process.env.MONGO_URI);

app.get("/", (request, response) => {
    response.json({
        status: "ok",
        message: "La API de Eurotoldo y MongoDB están conectados"
    });
});

app.get("/health/ready", async (request, response) => {
    try {
        await request.app.locals.database.command({ ping: 1 });
        return response.json({ status: "ok" });
    } catch {
        return response.status(503).json({ status: "unavailable" });
    }
});

app.use("/api/auth", authRoutes);
app.use("/api/users", userRoutes);
app.use("/api/customers", authenticateToken, customerRoutes);
app.use("/api/equipment", authenticateToken, equipmentRoutes);
app.use("/api/events", authenticateToken, eventRoutes);
app.use("/api/reservations", authenticateToken, reservationRoutes);
app.use("/api/quotes", authenticateToken, quoteRoutes);
app.use("/api/payments", authenticateToken, paymentRoutes);
app.use("/api/categories", authenticateToken, categoryRoutes);

async function startServer() {
    try {
        await client.connect();

        const database = client.db(process.env.DB_NAME);
        await database.command({ ping: 1 });
        await initializeDatabase(database);

        app.locals.database = database;

        console.log(
            `Conectado a MongoDB: ${process.env.DB_NAME}`
        );

        const host = process.env.ENABLE_LOCAL_SETUP === "true" ? "127.0.0.1" : "0.0.0.0";
        app.listen(port, host, () => {
            console.log(
                `API ejecutándose en http://${host}:${port}`
            );
        });

    } catch (error) {
        console.error(
            "Error al conectar con MongoDB:",
            error.message
        );

        process.exit(1);
    }
}

startServer();
