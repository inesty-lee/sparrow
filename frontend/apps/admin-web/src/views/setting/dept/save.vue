<template>
	<el-dialog
		v-model="visible"
		:title="mode === 'add' ? '添加部门' : '编辑部门'"
		width="550px"
		:close-on-click-modal="false"
		@closed="handleClosed"
	>
		<el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
			<el-form-item label="上级部门" prop="parentId">
				<el-cascader
					v-model="form.parentId"
					:options="deptTree"
					:props="{ value: 'id', label: 'deptName', checkStrictly: true, emitPath: false }"
					placeholder="请选择上级部门"
					clearable
					style="width: 100%"
				/>
			</el-form-item>

			<el-form-item label="部门名称" prop="deptName">
				<el-input v-model="form.deptName" placeholder="请输入部门名称" clearable />
			</el-form-item>

			<el-form-item label="部门简称" prop="deptShortName">
				<el-input v-model="form.deptShortName" placeholder="请输入部门简称" clearable />
			</el-form-item>

			<el-form-item label="部门编码" prop="deptCode">
				<el-input v-model="form.deptCode" placeholder="请输入部门编码" clearable />
			</el-form-item>

			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="部门类型" prop="deptType">
						<el-select v-model="form.deptType" placeholder="请选择部门类型" style="width: 100%">
							<el-option :value="1" label="行政"></el-option>
							<el-option :value="2" label="业务"></el-option>
							<el-option :value="3" label="项目"></el-option>
							<el-option :value="4" label="分公司"></el-option>
							<el-option :value="5" label="子公司"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="部门层级" prop="deptLevel">
						<el-select v-model="form.deptLevel" placeholder="请选择部门层级" style="width: 100%">
							<el-option :value="1" label="总部"></el-option>
							<el-option :value="2" label="中心"></el-option>
							<el-option :value="3" label="部门"></el-option>
							<el-option :value="4" label="小组"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
			</el-row>

			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="部门负责人" prop="leaderUserId">
						<el-input
							:model-value="form.leaderName || form.leaderUserId || ''"
							placeholder="请选择负责人"
							readonly
							@click="openLeaderSelect"
						>
							<template #suffix>
								<el-icon class="el-input__icon" style="cursor: pointer" @click="clearLeader">
									<el-icon-close v-if="form.leaderUserId" />
								</el-icon>
							</template>
						</el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="分管领导" prop="chargeUserId">
						<el-input
							:model-value="chargeUserName"
							placeholder="请选择分管领导"
							readonly
							@click="openChargeSelect"
						>
							<template #suffix>
								<el-icon class="el-input__icon" style="cursor: pointer" @click="clearCharge">
									<el-icon-close v-if="form.chargeUserId" />
								</el-icon>
							</template>
						</el-input>
					</el-form-item>
				</el-col>
			</el-row>

			<el-form-item label="联系电话" prop="phone">
				<el-input v-model="form.phone" placeholder="请输入联系电话" clearable />
			</el-form-item>

			<el-form-item label="邮箱" prop="email">
				<el-input v-model="form.email" placeholder="请输入邮箱" clearable />
			</el-form-item>

			<el-form-item label="显示排序" prop="sort">
				<el-input-number v-model="form.sort" :min="0" :max="999" />
			</el-form-item>

			<el-form-item label="状态" prop="status">
				<el-radio-group v-model="form.status">
					<el-radio :label="1">启用</el-radio>
					<el-radio :label="0">禁用</el-radio>
				</el-radio-group>
			</el-form-item>

			<el-form-item label="备注" prop="remark">
				<el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
			</el-form-item>
		</el-form>

		<template #footer>
			<el-button @click="visible = false">取消</el-button>
			<el-button type="primary" @click="handleSubmit" :loading="isSaving">确定</el-button>
		</template>
	</el-dialog>

	<user-select
		v-model="showLeaderSelect"
		title="选择部门负责人"
		:multiple="false"
		:default-ids="form.leaderUserId ? [form.leaderUserId] : []"
		@confirm="handleLeaderConfirm"
	/>

	<user-select
		v-model="showChargeSelect"
		title="选择分管领导"
		:multiple="false"
		:default-ids="form.chargeUserId ? [form.chargeUserId] : []"
		@confirm="handleChargeConfirm"
	/>
</template>

<script>
import formMix from '@/mixins/formMix'
import UserSelect from '@/components/userSelect/index.vue'

export default {
	name: 'DeptSave',
	mixins: [formMix],
	components: { UserSelect },
	emits: ['success', 'closed'],
	data() {
		return {
			deptTree: [],
			showLeaderSelect: false,
			showChargeSelect: false,
			chargeUserName: '',
			form: {
				id: null,
				parentId: 0,
				deptName: '',
				deptShortName: '',
				deptCode: '',
				deptType: 1,
				deptLevel: 3,
				leaderUserId: null,
				leaderName: '',
				chargeUserId: null,
				phone: '',
				email: '',
				sort: 0,
				status: 1,
				remark: ''
			},
			rules: {
				deptName: [
					{ required: true, message: '请输入部门名称', trigger: 'blur' }
				],
				phone: [
					{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
				],
				email: [
					{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
				]
			}
		}
	},
	methods: {
		open(mode = 'add') {
			this.mode = mode
			this.visible = true
			this.loadDeptTree()
			if (mode === 'add') {
				this.resetForm()
			}
			return this
		},

		async loadDeptTree() {
			try {
				const res = await this.$API.system.dept.tree.get()
				this.deptTree = [{ id: 0, deptName: '顶级部门', children: res.data || [] }]
			} catch (e) {
				this.deptTree = [{ id: 0, deptName: '顶级部门' }]
			}
		},

		setData(data) {
			this.$nextTick(() => {
				Object.assign(this.form, {
					id: data.id,
					parentId: data.parentId || 0,
					deptName: data.deptName,
					deptShortName: data.deptShortName,
					deptCode: data.deptCode,
					deptType: data.deptType || 1,
					deptLevel: data.deptLevel || 3,
					leaderUserId: data.leaderUserId,
					leaderName: data.leaderName,
					chargeUserId: data.chargeUserId,
					phone: data.phone,
					email: data.email,
					sort: data.sort,
					status: data.status,
					remark: data.remark
				})
				this.chargeUserName = data.chargeUserName || ''
			})
			return this
		},

		resetForm() {
			this.form = {
				id: null,
				parentId: 0,
				deptName: '',
				deptShortName: '',
				deptCode: '',
				deptType: 1,
				deptLevel: 3,
				leaderUserId: null,
				leaderName: '',
				chargeUserId: null,
				phone: '',
				email: '',
				sort: 0,
				status: 1,
				remark: ''
			}
			this.chargeUserName = ''
			this.$nextTick(() => {
				this.$refs.formRef?.clearValidate()
			})
		},

		openLeaderSelect() {
			this.showLeaderSelect = true
		},

		openChargeSelect() {
			this.showChargeSelect = true
		},

		clearLeader() {
			this.form.leaderUserId = null
			this.form.leaderName = ''
		},

		clearCharge() {
			this.form.chargeUserId = null
			this.chargeUserName = ''
		},

		handleLeaderConfirm(user) {
			if (user) {
				this.form.leaderUserId = user.id
				this.form.leaderName = user.nickname || user.username
			}
		},

		handleChargeConfirm(user) {
			if (user) {
				this.form.chargeUserId = user.id
				this.chargeUserName = user.nickname || user.username
			}
		},

		handleSubmit() {
			this.$refs.formRef.validate(async (valid) => {
				if (valid) {
					this.isSaving = true
					try {
						if (this.mode === 'add') {
							await this.$API.system.dept.save.post(this.form)
						} else {
							await this.$API.system.dept.update.post(this.form)
						}
						this.$message.success(this.mode === 'add' ? '添加成功' : '更新成功')
						this.visible = false
						this.$emit('success', this.form, this.mode)
					} catch (error) {
					} finally {
						this.isSaving = false
					}
				}
			})
		},

		handleClosed() {
			this.resetForm()
			this.$emit('closed')
		}
	}
}
</script>
