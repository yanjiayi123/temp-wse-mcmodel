// 由于已停用mock，此文件已废弃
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
  content: string;
  path: string;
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

// 获取树图接口的 mock
mock.onPost('/api/text2model/models').reply((config) => {
  console.log('Mock intercepted /models request');
  
  try {
    const requestData = JSON.parse(config.data);
    const files = requestData.files;
    
    if (files && files.length > 100) {
      return [200, { message: '文件数量超过限制' }];
    }
    
    if (files && files.length > 0) {
      const tree = buildFileTree(files.map((f: { name: string; content: string; path: string }) => ({
        name: f.path,
        content: f.content,
        path: f.path
      })));
      return [200, { ...removeCircularReferences(tree), message: '' }];
    }
    
    const defaultTree = generateMockData();
    return [200, { ...removeCircularReferences(defaultTree), message: '' }];
  } catch (error) {
    console.error('Error in mock /models handler:', error);
    return [200, { message: '获取模型数据失败' }];
  }
});

// 添加图片接口的 mock
mock.onPost('/api/text2model/img').reply((config) => {
  console.log('Mock intercepted /img request');
  
  try {
    const requestData = JSON.parse(config.data);
    const { format, targetPath, files } = requestData;
    
    console.log('Received image request:', {
      format,
      targetPath,
      filesCount: files.length
    });

    if (!targetPath) {
      return [200, { message: '未指定目标文件路径' }];
    }

    // 模拟生成不同格式的图片数据
    let imageData = format === 'svg' 
      ? 'PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iMTAwIj48cmVjdCB3aWR0aD0iODAiIGhlaWdodD0iODAiIHg9IjEwIiB5PSIxMCIgc3R5bGU9ImZpbGw6bm9uZTtzdHJva2U6YmxhY2s7Ii8+PHRleHQgeD0iMjAiIHk9IjUwIj5Nb2NrIFNWRzwvdGV4dD48L3N2Zz4='  // SVG base64
      : 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg=='; // PNG base64
    
    return [200, { imageData, message: '' }];
  } catch (error) {
    console.error('Error in mock /img handler:', error);
    return [200, { message: '图像生成失败' }];
  }
});

export default mock;
