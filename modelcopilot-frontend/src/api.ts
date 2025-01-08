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
export const fetchImage = async (formData?: FormData,selectedPath:any) => {
  try {
    // 如果没有传入 selectedPath，直接返回错误
    if (!selectedPath) {
      throw new Error('No File Path Provided');
    }
    // if (window.isSecureContext) {
    //   const dirHandle = await window.showDirectoryPicker();
    // } else {
    //   console.error('当前上下文不安全，无法使用 File System Access API');
    // }
    // 准备请求数据
    let fileContent = '';
    console.log(selectedPath);
    if (formData) {
      for (const [, file] of formData.entries()) {
        if (file instanceof File) {
          // 检查文件名是否与 selectedPath 匹配
          if (file.name === selectedPath || file.webkitRelativePath === selectedPath) {
            // 读取文件内容
            fileContent = await file.text();
            console.log(fileContent);
            break; // 找到匹配的文件后退出循环
          }
        }
      }
    }

    // 如果没有找到匹配的文件，返回错误
    if (!fileContent) {
      throw new Error(`File Have no Content`);
    }

    console.log('fetchFileModels file', { selectedPath, fileContent });

    // 发送请求到后端
    const response = await axiosInstance.post('/api/text2model/img', {
      path: selectedPath, // 使用传入的路径
      content: fileContent,
    });

    console.log('fetchFileModels response', response.data);
    return response.data;
  } catch (error) {
    console.error('Error fetching file models:', error);
    throw error;
  }
};

export const fetchFileModels = async (formData?: FormData,selectedPath:any)=>{
  try {
    // 如果没有传入 selectedPath，直接返回错误
    if (!selectedPath) {
      throw new Error('No File Path Provided');
    }
    // if (window.isSecureContext) {
    //   const dirHandle = await window.showDirectoryPicker();
    // } else {
    //   console.error('当前上下文不安全，无法使用 File System Access API');
    // }
    // 准备请求数据
    let fileContent = '';
    console.log(selectedPath);
    if (formData) {
      for (const [, file] of formData.entries()) {
        if (file instanceof File) {
          // 检查文件名是否与 selectedPath 匹配
          if (file.name === selectedPath || file.webkitRelativePath === selectedPath) {
            // 读取文件内容
            fileContent = await file.text();
            console.log(fileContent);
            break; // 找到匹配的文件后退出循环
          }
        }
      }
    }

    // 如果没有找到匹配的文件，返回错误
    if (!fileContent) {
      //throw new Error(`未找到与路径 "${selectedPath}" 匹配的文件`);
      throw new Error(`File Have no Content`);
    }

    console.log('fetchFileModels file', { selectedPath, fileContent });

    // 发送请求到后端
    const response = await axiosInstance.post('/api/text2model/models/file', {
      path: selectedPath, // 使用传入的路径
      content: fileContent,
    });

    console.log('fetchFileModels response', response.data);
    return response.data;
  } catch (error) {
    console.error('Error fetching file models:', error);
    throw error;
  }
}
// 获取树图数据
export const fetchProjectModels = async (formData?: FormData) => {
  try {
    // 准备请求数据
    let files = [];
    let root = "";
    if (formData) {
      for (const [, file] of formData.entries()) {
        if (!root) {
          root = file.toString()
        }
        if (file instanceof File) {
          // 读取文件内容
          const content = await file.text();
          console.log(content);
          files.push({
            path: file.webkitRelativePath || file.name,
            content: content
          });
        }
      }
    }
    console.log('fetchModels files', {root, files});
    const response = await axiosInstance.post('/api/text2model/models/project', { root, files });
    console.log('fetchModels response', response.data);
    return response.data;
  } catch (error) {
    console.error('Error fetching models:', error);
    throw error;
  }
};
