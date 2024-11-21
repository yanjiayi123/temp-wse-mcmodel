import MockAdapter from 'axios-mock-adapter';
import { axiosInstance } from '../api';

interface TreeNode {
  name: string;
  children: TreeNode[];
}

interface FileInfo {
  name: string;
  size: number;
  type: string;
}

// 使用 axiosInstance 创建 mock 实例
const mock = new MockAdapter(axiosInstance);

// 生成随机叶子节点
function generateLeafNode(prefix: string): TreeNode {
  return {
    name: `${prefix}-leaf-${Math.floor(Math.random() * 100)}`,
    children: []
  };
}

// 生成随机分支节点
function generateBranchNode(prefix: string): TreeNode {
  const childCount = Math.floor(Math.random() * 3) + 1; // 1-3个子节点
  return {
    name: `branch-${prefix}`,
    children: Array(childCount).fill(null).map((_, index) => 
      generateLeafNode(`${prefix}-${index}`)
    )
  };
}

// 生成根节点数据
function generateMockData(): TreeNode {
  const branchCount = Math.floor(Math.random() * 2) + 2; // 2-3个分支
  return {
    name: 'root',
    children: Array(branchCount).fill(null).map((_, index) => 
      generateBranchNode(`${index}`)
    )
  };
}

// 将文件列表转换为树形结构
function buildFileTree(files: FileInfo[]): TreeNode {
  // 如果只有一个文件且没有路径分隔符，直接返回文件节点
  if (files.length === 1 && !files[0].name.includes('/')) {
    return {
      name: files[0].name,
      children: []
    };
  }

  // 对于文件夹上传，使用第一个文件的路径来确定根文件夹名
  const firstFilePath = files[0].name.split('/');
  const rootFolderName = firstFilePath[0];
  const root: TreeNode = { name: rootFolderName, children: [] };
  
  files.forEach(file => {
    const paths = file.name.split('/');
    // 跳过根文件夹名称，从第二个路径开始处理
    paths.shift();
    
    let current = root;
    paths.forEach((name) => {
      if (!name) return;
      
      let child = current.children.find(c => c.name === name);
      if (!child) {
        child = { name, children: [] };
        current.children.push(child);
      }
      current = child;
    });
  });
  
  return root;
}

// 模拟 API 响应
mock.onGet('/models').reply((config) => {
  console.log('Mock intercepted /models request');
  
  if (config.data instanceof FormData) {
    const files = Array.from(config.data.getAll('files')).map(f => {
      const file = f as File;
      return {
        name: file.webkitRelativePath || file.name,
        size: file.size,
        type: file.type
      };
    });
    console.log('Received files:', files);
    
    return [200, buildFileTree(files)];
  }
  
  return [200, generateMockData()];
});

export default mock;
