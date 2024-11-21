import MockAdapter from 'axios-mock-adapter';
import {axiosInstance} from '../api';

interface TreeNode {
  name: string;
  type: 'file' | 'directory' | 'structure';
  children: TreeNode[];
  parent?: TreeNode;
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
    type: 'file',
    children: []
  };
}

// 生成随机分支节点
function generateBranchNode(prefix: string): TreeNode {
  const childCount = Math.floor(Math.random() * 3) + 1; // 1-3个子节点
  return {
    name: `branch-${prefix}`,
    type: 'directory',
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
    type: 'directory',
    children: Array(branchCount).fill(null).map((_, index) => 
      generateBranchNode(`${index}`)
    )
  };
}

// 清理循环引用
function removeCircularReferences(node: TreeNode): TreeNode {
  return {
    name: node.name,
    type: node.type,
    children: node.children?.map(child => removeCircularReferences(child)) || []
  } as TreeNode;
}

// 将文件列表转换为树形结构
function buildFileTree(files: FileInfo[]): TreeNode {
  // 生成随机结构元素
  function generateStructureNodes(): TreeNode[] {
    return [
      {
        name: 'packages',
        type: 'structure',
        children: [
          {
            name: 'Package1',
            type: 'structure',
            children: []
          },
          {
            name: 'Package2',
            type: 'structure',
            children: []
          }
        ]
      },
      {
        name: 'parts',
        type: 'structure',
        children: [
          {
            name: 'Part1',
            type: 'structure',
            children: []
          },
          {
            name: 'Part2',
            type: 'structure',
            children: []
          }
        ]
      }
    ];
  }

  // 如果只有一个文件且没有路径分隔符，直接返回文件节点
  if (files.length === 1 && !files[0].name.includes('/')) {
    return {
      name: files[0].name,
      type: 'file',
      children: generateStructureNodes()
    };
  }

  // 对于文件夹上传，使用第一个文件的路径来确定根文件夹名
  const firstFilePath = files[0].name.split('/');
  const rootFolderName = firstFilePath[0];
  const root: TreeNode = { 
    name: rootFolderName, 
    type: 'directory',
    children: [] 
  };
  
  files.forEach(file => {
    const paths = file.name.split('/');
    paths.shift();
    
    let current = root;
    paths.forEach((name, index) => {
      if (!name) return;
      
      let child = current.children.find(c => c.name === name);
      if (!child) {
        child = { 
          name, 
          type: index === paths.length - 1 ? 'file' : 'directory',
          children: index === paths.length - 1 ? generateStructureNodes() : []
        };
        current.children.push(child);
      }
      current = child;
    });
  });
  
  return root;
}

// 修改 mock API 响应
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
    
    const tree = buildFileTree(files);
    return [200, removeCircularReferences(tree)];
  }
  
  // 如果没有文件上传，返回默认的树结构
  const defaultTree: TreeNode = generateMockData();
  return [200, removeCircularReferences(defaultTree)];
});

export default mock;
