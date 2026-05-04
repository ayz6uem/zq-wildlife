import axios from 'axios'
import type {
  Result,
  PageResult,
  CameraStation,
  WildlifeImage,
  Species,
  SpeciesIdentification,
  StationVisit,
  SurveyProject,
  ActivityPatternDTO,
  SpeciesRichnessDTO,
  RelativeAbundanceDTO,
  ProtectedSpeciesDTO,
  StationMapDTO,
} from '../types'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export const authApi = {
  login: (username: string, password: string) =>
    api.post<Result<{ token: string; user: any }>>('/auth/login', { username, password }),
  register: (data: any) =>
    api.post<Result<{ token: string; user: any }>>('/auth/register', data),
}

export const projectApi = {
  create: (data: any) =>
    api.post<Result<SurveyProject>>('/projects', data),
  getById: (id: number) =>
    api.get<Result<SurveyProject>>(`/projects/${id}`),
  list: (page: number = 1, size: number = 10) =>
    api.get<PageResult<SurveyProject>>('/projects', { params: { page, size } }),
  update: (id: number, data: any) =>
    api.put<Result<SurveyProject>>(`/projects/${id}`, data),
}

export const stationApi = {
  create: (data: any) =>
    api.post<Result<CameraStation>>('/stations', data),
  getById: (id: number) =>
    api.get<Result<CameraStation>>(`/stations/${id}`),
  list: (params?: { page?: number; size?: number; projectId?: number; status?: string }) =>
    api.get<PageResult<CameraStation>>('/stations', { params }),
  getMapStations: () =>
    api.get<Result<StationMapDTO[]>>('/stations/map'),
  update: (id: number, data: any) =>
    api.put<Result<CameraStation>>(`/stations/${id}`, data),
  createDeployment: (id: number, data: any) =>
    api.post<Result<any>>(`/stations/${id}/deployments`, data),
}

export const imageApi = {
  list: (params?: {
    page?: number
    size?: number
    stationId?: number
    startDate?: string
    endDate?: string
    speciesId?: number
    hasIdentification?: boolean
  }) =>
    api.get<PageResult<WildlifeImage>>('/images', { params }),
  getById: (id: number) =>
    api.get<Result<WildlifeImage>>(`/images/${id}`),
  upload: (data: any) =>
    api.post<Result<WildlifeImage>>('/images', data),
  getPendingIdentifications: () =>
    api.get<Result<WildlifeImage[]>>('/images/batch-pending'),
  submitIdentification: (id: number, data: any) =>
    api.post<Result<SpeciesIdentification>>(`/images/${id}/identifications`, data),
  getIdentifications: (id: number) =>
    api.get<Result<SpeciesIdentification[]>>(`/images/${id}/identifications`),
}

export const identificationApi = {
  verify: (id: number, verified: boolean) =>
    api.put<Result<SpeciesIdentification>>(`/identifications/${id}/verify`, null, {
      params: { verified },
    }),
}

export const speciesApi = {
  list: () =>
    api.get<Result<Species[]>>('/species'),
  getById: (id: number) =>
    api.get<Result<Species>>(`/species/${id}`),
  getActivityPattern: (id: number) =>
    api.get<Result<ActivityPatternDTO>>(`/species/${id}/activity-pattern`),
  create: (data: any) =>
    api.post<Result<Species>>('/species', data),
  update: (id: number, data: any) =>
    api.put<Result<Species>>(`/species/${id}`, data),
  delete: (id: number) =>
    api.delete<Result<boolean>>(`/species/${id}`),
}

export const statisticsApi = {
  getSpeciesRichness: (projectId?: number) =>
    api.get<Result<SpeciesRichnessDTO>>('/stats/species-richness', { params: { projectId } }),
  getRelativeAbundance: (projectId?: number) =>
    api.get<Result<RelativeAbundanceDTO[]>>('/stats/relative-abundance', { params: { projectId } }),
  getProtectedSpecies: () =>
    api.get<Result<ProtectedSpeciesDTO[]>>('/stats/protected-species'),
  export: (params?: { projectId?: number; format?: string }) =>
    api.get('/stats/export', { params, responseType: 'blob' }),
}

export const visitApi = {
  create: (stationId: number, data: any) =>
    api.post<Result<StationVisit>>(`/stations/${stationId}/visits`, data),
  getByStation: (stationId: number, params?: { page?: number; size?: number }) =>
    api.get<PageResult<StationVisit>>(`/stations/${stationId}/visits`, { params }),
  list: (params?: { page?: number; size?: number }) =>
    api.get<PageResult<StationVisit>>('/visits', { params }),
}

export default api
