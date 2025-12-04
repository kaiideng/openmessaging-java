// OpenMessaging Broker Dashboard JavaScript

class DashboardApp {
    constructor() {
        this.apiBase = '/api';
        this.ws = null;
        this.metricsChart = null;
        this.metricsHistory = {
            connections: [],
            messages: [],
            consumers: [],
            topics: []
        };
        this.maxDataPoints = 50;
        this.initialize();
    }

    initialize() {
        this.setupEventListeners();
        this.initializeWebSocket();
        this.initializeChart();
        this.loadInitialData();
        this.startAutoRefresh();
    }

    setupEventListeners() {
        // 选项卡切换
        document.querySelectorAll('.tab-button').forEach(button => {
            button.addEventListener('click', (e) => {
                this.switchTab(e.target.dataset.tab);
            });
        });

        // 表单提交
        document.getElementById('startReplayForm')?.addEventListener('submit', (e) => {
            e.preventDefault();
            this.startReplay();
        });
    }

    switchTab(tabName) {
        // 移除所有活动状态
        document.querySelectorAll('.tab-button').forEach(btn => {
            btn.classList.remove('active');
        });
        document.querySelectorAll('.tab-content').forEach(content => {
            content.classList.remove('active');
        });

        // 设置当前活动状态
        document.querySelector(`[data-tab="${tabName}"]`).classList.add('active');
        document.getElementById(tabName).classList.add('active');

        // 加载对应的数据
        if (tabName === 'cluster') {
            this.loadClusterData();
        } else if (tabName === 'topics') {
            this.loadTopics();
        } else if (tabName === 'consumers') {
            this.loadConsumers();
        } else if (tabName === 'replay') {
            this.loadReplayProgress();
        }
    }

    initializeWebSocket() {
        const wsUrl = `ws://${window.location.host}/ws/metrics`;
        this.ws = new WebSocket(wsUrl);

        this.ws.onopen = () => {
            console.log('WebSocket connected');
        };

        this.ws.onmessage = (event) => {
            const metrics = JSON.parse(event.data);
            this.updateMetrics(metrics);
        };

        this.ws.onerror = (error) => {
            console.error('WebSocket error:', error);
        };

        this.ws.onclose = () => {
            console.log('WebSocket disconnected, reconnecting...');
            setTimeout(() => this.initializeWebSocket(), 5000);
        };
    }

    initializeChart() {
        const ctx = document.getElementById('metricsChart').getContext('2d');
        this.metricsChart = new Chart(ctx, {
            type: 'line',
            data: {
                labels: [],
                datasets: [
                    {
                        label: '连接数',
                        data: [],
                        borderColor: '#667eea',
                        backgroundColor: 'rgba(102, 126, 234, 0.1)',
                        tension: 0.4
                    },
                    {
                        label: '消息数',
                        data: [],
                        borderColor: '#764ba2',
                        backgroundColor: 'rgba(118, 75, 162, 0.1)',
                        tension: 0.4
                    },
                    {
                        label: '消费者',
                        data: [],
                        borderColor: '#28a745',
                        backgroundColor: 'rgba(40, 167, 69, 0.1)',
                        tension: 0.4
                    },
                    {
                        label: '主题数',
                        data: [],
                        borderColor: '#dc3545',
                        backgroundColor: 'rgba(220, 53, 69, 0.1)',
                        tension: 0.4
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        position: 'top'
                    },
                    tooltip: {
                        mode: 'index',
                        intersect: false
                    }
                },
                scales: {
                    x: {
                        display: true,
                        title: {
                            display: true,
                            text: '时间'
                        }
                    },
                    y: {
                        display: true,
                        title: {
                            display: true,
                            text: '数量'
                        },
                        beginAtZero: true
                    }
                },
                interaction: {
                    mode: 'nearest',
                    axis: 'x',
                    intersect: false
                }
            }
        });

        // 设置图表高度
        document.getElementById('metricsChart').style.height = '400px';
    }

    loadInitialData() {
        this.loadClusterData();
        this.loadTopics();
        this.loadConsumers();
        this.loadReplayProgress();
    }

    startAutoRefresh() {
        // 每30秒自动刷新一次数据
        setInterval(() => {
            this.loadClusterData();
            this.loadTopics();
            this.loadConsumers();
            this.loadReplayProgress();
        }, 30000);
    }

    async loadClusterData() {
        try {
            const nodes = await this.fetchData('/cluster/nodes');
            const routes = await this.fetchData('/cluster/routes');
            this.renderClusterNodes(nodes);
            this.renderRouteTopology(routes);
        } catch (error) {
            console.error('Failed to load cluster data:', error);
        }
    }

    async loadTopics() {
        try {
            const topics = await this.fetchData('/messages/topics');
            this.renderTopics(topics);
        } catch (error) {
            console.error('Failed to load topics:', error);
        }
    }

    async loadConsumers() {
        try {
            const consumers = await this.fetchData('/consumers');
            this.renderConsumers(consumers);
        } catch (error) {
            console.error('Failed to load consumers:', error);
        }
    }

    async loadReplayProgress() {
        try {
            const progress = await this.fetchData('/replay/progress');
            this.renderReplayProgress(progress);
        } catch (error) {
            console.error('Failed to load replay progress:', error);
        }
    }

    async searchMessages() {
        const topic = document.getElementById('messageTopic').value;
        const offset = document.getElementById('messageOffset').value || 0;
        const limit = document.getElementById('messageLimit').value || 100;

        try {
            const messages = await this.fetchData(`/messages/topic/${topic}/messages?offset=${offset}&limit=${limit}`);
            this.renderMessages(messages);
        } catch (error) {
            console.error('Failed to search messages:', error);
            this.showToast('查询消息失败', 'error');
        }
    }

    async startReplay() {
        const consumerId = document.getElementById('consumerId').value;
        const topic = document.getElementById('replayTopic').value;
        const startTime = new Date(document.getElementById('startTime').value).getTime();
        const endTime = new Date(document.getElementById('endTime').value).getTime();

        try {
            await this.postData('/replay/start', {
                consumerId,
                topic,
                startTime,
                endTime
            });
            this.showToast('补发任务已启动', 'success');
            document.getElementById('startReplayForm').reset();
            setTimeout(() => this.loadReplayProgress(), 1000);
        } catch (error) {
            console.error('Failed to start replay:', error);
            this.showToast('启动补发任务失败', 'error');
        }
    }

    async stopReplay(consumerId, topic) {
        try {
            await this.postData('/replay/stop', {
                consumerId,
                topic
            });
            this.showToast('补发任务已停止', 'success');
            setTimeout(() => this.loadReplayProgress(), 1000);
        } catch (error) {
            console.error('Failed to stop replay:', error);
            this.showToast('停止补发任务失败', 'error');
        }
    }

    updateMetrics(metrics) {
        // 更新顶部统计
        const totalConnections = metrics.cluster?.stats?.totalConnections || 0;
        const totalMessages = metrics.message?.totalCount || 0;
        const activeConsumers = metrics.consumer?.count || 0;
        const topicCount = metrics.message?.topics?.length || 0;

        document.getElementById('totalConnections').textContent = totalConnections;
        document.getElementById('totalMessages').textContent = totalMessages;
        document.getElementById('activeConsumers').textContent = activeConsumers;
        document.getElementById('topicCount').textContent = topicCount;

        // 更新图表数据
        const now = new Date().toLocaleTimeString();
        this.metricsHistory.connections.push(totalConnections);
        this.metricsHistory.messages.push(totalMessages);
        this.metricsHistory.consumers.push(activeConsumers);
        this.metricsHistory.topics.push(topicCount);

        // 保持数据点数量
        if (this.metricsHistory.connections.length > this.maxDataPoints) {
            Object.keys(this.metricsHistory).forEach(key => {
                this.metricsHistory[key].shift();
            });
        }

        // 更新图表
        if (this.metricsChart) {
            this.metricsChart.data.labels = Array.from({ length: this.metricsHistory.connections.length }, (_, i) => {
                return i === this.metricsHistory.connections.length - 1 ? now : '';
            });
            this.metricsChart.data.datasets[0].data = this.metricsHistory.connections;
            this.metricsChart.data.datasets[1].data = this.metricsHistory.messages;
            this.metricsChart.data.datasets[2].data = this.metricsHistory.consumers;
            this.metricsChart.data.datasets[3].data = this.metricsHistory.topics;
            this.metricsChart.update('none');
        }
    }

    renderClusterNodes(nodes) {
        const container = document.getElementById('clusterNodes');
        container.innerHTML = nodes.map(node => `
            <div class="node-card">
                <h3><i class="fas fa-server"></i> ${node.nodeId}</h3>
                <div class="node-info">
                    <div class="node-info-item">
                        <span>地址:</span>
                        <span>${node.address}:${node.port}</span>
                    </div>
                    <div class="node-info-item">
                        <span>状态:</span>
                        <span><span class="badge badge-${node.status === 'ACTIVE' ? 'success' : 'danger'}">${node.status}</span></span>
                    </div>
                    <div class="node-info-item">
                        <span>连接数:</span>
                        <span>${node.connections || 0}</span>
                    </div>
                    <div class="node-info-item">
                        <span>消息数:</span>
                        <span>${node.messageCount || 0}</span>
                    </div>
                    <div class="node-info-item">
                        <span>心跳时间:</span>
                        <span>${new Date(node.lastHeartbeatTime).toLocaleString()}</span>
                    </div>
                </div>
            </div>
        `).join('');
    }

    renderRouteTopology(routes) {
        const container = document.getElementById('routeTopology');
        container.innerHTML = routes.map(route => `
            <div class="node-card">
                <h3><i class="fas fa-sitemap"></i> ${route.topic}</h3>
                <div class="node-info">
                    <div class="node-info-item">
                        <span>节点:</span>
                        <span>${route.nodeIds.join(', ')}</span>
                    </div>
                    <div class="node-info-item">
                        <span>分区数:</span>
                        <span>${route.partitions || 1}</span>
                    </div>
                    <div class="node-info-item">
                        <span>创建时间:</span>
                        <span>${new Date(route.createTime).toLocaleString()}</span>
                    </div>
                    <div class="node-info-item">
                        <span>更新时间:</span>
                        <span>${new Date(route.updateTime).toLocaleString()}</span>
                    </div>
                </div>
            </div>
        `).join('');
    }

    renderTopics(topics) {
        const container = document.getElementById('topicsTable');
        container.innerHTML = `
            <table class="table">
                <thead>
                    <tr>
                        <th>主题</th>
                        <th>消息数</th>
                        <th>消费者数</th>
                        <th>操作</th>
                    </tr>
                </thead>
                <tbody>
                    ${topics.map(topic => `
                        <tr>
                            <td>${topic}</td>
                            <td>${this.getMessageCount(topic)}</td>
                            <td>${this.getConsumerCount(topic)}</td>
                            <td>
                                <button class="btn btn-sm btn-primary" onclick="app.viewTopicMessages('${topic}')">
                                    <i class="fas fa-eye"></i> 查看消息
                                </button>
                            </td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
    }

    renderConsumers(consumers) {
        const container = document.getElementById('consumersTable');
        container.innerHTML = `
            <table class="table">
                <thead>
                    <tr>
                        <th>消费者ID</th>
                        <th>订阅主题</th>
                        <th>偏移量</th>
                        <th>操作</th>
                    </tr>
                </thead>
                <tbody>
                    ${consumers.map(consumer => `
                        <tr>
                            <td>${consumer.consumerId}</td>
                            <td>${consumer.topics.join(', ')}</td>
                            <td>${consumer.offset}</td>
                            <td>
                                <button class="btn btn-sm btn-primary" onclick="app.viewConsumerOffsets('${consumer.consumerId}')">
                                    <i class="fas fa-info-circle"></i> 详情
                                </button>
                            </td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
    }

    renderReplayProgress(progressList) {
        const container = document.getElementById('replayProgressTable');
        container.innerHTML = `
            <table class="table">
                <thead>
                    <tr>
                        <th>消费者ID</th>
                        <th>主题</th>
                        <th>状态</th>
                        <th>进度</th>
                        <th>已发送</th>
                        <th>总数量</th>
                        <th>操作</th>
                    </tr>
                </thead>
                <tbody>
                    ${progressList.map(progress => `
                        <tr>
                            <td>${progress.consumerId}</td>
                            <td>${progress.topic}</td>
                            <td><span class="badge badge-${progress.status === 'RUNNING' ? 'success' : progress.status === 'PAUSED' ? 'warning' : 'info'}">${progress.status}</span></td>
                            <td>
                                <div class="progress">
                                    <div class="progress-bar" style="width: ${progress.progressPercentage}%"></div>
                                </div>
                                <span>${progress.progressPercentage}%</span>
                            </td>
                            <td>${progress.sentCount}</td>
                            <td>${progress.totalCount}</td>
                            <td>
                                ${progress.status === 'RUNNING' ? `
                                    <button class="btn btn-sm btn-danger" onclick="app.stopReplay('${progress.consumerId}', '${progress.topic}')">
                                        <i class="fas fa-stop"></i> 停止
                                    </button>
                                ` : `
                                    <button class="btn btn-sm btn-success" onclick="app.resumeReplay('${progress.consumerId}', '${progress.topic}')">
                                        <i class="fas fa-play"></i> 继续
                                    </button>
                                `}
                            </td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
    }

    renderMessages(messages) {
        const container = document.getElementById('messagesTable');
        container.innerHTML = `
            <table class="table">
                <thead>
                    <tr>
                        <th>偏移量</th>
                        <th>主题</th>
                        <th>消息体</th>
                        <th>存储时间</th>
                    </tr>
                </thead>
                <tbody>
                    ${messages.map(msg => `
                        <tr>
                            <td>${msg.offset}</td>
                            <td>${msg.topic}</td>
                            <td>${JSON.stringify(msg.message).substring(0, 100)}...</td>
                            <td>${new Date(msg.storeTime).toLocaleString()}</td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
    }

    async fetchData(endpoint) {
        const response = await fetch(`${this.apiBase}${endpoint}`);
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        return await response.json();
    }

    async postData(endpoint, data) {
        const response = await fetch(`${this.apiBase}${endpoint}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        });
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        return await response.json();
    }

    showToast(message, type = 'info') {
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        toast.textContent = message;
        document.body.appendChild(toast);

        setTimeout(() => {
            toast.classList.add('show');
        }, 100);

        setTimeout(() => {
            toast.classList.remove('show');
            setTimeout(() => {
                document.body.removeChild(toast);
            }, 300);
        }, 3000);
    }

    viewTopicMessages(topic) {
        document.getElementById('messageTopic').value = topic;
        this.switchTab('messages');
        setTimeout(() => this.searchMessages(), 500);
    }

    async viewConsumerOffsets(consumerId) {
        try {
            const offsets = await this.fetchData(`/consumers/${consumerId}/offsets`);
            this.showToast(`消费者 ${consumerId} 的偏移量: ${JSON.stringify(offsets)}`, 'info');
        } catch (error) {
            console.error('Failed to get consumer offsets:', error);
            this.showToast('获取消费者偏移量失败', 'error');
        }
    }

    async resumeReplay(consumerId, topic) {
        // 继续补发任务（可以实现为重新启动）
        await this.startReplay(consumerId, topic);
    }

    // 刷新方法（供HTML调用）
    refreshTopics() {
        this.loadTopics();
        this.showToast('主题列表已刷新', 'success');
    }

    refreshConsumers() {
        this.loadConsumers();
        this.showToast('消费者列表已刷新', 'success');
    }

    refreshReplayProgress() {
        this.loadReplayProgress();
        this.showToast('补发进度已刷新', 'success');
    }
}

// 初始化应用
const app = new DashboardApp();
