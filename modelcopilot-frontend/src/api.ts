import axios from 'axios'; // npm install axios
import { API_BASE_URL } from './config';

// 使用 process.env.NODE_ENV 替代 import.meta.env.DEV
const isDev = typeof process !== 'undefined' && process.env.NODE_ENV === 'development';

// 创建 axios 实例，开发环境下不设置 baseURL
const axiosInstance = axios.create({
  baseURL: isDev ? '' : API_BASE_URL,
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

// 文件获取接口（未使用）
export const fetchFiles = async () => {
  try {
    const response = await axiosInstance.get('/files');
    return response.data;
  } catch (error) {
    console.error('Error fetching files:', error);
    throw error;
  }
};

// 图片获取接口（TODO）
export const fetchImg = async () => {
  try {
    const response = await axiosInstance.get('/img');
    return response.data;
  } catch (error) {
    console.error('Error fetching img:', error);
    throw error;
  }
};

// 获取树图数据
export const fetchModels = async (formData?: FormData) => {
  try {
    console.log('fetchModels', formData);
    // 如果是文件上传，创建一个新的 FormData 只包含文件名
    let requestData;
    if (formData) {
      requestData = new FormData();
      for (const [key, file] of formData.entries()) {
        if (file instanceof File) {
          // 只传递文件名，不传递内容
          requestData.append(key, new File([], file.name, { type: file.type }));
        }
      }
    }
    
    const response = await axiosInstance.get('/models', {
      data: requestData
    });
    return response.data;
  } catch (error) {
    console.error('Error fetching models:', error);
    throw error;
  }
};
