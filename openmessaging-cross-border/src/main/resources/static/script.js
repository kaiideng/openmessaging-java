// 页面加载完成后执行
window.addEventListener('DOMContentLoaded', function() {
    // 初始化页面
    initPage();
    
    // 初始化图表
    initCharts();
    
    // 初始化事件监听
    initEventListeners();
    
    // 模拟实时数据更新
    simulateRealTimeData();
});

/**
 * 初始化页面
 */
function initPage() {
    // 设置当前时间
    updateCurrentTime();
    setInterval(updateCurrentTime, 1000);
    
    // 初始化统计数据
    updateStats();
}

/**
 * 更新当前时间
 */
function updateCurrentTime() {
    const now = new Date();
    const timeString = now.toLocaleString('zh-CN');
    
    // 如果有时间显示元素，更新时间
    const timeElement = document.getElementById('currentTime');
    if (timeElement) {
        timeElement.textContent = timeString;
    }
}

/**
 * 更新统计数据
 */
function updateStats() {
    // 模拟统计数据
    const stats = {
        totalMessages: Math.floor(Math.random() * 10000) + 50000,
        compliantMessages: Math.floor(Math.random() * 8000) + 45000,
        exceptionMessages: Math.floor(Math.random() * 500) + 100,
        activeConnections: Math.floor(Math.random() * 5000) + 200000
    };
    
    // 更新统计数据显示
    document.getElementById('totalMessages').textContent = formatNumber(stats.totalMessages);
    document.getElementById('compliantMessages').textContent = formatNumber(stats.compliantMessages);
    document.getElementById('exceptionMessages').textContent = formatNumber(stats.exceptionMessages);
    document.getElementById('activeConnections').textContent = formatNumber(stats.activeConnections);
}

/**
 * 格式化数字为千分位
 */
function formatNumber(num) {
    return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',');
}

/**
 * 初始化图表
 */
function initCharts() {
    // 初始化消息处理统计图表
    initMessageChart();
    
    // 初始化合规率统计图表
    initComplianceChart();
}

/**
 * 初始化消息处理统计图表
 */
function initMessageChart() {
    const ctx = document.getElementById('messageChartCanvas');
    if (!ctx) return;
    
    // 模拟数据
    const labels = ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '24:00'];
    const data = {
        labels: labels,
        datasets: [
            {
                label: '处理消息数',
                data: [1200, 1900, 3000, 5000, 4500, 3000, 2000],
                borderColor: 'rgb(102, 126, 234)',
                backgroundColor: 'rgba(102, 126, 234, 0.1)',
                borderWidth: 2,
                fill: true,
                tension: 0.4
            },
            {
                label: '异常消息数',
                data: [12, 19, 30, 50, 45, 30, 20],
                borderColor: 'rgb(220, 53, 69)',
                backgroundColor: 'rgba(220, 53, 69, 0.1)',
                borderWidth: 2,
                fill: true,
                tension: 0.4
            }
        ]
    };
    
    new Chart(ctx, {
        type: 'line',
        data: data,
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'top',
                },
                tooltip: {
                    mode: 'index',
                    intersect: false,
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    grid: {
                        color: 'rgba(0, 0, 0, 0.05)'
                    }
                },
                x: {
                    grid: {
                        display: false
                    }
                }
            },
            interaction: {
                mode: 'nearest',
                axis: 'x',
                intersect: false
            }
        }
    });
}

/**
 * 初始化合规率统计图表
 */
function initComplianceChart() {
    const ctx = document.getElementById('complianceChartCanvas');
    if (!ctx) return;
    
    // 模拟数据
    const data = {
        labels: ['合规', '不合规', '待校验'],
        datasets: [{
            data: [95, 3, 2],
            backgroundColor: [
                'rgba(40, 167, 69, 0.8)',
                'rgba(220, 53, 69, 0.8)',
                'rgba(255, 193, 7, 0.8)'
            ],
            borderColor: [
                'rgba(40, 167, 69, 1)',
                'rgba(220, 53, 69, 1)',
                'rgba(255, 193, 7, 1)'
            ],
            borderWidth: 2
        }]
    };
    
    new Chart(ctx, {
        type: 'doughnut',
        data: data,
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'bottom',
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const label = context.label || '';
                            const value = context.parsed || 0;
                            return label + ': ' + value + '%';
                        }
                    }
                }
            },
            cutout: '60%'
        }
    });
}

/**
 * 初始化事件监听
 */
function initEventListeners() {
    // 导航菜单点击事件
    document.querySelectorAll('.nav-item').forEach(item => {
        item.addEventListener('click', function() {
            const section = this.dataset.section;
            switchSection(section);
        });
    });
    
    // 时间筛选器点击事件
    document.querySelectorAll('.filter-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            // 移除所有按钮的active类
            document.querySelectorAll('.filter-btn').forEach(b => {
                b.classList.remove('active');
            });
            
            // 添加当前按钮的active类
            this.classList.add('active');
            
            // 更新图表数据
            updateChartsByTimeRange(this.textContent);
        });
    });
    
    // 搜索按钮点击事件
    const searchBtn = document.querySelector('.search-btn');
    if (searchBtn) {
        searchBtn.addEventListener('click', performSearch);
    }
    
    // 搜索输入框回车键事件
    const searchInput = document.querySelector('.search-input');
    if (searchInput) {
        searchInput.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                performSearch();
            }
        });
    }
    
    // 快速操作按钮点击事件
    document.querySelectorAll('.action-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            const action = this.querySelector('span').textContent;
            performQuickAction(action);
        });
    });
    
    // 表格操作按钮点击事件
    document.querySelectorAll('.btn-small').forEach(btn => {
        btn.addEventListener('click', function(e) {
            e.stopPropagation();
            const action = this.querySelector('i').className;
            const row = this.closest('tr');
            performTableAction(action, row);
        });
    });
    
    // 表格行点击事件
    document.querySelectorAll('.data-table tbody tr').forEach(row => {
        row.addEventListener('click', function(e) {
            // 如果点击的是按钮，不触发行点击事件
            if (e.target.closest('.btn-small')) {
                return;
            }
            
            // 高亮选中的行
            document.querySelectorAll('.data-table tbody tr').forEach(r => {
                r.classList.remove('selected');
            });
            this.classList.add('selected');
            
            // 显示行详情
            showRowDetails(this);
        });
    });
}

/**
 * 切换页面 section
 */
function switchSection(sectionId) {
    // 移除所有导航项的active类
    document.querySelectorAll('.nav-item').forEach(item => {
        item.classList.remove('active');
    });
    
    // 添加当前导航项的active类
    document.querySelector(`.nav-item[data-section="${sectionId}"]`).classList.add('active');
    
    // 隐藏所有section
    document.querySelectorAll('.section').forEach(section => {
        section.classList.remove('active');
    });
    
    // 显示当前section
    document.getElementById(sectionId).classList.add('active');
    
    // 如果切换到供应链轨迹页面，初始化时间线
    if (sectionId === 'supply-chain') {
        initTimeline();
    }
}

/**
 * 根据时间范围更新图表数据
 */
function updateChartsByTimeRange(timeRange) {
    // 这里可以根据时间范围重新加载图表数据
    console.log('更新图表数据，时间范围：', timeRange);
    
    // 模拟重新加载图表
    initCharts();
}

/**
 * 执行搜索
 */
function performSearch() {
    const searchInput = document.querySelector('.search-input');
    if (searchInput && searchInput.value.trim()) {
        const searchTerm = searchInput.value.trim();
        console.log('执行搜索：', searchTerm);
        
        // 这里可以添加搜索逻辑
        alert(`搜索关键词：${searchTerm}`);
    }
}

/**
 * 执行快速操作
 */
function performQuickAction(action) {
    console.log('执行快速操作：', action);
    
    switch(action) {
        case '搜索订单':
            const searchInput = document.querySelector('.search-input');
            if (searchInput) {
                searchInput.focus();
            }
            break;
        case '新建规则':
            showAddRuleModal();
            break;
        case '处理异常':
            switchSection('exceptions');
            break;
        case '导出报告':
            exportReport();
            break;
        default:
            alert(`执行操作：${action}`);
    }
}

/**
 * 执行表格操作
 */
function performTableAction(action, row) {
    const orderId = row.cells[0].textContent;
    
    if (action.includes('fa-eye')) {
        // 查看详情
        console.log('查看订单详情：', orderId);
        showOrderDetails(orderId);
    } else if (action.includes('fa-edit')) {
        // 编辑规则
        const ruleName = row.cells[0].textContent;
        console.log('编辑规则：', ruleName);
        editRule(ruleName);
    } else if (action.includes('fa-trash')) {
        // 删除规则
        const ruleName = row.cells[0].textContent;
        console.log('删除规则：', ruleName);
        deleteRule(ruleName);
    } else if (action.includes('fa-tools')) {
        // 处理异常
        console.log('处理异常订单：', orderId);
        handleException(orderId);
    }
}

/**
 * 显示行详情
 */
function showRowDetails(row) {
    const cells = row.cells;
    const details = {
        订单号: cells[0].textContent,
        跟踪号: cells[1].textContent,
        状态: cells[6].textContent
    };
    
    console.log('行详情：', details);
}

/**
 * 初始化时间线
 */
function initTimeline() {
    const timelineItems = document.querySelectorAll('.timeline-item');
    
    // 为每个时间线项添加动画
    timelineItems.forEach((item, index) => {
        setTimeout(() => {
            item.style.opacity = '1';
            item.style.transform = 'translateX(0)';
        }, index * 200);
    });
}

/**
 * 显示订单详情
 */
function showOrderDetails(orderId) {
    // 这里可以打开订单详情模态框或跳转到订单详情页面
    alert(`查看订单 ${orderId} 的详情`);
}

/**
 * 编辑规则
 */
function editRule(ruleName) {
    // 这里可以打开规则编辑模态框
    alert(`编辑规则 ${ruleName}`);
}

/**
 * 删除规则
 */
function deleteRule(ruleName) {
    if (confirm(`确定要删除规则 "${ruleName}" 吗？`)) {
        // 这里可以执行删除规则的逻辑
        console.log('删除规则：', ruleName);
        alert(`规则 "${ruleName}" 已删除`);
    }
}

/**
 * 处理异常订单
 */
function handleException(orderId) {
    // 这里可以打开异常处理模态框
    const action = prompt(`请选择处理方式（1: 重新发送, 2: 手动处理, 3: 忽略）：`, '1');
    
    if (action) {
        switch(action) {
            case '1':
                console.log('重新发送订单：', orderId);
                alert(`订单 ${orderId} 已重新发送`);
                break;
            case '2':
                console.log('手动处理订单：', orderId);
                alert(`订单 ${orderId} 已标记为手动处理`);
                break;
            case '3':
                console.log('忽略异常订单：', orderId);
                alert(`订单 ${orderId} 已忽略`);
                break;
            default:
                alert('无效的处理方式');
        }
    }
}

/**
 * 导出报告
 */
function exportReport() {
    // 这里可以生成并下载报告
    console.log('导出报告');
    alert('报告导出功能开发中...');
}

/**
 * 显示新建规则模态框
 */
function showAddRuleModal() {
    const modal = document.getElementById('addRuleModal');
    if (modal) {
        modal.classList.add('active');
        // 清空表单
        document.getElementById('addRuleForm').reset();
    }
}

/**
 * 关闭新建规则模态框
 */
function closeAddRuleModal() {
    const modal = document.getElementById('addRuleModal');
    if (modal) {
        modal.classList.remove('active');
    }
}

/**
 * 提交新建规则表单
 */
function submitAddRuleForm() {
    const form = document.getElementById('addRuleForm');
    if (form && form.checkValidity()) {
        const formData = new FormData(form);
        const ruleData = Object.fromEntries(formData.entries());
        
        console.log('新建规则：', ruleData);
        
        // 这里可以提交表单数据到服务器
        alert(`规则 "${ruleData.ruleName}" 已创建`);
        closeAddRuleModal();
    } else {
        // 显示表单验证错误
        form.reportValidity();
    }
}

/**
 * 模拟实时数据更新
 */
function simulateRealTimeData() {
    // 每5秒更新一次统计数据
    setInterval(() => {
        updateStats();
    }, 5000);
    
    // 每10秒添加一条模拟告警
    setInterval(() => {
        addSimulatedAlert();
    }, 10000);
}

/**
 * 添加模拟告警
 */
function addSimulatedAlert() {
    const alertsList = document.getElementById('alertsList');
    if (!alertsList) return;
    
    const alertTypes = [
        { type: 'warning', title: '订单超时告警', message: '订单 ORDER_' + Math.floor(Math.random() * 1000) + ' 已超时' },
        { type: 'error', title: '合规校验失败', message: '订单 ORDER_' + Math.floor(Math.random() * 1000) + ' 包含禁运品' },
        { type: 'info', title: '物流状态更新', message: '订单 ORDER_' + Math.floor(Math.random() * 1000) + ' 已清关完成' }
    ];
    
    const randomAlert = alertTypes[Math.floor(Math.random() * alertTypes.length)];
    const alertItem = document.createElement('div');
    alertItem.className = 'alert-item';
    alertItem.innerHTML = `
        <div class="alert-icon ${randomAlert.type}">
            <i class="fas fa-${randomAlert.type === 'warning' ? 'exclamation-circle' : 
                randomAlert.type === 'error' ? 'times-circle' : 'info-circle'}"></i>
        </div>
        <div class="alert-content">
            <div class="alert-title">${randomAlert.title}</div>
            <div class="alert-message">${randomAlert.message}</div>
            <div class="alert-time">刚刚</div>
        </div>
    `;
    
    // 添加到告警列表顶部
    alertsList.insertBefore(alertItem, alertsList.firstChild);
    
    // 限制告警列表长度
    if (alertsList.children.length > 10) {
        alertsList.removeChild(alertsList.lastChild);
    }
    
    // 添加动画效果
    alertItem.style.opacity = '0';
    alertItem.style.transform = 'translateX(-20px)';
    setTimeout(() => {
        alertItem.style.transition = 'all 0.3s ease';
        alertItem.style.opacity = '1';
        alertItem.style.transform = 'translateX(0)';
    }, 10);
}

/**
 * 全局错误处理
 */
window.addEventListener('error', function(e) {
    console.error('全局错误：', e.error);
    
    // 这里可以添加错误上报逻辑
    // reportErrorToServer(e.error);
});

/**
 * 防抖函数
 */
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

/**
 * 节流函数
 */
function throttle(func, limit) {
    let inThrottle;
    return function() {
        const args = arguments;
        const context = this;
        if (!inThrottle) {
            func.apply(context, args);
            inThrottle = true;
            setTimeout(() => inThrottle = false, limit);
        }
    };
}

/**
 * 获取当前时间戳
 */
function getCurrentTimestamp() {
    return Date.now();
}

/**
 * 格式化时间戳为可读格式
 */
function formatTimestamp(timestamp) {
    const date = new Date(timestamp);
    return date.toLocaleString('zh-CN');
}

/**
 * 格式化时长（毫秒）为可读格式
 */
function formatDuration(durationMs) {
    if (durationMs < 1000) {
        return durationMs + 'ms';
    } else if (durationMs < 60000) {
        return (durationMs / 1000).toFixed(2) + 's';
    } else if (durationMs < 3600000) {
        return (durationMs / 60000).toFixed(2) + 'min';
    } else {
        return (durationMs / 3600000).toFixed(2) + 'h';
    }
}

/**
 * 发送AJAX请求
 */
function sendAjaxRequest(url, options = {}) {
    return new Promise((resolve, reject) => {
        const xhr = new XMLHttpRequest();
        
        xhr.open(options.method || 'GET', url);
        
        // 设置请求头
        if (options.headers) {
            Object.keys(options.headers).forEach(key => {
                xhr.setRequestHeader(key, options.headers[key]);
            });
        }
        
        // 设置响应类型
        if (options.responseType) {
            xhr.responseType = options.responseType;
        }
        
        // 处理响应
        xhr.onload = function() {
            if (xhr.status >= 200 && xhr.status < 300) {
                resolve(xhr.response);
            } else {
                reject(new Error(`HTTP Error: ${xhr.status}`));
            }
        };
        
        // 处理错误
        xhr.onerror = function() {
            reject(new Error('Network Error'));
        };
        
        // 发送请求
        xhr.send(options.body || null);
    });
}

/**
 * 生成随机颜色
 */
function generateRandomColor() {
    const letters = '0123456789ABCDEF';
    let color = '#';
    for (let i = 0; i < 6; i++) {
        color += letters[Math.floor(Math.random() * 16)];
    }
    return color;
}

/**
 * 深拷贝对象
 */
function deepClone(obj) {
    return JSON.parse(JSON.stringify(obj));
}

/**
 * 验证邮箱格式
 */
function isValidEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

/**
 * 验证手机号格式（中国大陆）
 */
function isValidPhone(phone) {
    const phoneRegex = /^1[3-9]\d{9}$/;
    return phoneRegex.test(phone);
}

/**
 * 验证身份证号格式（中国大陆）
 */
function isValidIdCard(idCard) {
    const idCardRegex = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/;
    return idCardRegex.test(idCard);
}

/**
 * 验证关税编码格式
 */
function isValidHsCode(hsCode) {
    const hsCodeRegex = /^\d{6,10}$/;
    return hsCodeRegex.test(hsCode);
}

/**
 * 验证货币格式
 */
function isValidCurrency(currency) {
    const currencyRegex = /^[A-Z]{3}$/;
    return currencyRegex.test(currency);
}

/**
 * 验证重量格式
 */
function isValidWeight(weight) {
    const weightRegex = /^\d+(\.\d+)?$/;
    return weightRegex.test(weight);
}

/**
 * 验证国家代码格式
 */
function isValidCountryCode(countryCode) {
    const countryCodeRegex = /^[A-Z]{2}$/;
    return countryCodeRegex.test(countryCode);
}

/**
 * 验证订单号格式
 */
function isValidOrderId(orderId) {
    const orderIdRegex = /^ORDER_\d{3,10}$/;
    return orderIdRegex.test(orderId);
}

/**
 * 验证跟踪号格式
 */
function isValidTrackingNumber(trackingNumber) {
    const trackingNumberRegex = /^TRACK_\d{3,10}$/;
    return trackingNumberRegex.test(trackingNumber);
}