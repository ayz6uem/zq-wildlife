import { useEffect, useState } from 'react'
import {
  Card,
  Table,
  Button,
  Drawer,
  Form,
  Select,
  DatePicker,
  Modal,
  message,
  Spin,
  Tag,
  Space,
  InputNumber,
  Radio,
  Image,
  Row,
  Col,
  Empty,
  Descriptions,
  Divider,
  Input,
} from 'antd'
import {
  PlusOutlined,
  LeftOutlined,
  RightOutlined,
  TagOutlined,
  EyeOutlined,
  DownloadOutlined,
} from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type {
  WildlifeImage,
  SpeciesIdentification,
  Species,
  AgeClass,
  Sex,
  Behavior,
  IdentificationMethod,
  Confidence,
} from '../types'
import { imageApi, stationApi, speciesApi, identificationApi } from '../services/api'
import dayjs from 'dayjs'

const Images = () => {
  const [loading, setLoading] = useState(false)
  const [images, setImages] = useState<WildlifeImage[]>([])
  const [stations, setStations] = useState<any[]>([])
  const [speciesList, setSpeciesList] = useState<Species[]>([])
  const [total, setTotal] = useState(0)
  const [currentPage, setCurrentPage] = useState(1)
  const [pageSize, setPageSize] = useState(20)

  const [filterForm] = Form.useForm()
  const [detailDrawerVisible, setDetailDrawerVisible] = useState(false)
  const [annotationModalVisible, setAnnotationModalVisible] = useState(false)
  const [selectedImage, setSelectedImage] = useState<WildlifeImage | null>(null)
  const [identifications, setIdentifications] = useState<SpeciesIdentification[]>([])
  const [batchMode, setBatchMode] = useState(false)
  const [currentBatchIndex, setCurrentBatchIndex] = useState(0)
  const [pendingImages, setPendingImages] = useState<WildlifeImage[]>([])
  const [annotationForm] = Form.useForm()

  const ageClassOptions = [
    { label: '成年', value: 'ADULT' },
    { label: '亚成体', value: 'SUBADULT' },
    { label: '幼体', value: 'JUVENILE' },
    { label: '未知', value: 'UNKNOWN' },
  ]

  const sexOptions = [
    { label: '雄性', value: 'MALE' },
    { label: '雌性', value: 'FEMALE' },
    { label: '未知', value: 'UNKNOWN' },
  ]

  const behaviorOptions = [
    { label: '取食', value: 'FEEDING' },
    { label: '休息', value: 'RESTING' },
    { label: '移动', value: 'MOVING' },
    { label: '交配', value: 'MATING' },
    { label: '领域行为', value: 'TERRITORIAL' },
    { label: '梳理', value: 'GROOMING' },
    { label: '饮水', value: 'DRINKING' },
  ]

  const methodOptions = [
    { label: '人工识别', value: 'HUMAN' },
    { label: 'AI辅助', value: 'AI_ASSISTED' },
  ]

  const confidenceOptions = [
    { label: '高', value: 'HIGH' },
    { label: '中', value: 'MEDIUM' },
    { label: '低', value: 'LOW' },
  ]

  const imageTypeColors: Record<string, string> = {
    PHOTO: 'blue',
    VIDEO: 'purple',
  }

  const imageTypeLabels: Record<string, string> = {
    PHOTO: '照片',
    VIDEO: '视频',
  }

  useEffect(() => {
    fetchImages()
    fetchStations()
    fetchSpecies()
  }, [currentPage, pageSize])

  const fetchImages = async () => {
    try {
      setLoading(true)
      const values = filterForm.getFieldsValue()
      const params: any = {
        page: currentPage,
        size: pageSize,
        ...values,
        startDate: values.startDate?.format('YYYY-MM-DD'),
        endDate: values.endDate?.format('YYYY-MM-DD'),
      }
      const response = await imageApi.list(params)
      if (response.data.success) {
        setImages(response.data.data?.records || [])
        setTotal(response.data.data?.total || 0)
      }
    } catch (error) {
      message.error('获取图像列表失败')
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

  const fetchSpecies = async () => {
    try {
      const response = await speciesApi.list()
      if (response.data.success) {
        setSpeciesList(response.data.data || [])
      }
    } catch (error) {
      console.error('获取物种列表失败')
    }
  }

  const fetchPendingImages = async () => {
    try {
      const response = await imageApi.getPendingIdentifications()
      if (response.data.success) {
        setPendingImages(response.data.data || [])
        setCurrentBatchIndex(0)
        if (response.data.data && response.data.data.length > 0) {
          setSelectedImage(response.data.data[0])
          annotationForm.resetFields()
          setAnnotationModalVisible(true)
        }
      }
    } catch (error) {
      message.error('获取待标注图像失败')
    }
  }

  const viewDetail = async (image: WildlifeImage) => {
    setSelectedImage(image)
    try {
      const response = await imageApi.getIdentifications(image.id)
      if (response.data.success) {
        setIdentifications(response.data.data || [])
      }
    } catch (error) {
      console.error('获取识别记录失败')
    }
    setDetailDrawerVisible(true)
  }

  const startAnnotation = (image: WildlifeImage) => {
    setSelectedImage(image)
    setBatchMode(false)
    annotationForm.resetFields()
    setAnnotationModalVisible(true)
  }

  const startBatchAnnotation = () => {
    setBatchMode(true)
    fetchPendingImages()
  }

  const prevImage = () => {
    if (currentBatchIndex > 0) {
      const newIndex = currentBatchIndex - 1
      setCurrentBatchIndex(newIndex)
      setSelectedImage(pendingImages[newIndex])
      annotationForm.resetFields()
    }
  }

  const nextImage = () => {
    if (currentBatchIndex < pendingImages.length - 1) {
      const newIndex = currentBatchIndex + 1
      setCurrentBatchIndex(newIndex)
      setSelectedImage(pendingImages[newIndex])
      annotationForm.resetFields()
    }
  }

  const handleAnnotationSubmit = async () => {
    if (!selectedImage) return

    try {
      const values = await annotationForm.validateFields()
      const response = await imageApi.submitIdentification(selectedImage.id, values)
      if (response.data.success) {
        message.success('标注成功')
        if (batchMode && currentBatchIndex < pendingImages.length - 1) {
          nextImage()
        } else {
          setAnnotationModalVisible(false)
          fetchImages()
        }
      }
    } catch (error: any) {
      message.error(error.response?.data?.message || '标注失败')
    }
  }

  const handleVerify = async (id: number, verified: boolean) => {
    try {
      const response = await identificationApi.verify(id, verified)
      if (response.data.success) {
        message.success(verified ? '审核通过' : '审核不通过')
        if (selectedImage) {
          const res = await imageApi.getIdentifications(selectedImage.id)
          if (res.data.success) {
            setIdentifications(res.data.data || [])
          }
        }
      }
    } catch (error: any) {
      message.error(error.response?.data?.message || '操作失败')
    }
  }

  const columns: ColumnsType<WildlifeImage> = [
    {
      title: '缩略图',
      dataIndex: 'thumbnailPath',
      key: 'thumbnail',
      width: 120,
      render: (_, record) => (
        <Image
          width={80}
          height={60}
          src={record.thumbnailPath || record.filePath || 'https://picsum.photos/80/60'}
          style={{ objectFit: 'cover', borderRadius: 4 }}
        />
      ),
    },
    {
      title: '文件名',
      dataIndex: 'fileName',
      key: 'fileName',
    },
    {
      title: '拍摄日期',
      dataIndex: 'captureDate',
      key: 'captureDate',
    },
    {
      title: '拍摄时间',
      dataIndex: 'captureTime',
      key: 'captureTime',
    },
    {
      title: '类型',
      dataIndex: 'imageType',
      key: 'imageType',
      render: (type) => (
        <Tag color={imageTypeColors[type]}>{imageTypeLabels[type]}</Tag>
      ),
    },
    {
      title: '识别状态',
      dataIndex: 'hasIdentification',
      key: 'hasIdentification',
      render: (has) => (
        <Tag color={has ? 'green' : 'orange'}>{has ? '已标注' : '待标注'}</Tag>
      ),
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EyeOutlined />} onClick={() => viewDetail(record)}>
            详情
          </Button>
          <Button
            type="link"
            size="small"
            icon={<TagOutlined />}
            onClick={() => startAnnotation(record)}
            disabled={record.hasIdentification}
          >
            标注
          </Button>
        </Space>
      ),
    },
  ]

  return (
    <div>
      <Card
        title="图像数据管理"
        extra={
          <Space>
            <Button type="primary" icon={<TagOutlined />} onClick={startBatchAnnotation}>
              批量标注
            </Button>
          </Space>
        }
      >
        <Form form={filterForm} layout="inline" style={{ marginBottom: 16 }}>
          <Form.Item name="stationId" label="站点">
            <Select placeholder="选择站点" style={{ width: 150 }} allowClear>
              {stations.map((s) => (
                <Select.Option key={s.id} value={s.id}>
                  {s.stationCode}
                </Select.Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="startDate" label="开始日期">
            <DatePicker />
          </Form.Item>
          <Form.Item name="endDate" label="结束日期">
            <DatePicker />
          </Form.Item>
          <Form.Item name="hasIdentification" label="识别状态">
            <Select placeholder="选择状态" style={{ width: 120 }} allowClear>
              <Select.Option value={true}>已标注</Select.Option>
              <Select.Option value={false}>待标注</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" onClick={fetchImages}>
                查询
              </Button>
              <Button onClick={() => filterForm.resetFields()}>重置</Button>
            </Space>
          </Form.Item>
        </Form>

        <Table
          columns={columns}
          dataSource={images}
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
        title="图像详情"
        width={720}
        open={detailDrawerVisible}
        onClose={() => setDetailDrawerVisible(false)}
      >
        {selectedImage && (
          <div>
            <Image
              width="100%"
              src={selectedImage.filePath || 'https://picsum.photos/800/600'}
              style={{ maxHeight: 400, objectFit: 'contain' }}
            />
            <Divider />
            <Descriptions bordered column={2} size="small">
              <Descriptions.Item label="文件名">{selectedImage.fileName}</Descriptions.Item>
              <Descriptions.Item label="文件大小">
                {(selectedImage.fileSize / 1024).toFixed(2)} KB
              </Descriptions.Item>
              <Descriptions.Item label="拍摄日期">{selectedImage.captureDate}</Descriptions.Item>
              <Descriptions.Item label="拍摄时间">{selectedImage.captureTime}</Descriptions.Item>
              <Descriptions.Item label="类型">
                <Tag color={imageTypeColors[selectedImage.imageType]}>
                  {imageTypeLabels[selectedImage.imageType]}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="识别状态">
                <Tag color={selectedImage.hasIdentification ? 'green' : 'orange'}>
                  {selectedImage.hasIdentification ? '已标注' : '待标注'}
                </Tag>
              </Descriptions.Item>
              {selectedImage.temperature && (
                <Descriptions.Item label="温度">{selectedImage.temperature}°C</Descriptions.Item>
              )}
            </Descriptions>

            <Divider>识别记录</Divider>
            {identifications.length > 0 ? (
              <div>
                {identifications.map((id, index) => (
                  <Card key={id.id} size="small" style={{ marginBottom: 8 }}>
                    <Descriptions column={3} size="small">
                      <Descriptions.Item label="物种">{id.commonName}</Descriptions.Item>
                      <Descriptions.Item label="个体数量">{id.individualCount}</Descriptions.Item>
                      <Descriptions.Item label="年龄">
                        {ageClassOptions.find((o) => o.value === id.ageClass)?.label}
                      </Descriptions.Item>
                      <Descriptions.Item label="性别">
                        {sexOptions.find((o) => o.value === id.sex)?.label}
                      </Descriptions.Item>
                      <Descriptions.Item label="行为">
                        {behaviorOptions.find((o) => o.value === id.behavior)?.label}
                      </Descriptions.Item>
                      <Descriptions.Item label="识别方式">
                        {methodOptions.find((o) => o.value === id.identificationMethod)?.label}
                      </Descriptions.Item>
                      <Descriptions.Item label="状态">
                        <Tag color={id.verified === 'YES' ? 'green' : 'orange'}>
                          {id.verified === 'YES' ? '已审核' : '待审核'}
                        </Tag>
                      </Descriptions.Item>
                    </Descriptions>
                    {id.verified === 'NO' && (
                      <Space style={{ marginTop: 8 }}>
                        <Button type="primary" size="small" onClick={() => handleVerify(id.id, true)}>
                          审核通过
                        </Button>
                        <Button size="small" danger onClick={() => handleVerify(id.id, false)}>
                          审核不通过
                        </Button>
                      </Space>
                    )}
                  </Card>
                ))}
              </div>
            ) : (
              <Empty description="暂无识别记录" />
            )}
          </div>
        )}
      </Drawer>

      <Modal
        title={
          batchMode ? (
            <Space>
              <Button
                icon={<LeftOutlined />}
                onClick={prevImage}
                disabled={currentBatchIndex === 0}
              />
              <span>
                {currentBatchIndex + 1} / {pendingImages.length}
              </span>
              <Button
                icon={<RightOutlined />}
                onClick={nextImage}
                disabled={currentBatchIndex >= pendingImages.length - 1}
              />
            </Space>
          ) : (
            '图像标注'
          )
        }
        width={900}
        open={annotationModalVisible}
        onCancel={() => setAnnotationModalVisible(false)}
        onOk={handleAnnotationSubmit}
        okText="提交"
        cancelText="取消"
      >
        {selectedImage && (
          <Row gutter={16}>
            <Col span={14}>
              <Image
                width="100%"
                src={selectedImage.filePath || 'https://picsum.photos/600/400'}
                style={{ maxHeight: 400, objectFit: 'contain' }}
              />
              <Descriptions column={2} size="small" style={{ marginTop: 16 }}>
                <Descriptions.Item label="文件名">{selectedImage.fileName}</Descriptions.Item>
                <Descriptions.Item label="拍摄时间">
                  {selectedImage.captureDate} {selectedImage.captureTime}
                </Descriptions.Item>
              </Descriptions>
            </Col>
            <Col span={10}>
              <Form form={annotationForm} layout="vertical">
                <Form.Item
                  name="speciesId"
                  label="物种"
                  rules={[{ required: true, message: '请选择物种' }]}
                >
                  <Select placeholder="请选择物种" showSearch optionFilterProp="children">
                    {speciesList.map((s) => (
                      <Select.Option key={s.id} value={s.id}>
                        {s.commonName} ({s.scientificName})
                      </Select.Option>
                    ))}
                  </Select>
                </Form.Item>

                <Form.Item name="individualCount" label="个体数量" initialValue={1}>
                  <InputNumber min={1} max={100} style={{ width: '100%' }} />
                </Form.Item>

                <Form.Item name="ageClass" label="年龄组">
                  <Select placeholder="请选择年龄" options={ageClassOptions} />
                </Form.Item>

                <Form.Item name="sex" label="性别">
                  <Select placeholder="请选择性别" options={sexOptions} />
                </Form.Item>

                <Form.Item name="behavior" label="行为">
                  <Select placeholder="请选择行为" options={behaviorOptions} />
                </Form.Item>

                <Form.Item name="identificationMethod" label="识别方式" initialValue="HUMAN">
                  <Radio.Group>
                    <Radio value="HUMAN">人工识别</Radio>
                    <Radio value="AI_ASSISTED">AI辅助</Radio>
                  </Radio.Group>
                </Form.Item>

                <Form.Item name="confidence" label="置信度">
                  <Select placeholder="请选择置信度" options={confidenceOptions} />
                </Form.Item>

                <Form.Item name="notes" label="备注">
                  <Input.TextArea rows={3} placeholder="备注信息" />
                </Form.Item>
              </Form>
            </Col>
          </Row>
        )}
      </Modal>
    </div>
  )
}

export default Images
