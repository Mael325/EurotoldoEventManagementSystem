const test = require("node:test");
const assert = require("node:assert/strict");
const api = require("../controllers/categoryController");

function fixture(initialCategories = [], equipment = []) {
    const categories = initialCategories.map(item => structuredClone(item));
    const matchesRegex = (value, specification) => new RegExp(
        specification.$regex,
        specification.$options ?? ""
    ).test(value);

    const categoryCollection = {
        find() {
            return {
                sort() {
                    return {
                        toArray: async () => structuredClone(categories)
                    };
                }
            };
        },
        async findOne(query) {
            if (query.$or) {
                return categories.find(item => query.$or.some(condition => {
                    if (condition.id !== undefined) return item.id === condition.id;
                    if (condition.name?.$regex) return matchesRegex(item.name, condition.name);
                    return false;
                })) ?? null;
            }

            return categories.find(item => {
                if (query.id?.$ne !== undefined && item.id === query.id.$ne) return false;
                if (query.id !== undefined && typeof query.id === "number" && item.id !== query.id) return false;
                if (query.name?.$regex && !matchesRegex(item.name, query.name)) return false;
                return true;
            }) ?? null;
        },
        async insertOne(item) {
            categories.push(structuredClone(item));
            return { insertedId: item.id };
        },
        async updateOne({ id }, update) {
            const item = categories.find(category => category.id === id);
            if (!item) return { matchedCount: 0 };
            Object.assign(item, update.$set);
            return { matchedCount: 1 };
        },
        async deleteOne({ id }) {
            const index = categories.findIndex(category => category.id === id);
            if (index < 0) return { deletedCount: 0 };
            categories.splice(index, 1);
            return { deletedCount: 1 };
        }
    };

    const equipmentCollection = {
        async findOne(query) {
            return equipment.find(item => item.category?.id === query["category.id"])
                ?? null;
        }
    };

    function call(handler, { body = {}, id = "1" } = {}) {
        const request = {
            body,
            params: { id },
            app: {
                locals: {
                    database: {
                        collection(name) {
                            return name === "categories"
                                ? categoryCollection
                                : equipmentCollection;
                        }
                    }
                }
            }
        };
        const response = {
            code: 200,
            status(code) {
                this.code = code;
                return this;
            },
            json(data) {
                this.data = data;
                return this;
            }
        };

        return Promise.resolve(handler(request, response)).then(() => response);
    }

    return { call, categories };
}

test("creates, lists and updates a valid category", async () => {
    const { call, categories } = fixture();
    const category = {
        id: 1,
        name: "Carpas",
        description: "Carpas para eventos"
    };

    assert.equal((await call(api.createCategory, { body: category })).code, 201);
    assert.equal(categories.length, 1);
    assert.equal((await call(api.getCategories)).data.length, 1);

    const updated = {
        ...category,
        name: "Carpas grandes",
        description: "Carpas de gran capacidad"
    };
    assert.equal((await call(api.updateCategory, { body: updated })).code, 200);
    assert.equal(categories[0].name, "Carpas grandes");
});

test("rejects invalid and duplicate categories", async () => {
    const existing = {
        id: 1,
        name: "Carpas",
        description: "Carpas para eventos"
    };
    const { call } = fixture([existing]);

    assert.equal((await call(api.createCategory, {
        body: { id: 2, name: " ", description: "x" }
    })).code, 400);
    assert.equal((await call(api.createCategory, {
        body: { ...existing, id: 2 }
    })).code, 409);
});

test("does not delete a category used by equipment", async () => {
    const category = {
        id: 1,
        name: "Carpas",
        description: "Carpas para eventos"
    };
    const { call, categories } = fixture(
        [category],
        [{ id: 10, category: { id: 1 } }]
    );

    assert.equal((await call(api.deleteCategory)).code, 409);
    assert.equal(categories.length, 1);
});

test("deletes an unused category", async () => {
    const category = {
        id: 1,
        name: "Carpas",
        description: "Carpas para eventos"
    };
    const { call, categories } = fixture([category]);

    assert.equal((await call(api.deleteCategory)).code, 200);
    assert.equal(categories.length, 0);
});
