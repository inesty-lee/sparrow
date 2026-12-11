package org.clean.common.secure;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.StpUtil;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

/**
 * 登录实体上下文（支持多认证域）。
 * <p>管理端使用默认 StpLogic，商家端/消费者端使用各自的 StpLogic；
 * 当前请求命中哪个域由 {@link AuthRealmManager#currentRealm()} 判断。
 */
@UtilityClass
@Slf4j
public class AuthContextHolder {

	// redis 保存当前session前缀
	private static final String LOGIN_USER_KEY = "session_user";
	// SaSession 中存储权限码列表的 key
	private static final String PERMISSIONS_KEY = "session_permissions";

	public static final StpLogic DEFAULT = StpUtil.stpLogic;
	public static final StpLogic ADMIN = new StpLogic("admin");
	public static final StpLogic USER = new StpLogic("user");
	public static final StpLogic XXX = new StpLogic("xx");


	/**
	 * 获取当前登录用户（按当前请求的认证域读取会话）
	 */
	public SessionUser getUser() {
		try {
			SaSession session = AuthRealmManager.currentLogic().getSession(false);
			if (session == null) {
				return null;
			}
			Object o = session.get(LOGIN_USER_KEY);
			if (o instanceof SessionUser) {
				return (SessionUser) o;
			}
		} catch (Exception e) {
			// ✅ 捕获异常：定时任务、系统初始化等场景没有 token
			log.debug("获取当前登录用户失败（可能是非 HTTP 请求场景）: {}", e.getMessage());
		}
		return null;
	}

	/**
	 * 按 loginId 读取管理端会话
	 */
	public SessionUser getUser(String loginId) {
		return getUser(AuthRealm.ADMIN, loginId);
	}

	/**
	 * 按认证域 + loginId 读取会话。
	 * <p>isCreate=false：loginId 不存在时返回 null，避免为非法参数创建垃圾会话。
	 */
	public SessionUser getUser(AuthRealm realm, String loginId) {
		SaSession session = AuthRealmManager.logic(realm).getSessionByLoginId(loginId, false);
		if (session == null) {
			return null;
		}
		Object o = session.get(LOGIN_USER_KEY);
		if (o instanceof SessionUser) {
			return (SessionUser) o;
		}
		return null;
	}

	/**
	 * 按会话键读取管理端登录用户（用于在线用户列表等遍历场景）。
	 *
	 * <p>注意：入参必须是 searchSessionId 返回的<b>完整会话键</b>；
	 * 内部使用 getSessionBySessionId（isCreate=false），
	 * 会话不存在时返回 null，不会创建多余会话（若误用 getSessionByLoginId 会因 isCreate 默认 true 产生垃圾键）。
	 */
	public SessionUser getUserBySessionKey(String sessionKey) {
		return getUserBySessionKey(AuthRealm.ADMIN, sessionKey);
	}

	public SessionUser getUserBySessionKey(AuthRealm realm, String sessionKey) {
		try {
			SaSession session = AuthRealmManager.logic(realm).getSessionBySessionId(sessionKey);
			if (session == null) {
				return null;
			}
			Object o = session.get(LOGIN_USER_KEY);
			if (o instanceof SessionUser) {
				return (SessionUser) o;
			}
		} catch (Exception e) {
			log.debug("按会话键读取登录用户失败: {}", e.getMessage());
		}
		return null;
	}

	/**
	 * 用户登录（默认管理端）
	 * @param sessionUser 登录实体
	 */
	public static void login(SessionUser sessionUser) {
		login(AuthRealm.ADMIN, sessionUser);
	}

	/**
	 * 用户登录到指定认证域
	 */
	public static void login(AuthRealm realm, SessionUser sessionUser) {
		StpLogic logic = AuthRealmManager.logic(realm);
		logic.login(sessionUser.getUserId());
		logic.getSession().set(LOGIN_USER_KEY, sessionUser);
	}

	public static void logout() {
		AuthRealmManager.currentLogic().logout();
	}

	/**
	 * 保存权限码列表到当前认证域的 SaSession
	 * 在 user-info 接口和部门切换时调用
	 */
	public static void setPermissions(List<String> permissions) {
		try {
			SaSession session = AuthRealmManager.currentLogic().getSession();
			session.set(PERMISSIONS_KEY, permissions != null ? permissions : Collections.emptyList());
		} catch (Exception e) {
			log.debug("保存权限列表失败: {}", e.getMessage());
		}
	}

	/**
	 * 从当前认证域的 SaSession 获取权限码列表
	 */
	@SuppressWarnings("unchecked")
	public List<String> getPermissions() {
		try {
			SaSession session = AuthRealmManager.currentLogic().getSession(false);
			if (session == null) {
				return Collections.emptyList();
			}
			Object o = session.get(PERMISSIONS_KEY);
			if (o instanceof List) {
				return (List<String>) o;
			}
		} catch (Exception e) {
			log.debug("获取权限列表失败: {}", e.getMessage());
		}
		return Collections.emptyList();
	}

	/**
	 * 按 loginId 获取管理端权限码列表（供 StpInterface.getPermissionList 调用）
	 */
	@SuppressWarnings("unchecked")
	public List<String> getPermissions(String loginId) {
		return getPermissions(AuthRealm.ADMIN, loginId);
	}

	/**
	 * 按认证域 + loginId 获取权限码列表
	 */
	@SuppressWarnings("unchecked")
	public List<String> getPermissions(AuthRealm realm, String loginId) {
		try {
			SaSession session = AuthRealmManager.logic(realm).getSessionByLoginId(loginId, false);
			if (session == null) {
				return Collections.emptyList();
			}
			Object o = session.get(PERMISSIONS_KEY);
			if (o instanceof List) {
				return (List<String>) o;
			}
		} catch (Exception e) {
			log.debug("按 loginId 获取权限列表失败: {}", e.getMessage());
		}
		return Collections.emptyList();
	}

}
