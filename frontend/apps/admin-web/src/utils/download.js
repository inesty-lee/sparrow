import request from "@/utils/request";
import {h} from 'vue'
import {ElNotification} from 'element-plus'

export function downBlobFile(url, query, fileName, onSuccess, onError) {
	request.download(url, query).then(response=> {
		// 处理返回的文件流
		if (response && response.size === 0) {
			//this.$notify.error("内容为空，无法下载");
			ElNotification({
				title: '提示',
				message: h('i', { style: 'color: teal' }, '内容为空，无法下载！'),
			})
			onError();
			return
		}
		let url = window.URL.createObjectURL(response, {
			type: response.type
		});
		let aLink = document.createElement("a");
		aLink.style.display = "none";
		aLink.href = url;
		aLink.setAttribute("download", fileName);
		document.body.appendChild(aLink);
		aLink.click();
		document.body.removeChild(aLink); //下载完成移除元素
		window.URL.revokeObjectURL(url); //释放掉blob对象

		// 调用成功回调
		if (onSuccess) onSuccess();
	})
}

export function downPostFile(url, query, fileName, onSuccess) {
	request.downloadPost(url, query).then(response => {
		// 处理返回的文件流
		if (response && response.size === 0) {
			this.$notify.error("内容为空，无法下载");
			return;
		}
		let url = window.URL.createObjectURL(response, {
			type: response.type
		});
		let aLink = document.createElement("a");
		aLink.style.display = "none";
		aLink.href = url;
		aLink.setAttribute("download", fileName);
		document.body.appendChild(aLink);
		aLink.click();
		document.body.removeChild(aLink); //下载完成移除元素
		window.URL.revokeObjectURL(url); //释放掉blob对象

		// 调用成功回调
		if (onSuccess) onSuccess();
	})
}
