export const dashboard = {
	today: {
		order: 0,
		income: 0,
		user: 0
	},
	trend: {
		order: -1,
		income: 2,
		user: 5
	},
	week: {
		title: {
			text: '近7日访问趋势图',
			//subtext: '每日数据实时更新',
		},
		grid: {
			top: '80px'
		},
		tooltip: {
			trigger: 'axis'
		},
		yAxis: {
			type: 'value'
		},
		xAxis: {
			type: 'category',
			data: ['Mon', 'Tue']
		},
		series: [{
			data: [],
			type: 'bar',
			name: '订单数',
			barWidth: '15px',
		}, {
			data: [],
			type: 'bar',
			name: '成交数',
			barWidth: '15px',
			itemStyle: {normal: {color: '#ff7f50'}}
		}]
	},
	category: {
		title: {
			text: '就业率统计',
			//subtext: '就业率排名前五的学院',
		},
		tooltip: {
			trigger: 'item'
		},
		// legend: {
		// 	top: 'bottom'
		// },
		series: [
			{
				name: '产品类型',
				type: 'pie',
				radius: ['40%', '70%'],
				center: ['50%', '60%'],
				data: [
					{value: 1048, name: '计算机与科学'},
					{value: 735, name: '工商管理'},
					{value: 580, name: '机械与工程'},
					{value: 484, name: '师范教育'},
					{value: 300, name: '食品安全'}
				],
				itemStyle: {
					borderColor: '#fff',
					borderWidth: 1
				},
				label: {
					alignTo: 'edge',
					formatter: '{name|{b}}：{c}',
					minMargin: 5,
					edgeDistance: 10,
					lineHeight: 15,
					rich: {
						time: {
							fontSize: 10,
							color: '#999'
						}
					}
				},
				labelLine: {
					length: 15,
					length2: 0,
					maxSurfaceAngle: 80
				},
			}
		]
	}
}
