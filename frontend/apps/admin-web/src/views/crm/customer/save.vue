<template>
	<sc-dialog :title="titleMap[mode]" v-model="visible" :width="800" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="right">
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="客户名称" prop="customerName">
						<el-input v-model="form.customerName" placeholder="请输入客户名称" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="客户编码" prop="customerCode">
						<el-input v-model="form.customerCode" placeholder="请输入客户编码" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="客户级别" prop="level">
						<el-select v-model="form.level" placeholder="请选择客户级别" style="width: 100%;" clearable>
							<el-option label="潜在" :value="1"></el-option>
							<el-option label="意向" :value="2"></el-option>
							<el-option label="成交" :value="3"></el-option>
							<el-option label="忠诚" :value="4"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="所属行业" prop="industry">
						<el-input v-model="form.industry" placeholder="请输入所属行业" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="客户来源" prop="source">
						<el-select v-model="form.source" placeholder="请选择客户来源" style="width: 100%;" clearable>
							<el-option label="电话营销" value="电话营销"></el-option>
							<el-option label="网络推广" value="网络推广"></el-option>
							<el-option label="客户介绍" value="客户介绍"></el-option>
							<el-option label="合作伙伴" value="合作伙伴"></el-option>
							<el-option label="其他" value="其他"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="客户状态" prop="status">
						<el-radio-group v-model="form.status">
							<el-radio :label="1">启用</el-radio>
							<el-radio :label="0">禁用</el-radio>
						</el-radio-group>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="手机号" prop="mobile">
						<el-input v-model="form.mobile" placeholder="请输入手机号" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="固定电话" prop="phone">
						<el-input v-model="form.phone" placeholder="请输入固定电话" clearable></el-input>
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
					<el-form-item label="公司网站" prop="website">
						<el-input v-model="form.website" placeholder="请输入公司网站" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="所在地区" prop="region">
				<el-cascader
					v-model="form.region"
					:options="regionOptions"
					placeholder="请选择省市区"
					clearable
					style="width: 400px;"
					@change="handleRegionChange"
				></el-cascader>
			</el-form-item>
			<el-form-item label="详细地址" prop="address">
				<el-input v-model="form.address" placeholder="请输入详细地址" clearable></el-input>
			</el-form-item>
			<el-form-item label="客户描述" prop="description">
				<el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入客户描述" clearable></el-input>
			</el-form-item>
			<el-form-item label="排序" prop="sort">
				<el-input-number v-model="form.sort" :min="0" controls-position="right"></el-input-number>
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
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增客户',
				edit: '编辑客户'
			},
			visible: false,
			isSaving: false,
			form: {
				id: null,
				customerName: '',
				customerCode: '',
				industry: '',
				level: 1,
				source: '',
				mobile: '',
				phone: '',
				email: '',
				website: '',
				address: '',
				province: '',
				city: '',
				district: '',
				region: [],
				description: '',
				status: 1,
				sort: 0
			},
			rules: {
				customerName: [
					{required: true, message: '请输入客户名称', trigger: 'blur'}
				]
			},
			regionOptions: [
				{value: '北京市', label: '北京市', children: [
					{value: '市辖区', label: '市辖区', children: [
						{value: '东城区', label: '东城区'}, {value: '西城区', label: '西城区'},
						{value: '朝阳区', label: '朝阳区'}, {value: '丰台区', label: '丰台区'},
						{value: '海淀区', label: '海淀区'}
					]}
				]},
				{value: '上海市', label: '上海市', children: [
					{value: '市辖区', label: '市辖区', children: [
						{value: '黄浦区', label: '黄浦区'}, {value: '徐汇区', label: '徐汇区'},
						{value: '长宁区', label: '长宁区'}, {value: '静安区', label: '静安区'},
						{value: '浦东新区', label: '浦东新区'}
					]}
				]},
				{value: '广东省', label: '广东省', children: [
					{value: '广州市', label: '广州市', children: [
						{value: '天河区', label: '天河区'}, {value: '越秀区', label: '越秀区'},
						{value: '白云区', label: '白云区'}, {value: '番禺区', label: '番禺区'}
					]},
					{value: '深圳市', label: '深圳市', children: [
						{value: '福田区', label: '福田区'}, {value: '南山区', label: '南山区'},
						{value: '宝安区', label: '宝安区'}, {value: '龙岗区', label: '龙岗区'}
					]}
				]}
			]
		}
	},
	methods: {
		open(mode='add'){
			this.mode = mode;
			this.visible = true;
			if (mode === 'add') {
				this.form = {
					id: null,
					customerName: '',
					customerCode: '',
					industry: '',
					level: 1,
					source: '',
					mobile: '',
					phone: '',
					email: '',
					website: '',
					address: '',
					province: '',
					city: '',
					district: '',
					region: [],
					description: '',
					status: 1,
					sort: 0
				}
			}
			return this;
		},
		handleRegionChange(value) {
			if (value && value.length >= 3) {
				this.form.province = value[0]
				this.form.city = value[1]
				this.form.district = value[2]
			}
		},
		submit(){
			this.$refs.dialogForm.validate(async (valid) => {
				if (valid) {
					this.isSaving = true;
					try {
						const submitData = { ...this.form }
						delete submitData.region
						if (this.mode === 'add') {
							await this.$API.crm.customer.save.post(submitData);
						} else {
							await this.$API.crm.customer.update.post(submitData);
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
			const res = await this.$API.crm.customer.detail.get(id);
			const data = res.data;
			this.form.id = data.id
			this.form.customerName = data.customerName
			this.form.customerCode = data.customerCode
			this.form.industry = data.industry
			this.form.level = data.level
			this.form.source = data.source
			this.form.mobile = data.mobile
			this.form.phone = data.phone
			this.form.email = data.email
			this.form.website = data.website
			this.form.address = data.address
			this.form.province = data.province
			this.form.city = data.city
			this.form.district = data.district
			if (data.province && data.city && data.district) {
				this.form.region = [data.province, data.city, data.district]
			}
			this.form.description = data.description
			this.form.status = data.status
			this.form.sort = data.sort || 0
		},
	}
}
</script>
