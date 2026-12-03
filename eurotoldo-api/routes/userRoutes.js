const express = require("express");

const {
    getUsers,
    getUserById,
    createUser,
    updateUser,
    setUserStatus,
    changeUserPassword,
    deleteUser
} = require("../controllers/userController");

const {
    authenticateToken,
    requireManager
} = require("../middleware/authMiddleware");

const router = express.Router();

router.use(
        authenticateToken,
        requireManager
);

router.get("/", getUsers);
router.get("/:id", getUserById);
router.post("/", createUser);
router.put("/:id", updateUser);

router.patch(
        "/:id/status",
        setUserStatus
);

router.put(
        "/:id/status",
        setUserStatus
);

router.patch(
        "/:id/password",
        changeUserPassword
);

router.put(
        "/:id/password",
        changeUserPassword
);

router.delete("/:id", deleteUser);

module.exports = router;
