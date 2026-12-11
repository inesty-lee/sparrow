import tool from '@/utils/tool';

export function permission(data) {
    let permissions = tool.data.get("PERMISSIONS");
    if (!permissions) {
        return false;
    }
    return permissions.includes(data);
}

export function rolePermission(data) {
    let roles = tool.data.get("ROLES");
    if (!roles) {
        return false;
    }
    return roles.includes(data);
}
