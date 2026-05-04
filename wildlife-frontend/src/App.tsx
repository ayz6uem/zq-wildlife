import { Routes, Route, Navigate } from 'react-router-dom'
import { useState } from 'react'
import { Layout, Menu } from 'antd'
import {
  CameraOutlined,
  PictureOutlined,
  BugOutlined,
  BarChartOutlined,
  ToolOutlined,
  LoginOutlined,
  HomeOutlined,
} from '@ant-design/icons'
import type { MenuProps } from 'antd'
import Home from './pages/Home'
import Stations from './pages/Stations'
import Images from './pages/Images'
import Species from './pages/Species'
import Statistics from './pages/Statistics'
import Visits from './pages/Visits'
import Login from './pages/Login'
import { useAuth } from './hooks/useAuth'
import './App.css'

const { Header, Sider, Content } = Layout

type MenuItem = Required<MenuProps>['items'][number]

function App() {
  const { isAuthenticated, logout } = useAuth()
  const [collapsed, setCollapsed] = useState(false)

  const menuItems: MenuItem[] = [
    {
      key: '/',
      icon: <HomeOutlined />,
      label: '首页',
    },
    {
      key: '/stations',
      icon: <CameraOutlined />,
      label: '监测站管理',
    },
    {
      key: '/images',
      icon: <PictureOutlined />,
      label: '图像数据管理',
    },
    {
      key: '/species',
      icon: <BugOutlined />,
      label: '物种目录',
    },
    {
      key: '/statistics',
      icon: <BarChartOutlined />,
      label: '数据统计',
    },
    {
      key: '/visits',
      icon: <ToolOutlined />,
      label: '站点巡检',
    },
  ]

  const handleMenuClick: MenuProps['onClick'] = ({ key }) => {
    if (key === '/logout') {
      logout()
      return
    }
    window.location.hash = key
  }

  if (!isAuthenticated) {
    return <Login />
  }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider
        collapsible
        collapsed={collapsed}
        onCollapse={(value) => setCollapsed(value)}
      >
        <div className="logo">
          {collapsed ? '野生动物' : '野生动物监测系统'}
        </div>
        <Menu
          theme="dark"
          mode="inline"
          defaultSelectedKeys={['/']}
          items={menuItems}
          onClick={handleMenuClick}
        />
      </Sider>
      <Layout>
        <Header style={{ padding: '0 24px', background: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'flex-end' }}>
          <Menu
            mode="horizontal"
            selectedKeys={[]}
            items={[
              {
                key: 'user',
                label: '管理员',
              },
              {
                key: '/logout',
                icon: <LoginOutlined />,
                label: '退出登录',
              },
            ]}
            onClick={handleMenuClick}
          />
        </Header>
        <Content className="page-container">
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/stations" element={<Stations />} />
            <Route path="/images" element={<Images />} />
            <Route path="/species" element={<Species />} />
            <Route path="/statistics" element={<Statistics />} />
            <Route path="/visits" element={<Visits />} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </Content>
      </Layout>
    </Layout>
  )
}

export default App
