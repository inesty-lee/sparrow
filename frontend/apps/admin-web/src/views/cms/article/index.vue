<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'cms:article:add'" type="primary" icon="el-icon-plus" @click="add">新增</el-button>
				<el-button v-auth="'cms:article:delete'" type="danger" plain icon="el-icon-delete" :disabled="selection.length==0" @click="batch_del">删除</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.title" placeholder="文章标题" clearable></el-input>
				<el-select v-model="search.status" placeholder="状态" clearable style="width: 120px;">
						<el-option label="草稿" :value="0"></el-option>
						<el-option label="已发布" :value="1"></el-option>
						<el-option label="已下架" :value="2"></el-option>
						<el-option label="待审批" :value="3"></el-option>
						<el-option label="审批拒绝" :value="4"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="upsearch">搜索</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="封面" width="100">
					<template #default="scope">
						<el-image v-if="scope.row.coverImage" :src="this.$TOOL.file.viewFile(scope.row.coverImage)" style="width: 60px; height: 40px;" fit="cover"></el-image>
						<span v-else>-</span>
					</template>
				</el-table-column>
				<el-table-column label="标题" prop="title" min-width="200"></el-table-column>
				<el-table-column label="作者" prop="author" width="100"></el-table-column>
				<el-table-column label="分类" prop="categoryName" width="120"></el-table-column>
			<el-table-column label="标签" width="150">
					<template #default="scope">
						<el-tag
							v-for="(name, index) in scope.row.tagNames"
							:key="index"
							size="small"
							style="margin-right: 5px;"
						>
							{{ name }}
						</el-tag>
						<span v-if="!scope.row.tagNames || scope.row.tagNames.length === 0">-</span>
					</template>
				</el-table-column>
			<el-table-column label="状态" prop="status" width="180">
					<template #default="scope">
						<el-tag v-if="scope.row.status === 0" type="info">草稿</el-tag>
						<el-tag v-else-if="scope.row.status === 1" type="success">已发布</el-tag>
						<el-tag v-else-if="scope.row.status === 2" type="warning">已下架</el-tag>
						<el-tag v-else-if="scope.row.status === 3" type="primary">待审批</el-tag>
						<el-tag v-else-if="scope.row.status === 4" type="danger">审批拒绝</el-tag>
						<el-tag v-if="scope.row.isTop === 1" type="danger" style="margin-left: 5px;">置顶</el-tag>
						<el-tag v-if="scope.row.isRecommend === 1" type="warning" style="margin-left: 5px;">推荐</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="浏览量" prop="viewCount" width="80"></el-table-column>
				<el-table-column label="点赞数" prop="likeCount" width="80"></el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="260">
					<template #default="scope">
						<el-button v-auth="'cms:article:publish'" v-if="scope.row.status === 0 || scope.row.status === 4" size="small" type="primary" link @click="publish(scope.row)">发布</el-button>
						<el-button v-if="scope.row.status === 3" size="small" type="info" link disabled>审批中</el-button>
						<el-button v-auth="'cms:article:offline'" v-if="scope.row.status === 1" size="small" type="warning" link @click="unpublish(scope.row)">下架</el-button>
						<el-button v-auth="'cms:article:update'" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-button type="primary" size="small" link @click="preview(scope.row)">预览</el-button>
						<el-dropdown>
							<el-button type="primary" link size="small">
								更多 <i class="el-icon-arrow-down el-icon--right"></i>
							</el-button>
							<template #dropdown>
								<el-dropdown-menu>
									<el-dropdown-item v-auth="'cms:article:update'" @click="top(scope.row)" v-if="scope.row.isTop === 0">置顶</el-dropdown-item>
									<el-dropdown-item v-auth="'cms:article:update'" @click="untop(scope.row)" v-if="scope.row.isTop === 1">取消置顶</el-dropdown-item>
									<el-dropdown-item v-auth="'cms:article:update'" @click="recommend(scope.row)" v-if="scope.row.isRecommend === 0">推荐</el-dropdown-item>
									<el-dropdown-item v-auth="'cms:article:update'" @click="unrecommend(scope.row)" v-if="scope.row.isRecommend === 1">取消推荐</el-dropdown-item>
									<el-dropdown-item v-auth="'cms:article:delete'" @click="del(scope.row)">删除</el-dropdown-item>
								</el-dropdown-menu>
							</template>
						</el-dropdown>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSuccess" @closed="dialog.save=false"></save-dialog>

	<!-- 文章预览弹窗 -->
	<el-dialog v-model="dialog.preview" title="文章预览" width="80%" destroy-on-close>
		<div v-if="previewData">
			<h1>{{ previewData.title }}</h1>
			<div class="article-meta">
				<span>作者：{{ previewData.author }}</span>
				<span>发布时间：{{ previewData.publishTime }}</span>
				<span>浏览：{{ previewData.viewCount }}</span>
			</div>
			<div class="article-content" v-html="previewData.content"></div>
		</div>
	</el-dialog>

	<!-- 审批流程选择弹窗 -->
	<el-dialog v-model="dialog.workflow" title="选择审批流程" width="500px" destroy-on-close>
		<el-form label-width="80px">
			<el-form-item label="审批流程">
				<el-select v-model="selectedTemplateId" placeholder="请选择审批流程" style="width: 100%;" clearable>
					<el-option
						v-for="item in templateList"
						:key="item.id"
						:value="item.id"
						:label="item.name"
					>
						<span>{{ item.name }}</span>
						<span style="color: #999; margin-left: 10px; font-size: 12px;">{{ item.description || '' }}</span>
					</el-option>
				</el-select>
			</el-form-item>
			<el-form-item v-if="templateList.length === 0">
				<el-empty description="暂无可用审批流程，请先配置流程模板" :image-size="60" />
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="dialog.workflow = false">取消</el-button>
			<el-button type="primary" :loading="submitLoading" :disabled="!selectedTemplateId" @click="submitApproval">发起审批</el-button>
		</template>
	</el-dialog>
</template>

<script>
import saveDialog from './save'

export default {
		name: 'article_index',
		components: {
			saveDialog
		},
		data() {
			return {
				dialog: {
					save: false,
					preview: false,
					workflow: false
				},
				apiObj: this.$API.cms.article.page,
				selection: [],
				search: {
					title: null,
					status: null
				},
				previewData: null,
				categoryList: [],
				// 审批流程选择相关
				templateList: [],
				selectedTemplateId: null,
				currentArticle: null,
				submitLoading: false
			}
		},
		mounted() {
		},
		methods: {
			// 添加
			add(){
				this.dialog.save = true
				this.$nextTick(() => {
					this.$refs.saveDialog.open()
				})
			},
			// 编辑
			edit(row){
				this.dialog.save = true
				this.$nextTick(() => {
					this.$refs.saveDialog.open('edit').setData(row.id)
				})
			},
			// 预览
			preview(row){
				this.previewData = row
				this.dialog.preview = true
			},
			// 删除
			async del(row){
				await this.$API.cms.article.delete.post(row.id);
				this.$refs.table.refresh()
				this.$message.success("删除成功")
			},
			// 批量删除
			async batch_del(){
				this.$confirm(`确定删除选中的 ${this.selection.length} 项吗？`, '提示', {
					type: 'warning'
				}).then(async () => {
					for (const item of this.selection) {
						await this.$API.cms.article.delete.post(item.id);
					}
					this.$refs.table.refresh()
					this.$message.success("删除成功")
				}).catch(() => {})
			},
			// 发布 - 打开审批流程选择弹窗
			publish(row){
				this.currentArticle = row
				this.selectedTemplateId = null
				this.loadTemplateList()
				this.dialog.workflow = true
			},
			// 加载审批流程模板列表
			async loadTemplateList(){
				try {
					const res = await this.$API.workflow.workflow.template.list.get()
					// 只显示启用的模板
					this.templateList = (res.data || []).filter(item => item.state === 1)
				} catch (e) {
					this.$message.error('加载审批流程失败')
					this.templateList = []
				}
			},
			// 提交审批
			async submitApproval(){
				if (!this.selectedTemplateId) {
					this.$message.warning('请选择审批流程')
					return
				}
				const selectedTemplate = this.templateList.find(t => t.id === this.selectedTemplateId)
				this.submitLoading = true
				try {
					// 调用后端发起审批接口
					await this.$API.cms.article.submitApproval.post({
						articleId: this.currentArticle.id,
						templateId: this.selectedTemplateId,
						bizType: selectedTemplate.bizType,
						title: '文章发布审批：' + this.currentArticle.title
					})
					this.dialog.workflow = false
					this.$refs.table.refresh()
					this.$message.success('审批已发起，请等待审批结果')
				} catch (e) {
					this.$message.error(e.message || '发起审批失败')
				} finally {
					this.submitLoading = false
				}
			},
			// 下架
			async unpublish(row){
				await this.$API.cms.article.updateStatus.post({id: row.id, status: 2});
				this.$refs.table.refresh()
				this.$message.success("下架成功")
			},
			// 置顶
			async top(row){
				await this.$API.cms.article.updateTop.post({id: row.id, isTop: 1});
				this.$refs.table.refresh()
				this.$message.success("置顶成功")
			},
			// 取消置顶
			async untop(row){
				await this.$API.cms.article.updateTop.post({id: row.id, isTop: 0});
				this.$refs.table.refresh()
				this.$message.success("取消置顶成功")
			},
			// 推荐
			async recommend(row){
				await this.$API.cms.article.updateRecommend.post({id: row.id, isRecommend: 1});
				this.$refs.table.refresh()
				this.$message.success("推荐成功")
			},
			// 取消推荐
			async unrecommend(row){
				await this.$API.cms.article.updateRecommend.post({id: row.id, isRecommend: 0});
				this.$refs.table.refresh()
				this.$message.success("取消推荐成功")
			},
			// 表格选择后回调事件
			selectionChange(selection){
				this.selection = selection;
			},
			// 搜索
			upsearch(){
				this.$refs.table.upData(this.search)
			},
			// 本地更新数据
			handleSuccess(){
				this.$refs.table.refresh()
			},
		}
	}
</script>

<style scoped>
.article-meta {
	margin: 20px 0;
	padding: 10px 0;
	border-bottom: 1px solid #eee;
}
.article-meta span {
	margin-right: 20px;
	color: #666;
}
.article-content {
	margin-top: 20px;
	line-height: 1.8;
}

/* 确保富文本内容正确渲染 */
.article-content :deep(*) {
	word-wrap: break-word;
	word-break: break-word;
}

.article-content :deep(p) {
	margin: 1em 0;
}

.article-content :deep(img) {
	max-width: 100%;
	height: auto;
}
</style>
