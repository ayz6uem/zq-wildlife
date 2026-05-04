import { useEffect, useState } from 'react'
import {
  Card,
  Row,
  Col,
  Tag,
  Spin,
  message,
  Empty,
  Button,
  Drawer,
  Descriptions,
  Divider,
  Select,
  Input,
  Space,
  Badge,
  Modal,
  Form,
  InputNumber,
} from 'antd'
import { EyeOutlined, PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons'
import type { Species, ConservationStatus, BodySize, ActivityPattern } from '../types'
import { speciesApi } from '../services/api'

const { Option } = Select
const { Search } = Input

const conservationStatusOptions = [
  { label: '无危 (LC)', value: 'LC', color: 'green' },
  { label: '近危 (NT)', value: 'NT', color: 'lime' },
  { label: '易危 (VU)', value: 'VU', color: 'gold' },
  { label: '濒危 (EN)', value: 'EN', color: 'orange' },
  { label: '极危 (CR)', value: 'CR', color: 'red' },
  { label: '野外灭绝 (EW)', value: 'EW', color: 'purple' },
  { label: '灭绝 (EX)', value: 'EX', color: 'default' },
]

const activityPatternOptions = [
  { label: '昼行性', value: 'DIURNAL', desc: '主要在白天活动' },
  { label: '夜行性', value: 'NOCTURNAL', desc: '主要在夜间活动' },
  { label: '晨昏性', value: 'CREPUSCULAR', desc: '主要在晨昏活动' },
  { label: '昼夜皆可', value: 'CATHMERAL', desc: '在昼夜均可活动' },
]

const bodySizeOptions = [
  { label: '小型', value: 'SMALL' },
  { label: '中型', value: 'MEDIUM' },
  { label: '大型', value: 'LARGE' },
]

const conservationStatusColors: Record<ConservationStatus, string> = {
  LC: 'green',
  NT: 'lime',
  VU: 'gold',
  EN: 'orange',
  CR: 'red',
  EW: 'purple',
  EX: 'default',
}

const conservationStatusLabels: Record<ConservationStatus, string> = {
  LC: '无危',
  NT: '近危',
  VU: '易危',
  EN: '濒危',
  CR: '极危',
  EW: '野外灭绝',
  EX: '灭绝',
}

const activityPatternLabels: Record<ActivityPattern, string> = {
  DIURNAL: '昼行性',
  NOCTURNAL: '夜行性',
  CREPUSCULAR: '晨昏性',
  CATHMERAL: '昼夜皆可',
}

const Species = () => {
  const [loading, setLoading] = useState(false)
  const [speciesList, setSpeciesList] = useState<Species[]>([])
  const [filteredSpecies, setFilteredSpecies] = useState<Species[]>([])
  const [selectedSpecies, setSelectedSpecies] = useState<Species | null>(null)
  const [detailDrawerVisible, setDetailDrawerVisible] = useState(false)
  const [form] = Form.useForm()
  const [modalVisible, setModalVisible] = useState(false)
  const [isEditing, setIsEditing] = useState(false)
  const [searchText, setSearchText] = useState('')
  const [filterStatus, setFilterStatus] = useState<string>('')

  useEffect(() => {
    fetchSpecies()
  }, [])

  useEffect(() => {
    applyFilters()
  }, [speciesList, searchText, filterStatus])

  const fetchSpecies = async () => {
    try {
      setLoading(true)
      const response = await speciesApi.list()
      if (response.data.success) {
        setSpeciesList(response.data.data || [])
      }
    } catch (error) {
      message.error('获取物种列表失败')
    } finally {
      setLoading(false)
    }
  }

  const applyFilters = () => {
    let result = [...speciesList]

    if (searchText) {
      const text = searchText.toLowerCase()
      result = result.filter(
        (s) =>
          s.commonName.toLowerCase().includes(text) ||
          s.scientificName.toLowerCase().includes(text)
      )
    }

    if (filterStatus) {
      result = result.filter((s) => s.conservationStatus === filterStatus)
    }

    setFilteredSpecies(result)
  }

  const viewDetail = (species: Species) => {
    setSelectedSpecies(species)
    setDetailDrawerVisible(true)
  }

  const handleCreate = () => {
    setIsEditing(false)
    setSelectedSpecies(null)
    form.resetFields()
    setModalVisible(true)
  }

  const handleEdit = (species: Species) => {
    setIsEditing(true)
    setSelectedSpecies(species)
    form.setFieldsValue(species)
    setModalVisible(true)
  }

  const handleDelete = (species: Species) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定要删除物种 "${species.commonName}" 吗？`,
      okText: '确定',
      cancelText: '取消',
      onOk: async () => {
        try {
          const response = await speciesApi.delete(species.id)
          if (response.data.success) {
            message.success('删除成功')
            fetchSpecies()
          }
        } catch (error) {
          message.error('删除失败')
        }
      },
    })
  }

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields()
      if (isEditing && selectedSpecies) {
        const response = await speciesApi.update(selectedSpecies.id, values)
        if (response.data.success) {
          message.success('更新成功')
          setModalVisible(false)
          fetchSpecies()
        }
      } else {
        const response = await speciesApi.create(values)
        if (response.data.success) {
          message.success('创建成功')
          setModalVisible(false)
          fetchSpecies()
        }
      }
    } catch (error: any) {
      message.error(error.response?.data?.message || '操作失败')
    }
  }

  const getStatusBadge = (status: ConservationStatus) => {
    const isHighPriority = ['CR', 'EN'].includes(status)
    return (
      <Badge
        status={
          status === 'CR' || status === 'EN'
            ? 'error'
            : status === 'VU'
            ? 'warning'
            : 'success'
        }
        text={<Tag color={conservationStatusColors[status]}>{conservationStatusLabels[status]}</Tag>}
      />
    )
  }

  return (
    <div>
      <Card
        title="物种目录"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={handleCreate}>
            新增物种
          </Button>
        }
      >
        <Space style={{ marginBottom: 16 }}>
          <Search
            placeholder="搜索物种名称或学名"
            style={{ width: 300 }}
            allowClear
            onSearch={(value) => setSearchText(value)}
            onChange={(e) => setSearchText(e.target.value)}
          />
          <Select
            placeholder="保护等级筛选"
            style={{ width: 150 }}
            allowClear
            onChange={setFilterStatus}
          >
            {conservationStatusOptions.map((opt) => (
              <Option key={opt.value} value={opt.value}>
                {opt.label}
              </Option>
            ))}
          </Select>
        </Space>

        <Spin spinning={loading}>
          {filteredSpecies.length > 0 ? (
            <Row gutter={[16, 16]}>
              {filteredSpecies.map((species) => (
                <Col xs={24} sm={12} md={8} lg={6} key={species.id}>
                  <Card
                    hoverable
                    className="species-card"
                    cover={
                      <div
                        style={{
                          height: 150,
                          background: `linear-gradient(135deg, #667eea 0%, #764ba2 100%)`,
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'center',
                          color: '#fff',
                          fontSize: 48,
                        }}
                      >
                        🐾
                      </div>
                    }
                    actions={[
                      <EyeOutlined key="view" onClick={() => viewDetail(species)} />,
                      <EditOutlined key="edit" onClick={() => handleEdit(species)} />,
                      <DeleteOutlined key="delete" onClick={() => handleDelete(species)} />,
                    ]}
                  >
                    <Card.Meta
                      title={
                        <Space>
                          {species.commonName}
                          {getStatusBadge(species.conservationStatus)}
                        </Space>
                      }
                      description={
                        <div>
                          <p style={{ fontStyle: 'italic', color: '#999' }}>
                            {species.scientificName}
                          </p>
                          <Space>
                            <Tag>{species.family}</Tag>
                            <Tag>{activityPatternLabels[species.activityPattern]}</Tag>
                          </Space>
                        </div>
                      }
                    />
                  </Card>
                </Col>
              ))}
            </Row>
          ) : (
            <Empty description="暂无物种数据" />
          )}
        </Spin>
      </Card>

      <Drawer
        title="物种详情"
        width={640}
        open={detailDrawerVisible}
        onClose={() => setDetailDrawerVisible(false)}
      >
        {selectedSpecies && (
          <div>
            <div
              style={{
                height: 200,
                background: `linear-gradient(135deg, #667eea 0%, #764ba2 100%)`,
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                color: '#fff',
                fontSize: 64,
                marginBottom: 24,
                borderRadius: 8,
              }}
            >
              🐾
            </div>

            <Descriptions title="基本信息" bordered column={2}>
              <Descriptions.Item label="中文名" span={2}>
                <Space>
                  {selectedSpecies.commonName}
                  {getStatusBadge(selectedSpecies.conservationStatus)}
                </Space>
              </Descriptions.Item>
              <Descriptions.Item label="学名" span={2}>
                <span style={{ fontStyle: 'italic' }}>{selectedSpecies.scientificName}</span>
              </Descriptions.Item>
              <Descriptions.Item label="科">{selectedSpecies.family}</Descriptions.Item>
              <Descriptions.Item label="目">{selectedSpecies.order}</Descriptions.Item>
              <Descriptions.Item label="体型">
                {bodySizeOptions.find((o) => o.value === selectedSpecies.bodySize)?.label}
              </Descriptions.Item>
              <Descriptions.Item label="活动模式">
                {activityPatternLabels[selectedSpecies.activityPattern]}
              </Descriptions.Item>
            </Descriptions>

            <Divider />

            <Descriptions title="IUCN保护等级" bordered column={1}>
              <Descriptions.Item label="保护等级">
                <Tag color={conservationStatusColors[selectedSpecies.conservationStatus]}>
                  {conservationStatusLabels[selectedSpecies.conservationStatus]} ({selectedSpecies.conservationStatus})
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="描述">
                {selectedSpecies.description || '暂无描述'}
              </Descriptions.Item>
            </Descriptions>
          </div>
        )}
      </Drawer>

      <Modal
        title={isEditing ? '编辑物种' : '新增物种'}
        width={720}
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
      >
        <Form form={form} layout="vertical">
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="commonName"
                label="中文名"
                rules={[{ required: true, message: '请输入中文名' }]}
              >
                <Input placeholder="请输入中文名" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="scientificName"
                label="学名"
                rules={[{ required: true, message: '请输入学名' }]}
              >
                <Input placeholder="请输入学名" />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="family" label="科">
                <Input placeholder="请输入科名" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="order" label="目">
                <Input placeholder="请输入目名" />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={8}>
              <Form.Item
                name="conservationStatus"
                label="保护等级"
                rules={[{ required: true, message: '请选择保护等级' }]}
              >
                <Select placeholder="请选择保护等级">
                  {conservationStatusOptions.map((opt) => (
                    <Option key={opt.value} value={opt.value}>
                      {opt.label}
                    </Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="bodySize" label="体型">
                <Select placeholder="请选择体型">
                  {bodySizeOptions.map((opt) => (
                    <Option key={opt.value} value={opt.value}>
                      {opt.label}
                    </Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="activityPattern" label="活动模式">
                <Select placeholder="请选择活动模式">
                  {activityPatternOptions.map((opt) => (
                    <Option key={opt.value} value={opt.value}>
                      {opt.label}
                    </Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="description" label="描述">
            <Input.TextArea rows={4} placeholder="请输入物种描述" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default Species
