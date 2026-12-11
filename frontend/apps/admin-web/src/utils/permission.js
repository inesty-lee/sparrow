import tool from '@/utils/tool';

export function permission(data) {
	let permissions = tool.data.get("PERMISSIONS");
	if(!permissions || permissions.length === 0){
		return false;
	}
	// 超级管理员：后端返回通配符 *
	if(permissions.includes("*")){
		return true;
	}
	if(permissions.includes(data)){
		return true;
	}
	// 模块级通配符，例如 system:* 匹配 system:user:add
	return permissions.some(p => p.endsWith(":*") && data.startsWith(p.slice(0, -1)));
}

export function rolePermission(data) {
	let userInfo = tool.data.get("USER_INFO");
	if(!userInfo || !userInfo.role){
		return false;
	}
	let role = userInfo.role;
	return role.includes(data);
}
