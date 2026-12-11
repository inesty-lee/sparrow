<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="80px">
			<el-form-item label="标题" prop="title">
				<el-input v-model="form.title" placeholder="Banner标题" clearable></el-input>
			</el-form-item>
			<el-form-item label="图片" prop="image">
				<sc-upload v-model="form.image" :apiObj="uploadApiObj" accept="image/*"></sc-upload>
			</el-form-item>
			<el-form-item label="跳转链接" prop="linkUrl">
				<el-input v-model="form.linkUrl" placeholder="https://..." clearable></el-input>
			</el-form-item>
			<el-form-item label="类型" prop="type">
				<el-select v-model="form.type" style="width: 100%;">
					<el-option label="首页" value="home"></el-option>
					<el-option label="移动端" value="mobile"></el-option>
				</el-select>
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
		name: 'banner_save',
		data() {
			return {
				mode: "add",
				titleMap: { add: '新增Banner', edit: '编辑Banner' },
				visible: false,
				isSaveing: false,
				form: {
					id: null,
					title: '',
					image: '',
					linkUrl: '',
					type: 'home',
					sortOrder: 0,
					status: 1
				},
				rules: {
					image: [{ required: true, message: '请上传Banner图片', trigger: 'blur' }]
				},
				uploadApiObj: this.$API.common.upload
			}
		},
		methods: {
			open(mode='add'){
				this.mode = mode;
				this.visible = true;
				return this
			},
			setData(data){
				this.form = { ...data }
				return this
			},
			async submit(){
				var valid = await this.$refs.dialogForm.validate().catch(() => {})
				if (!valid) return false;
				this.isSaveing = true;
				await this.$API.cms.banner.save.post(this.form);
				this.isSaveing = false;
				this.visible = false;
				this.$message.success("保存成功")
				this.$emit('success')
			}
		}
	}
</script>
