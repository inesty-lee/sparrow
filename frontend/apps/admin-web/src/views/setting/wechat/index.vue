<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-select v-model="accountId" placeholder="选择微信应用" style="width: 260px; margin-right: 10px;" @change="onAccountChange">
					<el-option v-for="item in accounts" :key="item.id" :label="item.accountName" :value="item.id"></el-option>
				</el-select>
				<el-button icon="el-icon-refresh" @click="loadAccounts">刷新应用</el-button>
				<el-tag v-if="currentAccount" type="success" style="margin-left: 10px;">{{ appTypeLabel(currentAccount.appType) }} · {{ currentAccount.appId }}</el-tag>
			</div>
		</el-header>

		<el-main>
			<el-tabs v-model="activeTab" @tab-change="onTabChange">
				<!-- 应用配置 -->
				<el-tab-pane label="应用配置" name="account">
					<div class="toolbar">
						<el-button v-auth="'system:wechat:account:add'" type="primary" icon="el-icon-plus" @click="openAccountDialog()">新增微信应用</el-button>
					</div>
					<el-table :data="accountPage.records" border v-loading="accountPage.loading">
						<el-table-column prop="accountName" label="应用名称" min-width="160"></el-table-column>
						<el-table-column prop="id" label="应用ID" width="180"></el-table-column>
						<el-table-column prop="appId" label="AppId" min-width="180"></el-table-column>
						<el-table-column label="应用类型" width="110">
							<template #default="scope">{{ appTypeLabel(scope.row.appType) }}</template>
						</el-table-column>
						<el-table-column label="账号类型" width="100">
							<template #default="scope">{{ scope.row.appType === 'MP' ? accountTypeLabel(scope.row.accountType) : '-' }}</template>
						</el-table-column>
						<el-table-column label="回调路径" min-width="230">
							<template #default="scope">
								<template v-if="scope.row.appType === 'MP'">
									<span>/wechat/callback/{{ scope.row.id }}</span>
									<el-button text type="primary" @click="copyCallback(scope.row)">复制</el-button>
								</template>
								<span v-else>-</span>
							</template>
						</el-table-column>
						<el-table-column label="认证" width="80">
							<template #default="scope">
								<el-tag v-if="scope.row.appType === 'MP'" :type="scope.row.verified === 1 ? 'success' : 'info'" size="small">{{ scope.row.verified === 1 ? '已认证' : '未认证' }}</el-tag>
								<span v-else>-</span>
							</template>
						</el-table-column>
						<el-table-column label="状态" width="80">
							<template #default="scope">
								<el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">{{ scope.row.status === 1 ? '启用' : '禁用' }}</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="操作" width="180" fixed="right">
							<template #default="scope">
								<el-button v-auth="'system:wechat:account:edit'" text type="primary" @click="openAccountDialog(scope.row)">编辑</el-button>
								<el-button v-auth="'system:wechat:account:delete'" text type="danger" @click="deleteAccount(scope.row)">删除</el-button>
							</template>
						</el-table-column>
					</el-table>
					<el-pagination
						style="margin-top: 15px; justify-content: flex-end;"
						layout="total, prev, pager, next"
						:total="accountPage.total"
						:page-size="accountQuery.pageSize"
						:current-page="accountQuery.pageNumber"
						@current-change="handleAccountPageChange"
					></el-pagination>
				</el-tab-pane>

				<!-- 菜单管理 -->
				<el-tab-pane v-if="isMpAccount" label="菜单管理" name="menu">
					<div class="toolbar">
						<template v-if="menuView === 'local'">
							<el-button v-auth="'system:wechat:menu:publish'" type="warning" :loading="publishing" @click="publishMenu">发布到公众号</el-button>
							<el-button v-auth="'system:wechat:menu:list'" :loading="remoteLoading" @click="loadRemoteMenu">查看线上菜单</el-button>
						</template>
						<template v-else>
							<el-tag type="info" effect="plain">线上菜单只读预览</el-tag>
							<el-button v-auth="'system:wechat:menu:list'" :loading="remoteLoading" @click="loadRemoteMenu">刷新</el-button>
							<el-button @click="menuView = 'local'">返回本地编辑</el-button>
						</template>
						<el-button v-auth="'system:wechat:menu:publish'" type="success" plain :loading="syncing" @click="syncFromRemote">线上同步到库</el-button>
						<span v-if="menuView === 'local'" class="menu-tip">一级菜单最多 3 个，每个一级菜单最多 5 个二级菜单</span>
					</div>
					<el-row :gutter="24">
						<el-col :xs="24" :md="10">
							<div class="wx-phone">
								<div class="wx-statusbar">
									<span>9:41</span>
									<span class="wx-status-icons">●●●</span>
								</div>
								<div class="wx-navbar">
									<span class="wx-nav-back">‹</span>
									<span class="wx-nav-title">{{ currentAccount ? currentAccount.accountName : '公众号' }}</span>
									<span class="wx-nav-more">···</span>
								</div>
								<div class="wx-chat">
									<div class="wx-date">{{ menuView === 'local' ? '今天' : '线上菜单' }}</div>
									<div class="wx-message">
										<div class="wx-bubble">{{ menuView === 'local' ? '欢迎关注，点击下方菜单查看更多' : '当前为公众号线上菜单，仅供查看' }}</div>
									</div>
									<transition name="el-fade-in">
										<div v-if="menuView === 'local' && activeMenu" :key="'submenu-' + activeMenu.id" class="wx-submenu">
											<div
												v-for="child in activeMenu.children"
												:key="child.id"
												class="wx-submenu-item"
												:class="{ active: selectedMenuId === child.id }"
												@click="selectMenu(child)">
												{{ child.name }}
												<span v-if="canPublishMenu()" class="wx-delete" @click.stop="deleteMenu(child)">×</span>
											</div>
											<div v-if="activeMenu.children.length < 5 && canPublishMenu()" class="wx-submenu-item add" @click="addMenu(activeMenu.id)">
												+ 添加子菜单
											</div>
										</div>
										<div v-else-if="menuView === 'online' && remoteActiveMenu && remoteActiveMenu.subButtons.length" class="wx-submenu">
											<div v-for="(sub, index) in remoteActiveMenu.subButtons" :key="'remote-sub-' + index" class="wx-submenu-item">
												{{ sub.name }}
											</div>
										</div>
									</transition>
								</div>
								<div v-if="menuView === 'local'" class="wx-menubar">
									<div
										v-for="menu in topMenus"
										:key="menu.id"
										class="wx-menubar-item"
										:class="{ active: selectedMenuId === menu.id }"
										@click="selectMenu(menu)">
										<span class="wx-menubar-text">{{ menu.name }}</span>
										<span v-if="canPublishMenu()" class="wx-delete" @click.stop="deleteMenu(menu)">×</span>
									</div>
									<div v-if="topMenus.length < 3 && canPublishMenu()" class="wx-menubar-item add" @click="addMenu(0)">
										+
									</div>
								</div>
								<div v-else class="wx-menubar">
									<div
										v-for="(menu, index) in remoteMenuDialog.menus"
										:key="'remote-' + index"
										class="wx-menubar-item"
										:class="{ active: remoteMenuDialog.activeIndex === index }"
										@click="remoteMenuDialog.activeIndex = index">
										<span class="wx-menubar-text">{{ menu.name }}</span>
									</div>
								</div>
							</div>
							<div class="wx-phone-hint">{{ menuView === 'local' ? '点击菜单可编辑，点击 + 直接新增' : '线上菜单只读预览，点击底部菜单查看二级菜单' }}</div>
						</el-col>
						<el-col :xs="24" :md="14">
							<el-card v-if="menuView === 'online'" shadow="never" class="wx-editor">
								<template #header>
									<div class="wx-editor-header">
										<span>线上菜单</span>
										<el-tag size="small" effect="plain" type="info">只读</el-tag>
									</div>
								</template>
								<p class="wx-online-desc">
									共 {{ remoteMenuDialog.menus.length }} 个一级菜单。左侧为公众号当前线上的菜单，只用于查看，不会修改本地数据。
								</p>
								<el-button :loading="remoteLoading" @click="loadRemoteMenu">刷新</el-button>
								<el-button @click="menuView = 'local'">返回本地编辑</el-button>
								<el-button type="success" plain :loading="syncing" @click="syncFromRemote">同步到库</el-button>
							</el-card>
							<el-card v-else-if="selectedMenu" shadow="never" class="wx-editor">
								<template #header>
									<div class="wx-editor-header">
										<span>编辑菜单</span>
										<el-tag size="small" effect="plain">{{ isRootParent(selectedMenu.parentId) ? '一级菜单' : '二级菜单' }}</el-tag>
									</div>
								</template>
								<el-form :model="selectedMenu" label-width="90px">
									<el-form-item label="菜单名称" required>
										<el-input v-model="selectedMenu.name" maxlength="16" show-word-limit placeholder="请输入菜单名称"></el-input>
									</el-form-item>
									<template v-if="!hasChildren(selectedMenu)">
										<el-form-item label="菜单内容">
											<el-select v-model="selectedMenu.menuType" style="width: 100%;">
												<el-option label="发送消息" value="click"></el-option>
												<el-option label="跳转网页" value="view"></el-option>
												<el-option label="跳转小程序" value="miniprogram"></el-option>
												<el-option label="素材" value="media_id"></el-option>
												<el-option label="图文" value="article_id"></el-option>
											</el-select>
										</el-form-item>
										<el-form-item v-if="selectedMenu.menuType === 'click'" label="事件Key">
											<el-input v-model="selectedMenu.menuKey" placeholder="自定义标识，如 about_us"></el-input>
											<div class="wx-form-tip">由你自定义，用户点击后微信会把它回传为 EventKey，用于区分不同菜单</div>
										</el-form-item>
										<el-form-item v-if="selectedMenu.menuType === 'view' || selectedMenu.menuType === 'miniprogram'" label="跳转地址">
											<el-input v-model="selectedMenu.url"></el-input>
										</el-form-item>
										<el-form-item v-if="selectedMenu.menuType === 'miniprogram'" label="小程序AppId">
											<el-input v-model="selectedMenu.appId"></el-input>
										</el-form-item>
										<el-form-item v-if="selectedMenu.menuType === 'miniprogram'" label="页面路径">
											<el-input v-model="selectedMenu.pagePath"></el-input>
										</el-form-item>
										<el-form-item v-if="selectedMenu.menuType === 'media_id'" label="素材">
											<el-input v-model="selectedMenu.mediaId" readonly placeholder="请选择素材">
												<template #append>
													<el-button @click="openMaterialPicker('mediaId')">选择素材</el-button>
												</template>
											</el-input>
										</el-form-item>
										<el-form-item v-if="selectedMenu.menuType === 'article_id'" label="已发布图文">
											<el-input v-model="selectedMenu.articleId" readonly placeholder="请选择已发布图文">
												<template #append>
													<el-button @click="openPublishedPicker">选择图文</el-button>
												</template>
											</el-input>
											<div class="wx-form-tip">article_id 来自公众号发布能力，选择后点击菜单可直接下发图文</div>
										</el-form-item>
									</template>
									<el-alert
										v-else
										title="该菜单包含子菜单，只需设置菜单名称"
										type="info"
										:closable="false"
										show-icon
										style="margin-bottom: 16px;"
									></el-alert>
									<el-form-item>
										<el-button type="primary" @click="saveMenuForm">保存</el-button>
									</el-form-item>
								</el-form>
							</el-card>
							<el-empty v-else description="点击左侧菜单进行编辑，点击 + 新增菜单"></el-empty>
						</el-col>
					</el-row>
				</el-tab-pane>

				<!-- 粉丝管理 -->
				<el-tab-pane v-if="isMpAccount" label="粉丝管理" name="fan">
					<div class="toolbar">
						<el-input v-model="fanQuery.nickname" placeholder="昵称" clearable style="width: 160px; margin-right: 10px;"></el-input>
						<el-input v-model="fanQuery.openId" placeholder="openId" clearable style="width: 200px; margin-right: 10px;"></el-input>
						<el-select v-model="fanQuery.subscribeStatus" placeholder="关注状态" clearable style="width: 120px; margin-right: 10px;">
							<el-option label="已关注" :value="1"></el-option>
							<el-option label="已取关" :value="0"></el-option>
						</el-select>
						<el-button type="primary" @click="loadFans">查询</el-button>
						<el-button v-auth="'system:wechat:fan:sync'" type="warning" @click="syncFans">同步粉丝</el-button>
					</div>
					<el-alert
						title="微信已不再通过用户信息接口返回昵称和头像；昵称为空时需粉丝通过网页授权后才能获取"
						type="info"
						:closable="false"
						show-icon
						style="margin-bottom: 12px;"
					></el-alert>
					<el-table :data="fanPage.records" border v-loading="fanPage.loading">
						<el-table-column prop="openId" label="openId" min-width="220"></el-table-column>
						<el-table-column label="昵称" min-width="150">
							<template #default="scope">{{ fanDisplayName(scope.row) }}</template>
						</el-table-column>
						<el-table-column prop="gender" label="性别" width="70">
							<template #default="scope">{{ ['未知', '男', '女'][scope.row.gender] || '未知' }}</template>
						</el-table-column>
						<el-table-column label="关注状态" width="90">
							<template #default="scope">
								<el-tag :type="scope.row.subscribeStatus === 1 ? 'success' : 'info'" size="small">{{ scope.row.subscribeStatus === 1 ? '已关注' : '已取关' }}</el-tag>
							</template>
						</el-table-column>
						<el-table-column prop="subscribeTime" label="关注时间" width="170"></el-table-column>
						<el-table-column label="标签" min-width="160">
							<template #default="scope">
								<template v-if="fanTagNames(scope.row).length">
									<el-tag v-for="(name, index) in fanTagNames(scope.row)" :key="index" size="small" effect="plain" style="margin-right: 6px;">
										{{ name }}
									</el-tag>
								</template>
								<span v-else>-</span>
							</template>
						</el-table-column>
						<el-table-column prop="remark" label="备注" min-width="140"></el-table-column>
						<el-table-column label="操作" width="170" fixed="right">
							<template #default="scope">
								<el-button text type="primary" @click="openFanRemark(scope.row)">备注</el-button>
								<el-button v-auth="'system:wechat:tag:manage'" text type="primary" @click="openFanTag(scope.row)">打标签</el-button>
							</template>
						</el-table-column>
					</el-table>
					<el-pagination
						style="margin-top: 15px; justify-content: flex-end;"
						layout="total, prev, pager, next"
						:total="fanPage.total"
						:page-size="fanQuery.pageSize"
						:current-page="fanQuery.pageNumber"
						@current-change="handleFanPageChange"
					></el-pagination>
				</el-tab-pane>

				<!-- 标签管理 -->
				<el-tab-pane v-if="isMpAccount" label="标签管理" name="tag">
					<div class="toolbar">
						<el-button v-auth="'system:wechat:tag:manage'" type="primary" icon="el-icon-plus" @click="openTagDialog()">新增标签</el-button>
						<el-button v-auth="'system:wechat:tag:manage'" type="warning" @click="syncTags">同步微信标签</el-button>
					</div>
					<el-table :data="tags" border v-loading="tagLoading">
						<el-table-column prop="tagId" label="微信标签ID" width="140"></el-table-column>
						<el-table-column prop="name" label="标签名称" min-width="180"></el-table-column>
						<el-table-column prop="fanCount" label="粉丝数" width="100"></el-table-column>
						<el-table-column label="操作" width="160" fixed="right">
							<template #default="scope">
								<el-button text type="primary" @click="openTagDialog(scope.row)">编辑</el-button>
								<el-button text type="danger" @click="deleteTag(scope.row)">删除</el-button>
							</template>
						</el-table-column>
					</el-table>
				</el-tab-pane>

				<!-- 素材管理 -->
				<el-tab-pane v-if="isMpAccount" label="素材管理" name="material">
					<el-alert
						title="新版图文请在“图文发布”中管理；素材管理只同步图片、语音、视频"
						type="info"
						:closable="false"
						show-icon
						style="margin-bottom: 10px;">
					</el-alert>
					<div class="toolbar">
						<el-select v-model="materialQuery.materialType" placeholder="全部类型" clearable style="width: 130px;" @change="loadMaterials">
							<el-option label="图片" value="image"></el-option>
							<el-option label="语音" value="voice"></el-option>
							<el-option label="视频" value="video"></el-option>
						</el-select>
						<el-button v-auth="'system:wechat:material:manage'" type="warning" :loading="materialSyncing" @click="syncMaterials">同步素材</el-button>
						<el-divider direction="vertical" />
						<span class="material-upload-label">上传素材</span>
						<el-select v-model="materialUploadType" style="width: 110px;" @change="onMaterialUploadTypeChange">
							<el-option label="图片" value="image"></el-option>
							<el-option label="语音" value="voice"></el-option>
							<el-option label="视频" value="video"></el-option>
						</el-select>
						<el-upload
							ref="materialUpload"
							class="material-upload"
							action="#"
							:auto-upload="false"
							:show-file-list="false"
							:accept="materialAccept"
							:on-change="onMaterialFileChange"
							:on-remove="onMaterialFileRemove"
						>
							<el-button type="primary">选择文件</el-button>
						</el-upload>
						<span class="material-file-name">{{ materialFile ? materialFile.name : '未选择文件' }}</span>
						<el-button v-if="materialFile" text type="danger" @click="clearMaterialFile">清除</el-button>
						<el-button v-auth="'system:wechat:material:manage'" type="success" :disabled="!materialFile" :loading="materialUploading" @click="uploadMaterial">上传素材</el-button>
					</div>
					<el-table :data="materialPage.records" border v-loading="materialPage.loading">
						<el-table-column prop="name" label="素材名称" min-width="180"></el-table-column>
						<el-table-column prop="materialType" label="类型" width="90"></el-table-column>
						<el-table-column prop="mediaId" label="media_id" min-width="220"></el-table-column>
						<el-table-column prop="url" label="地址" min-width="220"></el-table-column>
						<el-table-column prop="wxUpdateTime" label="微信更新时间" width="180"></el-table-column>
						<el-table-column label="操作" width="100" fixed="right">
							<template #default="scope">
								<el-button v-auth="'system:wechat:material:manage'" text type="danger" @click="deleteMaterial(scope.row)">删除</el-button>
							</template>
						</el-table-column>
					</el-table>
					<el-pagination
						style="margin-top: 15px; justify-content: flex-end;"
						layout="total, prev, pager, next"
						:total="materialPage.total"
						:page-size="materialQuery.pageSize"
						:current-page="materialQuery.pageNumber"
						@current-change="handleMaterialPageChange"
					></el-pagination>
				</el-tab-pane>

				<!-- 图文发布 -->
				<el-tab-pane v-if="isMpAccount" label="图文发布" name="article">
					<div class="toolbar">
						<el-button v-auth="'system:wechat:article:manage'" type="primary" icon="el-icon-plus" @click="openArticleEditor()">新建图文</el-button>
						<el-button :loading="articleDraftPage.loading" @click="loadArticleDrafts(true)">刷新草稿</el-button>
						<el-button :loading="articlePublishedPage.loading" @click="loadPublishedArticles(true)">刷新已发布</el-button>
					</div>
					<el-divider content-position="left">草稿箱</el-divider>
					<el-table :data="articleDraftPage.records" border v-loading="articleDraftPage.loading">
						<el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip></el-table-column>
						<el-table-column prop="author" label="作者" width="120"></el-table-column>
						<el-table-column label="封面" width="90">
							<template #default="scope">
								<img v-if="scope.row.thumbUrl" :src="scope.row.thumbUrl" referrerpolicy="no-referrer" class="article-thumb" />
								<span v-else>-</span>
							</template>
						</el-table-column>
						<el-table-column prop="updateTime" label="更新时间" width="170"></el-table-column>
						<el-table-column label="操作" width="220" fixed="right">
							<template #default="scope">
								<el-button v-auth="'system:wechat:article:manage'" text type="primary" @click="openArticleEditor(scope.row.mediaId)">编辑</el-button>
								<el-button
									v-auth="'system:wechat:article:publish'"
									text
									type="success"
									:loading="publishingArticleId === scope.row.mediaId"
									@click="publishArticle(scope.row)">
									发布
								</el-button>
								<el-button v-auth="'system:wechat:article:manage'" text type="danger" @click="deleteArticleDraft(scope.row)">删除</el-button>
							</template>
						</el-table-column>
					</el-table>
					<el-pagination
						style="margin-top: 15px; justify-content: flex-end;"
						layout="total, prev, pager, next"
						:total="articleDraftPage.total"
						:page-size="articleDraftQuery.pageSize"
						:current-page="articleDraftQuery.pageNumber"
						@current-change="handleDraftPageChange"
					></el-pagination>

					<el-divider content-position="left">已发布</el-divider>
					<el-table :data="articlePublishedPage.records" border v-loading="articlePublishedPage.loading">
						<el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip></el-table-column>
						<el-table-column label="article_id" min-width="260">
							<template #default="scope">
								<span class="article-id">{{ scope.row.articleId }}</span>
								<el-button text type="primary" @click="copyArticleId(scope.row.articleId)">复制</el-button>
							</template>
						</el-table-column>
						<el-table-column label="链接" min-width="140">
							<template #default="scope">
								<el-link v-if="scope.row.url" :href="scope.row.url" target="_blank" type="primary">查看</el-link>
								<span v-else>-</span>
							</template>
						</el-table-column>
						<el-table-column prop="updateTime" label="更新时间" width="170"></el-table-column>
						<el-table-column label="操作" width="180" fixed="right">
							<template #default="scope">
								<el-button v-auth="'system:wechat:comment:list'" text type="primary" @click="openCommentDialog(scope.row)">评论</el-button>
								<el-button v-auth="'system:wechat:article:publish'" text type="danger" @click="deletePublishedArticle(scope.row)">删除</el-button>
							</template>
						</el-table-column>
					</el-table>
					<el-pagination
						style="margin-top: 15px; justify-content: flex-end;"
						layout="total, prev, pager, next"
						:total="articlePublishedPage.total"
						:page-size="articlePublishedQuery.pageSize"
						:current-page="articlePublishedQuery.pageNumber"
						@current-change="handlePublishedPageChange"
					></el-pagination>
				</el-tab-pane>

				<!-- 消息发送 -->
				<el-tab-pane v-if="isMpAccount" label="消息发送" name="message">
					<el-alert
						title="接收人从已关注粉丝中选择；粉丝绑定过系统账号时会显示对应的系统用户，支持一次选择多人"
						type="info"
						:closable="false"
						show-icon
						style="margin-bottom: 15px;"
					/>
					<el-row :gutter="20">
						<el-col :span="12">
							<el-card header="模板消息">
								<el-form label-width="90px">
									<el-form-item label="接收人" required>
										<div class="recipient-field">
											<el-tag
												v-for="openId in templateForm.openIds"
												:key="openId"
												closable
												@close="removeRecipient('template', openId)"
											>{{ recipientLabel(openId) }}</el-tag>
											<el-button size="small" icon="el-icon-plus" @click="openRecipientPicker('template')">选择粉丝/用户</el-button>
										</div>
									</el-form-item>
									<el-form-item label="模板" required>
										<el-select
											v-model="templateForm.templateId"
											filterable
											style="width: 100%;"
											placeholder="请选择公众号模板"
											:loading="templateLoading"
											@change="onTemplateChange"
										>
											<el-option v-for="item in templates" :key="item.templateId" :label="item.title" :value="item.templateId">
												<span>{{ item.title }}</span>
												<span class="template-option-id">{{ item.templateId }}</span>
											</el-option>
										</el-select>
										<div class="template-load-row">
											<div class="wx-form-tip" style="margin-top: 0;">
												<span v-if="!templateLoading && !templates.length">未获取到模板，请先在公众号后台“模板消息”中添加模板</span>
											</div>
											<el-button text type="primary" size="small" :loading="templateLoading" @click="loadTemplates(true)">刷新模板</el-button>
											<el-button text type="primary" size="small" @click="openTemplateManager">模板管理</el-button>
										</div>
									</el-form-item>
									<el-form-item v-if="activeTemplate" label="模板内容">
										<div class="template-content">{{ activeTemplate.content }}</div>
									</el-form-item>
									<el-form-item v-for="field in templateFields" :key="field.key" :label="field.key">
										<el-input
											v-model="templateForm.data[field.key]"
											:placeholder="field.example || ('请输入 ' + field.key)"
										></el-input>
									</el-form-item>
									<el-form-item label="跳转地址">
										<el-input v-model="templateForm.url" placeholder="选填，点击消息后跳转的链接"></el-input>
									</el-form-item>
									<el-form-item>
										<el-button v-auth="'system:wechat:message:send'" type="primary" :loading="templateSending" @click="sendTemplate">发送模板消息</el-button>
									</el-form-item>
								</el-form>
							</el-card>
						</el-col>
						<el-col :span="12">
							<el-card header="客服消息">
								<el-form label-width="90px">
									<el-form-item label="接收人" required>
										<div class="recipient-field">
											<el-tag
												v-for="openId in customerForm.openIds"
												:key="openId"
												closable
												@close="removeRecipient('customer', openId)"
											>{{ recipientLabel(openId) }}</el-tag>
											<el-button size="small" icon="el-icon-plus" @click="openRecipientPicker('customer')">选择粉丝/用户</el-button>
										</div>
									</el-form-item>
									<el-form-item label="消息类型">
										<el-select v-model="customerForm.msgType" style="width: 100%;">
											<el-option label="文本" value="text"></el-option>
											<el-option label="图片" value="image"></el-option>
										</el-select>
									</el-form-item>
									<el-form-item v-if="customerForm.msgType === 'text'" label="文本内容">
										<el-input v-model="customerForm.content" type="textarea" :rows="3"></el-input>
									</el-form-item>
									<el-form-item v-else label="图片素材">
										<div class="article-cover-row">
											<el-input v-model="customerForm.mediaId" readonly placeholder="请从素材库选择图片"></el-input>
											<el-button @click="openMaterialPicker('customerMediaId')">选择素材</el-button>
										</div>
										<div class="wx-form-tip">客服消息图片需使用公众号永久图片素材</div>
									</el-form-item>
									<el-form-item>
										<el-button v-auth="'system:wechat:message:send'" type="primary" @click="sendCustomer">发送客服消息</el-button>
									</el-form-item>
								</el-form>
							</el-card>
						</el-col>
					</el-row>
					<el-divider>发送记录</el-divider>
					<el-table :data="logPage.records" border v-loading="logPage.loading">
						<el-table-column prop="msgType" label="类型" width="100"></el-table-column>
						<el-table-column prop="openId" label="openId" min-width="200"></el-table-column>
						<el-table-column prop="templateId" label="模板ID" min-width="160"></el-table-column>
						<el-table-column label="状态" width="80">
							<template #default="scope">
								<el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">{{ scope.row.status === 1 ? '成功' : '失败' }}</el-tag>
							</template>
						</el-table-column>
						<el-table-column prop="errorMsg" label="错误信息" min-width="180"></el-table-column>
						<el-table-column prop="sendTime" label="发送时间" width="170"></el-table-column>
					</el-table>
					<el-pagination
						style="margin-top: 15px; justify-content: flex-end;"
						layout="total, prev, pager, next"
						:total="logPage.total"
						:page-size="logQuery.pageSize"
						:current-page="logQuery.pageNumber"
						@current-change="handleLogPageChange"
					></el-pagination>
				</el-tab-pane>

				<!-- 自动回复 -->
				<el-tab-pane v-if="isMpAccount" label="自动回复" name="autoReply">
					<div class="toolbar">
						<el-button v-auth="'system:wechat:autoReply:manage'" type="primary" icon="el-icon-plus" @click="openAutoReplyDialog()">新增规则</el-button>
					</div>
					<el-table :data="autoReplyPage.records" border v-loading="autoReplyPage.loading">
						<el-table-column prop="keyword" label="关键词" min-width="140"></el-table-column>
						<el-table-column label="匹配方式" width="100">
							<template #default="scope">{{ matchTypeLabel(scope.row.matchType) }}</template>
						</el-table-column>
						<el-table-column label="回复类型" width="100">
							<template #default="scope">{{ replyTypeLabel(scope.row.replyType) }}</template>
						</el-table-column>
						<el-table-column label="回复内容" min-width="260">
							<template #default="scope">
								<span v-if="scope.row.replyType === 'text'">{{ scope.row.content }}</span>
								<div v-else-if="scope.row.replyType === 'image'" class="reply-cell">
									<el-image
										v-if="autoReplyImage(scope.row.mediaId).url"
										:src="autoReplyImage(scope.row.mediaId).url"
										:preview-src-list="[autoReplyImage(scope.row.mediaId).url]"
										fit="cover"
										class="reply-thumb"
										referrerpolicy="no-referrer"
									/>
									<span>{{ autoReplyImage(scope.row.mediaId).name }}</span>
								</div>
								<div v-else class="reply-news-list">
									<component
										:is="item.url ? 'a' : 'div'"
										v-for="(item, index) in autoReplyNewsItems(scope.row.content)"
										:key="index"
										class="reply-news-item"
										:href="item.url || undefined"
										:target="item.url ? '_blank' : undefined"
										:rel="item.url ? 'noopener noreferrer' : undefined"
										:title="item.url ? '打开图文' : undefined"
									>
										<el-image v-if="item.picUrl" :src="item.picUrl" fit="cover" class="reply-thumb" referrerpolicy="no-referrer" />
										<div class="reply-news-body">
											<div class="reply-news-title">{{ item.title }}</div>
											<div class="reply-news-desc">{{ item.description }}</div>
										</div>
									</component>
									<span v-if="!autoReplyNewsItems(scope.row.content).length">图文内容异常</span>
								</div>
							</template>
						</el-table-column>
						<el-table-column label="状态" width="80">
							<template #default="scope">
								<el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">{{ scope.row.status === 1 ? '启用' : '禁用' }}</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="操作" width="160" fixed="right">
							<template #default="scope">
								<el-button text type="primary" @click="openAutoReplyDialog(scope.row)">编辑</el-button>
								<el-button text type="danger" @click="deleteAutoReply(scope.row)">删除</el-button>
							</template>
						</el-table-column>
					</el-table>
					<el-pagination
						style="margin-top: 15px; justify-content: flex-end;"
						layout="total, prev, pager, next"
						:total="autoReplyPage.total"
						:page-size="autoReplyQuery.pageSize"
						:current-page="autoReplyQuery.pageNumber"
						@current-change="handleAutoReplyPageChange"
					></el-pagination>
				</el-tab-pane>
			</el-tabs>
		</el-main>
	</el-container>

	<!-- 微信应用弹窗 -->
	<el-dialog v-model="accountDialog.visible" :title="accountDialog.form.id ? '编辑微信应用' : '新增微信应用'" width="600px">
		<el-form :model="accountDialog.form" label-width="120px">
			<el-form-item label="应用名称" required>
				<el-input v-model="accountDialog.form.accountName"></el-input>
			</el-form-item>
			<el-form-item label="应用类型" required>
				<el-select v-model="accountDialog.form.appType" style="width: 100%;" @change="onAppTypeChange">
					<el-option label="公众号" value="MP"></el-option>
					<el-option label="小程序" value="MINI_PROGRAM"></el-option>
					<el-option label="APP" value="APP"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="AppId" required>
				<el-input v-model="accountDialog.form.appId"></el-input>
			</el-form-item>
			<el-form-item label="AppSecret" required>
				<el-input v-model="accountDialog.form.appSecret" placeholder="编辑时留空表示不修改"></el-input>
			</el-form-item>
			<el-alert
				v-if="accountDialog.form.appType !== 'MP'"
				title="小程序 / APP 仅用于微信登录，无需配置服务器回调"
				type="info"
				:closable="false"
				show-icon
				style="margin-bottom: 18px;"
			></el-alert>
			<template v-if="accountDialog.form.appType === 'MP'">
				<el-form-item label="账号类型">
					<el-select v-model="accountDialog.form.accountType" style="width: 100%;">
						<el-option label="服务号" value="SERVICE"></el-option>
						<el-option label="订阅号" value="SUBSCRIPTION"></el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="服务器Token">
					<el-input v-model="accountDialog.form.token"></el-input>
				</el-form-item>
				<el-form-item label="EncodingAESKey">
					<el-input v-model="accountDialog.form.encodingAesKey"></el-input>
				</el-form-item>
				<el-form-item label="认证状态">
					<el-radio-group v-model="accountDialog.form.verified">
						<el-radio :label="1">已认证</el-radio>
						<el-radio :label="0">未认证</el-radio>
					</el-radio-group>
				</el-form-item>
			</template>
			<el-form-item label="启用状态">
				<el-radio-group v-model="accountDialog.form.status">
					<el-radio :label="1">启用</el-radio>
					<el-radio :label="0">禁用</el-radio>
				</el-radio-group>
			</el-form-item>
			<el-form-item label="备注">
				<el-input v-model="accountDialog.form.remark" type="textarea" :rows="2"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="accountDialog.visible = false">取消</el-button>
			<el-button type="primary" @click="saveAccount">保存</el-button>
		</template>
	</el-dialog>

	<!-- 菜单素材选择 -->
	<el-dialog v-model="materialPicker.visible" :title="materialPicker.target === 'thumbMediaId' ? '选择封面图片' : '选择素材'" width="760px">
		<div class="toolbar">
			<el-select
				v-if="materialPicker.target === 'mediaId'"
				v-model="materialPicker.query.materialType"
				clearable
				placeholder="全部类型"
				style="width: 140px;"
				@change="handlePickerTypeChange">
				<el-option label="图片" value="image"></el-option>
				<el-option label="语音" value="voice"></el-option>
				<el-option label="视频" value="video"></el-option>
			</el-select>
			<el-tag v-else type="info">仅显示图片素材</el-tag>
			<span class="menu-tip">素材来自“素材管理”中已同步的数据</span>
		</div>
		<el-table :data="materialPicker.records" border v-loading="materialPicker.loading" height="360">
			<el-table-column prop="name" label="名称" min-width="180" show-overflow-tooltip></el-table-column>
			<el-table-column label="类型" width="90">
				<template #default="scope">{{ materialTypeLabel(scope.row.materialType) }}</template>
			</el-table-column>
			<el-table-column prop="mediaId" label="Media ID" min-width="240" show-overflow-tooltip></el-table-column>
			<el-table-column prop="wxUpdateTime" label="更新时间" width="170"></el-table-column>
			<el-table-column label="操作" width="90" fixed="right">
				<template #default="scope">
					<el-button text type="primary" @click="chooseMaterial(scope.row)">选择</el-button>
				</template>
			</el-table-column>
		</el-table>
		<el-pagination
			style="margin-top: 15px; justify-content: flex-end;"
			layout="total, prev, pager, next"
			:total="materialPicker.total"
			:page-size="materialPicker.query.pageSize"
			:current-page="materialPicker.query.pageNumber"
			@current-change="handlePickerPageChange"
		></el-pagination>
	</el-dialog>

	<!-- 图文草稿编辑 -->
	<el-dialog
		v-model="articleDialog.visible"
		:title="articleDialog.form.mediaId ? '编辑图文草稿' : '新建图文草稿'"
		width="920px"
		:close-on-click-modal="false"
		v-loading="articleDialog.loading">
		<div class="article-dialog-body">
		<el-form :model="articleDialog.form" label-width="90px">
			<el-form-item label="标题" required>
				<el-input v-model="articleDialog.form.title" maxlength="64" show-word-limit placeholder="请输入图文标题"></el-input>
			</el-form-item>
			<el-form-item label="作者">
				<el-input v-model="articleDialog.form.author" maxlength="16" placeholder="选填"></el-input>
			</el-form-item>
			<el-form-item label="摘要">
				<el-input v-model="articleDialog.form.digest" type="textarea" :rows="2" maxlength="120" show-word-limit placeholder="不填则自动截取正文前54字"></el-input>
			</el-form-item>
			<el-form-item label="封面" required>
				<div class="article-cover-row">
					<img v-if="articleDialog.form.thumbUrl" :src="articleDialog.form.thumbUrl" referrerpolicy="no-referrer" class="article-cover-preview" />
					<el-input v-model="articleDialog.form.thumbMediaId" readonly placeholder="请选择或上传封面图片" style="flex: 1;"></el-input>
					<el-button @click="openMaterialPicker('thumbMediaId')">选择素材</el-button>
					<el-upload
						class="cover-upload"
						action="#"
						:auto-upload="false"
						:show-file-list="false"
						accept=".jpg,.jpeg,.png,.gif,.bmp"
						:on-change="uploadCoverFile">
						<el-button type="primary" :loading="coverUploading">上传封面</el-button>
					</el-upload>
				</div>
				<div class="wx-form-tip">可从素材库选择，也可直接上传；上传后会自动加入图片素材库</div>
			</el-form-item>
			<el-form-item label="阅读原文">
				<el-input v-model="articleDialog.form.contentSourceUrl" placeholder="选填，读者点击文章底部“阅读原文”时跳转的地址"></el-input>
				<div class="wx-form-tip">不是文章本身，只是文末“阅读原文”的链接，可不填</div>
			</el-form-item>
			<el-form-item label="正文" required>
				<sc-editor v-model="articleDialog.form.content" :height="360" :upload-handler="uploadArticleImage" style="width: 100%;"></sc-editor>
			</el-form-item>
			<el-form-item label="显示封面">
				<el-switch v-model="articleDialog.form.showCoverPic" :active-value="1" :inactive-value="0"></el-switch>
			</el-form-item>
		</el-form>
		</div>
		<template #footer>
			<el-button @click="articleDialog.visible = false">取消</el-button>
			<el-button type="primary" :loading="articleSaving" @click="saveArticleDraft">保存草稿</el-button>
		</template>
	</el-dialog>

	<!-- 已发布图文选择 -->
	<el-dialog v-model="publishedPicker.visible" title="选择已发布图文" width="820px">
		<el-table :data="publishedPicker.records" border v-loading="publishedPicker.loading" height="380">
			<el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip></el-table-column>
			<el-table-column prop="articleId" label="article_id" min-width="240" show-overflow-tooltip></el-table-column>
			<el-table-column prop="updateTime" label="发布时间" width="170"></el-table-column>
			<el-table-column label="操作" width="90" fixed="right">
				<template #default="scope">
					<el-button text type="primary" @click="choosePublished(scope.row)">选择</el-button>
				</template>
			</el-table-column>
		</el-table>
		<el-pagination
			style="margin-top: 15px; justify-content: flex-end;"
			layout="total, prev, pager, next"
			:total="publishedPicker.total"
			:page-size="publishedPicker.query.pageSize"
			:current-page="publishedPicker.query.pageNumber"
			@current-change="handlePublishedPickerPageChange"
		></el-pagination>
	</el-dialog>

	<!-- 评论管理 -->
	<el-dialog
		v-model="commentDialog.visible"
		:title="'评论管理 - ' + (commentDialog.title || commentDialog.articleId)"
		width="820px">
		<div class="toolbar">
			<el-button :loading="commentDialog.loading" @click="loadComments">刷新</el-button>
			<el-button v-auth="'system:wechat:comment:manage'" @click="setCommentsOpen(true)">打开评论</el-button>
			<el-button v-auth="'system:wechat:comment:manage'" @click="setCommentsOpen(false)">关闭评论</el-button>
			<span class="menu-tip">共 {{ commentDialog.total }} 条评论</span>
		</div>
		<div v-loading="commentDialog.loading" class="comment-list">
			<el-empty v-if="!commentDialog.comments.length" description="暂无评论"></el-empty>
			<div v-for="item in commentDialog.comments" :key="item.userCommentId" class="comment-item">
				<div class="comment-head">
					<span class="comment-user">{{ maskOpenId(item.openid) }}</span>
					<el-tag v-if="item.commentType === 1" size="small" type="success">精选</el-tag>
					<span class="comment-time">{{ item.createTime }}</span>
				</div>
				<div class="comment-content">{{ item.content }}</div>
				<div v-if="item.reply" class="comment-reply">
					<span>回复：{{ item.reply.content }}</span>
					<el-button v-auth="'system:wechat:comment:manage'" text type="danger" @click="deleteCommentReply(item)">删除回复</el-button>
				</div>
				<div v-if="$AUTH('system:wechat:comment:manage')" class="comment-actions">
					<el-button text type="primary" @click="replyComment(item)">回复</el-button>
					<el-button text type="success" @click="toggleCommentElect(item)">{{ item.commentType === 1 ? '取消精选' : '精选' }}</el-button>
					<el-button text type="danger" @click="deleteComment(item)">删除</el-button>
				</div>
			</div>
		</div>
		<el-pagination
			style="margin-top: 15px; justify-content: flex-end;"
			layout="total, prev, pager, next"
			:total="commentDialog.total"
			:page-size="commentDialog.count"
			:current-page="commentDialog.begin / commentDialog.count + 1"
			@current-change="handleCommentPageChange"
		></el-pagination>
	</el-dialog>

	<!-- 粉丝备注 -->
	<el-dialog v-model="fanRemarkDialog.visible" title="粉丝备注" width="420px">
		<el-form label-width="80px">
			<el-form-item label="备注">
				<el-input v-model="fanRemarkDialog.form.remark" type="textarea" :rows="3"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="fanRemarkDialog.visible = false">取消</el-button>
			<el-button type="primary" @click="saveFanRemark">保存</el-button>
		</template>
	</el-dialog>

	<!-- 粉丝打标签 -->
	<el-dialog v-model="fanTagDialog.visible" title="粉丝标签" width="460px">
		<el-form label-width="70px">
			<el-form-item label="标签">
				<el-select v-model="fanTagDialog.form.tagIds" multiple clearable collapse-tags placeholder="请选择标签" style="width: 100%;">
					<el-option v-for="tag in tags" :key="tag.tagId" :label="tag.name" :value="String(tag.tagId)"></el-option>
				</el-select>
				<div class="wx-form-tip">粉丝可以同时拥有多个标签；取消勾选后点击确定即可移除</div>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="fanTagDialog.visible = false">取消</el-button>
			<el-button type="primary" @click="saveFanTag">确定</el-button>
		</template>
	</el-dialog>

	<!-- 消息接收人选择 -->
	<el-dialog v-model="recipientPicker.visible" title="选择接收人" width="820px">
		<div class="toolbar">
			<el-input
				v-model="recipientPicker.keyword"
				placeholder="昵称 / openId / 系统用户名 / 手机号"
				clearable
				style="width: 280px;"
				@keyup.enter="searchRecipients"
				@clear="searchRecipients"
			></el-input>
			<el-button type="primary" @click="searchRecipients">搜索</el-button>
			<span class="menu-tip">仅显示已关注粉丝</span>
		</div>
		<el-table :data="recipientPicker.records" border v-loading="recipientPicker.loading" height="360">
			<el-table-column label="微信昵称" min-width="140" show-overflow-tooltip>
				<template #default="scope">{{ scope.row.nickname || '微信用户' }}</template>
			</el-table-column>
			<el-table-column label="系统用户" min-width="150">
				<template #default="scope">
					<span v-if="scope.row.bound">{{ scope.row.realName || scope.row.username }}</span>
					<span v-else class="recipient-unbound">未绑定</span>
				</template>
			</el-table-column>
			<el-table-column prop="phone" label="手机号" width="130"></el-table-column>
			<el-table-column prop="remark" label="备注" min-width="100" show-overflow-tooltip></el-table-column>
			<el-table-column prop="openId" label="openId" min-width="180" show-overflow-tooltip></el-table-column>
			<el-table-column label="操作" width="90" fixed="right">
				<template #default="scope">
					<el-button v-if="isRecipientSelected(scope.row.openId)" text disabled>已添加</el-button>
					<el-button v-else text type="primary" @click="addRecipient(scope.row)">添加</el-button>
				</template>
			</el-table-column>
		</el-table>
		<el-pagination
			style="margin-top: 15px; justify-content: flex-end;"
			layout="total, prev, pager, next"
			:total="recipientPicker.total"
			:page-size="recipientPicker.query.pageSize"
			:current-page="recipientPicker.query.pageNumber"
			@current-change="handleRecipientPageChange"
		></el-pagination>
		<div class="recipient-selected">
			<span class="recipient-selected-label">已选 {{ recipientPicker.selected.length }} 人：</span>
			<el-tag
				v-for="item in recipientPicker.selected"
				:key="item.openId"
				closable
				@close="removeSelectedRecipient(item.openId)"
			>{{ fanLabel(item) }}</el-tag>
			<span v-if="!recipientPicker.selected.length" class="recipient-unbound">请从上方列表添加</span>
		</div>
		<template #footer>
			<el-button @click="recipientPicker.visible = false">取消</el-button>
			<el-button type="primary" @click="confirmRecipients">确定</el-button>
		</template>
	</el-dialog>

	<!-- 模板管理 -->
	<el-dialog v-model="templateManager.visible" title="模板管理" width="820px">
		<el-alert
			title="模板编号（template_id_short）需在公众号后台“模板库”中查看；同一模板不要重复添加"
			type="info"
			:closable="false"
			show-icon
			style="margin-bottom: 15px;"
		/>
		<div class="toolbar">
			<el-input
				v-model="templateManager.templateIdShort"
				placeholder="请输入模板编号，如 OPENTM207791277"
				style="width: 320px;"
				@keyup.enter="addTemplate"
			></el-input>
			<el-button v-auth="'system:wechat:message:send'" type="primary" :loading="templateManager.adding" @click="addTemplate">添加模板</el-button>
			<el-button :loading="templateManager.loading" @click="loadTemplateManager">刷新</el-button>
		</div>
		<el-table :data="templateManager.records" border v-loading="templateManager.loading" height="360">
			<el-table-column prop="title" label="模板标题" min-width="200" show-overflow-tooltip></el-table-column>
			<el-table-column prop="templateId" label="模板ID" min-width="240" show-overflow-tooltip></el-table-column>
			<el-table-column label="操作" width="90" fixed="right">
				<template #default="scope">
					<el-button v-auth="'system:wechat:message:send'" text type="danger" @click="deleteTemplate(scope.row)">删除</el-button>
				</template>
			</el-table-column>
		</el-table>
	</el-dialog>

	<!-- 标签弹窗 -->
	<el-dialog v-model="tagDialog.visible" :title="tagDialog.form.id ? '编辑标签' : '新增标签'" width="420px">
		<el-form label-width="90px">
			<el-form-item label="标签名称" required>
				<el-input v-model="tagDialog.form.name"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="tagDialog.visible = false">取消</el-button>
			<el-button type="primary" @click="saveTag">保存</el-button>
		</template>
	</el-dialog>

	<!-- 自动回复弹窗 -->
	<el-dialog v-model="autoReplyDialog.visible" :title="autoReplyDialog.form.id ? '编辑自动回复' : '新增自动回复'" width="560px">
		<el-form :model="autoReplyDialog.form" label-width="100px">
			<el-form-item label="关键词" required>
				<el-input v-model="autoReplyDialog.form.keyword" placeholder="关注事件请填写 subscribe"></el-input>
			</el-form-item>
			<el-form-item label="匹配方式">
				<el-select v-model="autoReplyDialog.form.matchType" style="width: 100%;">
					<el-option label="包含" value="contains"></el-option>
					<el-option label="精确" value="exact"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="回复类型">
				<el-select v-model="autoReplyDialog.form.replyType" style="width: 100%;">
					<el-option label="文本" value="text"></el-option>
					<el-option label="图片" value="image"></el-option>
					<el-option label="图文" value="news"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item v-if="autoReplyDialog.form.replyType === 'text'" label="回复内容">
				<el-input v-model="autoReplyDialog.form.content" type="textarea" :rows="3"></el-input>
			</el-form-item>
			<el-form-item v-else-if="autoReplyDialog.form.replyType === 'image'" label="图片素材">
				<div class="article-cover-row">
					<el-input v-model="autoReplyDialog.form.mediaId" readonly placeholder="请从素材库选择图片"></el-input>
					<el-button @click="openMaterialPicker('autoReplyMediaId')">选择素材</el-button>
				</div>
				<div class="wx-form-tip">仅支持公众号永久图片素材</div>
			</el-form-item>
			<el-form-item v-else label="图文内容">
				<div class="article-cover-row">
					<el-input :model-value="autoReplyNewsLabel" readonly placeholder="请选择已发布图文"></el-input>
					<el-button v-if="autoReplyDialog.form.content" @click="autoReplyDialog.form.content = ''">清除</el-button>
				</div>
				<el-button style="margin-top: 8px;" @click="openPublishedPicker('autoReplyNews')">选择已发布图文</el-button>
				<div class="wx-form-tip">选择后自动生成标题、摘要、封面和链接</div>
			</el-form-item>
			<el-form-item label="启用状态">
				<el-radio-group v-model="autoReplyDialog.form.status">
					<el-radio :label="1">启用</el-radio>
					<el-radio :label="0">禁用</el-radio>
				</el-radio-group>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="autoReplyDialog.visible = false">取消</el-button>
			<el-button type="primary" @click="saveAutoReply">保存</el-button>
		</template>
	</el-dialog>

</template>

<script>
import scEditor from '@/components/scEditor'

export default {
	name: 'WeChatOfficialAccount',
	components: {
		scEditor
	},
	data() {
		return {
			activeTab: 'account',
			accounts: [],
			accountId: null,
			accountPage: { records: [], total: 0, loading: false },
			accountQuery: { pageNumber: 1, pageSize: 10 },
			accountDialog: { visible: false, form: this.emptyAccount() },
			menuList: [],
			menuTree: [],
			activeMenuId: null,
			selectedMenuId: null,
			menuView: 'local',
			publishing: false,
			remoteLoading: false,
			syncing: false,
			materialPicker: {
				visible: false,
				target: 'mediaId',
				loading: false,
				records: [],
				total: 0,
				query: { pageNumber: 1, pageSize: 10, materialType: '' }
			},
			remoteMenuDialog: { menus: [], activeIndex: 0 },
			fanPage: { records: [], total: 0, loading: false },
			fanQuery: { pageNumber: 1, pageSize: 10, nickname: '', openId: '', subscribeStatus: null },
			fanRemarkDialog: { visible: false, form: { id: null, remark: '' } },
			fanTagDialog: { visible: false, form: { accountId: null, openIds: [], tagIds: [] } },
			tags: [],
			tagLoading: false,
			imageMaterials: {},
			tagDialog: { visible: false, form: { id: null, accountId: null, tagId: null, name: '' } },
			materialPage: { records: [], total: 0, loading: false },
			materialQuery: { pageNumber: 1, pageSize: 10, materialType: '' },
			materialFile: null,
			materialUploadType: 'image',
			materialUploading: false,
			materialSyncing: false,
			templateForm: { openIds: [], templateId: '', url: '', data: {} },
			templates: [],
			templateLoading: false,
			templateSending: false,
			lastTemplateLoadAt: 0,
			templateManager: { visible: false, loading: false, adding: false, templateIdShort: '', records: [] },
			recipientLabels: {},
			recipientPicker: {
				visible: false,
				target: 'template',
				loading: false,
				keyword: '',
				records: [],
				total: 0,
				query: { pageNumber: 1, pageSize: 10 },
				selected: []
			},
			customerForm: { openIds: [], msgType: 'text', content: '', mediaId: '' },
			logPage: { records: [], total: 0, loading: false },
			logQuery: { pageNumber: 1, pageSize: 10 },
			autoReplyPage: { records: [], total: 0, loading: false },
			autoReplyQuery: { pageNumber: 1, pageSize: 10 },
			autoReplyDialog: { visible: false, form: this.emptyAutoReply() },
			articleDraftPage: { records: [], total: 0, loading: false },
			articleDraftQuery: { pageNumber: 1, pageSize: 10 },
			lastDraftLoadAt: 0,
			articlePublishedPage: { records: [], total: 0, loading: false },
			articlePublishedQuery: { pageNumber: 1, pageSize: 10 },
			lastPublishedLoadAt: 0,
			articleDialog: { visible: false, loading: false, form: this.emptyArticle() },
			articleSaving: false,
			coverUploading: false,
			publishingArticleId: null,
			publishedPicker: {
				visible: false,
				target: 'menuArticleId',
				loading: false,
				records: [],
				total: 0,
				query: { pageNumber: 1, pageSize: 10 }
			},
			commentDialog: {
				visible: false,
				loading: false,
				articleId: '',
				title: '',
				begin: 0,
				count: 20,
				total: 0,
				comments: []
			}
		}
	},
	computed: {
		currentAccount() {
			return this.accounts.find(item => item.id === this.accountId) || null
		},
		isMpAccount() {
			return !!this.currentAccount && this.currentAccount.appType === 'MP'
		},
		activeTemplate() {
			return this.templates.find(item => item.templateId === this.templateForm.templateId) || null
		},
		templateFields() {
			return this.activeTemplate ? (this.activeTemplate.fields || []) : []
		},
		autoReplyNewsLabel() {
			const content = this.autoReplyDialog.form.content
			if (!content) return ''
			try {
				const list = JSON.parse(content)
				return (Array.isArray(list) ? list : []).map(item => item.title).filter(Boolean).join(' / ')
			} catch (e) {
				return content
			}
		},
		topMenus() {
			return this.menuTree
		},
		activeMenu() {
			return this.topMenus.find(item => item.id === this.activeMenuId) || null
		},
		selectedMenu() {
			return this.findMenuById(this.selectedMenuId)
		},
		remoteActiveMenu() {
			return this.remoteMenuDialog.menus[this.remoteMenuDialog.activeIndex] || null
		},
		materialAccept() {
			const map = {
				image: '.jpg,.jpeg,.png,.gif,.bmp',
				voice: '.mp3,.wma,.wav,.amr',
				video: '.mp4'
			}
			return map[this.materialUploadType] || ''
		}
	},
	created() {
		this.loadAccounts()
	},
	methods: {
		emptyAccount() {
			return { id: null, accountName: '', appId: '', appSecret: '', token: '', encodingAesKey: '', appType: 'MP', accountType: 'SERVICE', verified: 1, status: 1, remark: '' }
		},
		emptyMenu() {
			return { id: null, accountId: null, parentId: 0, name: '', menuType: 'click', menuKey: '', url: '', appId: '', pagePath: '', mediaId: '', articleId: '', sort: 0, status: 1 }
		},
		emptyAutoReply() {
			return { id: null, accountId: null, keyword: '', matchType: 'contains', replyType: 'text', content: '', mediaId: '', status: 1 }
		},
		emptyArticle() {
			return {
				accountId: null,
				mediaId: '',
				title: '',
				author: '',
				digest: '',
				content: '',
				contentSourceUrl: '',
				thumbMediaId: '',
				thumbUrl: '',
				showCoverPic: 1,
				needOpenComment: 0,
				onlyFansCanComment: 0
			}
		},
		async loadAccounts() {
			const res = await this.$API.system.wechat.account.list.get()
			this.accounts = res.data || []
			if (!this.accountId && this.accounts.length > 0) {
				this.accountId = this.accounts[0].id
			}
			this.loadAccountPage()
			this.onAccountChange()
		},
		async loadAccountPage() {
			this.accountPage.loading = true
			try {
				const res = await this.$API.system.wechat.account.page.get(this.accountQuery)
				this.accountPage.records = res.data.records || []
				this.accountPage.total = res.data.totalRow || 0
			} finally {
				this.accountPage.loading = false
			}
		},
		handleAccountPageChange(page) {
			this.accountQuery.pageNumber = page
			this.loadAccountPage()
		},
		onAccountChange() {
			this.articleDraftPage.records = []
			this.articleDraftPage.total = 0
			this.lastDraftLoadAt = 0
			this.articlePublishedPage.records = []
			this.articlePublishedPage.total = 0
			this.lastPublishedLoadAt = 0
			this.templates = []
			this.lastTemplateLoadAt = 0
			this.templateForm = { openIds: [], templateId: '', url: '', data: {} }
			this.customerForm = { openIds: [], msgType: 'text', content: '', mediaId: '' }
			this.recipientLabels = {}
			this.imageMaterials = {}
			if (!this.isMpAccount && this.activeTab !== 'account') {
				this.activeTab = 'account'
			}
			this.onTabChange(this.activeTab)
		},
		appTypeLabel(type) {
			return { MP: '公众号', MINI_PROGRAM: '小程序', APP: 'APP' }[type] || type || '-'
		},
		accountTypeLabel(type) {
			return { SERVICE: '服务号', SUBSCRIPTION: '订阅号' }[type] || '-'
		},
		onAppTypeChange(type) {
			const form = this.accountDialog.form
			if (type === 'MP') {
				if (!form.accountType) {
					form.accountType = 'SERVICE'
				}
				if (form.verified == null) {
					form.verified = 1
				}
			} else {
				form.accountType = null
				form.token = ''
				form.encodingAesKey = ''
			}
		},
		async loadArticleDrafts(force) {
			if (!this.requireAccount()) return
			// 微信草稿列表接口每日额度很低，切换 Tab 时避免重复请求
			if (force !== true && this.articleDraftPage.records.length
					&& Date.now() - this.lastDraftLoadAt < 60000) {
				return
			}
			this.articleDraftPage.loading = true
			try {
				const res = await this.$API.system.wechat.article.draftPage.get({
					accountId: this.accountId,
					pageNumber: this.articleDraftQuery.pageNumber,
					pageSize: this.articleDraftQuery.pageSize
				})
				this.articleDraftPage.records = res.data.items || []
				this.articleDraftPage.total = res.data.total || 0
				this.lastDraftLoadAt = Date.now()
			} finally {
				this.articleDraftPage.loading = false
			}
		},
		handleDraftPageChange(page) {
			this.articleDraftQuery.pageNumber = page
			this.loadArticleDrafts(true)
		},
		async loadPublishedArticles(force) {
			if (!this.requireAccount()) return
			if (force !== true && this.articlePublishedPage.records.length
					&& Date.now() - this.lastPublishedLoadAt < 60000) {
				return
			}
			this.articlePublishedPage.loading = true
			try {
				const res = await this.$API.system.wechat.article.publishedPage.get({
					accountId: this.accountId,
					pageNumber: this.articlePublishedQuery.pageNumber,
					pageSize: this.articlePublishedQuery.pageSize
				})
				this.articlePublishedPage.records = res.data.items || []
				this.articlePublishedPage.total = res.data.total || 0
				this.lastPublishedLoadAt = Date.now()
			} finally {
				this.articlePublishedPage.loading = false
			}
		},
		handlePublishedPageChange(page) {
			this.articlePublishedQuery.pageNumber = page
			this.loadPublishedArticles(true)
		},
		async openArticleEditor(mediaId) {
			if (!this.requireAccount()) return
			if (!mediaId) {
				this.articleDialog.form = Object.assign(this.emptyArticle(), { accountId: this.accountId })
				this.articleDialog.visible = true
				return
			}
			this.articleDialog.visible = true
			this.articleDialog.loading = true
			try {
				const res = await this.$API.system.wechat.article.draftDetail.get({
					accountId: this.accountId,
					mediaId
				})
				this.articleDialog.form = Object.assign(this.emptyArticle(), res.data, { accountId: this.accountId })
			} finally {
				this.articleDialog.loading = false
			}
		},
		async saveArticleDraft() {
			const form = this.articleDialog.form
			if (!form.title || !form.title.trim()) {
				this.$message.warning('请输入图文标题')
				return
			}
			if (!form.content || !form.content.trim()) {
				this.$message.warning('请输入图文正文')
				return
			}
			if (!form.thumbMediaId) {
				this.$message.warning('请选择封面图片')
				return
			}
			this.articleSaving = true
			try {
				await this.$API.system.wechat.article.draftSave.post(Object.assign({}, form, { accountId: this.accountId }))
				this.$message.success('草稿保存成功')
				this.articleDialog.visible = false
				await this.loadArticleDrafts(true)
			} finally {
				this.articleSaving = false
			}
		},
		async publishArticle(row) {
			this.publishingArticleId = row.mediaId
			try {
				const res = await this.$API.system.wechat.article.publish.post({
					accountId: this.accountId,
					mediaId: row.mediaId
				})
				const articleId = res.data && res.data.articleId ? res.data.articleId : ''
				this.$message.success(articleId ? `发布成功，article_id：${articleId}` : '发布成功')
				await this.loadArticleDrafts(true)
				await this.loadPublishedArticles(true)
			} finally {
				this.publishingArticleId = null
			}
		},
		async deleteArticleDraft(row) {
			await this.$confirm(`确定删除草稿「${row.title || row.mediaId}」？`, '提示', { type: 'warning' })
			await this.$API.system.wechat.article.draftDelete.delete({
				accountId: this.accountId,
				mediaId: row.mediaId
			})
			this.$message.success('已删除')
			await this.loadArticleDrafts(true)
		},
		async deletePublishedArticle(row) {
			await this.$confirm(`删除后不可恢复，确定删除「${row.title || row.articleId}」？`, '提示', { type: 'warning' })
			await this.$API.system.wechat.article.publishedDelete.delete({
				accountId: this.accountId,
				articleId: row.articleId
			})
			this.$message.success('已删除')
			await this.loadPublishedArticles(true)
		},
		copyArticleId(articleId) {
			navigator.clipboard.writeText(articleId).then(() => {
				this.$message.success('article_id 已复制')
			})
		},
		openPublishedPicker(target = 'menuArticleId') {
			if (!this.requireAccount()) return
			this.publishedPicker.target = target
			this.publishedPicker.query.pageNumber = 1
			this.publishedPicker.visible = true
			this.loadPublishedPicker()
		},
		async loadPublishedPicker() {
			this.publishedPicker.loading = true
			try {
				const res = await this.$API.system.wechat.article.publishedPage.get({
					accountId: this.accountId,
					pageNumber: this.publishedPicker.query.pageNumber,
					pageSize: this.publishedPicker.query.pageSize
				})
				this.publishedPicker.records = res.data.items || []
				this.publishedPicker.total = res.data.total || 0
			} finally {
				this.publishedPicker.loading = false
			}
		},
		handlePublishedPickerPageChange(page) {
			this.publishedPicker.query.pageNumber = page
			this.loadPublishedPicker()
		},
		choosePublished(row) {
			if (this.publishedPicker.target === 'autoReplyNews') {
				this.autoReplyDialog.form.content = JSON.stringify([{
					title: row.title || '',
					description: row.digest || '',
					picUrl: row.thumbUrl || '',
					url: row.url || ''
				}])
			} else if (this.selectedMenu) {
				this.selectedMenu.articleId = row.articleId
			}
			this.publishedPicker.visible = false
		},
		async uploadArticleImage(blobInfo) {
			const formData = new FormData()
			formData.append('accountId', this.accountId)
			formData.append('file', blobInfo.blob(), blobInfo.filename())
			const res = await this.$API.system.wechat.article.uploadImage.post(formData)
			return res.data
		},
		openCommentDialog(row) {
			if (!this.requireAccount()) return
			this.commentDialog.articleId = row.articleId
			this.commentDialog.title = row.title || ''
			this.commentDialog.begin = 0
			this.commentDialog.total = 0
			this.commentDialog.comments = []
			this.commentDialog.visible = true
			this.loadComments()
		},
		async loadComments() {
			if (!this.commentDialog.articleId) return
			this.commentDialog.loading = true
			try {
				const res = await this.$API.system.wechat.comment.list.get({
					accountId: this.accountId,
					articleId: this.commentDialog.articleId,
					begin: this.commentDialog.begin,
					count: this.commentDialog.count,
					type: 0
				})
				this.commentDialog.total = res.data.total || 0
				this.commentDialog.comments = res.data.comment || []
			} finally {
				this.commentDialog.loading = false
			}
		},
		handleCommentPageChange(page) {
			this.commentDialog.begin = (page - 1) * this.commentDialog.count
			this.loadComments()
		},
		maskOpenId(openId) {
			if (!openId) return '-'
			if (openId.length <= 12) return openId
			return openId.slice(0, 6) + '****' + openId.slice(-4)
		},
		commentParams(item) {
			return {
				accountId: this.accountId,
				articleId: this.commentDialog.articleId,
				userCommentId: item.userCommentId
			}
		},
		async deleteComment(item) {
			await this.$confirm('确定删除该评论？', '提示', { type: 'warning' })
			await this.$API.system.wechat.comment.delete.delete(this.commentParams(item))
			this.$message.success('评论已删除')
			await this.loadComments()
		},
		async replyComment(item) {
			const result = await this.$prompt('请输入回复内容', '回复评论', {
				inputType: 'textarea',
				inputValidator: value => (value && value.trim() ? true : '回复内容不能为空')
			})
			await this.$API.system.wechat.comment.reply.post(Object.assign(this.commentParams(item), { content: result.value }))
			this.$message.success('回复成功')
			await this.loadComments()
		},
		async toggleCommentElect(item) {
			const action = item.commentType === 1 ? 'unmarkElect' : 'markElect'
			await this.$API.system.wechat.comment[action].post(this.commentParams(item))
			this.$message.success(item.commentType === 1 ? '已取消精选' : '已设为精选')
			await this.loadComments()
		},
		async deleteCommentReply(item) {
			await this.$confirm('确定删除该条回复？', '提示', { type: 'warning' })
			await this.$API.system.wechat.comment.replyDelete.post(this.commentParams(item))
			this.$message.success('回复已删除')
			await this.loadComments()
		},
		async setCommentsOpen(open) {
			const action = open ? 'open' : 'close'
			await this.$API.system.wechat.comment[action].post({
				accountId: this.accountId,
				articleId: this.commentDialog.articleId
			})
			this.$message.success(open ? '评论已打开' : '评论已关闭')
		},
		async uploadCoverFile(file) {
			if (!this.requireAccount()) return
			const raw = file.raw
			if (!raw) return
			const ext = (raw.name || '').split('.').pop().toLowerCase()
			if (!['jpg', 'jpeg', 'png', 'gif', 'bmp'].includes(ext)) {
				this.$message.warning('封面仅支持 jpg / jpeg / png / gif / bmp')
				return
			}
			this.coverUploading = true
			try {
				const formData = new FormData()
				formData.append('accountId', this.accountId)
				formData.append('file', raw)
				const res = await this.$API.system.wechat.article.uploadCover.post(formData)
				this.articleDialog.form.thumbMediaId = res.data.mediaId
				// 使用本地预览，避免微信图片防盗链提示
				this.articleDialog.form.thumbUrl = URL.createObjectURL(raw)
				this.$message.success('封面已上传并加入图片素材库')
			} finally {
				this.coverUploading = false
			}
		},
		onTabChange(name) {
			if (name === 'account') {
				this.loadAccountPage()
			} else if (name === 'menu') {
				this.loadMenus()
			} else if (name === 'fan') {
				this.loadFans()
				this.loadTags()
			} else if (name === 'tag') {
				this.loadTags()
			} else if (name === 'material') {
				this.loadMaterials()
			} else if (name === 'article') {
				this.loadArticleDrafts()
				this.loadPublishedArticles()
			} else if (name === 'message') {
				this.loadLogs()
				this.loadTemplates()
			} else if (name === 'autoReply') {
				this.loadAutoReplies()
				this.loadImageMaterials()
			}
		},
		requireAccount() {
			if (!this.accountId) {
				this.$message.warning('请先选择微信应用')
				return false
			}
			return true
		},
		openAccountDialog(row) {
			this.accountDialog.form = row ? Object.assign(this.emptyAccount(), row, { appSecret: '' }) : this.emptyAccount()
			this.accountDialog.visible = true
		},
		async saveAccount() {
			const form = this.accountDialog.form
			if (!form.accountName || !form.appId || (!form.id && !form.appSecret)) {
				this.$message.warning('请填写应用名称、AppId、AppSecret')
				return
			}
			if (form.appType === 'MP') {
				if (!form.accountType) {
					form.accountType = 'SERVICE'
				}
			} else {
				form.accountType = null
				form.token = ''
				form.encodingAesKey = ''
			}
			if (form.id) {
				await this.$API.system.wechat.account.update.put(form)
			} else {
				await this.$API.system.wechat.account.save.post(form)
			}
			this.$message.success('保存成功')
			this.accountDialog.visible = false
			await this.loadAccounts()
		},
		async deleteAccount(row) {
			await this.$confirm(`确定删除微信应用「${row.accountName}」？`, '提示', { type: 'warning' })
			await this.$API.system.wechat.account.delete.delete(row.id)
			this.$message.success('删除成功')
			await this.loadAccounts()
		},
		copyCallback(row) {
			const path = `/wechat/callback/${row.id}`
			navigator.clipboard.writeText(path).then(() => {
				this.$message.success('回调路径已复制，请在前面拼接公网域名')
			})
		},
		async loadMenus() {
			if (!this.requireAccount()) return
			const res = await this.$API.system.wechat.menu.list.get(this.accountId)
			this.menuList = res.data || []
			this.menuTree = this.buildMenuTree(this.menuList)
			if (!this.topMenus.some(item => item.id === this.activeMenuId)) {
				this.activeMenuId = this.topMenus.length ? this.topMenus[0].id : null
			}
			if (this.selectedMenuId != null && !this.findMenuById(this.selectedMenuId)) {
				this.selectedMenuId = null
			}
		},
		isRootParent(parentId) {
			return parentId == null || parentId === '' || String(parentId) === '0'
		},
		findMenuById(id) {
			if (id == null) {
				return null
			}
			const targetId = String(id)
			const walk = nodes => {
				for (const node of nodes) {
					if (String(node.id) === targetId) {
						return node
					}
					const found = walk(node.children || [])
					if (found) {
						return found
					}
				}
				return null
			}
			return walk(this.menuTree)
		},
		hasChildren(menu) {
			return !!(menu && menu.children && menu.children.length)
		},
		selectMenu(menu) {
			if (!menu) {
				return
			}
			this.selectedMenuId = menu.id
			this.activeMenuId = this.isRootParent(menu.parentId) ? menu.id : menu.parentId
		},
		canPublishMenu() {
			return this.$AUTH('system:wechat:menu:publish')
		},
		materialTypeLabel(type) {
			const labels = { image: '图片', voice: '语音', video: '视频', news: '旧版图文' }
			return labels[type] || type || '-'
		},
		matchTypeLabel(type) {
			const labels = { contains: '包含', exact: '精确' }
			return labels[type] || type || '-'
		},
		replyTypeLabel(type) {
			const labels = { text: '文本', image: '图片', news: '图文' }
			return labels[type] || type || '-'
		},
		openMaterialPicker(target) {
			if (!this.requireAccount()) return
			this.materialPicker.target = target
			this.materialPicker.query = {
				pageNumber: 1,
				pageSize: 10,
				materialType: target === 'mediaId' ? '' : 'image'
			}
			this.materialPicker.visible = true
			this.loadPickerMaterials()
		},
		async loadPickerMaterials() {
			if (!this.requireAccount()) return
			this.materialPicker.loading = true
			try {
				const params = Object.assign({}, this.materialPicker.query, { accountId: this.accountId })
				const res = await this.$API.system.wechat.menu.materialPage.get(params)
				this.materialPicker.records = res.data.records || []
				this.materialPicker.total = res.data.totalRow || 0
			} finally {
				this.materialPicker.loading = false
			}
		},
		handlePickerTypeChange() {
			this.materialPicker.query.pageNumber = 1
			this.loadPickerMaterials()
		},
		handlePickerPageChange(page) {
			this.materialPicker.query.pageNumber = page
			this.loadPickerMaterials()
		},
		chooseMaterial(row) {
			if (this.materialPicker.target === 'thumbMediaId') {
				this.articleDialog.form.thumbMediaId = row.mediaId
				this.articleDialog.form.thumbUrl = row.url
				this.materialPicker.visible = false
				return
			}
			if (this.materialPicker.target === 'customerMediaId') {
				this.customerForm.mediaId = row.mediaId
				this.materialPicker.visible = false
				return
			}
			if (this.materialPicker.target === 'autoReplyMediaId') {
				this.autoReplyDialog.form.mediaId = row.mediaId
				this.materialPicker.visible = false
				return
			}
			if (!this.selectedMenu) return
			this.selectedMenu.mediaId = row.mediaId
			this.materialPicker.visible = false
		},
		async addMenu(parentId) {
			if (!this.requireAccount()) return
			if (!this.canPublishMenu()) {
				this.$message.warning('没有菜单管理权限')
				return
			}
			const targetParentId = this.isRootParent(parentId) ? '0' : parentId
			let siblings
			if (targetParentId === '0') {
				if (this.topMenus.length >= 3) {
					this.$message.warning('一级菜单最多 3 个，请先删除或调整现有菜单')
					return
				}
				siblings = this.topMenus
			} else {
				const parent = this.topMenus.find(item => item.id === targetParentId)
				if (!parent) {
					return
				}
				if (parent.children.length >= 5) {
					this.$message.warning('每个一级菜单最多 5 个二级菜单')
					return
				}
				siblings = parent.children
			}
			const payload = Object.assign(this.emptyMenu(), {
				accountId: this.accountId,
				parentId: targetParentId,
				name: '新菜单',
				sort: siblings.length
			})
			const res = await this.$API.system.wechat.menu.save.post(payload)
			const saved = res.data
			if (!saved || !saved.id) {
				this.$message.error('新增菜单失败')
				return
			}
			const node = this.normalizeMenuNode(saved)
			if (targetParentId === '0') {
				this.menuTree.push(node)
			} else {
				const parent = this.topMenus.find(item => item.id === targetParentId)
				if (parent) {
					parent.children.push(node)
				}
			}
			this.selectMenu(node)
			this.$nextTick(() => {
				const input = this.$el.querySelector('.wx-editor .el-input__inner')
				if (input) {
					input.focus()
				}
			})
		},
		removeMenuNode(menu) {
			if (!menu) {
				return
			}
			if (this.isRootParent(menu.parentId)) {
				this.menuTree = this.menuTree.filter(item => item.id !== menu.id)
			} else {
				const parent = this.topMenus.find(item => item.id === menu.parentId)
				if (parent) {
					parent.children = parent.children.filter(item => item.id !== menu.id)
				}
			}
			if (this.isRootParent(menu.parentId) && this.activeMenuId === menu.id) {
				this.activeMenuId = this.topMenus.length ? this.topMenus[0].id : null
			}
			if (this.selectedMenuId === menu.id
				|| (menu.children || []).some(child => child.id === this.selectedMenuId)) {
				this.selectedMenuId = null
			}
		},
		async persistMenu(menu) {
			const payload = Object.assign({}, menu)
			payload.children = undefined
			payload.accountId = this.accountId
			payload.name = menu.name.trim()
			const res = await this.$API.system.wechat.menu.save.post(payload)
			const saved = res.data || {}
			const children = menu.children || []
			Object.assign(menu, saved, { children })
			return menu
		},
		async saveMenuForm() {
			const form = this.selectedMenu
			if (!form) {
				return
			}
			if (!form.name || !form.name.trim()) {
				this.$message.warning('请输入菜单名称')
				return
			}
			await this.persistMenu(form)
			this.$message.success('保存成功')
		},
		normalizeMenuNode(item) {
			return Object.assign({}, item, {
				// 后端 Long 会序列化为字符串，统一成字符串避免 "0" 被当成真值
				id: item.id == null ? item.id : String(item.id),
				parentId: this.isRootParent(item.parentId) ? '0' : String(item.parentId),
				menuType: item.menuType || 'click',
				menuKey: item.menuKey || '',
				url: item.url || '',
				appId: item.appId || '',
				pagePath: item.pagePath || '',
				mediaId: item.mediaId || '',
				articleId: item.articleId || '',
				status: item.status == null ? 1 : item.status,
				children: []
			})
		},
		buildMenuTree(list) {
			const map = {}
			const nodes = list.map(item => {
				const node = this.normalizeMenuNode(item)
				map[node.id] = node
				return node
			})
			const roots = []
			nodes.forEach(node => {
				if (!this.isRootParent(node.parentId) && map[node.parentId]) {
					map[node.parentId].children.push(node)
				} else {
					roots.push(node)
				}
			})
			return roots
		},
		async deleteMenu(row) {
			await this.$API.system.wechat.menu.delete.delete(row.id)
			this.removeMenuNode(row)
			this.$message.success('已删除')
		},
		async publishMenu() {
			if (!this.requireAccount() || this.publishing) return
			this.publishing = true
			try {
				await this.$API.system.wechat.menu.publish.post(this.accountId)
				this.$message.success('菜单发布成功')
			} finally {
				this.publishing = false
			}
		},
		async loadRemoteMenu() {
			if (!this.requireAccount() || this.remoteLoading) return
			this.remoteLoading = true
			try {
				const res = await this.$API.system.wechat.menu.remote.get(this.accountId)
				const data = res.data || {}
				const menu = data.menu
					|| (Array.isArray(data.conditionalMenu) ? data.conditionalMenu[0] : null)
					|| (Array.isArray(data.conditionalmenu) ? data.conditionalmenu[0] : null)
				const buttons = (menu && (menu.buttons || menu.button)) || []
				this.remoteMenuDialog.menus = this.normalizeRemoteMenus(buttons)
				this.remoteMenuDialog.activeIndex = 0
				this.menuView = 'online'
			} finally {
				this.remoteLoading = false
			}
		},
		normalizeRemoteMenus(buttons) {
			return (buttons || []).map(item => ({
				name: item.name || '未命名',
				subButtons: (item.subButtons || item.sub_button || []).map(sub => ({
					name: sub.name || '未命名'
				}))
			}))
		},
		async syncFromRemote() {
			if (!this.requireAccount() || this.syncing) return
			try {
				await this.$confirm('将使用线上菜单覆盖本地菜单，确定继续？', '提示', { type: 'warning' })
			} catch (e) {
				return
			}
			this.syncing = true
			try {
				const res = await this.$API.system.wechat.menu.sync.post(this.accountId)
				this.$message.success(`同步完成，共 ${res.data || 0} 个菜单`)
				this.selectedMenuId = null
				this.activeMenuId = null
				await this.loadMenus()
				this.menuView = 'local'
			} finally {
				this.syncing = false
			}
		},
		fanDisplayName(row) {
			if (row.nickname && row.nickname.trim()) {
				return row.nickname
			}
			if (row.remark && row.remark.trim()) {
				return row.remark
			}
			const suffix = row.openId ? row.openId.slice(-6) : ''
			return suffix ? `微信用户_${suffix}` : '微信用户'
		},
		fanTagNames(row) {
			if (!row.tagIds) {
				return []
			}
			const map = {}
			this.tags.forEach(tag => {
				map[String(tag.tagId)] = tag.name
			})
			return String(row.tagIds).split(',').filter(Boolean).map(id => map[id] || id)
		},
		async loadFans() {
			if (!this.requireAccount()) return
			this.fanPage.loading = true
			try {
				const params = Object.assign({}, this.fanQuery, { accountId: this.accountId })
				const res = await this.$API.system.wechat.fan.page.get(params)
				this.fanPage.records = res.data.records || []
				this.fanPage.total = res.data.totalRow || 0
			} finally {
				this.fanPage.loading = false
			}
		},
		handleFanPageChange(page) {
			this.fanQuery.pageNumber = page
			this.loadFans()
		},
		async syncFans() {
			if (!this.requireAccount()) return
			const res = await this.$API.system.wechat.fan.sync.post(this.accountId)
			this.$message.success(`同步完成，共 ${res.data || 0} 个粉丝`)
			await this.loadFans()
		},
		openFanRemark(row) {
			this.fanRemarkDialog.form = { id: row.id, remark: row.remark }
			this.fanRemarkDialog.visible = true
		},
		async saveFanRemark() {
			await this.$API.system.wechat.fan.remark.put(this.fanRemarkDialog.form)
			this.$message.success('备注已更新')
			this.fanRemarkDialog.visible = false
			await this.loadFans()
		},
		async openFanTag(row) {
			await this.loadTags()
			const currentTags = row.tagIds
				? String(row.tagIds).split(',').filter(Boolean).map(String)
				: []
			this.fanTagDialog.form = {
				accountId: this.accountId,
				openIds: [row.openId],
				tagIds: currentTags
			}
			this.fanTagDialog.visible = true
		},
		async saveFanTag() {
			await this.$API.system.wechat.fan.tag.post(this.fanTagDialog.form)
			this.$message.success('操作成功')
			this.fanTagDialog.visible = false
			await this.loadFans()
			// 标签人数来自微信，操作后静默刷新一次
			try {
				await this.$API.system.wechat.tag.sync.post(this.accountId)
			} catch (e) {
				// 同步失败不影响标签操作结果
			}
			await this.loadTags()
		},
		async loadTags() {
			if (!this.requireAccount()) return
			this.tagLoading = true
			try {
				const res = await this.$API.system.wechat.tag.list.get(this.accountId)
				this.tags = res.data || []
			} finally {
				this.tagLoading = false
			}
		},
		async syncTags() {
			if (!this.requireAccount()) return
			const res = await this.$API.system.wechat.tag.sync.post(this.accountId)
			this.$message.success(`同步完成，共 ${res.data || 0} 个标签`)
			await this.loadTags()
		},
		openTagDialog(row) {
			this.tagDialog.form = row
				? { id: row.id, accountId: this.accountId, tagId: row.tagId, name: row.name }
				: { id: null, accountId: this.accountId, tagId: null, name: '' }
			this.tagDialog.visible = true
		},
		async saveTag() {
			const form = this.tagDialog.form
			if (!form.name) {
				this.$message.warning('请输入标签名称')
				return
			}
			if (form.id) {
				await this.$API.system.wechat.tag.update.put(form)
			} else {
				await this.$API.system.wechat.tag.create.post({ accountId: this.accountId, name: form.name })
			}
			this.$message.success('保存成功')
			this.tagDialog.visible = false
			await this.loadTags()
		},
		async deleteTag(row) {
			await this.$confirm(`确定删除标签「${row.name}」？`, '提示', { type: 'warning' })
			await this.$API.system.wechat.tag.delete.delete({ accountId: this.accountId, tagId: row.tagId })
			this.$message.success('删除成功')
			await this.loadTags()
		},
		async loadMaterials() {
			if (!this.requireAccount()) return
			this.materialPage.loading = true
			try {
				const params = Object.assign({}, this.materialQuery, { accountId: this.accountId })
				const res = await this.$API.system.wechat.material.page.get(params)
				this.materialPage.records = res.data.records || []
				this.materialPage.total = res.data.totalRow || 0
			} finally {
				this.materialPage.loading = false
			}
		},
		handleMaterialPageChange(page) {
			this.materialQuery.pageNumber = page
			this.loadMaterials()
		},
		async syncMaterials() {
			if (!this.requireAccount() || this.materialSyncing) return
			const selectedType = this.materialQuery.materialType
			const types = selectedType ? [selectedType] : ['image', 'voice', 'video']
			this.materialSyncing = true
			try {
				let total = 0
				for (const type of types) {
					const res = await this.$API.system.wechat.material.sync.post(this.accountId, type)
					total += res.data || 0
				}
				this.$message.success(`同步完成，共 ${total} 个素材`)
				await this.loadMaterials()
			} finally {
				this.materialSyncing = false
			}
		},
		detectMaterialType(fileName) {
			const ext = (fileName || '').split('.').pop().toLowerCase()
			if (['jpg', 'jpeg', 'png', 'gif', 'bmp'].includes(ext)) {
				return 'image'
			}
			if (['mp3', 'wma', 'wav', 'amr'].includes(ext)) {
				return 'voice'
			}
			if (ext === 'mp4') {
				return 'video'
			}
			return ''
		},
		validateMaterialType(type, fileName) {
			const ext = (fileName || '').split('.').pop().toLowerCase()
			const allowed = {
				image: ['jpg', 'jpeg', 'png', 'gif', 'bmp'],
				voice: ['mp3', 'wma', 'wav', 'amr'],
				video: ['mp4']
			}
			if (allowed[type] && !allowed[type].includes(ext)) {
				this.$message.warning(`文件扩展名 .${ext} 与素材类型「${this.materialTypeLabel(type)}」不匹配`)
				return false
			}
			return true
		},
		clearMaterialFile() {
			this.materialFile = null
			this.$nextTick(() => {
				if (this.$refs.materialUpload) {
					this.$refs.materialUpload.clearFiles()
				}
			})
		},
		onMaterialUploadTypeChange(type) {
			if (this.materialFile && this.detectMaterialType(this.materialFile.name) !== type) {
				this.clearMaterialFile()
				this.$message.info('已清除与当前素材类型不匹配的文件')
			}
		},
		onMaterialFileChange(file) {
			if (!this.validateMaterialType(this.materialUploadType, file.name)) {
				this.clearMaterialFile()
				return
			}
			this.materialFile = file.raw
		},
		onMaterialFileRemove() {
			this.clearMaterialFile()
		},
		async uploadMaterial() {
			if (!this.requireAccount() || !this.materialFile || this.materialUploading) return
			if (!this.validateMaterialType(this.materialUploadType, this.materialFile.name)) return
			this.materialUploading = true
			try {
				const formData = new FormData()
				formData.append('accountId', this.accountId)
				formData.append('type', this.materialUploadType)
				formData.append('file', this.materialFile)
				await this.$API.system.wechat.material.upload.post(formData)
				this.$message.success('上传成功')
				this.clearMaterialFile()
				await this.loadMaterials()
			} finally {
				this.materialUploading = false
			}
		},
		async deleteMaterial(row) {
			await this.$confirm('确定删除该素材？', '提示', { type: 'warning' })
			await this.$API.system.wechat.material.delete.delete(row.id)
			this.$message.success('删除成功')
			await this.loadMaterials()
		},
		async loadTemplates(force) {
			if (!this.requireAccount()) return
			// 模板列表每日额度有限，非强制刷新时 60 秒内复用缓存
			if (force !== true && this.templates.length && Date.now() - this.lastTemplateLoadAt < 60000) {
				return
			}
			this.templateLoading = true
			try {
				const res = await this.$API.system.wechat.message.templateList.get({ accountId: this.accountId })
				this.templates = res.data || []
				this.lastTemplateLoadAt = Date.now()
			} finally {
				this.templateLoading = false
			}
		},
		onTemplateChange() {
			const data = {}
			this.templateFields.forEach(field => {
				data[field.key] = this.templateForm.data[field.key] || ''
			})
			this.templateForm.data = data
		},
		openTemplateManager() {
			if (!this.requireAccount()) return
			this.templateManager.templateIdShort = ''
			this.templateManager.visible = true
			this.loadTemplateManager()
		},
		async loadTemplateManager() {
			if (!this.requireAccount()) return
			this.templateManager.loading = true
			try {
				const res = await this.$API.system.wechat.message.templateList.get({ accountId: this.accountId })
				this.templateManager.records = res.data || []
				this.templates = res.data || []
				this.lastTemplateLoadAt = Date.now()
			} finally {
				this.templateManager.loading = false
			}
		},
		async addTemplate() {
			if (!this.templateManager.templateIdShort) {
				this.$message.warning('请输入模板编号')
				return
			}
			this.templateManager.adding = true
			try {
				await this.$API.system.wechat.message.templateAdd.post({
					accountId: this.accountId,
					templateIdShort: this.templateManager.templateIdShort.trim()
				})
				this.$message.success('添加成功')
				this.templateManager.templateIdShort = ''
				await this.loadTemplateManager()
			} finally {
				this.templateManager.adding = false
			}
		},
		async deleteTemplate(row) {
			await this.$confirm(`确定删除模板「${row.title}」？删除后无法恢复`, '提示', { type: 'warning' })
			await this.$API.system.wechat.message.templateDelete.delete({
				accountId: this.accountId,
				templateId: row.templateId
			})
			this.$message.success('删除成功')
			if (this.templateForm.templateId === row.templateId) {
				this.templateForm.templateId = ''
				this.templateForm.data = {}
			}
			await this.loadTemplateManager()
		},
		async openRecipientPicker(target) {
			if (!this.requireAccount()) return
			this.recipientPicker.target = target
			this.recipientPicker.keyword = ''
			this.recipientPicker.query.pageNumber = 1
			const openIds = target === 'template' ? this.templateForm.openIds : this.customerForm.openIds
			this.recipientPicker.selected = openIds.map(openId => ({
				openId,
				nickname: this.recipientLabels[openId] || openId
			}))
			this.recipientPicker.visible = true
			await this.loadRecipients()
		},
		async loadRecipients() {
			if (!this.accountId) return
			this.recipientPicker.loading = true
			try {
				const res = await this.$API.system.wechat.message.fanPage.get({
					accountId: this.accountId,
					keyword: this.recipientPicker.keyword,
					pageNumber: this.recipientPicker.query.pageNumber,
					pageSize: this.recipientPicker.query.pageSize
				})
				this.recipientPicker.records = res.data.records || []
				this.recipientPicker.total = res.data.totalRow || 0
			} finally {
				this.recipientPicker.loading = false
			}
		},
		searchRecipients() {
			this.recipientPicker.query.pageNumber = 1
			this.loadRecipients()
		},
		handleRecipientPageChange(page) {
			this.recipientPicker.query.pageNumber = page
			this.loadRecipients()
		},
		isRecipientSelected(openId) {
			return this.recipientPicker.selected.some(item => item.openId === openId)
		},
		fanLabel(row) {
			const name = row.nickname || row.remark || '微信用户'
			const user = row.bound ? (row.realName || row.username) : ''
			return user ? `${name}（${user}）` : name
		},
		addRecipient(row) {
			if (this.isRecipientSelected(row.openId)) return
			this.recipientPicker.selected.push(row)
			this.recipientLabels[row.openId] = this.fanLabel(row)
		},
		removeSelectedRecipient(openId) {
			this.recipientPicker.selected = this.recipientPicker.selected.filter(item => item.openId !== openId)
		},
		confirmRecipients() {
			const openIds = this.recipientPicker.selected.map(item => item.openId)
			if (this.recipientPicker.target === 'template') {
				this.templateForm.openIds = openIds
			} else {
				this.customerForm.openIds = openIds
			}
			this.recipientPicker.visible = false
		},
		removeRecipient(target, openId) {
			const form = target === 'template' ? this.templateForm : this.customerForm
			form.openIds = form.openIds.filter(item => item !== openId)
		},
		recipientLabel(openId) {
			return this.recipientLabels[openId] || openId
		},
		async sendTemplate() {
			if (!this.requireAccount()) return
			if (!this.templateForm.openIds.length) {
				this.$message.warning('请选择接收人')
				return
			}
			if (!this.templateForm.templateId) {
				this.$message.warning('请选择模板')
				return
			}
			const data = {}
			this.templateFields.forEach(field => {
				data[field.key] = { value: this.templateForm.data[field.key] || '' }
			})
			this.templateSending = true
			try {
				const res = await this.$API.system.wechat.message.template.post({
					accountId: this.accountId,
					openIds: this.templateForm.openIds,
					templateId: this.templateForm.templateId,
					url: this.templateForm.url,
					data
				})
				const result = res.data || {}
				if (result.failed) {
					this.$message.warning(`发送完成：成功 ${result.success} 条，失败 ${result.failed} 条`)
				} else {
					this.$message.success(`发送成功 ${result.success} 条`)
				}
				await this.loadLogs()
			} finally {
				this.templateSending = false
			}
		},
		async sendCustomer() {
			if (!this.requireAccount()) return
			if (!this.customerForm.openIds.length) {
				this.$message.warning('请选择接收人')
				return
			}
			const res = await this.$API.system.wechat.message.customer.post({
				accountId: this.accountId,
				openIds: this.customerForm.openIds,
				msgType: this.customerForm.msgType,
				content: this.customerForm.content,
				mediaId: this.customerForm.mediaId
			})
			const result = res.data || {}
			if (result.failed) {
				this.$message.warning(`发送完成：成功 ${result.success} 条，失败 ${result.failed} 条`)
			} else {
				this.$message.success(`发送成功 ${result.success} 条`)
			}
			await this.loadLogs()
		},
		async loadLogs() {
			if (!this.requireAccount()) return
			this.logPage.loading = true
			try {
				const params = Object.assign({}, this.logQuery, { accountId: this.accountId })
				const res = await this.$API.system.wechat.message.logs.get(params)
				this.logPage.records = res.data.records || []
				this.logPage.total = res.data.totalRow || 0
			} finally {
				this.logPage.loading = false
			}
		},
		handleLogPageChange(page) {
			this.logQuery.pageNumber = page
			this.loadLogs()
		},
		async loadAutoReplies() {
			if (!this.requireAccount()) return
			this.autoReplyPage.loading = true
			try {
				const params = Object.assign({}, this.autoReplyQuery, { accountId: this.accountId })
				const res = await this.$API.system.wechat.autoReply.page.get(params)
				this.autoReplyPage.records = res.data.records || []
				this.autoReplyPage.total = res.data.totalRow || 0
			} finally {
				this.autoReplyPage.loading = false
			}
		},
		handleAutoReplyPageChange(page) {
			this.autoReplyQuery.pageNumber = page
			this.loadAutoReplies()
		},
		async loadImageMaterials() {
			if (!this.requireAccount()) return
			const res = await this.$API.system.wechat.material.page.get({
				accountId: this.accountId,
				pageNumber: 1,
				pageSize: 200,
				materialType: 'image'
			})
			const map = {}
			;(res.data.records || []).forEach(item => {
				map[item.mediaId] = { name: item.name, url: item.url }
			})
			this.imageMaterials = map
		},
		autoReplyImage(mediaId) {
			return this.imageMaterials[mediaId] || { name: '图片素材（未同步到素材库）', url: '' }
		},
		autoReplyNewsItems(content) {
			if (!content) return []
			try {
				const list = JSON.parse(content)
				return Array.isArray(list) ? list : []
			} catch (e) {
				return []
			}
		},
		openAutoReplyDialog(row) {
			this.autoReplyDialog.form = row
				? Object.assign(this.emptyAutoReply(), row)
				: Object.assign(this.emptyAutoReply(), { accountId: this.accountId })
			this.autoReplyDialog.visible = true
		},
		async saveAutoReply() {
			const form = this.autoReplyDialog.form
			if (!form.keyword) {
				this.$message.warning('请输入关键词')
				return
			}
			form.accountId = this.accountId
			await this.$API.system.wechat.autoReply.save.post(form)
			this.$message.success('保存成功')
			this.autoReplyDialog.visible = false
			await this.loadAutoReplies()
		},
		async deleteAutoReply(row) {
			await this.$confirm(`确定删除规则「${row.keyword}」？`, '提示', { type: 'warning' })
			await this.$API.system.wechat.autoReply.delete.delete(row.id)
			this.$message.success('删除成功')
			await this.loadAutoReplies()
		}
	}
}
</script>

<style scoped>
.toolbar {
	margin-bottom: 15px;
	display: flex;
	align-items: center;
	flex-wrap: wrap;
	gap: 8px;
}

.menu-tip {
	font-size: 12px;
	color: var(--el-text-color-secondary);
	margin-left: 8px;
}

.material-upload-label {
	font-size: 13px;
	color: var(--el-text-color-secondary);
}

.article-dialog-body {
	max-height: calc(100vh - 260px);
	overflow-y: auto;
	padding-right: 10px;
}

.comment-list {
	max-height: 52vh;
	overflow-y: auto;
}

.comment-item {
	padding: 12px 0;
	border-bottom: 1px solid var(--el-border-color-lighter);
}

.comment-head {
	display: flex;
	align-items: center;
	gap: 8px;
	font-size: 12px;
	color: var(--el-text-color-secondary);
}

.comment-user {
	font-weight: 600;
	color: var(--el-text-color-primary);
}

.comment-time {
	margin-left: auto;
}

.comment-content {
	margin: 8px 0;
	line-height: 1.6;
	white-space: pre-wrap;
}

.comment-reply {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 8px 10px;
	border-radius: 4px;
	background: var(--el-fill-color-light);
	font-size: 13px;
}

.comment-actions {
	margin-top: 6px;
}

.article-cover-row {
	display: flex;
	align-items: center;
	gap: 10px;
	width: 100%;
}

.article-cover-preview {
	width: 80px;
	height: 48px;
	object-fit: cover;
	border-radius: 4px;
}

.article-thumb {
	width: 60px;
	height: 36px;
	object-fit: cover;
	border-radius: 4px;
}

.cover-upload {
	display: inline-flex;
	align-items: center;
}

.cover-upload :deep(.el-upload) {
	display: inline-flex;
	align-items: center;
}

.article-id {
	display: inline-block;
	max-width: 200px;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
	vertical-align: middle;
	margin-right: 4px;
}

.material-upload {
	display: inline-flex;
	align-items: center;
}

.material-upload :deep(.el-upload) {
	display: inline-flex;
	align-items: center;
}

.material-file-name {
	max-width: 150px;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
	font-size: 12px;
	color: var(--el-text-color-secondary);
}

/* 微信手机预览 */
.wx-phone {
	width: 100%;
	max-width: 330px;
	margin: 0 auto;
	border: 8px solid #1f1f1f;
	border-radius: 32px;
	background: #ededed;
	box-shadow: 0 18px 40px rgba(0, 0, 0, 0.18);
	overflow: hidden;
}

.wx-statusbar {
	height: 30px;
	padding: 0 18px;
	display: flex;
	align-items: center;
	justify-content: space-between;
	font-size: 11px;
	font-weight: 600;
	color: #111;
}

.wx-status-icons {
	font-size: 9px;
	letter-spacing: 1px;
}

.wx-navbar {
	height: 44px;
	padding: 0 12px;
	display: flex;
	align-items: center;
	border-bottom: 1px solid #dcdcdc;
}

.wx-nav-back {
	width: 34px;
	font-size: 24px;
	line-height: 1;
	color: #111;
}

.wx-nav-title {
	flex: 1;
	padding: 0 4px;
	text-align: center;
	font-size: 16px;
	font-weight: 600;
	color: #111;
	white-space: nowrap;
	overflow: hidden;
	text-overflow: ellipsis;
}

.wx-nav-more {
	width: 34px;
	text-align: right;
	font-size: 18px;
	color: #111;
}

.wx-chat {
	position: relative;
	height: 400px;
	padding: 14px 12px;
	background: #ededed;
	overflow: hidden;
}

.wx-date {
	margin-bottom: 14px;
	text-align: center;
	font-size: 11px;
	color: #999;
}

.wx-message {
	display: flex;
}

.wx-bubble {
	position: relative;
	max-width: 78%;
	padding: 10px 12px;
	border-radius: 4px;
	background: #fff;
	font-size: 13px;
	line-height: 1.5;
	color: #333;
}

.wx-bubble::before {
	content: '';
	position: absolute;
	left: -6px;
	top: 12px;
	border: 6px solid transparent;
	border-right-color: #fff;
	border-left: 0;
}

.wx-submenu {
	position: absolute;
	left: 0;
	right: 0;
	bottom: 0;
	background: #fff;
	border-top: 1px solid #e5e5e5;
}

.wx-submenu-item {
	position: relative;
	height: 50px;
	padding: 0 28px;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 14px;
	color: #333;
	border-bottom: 1px solid #ededed;
	cursor: pointer;
}

.wx-delete {
	position: absolute;
	right: 8px;
	top: 50%;
	transform: translateY(-50%);
	width: 18px;
	height: 18px;
	line-height: 16px;
	text-align: center;
	border-radius: 50%;
	font-size: 14px;
	color: #999;
	background: rgba(0, 0, 0, 0.06);
	opacity: 0;
	cursor: pointer;
	transition: opacity 0.15s, background 0.15s, color 0.15s;
}

.wx-submenu-item:hover .wx-delete,
.wx-menubar-item:hover .wx-delete {
	opacity: 1;
}

.wx-delete:hover {
	color: #fff;
	background: #fa5151;
}

.wx-submenu-item:last-child {
	border-bottom: none;
}

.wx-submenu-item:hover,
.wx-submenu-item.active {
	color: #07c160;
	background: #f7f7f7;
}

.wx-submenu-item.add {
	font-size: 22px;
	color: #999;
}

.wx-menubar {
	display: flex;
	background: #fff;
	border-top: 1px solid #e5e5e5;
}

.wx-menubar-item {
	position: relative;
	flex: 1;
	height: 52px;
	padding: 0 14px;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 14px;
	color: #333;
	border-right: 1px solid #e5e5e5;
	cursor: pointer;
}

.wx-menubar-item:last-child {
	border-right: none;
}

.wx-menubar-item:hover,
.wx-menubar-item.active {
	color: #07c160;
}

.wx-menubar-item.add {
	font-size: 22px;
	color: #999;
}

.wx-menubar-text {
	max-width: 74px;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.wx-phone-hint {
	margin-top: 10px;
	text-align: center;
	font-size: 12px;
	color: var(--el-text-color-secondary);
}

/* 菜单编辑器 */
.wx-editor {
	margin-bottom: 16px;
}

.wx-editor-header {
	display: flex;
	align-items: center;
	gap: 8px;
	font-weight: 600;
}

.wx-form-tip {
	margin-top: 4px;
	font-size: 12px;
	line-height: 1.4;
	color: var(--el-text-color-secondary);
}

.recipient-field {
	display: flex;
	align-items: center;
	flex-wrap: wrap;
	gap: 6px;
	width: 100%;
}

.recipient-selected {
	display: flex;
	align-items: center;
	flex-wrap: wrap;
	gap: 6px;
	margin-top: 15px;
	padding-top: 12px;
	border-top: 1px solid var(--el-border-color-lighter);
}

.recipient-selected-label {
	font-size: 13px;
	color: var(--el-text-color-secondary);
}

.recipient-unbound {
	font-size: 13px;
	color: var(--el-text-color-placeholder);
}

.template-content {
	width: 100%;
	padding: 8px 10px;
	border-radius: 4px;
	background: var(--el-fill-color-light);
	font-size: 13px;
	line-height: 1.6;
	white-space: pre-wrap;
}

.template-option-id {
	float: right;
	margin-left: 12px;
	font-size: 12px;
	color: var(--el-text-color-secondary);
}

.template-load-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	width: 100%;
	margin-top: 4px;
}

.reply-cell {
	display: flex;
	align-items: center;
	gap: 8px;
}

.reply-thumb {
	width: 48px;
	height: 48px;
	flex: none;
	border-radius: 4px;
}

.reply-news-list {
	display: flex;
	flex-direction: column;
	gap: 6px;
}

.reply-news-item {
	display: flex;
	align-items: center;
	gap: 8px;
	color: inherit;
	text-decoration: none;
}

a.reply-news-item {
	cursor: pointer;
}

a.reply-news-item:hover .reply-news-title {
	color: var(--el-color-primary);
}

.reply-news-body {
	min-width: 0;
}

.reply-news-title {
	font-size: 13px;
	font-weight: 600;
	color: var(--el-text-color-primary);
	white-space: nowrap;
	overflow: hidden;
	text-overflow: ellipsis;
}

.reply-news-desc {
	font-size: 12px;
	color: var(--el-text-color-secondary);
	white-space: nowrap;
	overflow: hidden;
	text-overflow: ellipsis;
}

.wx-online-desc {
	margin-bottom: 16px;
	font-size: 13px;
	line-height: 1.7;
	color: var(--el-text-color-regular);
}

@media (max-width: 768px) {
	.wx-phone {
		margin-bottom: 16px;
	}
}
</style>
