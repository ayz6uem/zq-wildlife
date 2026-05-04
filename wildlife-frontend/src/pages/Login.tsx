import { useState } from 'react'
import {
  Form,
  Input,
  Button,
  Card,
  message,
  Spin,
  Checkbox,
  Tabs,
} from 'antd'
import { UserOutlined, LockOutlined, SafetyOutlined } from '@ant-design/icons'
import { useAuth } from '../hooks/useAuth'
import './Login.css'

const { TabPane } = Tabs

const Login = () => {
  const [loading, setLoading] = useState(false)
  const [isRegister, setIsRegister] = useState(false)
  const { login } = useAuth()
  const [form] = Form.useForm()

  const handleLogin = async (values: any) => {
    try {
      setLoading(true)
      const result = await login(values.username, values.password)
      if (result.success) {
        message.success('登录成功')
        window.location.href = '/'
      } else {
        message.error(result.message || '登录失败')
      }
    } catch (error) {
      message.error('登录失败，请稍后重试')
    } finally {
      setLoading(false)
    }
  }

  const handleRegister = async (values: any) => {
    if (values.password !== values.confirmPassword) {
      message.error('两次输入的密码不一致')
      return
    }
    try {
      setLoading(true)
      message.success('注册功能暂未开放，请联系管理员')
    } catch (error) {
      message.error('注册失败')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-container">
      <div className="login-background">
        <div className="login-overlay"></div>
      </div>
      <div className="login-content">
        <Card className="login-card">
          <div className="login-header">
            <div className="login-icon">
              <SafetyOutlined />
            </div>
            <h1>野生动物监测系统</h1>
            <p>Wildlife Infrared Camera Monitoring System</p>
          </div>

          <Tabs defaultActiveKey="login" centered onChange={(key) => setIsRegister(key === 'register')}>
            <TabPane tab="登录" key="login">
              <Form
                form={form}
                name="login"
                onFinish={handleLogin}
                autoComplete="off"
                size="large"
              >
                <Form.Item
                  name="username"
                  rules={[{ required: true, message: '请输入用户名' }]}
                >
                  <Input prefix={<UserOutlined />} placeholder="用户名" />
                </Form.Item>

                <Form.Item
                  name="password"
                  rules={[{ required: true, message: '请输入密码' }]}
                >
                  <Input.Password prefix={<LockOutlined />} placeholder="密码" />
                </Form.Item>

                <Form.Item>
                  <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                    <Checkbox>记住我</Checkbox>
                    <a href="#" style={{ color: '#1890ff' }}>
                      忘记密码?
                    </a>
                  </div>
                </Form.Item>

                <Form.Item>
                  <Button type="primary" htmlType="submit" block loading={loading}>
                    登录
                  </Button>
                </Form.Item>
              </Form>
            </TabPane>

            <TabPane tab="注册" key="register" disabled>
              <Form
                name="register"
                onFinish={handleRegister}
                autoComplete="off"
                size="large"
              >
                <Form.Item
                  name="username"
                  rules={[
                    { required: true, message: '请输入用户名' },
                    { min: 3, message: '用户名至少3个字符' },
                  ]}
                >
                  <Input prefix={<UserOutlined />} placeholder="用户名" />
                </Form.Item>

                <Form.Item
                  name="email"
                  rules={[
                    { required: true, message: '请输入邮箱' },
                    { type: 'email', message: '请输入有效的邮箱地址' },
                  ]}
                >
                  <Input prefix={<UserOutlined />} placeholder="邮箱" />
                </Form.Item>

                <Form.Item
                  name="password"
                  rules={[
                    { required: true, message: '请输入密码' },
                    { min: 6, message: '密码至少6个字符' },
                  ]}
                >
                  <Input.Password prefix={<LockOutlined />} placeholder="密码" />
                </Form.Item>

                <Form.Item
                  name="confirmPassword"
                  rules={[{ required: true, message: '请再次输入密码' }]}
                >
                  <Input.Password prefix={<LockOutlined />} placeholder="确认密码" />
                </Form.Item>

                <Form.Item>
                  <Button type="primary" htmlType="submit" block loading={loading}>
                    注册
                  </Button>
                </Form.Item>
              </Form>
            </TabPane>
          </Tabs>

          <div className="login-footer">
            <p>演示账号：admin / admin123</p>
            <p style={{ fontSize: 12, color: '#999', marginTop: 8 }}>
              © 2024 野生动物红外相机监测数据管理系统
            </p>
          </div>
        </Card>
      </div>
    </div>
  )
}

export default Login
