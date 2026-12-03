const express = require("express");

const {
    setupManager,
    login
} = require("../controllers/authController");

const router = express.Router();

router.post("/setup-manager", setupManager);
router.post("/login", login);

module.exports = router;
