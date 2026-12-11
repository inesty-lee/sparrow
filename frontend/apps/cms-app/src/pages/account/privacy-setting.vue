<template>
    <view class="column-layout">
        <view class="scroll-box">
            <view class="box-body bg-white form-vertical">
                <uv-form ref="form" :model="form" :rules="rules" errorType="toast" labelPosition="top"
                    labelWidth="100%">
                    <uv-form-item label="希望简历被谁搜索" prop="canBeSearched" borderBottom>
                        <uni-data-select v-model="form.resumeViewBywho" :localdata="$FILTER.optionsFilter(resumeViewBywhoOption)"></uni-data-select>
                    </uv-form-item>
	                <uv-form-item label="屏蔽单位" prop="shieldCompany" borderBottom>
	                    <uni-data-select v-model="form.searchShieldFlag" :localdata="$FILTER.optionsFilter(searchShieldFlagOption)"></uni-data-select>
	                </uv-form-item>
                    <uv-form-item label="屏蔽单位" prop="shieldCompany" borderBottom>
                        <view class="flex-fill">
                            <view class="text-warning mb-2">被屏蔽的单位将无法搜索到您，多个单位请用逗号分开</view>
                            <uni-easyinput v-model="form.shieldCompanyName" placeholder="请输入单位全称"></uni-easyinput>
	                        <view class="d-flex align-items-center flex-wrap">
		                        <view class="flex-shrink-0 pt-2 pr-2" v-for="(item,index) in shieldCompanyNameArr" :key="item">
			                        <uv-tags type="success" :text="item" icon="close-circle" plain plainFill @click="tagClose(index)" />
		                        </view>
	                        </view>
                        </view>
	                    <view class="pl-3">
		                    <uv-button type="success" size="small" text="添加" @click="addShieldCompanyNames"></uv-button>
	                    </view>
                    </uv-form-item>
                    <uv-form-item label="显示联系方式" prop="displayContact" borderBottom>
                        <uni-data-select v-model="form.contactShowSet" :localdata="$FILTER.optionsFilter(contactShowSetOption)"></uni-data-select>
                    </uv-form-item>
                    <uv-form-item label="建议联系时间" prop="SuggestContactingTime" borderBottom>
                        <uni-data-select v-model="form.contactMeTime" :localdata="$FILTER.optionsFilter(contactMeTimeOption)"></uni-data-select>
                    </uv-form-item>
                    <uv-form-item label="显示简历姓名" prop="displayName" borderBottom>
                        <uni-data-select v-model="form.resumeRealnameShow" :localdata="$FILTER.optionsFilter(resumeRealNameShowOption)"></uni-data-select>
                    </uv-form-item>
	                <uv-form-item label="年薪显示" prop="displayName" borderBottom>
		                <uni-data-select v-model="form.nowSalaryShow" :localdata="$FILTER.optionsFilter(nowSalaryShowOption)"></uni-data-select>
	                </uv-form-item>
                </uv-form>
            </view>
        </view>
        <view class="fixed-box">
            <view class="box-body">
                <uv-button type="primary" text="确定" :loading="loading" @click="handleSubmit"></uv-button>
            </view>
        </view>
    </view>
</template>

<script>
import dict from '@/mixins/dict'
import UvFormItem from "../../uni_modules/uv-form/components/uv-form-item/uv-form-item";

export default {
	    components: {UvFormItem},
	    mixins: [dict],
        data() {
            return {
                loading: false,
	            resumeViewBywhoOption: [
						{value : "resumeViewAll", label : "所有HR都可以搜索到"},
						{value : "resumeViewOnlyJobApply", label : "只有投递过简历的单位可以搜索到"},
						{value : "resumeViewOnlySelf", label : "只有我自己才能看到"},
	            ],
	            searchShieldFlagOption: [
		            {value: 1,  label: "让所有单位都能搜索到我"},
		            {value: 2,  label: "我不希望以下单位搜索到我"},
	            ],
	            contactShowSetOption: [
		            {value: "contactShowAll",  label: "显示全部联系方式"},
		            {value: "contactShowOnlyPhone",  label: "仅显示手机"},
		            {value: "contactShowOnlyEmail",  label: "仅显示邮箱"},
	            ],
	            contactMeTimeOption: [
		            {value: "contactMeAnytime",  label: "随时可以打电话给"},
		            {value: "contactMeMsgFirst",  label: "先发私信给我，我在方便时回复您"},
		            {value: "contactMeTimeDiy",  label: "自定义时间"},
	            ],
	            resumeRealNameShowOption: [
		            {value: 1,  label: "真实姓名"},
		            {value: 2,  label: "先生/女士"},
	            ],
	            nowSalaryShowOption: [
		            {value: 1,  label: "显示"},
		            {value: 2,  label: "隐藏"},
	            ],
                // 验证规则
                rules: {
                    // canBeSearched: {
                    //     required: true,
                    //     message: '请选择希望简历被谁搜索'
                    // }
                },
                // 表单数据
                form: {
	                resumeViewBywho : "",
	                contactMeTime : "",
	                contactShowSet : "",
	                searchShieldFlag : "",
	                shieldCompanyIds : "",
	                shieldCompanyName:"",
	                shieldCompanyNames : "",
	                phonePrivacyFlag : "",
	                resumeRealnameShow : "",
	                nowSalaryShow : "",
                },
	            shieldCompanyNameArr:[],
            }
        },
        onLoad(options) {

        },
        mounted() {
            // 获取字典数据
            // this.getDictDataMap(['YES_NO_TYPE'])
			this.getInfo()
            // #ifdef MP-WEIXIN
            this.$refs['form'].setRules(this.rules);
            // #endif
        },
        methods: {
            // 确定按钮
            handleSubmit() {
                this.$refs['form'].validate().then(async () => {
                    // 通过验证后要做的事情写在这里
                    this.loading = true;
	                let data = this.form;
	                let res = await this.$API.student.info.modifyUserPrivacy.post(data);
                    this.loading = false;
	                if (!res.code) {
                        uni.showToast({icon: 'none',title: '操作成功'});
	                }else{
		                uni.showToast({icon: 'none',title: res.msg});
	                }
                }).catch((error) => {
                    console.log(error)
                })
            },
	        tagClose(index) {
		        this.shieldCompanyNameArr.splice(index,1)
		        this.form.shieldCompanyNames = this.shieldCompanyNameArr.join(",")
		        this.handleSubmit()
	        },
	        addShieldCompanyNames(){
		        this.shieldCompanyNameArr.push(this.form.shieldCompanyName)
		        this.form.shieldCompanyNames = this.shieldCompanyNameArr.join(",")
		        this.handleSubmit()
	        },
	        async getInfo(){
		        let res = await this.$API.student.info.myUserEx.get();
		        if(res.data){
			        this.form = res.data
			        this.shieldCompanyNameArr = this.form.shieldCompanyNames.split(",")
		        }
	        },
        }
    }
</script>

<style scoped lang="scss">

</style>