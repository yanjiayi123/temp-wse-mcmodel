import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export const login = async (data: LoginDto) => {
  try {
    const response = await api.post<UserDto>('/user/account/login', data)
    return response.data
  } catch (error) {
    console.error('Error fetching login:', error);
    throw error;
  }
}

export const signup = async (data: SignupDto) => {
  try {
    const response = await api.post<Message>('/user/account/signup', data)
    return response.data
  } catch (error) {
    console.error('Error fetching signup:', error);
    throw error;
  }
}

export const retrieval = async (data: SignupDto) => {
  try {
    const response = await api.put<Message>('/user/account/retrieval', data)
    return response.data
  } catch (error) {
    console.error('Error fetching retrieval:', error);
    throw error;
  }
}

export const uploadProject = async (data: ProjectDto)=> {
  try {
    const response = await api.post<Message>('/user/project/save', data, {
      headers: {
        'Authorization': localStorage.getItem('token')  // 添加认证头
      }
    })
    return response.data
  } catch (error) {
    console.error('Error project upload:', error);
    throw error;
  }
}

export const deleteProject = async (data: string)=> {
  try {
    const response = await api.post<Message>('/user/project/delete',
        { projectId: data }, {
        headers: {
          'Authorization': localStorage.getItem('token')  // 添加认证头
        }
    })
    return response.data
  } catch (error) {
    console.error('Error project delete:', error);
    throw error;
  }
}

export const changeProjectFile = async (data: ProjectNodeDto)=> {
  try {
    const config = {
      headers: {
        'Authorization': localStorage.getItem('token')  // 添加认证头
      }
    }
    let response
    if (data.action == 'add') response = await api.post<Message>('/user/project/file', data, config)
    else if (data.action == 'modify') response = await api.put<Message>('/user/project/file', data, config)
    else if (data.action == 'delete') response = await api.delete<Message>('/user/project/file', { ...config, data })
    if (response?.data) return response.data
  } catch (error) {
    console.error('Error file change:', error);
    throw error;
  }
}

export const changeProjectDiagram = async (data: ProjectDiagramDto)=> {
  try {
    const config = {
      headers: {
        'Authorization': localStorage.getItem('token')  // 添加认证头
      }
    }
    let response
    if (data.action == "add") response = await api.post<Message>('/user/project/diagram', data, config)
    else if (data.action == "delete") response = await api.delete<Message>('/user/project/diagram', { ...config, data })
    if (response?.data) return response.data
  } catch (error) {
    console.error('Error diagram change:', error);
    throw error;
  }
}

export const renameProject = async (projectId: string, newName: string) => {
  try {
    const response = await api.post<Message>('/user/project/rename', 
      { projectId, newName }, {
        headers: {
          'Authorization': localStorage.getItem('token')  // 添加认证头
        }
    })
    return response.data
  } catch (error) {
    console.error('Error project rename:', error);
    throw error;
  }
}

export const historyProjectList = async () => {
  try {
    const response = await api.get<ProjectListDto>('/user/project/list', {
      headers: {
        'Authorization': localStorage.getItem('token')  // 添加认证头
      }
    })
    return response.data
  } catch (error) {
    console.error('Error history list:', error);
    throw error;
  }
}

export const getProject = async (id: string) => {
  try {
    const response = await api.get<ProjectDto>('/user/project/get', {
      headers: {
        'Authorization': localStorage.getItem('token')  // 添加认证头
      },
      params: { projectId: id }
    })
    return response.data
  } catch (error) {
    console.error('Error get project:', error);
    throw error;
  }
}

export const sendFeedback = async (data: FormData) => {
  try {
    console.log(localStorage.getItem('token'))
    const response = await api.post<Message>('/user/feedback/submit', data, {
      headers: {
        'Authorization': localStorage.getItem('token')  // 添加认证头
      }
    })
    return response.data
  } catch (error) {
    console.error('Error sending feedback:', error);
    throw error;
  }
}

export const compileProject = async (data: TextModelsDto) => {
  try {
    console.log(data)
    const response = await api.post<TreeDto>('/text2model/compile/project', data)
    return response.data
  } catch (error) {
    console.error('Error fetching compile project:', error);
    throw error;
  }
}

export const compileFile = async (data: TextModelsDto) => {
  try {
    const response = await api.post<TreeDto>('/text2model/compile/file', data)
    return response.data
  } catch (error) {
    console.error('Error fetching compile file:', error);
    throw error;
  }
}

export const visualizeFile = async (data: TextModelsDto) => {
  try {
    const response = await api.post<TreeDto>('/text2model/visualize/file', data)
    return response.data
  } catch (error) {
    console.error('Error fetching visualize file:', error);
    throw error;
  }
}

export const visualizePartial = async (data: TextModelsDto) => {
  try {
    const response = await api.post<TreeDto>('/text2model/visualize/partial', data)
    return response.data
  } catch (error) {
    console.error('Error fetching visualize partial:', error);
    throw error;
  }
}

export const getLibrary = async (language: string) => {
  try {
    const response = await api.get<LibraryDto>('/text2model/library', {
      params: { language }
    })
    return response.data
  } catch (error) {
    console.error('Error fetching library:', error);
    throw error;
  }
}

/**
 * 登录请求的数据结构
 * @property name 用户名
 * @property pwd 用户密码
 */
export interface LoginDto {
  name: string
  pwd: string
}

/**
 * 注册与找回请求的数据结构
 * @property name 用户名
 * @property pwd 用户密码
 * @property email 邮箱
 */
export interface SignupDto {
  name: string
  pwd: string
  email: string
}

/**
 * 报错信息的数据结构
 * @property message 报错信息
 */
export interface Message {
  message?: string
  id?: string
}

/**
 * 用户信息的数据结构
 * @property id 用户id(加密为token)
 * @property email 用户邮箱
 * @property level 用户等级
 * @property preferences 用户个性设置
 * @property message 报错信息
 */
export interface UserDto {
  id?: string
  email?: string
  level?: UserLevel
  preferences?: UserPreferences
  message?: string
}

export enum UserLevel { NORMAL, VIP }
export enum ThemeMode { DARK, LIGHT }
export enum InterfaceLang { EN, ZH }

export enum ViewType {ALL, ACTION, STATE, STRUCTURE, GENERAL}

export interface ProgrammingLanguagePreference {
  language: string
  version: string
}

export interface ExtensionPreference {
  element: string
  extend: boolean
}

export interface UserPreferences {
    theme: ThemeMode
    programmingLang: ProgrammingLanguagePreference[]
    interfaceLang: InterfaceLang
    defaultExtensions: ExtensionPreference[] // 用户默认画图展开设置
}

// 项目信息数据结构
export interface ProjectDto {
  id?: string,
  name: string,
  createdAt: number,
  files: ProjectNodeDto[],
  diagrams: ProjectDiagramDto[],
  message?: string,
}

// 项目信息中文件(夹)数据结构
export interface ProjectNodeDto {
  action?: string,
  projectId?: string,
  fileId?: string,
  type?: string,
  parents?: string[],
  children?: string[],
  filePath?: string,
  content?: string,
  language?: string,
  version?: string,
  extensions: ExtensionPreference[]
}

// 项目信息中图片数据结构
export interface ProjectDiagramDto {
  action?: string,
  projectId?: string,
  diagramId?: string,
  filePath?: string,
  struPath?: string,
  viewType: ViewType,
  createdAt?: number,
  data?: string,
}

/**
 * 历史项目列表元素
 * @property id 项目id
 * @property name 项目名
 * @property createdAt 项目创建时间
 */
export interface ProjectListItem {
    id: string,
    name: string,
    createdAt: number,
}

/**
 * 历史项目接口返回体
 * @property projects 项目列表
 * @property message 报错信息
 */
export interface ProjectListDto {
    projects: ProjectListItem[],
    message?: string,
}

/**
 * 面向解析的单个文件的数据结构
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
  viewType: ViewType
}

/**
 * 图片接口的返回体
 * @property imageData Base64编码的svg图片数据
 * @property imageFilePath 图片对应文件的路径
 * @property imageStruPath 图片对应文件内的结构路径(至少包含一个元素，用/分割)
 * @property viewType 视图类型
 */
export interface ImageDto {
  imageData: string
  imageFilePath: string
  imageStruPath: string
  viewType: ViewType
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
