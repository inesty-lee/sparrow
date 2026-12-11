<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="600" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="left">
			<el-form-item label="标签名称" prop="name">
				<el-input v-model="form.name" placeholder="请输入标签名称" clearable></el-input>
			</el-form-item>
			<el-form-item label="标签编码" prop="code">
				<el-input v-model="form.code" placeholder="请输入标签编码" clearable :disabled="mode === 'edit'"></el-input>
			</el-form-item>
			<el-form-item label="标签颜色" prop="color">
				<el-color-picker v-model="form.color" show-alpha></el-color-picker>
				<span class="ml-2">{{ form.color || '默认颜色' }}</span>
			</el-form-item>
			<el-form-item label="排序" prop="sortOrder">
				<el-input-number v-model="form.sortOrder" :min="0" controls-position="right"></el-input-number>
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
					add: '新增标签',
					edit: '编辑标签'
				},
				visible: false,
				isSaveing: false,
				form: {
					id: null,
					name: "",
					code: "",
					color: "",
					sortOrder: 0,
					description: "",
					status: 1
				},
				rules: {
					name: [
						{required: true, message: '请输入标签名称', trigger: 'blur'}
					],
					code: [
						{required: true, message: '请输入标签编码', trigger: 'blur'}
					]
				}
			}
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
						color: "",
						sortOrder: 0,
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
							await this.$API.cms.tag.save.post(this.form);
						}else{
							await this.$API.cms.tag.update.post(this.form);
						}
						this.isSaveing = false;
						this.$emit('success', this.form, this.mode)
						this.visible = false;
						this.$message.success("操作成功")
					}
				})
			},
			// 表单注入数据
			setData(data){
				this.form.id = data.id
				this.form.name = data.name
				this.form.code = data.code
				this.form.color = data.color || ""
				this.form.sortOrder = data.sortOrder || 0
				this.form.description = data.description || ""
				this.form.status = data.status
			}
		}
	}
</script>

<style scoped>
.ml-2 {
	margin-left: 8px;
	color: #666;
}
</style>
