export interface PageResult<T> {
  success: boolean
  data?: PageData<T>
  message?: string
  code?: number
}

export interface PageData<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export interface Result<T> {
  success: boolean
  data?: T
  message?: string
  code?: number
}

export interface User {
  id: number
  username: string
  email?: string
  role: string
  enabled: boolean
}

export interface SurveyProject {
  id: number
  name: string
  projectCode: string
  region: string
  protectedArea: string
  principalInvestigator: string
  startDate: string
  endDate: string
  objective: string
  status: ProjectStatus
  createdAt: string
}

export type ProjectStatus = 'PLANNING' | 'ACTIVE' | 'COMPLETED' | 'DATA_ANALYSIS'

export interface CameraStation {
  id: number
  projectId: number
  stationCode: string
  location: Location | string
  habitatType: HabitatType
  canopyCover: number
  distanceToWater: number
  distanceToRoad: number
  installationDate: string
  cameraModel: string
  cameraHeight: number
  cameraAngle: number
  baitType: BaitType
  lureDescription: string
  status: StationStatus
  lastCheckDate: string
  lastImageDate: string
  needsMaintenance: boolean
  deleted: boolean
  createdAt: string
}

export type HabitatType = 'FOREST' | 'GRASSLAND' | 'WETLAND' | 'DESERT' | 'RIPARIAN' | 'ROCKY'
export type StationStatus = 'ACTIVE' | 'INACTIVE' | 'MAINTENANCE' | 'DAMAGED' | 'STOLEN'
export type BaitType = 'NONE' | 'CATNIP' | 'FISH_OIL' | 'SOUND_LURE'

export interface Location {
  latitude: number
  longitude: number
  altitude?: number
}

export interface CameraDeployment {
  id: number
  stationId: number
  cameraId: number
  startDate: string
  endDate: string
  sdCardCapacityGb: number
  batteryType: string
  settings: string
  status: DeploymentStatus
}

export type DeploymentStatus = 'ACTIVE' | 'RETRIEVED' | 'FAILED'

export interface WildlifeImage {
  id: number
  deploymentId: number
  stationId: number
  fileName: string
  filePath: string
  thumbnailPath?: string
  captureDate: string
  captureTime: string
  fileSize: number
  imageType: ImageType
  durationSeconds?: number
  temperature?: number
  moonPhase?: MoonPhase
  triggerType: TriggerType
  imageGroup: string
  hasIdentification: boolean
  deleted: boolean
  createdAt: string
}

export type ImageType = 'PHOTO' | 'VIDEO'
export type MoonPhase = 'NEW' | 'WAXING_CRESCENT' | 'FIRST_QUARTER' | 'WAXING_GIBBOUS' | 'FULL' | 'WANING_GIBBOUS' | 'LAST_QUARTER' | 'WANING_CRESCENT'
export type TriggerType = 'MOTION' | 'TIME_LAPSE' | 'MANUAL'

export interface Species {
  id: number
  commonName: string
  scientificName: string
  family: string
  order: string
  conservationStatus: ConservationStatus
  bodySize: BodySize
  activityPattern: ActivityPattern
  description: string
  images: string
  deleted: boolean
  createdAt: string
}

export type ConservationStatus = 'LC' | 'NT' | 'VU' | 'EN' | 'CR' | 'EW' | 'EX'
export type BodySize = 'SMALL' | 'MEDIUM' | 'LARGE'
export type ActivityPattern = 'DIURNAL' | 'NOCTURNAL' | 'CREPUSCULAR' | 'CATHMERAL'

export interface SpeciesIdentification {
  id: number
  imageId: number
  speciesId: number
  commonName: string
  scientificName: string
  individualCount: number
  ageClass: AgeClass
  sex: Sex
  behavior: Behavior
  identificationMethod: IdentificationMethod
  confidence: Confidence
  identifiedBy: string
  identifiedAt: string
  verified: Verified
  verifiedBy?: string
  verifiedAt?: string
  notes?: string
  deleted: boolean
  createdAt: string
}

export type AgeClass = 'ADULT' | 'SUBADULT' | 'JUVENILE' | 'UNKNOWN'
export type Sex = 'MALE' | 'FEMALE' | 'UNKNOWN'
export type Behavior = 'FEEDING' | 'RESTING' | 'MOVING' | 'MATING' | 'TERRITORIAL' | 'GROOMING' | 'DRINKING'
export type IdentificationMethod = 'HUMAN' | 'AI_ASSISTED'
export type Confidence = 'HIGH' | 'MEDIUM' | 'LOW'
export type Verified = 'YES' | 'NO'

export interface StationVisit {
  id: number
  stationId: number
  visitDate: string
  visitorId: number
  purpose: VisitPurpose
  cameraStatus: string
  batteryLevel: number
  sdCardStatus: string
  sdCardUsedGb: number
  imagesReplaced: boolean
  batteriesReplaced: boolean
  notes: string
  wildlifeSigns: string
  deleted: boolean
  createdAt: string
}

export type VisitPurpose = 'SETUP' | 'MAINTENANCE' | 'RETRIEVAL' | 'DATA_DOWNLOAD'

export interface ActivityPatternAnalysis {
  id: number
  speciesId: number
  projectId: number
  stationId: number
  totalDetections: number
  diurnalPercent: number
  nocturnalPercent: number
  crepuscularPercent: number
  peakActivityHour: number
  seasonalPattern: string
  analyzedAt: string
}

export interface ActivityPatternDTO {
  speciesId: number
  speciesName: string
  totalDetections: number
  diurnalPercent: number
  nocturnalPercent: number
  crepuscularPercent: number
  peakActivityHour: number
  hourlyDistribution: number[]
}

export interface StatisticsDTO {
  SpeciesRichnessDTO: SpeciesRichnessDTO
  RelativeAbundanceDTO: RelativeAbundanceDTO
  ProtectedSpeciesDTO: ProtectedSpeciesDTO
}

export interface SpeciesRichnessDTO {
  shannonWienerIndex: number
  simpsonIndex: number
  pielouEvenness: number
  speciesCount: number
  totalIndividuals: number
  speciesAbundance: Record<string, number>
}

export interface RelativeAbundanceDTO {
  speciesId: number
  commonName: string
  scientificName: string
  detectionCount: number
  relativeAbundance: number
  stationCount: number
}

export interface ProtectedSpeciesDTO {
  speciesId: number
  commonName: string
  conservationStatus: string
  detectionCount: number
}

export interface StationMapDTO {
  id: number
  stationCode: string
  latitude: number
  longitude: number
  status: StationStatus
  needsMaintenance: boolean
}
