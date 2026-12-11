<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-if="activeTab === 'platform'" v-auth="'system:sms:platform:save'" type="primary"
						   icon="el-icon-plus" @click="handleAddPlatform">新增平台</el-button>
				<el-button v-if="activeTab === 'template'" v-auth="'system:sms:template:save'" type="primary"
						   icon="el-icon-plus" @click="handleAddTemplate">新增模板</el-button>
				<el-button icon="el-icon-refresh" @click="refreshCurrent">刷新</el-button>
			</div>
			<div class="right-panel">
				<span class="header-tip">验证码场景：LOGIN_CODE，模板参数：code</span>
			</div>
		</el-header>

		<el-main class="nopadding sms-main">
			<el-tabs v-model="activeTab" @tab-change="onTabChange">
				<el-tab-pane label="平台配置" name="platform">
					<el-table :data="platforms" v-loading="loading.platform" stripe>
						<el-table-column label="配置名称" min-width="180">
							<template #default="{row}">
								<span class="name">{{ row.name }}</span>
								<el-tag v-if="row.isDefault === 1" type="success" size="small" class="ml-8">默认</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="平台" width="110" align="center">
							<template #default="{row}">
								<el-tag :type="row.provider === 'aliyun' ? 'warning' : 'success'" size="small">
									{{ row.providerName }}
								</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="AccessKeyId" prop="accessKeyId" min-width="180" show-overflow-tooltip></el-table-column>
						<el-table-column label="签名" prop="signName" width="140"></el-table-column>
						<el-table-column label="AppId / Region" min-width="180">
							<template #default="{row}">
								<span>{{ row.appId || '-' }}</span>
								<span class="sub-text">{{ row.region || '' }}</span>
							</template>
						</el-table-column>
						<el-table-column label="状态" width="90" align="center">
							<template #default="{row}">
								<el-switch v-auth="'system:sms:platform:save'" v-model="row.state"
										   :active-value="1" :inactive-value="0"
										   :disabled="row.isDefault === 1"
										   @change="handlePlatformState(row)"/>
							</template>
						</el-table-column>
						<el-table-column label="操作" width="250" fixed="right" align="center">
							<template #default="{row}">
								<el-button v-auth="'system:sms:platform:save'" type="primary" link size="small"
										   @click="handleEditPlatform(row)">编辑</el-button>
								<el-button v-auth="'system:sms:platform:test'" type="success" link size="small"
										   @click="openTest(row)">测试</el-button>
								<el-button v-if="row.isDefault !== 1 && row.state === 1"
										   v-auth="'system:sms:platform:save'" type="warning" link size="small"
										   @click="handleSetDefault(row)">设为默认</el-button>
								<el-button v-auth="'system:sms:platform:delete'" type="danger" link size="small"
										   :disabled="row.isDefault === 1" @click="handleDeletePlatform(row)">删除</el-button>
							</template>
						</el-table-column>
					</el-table>
				</el-tab-pane>

				<el-tab-pane label="场景模板" name="template">
					<el-table :data="templates" v-loading="loading.template" stripe>
						<el-table-column label="场景" width="150">
							<template #default="{row}">
								<el-tag type="info" size="small">{{ row.scene }}</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="平台" width="160">
							<template #default="{row}">
								{{ row.platformName || '-' }}
								<el-tag :type="row.provider === 'aliyun' ? 'warning' : 'success'" size="small" class="ml-8">
									{{ row.provider === 'aliyun' ? '阿里云' : '腾讯云' }}
								</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="模板ID" prop="templateCode" min-width="150" show-overflow-tooltip></el-table-column>
						<el-table-column label="签名" prop="signName" width="120">
							<template #default="{row}">{{ row.signName || '平台默认' }}</template>
						</el-table-column>
						<el-table-column label="参数" prop="paramNames" width="130" show-overflow-tooltip>
							<template #default="{row}">{{ row.paramNames || '-' }}</template>
						</el-table-column>
						<el-table-column label="模板内容" prop="content" min-width="260" show-overflow-tooltip></el-table-column>
						<el-table-column label="状态" width="90" align="center">
							<template #default="{row}">
								<el-switch v-auth="'system:sms:template:save'" v-model="row.state"
										   :active-value="1" :inactive-value="0"
										   @change="handleTemplateState(row)"/>
							</template>
						</el-table-column>
						<el-table-column label="操作" width="150" fixed="right" align="center">
							<template #default="{row}">
								<el-button v-auth="'system:sms:template:save'" type="primary" link size="small"
										   @click="handleEditTemplate(row)">编辑</el-button>
								<el-button v-auth="'system:sms:template:delete'" type="danger" link size="small"
										   @click="handleDeleteTemplate(row)">删除</el-button>
							</template>
						</el-table-column>
					</el-table>
				</el-tab-pane>

				<el-tab-pane label="发送日志" name="log">
					<div class="log-filter">
						<el-input v-model="logParams.phone" placeholder="手机号" clearable style="width: 160px;"></el-input>
						<el-input v-model="logParams.scene" placeholder="场景，如 LOGIN_CODE" clearable style="width: 180px;"></el-input>
						<el-select v-model="logParams.status" placeholder="状态" clearable style="width: 120px;">
							<el-option label="成功" :value="1"></el-option>
							<el-option label="失败" :value="0"></el-option>
						</el-select>
						<el-button type="primary" @click="searchLogs">查询</el-button>
						<el-button @click="resetLogs">重置</el-button>
					</div>
					<scTable ref="logTable" :apiObj="logApi" :params="logParams" row-key="id" stripe>
						<el-table-column label="发送时间" width="170">
							<template #default="{row}">
								<span v-time="row.createTime" format="yyyy-MM-dd hh:mm:ss"></span>
							</template>
						</el-table-column>
						<el-table-column label="场景" prop="scene" width="130"></el-table-column>
						<el-table-column label="手机号" prop="phone" width="130"></el-table-column>
						<el-table-column label="平台" width="160">
							<template #default="{row}">
								{{ row.platformName || '-' }}
								<el-tag :type="row.provider === 'aliyun' ? 'warning' : 'success'" size="small" class="ml-8">
									{{ row.provider === 'aliyun' ? '阿里云' : '腾讯云' }}
								</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="模板ID" prop="templateCode" min-width="130" show-overflow-tooltip></el-table-column>
						<el-table-column label="状态" width="80" align="center">
							<template #default="{row}">
								<el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.statusName }}</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="耗时(ms)" prop="costTime" width="90" align="center"></el-table-column>
						<el-table-column label="错误信息" prop="errorMessage" min-width="220" show-overflow-tooltip></el-table-column>
						<el-table-column label="请求ID" prop="requestId" min-width="180" show-overflow-tooltip></el-table-column>
					</scTable>
				</el-tab-pane>
			</el-tabs>
		</el-main>
	</el-container>

	<!-- 平台配置弹窗 -->
	<el-dialog v-model="platformDialog.visible" :title="platformDialog.title" width="620px" destroy-on-close>
		<el-form ref="platformFormRef" :model="platformDialog.form" :rules="platformRules" label-width="120px">
			<el-form-item label="配置名称" prop="name">
				<el-input v-model="platformDialog.form.name" placeholder="如：阿里云主账号"></el-input>
			</el-form-item>
			<el-form-item label="短信平台" prop="provider">
				<el-select v-model="platformDialog.form.provider" style="width: 100%;">
					<el-option label="阿里云" value="aliyun"></el-option>
					<el-option label="腾讯云" value="tencent"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="AccessKeyId" prop="accessKeyId">
				<el-input v-model="platformDialog.form.accessKeyId" placeholder="阿里云 AccessKeyId / 腾讯云 SecretId"></el-input>
			</el-form-item>
			<el-form-item label="AccessKeySecret" prop="accessKeySecret">
				<el-input v-model="platformDialog.form.accessKeySecret" type="password" show-password
						  :placeholder="platformDialog.isEdit ? '不修改请留空' : '阿里云 AccessKeySecret / 腾讯云 SecretKey'"></el-input>
			</el-form-item>
			<el-form-item label="短信签名" prop="signName">
				<el-input v-model="platformDialog.form.signName" placeholder="平台审核通过的签名，如：景曦科技"></el-input>
			</el-form-item>
			<el-form-item v-if="platformDialog.form.provider === 'tencent'" label="SmsSdkAppId" prop="appId">
				<el-input v-model="platformDialog.form.appId" placeholder="腾讯云短信应用 SmsSdkAppId"></el-input>
			</el-form-item>
			<el-form-item label="Region">
				<el-input v-model="platformDialog.form.region"
						  :placeholder="platformDialog.form.provider === 'tencent' ? '默认 ap-guangzhou' : '默认 cn-hangzhou'"></el-input>
			</el-form-item>
			<el-form-item label="状态">
				<el-switch v-model="platformDialog.form.state" :active-value="1" :inactive-value="0"></el-switch>
			</el-form-item>
			<el-form-item label="备注">
				<el-input v-model="platformDialog.form.remark" type="textarea" :rows="2"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="platformDialog.visible = false">取消</el-button>
			<el-button type="primary" :loading="platformDialog.loading" @click="submitPlatform">确定</el-button>
		</template>
	</el-dialog>

	<!-- 模板弹窗 -->
	<el-dialog v-model="templateDialog.visible" :title="templateDialog.title" width="680px" destroy-on-close>
		<el-form ref="templateFormRef" :model="templateDialog.form" :rules="templateRules" label-width="120px">
			<el-form-item label="业务场景" prop="scene">
				<el-select v-model="templateDialog.form.scene" allow-create filterable style="width: 100%;"
						   placeholder="选择或输入场景，如 LOGIN_CODE">
					<el-option v-for="item in sceneOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="短信平台" prop="platformId">
				<el-select v-model="templateDialog.form.platformId" style="width: 100%;" placeholder="选择平台">
					<el-option v-for="item in platforms" :key="item.id"
							   :label="item.name + '（' + item.providerName + '）'" :value="item.id"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="平台模板ID" prop="templateCode">
				<el-input v-model="templateDialog.form.templateCode" placeholder="平台审核通过的模板ID/Code"></el-input>
			</el-form-item>
			<el-form-item label="签名">
				<el-input v-model="templateDialog.form.signName" placeholder="为空使用平台默认签名"></el-input>
			</el-form-item>
			<el-form-item label="参数名" prop="paramNames">
				<el-input v-model="templateDialog.form.paramNames" placeholder="如：code 或 code,minutes"></el-input>
				<div class="form-tip">腾讯云按此顺序组装模板参数；阿里云按参数名传 JSON</div>
			</el-form-item>
			<el-form-item label="模板内容" prop="content">
				<el-input v-model="templateDialog.form.content" type="textarea" :rows="3"
						  placeholder="本地预览内容，如：您的验证码是{code}，5分钟内有效"></el-input>
			</el-form-item>
			<el-form-item label="状态">
				<el-switch v-model="templateDialog.form.state" :active-value="1" :inactive-value="0"></el-switch>
			</el-form-item>
			<el-form-item label="备注">
				<el-input v-model="templateDialog.form.remark" type="textarea" :rows="2"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="templateDialog.visible = false">取消</el-button>
			<el-button type="primary" :loading="templateDialog.loading" @click="submitTemplate">确定</el-button>
		</template>
	</el-dialog>

	<!-- 测试发送弹窗 -->
	<el-dialog v-model="testDialog.visible" title="测试发送短信" width="560px" destroy-on-close>
		<el-form ref="testFormRef" :model="testDialog.form" :rules="testRules" label-width="100px">
			<el-form-item label="短信平台">
				<el-input :model-value="testDialog.platformName" disabled></el-input>
			</el-form-item>
			<el-form-item label="短信模板" prop="templateId">
				<el-select v-model="testDialog.form.templateId" style="width: 100%;" placeholder="选择该平台下的模板">
					<el-option v-for="item in testDialog.templates" :key="item.id"
							   :label="item.scene + ' / ' + item.templateCode" :value="item.id"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="手机号" prop="phone">
				<el-input v-model="testDialog.form.phone" placeholder="接收测试短信的手机号"></el-input>
			</el-form-item>
			<el-form-item label="模板参数" prop="paramsText">
				<el-input v-model="testDialog.form.paramsText" type="textarea" :rows="5"
						  placeholder='JSON 对象，如：{"code":"123456"}'></el-input>
				<div class="form-tip">参数名以所选模板的“参数名”为准</div>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="testDialog.visible = false">取消</el-button>
			<el-button type="primary" :loading="testDialog.loading" @click="submitTest">发送</el-button>
		</template>
	</el-dialog>
</template>

<script>
export default {
	name: 'SmsManage',
	data() {
		return {
			activeTab: 'platform',
			loading: {platform: false, template: false},
			platforms: [],
			templates: [],
			sceneOptions: [
				{label: '登录验证码', value: 'LOGIN_CODE'},
				{label: '注册验证码', value: 'REGISTER'},
				{label: '找回密码', value: 'RESET_PASSWORD'},
				{label: '业务通知', value: 'NOTICE'},
				{label: '告警通知', value: 'ALERT'}
			],
			platformDialog: {
				visible: false,
				title: '',
				isEdit: false,
				loading: false,
				form: this.emptyPlatform()
			},
			platformRules: {
				name: [{required: true, message: '请输入配置名称', trigger: 'blur'}],
				provider: [{required: true, message: '请选择短信平台', trigger: 'change'}],
				accessKeyId: [{required: true, message: '请输入 AccessKeyId', trigger: 'blur'}],
				signName: [{required: true, message: '请输入短信签名', trigger: 'blur'}]
			},
			templateDialog: {
				visible: false,
				title: '',
				isEdit: false,
				loading: false,
				form: this.emptyTemplate()
			},
			templateRules: {
				scene: [{required: true, message: '请选择业务场景', trigger: 'change'}],
				platformId: [{required: true, message: '请选择短信平台', trigger: 'change'}],
				templateCode: [{required: true, message: '请输入平台模板ID', trigger: 'blur'}]
			},
			testDialog: {
				visible: false,
				loading: false,
				platformId: null,
				platformName: '',
				templates: [],
				form: {templateId: null, phone: '', paramsText: '{\n  "code": "123456"\n}'}
			},
			testRules: {
				templateId: [{required: true, message: '请选择短信模板', trigger: 'change'}],
				phone: [{required: true, message: '请输入手机号', trigger: 'blur'}]
			},
			logApi: this.$API.system.sms.log.page,
			logParams: {phone: '', scene: '', status: null}
		}
	},
	created() {
		this.loadPlatforms()
		this.loadTemplates()
	},
	methods: {
		emptyPlatform() {
			return {
				id: null, name: '', provider: 'aliyun', accessKeyId: '', accessKeySecret: '',
				signName: '', appId: '', region: '', state: 1, remark: ''
			}
		},
		emptyTemplate() {
			return {
				id: null, scene: 'LOGIN_CODE', platformId: null, templateCode: '',
				signName: '', content: '', paramNames: 'code', state: 1, remark: ''
			}
		},
		async loadPlatforms() {
			this.loading.platform = true
			try {
				const res = await this.$API.system.sms.platform.list.get()
				this.platforms = res.data || []
			} catch (e) {
				this.$message.error('加载短信平台失败')
			} finally {
				this.loading.platform = false
			}
		},
		async loadTemplates() {
			this.loading.template = true
			try {
				const res = await this.$API.system.sms.template.list.get()
				this.templates = res.data || []
			} catch (e) {
				this.$message.error('加载短信模板失败')
			} finally {
				this.loading.template = false
			}
		},
		refreshCurrent() {
			if (this.activeTab === 'platform') this.loadPlatforms()
			else if (this.activeTab === 'template') this.loadTemplates()
			else this.$refs.logTable?.refresh()
		},
		onTabChange() {
			if (this.activeTab === 'log') {
				this.$nextTick(() => this.$refs.logTable?.refresh())
			}
		},
		handleAddPlatform() {
			this.platformDialog.title = '新增短信平台'
			this.platformDialog.isEdit = false
			this.platformDialog.form = this.emptyPlatform()
			this.platformDialog.visible = true
		},
		handleEditPlatform(row) {
			this.platformDialog.title = '编辑短信平台'
			this.platformDialog.isEdit = true
			this.platformDialog.form = {
				id: row.id,
				name: row.name,
				provider: row.provider,
				accessKeyId: row.accessKeyId,
				accessKeySecret: '',
				signName: row.signName,
				appId: row.appId || '',
				region: row.region || '',
				state: row.state,
				remark: row.remark || ''
			}
			this.platformDialog.visible = true
		},
		async submitPlatform() {
			try {
				await this.$refs.platformFormRef.validate()
			} catch (e) {
				return
			}
			const form = this.platformDialog.form
			if (form.provider === 'tencent' && !form.appId) {
				this.$message.error('腾讯云短信必须填写 SmsSdkAppId')
				return
			}
			if (!this.platformDialog.isEdit && !form.accessKeySecret) {
				this.$message.error('请输入 AccessKeySecret/SecretKey')
				return
			}
			this.platformDialog.loading = true
			try {
				if (this.platformDialog.isEdit) {
					await this.$API.system.sms.platform.update.put(form)
				} else {
					await this.$API.system.sms.platform.save.post(form)
				}
				this.$message.success('保存成功')
				this.platformDialog.visible = false
				await this.loadPlatforms()
				await this.loadTemplates()
			} catch (e) {
				this.$message.error(e.message || '保存失败')
			} finally {
				this.platformDialog.loading = false
			}
		},
		async handlePlatformState(row) {
			try {
				await this.$API.system.sms.platform.updateState.put(row.id, row.state)
				this.$message.success('状态已更新')
				await this.loadPlatforms()
			} catch (e) {
				await this.loadPlatforms()
			}
		},
		async handleSetDefault(row) {
			try {
				await this.$confirm('确定将「' + row.name + '」设为默认短信平台吗？', '提示', {type: 'warning'})
				await this.$API.system.sms.platform.setDefault.put(row.id)
				this.$message.success('已设为默认')
				await this.loadPlatforms()
			} catch (e) {
				if (e !== 'cancel' && e !== 'close') this.$message.error(e.message || '设置失败')
			}
		},
		async handleDeletePlatform(row) {
			try {
				await this.$confirm('确定删除该短信平台吗？', '提示', {type: 'warning'})
				await this.$API.system.sms.platform.delete.delete(row.id)
				this.$message.success('删除成功')
				await this.loadPlatforms()
				await this.loadTemplates()
			} catch (e) {
				if (e !== 'cancel' && e !== 'close') this.$message.error(e.message || '删除失败')
			}
		},
		async openTest(row) {
			this.testDialog.platformId = row.id
			this.testDialog.platformName = row.name + '（' + row.providerName + '）'
			this.testDialog.form = {templateId: null, phone: '', paramsText: '{\n  "code": "123456"\n}'}
			this.testDialog.templates = []
			this.testDialog.visible = true
			try {
				const res = await this.$API.system.sms.template.list.get({platformId: row.id, state: 1})
				this.testDialog.templates = res.data || []
				if (this.testDialog.templates.length === 0) {
					this.$message.warning('该平台还没有启用的模板，请先在“场景模板”中配置')
				}
			} catch (e) {
				this.$message.error('加载模板失败')
			}
		},
		async submitTest() {
			try {
				await this.$refs.testFormRef.validate()
			} catch (e) {
				return
			}
			let params
			try {
				params = JSON.parse(this.testDialog.form.paramsText || '{}')
				if (!params || typeof params !== 'object' || Array.isArray(params)) {
					throw new Error('参数必须是 JSON 对象')
				}
			} catch (e) {
				this.$message.error('模板参数必须是 JSON 对象，如 {"code":"123456"}')
				return
			}
			this.testDialog.loading = true
			try {
				const res = await this.$API.system.sms.platform.test.post({
					platformId: this.testDialog.platformId,
					templateId: this.testDialog.form.templateId,
					phone: this.testDialog.form.phone,
					params
				})
				this.$message.success('发送成功' + (res.data ? '，请求ID：' + res.data : ''))
				this.testDialog.visible = false
				this.refreshCurrent()
			} catch (e) {
				this.$message.error(e.message || '发送失败')
			} finally {
				this.testDialog.loading = false
			}
		},
		handleAddTemplate() {
			this.templateDialog.title = '新增短信模板'
			this.templateDialog.isEdit = false
			this.templateDialog.form = this.emptyTemplate()
			if (this.platforms.length > 0) {
				this.templateDialog.form.platformId = this.platforms[0].id
			}
			this.templateDialog.visible = true
		},
		handleEditTemplate(row) {
			this.templateDialog.title = '编辑短信模板'
			this.templateDialog.isEdit = true
			this.templateDialog.form = {
				id: row.id,
				scene: row.scene,
				platformId: row.platformId,
				templateCode: row.templateCode,
				signName: row.signName || '',
				content: row.content || '',
				paramNames: row.paramNames || '',
				state: row.state,
				remark: row.remark || ''
			}
			this.templateDialog.visible = true
		},
		async submitTemplate() {
			try {
				await this.$refs.templateFormRef.validate()
			} catch (e) {
				return
			}
			this.templateDialog.loading = true
			try {
				if (this.templateDialog.isEdit) {
					await this.$API.system.sms.template.update.put(this.templateDialog.form)
				} else {
					await this.$API.system.sms.template.save.post(this.templateDialog.form)
				}
				this.$message.success('保存成功')
				this.templateDialog.visible = false
				await this.loadTemplates()
			} catch (e) {
				this.$message.error(e.message || '保存失败')
			} finally {
				this.templateDialog.loading = false
			}
		},
		async handleTemplateState(row) {
			try {
				await this.$API.system.sms.template.updateState.put(row.id, row.state)
				this.$message.success('状态已更新')
				await this.loadTemplates()
			} catch (e) {
				await this.loadTemplates()
			}
		},
		async handleDeleteTemplate(row) {
			try {
				await this.$confirm('确定删除该短信模板吗？', '提示', {type: 'warning'})
				await this.$API.system.sms.template.delete.delete(row.id)
				this.$message.success('删除成功')
				await this.loadTemplates()
			} catch (e) {
				if (e !== 'cancel' && e !== 'close') this.$message.error(e.message || '删除失败')
			}
		},
		searchLogs() {
			this.$refs.logTable?.reload(this.logParams)
		},
		resetLogs() {
			this.logParams = {phone: '', scene: '', status: null}
			this.$refs.logTable?.reload(this.logParams)
		}
	}
}
</script>

<style scoped>
.sms-main {
	padding: 0 4px;
}

.left-panel,
.right-panel {
	display: flex;
	align-items: center;
}

.header-tip {
	font-size: 12px;
	color: var(--text-muted);
}

.ml-8 {
	margin-left: 8px;
}

.sub-text {
	margin-left: 8px;
	font-size: 12px;
	color: var(--text-muted);
}

.log-filter {
	display: flex;
	flex-wrap: wrap;
	gap: 10px;
	margin-bottom: 12px;
}

.form-tip {
	margin-top: 4px;
	font-size: 12px;
	line-height: 1.6;
	color: var(--text-muted);
}
</style>
