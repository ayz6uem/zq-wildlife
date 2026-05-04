import { useEffect, useState } from 'react'
import { Card, Row, Col, Statistic, Spin, message } from 'antd'
import {
  CameraOutlined,
  PictureOutlined,
  BugOutlined,
  AlertOutlined,
} from '@ant-design/icons'
import { stationApi, imageApi, speciesApi } from '../services/api'

const Home = () => {
  const [loading, setLoading] = useState(true)
  const [stats, setStats] = useState({
    stationCount: 0,
    imageCount: 0,
    speciesCount: 0,
    pendingCount: 0,
  })

  useEffect(() => {
    fetchStats()
  }, [])

  const fetchStats = async () => {
    try {
      setLoading(true)
      
      const [stationsRes, imagesRes, speciesRes, pendingRes] = await Promise.all([
        stationApi.list({ size: 1 }),
        imageApi.list({ size: 1 }),
        speciesApi.list(),
        imageApi.getPendingIdentifications(),
      ])

      setStats({
        stationCount: stationsRes.data.data?.total || 0,
        imageCount: imagesRes.data.data?.total || 0,
        speciesCount: speciesRes.data.data?.length || 0,
        pendingCount: pendingRes.data.data?.length || 0,
      })
    } catch (error) {
      message.error('获取统计数据失败')
    } finally {
      setLoading(false)
    }
  }

  return (
    <Spin spinning={loading}>
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} lg={6}>
          <Card className="stat-card">
            <Statistic
              title="监测站数量"
              value={stats.stationCount}
              prefix={<CameraOutlined style={{ color: '#1890ff' }} />}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="stat-card">
            <Statistic
              title="图像数量"
              value={stats.imageCount}
              prefix={<PictureOutlined style={{ color: '#52c41a' }} />}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="stat-card">
            <Statistic
              title="物种数量"
              value={stats.speciesCount}
              prefix={<BugOutlined style={{ color: '#722ed1' }} />}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="stat-card">
            <Statistic
              title="待标注图像"
              value={stats.pendingCount}
              prefix={<AlertOutlined style={{ color: '#fa8c16' }} />}
              valueStyle={{ color: stats.pendingCount > 0 ? '#fa8c16' : '#52c41a' }}
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: 24 }}>
        <Col xs={24} lg={12}>
          <Card title="快速开始" className="card-shadow">
            <p>欢迎使用野生动物红外相机监测数据管理系统！</p>
            <p>您可以：</p>
            <ul>
              <li>管理监测站位置和配置</li>
              <li>查看和标注图像数据</li>
              <li>浏览物种目录</li>
              <li>查看数据统计报表</li>
              <li>记录站点巡检信息</li>
            </ul>
          </Card>
        </Col>
        <Col xs={24} lg={12}>
          <Card title="系统说明" className="card-shadow">
            <p><strong>主要功能：</strong></p>
            <ul>
              <li>支持地图展示监测站位置</li>
              <li>支持图像批量标注</li>
              <li>支持AI辅助识别结果确认</li>
              <li>自动计算物种丰富度指数</li>
              <li>活动节律分析</li>
              <li>保护物种自动预警</li>
            </ul>
          </Card>
        </Col>
      </Row>
    </Spin>
  )
}

export default Home
