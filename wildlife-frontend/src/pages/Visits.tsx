import { useEffect, useState } from 'react'
import {
  Card,
  Table,
  Button,
  Modal,
  Form,
  Select,
  DatePicker,
  InputNumber,
  Input,
  Switch,
  message,
  Spin,
  Tag,
  Space,
  Descriptions,
  Divider,
  Drawer,
  Popconfirm,
} from 'antd'
import { PlusOutlined, EyeOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { StationVisit, CameraStation, VisitPurpose } from '../types'
import { visitApi, stationApi } from '../services/api'
import dayjs from 'dayjs'

const { Option } = Select
const { TextArea } = Input

const Visits = () => {
  const [loading, setLoading] = useState(false)
  const [visits, setVisits] = useState<StationVisit[]>([])
  const [stations, setStations] = useState<CameraStation[]>([])
  const [total, setTotal] = useState(0)
  const [currentPage, setCurrentPage] = useState(1)
  const [pageSize, setPageSize] = useState(10)

  const [modalVisible, setModalVisible] = useState(false)
  const [detailDrawerVisible, setDetailDrawerVisible] = useState(false)
  const [selectedVisit, setSelectedVisit] = useState<StationVisit | null>(null)
  const [form] = Form.useForm()

  const purposeOptions = [
    { label: '安装', value: 'SETUP' },
    { label: '维护', value: 'MAINTENANCE' },
    { label: '回收', value: 'RETRIEVAL' },
    { label: '数据下载', value: 'DATA_DOWNLOAD' },
  ]

  const purposeLabels: Record<VisitPurpose, string> = {
    SETUP: '安装',
    MAINTENANCE: '维护',
    RETRIEVAL: '回收',
    DATA_DOWNLOAD: '数据下载',
  }

  const purposeColors: Record<VisitPurpose, string> = {
    SETUP: 'blue',
    MAINTENANCE: 'orange',
    RETRIEVAL: 'default',
    DATA_DOWNLOAD: 'green',
  }

  useEffect(() => {
    fetchVisits()
    fetchStations()
  }, [currentPage, pageSize])

  const fetchVisits = async () => {
    try {
      setLoading(true)
      const response = await visitApi.list({ page: currentPage, size: pageSize })
      if (response.data.success) {
        setVisits(response.data.data?.records || [])
        setTotal(response.data.data?.total || 0)
      }
    } catch (error) {
      message.error('获取巡检记录失败')
    } finally {
      setLoading(false)
    }
  }

  const fetchStations = async () => {
    try {
      const response = await stationApi.list({ size: 100 })
      if (response.data.success) {
        setStations(response.data.data?.records || [])
      }
    } catch (error) {
      console.error('获取站点列表失败')
    }
  }

  const handleCreate = () => {
    form.resetFields()
    setModalVisible(true)
  }

  const viewDetail = (visit: StationVisit) => {
    setSelectedVisit(visit)
    setDetailDrawerVisible(true)
  }

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields()
      const stationId = values.stationId
      const data = {
        ...values,
        visitDate: values.visitDate?.format('YYYY-MM-DD'),
      }

      const response = await visitApi.create(stationId, data)
      if (response.data.success) {
        message.success('巡检记录已保存')
        setModalVisible(false)
        fetchVisits()
      }
    } catch (error: any) {
      message.error(error.response?.data?.message || '保存失败')
    }
  }

  const columns: ColumnsType<StationVisit> = [
    {
      title: '站点',
      dataIndex: 'stationId',
      key: 'stationId',
      render: (stationId) => {
        const station = stations.find((s) => s.id === stationId)
        return station?.stationCode || stationId
      },
    },
    {
      title: '巡检日期',
      dataIndex: 'visitDate',
      key: 'visitDate',
    },
    {
      title: '巡检目的',
      dataIndex: 'purpose',
      key: 'purpose',
      render: (purpose) => (
        <Tag color={purposeColors[purpose]}>{purposeLabels[purpose]}</Tag>
      ),
    },
    {
      title: '电池电量',
      dataIndex: 'batteryLevel',
      key: 'batteryLevel',
      render: (level) => (
        <Tag color={level > 50 ? 'green' : level > 20 ? 'orange' : 'red'}>
          {level}%
        </Tag>
      ),
    },
    {
      title: 'SD卡已用',
      dataIndex: 'sdCardUsedGb',
      key: 'sdCardUsedGb',
      render: (used) => `${used || 0} GB`,
    },
    {
      title: '更换电池',
      dataIndex: 'batteriesReplaced',
      key: 'batteriesReplaced',
      render: (replaced) => <Tag color={replaced ? 'green' : 'default'}>{replaced ? '是' : '否'}</Tag>,
    },
    {
      title: '更换SD卡',
      dataIndex: 'imagesReplaced',
      key: 'imagesReplaced',
      render: (replaced) => <Tag color={replaced ? 'green' : 'default'}>{replaced ? '是' : '否'}</Tag>,
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Button type="link" size="small" icon={<EyeOutlined />} onClick={() => viewDetail(record)}>
          详情
        </Button>
      ),
    },
  ]

  return (
    <div>
      <Card
        title="站点巡检"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={handleCreate}>
            新增巡检记录
          </Button>
        }
      >
        <Table
          columns={columns}
          dataSource={visits}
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

      <Modal
        title="新增巡检记录"
        width={720}
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
        okText="保存"
        cancelText="取消"
      >
        <Form form={form} layout="vertical">
          <Form.Item name="stationId" label="站点" rules={[{ required: true, message: '请选择站点' }]}>
            <Select placeholder="请选择站点">
              {stations.map((s) => (
                <Option key={s.id} value={s.id}>
                  {s.stationCode}
                  {s.needsMaintenance && <Tag color="orange" style={{ marginLeft: 8 }}>需要维护</Tag>}
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item name="visitDate" label="巡检日期" rules={[{ required: true, message: '请选择日期' }]}>
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>

          <Form.Item name="purpose" label="巡检目的" rules={[{ required: true, message: '请选择巡检目的' }]}>
            <Select placeholder="请选择巡检目的" options={purposeOptions} />
          </Form.Item>

          <Divider>设备状态检查</Divider>

          <Form.Item name="cameraStatus" label="相机状态">
            <Input placeholder="描述相机工作状态" />
          </Form.Item>

          <Form.Item name="batteryLevel" label="电池电量 (%)">
            <InputNumber style={{ width: '100%' }} min={0} max={100} placeholder="0-100" />
          </Form.Item>

          <Form.Item name="sdCardStatus" label="SD卡状态">
            <Input placeholder="描述SD卡状态" />
          </Form.Item>

          <Form.Item name="sdCardUsedGb" label="SD卡已用空间 (GB)">
            <InputNumber style={{ width: '100%' }} min={0} placeholder="已用空间" />
          </Form.Item>

          <Divider>维护操作</Divider>

          <Form.Item name="batteriesReplaced" label="是否更换电池" valuePropName="checked">
            <Switch checkedChildren="是" unCheckedChildren="否" />
          </Form.Item>

          <Form.Item name="imagesReplaced" label="是否更换SD卡" valuePropName="checked">
            <Switch checkedChildren="是" unCheckedChildren="否" />
          </Form.Item>

          <Divider>备注信息</Divider>

          <Form.Item name="notes" label="巡检备注">
            <TextArea rows={3} placeholder="记录巡检过程中的发现和问题" />
          </Form.Item>

          <Form.Item name="wildlifeSigns" label="现场动物痕迹">
            <TextArea rows={3} placeholder="记录发现的动物粪便、足迹、巢穴等痕迹" />
          </Form.Item>
        </Form>
      </Modal>

      <Drawer
        title="巡检记录详情"
        width={640}
        open={detailDrawerVisible}
        onClose={() => setDetailDrawerVisible(false)}
      >
        {selectedVisit && (
          <div>
            <Descriptions bordered column={2}>
              <Descriptions.Item label="站点">
                {stations.find((s) => s.id === selectedVisit.stationId)?.stationCode ||
                  selectedVisit.stationId}
              </Descriptions.Item>
              <Descriptions.Item label="巡检日期">{selectedVisit.visitDate}</Descriptions.Item>
              <Descriptions.Item label="巡检目的">
                <Tag color={purposeColors[selectedVisit.purpose]}>
                  {purposeLabels[selectedVisit.purpose]}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="电池电量">
                <Tag color={selectedVisit.batteryLevel > 50 ? 'green' : selectedVisit.batteryLevel > 20 ? 'orange' : 'red'}>
                  {selectedVisit.batteryLevel}%
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="相机状态">{selectedVisit.cameraStatus || '-'}</Descriptions.Item>
              <Descriptions.Item label="SD卡状态">{selectedVisit.sdCardStatus || '-'}</Descriptions.Item>
              <Descriptions.Item label="SD卡已用">{selectedVisit.sdCardUsedGb || 0} GB</Descriptions.Item>
              <Descriptions.Item label="更换电池">
                <Tag color={selectedVisit.batteriesReplaced ? 'green' : 'default'}>
                  {selectedVisit.batteriesReplaced ? '是' : '否'}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="更换SD卡">
                <Tag color={selectedVisit.imagesReplaced ? 'green' : 'default'}>
                  {selectedVisit.imagesReplaced ? '是' : '否'}
                </Tag>
              </Descriptions.Item>
            </Descriptions>

            {selectedVisit.notes && (
              <>
                <Divider>巡检备注</Divider>
                <Card size="small">{selectedVisit.notes}</Card>
              </>
            )}

            {selectedVisit.wildlifeSigns && (
              <>
                <Divider>现场动物痕迹</Divider>
                <Card size="small">{selectedVisit.wildlifeSigns}</Card>
              </>
            )}
          </div>
        )}
      </Drawer>
    </div>
  )
}

export default Visits
