<template>
	<el-container>
		<el-header>
			<div class="left-panel">
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.articleId" placeholder="文章ID" clearable style="width: 120px;"></el-input>
					<el-select v-model="search.status" placeholder="状态" clearable style="width: 120px;">
						<el-option label="待审核" :value="0"></el-option>
						<el-option label="已通过" :value="1"></el-option>
						<el-option label="已拒绝" :value="2"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="upsearch">搜索</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="文章ID" prop="articleId" width="80"></el-table-column>
				<el-table-column label="用户" prop="userName" width="120"></el-table-column>
				<el-table-column label="内容" prop="content" min-width="250" show-overflow-tooltip></el-table-column>
				<el-table-column label="状态" width="100">
					<template #default="scope">
						<el-tag v-if="scope.row.status === 0" type="warning">待审核</el-tag>
						<el-tag v-else-if="scope.row.status === 1" type="success">已通过</el-tag>
						<el-tag v-else-if="scope.row.status === 2" type="danger">已拒绝</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="点赞" prop="likeCount" width="70"></el-table-column>
				<el-table-column label="时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="200">
					<template #default="scope">
						<el-button v-auth="'cms:comment:audit'" v-if="scope.row.status === 0" type="success" size="small" link @click="approve(scope.row)">通过</el-button>
						<el-button v-auth="'cms:comment:audit'" v-if="scope.row.status === 0" type="danger" size="small" link @click="reject(scope.row)">拒绝</el-button>
						<el-button v-auth="'cms:comment:audit'" v-if="scope.row.status === 2" type="success" size="small" link @click="approve(scope.row)">重新通过</el-button>
						<el-button v-auth="'cms:comment:delete'" type="danger" size="small" link @click="del(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>
</template>

<script>
	export default {
		name: 'comment_index',
		data() {
			return {
				apiObj: this.$API.cms.comment.page,
				selection: [],
				search: {
					articleId: null,
					status: null
				}
			}
		},
		methods: {
			async approve(row){
				await this.$API.cms.comment.approve.post(row.id);
				this.$refs.table.refresh()
				this.$message.success("审核通过")
			},
			async reject(row){
				await this.$API.cms.comment.reject.post(row.id);
				this.$refs.table.refresh()
				this.$message.success("已拒绝")
			},
			async del(row){
				await this.$API.cms.comment.del.post(row.id);
				this.$refs.table.refresh()
				this.$message.success("删除成功")
			},
			selectionChange(selection){
				this.selection = selection;
			},
			upsearch(){
				this.$refs.table.upData(this.search)
			}
		}
	}
</script>
