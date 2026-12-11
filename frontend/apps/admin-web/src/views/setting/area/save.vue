<template>
	<el-dialog
		v-model="visible"
		:title="mode === 'add' ? '添加区域' : '编辑区域'"
		width="550px"
		:close-on-click-modal="false"
		@closed="handleClosed"
	>
		<el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
			<el-form-item label="上级区域" prop="parentId">
				<el-tree-select
					:key="'parent-tree-' + form.level"
					v-model="form.parentId"
					:data="areaTree"
					:props="parentTreeProps"
					:default-expanded-keys="[-1, 1]"
					check-strictly
					filterable
					placeholder="请选择上级区域"
					clearable
					style="width: 100%"
				/>
			</el-form-item>

			<el-form-item label="区域名称" prop="areaName">
				<el-input v-model="form.areaName" placeholder="请输入区域名称" clearable />
			</el-form-item>

			<el-form-item label="区域编码" prop="areaCode">
				<el-input v-model="form.areaCode" placeholder="请输入区域编码" clearable />
			</el-form-item>

			<el-form-item label="区域级别" prop="level">
				<el-select v-model="form.level" placeholder="请选择区域级别" style="width: 100%" @change="handleLevelChange">
					<el-option :value="0" label="国家"></el-option>
					<el-option :value="1" label="省"></el-option>
					<el-option :value="2" label="市"></el-option>
					<el-option :value="3" label="区县"></el-option>
				</el-select>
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
</template>

<script>
import formMix from '@/mixins/formMix'

export default {
	name: 'AreaSave',
	mixins: [formMix],
	emits: ['success', 'closed'],
	data() {
		return {
			areaTree: [],
			parentMap: {},
			pendingData: null,
			form: {
				id: null,
				parentId: -1,
				areaName: '',
				areaCode: '',
				level: 0,
				sort: 0,
				status: 1,
				remark: ''
			},
			rules: {
				areaName: [
					{ required: true, message: '请输入区域名称', trigger: 'blur' }
				],
				level: [
					{ required: true, message: '请选择区域级别', trigger: 'change' }
				]
			}
		}
	},
	computed: {
		parentTreeProps() {
			return {
				value: 'id',
				label: 'areaName',
				children: 'children',
				disabled: this.isParentDisabled
			}
		}
	},
	methods: {
		open(mode = 'add') {
			this.mode = mode
			this.visible = true
			this.pendingData = null
			this.loadAreaTree().then(() => {
				if (this.pendingData) {
					const data = this.pendingData
					this.pendingData = null
					this.applyData(data)
				} else if (mode === 'add') {
					this.resetForm()
				}
			})
			return this
		},

		async loadAreaTree() {
			try {
				const res = await this.$API.system.area.tree.get()
				this.areaTree = [{ id: -1, parentId: 0, level: -1, areaName: '顶级区域', children: res.data || [] }]
			} catch (e) {
				this.areaTree = [{ id: -1, parentId: 0, level: -1, areaName: '顶级区域' }]
			}
			this.parentMap = this.buildParentMap(this.areaTree)
		},

		buildParentMap(nodes, map = {}) {
			(nodes || []).forEach(node => {
				map[node.id] = node.parentId
				if (node.children && node.children.length) {
					this.buildParentMap(node.children, map)
				}
			})
			return map
		},

		findNode(nodes, id) {
			for (const node of nodes || []) {
				if (node.id === id) {
					return node
				}
				const found = this.findNode(node.children, id)
				if (found) {
					return found
				}
			}
			return null
		},

		setData(data) {
			// 树还没加载完时先缓存，等树就绪后再回填，避免下拉框显示成 id
			if (!this.areaTree.length) {
				this.pendingData = data
				return this
			}
			this.applyData(data)
			return this
		},

		applyData(data) {
			this.$nextTick(() => {
				Object.assign(this.form, {
					id: data.id,
					parentId: data.parentId ? data.parentId : -1,
					areaName: data.areaName,
					areaCode: data.areaCode,
					level: data.level,
					sort: data.sort,
					status: data.status,
					remark: data.remark
				})
			})
		},

		resetForm() {
			this.form = {
				id: null,
				parentId: -1,
				areaName: '',
				areaCode: '',
				level: 0,
				sort: 0,
				status: 1,
				remark: ''
			}
			this.$nextTick(() => {
				this.$refs.formRef?.clearValidate()
			})
		},

		handleLevelChange(level) {
			if (level === 0) {
				this.form.parentId = -1
				return
			}
			if (!this.form.parentId || this.form.parentId === -1) {
				return
			}
			const parent = this.findNode(this.areaTree, this.form.parentId)
			if (!parent || parent.level !== level - 1) {
				this.form.parentId = -1
			}
		},

		/**
		 * 上级区域只能选上一级；自己和自己的后代一律禁用，避免形成环。
		 */
		isParentDisabled(data) {
			const level = this.form.level
			if (data.id === -1) {
				return level !== 0
			}
			if (level === 0) {
				return true
			}
			let cursor = data.id
			let guard = 0
			while (cursor != null && cursor !== 0 && cursor !== -1 && guard++ < 100) {
				if (this.form.id != null && cursor === this.form.id) {
					return true
				}
				cursor = this.parentMap[cursor]
			}
			return data.level !== level - 1
		},

		handleSubmit() {
			this.$refs.formRef.validate(async (valid) => {
				if (valid) {
					this.isSaving = true
					try {
						const payload = {
							...this.form,
							parentId: this.form.parentId === -1 ? 0 : this.form.parentId
						}
						if (this.mode === 'add') {
							await this.$API.system.area.save.post(payload)
						} else {
							await this.$API.system.area.update.post(payload)
						}
						this.$message.success(this.mode === 'add' ? '添加成功' : '更新成功')
						this.visible = false
						this.$emit('success', payload, this.mode)
					} catch (error) {
						// 错误已在拦截器处理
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
