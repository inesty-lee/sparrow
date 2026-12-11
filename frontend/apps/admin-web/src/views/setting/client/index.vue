<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'system:client:add'" type="primary" icon="el-icon-plus" @click="openDialog()">新增客户端</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="list.params.keyword" placeholder="clientId / 名称" clearable style="width: 180px;" @keyup.enter="search" @clear="search" />
					<el-select v-model="list.params.realm" placeholder="认证域" clearable style="width: 130px;" @change="search">
						<el-option label="管理端" value="admin"></el-option>
						<el-option label="商家端" value="b"></el-option>
						<el-option label="消费者端" value="c"></el-option>
						<el-option label="公开接口" value="open"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="search"></el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="list.apiObj" :params="list.params" row-key="id" stripe>
				<el-table-column prop="clientId" label="clientId" min-width="140"></el-table-column>
				<el-table-column prop="name" label="名称" min-width="140"></el-table-column>
				<el-table-column label="平台" prop="platform" width="90" align="center">
					<template #default="scope">{{ platformLabel(scope.row.platform) }}</template>
				</el-table-column>
				<el-table-column label="认证域" prop="realm" width="100" align="center">
					<template #default="scope">
						<el-tag size="small" :type="realmTagType(scope.row.realm)">{{ realmLabel(scope.row.realm) }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="租户范围" prop="tenantScope" width="110" align="center">
					<template #default="scope">{{ scope.row.tenantScope === 'PLATFORM' ? '平台级' : '租户级' }}</template>
				</el-table-column>
				<el-table-column prop="tenantCode" label="绑定租户" min-width="120">
					<template #default="scope">{{ scope.row.tenantCode || '-' }}</template>
				</el-table-column>
				<el-table-column label="Token有效期" width="120" align="center">
					<template #default="scope">{{ scope.row.tokenTtl ? scope.row.tokenTtl + ' 秒' : '全局默认' }}</template>
				</el-table-column>
				<el-table-column label="状态" prop="status" width="80" align="center">
					<template #default="scope">
						<el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">{{ scope.row.status === 1 ? '启用' : '禁用' }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="170"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="160">
					<template #default="scope">
						<el-button v-auth="'system:client:edit'" type="primary" plain size="small" @click="openDialog(scope.row)">编辑</el-button>
						<el-popconfirm title="确定删除该客户端吗？" @confirm="delItem(scope.row)">
							<template #reference>
								<el-button v-auth="'system:client:delete'" plain type="danger" size="small">删除</el-button>
							</template>
						</el-popconfirm>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<el-dialog v-model="dialog.visible" :title="dialog.form.id ? '编辑客户端' : '新增客户端'" width="560px">
		<el-form :model="dialog.form" label-width="110px">
			<el-form-item label="clientId" required>
				<el-input v-model="dialog.form.clientId" placeholder="如 cms-h5、wms-app"></el-input>
				<div class="wx-form-tip">前端登录时传该值，只能包含字母、数字、下划线和中划线</div>
			</el-form-item>
			<el-form-item label="客户端名称" required>
				<el-input v-model="dialog.form.name" placeholder="如 CMS H5"></el-input>
			</el-form-item>
			<el-form-item label="平台" required>
				<el-select v-model="dialog.form.platform" style="width: 100%;">
					<el-option label="PC" value="PC"></el-option>
					<el-option label="H5" value="H5"></el-option>
					<el-option label="小程序" value="MP"></el-option>
					<el-option label="APP" value="APP"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="认证域" required>
				<el-select v-model="dialog.form.realm" style="width: 100%;">
					<el-option label="管理端（RBAC 权限）" value="admin"></el-option>
					<el-option label="商家端（租户成员）" value="b"></el-option>
					<el-option label="消费者端" value="c"></el-option>
					<el-option label="公开接口（免登录）" value="open"></el-option>
				</el-select>
				<div class="wx-form-tip">管理端使用 Authorization，商家端使用 Authorization-B，消费者端使用 Authorization-C</div>
			</el-form-item>
			<el-form-item label="租户范围">
				<el-radio-group v-model="dialog.form.tenantScope">
					<el-radio label="TENANT">租户级</el-radio>
					<el-radio label="PLATFORM">平台级</el-radio>
				</el-radio-group>
			</el-form-item>
			<el-form-item v-if="dialog.form.realm === 'b' || dialog.form.tenantScope === 'TENANT'" label="绑定租户" :required="dialog.form.realm === 'b'">
				<el-input v-model="dialog.form.tenantCode" placeholder="请输入租户编码，如 merchant-a"></el-input>
				<div class="wx-form-tip">商家端客户端必须绑定租户；绑定后登录由服务端决定租户，前端不能切换</div>
			</el-form-item>
			<el-form-item label="Token有效期">
				<el-input-number v-model="dialog.form.tokenTtl" :min="1" :step="3600" controls-position="right" style="width: 180px;" placeholder="留空用全局"></el-input-number>
				<span class="wx-form-tip" style="margin-left: 8px;">秒，留空使用全局配置</span>
			</el-form-item>
			<el-form-item label="状态">
				<el-switch v-model="dialog.form.status" :active-value="1" :inactive-value="0"></el-switch>
			</el-form-item>
			<el-form-item label="备注">
				<el-input v-model="dialog.form.remark" type="textarea" :rows="2"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="dialog.visible = false">取消</el-button>
			<el-button type="primary" :loading="dialog.saving" @click="save">保存</el-button>
		</template>
	</el-dialog>
</template>

<script>
import listMix from '@/mixins/listMix'

export default {
	name: 'ClientManagement',
	mixins: [listMix],
	data() {
		return {
			list: {
				apiObj: this.$API.system.client.page,
				params: { keyword: '', realm: '' }
			},
			dialog: { visible: false, saving: false, form: this.emptyForm() }
		}
	},
	methods: {
		emptyForm() {
			return {
				id: null,
				clientId: '',
				name: '',
				platform: 'H5',
				realm: 'c',
				tenantScope: 'TENANT',
				tenantCode: '',
				tokenTtl: null,
				status: 1,
				remark: ''
			}
		},
		platformLabel(platform) {
			return { PC: 'PC', H5: 'H5', MP: '小程序', APP: 'APP' }[platform] || platform || '-'
		},
		realmLabel(realm) {
			return { admin: '管理端', b: '商家端', c: '消费者端', open: '公开接口' }[realm] || realm || '-'
		},
		realmTagType(realm) {
			return { admin: 'warning', b: 'primary', c: 'success', open: 'info' }[realm] || 'info'
		},
		openDialog(row) {
			this.dialog.form = row ? Object.assign(this.emptyForm(), row) : this.emptyForm()
			this.dialog.visible = true
		},
		async save() {
			const form = this.dialog.form
			if (!form.clientId || !form.name) {
				this.$message.warning('请填写 clientId 和客户端名称')
				return
			}
			if (form.realm === 'b' && !form.tenantCode) {
				this.$message.warning('商家端客户端必须绑定租户编码')
				return
			}
			this.dialog.saving = true
			try {
				if (form.id) {
					await this.$API.system.client.update.put(form)
				} else {
					await this.$API.system.client.save.post(form)
				}
				this.$message.success('保存成功')
				this.dialog.visible = false
				this.$refs.table.refresh()
			} finally {
				this.dialog.saving = false
			}
		},
		delItem(row) {
			this.$API.system.client.delete.delete(row.id).then(() => {
				this.$message.success('删除成功')
				this.$refs.table.refresh()
			}).catch(() => {})
		}
	}
}
</script>

<style scoped>
.wx-form-tip {
	margin-top: 4px;
	font-size: 12px;
	line-height: 1.4;
	color: var(--el-text-color-secondary);
}
</style>
