const test = require("node:test");
const assert = require("node:assert/strict");
const api = require("../controllers/equipmentController");

const examples = {
    TENT: { size: "3x3", capacity: 8, material: "Lona" },
    CHAIR: { material: "Madera", color: "Azul" },
    TABLE: { shape: "Redonda", capacity: 6 },
    CHANDELIER: { material: "Metal", numberOfLights: 5 },
    GENERAL: {}
};

function fixture() {
    let stored;
    const collection = {
        findOne: ({ id }) => stored?.id === id ? structuredClone(stored) : null,
        insertOne: item => { stored = structuredClone(item); },
        updateOne: ({ id }, update) => {
            if (stored?.id !== id) return { matchedCount: 0 };
            Object.assign(stored, update.$set);
            for (const key of Object.keys(update.$unset)) delete stored[key];
            return { matchedCount: 1 };
        }
    };
    return async (handler, body) => {
        const request = { body, params: { id: 1 }, app: { locals: {
            database: { collection: () => collection }
        } } };
        const response = {
            code: 200,
            status(code) { this.code = code; return this; },
            json(data) { this.data = data; }
        };
        await handler(request, response);
        return response;
    };
}

const common = { id: 1, name: "Demo", rentalPrice: 10, totalQuantity: 4, availableQuantity: 3 };
for (const [type, details] of Object.entries(examples)) {
    test("Create, read and update " + type, async () => {
        const call = fixture();
        const item = { ...common, equipmentType: type, ...details };
        assert.equal((await call(api.createEquipment, item)).code, 201);
        assert.deepEqual((await call(api.getEquipmentById)).data, item);
        for (const field of Object.keys(details)) {
            const invalid = { ...item, [field]: typeof details[field] === "string" ? " " : 0 };
            assert.equal((await call(api.updateEquipment, invalid)).code, 400);
            assert.equal((await fixture()(api.createEquipment, invalid)).code, 400);
            assert.deepEqual((await call(api.getEquipmentById)).data, item);
        }
        assert.equal((await call(api.updateEquipment, common)).code, 200);
        assert.deepEqual((await call(api.getEquipmentById)).data, { ...common, equipmentType: "GENERAL" });
    });
}

test("Recognizes legacy names and rejects unknown types", async () => {
    const call = fixture();
    assert.equal((await call(api.createEquipment, { ...common, equipmentType: "Unknown" })).code, 400);
    assert.equal((await call(api.createEquipment, { ...common, equipmentType: "Chair", ...examples.CHAIR })).code, 201);
    assert.equal((await call(api.getEquipmentById)).data.equipmentType, "CHAIR");
});
