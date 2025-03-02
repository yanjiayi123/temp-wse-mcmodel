import axios from 'axios'

const api = axios.create({
  baseURL: '/api/text2model',
  timeout: 10000
})

export const compileProject = async (data: TextModelsDto) => {
  try {
    const response = await api.post<TreeDto>('/compile/project', data)
    return response.data
  } catch (error) {
    console.error('Error fetching compile project:', error);
    throw error;
  }
}

export const compileFile = async (data: TextModelsDto) => {
  try {
    const response = await api.post<TreeDto>('/compile/file', data)
    return response.data
  } catch (error) {
    console.error('Error fetching compile file:', error);
    throw error;
  }
}

export const visualizeFile = async (data: TextModelsDto) => {
  try {
    const response = await api.post<TreeDto>('/visualize/file', data)
    return response.data
  } catch (error) {
    console.error('Error fetching visualize file:', error);
    throw error;
  }
}

export const visualizePartial = async (data: TextModelsDto) => {
  try {
    const response = await api.post<TreeDto>('/visualize/partial', data)
    return response.data
  } catch (error) {
    console.error('Error fetching visualize partial:', error);
    throw error;
  }
}

// DTO 类型定义
export interface TextModelDto {
  path: string // 文件路径
  content: string // 文件内容
}

export interface TextModelsDto {
  files: TextModelDto[]
  root: string // 项目名
}

export interface ImageDto {
  imageData: string // 图片数据(base64)
  imageFilePath: string // 图片对应文件路径
  message?: string // 报错信息，正确则为空
}

export interface SysMLV2ModelDto {
  name: string // 节点名称
  type: string // 节点类型
  children: SysMLV2ModelDto[]
  filePath: string // 节点所在文件路径
}

export interface TreeDto {
  message?: string // 报错信息，正确则为空
  images: ImageDto[]
  root: SysMLV2ModelDto
}
