const express = require("express");

const {
    setupManager,
    login
} = require("../controllers/authController");

const router = express.Router();

// Bootstrap is opt-in; in that mode the server listens on loopback only.
if (process.env.ENABLE_LOCAL_SETUP === "true") {
    router.post("/setup-manager", setupManager);
}
router.post("/login", login);

module.exports = router;
