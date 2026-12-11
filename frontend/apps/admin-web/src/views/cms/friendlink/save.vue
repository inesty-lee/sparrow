<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="80px">
			<el-form-item label="名称" prop="name">
				<el-input v-model="form.name" placeholder="链接名称" clearable></el-input>
			</el-form-item>
			<el-form-item label="URL" prop="url">
				<el-input v-model="form.url" placeholder="https://..." clearable></el-input>
			</el-form-item>
			<el-form-item label="LOGO" prop="logo">
				<el-input v-model="form.logo" placeholder="https://... 可选" clearable></el-input>
			</el-form-item>
			<el-form-item label="描述" prop="description">
				<el-input v-model="form.description" type="textarea" :rows="2" placeholder="可选"></el-input>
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
		name: 'friendlink_save',
		data() {
			return {
				mode: "add",
				titleMap: { add: '新增友链', edit: '编辑友链' },
				visible: false,
				isSaveing: false,
				form: { id: null, name: '', url: '', logo: '', description: '', sortOrder: 0, status: 1 },
				rules: {
					name: [{ required: true, message: '请输入名称' }],
					url: [{ required: true, message: '请输入链接地址' }]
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
				await this.$API.cms.friendlink.save.post(this.form);
				this.isSaveing = false;
				this.visible = false;
				this.$message.success("保存成功")
				this.$emit('success')
			}
		}
	}
</script>
