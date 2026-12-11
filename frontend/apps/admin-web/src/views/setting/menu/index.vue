<template>
	<el-container>
		<el-aside width="300px" v-loading="menuloading">
			<el-container>
				<el-header>
					<el-input placeholder="输入关键字进行过滤" v-model="menuFilterText" clearable></el-input>
				</el-header>
				<el-main class="nopadding">
					<el-tree ref="menu" class="menu" node-key="id" :data="menuList" :props="menuProps" draggable
					         highlight-current :expand-on-click-node="false" check-strictly
					         :filter-node-method="menuFilterNode" @node-click="menuClick" @node-drop="nodeDrop">

						<template #default="{node, data}">
							<span class="custom-tree-node" @dblclick.stop="toggleNode(node)">
								<span class="label">
									{{ node.label }}
								</span>
								<span class="do" @dblclick.stop>
									<el-button v-auth="'system:menu:delete'" type="danger" size="small" plain icon="el-icon-delete" @click="delMenu(data)"></el-button>
									<el-button v-auth="'system:menu:add'" type="success" icon="el-icon-plus" plain size="small"  @click.stop="add(node, data)"></el-button>
								</span>
							</span>
						</template>

					</el-tree>
				</el-main>
				<el-footer style="height:51px;">
					<el-button v-auth="'system:menu:add'" type="primary" size="small" icon="el-icon-plus" style="width:100%" @click="add()">新增菜单</el-button>
<!--					<el-button type="danger" size="small" plain icon="el-icon-delete" @click="delMenu"></el-button>-->
				</el-footer>
			</el-container>
		</el-aside>
		<el-container>
			<el-main class="nopadding" style="padding:20px;" ref="main">
				<save ref="save" :menu="menuList"></save>
			</el-main>
		</el-container>
	</el-container>
</template>

<script>
let newMenuIndex = 1;
import save from './save'

export default {
	name: "settingMenu",
	components: {
		save
	},
	data() {
		return {
			menuloading: false,
			menuList: [],
			menuProps: {
				label: (data) => {
					return data.name
				}
			},
			menuFilterText: ""
		}
	},
	watch: {
		menuFilterText(val) {
			this.$refs.menu.filter(val);
		}
	},
	mounted() {
		this.getMenu();
	},
	methods: {
		//加载树数据
		async getMenu() {
			this.menuloading = true
			let {data: data} = await this.$API.system.menu.tree.get();
			this.menuloading = false
			this.menuList = data;
		},
		//树点击
		menuClick(data, node) {
			let pid = node.level === 1 ? undefined : node.parent.data.id;
			this.$refs.save.setData(data, pid)
			this.$refs.main.$el.scrollTop = 0
		},
		//双击展开/收起
		toggleNode(node) {
			if (!node.childNodes || node.childNodes.length === 0) {
				return
			}
			node.expanded ? node.collapse() : node.expand()
		},
		//树过滤
		menuFilterNode(value, data) {
			if (!value) return true;
			let targetText = data.meta.title;
			return targetText.indexOf(value) !== -1;
		},
		//树拖拽
		nodeDrop(draggingNode, dropNode, dropType) {
			this.$refs.save.setData({})
			this.$message(`拖拽对象：${draggingNode.data.meta.title}, 释放对象：${dropNode.data.meta.title}, 释放对象的位置：${dropType}`)
		},
		//增加
		async add(node, data) {
			let newMenuName = "未命名" + newMenuIndex++;
			let newMenuData = {
				parentId: data ? data.id : "",
				name: newMenuName,
				path: "",
				component: "",
				meta: {
					title: newMenuName,
					type: "menu"
				}
			}
			this.menuloading = true
			let res = await this.$API.system.menu.add.post(newMenuData)
			this.menuloading = false
			newMenuData.id = res.data.id

			this.$refs.menu.append(newMenuData, node)
			this.$refs.menu.setCurrentKey(newMenuData.id)
			let pid = node ? node.data.id : ""
			this.$refs.save.setData(newMenuData, pid)
		},
		//删除菜单
		async delMenu(item) {
			let confirm = await this.$confirm('确认删除已选择的菜单吗？', '提示', {
				type: 'warning',
				confirmButtonText: '删除',
				confirmButtonClass: 'el-button--danger'
			}).catch(() => {})
			if (confirm !== 'confirm') {
				return false
			}
			this.menuloading = true
			this.$API.system.menu.delete.post([item.id])
			this.menuloading = false
			this.$refs.save.setData({})
			this.$refs.menu.remove(item)
			this.$message.success("删除成功");
		}
	}
}
</script>

<style scoped>
.menu:deep(.el-tree-node__label) {
	display: flex;
	flex: 1;
	height: 100%;
}

.custom-tree-node {
	display: flex;
	flex: 1;
	align-items: center;
	justify-content: space-between;
	font-size: 14px;
	height: 100%;
	padding-right: 24px;
}

.custom-tree-node .label {
	display: flex;
	align-items: center;;
	height: 100%;
	flex: 1;
}

.custom-tree-node .label .el-tag {
	margin-left: 5px;
}

.custom-tree-node .do {
	display: none;
}

.custom-tree-node .do i {
	margin-left: 5px;
	color: #999;
}

.custom-tree-node .do i:hover {
	color: #333;
}

.custom-tree-node:hover .do {
	display: inline-block;
}
</style>
