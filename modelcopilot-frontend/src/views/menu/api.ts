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

export const getLibrary = async (language: string) => {
  try {
    const response = await api.get<LibraryDto>('/library', {
      params: { language }
    })
    return response.data
  } catch (error) {
    console.error('Error fetching library:', error);
    throw error;
  }
}

/**
 * 单个文件的数据结构
 * @property path 文件路径，包含完整的目录结构
 * @property content 文件内容
 * @property language 文件编译语言
 * @property version 编译语言版本
 */
export interface TextModelDto {
  path: string
  content: string
  language?: string
  version?: string
}

/**
 * 树图接口的请求体
 * @property files 文件列表，包含所有需要解析的文件(解析单个文件或部分结构时第一个文件为目标文件)
 * @property struPath 结构路径(仅在解析部分结构时使用，从上一次返回的结构树根节点开始到目标节点，使用'/'分割)
 */
export interface TextModelsDto {
  files: TextModelDto[]
  struPath: string
}

/**
 * 图片接口的返回体
 * @property imageData Base64编码的svg图片数据
 * @property imageFilePath 图片对应文件的路径
 * @property imageStruPath 图片对应文件内的结构路径(至少包含一个元素，用/分割)
 */
export interface ImageDto {
  imageData: string
  imageFilePath: string
  imageStruPath: string
}

/**
 * 树图数据的节点
 * @property name 节点名称
 * @property type 节点类型 (sysml中的类别)
 * @property children 子节点列表
 * @property filePath 该节点所属文件的路径
 * @property lineNumber 行数
 * @property columnNumber 列数
 */
export interface SysMLV2ModelDto {
  name: string
  type: string
  children: SysMLV2ModelDto[]
  filePath: string
  lineNumber: number
  columnNumber: number
}

/**
 * 树图数据的返回体
 * @property message 处理结果消息，如果为空则表示处理成功
 * @property images 每个文件返回一个图片，包含其对应文件的相对路径
 * @property root 解析后的结构树，因为会解析出多棵树，故第一层的name/type/filePath均可以为空，只需要保证其子节点正确即可
 */
export interface TreeDto {
  message?: string
  images: ImageDto[]
  root: SysMLV2ModelDto
}

/**
 * 后端定义的库函数格式
 * @property name 库函数节点名称
 * @property children 子节点
 */
export interface LibraryDto {
  name: string
  children: LibraryDto[]
}
