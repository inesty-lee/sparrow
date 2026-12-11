<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" destroy-on-close @closed="$emit('closed')" width="70%">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px">
			<el-form-item label="标题" prop="title">
				<el-input v-model="form.title" placeholder="页面标题" clearable></el-input>
			</el-form-item>
			<el-form-item label="URL别名" prop="slug">
				<el-input v-model="form.slug" placeholder="about、contact 等用作URL标识" clearable></el-input>
			</el-form-item>
			<el-form-item label="内容" prop="content">
				<sc-editor v-model="form.content" placeholder="页面内容" :height="300"></sc-editor>
			</el-form-item>
			<el-form-item label="SEO标题" prop="seoTitle">
				<el-input v-model="form.seoTitle" placeholder="可选" clearable></el-input>
			</el-form-item>
			<el-form-item label="SEO关键词" prop="seoKeywords">
				<el-input v-model="form.seoKeywords" placeholder="可选，逗号分隔" clearable></el-input>
			</el-form-item>
			<el-form-item label="SEO描述" prop="seoDescription">
				<el-input v-model="form.seoDescription" type="textarea" :rows="2" placeholder="可选"></el-input>
			</el-form-item>
			<el-form-item label="排序" prop="sortOrder">
				<el-input-number v-model="form.sortOrder" :min="0"></el-input-number>
			</el-form-item>
			<el-form-item label="状态" prop="status">
				<el-radio-group v-model="form.status">
					<el-radio :value="1">启用</el-radio>
					<el-radio :value="0">禁用</el-radio>
				</el-radio-group>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="visible=false">取消</el-button>
			<el-button type="primary" :loading="isSaveing" @click="submit()">保存</el-button>
		</template>
	</el-dialog>
</template>

<script>
	export default {
		name: 'page_save',
		data() {
			return {
				mode: "add",
				titleMap: { add: '新增页面', edit: '编辑页面' },
				visible: false,
				isSaveing: false,
				form: { id: null, title: '', slug: '', content: '', seoTitle: '', seoKeywords: '', seoDescription: '', sortOrder: 0, status: 1 },
				rules: {
					title: [{ required: true, message: '请输入标题' }],
					slug: [{ required: true, message: '请输入URL别名' }]
				}
			}
		},
		methods: {
			open(mode='add'){ this.mode = mode; this.visible = true; return this },
			setData(data){ this.form = { ...data }; return this },
			async submit(){
				var valid = await this.$refs.dialogForm.validate().catch(() => {})
				if (!valid) return false;
				this.isSaveing = true;
				await this.$API.cms.page.save.post(this.form);
				this.isSaveing = false;
				this.visible = false;
				this.$message.success("保存成功")
				this.$emit('success')
			}
		}
	}
</script>
