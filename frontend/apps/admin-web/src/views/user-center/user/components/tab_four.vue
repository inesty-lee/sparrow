<template>
	<div style="width:800px;padding-left:100px">
	<el-collapse class="mg-t-30" accordion v-model="activeNames" @change="handleChange">
		<el-collapse-item name="1">
			<template #title>
				<h3>我希望简历被谁搜索</h3>
			</template>
			<el-form :model="form" ref="form" label-width="180px">
				<el-form-item label="" prop="title">
					<el-radio-group v-model="form.resumeViewBywho"  style="display: block">
						<div class="flex"><el-radio label="resumeViewAll" :key="1">所有HR都可以搜索到</el-radio></div>
						<div class="flex"><el-radio label="resumeViewOnlyJobApply" :key="2">只有投递过简历的单位可以搜索到</el-radio></div>
						<div class="flex"><el-radio label="resumeViewOnlySelf" :key="3">只有我自己才能看到</el-radio></div>
					</el-radio-group>
				</el-form-item>
				<div class="btns">
					<el-button>取 消</el-button>
					<el-button type="primary" :loading="isSaving" @click="submit()">保 存</el-button>
				</div>
			</el-form>
		</el-collapse-item>
		<el-collapse-item name="2">
			<template #title>
				<div class="flex" style="width: 92%">
					<h3 class="flex-item">单位屏蔽</h3>
				    <div class="fc-link">我不希望以下单位搜索到我 </div>
				</div>
			</template>
			<el-form :model="form" ref="form" label-width="180px">
				<el-form-item label="" prop="title">
					<el-radio-group v-model="form.searchShieldFlag" style="display: block">
						<div class="flex"><el-radio :label="1">让所有单位都能搜索到我 </el-radio></div>
						<div class="flex"><el-radio :label="2">我不希望以下单位搜索到我 </el-radio></div>
					</el-radio-group>
				</el-form-item>
				<el-form-item label="" prop="title">
					<el-input v-model="form.shieldCompanyName" placeholder="请输入单位名称" clearable style="width:300px"></el-input>
					<el-button type="primary" @click="addShieldCompanyNames()">添加</el-button>
				</el-form-item>
				<el-form-item>
					<el-tag :key="tag" v-for="tag in shieldCompanyNameArr" closable :disable-transitions="false" @close="handleClose(tag)"> {{tag}} </el-tag>
				</el-form-item>
				<div class="btns">
					<el-button>取 消</el-button>
					<el-button type="primary" :loading="isSaving" @click="submit()">保 存</el-button>
				</div>
			</el-form>
		</el-collapse-item>
		<el-collapse-item name="3">
			<template #title>
				<h3>联系方式</h3>
			</template>
			<el-form :model="form" ref="form" label-width="180px">
				<el-form-item label="" prop="title">
					<el-radio-group v-model="form.contactShowSet" style="display: block">
						<div class="flex"><el-radio label="contactShowAll">显示全部联系方式</el-radio></div>
						<div class="flex"><el-radio label="contactShowOnlyPhone">仅显示手机 </el-radio></div>
						<div class="flex"><el-radio label="contactShowOnlyEmail">仅显示邮箱 </el-radio></div>
					</el-radio-group>
				</el-form-item>
				<div class="btns">
					<el-button>取 消</el-button>
					<el-button type="primary" :loading="isSaving" @click="submit()">保 存</el-button>
				</div>
			</el-form>
		</el-collapse-item>
		<el-collapse-item name="4">
			<template #title>
				<div class="flex" style="width: 92%">
					<h3 class="flex-item">建议联系时间</h3>
				</div>
			</template>
			<el-form :model="form" ref="form" label-width="180px">
				<el-form-item label="" prop="title">
					<el-radio-group v-model="form.contactMeTime" style="display: block">
						<div class="flex"><el-radio label="contactMeAnytime">随时可以打电话给  </el-radio></div>
						<div class="flex"><el-radio label="contactMeMsgFirst">先发私信给我，我在方便时回复您   </el-radio></div>
						<div class="flex"><el-radio label="contactMeTimeDiy">自定义时间</el-radio></div>
					</el-radio-group>
				</el-form-item>
				<el-form-item label="" prop="title">
					<el-input v-model="form.contactMeTime" placeholder="请输入单位名称" clearable style="width: 500px"></el-input>
				</el-form-item>
				<div class="btns">
					<el-button>取 消</el-button>
					<el-button type="primary" :loading="isSaving" @click="submit()">保 存</el-button>
				</div>
			</el-form>
		</el-collapse-item>
		<el-collapse-item name="5">
			<template #title>
				<div class="flex" style="width: 92%">
					<h3 class="flex-item">简历姓名显示</h3>
					<div class="fc-link">真实姓名</div>
				</div>
			</template>
			<el-form :model="form" ref="form" label-width="180px">
				<el-form-item label="" prop="title">
					<el-radio-group v-model="form.resumeRealNameShow" style="display: block">
						<div class="flex"><el-radio :label="1">真实姓名 </el-radio></div>
						<div class="flex"><el-radio :label="2">先生/女士 </el-radio></div>
					</el-radio-group>
				</el-form-item>

				<div class="btns">
					<el-button>取 消</el-button>
					<el-button type="primary" :loading="isSaving" @click="submit()">保 存</el-button>
				</div>
			</el-form>
		</el-collapse-item>
		<el-collapse-item name="6">
			<template #title>
				<div class="flex" style="width: 92%">
					<h3 class="flex-item">年薪显示</h3>
					<div class="fc-link">显示</div>
				</div>
			</template>
			<el-form :model="form" ref="form" label-width="180px">
				<el-form-item label="" prop="title">
					<el-radio-group v-model="form.nowSalaryShow" style="display: block">
						<div class="flex"><el-radio :label="1">显示</el-radio></div>
						<div class="flex"><el-radio :label="2">隐藏</el-radio></div>
					</el-radio-group>
				</el-form-item>

				<div class="btns">
					<el-button>取 消</el-button>
					<el-button type="primary" :loading="isSaving" @click="submit()">保 存</el-button>
				</div>
			</el-form>
		</el-collapse-item>
	</el-collapse>
	</div>
</template>
<script>
export default {
	data() {
		return {
			isSaving: false,
			activeNames: '1',
			form: {
				resumeViewBywho : "",
				contactMeTime : "",
				contactShowSet : "",
				searchShieldFlag : "",
				shieldCompanyIds : "",
				shieldCompanyName:"",
				shieldCompanyNames : "",
				phonePrivacyFlag : "",
				resumeRealNameShow : "",
				nowSalaryShow : "",
			},
			shieldCompanyNameArr:[],
		}
	},
	mounted() {
		this.getInfo()
	},
	methods: {
		submit() {
			this.$refs.form.validate(async (valid) => {
				if (valid) {
					this.isSaving = true;
					let data = this.form;
					let res = await this.$API.student.info.modifyUserPrivacy.post(data);
					this.isSaving = false;
					if (!res.code) {
						this.$message.success("操作成功")
					} else {
						await this.$alert(res.msg, "提示", {
							type: 'error'
						})
					}
				}
			}).catch((e) => {
				console.log(e)
			})
		},
		setData(data) {
			Object.assign(this.form, data)
		},
		addShieldCompanyNames(){
			this.shieldCompanyNameArr.push(this.form.shieldCompanyName)
			this.form.shieldCompanyNames = this.shieldCompanyNameArr.join(",")
			this.submit()
		},
		handleClose(e){
			this.shieldCompanyNameArr.splice(this.shieldCompanyNameArr.indexOf(e),1)
			this.form.shieldCompanyNames = this.shieldCompanyNameArr.join(",")
			this.submit()
		},
		async getInfo(){
			let res = await this.$API.student.info.myUserEx.get();
			if(res.data){
				this.form = res.data
				this.shieldCompanyNameArr = this.form.shieldCompanyNames.split(",")
			}
		},
		handleChange(){

		}
	}
}
</script>
<style scoped lang="scss">
.tips {
	padding-left: 100px;
	font-size: 14px;
	line-height: 32px;
}

.btns {
	width: 1000px;
	margin: 30px auto;
}
</style>
