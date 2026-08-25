function getUserRole() {
    return localStorage.getItem("role");
}

function isLoggedIn() {
    return localStorage.getItem("token") !== null;
}

function hasPermission(permission) {

    const role = getUserRole();

    if (!role) {
        return false;
    }

    const permissions = ROLE_PERMISSIONS[role];

    if (!permissions) {
        return false;
    }

    return permissions.includes(permission);
}