// 全局变量
let messageTraceNetwork = null;
let rollbackMessageId = null;

// 页面加载完成后执行
$(document).ready(function() {
    // 初始化页面
    initPage();
    
    // 绑定事件
    bindEvents();
});

// 初始化页面
function initPage() {
    // 设置默认查询日期为今天
    const today = new Date();
    const formattedDate = today.toISOString().split('T')[0];
    $('#trace-date').val(formattedDate);
    
    // 初始化系统概览数据
    updateSystemOverview();
    
    // 初始化一致性校验表格数据
    updateConsistencyTable();
    
    // 初始化异常告警表格数据
    updateExceptionTable();
    
    // 每5秒更新一次系统概览数据
    setInterval(updateSystemOverview, 5000);
}

// 绑定事件
function bindEvents() {
    // 查询消息轨迹按钮点击事件
    $('#trace-button').on('click', function() {
        queryMessageTrace();
    });
    
    // 消息ID输入框按回车键事件
    $('#message-id').on('keypress', function(e) {
        if (e.which === 13) {
            queryMessageTrace();
        }
    });
    
    // 回滚按钮点击事件（动态绑定）
    $(document).on('click', '.rollback-button', function() {
        rollbackMessageId = $(this).data('message-id');
        $('#rollback-message-id').text(rollbackMessageId);
        $('#rollback-modal').modal('show');
    });
    
    // 确认回滚按钮点击事件
    $('#confirm-rollback-button').on('click', function() {
        confirmRollback();
    });
}

// 更新系统概览数据
function updateSystemOverview() {
    // 模拟数据 - 实际项目中应从后端API获取
    const activeConnections = Math.floor(Math.random() * 5000) + 15000;
    const messageThroughput = Math.floor(Math.random() * 5000) + 95000;
    const averageLatency = Math.floor(Math.random() * 10) + 15;
    const exceptionRate = (Math.random() * 0.1).toFixed(3);
    
    // 更新DOM
    $('#active-connections').text(activeConnections.toLocaleString());
    $('#message-throughput').text(messageThroughput.toLocaleString());
    $('#average-latency').text(averageLatency);
    $('#exception-rate').text(exceptionRate);
}

// 查询消息轨迹
function queryMessageTrace() {
    const messageId = $('#message-id').val().trim();
    const traceDate = $('#trace-date').val().trim();
    
    // 验证输入
    if (!messageId) {
        alert('请输入消息ID');
        return;
    }
    
    if (!traceDate) {
        alert('请选择查询日期');
        return;
    }
    
    // 显示加载状态
    $('#trace-button').prop('disabled', true);
    $('#trace-button').html('<span class="loading"></span> 查询中...');
    
    // 模拟数据 - 实际项目中应从后端API获取
    setTimeout(function() {
        // 生成消息轨迹数据
        const nodes = [
            { id: 1, label: '交易终端', group: 'terminal' },
            { id: 2, label: '消息生产者', group: 'producer' },
            { id: 3, label: '消息服务器', group: 'server' },
            { id: 4, label: '消息消费者', group: 'consumer' },
            { id: 5, label: '交易系统', group: 'system' }
        ];
        
        const edges = [
            { from: 1, to: 2, label: '发送消息', arrows: 'to' },
            { from: 2, to: 3, label: '存储消息', arrows: 'to' },
            { from: 3, to: 4, label: '投递消息', arrows: 'to' },
            { from: 4, to: 5, label: '处理消息', arrows: 'to' }
        ];
        
        // 渲染消息轨迹图
        renderMessageTraceGraph(nodes, edges);
        
        // 恢复按钮状态
        $('#trace-button').prop('disabled', false);
        $('#trace-button').html('<i class="fas fa-search"></i> 查询轨迹');
    }, 1500);
}

// 渲染消息轨迹图
function renderMessageTraceGraph(nodes, edges) {
    // 清空之前的图
    $('#message-trace-graph').empty();
    
    // 创建网络实例
    const container = document.getElementById('message-trace-graph');
    const data = {
        nodes: new vis.DataSet(nodes),
        edges: new vis.DataSet(edges)
    };
    
    const options = {
        nodes: {
            shape: 'box',
            borderWidth: 2,
            size: 30,
            font: {
                size: 14,
                face: 'Segoe UI'
            }
        },
        edges: {
            width: 2,
            font: {
                size: 12,
                face: 'Segoe UI'
            },
            labelHighlightBold: true,
            arrows: {
                to: {
                    scaleFactor: 1
                }
            }
        },
        groups: {
            terminal: {
                color: { background: '#4e73df', border: '#2e59d9', highlight: { background: '#667eea', border: '#4e73df' } }
            },
            producer: {
                color: { background: '#1cc88a', border: '#17a673', highlight: { background: '#20c997', border: '#1cc88a' } }
            },
            server: {
                color: { background: '#f6c23e', border: '#dda20a', highlight: { background: '#ffc107', border: '#f6c23e' } }
            },
            consumer: {
                color: { background: '#36b9cc', border: '#2c9faf', highlight: { background: '#4fc3f7', border: '#36b9cc' } }
            },
            system: {
                color: { background: '#e74a3b', border: '#c82333', highlight: { background: '#f44336', border: '#e74a3b' } }
            }
        },
        layout: {
            improvedLayout: true
        },
        physics: {
            enabled: true,
            barnesHut: {
                gravitationalConstant: -8000,
                centralGravity: 0.3,
                springLength: 150,
                springConstant: 0.04,
                damping: 0.09
            }
        }
    };
    
    messageTraceNetwork = new vis.Network(container, data, options);
}

// 更新一致性校验表格数据
function updateConsistencyTable() {
    // 模拟数据 - 实际项目中应从后端API获取
    const consistencyData = [
        { transactionId: 'TXN0001', messageId: 'MSG0001', amount: '10,000', time: '2024-01-01 10:00:00', status: '成功', statusClass: 'success' },
        { transactionId: 'TXN0002', messageId: 'MSG0002', amount: '5,000', time: '2024-01-01 10:01:00', status: '成功', statusClass: 'success' },
        { transactionId: 'TXN0003', messageId: 'MSG0003', amount: '15,000', time: '2024-01-01 10:02:00', status: '失败', statusClass: 'danger' },
        { transactionId: 'TXN0004', messageId: 'MSG0004', amount: '2,000', time: '2024-01-01 10:03:00', status: '成功', statusClass: 'success' },
        { transactionId: 'TXN0005', messageId: 'MSG0005', amount: '8,000', time: '2024-01-01 10:04:00', status: '成功', statusClass: 'success' }
    ];
    
    // 清空表格
    $('#consistency-table-body').empty();
    
    // 填充表格数据
    consistencyData.forEach(function(item) {
        const row = `
            <tr>
                <td>${item.transactionId}</td>
                <td>${item.messageId}</td>
                <td>¥${item.amount}</td>
                <td>${item.time}</td>
                <td><span class="badge badge-${item.statusClass}">${item.status}</span></td>
                <td>
                    ${item.status === '失败' ? `<button type="button" class="btn btn-sm btn-danger rollback-button" data-message-id="${item.messageId}"><i class="fas fa-undo"></i> 回滚</button>` : '-'}
                </td>
            </tr>
        `;
        
        $('#consistency-table-body').append(row);
    });
}

// 更新异常告警表格数据
function updateExceptionTable() {
    // 模拟数据 - 实际项目中应从后端API获取
    const exceptionData = [
        { alertId: 'ALERT0001', messageId: 'MSG0003', type: '事务一致性异常', time: '2024-01-01 10:02:00', severity: '高', severityClass: 'danger' },
        { alertId: 'ALERT0002', messageId: 'MSG0006', type: '消息超时', time: '2024-01-01 10:05:00', severity: '中', severityClass: 'warning' },
        { alertId: 'ALERT0003', messageId: 'MSG0007', type: '消息篡改', time: '2024-01-01 10:06:00', severity: '高', severityClass: 'danger' },
        { alertId: 'ALERT0004', messageId: 'MSG0008', type: '消息重放', time: '2024-01-01 10:07:00', severity: '中', severityClass: 'warning' }
    ];
    
    // 清空表格
    $('#exception-table-body').empty();
    
    // 填充表格数据
    exceptionData.forEach(function(item) {
        const row = `
            <tr>
                <td>${item.alertId}</td>
                <td>${item.messageId}</td>
                <td>${item.type}</td>
                <td>${item.time}</td>
                <td><span class="badge badge-${item.severityClass}">${item.severity}</span></td>
                <td>
                    <button type="button" class="btn btn-sm btn-danger rollback-button" data-message-id="${item.messageId}"><i class="fas fa-undo"></i> 回滚</button>
                </td>
            </tr>
        `;
        
        $('#exception-table-body').append(row);
    });
}

// 确认回滚
function confirmRollback() {
    // 显示加载状态
    $('#confirm-rollback-button').prop('disabled', true);
    $('#confirm-rollback-button').html('<span class="loading"></span> 回滚中...');
    
    // 模拟数据 - 实际项目中应从后端API获取
    setTimeout(function() {
        // 关闭模态框
        $('#rollback-modal').modal('hide');
        
        // 显示回滚成功消息
        alert(`消息 ${rollbackMessageId} 回滚成功`);
        
        // 更新一致性校验表格和异常告警表格
        updateConsistencyTable();
        updateExceptionTable();
        
        // 恢复按钮状态
        $('#confirm-rollback-button').prop('disabled', false);
        $('#confirm-rollback-button').html('确认回滚');
    }, 2000);
}

// 页面滚动事件
$(window).on('scroll', function() {
    // 导航栏滚动效果
    if ($(this).scrollTop() > 50) {
        $('.navbar').addClass('shadow-lg');
    } else {
        $('.navbar').removeClass('shadow-lg');
    }
});
