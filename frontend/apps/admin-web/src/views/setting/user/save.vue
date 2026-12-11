<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" width="650px" :close-on-click-modal="false" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" :disabled="mode === 'show'" ref="formRef" label-width="100px" label-position="right">
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="用户名" prop="username">
						<el-input v-model="form.username" placeholder="请输入用户名" :disabled="mode === 'edit'" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12" v-if="mode === 'add'">
					<el-form-item label="密码" prop="password">
						<el-input v-model="form.password" type="password" placeholder="请输入密码" show-password clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="账号类型" prop="userCategory">
						<el-radio-group v-model="form.userCategory">
							<el-radio label="B">B端账号</el-radio>
							<el-radio label="PLATFORM">平台账号</el-radio>
						</el-radio-group>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="昵称" prop="nickname">
						<el-input v-model="form.nickname" placeholder="请输入昵称" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="真实姓名" prop="realName">
						<el-input v-model="form.realName" placeholder="请输入真实姓名" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="手机号" prop="phone">
						<el-input v-model="form.phone" placeholder="请输入手机号" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="邮箱" prop="email">
						<el-input v-model="form.email" placeholder="请输入邮箱" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="24">
					<el-form-item label="所属部门" prop="deptIds">
						<el-tree-select
							v-model="form.deptIds"
							:data="deptTreeData"
							:props="{ label: 'deptName', children: 'children' }"
							node-key="id"
							value-key="id"
							placeholder="请选择部门"
							multiple
							check-strictly
							clearable
							filterable
							collapse-tags
							collapse-tags-tooltip
							style="width: 100%;"
						/>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="24">
					<el-form-item label="岗位" prop="postIds">
						<el-select v-model="form.postIds" multiple placeholder="请选择岗位" style="width: 100%;" clearable collapse-tags collapse-tags-tooltip>
							<el-option v-for="post in postList" :key="post.id" :label="post.postName" :value="post.id"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="状态" prop="state">
						<el-radio-group v-model="form.state">
							<el-radio :label="1">正常</el-radio>
							<el-radio :label="0">禁用</el-radio>
						</el-radio-group>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="24">
					<el-form-item label="角色" prop="roleIds">
						<el-select v-model="form.roleIds" multiple placeholder="请选择角色" style="width: 100%;" clearable>
							<el-option v-for="role in roleList" :key="role.id" :label="role.roleName" :value="role.id"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="24">
					<el-form-item label="头像" prop="avatar">
						<sc-upload v-model="form.avatar" title="上传头像"></sc-upload>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="24">
					<el-form-item label="备注" prop="remark">
						<el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
		</el-form>
		<template #footer>
			<el-button @click="visible = false">取 消</el-button>
			<el-button v-if="mode !== 'show'" type="primary" :loading="isSaving" @click="submit">保 存</el-button>
		</template>
	</el-dialog>
</template>

<script>
import formMix from "@/mixins/formMix"

export default {
	name: 'UserSaveDialog',
	mixins: [formMix],
	emits: ['success', 'closed'],
	data() {
		// 自定义验证器 - 手机号
		const validatePhone = (rule, value, callback) => {
			if (value && !/^1[3-9]\d{9}$/.test(value)) {
				callback(new Error('手机号格式不正确'))
			} else {
				callback()
			}
		}
		// 自定义验证器 - 邮箱
		const validateEmail = (rule, value, callback) => {
			if (value && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
				callback(new Error('邮箱格式不正确'))
			} else {
				callback()
			}
		}
		return {
			form: {
				id: null,
				username: '',
				password: '',
				nickname: '',
				realName: '',
				phone: '',
				email: '',
				avatar: '',
				userCategory: 'B',
				deptIds: [],
				postIds: [],
				state: 1,
				roleIds: [],
				remark: ''
			},
			rules: {
				username: [
					{ required: true, message: '请输入用户名', trigger: 'blur' },
					{ min: 2, max: 30, message: '用户名长度必须在2-30个字符之间', trigger: 'blur' }
				],
				password: [
					{ required: true, message: '请输入密码', trigger: 'blur' },
					{ min: 8, max: 32, message: '密码长度必须在8-32个字符之间', trigger: 'blur' },
					{ pattern: /^(?=.*[A-Za-z])(?=.*\d)\S{8,32}$/, message: '密码需同时包含字母和数字', trigger: 'blur' }
				],
				phone: [
					{ validator: validatePhone, trigger: 'blur' }
				],
				email: [
					{ validator: validateEmail, trigger: 'blur' }
				]
			},
			roleList: [],
			postList: [],
			deptTreeData: []
		}
	},
	mounted() {
		this.getRoleList()
		this.getDeptTree()
		this.getPostList()
	},
	methods: {
		// 获取部门树
		async getDeptTree() {
			try {
				let res = await this.$API.system.dept.tree.get()
				if (res.code === 200) {
					this.deptTreeData = res.data || []
				}
			} catch (e) {
				console.error('获取部门树失败', e)
			}
		},
		// 获取角色列表
		async getRoleList() {
			try {
				let res = await this.$API.system.role.list.get()
				if (res.code === 200) {
					this.roleList = res.data || []
				}
			} catch (e) {
				console.error('获取角色列表失败', e)
			}
		},
		// 获取岗位列表
		async getPostList() {
			try {
				let res = await this.$API.system.post.list.get()
				if (res.code === 200) {
					this.postList = res.data || []
				}
			} catch (e) {
				console.error('获取岗位列表失败', e)
			}
		},
		// 表单提交
		submit() {
			this.$refs.formRef.validate(async (valid) => {
				if (!valid) return false
				this.isSaving = true
				try {
					let res
					if (this.mode === 'add') {
						res = await this.$API.system.user.save.post(this.form)
					} else {
						res = await this.$API.system.user.update.post(this.form)
					}
					this.isSaving = false
					if (res.code === 200) {
						this.$emit('success', this.form, this.mode)
						this.visible = false
						this.$message.success(this.mode === 'add' ? '添加成功' : '更新成功')
					} else {
						this.$message.error(res.message || '操作失败')
					}
				} catch (e) {
					this.isSaving = false
				}
			})
		},
		// 注入数据
		setData(data) {
			// 获取用户详情
			this.getUserDetail(data.id)
		},
		// 获取用户详情
		async getUserDetail(id) {
			try {
				let res = await this.$API.system.user.detail.get(id)
				if (res.code === 200 && res.data) {
					const data = res.data
					this.form = {
						id: data.id,
						username: data.username,
						password: '',
						nickname: data.nickname,
						realName: data.realName,
						phone: data.phone,
						email: data.email,
						avatar: data.avatar,
						userCategory: data.userCategory || 'B',
						deptIds: data.deptIds || [],
						postIds: data.postIds || [],
						state: data.state,
						roleIds: data.roleIds || [],
						remark: data.remark
					}
				}
			} catch (e) {
				console.error('获取用户详情失败', e)
			}
		}
	}
}
</script>

<style scoped>
</style>
