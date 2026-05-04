import { useEffect, useState } from 'react'
import {
  Card,
  Row,
  Col,
  Statistic,
  Spin,
  message,
  Table,
  Button,
  Select,
  Space,
  Tag,
  Descriptions,
  Divider,
  Empty,
} from 'antd'
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  RadarChart,
  PolarGrid,
  PolarAngleAxis,
  PolarRadiusAxis,
  Radar,
} from 'recharts'
import type { ColumnsType } from 'antd/es/table'
import type {
  SpeciesRichnessDTO,
  RelativeAbundanceDTO,
  ProtectedSpeciesDTO,
  ActivityPatternDTO,
  Species,
} from '../types'
import { statisticsApi, speciesApi, projectApi } from '../services/api'
import { DownloadOutlined } from '@ant-design/icons'

const { Option } = Select

const COLORS = ['#0088FE', '#00C49F', '#FFBB28', '#FF8042', '#8884d8', '#82ca9d', '#ffc658', '#ff7300']

const Statistics = () => {
  const [loading, setLoading] = useState(false)
  const [speciesRichness, setSpeciesRichness] = useState<SpeciesRichnessDTO | null>(null)
  const [relativeAbundance, setRelativeAbundance] = useState<RelativeAbundanceDTO[]>([])
  const [protectedSpecies, setProtectedSpecies] = useState<ProtectedSpeciesDTO[]>([])
  const [selectedSpecies, setSelectedSpecies] = useState<number | null>(null)
  const [activityPattern, setActivityPattern] = useState<ActivityPatternDTO | null>(null)
  const [speciesList, setSpeciesList] = useState<Species[]>([])
  const [projects, setProjects] = useState<any[]>([])
  const [selectedProject, setSelectedProject] = useState<number | null>(null)

  useEffect(() => {
    fetchProjects()
    fetchSpeciesList()
    fetchStatistics()
  }, [selectedProject])

  useEffect(() => {
    if (selectedSpecies) {
      fetchActivityPattern(selectedSpecies)
    }
  }, [selectedSpecies])

  const fetchProjects = async () => {
    try {
      const response = await projectApi.list(1, 100)
      if (response.data.success) {
        setProjects(response.data.data?.records || [])
      }
    } catch (error) {
      console.error('获取项目列表失败')
    }
  }

  const fetchSpeciesList = async () => {
    try {
      const response = await speciesApi.list()
      if (response.data.success) {
        setSpeciesList(response.data.data || [])
      }
    } catch (error) {
      console.error('获取物种列表失败')
    }
  }

  const fetchStatistics = async () => {
    try {
      setLoading(true)
      const [richnessRes, abundanceRes, protectedRes] = await Promise.all([
        statisticsApi.getSpeciesRichness(selectedProject || undefined),
        statisticsApi.getRelativeAbundance(selectedProject || undefined),
        statisticsApi.getProtectedSpecies(),
      ])

      if (richnessRes.data.success) {
        setSpeciesRichness(richnessRes.data.data || null)
      }
      if (abundanceRes.data.success) {
        setRelativeAbundance(abundanceRes.data.data || [])
      }
      if (protectedRes.data.success) {
        setProtectedSpecies(protectedRes.data.data || [])
      }
    } catch (error) {
      message.error('获取统计数据失败')
    } finally {
      setLoading(false)
    }
  }

  const fetchActivityPattern = async (speciesId: number) => {
    try {
      const response = await speciesApi.getActivityPattern(speciesId)
      if (response.data.success) {
        setActivityPattern(response.data.data || null)
      }
    } catch (error) {
      console.error('获取活动节律数据失败')
    }
  }

  const handleExport = async () => {
    try {
      const response = await statisticsApi.export({ projectId: selectedProject || undefined })
      const blob = new Blob([response.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `wildlife-stats-${Date.now()}.xlsx`
      link.click()
      window.URL.revokeObjectURL(url)
      message.success('导出成功')
    } catch (error) {
      message.error('导出失败')
    }
  }

  const getAbundanceChartData = () => {
    return relativeAbundance.slice(0, 10).map((item, index) => ({
      name: item.commonName,
      count: item.detectionCount,
      relativeAbundance: item.relativeAbundance.toNumber(),
      fill: COLORS[index % COLORS.length],
    }))
  }

  const getHourlyChartData = () => {
    if (!activityPattern) return []
    return activityPattern.hourlyDistribution.map((count, hour) => ({
      hour: `${hour}:00`,
      hourNum: hour,
      count,
    }))
  }

  const getActivityRadarData = () => {
    if (!activityPattern) return []
    return [
      {
        subject: '昼行性',
        value: activityPattern.diurnalPercent,
        fullMark: 100,
      },
      {
        subject: '夜行性',
        value: activityPattern.nocturnalPercent,
        fullMark: 100,
      },
      {
        subject: '晨昏性',
        value: activityPattern.crepuscularPercent,
        fullMark: 100,
      },
    ]
  }

  const protectedColumns: ColumnsType<ProtectedSpeciesDTO> = [
    {
      title: '物种名称',
      dataIndex: 'commonName',
      key: 'commonName',
    },
    {
      title: '保护等级',
      dataIndex: 'conservationStatus',
      key: 'conservationStatus',
      render: (status) => {
        const color = ['CR', 'EN'].includes(status) ? 'red' : 'orange'
        return <Tag color={color}>{status}</Tag>
      },
    },
    {
      title: '检测次数',
      dataIndex: 'detectionCount',
      key: 'detectionCount',
    },
  ]

  return (
    <div>
      <Card
        title="数据统计"
        extra={
          <Space>
            <Select
              placeholder="选择项目"
              style={{ width: 200 }}
              allowClear
              onChange={setSelectedProject}
            >
              {projects.map((p) => (
                <Option key={p.id} value={p.id}>
                  {p.name}
                </Option>
              ))}
            </Select>
            <Button icon={<DownloadOutlined />} onClick={handleExport}>
              导出数据
            </Button>
          </Space>
        }
      >
        <Spin spinning={loading}>
          <Row gutter={[16, 16]}>
            <Col xs={24} sm={12} lg={6}>
              <Card className="stat-card">
                <Statistic
                  title="物种丰富度 (Shannon-Wiener)"
                  value={speciesRichness?.shannonWienerIndex || 0}
                  precision={4}
                  valueStyle={{ color: '#1890ff' }}
                />
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={6}>
              <Card className="stat-card">
                <Statistic
                  title="辛普森指数 (Simpson)"
                  value={speciesRichness?.simpsonIndex || 0}
                  precision={4}
                  valueStyle={{ color: '#52c41a' }}
                />
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={6}>
              <Card className="stat-card">
                <Statistic
                  title="均匀度指数 (Pielou)"
                  value={speciesRichness?.pielouEvenness || 0}
                  precision={4}
                  valueStyle={{ color: '#722ed1' }}
                />
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={6}>
              <Card className="stat-card">
                <Statistic
                  title="物种数量"
                  value={speciesRichness?.speciesCount || 0}
                  valueStyle={{ color: '#fa8c16' }}
                />
              </Card>
            </Col>
          </Row>

          <Divider />

          <Row gutter={[16, 16]}>
            <Col xs={24} lg={12}>
              <Card title="相对丰度分布" className="chart-container">
                {relativeAbundance.length > 0 ? (
                  <ResponsiveContainer width="100%" height={300}>
                    <BarChart data={getAbundanceChartData()}>
                      <CartesianGrid strokeDasharray="3 3" />
                      <XAxis dataKey="name" angle={-45} textAnchor="end" height={80} />
                      <YAxis />
                      <Tooltip />
                      <Legend />
                      <Bar dataKey="count" fill="#8884d8" name="检测次数" />
                    </BarChart>
                  </ResponsiveContainer>
                ) : (
                  <Empty description="暂无数据" />
                )}
              </Card>
            </Col>
            <Col xs={24} lg={12}>
              <Card title="物种丰度占比" className="chart-container">
                {relativeAbundance.length > 0 ? (
                  <ResponsiveContainer width="100%" height={300}>
                    <PieChart>
                      <Pie
                        data={getAbundanceChartData()}
                        cx="50%"
                        cy="50%"
                        labelLine={false}
                        label={({ name, percent }) => `${name}: ${(percent * 100).toFixed(0)}%`}
                        outerRadius={100}
                        fill="#8884d8"
                        dataKey="count"
                      >
                        {getAbundanceChartData().map((entry, index) => (
                          <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                        ))}
                      </Pie>
                      <Tooltip />
                    </PieChart>
                  </ResponsiveContainer>
                ) : (
                  <Empty description="暂无数据" />
                )}
              </Card>
            </Col>
          </Row>

          <Divider />

          <Card title="保护物种统计" style={{ marginBottom: 16 }}>
            {protectedSpecies.length > 0 ? (
              <Table
                columns={protectedColumns}
                dataSource={protectedSpecies}
                rowKey="speciesId"
                pagination={false}
              />
            ) : (
              <Empty description="暂无保护物种数据" />
            )}
          </Card>

          <Divider />

          <Card
            title="活动节律分析"
            extra={
              <Select
                placeholder="选择物种"
                style={{ width: 200 }}
                allowClear
                onChange={(value) => setSelectedSpecies(value || null)}
              >
                {speciesList.map((s) => (
                  <Option key={s.id} value={s.id}>
                    {s.commonName}
                  </Option>
                ))}
              </Select>
            }
          >
            {activityPattern ? (
              <Row gutter={[16, 16]}>
                <Col xs={24} lg={8}>
                  <Descriptions bordered column={1}>
                    <Descriptions.Item label="物种名称">
                      {activityPattern.speciesName}
                    </Descriptions.Item>
                    <Descriptions.Item label="总检测次数">
                      {activityPattern.totalDetections}
                    </Descriptions.Item>
                    <Descriptions.Item label="活动高峰">
                      {activityPattern.peakActivityHour}:00
                    </Descriptions.Item>
                    <Descriptions.Item label="昼行性占比">
                      <Tag color="gold">{activityPattern.diurnalPercent.toFixed(1)}%</Tag>
                    </Descriptions.Item>
                    <Descriptions.Item label="夜行性占比">
                      <Tag color="purple">{activityPattern.nocturnalPercent.toFixed(1)}%</Tag>
                    </Descriptions.Item>
                    <Descriptions.Item label="晨昏性占比">
                      <Tag color="orange">{activityPattern.crepuscularPercent.toFixed(1)}%</Tag>
                    </Descriptions.Item>
                  </Descriptions>
                </Col>
                <Col xs={24} lg={8}>
                  <Card title="24小时活动分布" className="chart-container">
                    <ResponsiveContainer width="100%" height={250}>
                      <BarChart data={getHourlyChartData()}>
                        <CartesianGrid strokeDasharray="3 3" />
                        <XAxis dataKey="hour" tick={{ fontSize: 10 }} interval={2} />
                        <YAxis />
                        <Tooltip />
                        <Bar dataKey="count" fill="#8884d8" name="检测次数" />
                      </BarChart>
                    </ResponsiveContainer>
                  </Card>
                </Col>
                <Col xs={24} lg={8}>
                  <Card title="活动模式雷达图" className="chart-container">
                    <ResponsiveContainer width="100%" height={250}>
                      <RadarChart data={getActivityRadarData()}>
                        <PolarGrid />
                        <PolarAngleAxis dataKey="subject" />
                        <PolarRadiusAxis angle={30} domain={[0, 100]} />
                        <Radar
                          name="活动模式"
                          dataKey="value"
                          stroke="#8884d8"
                          fill="#8884d8"
                          fillOpacity={0.6}
                        />
                        <Tooltip />
                      </RadarChart>
                    </ResponsiveContainer>
                  </Card>
                </Col>
              </Row>
            ) : (
              <Empty description="请选择物种查看活动节律" />
            )}
          </Card>
        </Spin>
      </Card>
    </div>
  )
}

export default Statistics
