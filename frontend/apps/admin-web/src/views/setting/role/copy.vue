<template>
	<el-dialog title="复制角色" v-model="visible" width="1000" destroy-on-close @closed="$emit('closed')">
		<div class="copy-role-wrap">
			<!-- 左侧：角色信息，可修改 -->
			<div class="copy-role-left">
				<div class="copy-role-panel-title">角色信息</div>
				<div class="copy-role-src">复制自：<b>{{ srcRole.roleName }}</b></div>
				<el-form :model="form" :rules="rules" ref="dialogForm" label-width="80px" label-position="left">
					<el-form-item label="角色名称" prop="roleName">
						<el-input v-model="form.roleName" clearable></el-input>
					</el-form-item>
					<el-form-item label="角色编码" prop="roleCode">
						<el-input v-model="form.roleCode" clearable></el-input>
					</el-form-item>
					<el-form-item label="备注" prop="roleDesc">
						<el-input v-model="form.roleDesc" clearable type="textarea" :rows="3"></el-input>
					</el-form-item>
				</el-form>
			</div>
			<!-- 右侧：复用菜单权限树组件（与权限设置同一个树），已回显源角色权限，可查看/调整 -->
			<div class="copy-role-right">
				<menu-perm-tree ref="menuPermTree" :show-scope="false"></menu-perm-tree>
			</div>
		</div>
		<template #footer>
			<el-button @click="visible=false">取 消</el-button>
			<el-button type="primary" :loading="isSaving" @click="submit()">保存并复制权限</el-button>
		</template>
	</el-dialog>
</template>

<script>
import menuPermTree from './menuPermTree.vue'

export default {
	name: 'roleCopy',
	components: { menuPermTree },
	emits: ['success', 'closed'],
	data() {
		return {
			visible: false,
			isSaving: false,
			srcRole: {},
			// 新角色信息
			form: {
				roleName: '',
				roleCode: '',
				roleDesc: ''
			},
			rules: {
				roleName: [
					{required: true, message: '请输入角色名称'}
				],
				roleCode: [
					{required: true, message: '请输入角色编码'}
				]
			}
		}
	},
	methods: {
		// 打开复制弹窗：菜单权限树回显源角色权限，数据范围/部门由后端从源角色一并继承
		async open(row) {
			this.srcRole = row || {}
			this.form.roleName = row.roleName ? `${row.roleName}(副本)` : ''
			this.form.roleCode = row.roleCode ? `${row.roleCode}_copy` : ''
			this.form.roleDesc = row.roleDesc || ''
			this.visible = true
			this.$nextTick(async () => {
				if (this.$refs.menuPermTree) {
					try {
						await this.$refs.menuPermTree.load(row.id)
					} catch (e) {
						console.error('复制角色加载失败', e)
						this.$message.error(e.message || '加载源角色权限失败')
					}
				}
			})
		},
		// 保存：调用复制接口，一次完成 新增角色 + 继承源角色数据范围/部门 + 写入调整后的菜单权限
		submit() {
			this.$refs.dialogForm.validate(async (valid) => {
				if (!valid) return
				this.isSaving = true
				try {
					// 菜单权限由公共树组件统一读取
					const menuKeys = this.$refs.menuPermTree ? this.$refs.menuPermTree.getKeys() : []
					const copyRes = await this.$API.system.role.copy.post({
						sourceRoleId: this.srcRole.id,
						roleName: this.form.roleName,
						roleCode: this.form.roleCode,
						roleDesc: this.form.roleDesc,
						menuIds: menuKeys
					})
					if (copyRes.data) {
						this.$message.success('角色复制成功')
					} else {
						this.$message.error('角色复制失败')
						return
					}
					this.visible = false
					this.$emit('success')
				} catch (e) {
					this.$message.error(e.message || '复制失败')
				} finally {
					this.isSaving = false
				}
			})
		}
	}
}
</script>

<style scoped>
.copy-role-wrap {
	display: flex;
	gap: 16px;
	height: 500px;
}
.copy-role-left {
	width: 280px;
	flex-shrink: 0;
	overflow: auto;
}
.copy-role-right {
	flex: 1;
	display: flex;
	flex-direction: column;
	min-width: 0;
}
.copy-role-panel-title {
	font-size: 14px;
	font-weight: 600;
	margin-bottom: 10px;
}
.copy-role-src {
	color: #909399;
	font-size: 13px;
	margin-bottom: 10px;
}
.copy-role-src b {
	color: #e6a23c;
}
</style>
