<template>
	<sc-dialog title="角色权限设置" v-model="visible" :width="1000" destroy-on-close @closed="$emit('closed')">
		<el-tabs tab-position="top" v-model="activeTab">
			<el-tab-pane label="菜单权限" name="menu">
				<div class="perm-pane">
					<menu-perm-tree ref="menuPerm"></menu-perm-tree>
				</div>
			</el-tab-pane>
			<el-tab-pane label="区域权限" name="area">
				<div class="treeMain">
					<el-tree ref="areaTree" node-key="id" :data="area.list" :props="area.props" show-checkbox default-expand-all></el-tree>
				</div>
			</el-tab-pane>
			<el-tab-pane label="部门权限" name="dept">
				<div class="dataScopeSection">
					<div class="dataScopeTitle">数据范围</div>
					<el-radio-group v-model="dataScope" @change="onDataScopeChange">
						<el-radio :value="1">全部数据</el-radio>
						<el-radio :value="2">本部门数据</el-radio>
						<el-radio :value="3">本部门及下级数据</el-radio>
						<el-radio :value="4">仅本人数据</el-radio>
						<el-radio :value="5">自定义</el-radio>
					</el-radio-group>
				</div>
				<div class="treeMain" v-show="dataScope === 5">
					<div class="customDeptTitle">请勾选自定义数据权限部门</div>
					<el-tree ref="deptTree" node-key="id" :data="dept.list" :props="dept.props" show-checkbox default-expand-all></el-tree>
				</div>
				<div class="dataScopeTip" v-show="dataScope !== 5">
					<el-alert :title="dataScopeTipText" type="info" show-icon :closable="false" />
				</div>
			</el-tab-pane>
			<el-tab-pane label="岗位权限" name="post">
				<div class="checkboxList">
					<el-checkbox-group v-model="post.checked">
						<el-checkbox v-for="item in post.list" :key="item.id" :value="item.id">{{ item.postName }}</el-checkbox>
					</el-checkbox-group>
				</div>
			</el-tab-pane>
		</el-tabs>
		<template #footer>
			<el-button @click="visible=false">取 消</el-button>
			<el-button type="primary" :loading="isSaving" @click="submit()">保 存</el-button>
		</template>
	</sc-dialog>
</template>

<script>
import menuPermTree from './menuPermTree.vue'

export default {
	components: { menuPermTree },
	emits: ['success', 'closed'],
	data() {
		return {
			currRoleId: 0,
			visible: false,
			isSaving: false,
			activeTab: 'menu',
			dataScope: 5, // 默认自定义
			area: {
				list: [],
				checked: [],
				props: {
					label: 'areaName',
					children: 'children'
				}
			},
			dept: {
				list: [],
				checked: [],
				props: {
					label: 'deptName',
					children: 'children'
				}
			},
			post: {
				list: [],
				checked: []
			}
		}
	},
	computed: {
		dataScopeTipText() {
			const tips = {
				1: '全部数据权限：可查看系统内所有数据',
				2: '本部门数据权限：仅可查看用户当前所在部门的数据',
				3: '本部门及下级数据权限：可查看用户当前所在部门及其下属部门的数据',
				4: '仅本人数据权限：仅可查看用户自己创建的数据'
			}
			return tips[this.dataScope] || ''
		}
	},
	methods: {
		async open(roleId) {
			this.currRoleId = roleId[0]
			this.visible = true
			this.activeTab = 'menu'
			this.dataScope = 5 // 重置为默认值
			this.$nextTick(async () => {
				await this.loadAllData()
			})
		},
		async loadAllData() {
			await Promise.all([
				this.loadMenu(),
				this.loadArea(),
				this.loadDept(),
				this.loadPost(),
				this.loadDataScope()
			])
		},
		async loadDataScope() {
			try {
				let res = await this.$API.system.role.getDataScope.get(this.currRoleId)
				this.dataScope = res.data || 5
			} catch (e) {
				console.error('加载数据范围失败', e)
				this.dataScope = 5
			}
		},
		onDataScopeChange(value) {
			// 当切换到非自定义时，清空部门树选中
			if (value !== 5 && this.$refs.deptTree) {
				this.$refs.deptTree.setCheckedKeys([])
			}
		},
		// 菜单权限树（含回显/搜索/按钮勾选/菜单数据范围）统一交给公共组件
		async loadMenu() {
			if (this.$refs.menuPerm) {
				await this.$refs.menuPerm.load(this.currRoleId)
			}
		},
		async loadArea() {
			try {
				let res = await this.$API.system.area.tree.get()
				this.area.list = res.data || []

				let permRes = await this.$API.system.role.getAreaIds.get(this.currRoleId)
				this.area.checked = permRes.data
				this.$nextTick(() => {
					if (this.$refs.areaTree) {
						this.$refs.areaTree.setCheckedKeys(this.area.checked, false)
					}
				})
			} catch (e) {
				console.error('加载区域失败', e)
			}
		},
		async loadDept() {
			try {
				let res = await this.$API.system.dept.tree.get()
				this.dept.list = res.data || []

				let permRes = await this.$API.system.role.getDeptIds.get(this.currRoleId)
				this.dept.checked = permRes.data
				this.$nextTick(() => {
					if (this.$refs.deptTree) {
						this.$refs.deptTree.setCheckedKeys(this.dept.checked, false)
					}
				})
			} catch (e) {
				console.error('加载部门失败', e)
			}
		},
		async loadPost() {
			try {
				let res = await this.$API.system.post.list.get()
				this.post.list = res.data || []

				let permRes = await this.$API.system.role.getPostIds.get(this.currRoleId)
				this.post.checked = permRes.data
			} catch (e) {
				console.error('加载岗位失败', e)
			}
		},
		async submit() {
			this.isSaving = true
			try {
				// 保存菜单权限（由公共树组件取勾选结果）
				let menuKeys = this.$refs.menuPerm ? this.$refs.menuPerm.getKeys() : []
				await this.$API.system.role.grantMenu.post({ roleId: this.currRoleId, dataIds: menuKeys })

				// 保存区域权限
				let areaKeys = this.$refs.areaTree.getCheckedKeys()
				await this.$API.system.role.grantArea.post({ roleId: this.currRoleId, dataIds: areaKeys })

				// 保存数据范围和部门权限
				let deptKeys = this.dataScope === 5 ? this.$refs.deptTree.getCheckedKeys() : []
				await this.$API.system.role.grantDept.post({
					roleId: this.currRoleId,
					dataIds: deptKeys,
					dataScope: this.dataScope
				})

				// 保存岗位权限
				await this.$API.system.role.grantPost.post({ roleId: this.currRoleId, dataIds: this.post.checked })

				// 保存角色-菜单数据范围（由菜单树上的下拉收集；清空为 null 表示沿用全局）
				let scopeItems = this.$refs.menuPerm ? this.$refs.menuPerm.getScopes() : []
				await this.$API.system.role.grantMenuScopes.post({
					roleId: this.currRoleId,
					items: scopeItems
				})

				this.visible = false
				this.$message.success('权限配置成功')
				this.$emit('success')
			} catch (e) {
				this.$message.error(e.message || '保存失败')
			} finally {
				this.isSaving = false
			}
		}
	}
}
</script>

<style scoped>
.perm-pane {
	height: 500px;
}
.treeMain {
	height: 500px;
	overflow: auto;
	border: 1px solid #dcdfe6;
	padding: 10px;
	border-radius: 4px;
}
.checkboxList {
	display: flex;
	flex-wrap: wrap;
}
.dataScopeSection {
	margin-bottom: 15px;
	padding: 15px;
	background: #f5f7fa;
	border-radius: 4px;
}
.dataScopeTitle {
	font-weight: bold;
	margin-bottom: 10px;
	color: #303133;
}
.customDeptTitle {
	color: #909399;
	font-size: 12px;
	margin-bottom: 10px;
}
.dataScopeTip {
	margin-top: 15px;
}
</style>
