<template>
	<div class="menu-perm">
		<div class="perm-toolbar">
			<el-input v-model="menuKeyword" placeholder="搜索菜单/按钮" clearable style="width: 220px"
					  @input="onSearchInput"/>
			<div class="perm-toolbar__btns">
				<el-button size="small" @click="setTreeExpand(true)">展开全部</el-button>
				<el-button size="small" @click="setTreeExpand(false)">折叠全部</el-button>
				<el-divider direction="vertical"/>
				<el-button size="small" type="primary" plain @click="setButtons(true)">{{ menuKeyword ? '勾选当前结果' : '勾选全部按钮' }}</el-button>
				<el-button size="small" type="danger" plain @click="setButtons(false)">{{ menuKeyword ? '清空当前结果' : '清空全部按钮' }}</el-button>
			</div>
		</div>
		<div class="menu-perm__tree">
			<el-tree ref="menuTree" node-key="id" :data="menu.list" :props="menu.props" show-checkbox
					 :filter-node-method="menuFilterMethod">
				<!-- 按钮节点：仅显示按钮名；菜单节点：已填接口地址的右侧显示紧凑的范围下拉 -->
				<template #default="{ data }">
					<span class="menu-node" :class="{
						'is-button': data.meta?.type === 'button',
						'is-menu': data.meta?.type === 'menu' && data.meta?.api
					}">
						<span class="menu-node__label">{{ data.meta?.title || data.name }}</span>
						<el-select v-if="showScope && data.meta?.type === 'menu' && data.meta?.api"
								   v-model="scopeMap[data.id]" size="small" class="menu-scope"
								   placeholder="沿用角色" clearable @click.stop>
							<el-option v-for="opt in scopeOptions" :key="opt.value" :label="opt.label" :value="opt.value"></el-option>
						</el-select>
					</span>
				</template>
			</el-tree>
		</div>
	</div>
</template>

<script>
export default {
	name: 'menuPermTree',
	props: {
		// 是否展示并维护“菜单数据范围”（复制角色场景关闭）
		showScope: {
			type: Boolean,
			default: true
		}
	},
	data() {
		return {
			currRoleId: 0,
			menuKeyword: '',
			menuVis: null, // 搜索时可见节点集合
			menu: {
				list: [],
				checked: [],
				props: {
					label: (data) => data.meta?.title || data.name
				}
			},
			// 菜单节点数据范围：menuId -> 范围code(null=沿用角色全局)
			scopeMap: {},
			scopeOptions: [
				{value: 1, label: '全部数据'},
				{value: 2, label: '本部门数据'},
				{value: 3, label: '本部门及下级数据'},
				{value: 4, label: '仅本人数据'},
			]
		}
	},
	methods: {
		// 加载某角色的菜单树与已授权权限并回显
		async load(roleId) {
			this.currRoleId = roleId
			this.menu.list = []
			this.menu.checked = []
			this.menuKeyword = ''
			this.menuVis = null
			this.scopeMap = {}
			try {
				let res = await this.$API.system.menu.tree.get()
				this.menu.list = res.data || []

				let permRes = await this.$API.system.role.getMenuIds.get(roleId)
				this.menu.checked = permRes.data || []

				// 回显该角色已保存的“菜单数据范围”
				if (this.showScope) {
					try {
						let scopeRes = await this.$API.system.role.getMenuScopes.get(roleId)
						;(scopeRes.data || []).forEach(item => {
							this.scopeMap[item.menuId] = item.dataScope == null ? null : item.dataScope
						})
					} catch (e) {
						console.error('加载菜单数据范围失败', e)
					}
				}

				this.$nextTick(() => {
					const tree = this.$refs.menuTree
					if (!tree) return
					// 回显授权树的关键处理：
					// el-tree 的 setCheckedKeys 遇到父节点 key 会深度勾选其全部按钮子节点（leafOnly 只清父节点本身），
					// 导致"只有一个按钮权限却显示该菜单下全部按钮"。因此只向 setCheckedKeys 传"叶子"集合，父级状态交给树推导。
					// 兼容历史数据：早期整段授权只存了页面/目录、没存按钮，这类父节点需展开为其下所有按钮再回显。
					const stored = new Set(this.menu.checked)
					const display = new Set()
					const hasStoredLeafBelow = (node) => {
						const kids = node.childNodes || []
						if (!kids.length) return stored.has(node.key)
						return kids.some(hasStoredLeafBelow)
					}
					const collectDescLeaves = (node) => {
						const kids = node.childNodes || []
						if (!kids.length) { display.add(node.key); return }
						kids.forEach(collectDescLeaves)
					}
					this.menu.checked.forEach((key) => {
						const node = tree.getNode(key)
						if (!node) return
						const kids = node.childNodes || []
						if (!kids.length) {
							// 叶子节点（按钮/无按钮的页面）：精确回显
							display.add(node.key)
						} else if (!hasStoredLeafBelow(node)) {
							// 仅父节点授权、其下未存任何按钮（历史整段授权）：展开为该子树全部叶子
							collectDescLeaves(node)
						}
						// 父节点下已有部分按钮授权：交给已存按钮叶子回显，父级自动推导为半选/全选
					})
					tree.setCheckedKeys([...display], true)
				})
			} catch (e) {
				console.error('加载菜单失败', e)
				throw e
			}
		},
		// 供外部读取当前勾选结果（含父级半选）
		getKeys() {
			const tree = this.$refs.menuTree
			if (!tree) return []
			return tree.getCheckedKeys().concat(tree.getHalfCheckedKeys())
		},
		// 供外部读取“菜单数据范围”：仅收集已填接口地址的页面菜单
		getScopes() {
			const items = []
			const walk = (nodes) => {
				;(nodes || []).forEach(node => {
					if (node.meta && node.meta.type === 'menu' && node.meta.api) {
						items.push({
							menuId: node.id,
							dataScope: this.scopeMap[node.id] == null ? null : this.scopeMap[node.id]
						})
					}
					if (node.children && node.children.length) walk(node.children)
				})
			}
			walk(this.menu.list)
			return items
		},
		// 搜索：计算保留集合（命中节点及其整棵子树都可见），再触发树过滤
		onSearchInput(val) {
			const kw = (val || '').trim()
			this.menuVis = null
			if (kw) {
				const self = new Set()
				const collect = (nodes) => {
					;(nodes || []).forEach(n => {
						if (this.nodeMatch(kw, n)) self.add(String(n.id))
						if (n.children && n.children.length) collect(n.children)
					})
				}
				collect(this.menu.list)
				const vis = new Set()
				// 前向"祖先已命中" + 后向"子树有命中"，二者任一都保留
				const scan = (nodes, ancMatched) => {
					let any = false
					;(nodes || []).forEach(n => {
						const hit = self.has(String(n.id))
						const childAny = scan(n.children || [], ancMatched || hit)
						if (ancMatched || hit || childAny) vis.add(String(n.id))
						any = any || hit || childAny
					})
					return any
				}
				scan(this.menu.list, false)
				this.menuVis = vis
			}
			this.$refs.menuTree && this.$refs.menuTree.filter(kw)
		},
		// 树过滤回调：只按上面算好的保留集合显示（未搜索时全部显示）
		menuFilterMethod(value, data) {
			if (!value) return true
			return this.menuVis ? this.menuVis.has(String(data.id)) : true
		},
		nodeMatch(value, data) {
			const title = (data.meta && data.meta.title) || data.name || ''
			const permission = data.permission || (data.meta && data.meta.permission) || ''
			return title.includes(value) || permission.includes(value)
		},
		// 当前搜索下可见的按钮ID（无关键字 = 全部按钮）——勾选/清空只作用于这些
		currentVisibleButtonIds() {
			const kw = (this.menuKeyword || '').trim()
			const ids = []
			const walk = (nodes) => {
				;(nodes || []).forEach(n => {
					if (n.meta && n.meta.type === 'button') {
						if (!kw || this.nodeMatch(kw, n)) ids.push(n.id)
					} else if (n.children && n.children.length) {
						walk(n.children)
					}
				})
			}
			walk(this.menu.list)
			return ids
		},
		// 展开/折叠全部
		setTreeExpand(expand) {
			const tree = this.$refs.menuTree
			if (!tree) return
			const walk = (nodes) => {
				;(nodes || []).forEach(node => {
					const n = tree.getNode(node.id)
					if (n) n.expanded = expand
					if (node.children && node.children.length) walk(node.children)
				})
			}
			walk(this.menu.list)
		},
		// 勾选/取消：只作用于当前搜索结果里的按钮（无搜索时为全部按钮）
		setButtons(select) {
			const tree = this.$refs.menuTree
			if (!tree) return
			const target = this.currentVisibleButtonIds()
			// 以当前叶子勾选集合为基准，仅增删目标按钮，父级状态由树自动推导
			const leaves = new Set(tree.getCheckedKeys(true) || [])
			if (select) {
				target.forEach(id => leaves.add(id))
			} else {
				target.forEach(id => leaves.delete(id))
			}
			tree.setCheckedKeys([...leaves], true)
		}
	}
}
</script>

<style scoped>
.menu-perm {
	display: flex;
	flex-direction: column;
	height: 100%;
	min-height: 0;
}
.perm-toolbar {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 8px;
	flex-shrink: 0;
}
.perm-toolbar__btns {
	display: flex;
	align-items: center;
	gap: 6px;
}
.menu-perm__tree {
	flex: 1;
	min-height: 0;
	overflow: auto;
	border: 1px solid #dcdfe6;
	padding: 10px;
	border-radius: 4px;
}
/* 可配数据范围的菜单行：占满整行，下拉靠右对齐，视觉更整齐 */
.menu-node.is-menu {
	display: flex;
	align-items: center;
	width: 100%;
	padding-right: 4px;
}
.menu-node.is-menu .menu-node__label {
	flex: 1;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}
.menu-scope {
	width: 108px;
	margin-left: 8px;
	flex-shrink: 0;
}
.menu-node.is-menu .el-select__wrapper {
	box-shadow: none;
	background: transparent;
}
.menu-node.is-menu .el-select__wrapper:hover {
	background: #f5f7fa;
}
/* 菜单权限树：区分菜单与按钮 */
.menu-node {
	display: inline-flex;
	align-items: center;
	gap: 6px;
}
.menu-node__label {
	font-size: 14px;
}
.menu-node.is-button .menu-node__label {
	color: #b88230;
}
</style>

<!-- 按钮叶子平铺：用 :has() 选中"直接子行是按钮"的节点，flex 自动换行（无需 JS 打 class） -->
<style>
/* 直接子行里出现按钮(.menu-node.is-button)的节点，其子容器改为横向平铺 */
.menu-perm .el-tree-node:has(> .el-tree-node__children > .el-tree-node > .el-tree-node__content .menu-node.is-button) > .el-tree-node__children {
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 10px 30px;
	padding: 10px 18px;
	margin: 8px 0 16px 52px; /* 与父级菜单标题对齐 */
	background: #f7f8fa;
	border-radius: 8px;
	width: auto;
}
.menu-perm .el-tree-node:has(> .el-tree-node__children > .el-tree-node > .el-tree-node__content .menu-node.is-button) > .el-tree-node__children > .el-tree-node {
	display: inline-flex;
	flex: 0 0 auto;
	margin: 0;
}
.menu-perm .el-tree-node:has(> .el-tree-node__children > .el-tree-node > .el-tree-node__content .menu-node.is-button) > .el-tree-node__children > .el-tree-node .el-tree-node__content {
	padding-left: 0 !important;
}
.menu-perm .el-tree-node:has(> .el-tree-node__children > .el-tree-node > .el-tree-node__content .menu-node.is-button) > .el-tree-node__children > .el-tree-node .el-tree-node__expand-icon {
	display: none;
}
.menu-perm .el-tree-node:has(> .el-tree-node__children > .el-tree-node > .el-tree-node__content .menu-node.is-button) > .el-tree-node__children > .el-tree-node .el-tree-node__label {
	white-space: nowrap;
}
</style>
