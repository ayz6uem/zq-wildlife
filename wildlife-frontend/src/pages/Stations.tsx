import { useEffect, useState } from 'react'
import {
  Card,
  Table,
  Button,
  Drawer,
  Form,
  Input,
  Select,
  DatePicker,
  InputNumber,
  Modal,
  message,
  Spin,
  Tag,
  Space,
  Divider,
  Descriptions,
  Tabs,
} from 'antd'
import { PlusOutlined, EditOutlined, EyeOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { CameraStation, StationMapDTO, StationStatus } from '../types'
import { stationApi, projectApi, visitApi } from '../services/api'
import dayjs from 'dayjs'

const { TabPane } = Tabs

const Stations = () => {
  const [loading, setLoading] = useState(false)
  const [stations, setStations] = useState<CameraStation[]>([])
  const [mapStations, setMapStations] = useState<StationMapDTO[]>([])
  const [projects, setProjects] = useState<any[]>([])
  const [total, setTotal] = useState(0)
  const [currentPage, setCurrentPage] = useState(1)
  const [pageSize, setPageSize] = useState(10)

  const [drawerVisible, setDrawerVisible] = useState(false)
  const [detailDrawerVisible, setDetailDrawerVisible] = useState(false)
  const [selectedStation, setSelectedStation] = useState<CameraStation | null>(null)
  const [form] = Form.useForm()
  const [isEditing, setIsEditing] = useState(false)

  const statusColors: Record<StationStatus, string> = {
    ACTIVE: 'green',
    INACTIVE: 'default',
    MAINTENANCE: 'orange',
    DAMAGED: 'red',
    STOLEN: 'red',
  }

  const statusLabels: Record<StationStatus, string> = {
    ACTIVE: '活跃',
    INACTIVE: '非活跃',
    MAINTENANCE: '维护中',
    DAMAGED: '损坏',
    STOLEN: '丢失',
  }

  const habitatTypeOptions = [
    { label: '森林', value: 'FOREST' },
    { label: '草原', value: 'GRASSLAND' },
    { label: '湿地', value: 'WETLAND' },
    { label: '沙漠', value: 'DESERT' },
    { label: '河岸带', value: 'RIPARIAN' },
    { label: '岩石区', value: 'ROCKY' },
  ]

  const statusOptions = [
    { label: '活跃', value: 'ACTIVE' },
    { label: '非活跃', value: 'INACTIVE' },
    { label: '维护中', value: 'MAINTENANCE' },
    { label: '损坏', value: 'DAMAGED' },
    { label: '丢失', value: 'STOLEN' },
  ]

  const baitTypeOptions = [
    { label: '无', value: 'NONE' },
    { label: '猫薄荷', value: 'CATNIP' },
    { label: '鱼油', value: 'FISH_OIL' },
    { label: '声音诱饵', value: 'SOUND_LURE' },
  ]

  useEffect(() => {
    fetchStations()
    fetchProjects()
    fetchMapStations()
  }, [currentPage, pageSize])

  const fetchStations = async () => {
    try {
      setLoading(true)
      const response = await stationApi.list({ page: currentPage, size: pageSize })
      if (response.data.success) {
        setStations(response.data.data?.records || [])
        setTotal(response.data.data?.total || 0)
      }
    } catch (error) {
      message.error('获取站点列表失败')
    } finally {
      setLoading(false)
    }
  }

  const fetchMapStations = async () => {
    try {
      const response = await stationApi.getMapStations()
      if (response.data.success) {
        setMapStations(response.data.data || [])
      }
    } catch (error) {
      console.error('获取地图站点数据失败')
    }
  }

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

  const columns: ColumnsType<CameraStation> = [
    {
      title: '站点编号',
      dataIndex: 'stationCode',
      key: 'stationCode',
    },
    {
      title: '所属项目',
      dataIndex: 'projectId',
      key: 'projectId',
      render: (projectId) => {
        const project = projects.find((p) => p.id === projectId)
        return project?.name || projectId
      },
    },
    {
      title: '栖息地类型',
      dataIndex: 'habitatType',
      key: 'habitatType',
      render: (type) => {
        const option = habitatTypeOptions.find((o) => o.value === type)
        return option?.label || type
      },
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status: StationStatus, record) => (
        <Space>
          <Tag color={statusColors[status]}>{statusLabels[status]}</Tag>
          {record.needsMaintenance && <Tag color="orange">需要维护</Tag>}
        </Space>
      ),
    },
    {
      title: '最后检查日期',
      dataIndex: 'lastCheckDate',
      key: 'lastCheckDate',
      render: (date) => date || '-',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EyeOutlined />} onClick={() => viewDetail(record)}>
            详情
          </Button>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => editStation(record)}>
            编辑
          </Button>
        </Space>
      ),
    },
  ]

  const viewDetail = (station: CameraStation) => {
    setSelectedStation(station)
    setDetailDrawerVisible(true)
  }

  const editStation = (station: CameraStation) => {
    setSelectedStation(station)
    setIsEditing(true)
    form.setFieldsValue({
      ...station,
      installationDate: station.installationDate ? dayjs(station.installationDate) : null,
      lastCheckDate: station.lastCheckDate ? dayjs(station.lastCheckDate) : null,
    })
    setDrawerVisible(true)
  }

  const createStation = () => {
    setIsEditing(false)
    setSelectedStation(null)
    form.resetFields()
    setDrawerVisible(true)
  }

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields()
      const data = {
        ...values,
        installationDate: values.installationDate?.format('YYYY-MM-DD'),
        lastCheckDate: values.lastCheckDate?.format('YYYY-MM-DD'),
        location: values.latitude && values.longitude
          ? {
              latitude: values.latitude,
              longitude: values.longitude,
              altitude: values.altitude,
            }
          : undefined,
      }

      if (isEditing && selectedStation) {
        const response = await stationApi.update(selectedStation.id, data)
        if (response.data.success) {
          message.success('更新成功')
          setDrawerVisible(false)
          fetchStations()
        }
      } else {
        const response = await stationApi.create(data)
        if (response.data.success) {
          message.success('创建成功')
          setDrawerVisible(false)
          fetchStations()
        }
      }
    } catch (error: any) {
      message.error(error.response?.data?.message || '操作失败')
    }
  }

  return (
    <div>
      <Card
        title="监测站管理"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={createStation}>
            新建站点
          </Button>
        }
      >
        <Table
          columns={columns}
          dataSource={stations}
          rowKey="id"
          loading={loading}
          pagination={{
            current: currentPage,
            pageSize,
            total,
            showSizeChanger: true,
            showTotal: (total) => `共 ${total} 条记录`,
            onChange: (page, size) => {
              setCurrentPage(page)
              setPageSize(size)
            },
          }}
        />
      </Card>

      <Drawer
        title={isEditing ? '编辑站点' : '新建站点'}
        width={640}
        open={drawerVisible}
        onClose={() => setDrawerVisible(false)}
        extra={
          <Space>
            <Button onClick={() => setDrawerVisible(false)}>取消</Button>
            <Button type="primary" onClick={handleSubmit}>
              确定
            </Button>
          </Space>
        }
      >
        <Form form={form} layout="vertical">
          <Form.Item name="projectId" label="所属项目" rules={[{ required: true, message: '请选择项目' }]}>
            <Select placeholder="请选择项目">
              {projects.map((p) => (
                <Select.Option key={p.id} value={p.id}>
                  {p.name}
                </Select.Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item name="stationCode" label="站点编号">
            <Input placeholder="留空将自动生成" />
          </Form.Item>

          <Divider>位置信息</Divider>

          <Form.Item label="经纬度">
            <Input.Group compact>
              <Form.Item name="latitude" noStyle>
                <InputNumber style={{ width: '50%' }} placeholder="纬度" min={-90} max={90} step={0.000001} />
              </Form.Item>
              <Form.Item name="longitude" noStyle>
                <InputNumber style={{ width: '50%' }} placeholder="经度" min={-180} max={180} step={0.000001} />
              </Form.Item>
            </Input.Group>
          </Form.Item>

          <Form.Item name="altitude" label="海拔 (m)">
            <InputNumber style={{ width: '100%' }} placeholder="海拔高度" min={-500} max={9000} />
          </Form.Item>

          <Divider>环境参数</Divider>

          <Form.Item name="habitatType" label="栖息地类型" rules={[{ required: true, message: '请选择栖息地类型' }]}>
            <Select placeholder="请选择栖息地类型" options={habitatTypeOptions} />
          </Form.Item>

          <Form.Item name="canopyCover" label="林冠覆盖率 (%)">
            <InputNumber style={{ width: '100%' }} min={0} max={100} />
          </Form.Item>

          <Form.Item name="distanceToWater" label="距水源距离 (m)">
            <InputNumber style={{ width: '100%' }} min={0} />
          </Form.Item>

          <Form.Item name="distanceToRoad" label="距道路距离 (m)">
            <InputNumber style={{ width: '100%' }} min={0} />
          </Form.Item>

          <Divider>相机安装参数</Divider>

          <Form.Item name="installationDate" label="安装日期">
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>

          <Form.Item name="cameraModel" label="相机型号">
            <Input placeholder="相机型号" />
          </Form.Item>

          <Form.Item name="cameraHeight" label="安装高度 (cm)">
            <InputNumber style={{ width: '100%' }} min={0} />
          </Form.Item>

          <Form.Item name="cameraAngle" label="相机角度">
            <InputNumber style={{ width: '100%' }} placeholder="角度" min={-90} max={90} />
          </Form.Item>

          <Form.Item name="baitType" label="诱饵类型">
            <Select placeholder="请选择诱饵类型" options={baitTypeOptions} />
          </Form.Item>

          <Form.Item name="lureDescription" label="诱饵描述">
            <Input.TextArea rows={3} placeholder="诱饵详细描述" />
          </Form.Item>

          <Form.Item name="status" label="状态">
            <Select placeholder="请选择状态" options={statusOptions} />
          </Form.Item>

          <Form.Item name="lastCheckDate" label="最后检查日期">
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
        </Form>
      </Drawer>

      <Drawer
        title="站点详情"
        width={720}
        open={detailDrawerVisible}
        onClose={() => setDetailDrawerVisible(false)}
        className="detail-drawer"
      >
        {selectedStation && (
          <Tabs defaultActiveKey="info">
            <TabPane tab="基本信息" key="info">
              <Descriptions bordered column={2}>
                <Descriptions.Item label="站点编号">{selectedStation.stationCode}</Descriptions.Item>
                <Descriptions.Item label="状态">
                  <Tag color={statusColors[selectedStation.status]}>
                    {statusLabels[selectedStation.status]}
                  </Tag>
                </Descriptions.Item>
                <Descriptions.Item label="栖息地类型">
                  {habitatTypeOptions.find((o) => o.value === selectedStation.habitatType)?.label ||
                    selectedStation.habitatType}
                </Descriptions.Item>
                <Descriptions.Item label="林冠覆盖率">{selectedStation.canopyCover}%</Descriptions.Item>
                <Descriptions.Item label="距水源距离">{selectedStation.distanceToWater}m</Descriptions.Item>
                <Descriptions.Item label="距道路距离">{selectedStation.distanceToRoad}m</Descriptions.Item>
                <Descriptions.Item label="相机型号">{selectedStation.cameraModel}</Descriptions.Item>
                <Descriptions.Item label="安装高度">{selectedStation.cameraHeight}cm</Descriptions.Item>
                <Descriptions.Item label="安装日期">{selectedStation.installationDate || '-'}</Descriptions.Item>
                <Descriptions.Item label="最后检查日期">{selectedStation.lastCheckDate || '-'}</Descriptions.Item>
              </Descriptions>
            </TabPane>
            <TabPane tab="部署历史" key="deployment">
              <p>部署历史信息</p>
            </TabPane>
            <TabPane tab="巡检记录" key="visit">
              <p>巡检记录信息</p>
            </TabPane>
          </Tabs>
        )}
      </Drawer>
    </div>
  )
}

export default Stations
