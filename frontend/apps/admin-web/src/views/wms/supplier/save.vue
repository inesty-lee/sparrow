<template>
	<sc-dialog :title="titleMap[mode]" v-model="visible" :width="600" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="right">
			<el-form-item label="供应商名称" prop="name">
				<el-input v-model="form.name" placeholder="请输入供应商名称" clearable></el-input>
			</el-form-item>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="供应商编码" prop="code">
						<el-input v-model="form.code" placeholder="请输入供应商编码" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="联系人" prop="contact">
						<el-input v-model="form.contact" placeholder="请输入联系人" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="联系电话" prop="phone">
						<el-input v-model="form.phone" placeholder="请输入联系电话" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="手机" prop="mobile">
						<el-input v-model="form.mobile" placeholder="请输入手机" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="邮箱" prop="email">
						<el-input v-model="form.email" placeholder="请输入邮箱" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="状态" prop="status">
						<el-radio-group v-model="form.status">
							<el-radio :label="1">启用</el-radio>
							<el-radio :label="0">禁用</el-radio>
						</el-radio-group>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="地址" prop="address">
				<el-input v-model="form.address" placeholder="请输入地址" clearable></el-input>
			</el-form-item>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="税号" prop="taxNo">
						<el-input v-model="form.taxNo" placeholder="请输入税号" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="开户银行" prop="bank">
						<el-input v-model="form.bank" placeholder="请输入开户银行" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="银行账号" prop="account">
				<el-input v-model="form.account" placeholder="请输入银行账号" clearable></el-input>
			</el-form-item>
			<el-form-item label="备注" prop="remark">
				<el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" clearable></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="visible=false">取 消</el-button>
			<el-button type="primary" @click="submit" :loading="isSaving">保 存</el-button>
		</template>
	</sc-dialog>
</template>

<script>
export default {
	name: 'wms_supplier_save',
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增供应商',
				edit: '编辑供应商'
			},
			visible: false,
			isSaving: false,
			form: {
				id: null,
				name: '',
				code: '',
				contact: '',
				phone: '',
				mobile: '',
				email: '',
				address: '',
				taxNo: '',
				bank: '',
				account: '',
				status: 1,
				remark: ''
			},
			rules: {
				name: [
					{required: true, message: '请输入供应商名称', trigger: 'blur'}
				]
			}
		}
	},
	methods: {
		open(mode='add'){
			this.mode = mode;
			this.visible = true;
			if (mode === 'add') {
				this.form = {
					id: null,
					name: '',
					code: '',
					contact: '',
					phone: '',
					mobile: '',
					email: '',
					address: '',
					taxNo: '',
					bank: '',
					account: '',
					status: 1,
					remark: ''
				}
			}
			return this;
		},
		submit(){
			this.$refs.dialogForm.validate(async (valid) => {
				if (valid) {
					this.isSaving = true;
					try {
						if (this.mode === 'add') {
							await this.$API.wms.supplier.save.post(this.form);
						} else {
							await this.$API.wms.supplier.update.post(this.form);
						}
						this.$emit('success', this.form, this.mode)
						this.visible = false;
						this.$message.success("操作成功")
					} catch (error) {
						this.$message.error("保存失败: " + (error.message || '未知错误'));
					} finally {
						this.isSaving = false;
					}
				}
			})
		},
		async setData(id){
			const res = await this.$API.wms.supplier.detail.get(id);
			const data = res.data;
			this.form.id = data.id
			this.form.name = data.name
			this.form.code = data.code
			this.form.contact = data.contact
			this.form.phone = data.phone
			this.form.mobile = data.mobile
			this.form.email = data.email
			this.form.address = data.address
			this.form.taxNo = data.taxNo
			this.form.bank = data.bank
			this.form.account = data.account
			this.form.status = data.status
			this.form.remark = data.remark
		}
	}
}
</script>
