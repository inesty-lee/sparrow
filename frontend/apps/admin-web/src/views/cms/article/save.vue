<template>
	<sc-dialog :title="titleMap[mode]" v-model="visible" :width="1200" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" class="article-form" label-position="right">
			<el-form-item label="文章标题" prop="title">
				<el-input v-model="form.title" placeholder="请输入文章标题" clearable></el-input>
			</el-form-item>
			<el-form-item label="文章摘要" prop="summary">
				<el-input v-model="form.summary" type="textarea" :rows="3" placeholder="请输入文章摘要" clearable></el-input>
			</el-form-item>
			<el-form-item label="封面图片" prop="coverImage">
				<sc-upload v-model="form.coverImage" title="上传封面"></sc-upload>
			</el-form-item>
			<el-form-item label="作者" prop="author">
				<el-input v-model="form.author" placeholder="请输入作者姓名" clearable></el-input>
			</el-form-item>
			<el-form-item label="分类" prop="categoryId">
				<sc-select
					style="width: 200px;"
					v-model="form.categoryId"
					:apiObj="$API.cms.category.list"
					:params="{ status: 1 }"
					placeholder="请选择分类"
					clearable
					:props="{ value: 'id', label: 'name'}"
				/>
			</el-form-item>
			<el-form-item label="标签" prop="tagIds">
				<sc-select
					style="width: 200px;"
					v-model="form.tagIds"
					:apiObj="$API.cms.tag.list"
					:params="{ status: 1 }"
					placeholder="请选择标签"
					multiple
					clearable
					:props="{ value: 'id', label: 'name'}"
				/>
			</el-form-item>
			<el-form-item label="文章内容" prop="content">
				<sc-editor v-model="form.content" :height="400" style="width: 100%;"></sc-editor>
			</el-form-item>
			<el-form-item label="SEO标题" prop="seoTitle">
				<el-input v-model="form.seoTitle" placeholder="SEO标题，用于搜索引擎优化" clearable></el-input>
			</el-form-item>
			<el-form-item label="SEO关键词" prop="seoKeywords">
				<el-input v-model="form.seoKeywords" placeholder="SEO关键词，多个关键词用逗号分隔" clearable></el-input>
			</el-form-item>
			<el-form-item label="SEO描述" prop="seoDescription">
				<el-input v-model="form.seoDescription" type="textarea" :rows="3" placeholder="SEO描述，用于搜索引擎优化" clearable></el-input>
			</el-form-item>
			<el-form-item label="排序" prop="sortOrder">
				<el-input-number v-model="form.sortOrder" :min="0" controls-position="right"></el-input-number>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="visible=false">取 消</el-button>
			<el-button type="primary" @click="submit" :loading="isSaveing">保 存</el-button>
			<el-button v-if="mode==='add'" type="success" @click="submitAndPublish" :loading="isSaveing">保存并发布</el-button>
		</template>
	</sc-dialog>
</template>

<script>
import scEditor from '@/components/scEditor'
import scUpload from '@/components/scUpload'

export default {
		components: {
			scEditor,
			scUpload
		},
		emits: ['success', 'closed'],
		data() {
			return {
				mode: "add",
				titleMap: {
					add: '新增文章',
					edit: '编辑文章'
				},
				visible: false,
				isSaveing: false,
				form: {
					id: null,
					title: "",
					summary: "",
					content: "",
					coverImage: "",
					author: "",
					categoryId: null,
					tagIds: [],
					sortOrder: 0,
					seoTitle: "",
					seoKeywords: "",
					seoDescription: ""
				},
				rules: {
					title: [
						{required: true, message: '请输入文章标题', trigger: 'blur'}
					],
					content: [
						{required: true, message: '请输入文章内容', trigger: 'blur'}
					],
					author: [
						{required: true, message: '请输入作者姓名', trigger: 'blur'}
					]
				},
				categoryList: [],
				tagList: []
			}
		},
		methods: {
			// 显示
			open(mode='add'){
				console.log('打开文章编辑窗口，模式:', mode); // 调试信息
				this.mode = mode;
				this.visible = true;
				// 清空表单内容，避免编辑器显示旧内容
				if (mode === 'add') {
					this.form.content = ''
				}
				return this;
			},
			// 表单提交
			submit(){
				this.$refs.dialogForm.validate(async (valid) => {
					if (valid) {
						this.isSaveing = true;
						try {
							if(this.mode === 'add'){
								await this.$API.cms.article.save.post(this.form);
							}else{
								await this.$API.cms.article.update.post(this.form);
							}
							this.$emit('success', this.form, this.mode)
							this.visible = false;
							this.$message.success("操作成功")
						} catch (error) {
							console.error('保存失败:', error);
							this.$message.error("保存失败: " + (error.message || '未知错误'));
						} finally {
							this.isSaveing = false;
						}
					}
				})
			},
			// 保存并发布
			async submitAndPublish(){
				this.$refs.dialogForm.validate(async (valid) => {
					if (valid) {
						this.isSaveing = true;
						try {
							// 先保存文章
							let res = await this.$API.cms.article.save.post(this.form);
							if(res.success){
								// 保存成功后立即发布
								let publishRes = await this.$API.cms.article.updateStatus.post({id: res.data, status: 1});
								if(publishRes.success){
									this.$emit('success', this.form, this.mode)
									this.visible = false;
									this.$message.success("保存并发布成功")
								}else{
									this.$alert(publishRes.message, "提示", {type: 'error'})
								}
							}else{
								this.$alert(res.message, "提示", {type: 'error'})
							}
						} catch (error) {
							console.error('保存失败:', error);
							this.$message.error("保存失败: " + (error.message || '未知错误'));
						} finally {
							this.isSaveing = false;
						}
					}
				})
			},
			// 表单注入数据
			async setData(id){
				const res = await this.$API.cms.article.detail.get(id);
				const data = res.data;
				this.form.id = data.id
				this.form.title = data.title
				this.form.summary = data.summary
				// 延迟设置富文本内容，确保编辑器已初始化
				this.$nextTick(() => {
					this.form.content = data.content || ''
				})
				this.form.coverImage = data.coverImage
				this.form.author = data.author
				this.form.categoryId = data.categoryId || null
				// 标签ID数组直接从VO获取
				this.form.tagIds = data.tagIds || []
				this.form.sortOrder = data.sortOrder
				this.form.seoTitle = data.seoTitle
				this.form.seoKeywords = data.seoKeywords
				this.form.seoDescription = data.seoDescription
			},
		}
	}
</script>

<style scoped>
/* 默认高度自适应，最大600px */
.article-form {
	max-height: 600px;
	overflow-y: auto;
}
</style>

<style>
/* 全屏时最大高度自动填充 */
.el-dialog.is-fullscreen .article-form {
	max-height: calc(100vh - 160px);
}
</style>
