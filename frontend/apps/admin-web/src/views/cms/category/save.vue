<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="600" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="left">
			<el-form-item label="分类名称" prop="name">
				<el-input v-model="form.name" placeholder="请输入分类名称" clearable></el-input>
			</el-form-item>
			<el-form-item label="分类编码" prop="code">
				<el-input v-model="form.code" placeholder="请输入分类编码" clearable :disabled="mode === 'edit'"></el-input>
			</el-form-item>
			<el-form-item label="父级分类" prop="parentId">
				<el-select v-model="form.parentId" placeholder="请选择父级分类" clearable>
					<el-option label="顶级分类" :value="0"></el-option>
					<el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="排序" prop="sortOrder">
				<el-input-number v-model="form.sortOrder" :min="0" controls-position="right"></el-input-number>
			</el-form-item>
			<el-form-item label="图标" prop="icon">
				<el-input v-model="form.icon" placeholder="请输入图标类名" clearable></el-input>
			</el-form-item>
			<el-form-item label="描述" prop="description">
				<el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" clearable></el-input>
			</el-form-item>
			<el-form-item label="状态" prop="status">
				<el-radio-group v-model="form.status">
					<el-radio :label="1">启用</el-radio>
					<el-radio :label="0">禁用</el-radio>
				</el-radio-group>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="visible=false">取 消</el-button>
			<el-button type="primary" @click="submit" :loading="isSaveing">保 存</el-button>
		</template>
	</el-dialog>
</template>

<script>
	export default {
		emits: ['success', 'closed'],
		data() {
			return {
				mode: "add",
				titleMap: {
					add: '新增分类',
					edit: '编辑分类'
				},
				visible: false,
				isSaveing: false,
				form: {
					id: null,
					name: "",
					code: "",
					parentId: 0,
					sortOrder: 0,
					icon: "",
					description: "",
					status: 1
				},
				rules: {
					name: [
						{required: true, message: '请输入分类名称', trigger: 'blur'}
					],
					code: [
						{required: true, message: '请输入分类编码', trigger: 'blur'}
					],
					parentId: [
						{required: true, message: '请选择父级分类', trigger: 'change'}
					]
				},
				categoryList: []
			}
		},
		mounted() {
			this.getCategoryList()
		},
		methods: {
			// 显示
			open(mode='add'){
				this.mode = mode;
				this.visible = true;
				if (mode === 'add') {
					this.form = {
						id: null,
						name: "",
						code: "",
						parentId: 0,
						sortOrder: 0,
						icon: "",
						description: "",
						status: 1
					}
				}
				return this;
			},
			// 表单提交
			submit(){
				this.$refs.dialogForm.validate(async (valid) => {
					if (valid) {
						this.isSaveing = true;
						if(this.mode === 'add'){
							await this.$API.cms.category.save.post(this.form);
						}else{
							await this.$API.cms.category.update.post(this.form);
						}
						this.isSaveing = false;
						this.$emit('success', this.form, this.mode)
						this.visible = false;
						this.$message.success("操作成功")
					}
				})
			},
			// 获取分类列表（排除当前编辑的分类）
			async getCategoryList(){
				const res = await this.$API.cms.category.list.get();
				this.categoryList = res.data.filter(item => item.id !== this.form.id);
			},
			// 表单注入数据
			setData(data){
				this.form.id = data.id
				this.form.name = data.name
				this.form.code = data.code
				this.form.parentId = data.parentId || 0
				this.form.sortOrder = data.sortOrder || 0
				this.form.icon = data.icon || ""
				this.form.description = data.description || ""
				this.form.status = data.status
				// 重新获取分类列表
				this.getCategoryList()
			}
		}
	}
</script>

<style>
</style>
