<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'wms:product:add'" type="primary" icon="el-icon-plus" @click="add">新增</el-button>
				<el-button v-auth="'wms:product:delete'" type="danger" plain icon="el-icon-delete" :disabled="selection.length==0" @click="batch_del">删除</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.name" placeholder="商品名称" clearable style="width: 150px;"></el-input>
					<el-input v-model="search.code" placeholder="商品编码" clearable style="width: 120px;"></el-input>
					<el-input v-model="search.categoryId" placeholder="分类ID" clearable style="width: 100px;"></el-input>
					<el-select v-model="search.status" placeholder="状态" clearable style="width: 100px;">
						<el-option label="已下架" :value="0"></el-option>
						<el-option label="已上架" :value="1"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="upsearch">搜索</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="商品图片" prop="imageUrl" width="80">
					<template #default="scope">
						<el-image 
							v-if="getProductImage(scope.row)" 
							:src="getProductImage(scope.row)" 
							style="width: 50px; height: 50px; border-radius: 4px;" 
							fit="cover"
							:preview-src-list="[getProductImage(scope.row)]"
						></el-image>
						<span v-else style="color: #ccc;">暂无</span>
					</template>
				</el-table-column>
				<el-table-column label="商品名称" prop="name" min-width="150">
					<template #default="scope">
						<div class="product-name">{{ scope.row.name }}</div>
						<div class="product-desc" v-if="scope.row.description">{{ scope.row.description }}</div>
					</template>
				</el-table-column>
				<el-table-column label="商品编码" prop="code" width="120"></el-table-column>
				<el-table-column label="分类名称" prop="categoryName" width="120"></el-table-column>
				<el-table-column label="单位名称" prop="unitName" width="80"></el-table-column>
				<el-table-column label="规格" prop="spec" width="100"></el-table-column>
				<el-table-column label="销售价格" prop="price" width="100">
					<template #default="scope">
						<span style="color: #f56c6c; font-weight: 600;">¥{{ scope.row.price }}</span>
					</template>
				</el-table-column>
				<el-table-column label="排序" prop="sort" width="70"></el-table-column>
				<el-table-column label="状态" prop="status" width="80">
					<template #default="scope">
						<el-tag v-if="scope.row.status === 0" type="info">已下架</el-tag>
						<el-tag v-else type="success">已上架</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="220">
					<template #default="scope">
						<el-button v-auth="'wms:product:edit'" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-button v-auth="'wms:product:edit'" v-if="scope.row.status === 0" type="success" size="small" link @click="handleOnline(scope.row)">上架</el-button>
						<el-button v-auth="'wms:product:edit'" v-else type="warning" size="small" link @click="handleOffline(scope.row)">下架</el-button>
						<el-button v-auth="'wms:product:delete'" type="danger" size="small" link @click="del(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSuccess" @closed="dialog.save=false"></save-dialog>
</template>

<script>
import saveDialog from './save'

export default {
	name: 'wms_product_index',
	components: {
		saveDialog
	},
	data() {
		return {
			dialog: {
				save: false
			},
			apiObj: this.$API.wms.product.page,
			selection: [],
			search: {
				name: null,
				code: null,
				categoryId: null,
				status: null
			}
		}
	},
	methods: {
		getProductImage(row) {
			if (row.images) {
				const imgs = row.images.split(',')
				if (imgs.length > 0 && imgs[0].trim()) {
					return this.$TOOL.file.viewFile(imgs[0].trim())
				}
			}
			if (row.imageUrl) {
				return this.$TOOL.file.viewFile(row.imageUrl)
			}
			return null
		},
		add(){
			this.dialog.save = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open()
			})
		},
		edit(row){
			this.dialog.save = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open('edit').setData(row.id)
			})
		},
		async del(row){
			await this.$API.wms.product.delete.post(row.id);
			this.$refs.table.refresh()
			this.$message.success("删除成功")
		},
		async batch_del(){
			this.$confirm(`确定删除选中的 ${this.selection.length} 项吗？`, '提示', {
				type: 'warning'
			}).then(async () => {
				for (const item of this.selection) {
					await this.$API.wms.product.delete.post(item.id);
				}
				this.$refs.table.refresh()
				this.$message.success("删除成功")
			}).catch(() => {})
		},
		async handleOnline(row){
			await this.$API.wms.product.online.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("上架成功")
		},
		async handleOffline(row){
			await this.$API.wms.product.offline.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("下架成功")
		},
		selectionChange(selection){
			this.selection = selection;
		},
		upsearch(){
			this.$refs.table.upData(this.search)
		},
		handleSuccess(){
			this.$refs.table.refresh()
		}
	}
}
</script>

<style scoped>
.product-name {
	font-weight: 500;
	color: #303133;
}

.product-desc {
	font-size: 12px;
	color: #909399;
	margin-top: 4px;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
	max-width: 200px;
}
</style>
