<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'crm:customer:add'" type="primary" icon="el-icon-plus" @click="add">新增</el-button>
				<el-button v-auth="'crm:customer:delete'" type="danger" plain icon="el-icon-delete" :disabled="selection.length==0" @click="batch_del">删除</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.customerName" placeholder="客户名称" clearable style="width: 150px;"></el-input>
					<el-input v-model="search.mobile" placeholder="手机号" clearable style="width: 120px;"></el-input>
					<el-select v-model="search.level" placeholder="客户级别" clearable style="width: 120px;">
						<el-option label="潜在" :value="1"></el-option>
						<el-option label="意向" :value="2"></el-option>
						<el-option label="成交" :value="3"></el-option>
						<el-option label="忠诚" :value="4"></el-option>
					</el-select>
					<el-select v-model="search.status" placeholder="状态" clearable style="width: 100px;">
						<el-option label="禁用" :value="0"></el-option>
						<el-option label="启用" :value="1"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="upsearch">搜索</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="客户名称" prop="customerName" min-width="150"></el-table-column>
				<el-table-column label="客户编码" prop="customerCode" width="120"></el-table-column>
				<el-table-column label="客户级别" prop="level" width="100">
					<template #default="scope">
						<el-tag v-if="scope.row.level === 1" type="info">潜在</el-tag>
						<el-tag v-else-if="scope.row.level === 2" type="warning">意向</el-tag>
						<el-tag v-else-if="scope.row.level === 3" type="success">成交</el-tag>
						<el-tag v-else-if="scope.row.level === 4" type="primary">忠诚</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="行业" prop="industry" width="100"></el-table-column>
				<el-table-column label="手机号" prop="mobile" width="120"></el-table-column>
				<el-table-column label="负责人" prop="userName" width="100"></el-table-column>
				<el-table-column label="状态" prop="status" width="80">
					<template #default="scope">
						<el-tag v-if="scope.row.status === 0" type="danger">禁用</el-tag>
						<el-tag v-else type="success">启用</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="250">
					<template #default="scope">
						<el-button v-auth="'crm:customer:update'" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-button type="primary" size="small" link @click="viewDetail(scope.row)">详情</el-button>
						<el-button v-auth="'crm:customer:assign'" type="primary" size="small" link @click="assign(scope.row)">分配</el-button>
						<el-dropdown>
							<el-button type="primary" link size="small">
								更多 <i class="el-icon-arrow-down el-icon--right"></i>
							</el-button>
							<template #dropdown>
								<el-dropdown-menu>
									<el-dropdown-item @click="toggleStatus(scope.row)">
										{{ scope.row.status === 0 ? '启用' : '禁用' }}
									</el-dropdown-item>
									<el-dropdown-item v-auth="'crm:customer:delete'" @click="del(scope.row)">删除</el-dropdown-item>
								</el-dropdown-menu>
							</template>
						</el-dropdown>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSuccess" @closed="dialog.save=false"></save-dialog>

	<el-dialog v-model="dialog.detail" title="客户详情" width="900px" destroy-on-close>
		<el-tabs v-if="detailData.id">
			<el-tab-pane label="基本信息">
				<el-descriptions :column="2" border>
					<el-descriptions-item label="客户名称">{{ detailData.customerName }}</el-descriptions-item>
					<el-descriptions-item label="客户编码">{{ detailData.customerCode || '-' }}</el-descriptions-item>
					<el-descriptions-item label="客户级别">
						<el-tag v-if="detailData.level === 1" type="info">潜在</el-tag>
						<el-tag v-else-if="detailData.level === 2" type="warning">意向</el-tag>
						<el-tag v-else-if="detailData.level === 3" type="success">成交</el-tag>
						<el-tag v-else-if="detailData.level === 4" type="primary">忠诚</el-tag>
					</el-descriptions-item>
					<el-descriptions-item label="所属行业">{{ detailData.industry || '-' }}</el-descriptions-item>
					<el-descriptions-item label="客户来源">{{ detailData.source || '-' }}</el-descriptions-item>
					<el-descriptions-item label="负责人">{{ detailData.userName || '-' }}</el-descriptions-item>
					<el-descriptions-item label="手机号">{{ detailData.mobile || '-' }}</el-descriptions-item>
					<el-descriptions-item label="固定电话">{{ detailData.phone || '-' }}</el-descriptions-item>
					<el-descriptions-item label="邮箱">{{ detailData.email || '-' }}</el-descriptions-item>
					<el-descriptions-item label="公司网站" :span="2">{{ detailData.website || '-' }}</el-descriptions-item>
					<el-descriptions-item label="所在地区" :span="2">{{ detailData.province }}{{ detailData.city }}{{ detailData.district }}</el-descriptions-item>
					<el-descriptions-item label="详细地址" :span="2">{{ detailData.address || '-' }}</el-descriptions-item>
					<el-descriptions-item label="客户描述" :span="2">{{ detailData.description || '-' }}</el-descriptions-item>
				</el-descriptions>
			</el-tab-pane>
			<el-tab-pane label="联系人">
				<div class="detail-toolbar">
					<el-button v-auth="'crm:contact:save'" type="primary" size="small" icon="el-icon-plus" @click="addContact">新增联系人</el-button>
				</div>
				<el-table :data="contactList" border size="small">
					<el-table-column prop="contactName" label="姓名" width="100"></el-table-column>
					<el-table-column prop="position" label="职位" width="120"></el-table-column>
					<el-table-column prop="mobile" label="手机号" width="120"></el-table-column>
					<el-table-column prop="email" label="邮箱" width="150"></el-table-column>
					<el-table-column prop="isPrimary" label="主联系人" width="80">
						<template #default="scope">
							<el-tag v-if="scope.row.isPrimary === 1" type="success" size="small">是</el-tag>
							<span v-else>-</span>
						</template>
					</el-table-column>
					<el-table-column prop="remark" label="备注"></el-table-column>
					<el-table-column label="操作" width="120" fixed="right">
						<template #default="scope">
							<el-button v-auth="'crm:contact:save'" type="primary" link size="small" @click="editContact(scope.row)">编辑</el-button>
							<el-button v-auth="'crm:contact:delete'" type="danger" link size="small" @click="delContact(scope.row)">删除</el-button>
						</template>
					</el-table-column>
				</el-table>
			</el-tab-pane>
			<el-tab-pane label="跟进记录">
				<div class="detail-toolbar">
					<el-button v-auth="'crm:record:save'" type="primary" size="small" icon="el-icon-plus" @click="addRecord">新增跟进记录</el-button>
				</div>
				<el-table :data="recordList" border size="small">
					<el-table-column prop="userName" label="跟进人" width="100"></el-table-column>
					<el-table-column prop="recordType" label="跟进方式" width="100">
						<template #default="scope">
							<span v-if="scope.row.recordType === 1">电话</span>
							<span v-else-if="scope.row.recordType === 2">拜访</span>
							<span v-else-if="scope.row.recordType === 3">邮件</span>
							<span v-else-if="scope.row.recordType === 4">微信</span>
							<span v-else>其他</span>
						</template>
					</el-table-column>
					<el-table-column prop="recordContent" label="跟进内容"></el-table-column>
					<el-table-column prop="createTime" label="跟进时间" width="160"></el-table-column>
					<el-table-column label="操作" width="80" fixed="right">
						<template #default="scope">
							<el-button v-auth="'crm:record:delete'" type="danger" link size="small" @click="delRecord(scope.row)">删除</el-button>
						</template>
					</el-table-column>
				</el-table>
			</el-tab-pane>
			<el-tab-pane label="客户标签">
				<div class="detail-toolbar">
					<el-button v-auth="'crm:customer:tag'" type="primary" size="small" icon="el-icon-plus" @click="addTag">添加标签</el-button>
				</div>
				<div class="tag-list">
					<el-tag
						v-for="tag in customerTags"
						:key="tag.id"
						:color="tag.color"
						closable
						@close="removeTag(tag)"
						style="margin-right: 8px; margin-bottom: 8px;"
					>
						{{ tag.tagName }}
					</el-tag>
					<span v-if="customerTags.length === 0" style="color: #999;">暂无标签</span>
				</div>
			</el-tab-pane>
		</el-tabs>
	</el-dialog>

	<el-dialog v-model="dialog.assign" title="分配负责人" width="400px" destroy-on-close>
		<el-form label-width="80px">
			<el-form-item label="客户名称">
				<span>{{ assignForm.customerName }}</span>
			</el-form-item>
			<el-form-item label="选择员工">
				<sc-select
					v-model="assignForm.userId"
					:apiObj="$API.system.user.list"
					placeholder="请选择负责人"
					clearable
					:props="{ value: 'userId', label: 'nickname'}"
				/>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="dialog.assign = false">取消</el-button>
			<el-button type="primary" @click="submitAssign">确认分配</el-button>
		</template>
	</el-dialog>

	<el-dialog v-model="dialog.contact" :title="contactForm.id ? '编辑联系人' : '新增联系人'" width="500px" destroy-on-close>
		<el-form :model="contactForm" ref="contactFormRef" label-width="80px">
			<el-form-item label="姓名" prop="contactName" :rules="[{ required: true, message: '请输入联系人姓名', trigger: 'blur' }]">
				<el-input v-model="contactForm.contactName" placeholder="请输入联系人姓名"></el-input>
			</el-form-item>
			<el-form-item label="职位" prop="position">
				<el-input v-model="contactForm.position" placeholder="请输入职位"></el-input>
			</el-form-item>
			<el-form-item label="手机号" prop="mobile">
				<el-input v-model="contactForm.mobile" placeholder="请输入手机号"></el-input>
			</el-form-item>
			<el-form-item label="固定电话" prop="phone">
				<el-input v-model="contactForm.phone" placeholder="请输入固定电话"></el-input>
			</el-form-item>
			<el-form-item label="邮箱" prop="email">
				<el-input v-model="contactForm.email" placeholder="请输入邮箱"></el-input>
			</el-form-item>
			<el-form-item label="性别" prop="gender">
				<el-radio-group v-model="contactForm.gender">
					<el-radio :label="0">未知</el-radio>
					<el-radio :label="1">男</el-radio>
					<el-radio :label="2">女</el-radio>
				</el-radio-group>
			</el-form-item>
			<el-form-item label="备注" prop="remark">
				<el-input v-model="contactForm.remark" type="textarea" :rows="3" placeholder="请输入备注"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="dialog.contact = false">取消</el-button>
			<el-button type="primary" @click="submitContact">保存</el-button>
		</template>
	</el-dialog>

	<el-dialog v-model="dialog.record" title="新增跟进记录" width="500px" destroy-on-close>
		<el-form :model="recordForm" ref="recordFormRef" label-width="80px">
			<el-form-item label="跟进方式" prop="recordType" :rules="[{ required: true, message: '请选择跟进方式', trigger: 'change' }]">
				<el-select v-model="recordForm.recordType" placeholder="请选择跟进方式" style="width: 100%;">
					<el-option label="电话" :value="1"></el-option>
					<el-option label="拜访" :value="2"></el-option>
					<el-option label="邮件" :value="3"></el-option>
					<el-option label="微信" :value="4"></el-option>
					<el-option label="其他" :value="5"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="跟进内容" prop="recordContent" :rules="[{ required: true, message: '请输入跟进内容', trigger: 'blur' }]">
				<el-input v-model="recordForm.recordContent" type="textarea" :rows="4" placeholder="请输入跟进内容"></el-input>
			</el-form-item>
			<el-form-item label="下次计划" prop="nextPlan">
				<el-input v-model="recordForm.nextPlan" placeholder="请输入下次跟进计划"></el-input>
			</el-form-item>
			<el-form-item label="下次时间" prop="nextTime">
				<el-date-picker v-model="recordForm.nextTime" type="datetime" placeholder="选择下次跟进时间" style="width: 100%;"></el-date-picker>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="dialog.record = false">取消</el-button>
			<el-button type="primary" @click="submitRecord">保存</el-button>
		</template>
	</el-dialog>

	<el-dialog v-model="dialog.tagSelect" title="选择标签" width="400px" destroy-on-close>
		<el-checkbox-group v-model="selectedTagIds">
			<el-checkbox
				v-for="tag in allTags"
				:key="tag.id"
				:label="tag.id"
				style="display: block; margin-bottom: 10px;"
			>
				<el-tag :color="tag.color" size="small">{{ tag.tagName }}</el-tag>
			</el-checkbox>
		</el-checkbox-group>
		<template #footer>
			<el-button @click="dialog.tagSelect = false">取消</el-button>
			<el-button type="primary" @click="submitAddTag">确认添加</el-button>
		</template>
	</el-dialog>
</template>

<script>
import saveDialog from './save'

export default {
	name: 'crm_customer_index',
	components: {
		saveDialog
	},
	data() {
		return {
			dialog: {
				save: false,
				detail: false,
				assign: false,
				contact: false,
				record: false,
				tagSelect: false
			},
			apiObj: this.$API.crm.customer.page,
			selection: [],
			search: {
				customerName: null,
				mobile: null,
				level: null,
				industry: null,
				status: null,
				userId: null
			},
			detailData: {},
			contactList: [],
			recordList: [],
			customerTags: [],
			allTags: [],
			selectedTagIds: [],
			assignForm: {
				customerId: null,
				customerName: '',
				userId: null
			},
			contactForm: {
				customerId: null,
				contactName: '',
				position: '',
				mobile: '',
				phone: '',
				email: '',
				gender: 0,
				remark: '',
				isPrimary: 0,
				sort: 0
			},
			recordForm: {
				customerId: null,
				recordType: 1,
				recordContent: '',
				nextPlan: '',
				nextTime: null
			}
		}
	},
	methods: {
		add(){
			this.dialog.save = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open()
			})
		},
		edit(row){
			this.dialog.save = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open('edit').setData(row.id)
			})
		},
		async viewDetail(row){
			this.detailData = row
			this.dialog.detail = true
			this.loadContactList(row.id)
			this.loadRecordList(row.id)
			this.loadCustomerTags(row.id)
		},
		async del(row){
			await this.$API.crm.customer.delete.post(row.id);
			this.$refs.table.refresh()
			this.$message.success("删除成功")
		},
		async batch_del(){
			this.$confirm(`确定删除选中的 ${this.selection.length} 项吗？`, '提示', {
				type: 'warning'
			}).then(async () => {
				for (const item of this.selection) {
					await this.$API.crm.customer.delete.post(item.id);
				}
				this.$refs.table.refresh()
				this.$message.success("删除成功")
			}).catch(() => {})
		},
		async toggleStatus(row){
			const newStatus = row.status === 0 ? 1 : 0
			row.status = newStatus
			await this.$API.crm.customer.update.post({ id: row.id, status: newStatus })
			this.$refs.table.refresh()
			this.$message.success(newStatus === 1 ? "启用成功" : "禁用成功")
		},
		assign(row){
			this.assignForm = {
				customerId: row.id,
				customerName: row.customerName,
				userId: null
			}
			this.dialog.assign = true
		},
		async submitAssign(){
			if (!this.assignForm.userId) {
				this.$message.warning('请选择负责人')
				return
			}
			const user = await this.$API.system.user.detail.get(this.assignForm.userId)
			await this.$API.crm.customer.assign.post(this.assignForm.customerId, this.assignForm.userId, user.data.nickname)
			this.dialog.assign = false
			this.$refs.table.refresh()
			this.$message.success("分配成功")
		},
		selectionChange(selection){
			this.selection = selection;
		},
		upsearch(){
			this.$refs.table.upData(this.search)
		},
		handleSuccess(){
			this.$refs.table.refresh()
		},
		async loadContactList(customerId){
			const res = await this.$API.crm.contact.list.get(customerId)
			this.contactList = res.data || []
		},
		async loadRecordList(customerId){
			const res = await this.$API.crm.record.list.get(customerId)
			this.recordList = res.data || []
		},
		async loadCustomerTags(customerId){
			const res = await this.$API.crm.tag.listByCustomer.get(customerId)
			this.customerTags = res.data || []
		},
		addContact(){
			this.contactForm = {
				customerId: this.detailData.id,
				contactName: '',
				position: '',
				mobile: '',
				phone: '',
				email: '',
				gender: 0,
				remark: '',
				isPrimary: 0,
				sort: 0
			}
			this.dialog.contact = true
		},
		editContact(row){
			this.contactForm = { ...row }
			this.dialog.contact = true
		},
		async submitContact(){
			const api = this.contactForm.id ? this.$API.crm.contact.update : this.$API.crm.contact.save
			await api.post(this.contactForm)
			this.dialog.contact = false
			this.loadContactList(this.detailData.id)
			this.$message.success("保存成功")
		},
		async delContact(row){
			await this.$confirm('确定删除该联系人吗？', '提示', { type: 'warning' })
			await this.$API.crm.contact.delete.post(row.id)
			this.loadContactList(this.detailData.id)
			this.$message.success("删除成功")
		},
		addRecord(){
			this.recordForm = {
				customerId: this.detailData.id,
				recordType: 1,
				recordContent: '',
				nextPlan: '',
				nextTime: null
			}
			this.dialog.record = true
		},
		async submitRecord(){
			await this.$API.crm.record.save.post(this.recordForm)
			this.dialog.record = false
			this.loadRecordList(this.detailData.id)
			this.$message.success("保存成功")
		},
		async delRecord(row){
			await this.$confirm('确定删除该跟进记录吗？', '提示', { type: 'warning' })
			await this.$API.crm.record.delete.post(row.id)
			this.loadRecordList(this.detailData.id)
			this.$message.success("删除成功")
		},
		async addTag(){
			const res = await this.$API.crm.tag.list.get()
			this.allTags = res.data || []
			this.selectedTagIds = []
			this.dialog.tagSelect = true
		},
		async submitAddTag(){
			for (const tagId of this.selectedTagIds) {
				await this.$API.crm.tag.addCustomerTag.post(this.detailData.id, tagId)
			}
			this.dialog.tagSelect = false
			this.loadCustomerTags(this.detailData.id)
			this.$message.success("添加成功")
		},
		async removeTag(tag){
			await this.$confirm(`确定移除标签"${tag.tagName}"吗？`, '提示', { type: 'warning' })
			await this.$API.crm.tag.removeCustomerTag.post(this.detailData.id, tag.id)
			this.loadCustomerTags(this.detailData.id)
			this.$message.success("移除成功")
		}
	}
}
</script>

<style scoped>
.detail-toolbar {
	margin-bottom: 15px;
}
.tag-list {
	padding: 10px 0;
}
</style>
