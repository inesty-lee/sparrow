// 首页演示数据
export const homeDemoData = {
    // 统计数据
    statistics: {
        users: 1234,
        departments: 56,
        pendingTasks: 89,
        systemHealth: '98%'
    },
    
    // 最新动态
    recentActivities: [
        {
            id: 1,
            title: '系统升级完成',
            description: 'V2.1.0 版本已部署上线',
            time: '2小时前',
            type: 'primary'
        },
        {
            id: 2,
            title: '新增用户功能',
            description: '支持多部门切换和权限管理',
            time: '昨天',
            type: 'success'
        },
        {
            id: 3,
            title: '安全更新',
            description: '修复了若干安全漏洞',
            time: '3天前',
            type: 'warning'
        },
        {
            id: 4,
            title: '性能优化',
            description: '数据库查询效率提升30%',
            time: '一周前',
            type: 'info'
        }
    ],
    
    // 系统信息
    systemInfo: {
        version: 'V2.1.0',
        environment: 'Java 17 + Spring Boot 3.5',
        database: 'MySQL 8.0',
        onlineUsers: 24,
        todayVisits: 1567
    },
    
    // 天气信息
    weather: {
        temperature: '22°C',
        status: '晴朗',
        location: '北京',
        humidity: '65%',
        wind: '3级',
        airQuality: '良'
    }
}