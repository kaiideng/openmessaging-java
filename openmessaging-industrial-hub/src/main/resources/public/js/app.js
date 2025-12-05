// 定义App组件
const App = () => {
  const { useState } = React;
  const { Layout, Menu, Typography, Card, Row, Col } = antd;
  const { Header, Sider, Content } = Layout;
  const { Title } = Typography;

  // 状态管理
  const [selectedKey, setSelectedKey] = useState('message-trace');

  // 处理菜单点击
  const handleMenuClick = (e) => {
    setSelectedKey(e.key);
  };

  // 渲染主要内容
  const renderContent = () => {
    switch (selectedKey) {
      case 'message-trace':
        return <MessageTracePage />;
      case 'permission-validation':
        return <PermissionValidationPage />;
      case 'audit-log':
        return <AuditLogPage />;
      default:
        return <MessageTracePage />;
    }
  };

  return (
    <Layout style={{ minHeight: '100vh' }}>
      {/* 导航栏 */}
      <Header style={{ background: '#001529', padding: '0 24px', display: 'flex', alignItems: 'center' }}>
        <Title level={4} style={{ color: '#fff', margin: 0 }}>政务数据共享安全消息交换平台</Title>
      </Header>

      <Layout>
        {/* 侧边栏 */}
        <Sider width={200} style={{ background: '#fff' }}>
          <Menu
            mode="inline"
            selectedKeys={[selectedKey]}
            style={{ height: '100%', borderRight: 0 }}
            onClick={handleMenuClick}
          >
            <Menu.Item key="message-trace" icon={<span>📨</span>}>消息流转轨迹</Menu.Item>
            <Menu.Item key="permission-validation" icon={<span>🔒</span>}>权限校验结果</Menu.Item>
            <Menu.Item key="audit-log" icon={<span>📋</span>}>审计日志</Menu.Item>
          </Menu>
        </Sider>

        {/* 主要内容区域 */}
        <Layout style={{ padding: '24px' }}>
          <Content style={{ background: '#fff', padding: 24, margin: 0, minHeight: 280 }}>
            {renderContent()}
          </Content>
        </Layout>
      </Layout>
    </Layout>
  );
};

// 消息流转轨迹页面组件
const MessageTracePage = () => {
  const { Typography, Card, Table } = antd;
  const { Title, Paragraph } = Typography;

  // 模拟消息轨迹数据
  const messageTraceData = [
    {
      key: '1',
      messageId: 'MSG_20240101_0001',
      sender: '部门A',
      receiver: '部门B',
      securityLevel: '机密',
      sendTime: '2024-01-01 10:00:00',
      receiveTime: '2024-01-01 10:00:01',
      delay: '1 ms',
      status: '成功'
    },
    {
      key: '2',
      messageId: 'MSG_20240101_0002',
      sender: '部门B',
      receiver: '部门C',
      securityLevel: '秘密',
      sendTime: '2024-01-01 10:01:00',
      receiveTime: '2024-01-01 10:01:02',
      delay: '2 ms',
      status: '成功'
    },
    {
      key: '3',
      messageId: 'MSG_20240101_0003',
      sender: '部门A',
      receiver: '部门C',
      securityLevel: '绝密',
      sendTime: '2024-01-01 10:02:00',
      receiveTime: '2024-01-01 10:02:00',
      delay: '0 ms',
      status: '成功'
    }
  ];

  // 表格列配置
  const columns = [
    { title: '消息ID', dataIndex: 'messageId', key: 'messageId' },
    { title: '发送部门', dataIndex: 'sender', key: 'sender' },
    { title: '接收部门', dataIndex: 'receiver', key: 'receiver' },
    { title: '安全级别', dataIndex: 'securityLevel', key: 'securityLevel' },
    { title: '发送时间', dataIndex: 'sendTime', key: 'sendTime' },
    { title: '接收时间', dataIndex: 'receiveTime', key: 'receiveTime' },
    { title: '延迟', dataIndex: 'delay', key: 'delay' },
    { title: '状态', dataIndex: 'status', key: 'status' }
  ];

  return (
    <div>
      <Title level={2}>消息流转轨迹</Title>
      <Paragraph>展示所有消息的流转轨迹，包括发送部门、接收部门、安全级别、发送时间、接收时间、延迟和状态等信息。</Paragraph>
      
      <Card style={{ marginTop: 24 }}>
        <Table columns={columns} dataSource={messageTraceData} pagination={{ pageSize: 10 }} />
      </Card>
    </div>
  );
};

// 权限校验结果页面组件
const PermissionValidationPage = () => {
  const { Typography, Card, Table, Tag } = antd;
  const { Title, Paragraph } = Typography;

  // 模拟权限校验结果数据
  const permissionValidationData = [
    {
      key: '1',
      validationId: 'PERM_20240101_0001',
      operationDepartment: '部门A',
      targetDepartment: '部门B',
      securityLevel: '机密',
      operationType: '发送消息',
      validationTime: '2024-01-01 10:00:00',
      result: '通过',
      reason: ''
    },
    {
      key: '2',
      validationId: 'PERM_20240101_0002',
      operationDepartment: '部门B',
      targetDepartment: '部门C',
      securityLevel: '秘密',
      operationType: '发送消息',
      validationTime: '2024-01-01 10:01:00',
      result: '通过',
      reason: ''
    },
    {
      key: '3',
      validationId: 'PERM_20240101_0003',
      operationDepartment: '部门C',
      targetDepartment: '部门A',
      securityLevel: '绝密',
      operationType: '发送消息',
      validationTime: '2024-01-01 10:02:00',
      result: '拒绝',
      reason: '部门C没有权限向部门A发送绝密级消息'
    }
  ];

  // 表格列配置
  const columns = [
    { title: '校验ID', dataIndex: 'validationId', key: 'validationId' },
    { title: '操作部门', dataIndex: 'operationDepartment', key: 'operationDepartment' },
    { title: '目标部门', dataIndex: 'targetDepartment', key: 'targetDepartment' },
    { title: '安全级别', dataIndex: 'securityLevel', key: 'securityLevel' },
    { title: '操作类型', dataIndex: 'operationType', key: 'operationType' },
    { title: '校验时间', dataIndex: 'validationTime', key: 'validationTime' },
    {
      title: '结果', 
      dataIndex: 'result', 
      key: 'result',
      render: (result) => (
        <Tag color={result === '通过' ? 'green' : 'red'}>
          {result}
        </Tag>
      )
    },
    { title: '原因', dataIndex: 'reason', key: 'reason' }
  ];

  return (
    <div>
      <Title level={2}>权限校验结果</Title>
      <Paragraph>展示所有权限校验的结果，包括操作部门、目标部门、安全级别、操作类型、校验时间、结果和原因等信息。</Paragraph>
      
      <Card style={{ marginTop: 24 }}>
        <Table columns={columns} dataSource={permissionValidationData} pagination={{ pageSize: 10 }} />
      </Card>
    </div>
  );
};

// 审计日志页面组件
const AuditLogPage = () => {
  const { Typography, Card, Table, Tag } = antd;
  const { Title, Paragraph } = Typography;

  // 模拟审计日志数据
  const auditLogData = [
    {
      key: '1',
      logId: 'AUDIT_20240101_0001',
      operationType: '发送消息',
      operationDepartment: '部门A',
      operationUser: '用户A',
      targetDepartment: '部门B',
      messageId: 'MSG_20240101_0001',
      securityLevel: '机密',
      operationTime: '2024-01-01 10:00:00',
      result: '成功',
      clientIp: '192.168.1.100'
    },
    {
      key: '2',
      logId: 'AUDIT_20240101_0002',
      operationType: '接收消息',
      operationDepartment: '部门B',
      operationUser: '用户B',
      targetDepartment: '部门A',
      messageId: 'MSG_20240101_0001',
      securityLevel: '机密',
      operationTime: '2024-01-01 10:00:01',
      result: '成功',
      clientIp: '192.168.1.101'
    },
    {
      key: '3',
      logId: 'AUDIT_20240101_0003',
      operationType: '权限校验',
      operationDepartment: '部门C',
      operationUser: '用户C',
      targetDepartment: '部门A',
      messageId: 'MSG_20240101_0003',
      securityLevel: '绝密',
      operationTime: '2024-01-01 10:02:00',
      result: '失败',
      clientIp: '192.168.1.102'
    }
  ];

  // 表格列配置
  const columns = [
    { title: '日志ID', dataIndex: 'logId', key: 'logId' },
    { title: '操作类型', dataIndex: 'operationType', key: 'operationType' },
    { title: '操作部门', dataIndex: 'operationDepartment', key: 'operationDepartment' },
    { title: '操作用户', dataIndex: 'operationUser', key: 'operationUser' },
    { title: '目标部门', dataIndex: 'targetDepartment', key: 'targetDepartment' },
    { title: '消息ID', dataIndex: 'messageId', key: 'messageId' },
    { title: '安全级别', dataIndex: 'securityLevel', key: 'securityLevel' },
    { title: '操作时间', dataIndex: 'operationTime', key: 'operationTime' },
    {
      title: '结果', 
      dataIndex: 'result', 
      key: 'result',
      render: (result) => (
        <Tag color={result === '成功' ? 'green' : 'red'}>
          {result}
        </Tag>
      )
    },
    { title: '客户端IP', dataIndex: 'clientIp', key: 'clientIp' }
  ];

  return (
    <div>
      <Title level={2}>审计日志</Title>
      <Paragraph>展示所有系统操作的审计日志，包括操作类型、操作部门、操作用户、目标部门、消息ID、安全级别、操作时间、结果和客户端IP等信息。</Paragraph>
      
      <Card style={{ marginTop: 24 }}>
        <Table columns={columns} dataSource={auditLogData} pagination={{ pageSize: 10 }} />
      </Card>
    </div>
  );
};

// 渲染App组件
const root = ReactDOM.createRoot(document.getElementById('root'));
root.render(<App />);
