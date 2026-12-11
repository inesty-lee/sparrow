
//验证手机号
export function verifyPhone(rule, value, callback) {
	let reg = /^[1][3456789][0-9]{9}$/
	if(!reg.test(value)){
		return callback(new Error('请输入正确的手机号码'))
	}
	callback()
}

export function verifyProbationPeriod(rule,value,callback){
	if(!value){
		callback()
		return
	}
	let reg = /^(0|[1-9]|1[0-2])$/
	if(!reg.test(value)){
		return callback(new Error('请输入0-12之间的整数'))
	}
	callback()
}


export function verifyProbationarySalary(rule, value, callback) {
	if(!value){
		callback()
		return
	}
	if(parseInt(value)<1990){
		return callback(new Error('试用期工资不可少于1990'))
	}
	callback()
}


export function verifyFormalSalary(rule, value, callback) {
	if(parseInt(value)<1990){
		return callback(new Error('试用期工资不可少于1990'))
	}
	callback()
}


//验证邮箱
export function verifyEmail(rule, value, callback) {
	let reg = /^\w+([-+.]\w+)*@\w+([-.]\w+)*\.\w+([-.]\w+)*$/
	if(!reg.test(value)){
		return callback(new Error('请输入正确的电子邮箱'))
	}
	callback()
}

//验证邮箱
export function verifyUser(rule, value, callback) {
	let reg_m = /^\w+([-+.]\w+)*@\w+([-.]\w+)*\.\w+([-.]\w+)*$/
	let reg_p = /^[1][3456789][0-9]{9}$/
	if(!reg_m.test(value) && !reg_p.test(value) ){
		return callback(new Error('请输入注册电话或邮箱'))
	}
	callback()
}


//验证数字
export function verifyNumber(rule, value, callback) {
	let reg = /^(0|[1-9][0-9]*)$/
	if(!reg.test(value)){
		return callback(new Error('请输入数字'))
	}
	callback()
}

//验证价格
export function verifyPrice(rule, value, callback) {
	let reg = /^[0-9]+(.[0-9]{2})?$/
	if(!reg.test(value)){
		return callback(new Error('请输入正确价格数字'))
	}
	callback()
}

export function verifyPassword(rule, value, callback) {
	let reg  = /^(?=.*[a-zA-Z])(?=.*\d|.*[!@#$%^&*()])|(?=.*[a-zA-Z])(?=.*[^a-zA-Z\d])|(?=.*\d)(?=.*[^a-zA-Z\d]).{6,}$/;
	if(!reg.test(value)){
		return callback(new Error('密码必须包含字母、数字、特殊字符中的两种，长度至少为6位'))
	}
	callback()
}

//车牌号码
export function verifyCars(rule, value, callback) {
	let reg = /^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领][A-HJ-NP-Z][A-HJ-NP-Z0-9]{4,5}[A-HJ-NP-Z0-9挂学警港澳]$/
	if(!reg.test(value)){
		return callback(new Error('请输入正确的车牌号码'))
	}
	callback()
}
