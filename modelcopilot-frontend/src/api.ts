import axios from 'axios'; // npm install axios
import { API_BASE_URL } from './config';

// 使用 process.env.NODE_ENV 替代 import.meta.env.DEV
const isDev = typeof process !== 'undefined' && process.env.NODE_ENV === 'development';

// 创建 axios 实例，开发环境下不设置 baseURL
const axiosInstance = axios.create({
  baseURL: isDev ? API_BASE_URL : API_BASE_URL,
});
export { axiosInstance };

// 该接口为helloworld中的测试接口
export const fetchData1 = async () => {
  try {
    const response = await axiosInstance.get('/endpoint1');
    return response.data;
  } catch (error) {
    console.error('Error fetching data1:', error);
    throw error;
  }
};

interface ImageRequest {
  files: Array<{
    path: string;
    content: string;
  }>;
  targetPath: string;
  format: string;
}

// 图片获取接口（TODO）
export const fetchImg = async (request: ImageRequest) => {
  try {
    console.log('fetchImg request', request);
    const response = await axiosInstance.post('/api/text2model/img', request);
    console.log('fetchImg response', response);
    return response.data;
  } catch (error) {
    console.error('Error fetching img:', error);
    throw error;
  }
};

// 获取树图数据
export const fetchModels = async (formData?: FormData) => {
  try {
    // 准备请求数据
    let files = [];
    let root = "";
    if (formData) {
      console.log(111)
      console.log(formData.entries())
      for (const [, file] of formData.entries()) {
        console.log('api-file')
        console.log(file)
        if (!root) {
          root = file.toString()
        }
        if (file instanceof File) {
          // 读取文件内容
          console.log(222)
          const content = await file.text();
          console.log(333)
          files.push({
            path: file.webkitRelativePath || file.name,
            content: content
          });
        }
      }
      console.log(222)
    }
    console.log('fetchModels files', {root, files});
    const response = await axiosInstance.post('/api/text2model/models', { root, files });
    console.log('fetchModels response', response.data);
    return response.data;
  } catch (error) {
    console.error('Error fetching models:', error);
    throw error;
  }
};
