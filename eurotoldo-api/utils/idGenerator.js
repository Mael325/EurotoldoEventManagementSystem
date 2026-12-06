async function getNextSequenceId(collection) {
    const latestDoc = await collection
        .find({}, { projection: { id: 1, _id: 0 } })
        .sort({ id: -1 })
        .limit(1)
        .toArray();

    if (latestDoc.length === 0 || !Number.isInteger(latestDoc[0].id)) {
        return 1;
    }

    return latestDoc[0].id + 1;
}

module.exports = {
    getNextSequenceId
};