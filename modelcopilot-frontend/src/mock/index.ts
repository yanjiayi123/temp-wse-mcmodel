import MockAdapter from 'axios-mock-adapter';
import { axiosInstance } from '../api';

// 使用 axiosInstance 创建 mock 实例
const mock = new MockAdapter(axiosInstance);

// 生成随机叶子节点
function generateLeafNode(prefix: string): { name: string } {
  return {
    name: `${prefix}-leaf-${Math.floor(Math.random() * 100)}`
  };
}

// 生成随机分支节点
function generateBranchNode(prefix: string): { name: string; children: any[] } {
  const childCount = Math.floor(Math.random() * 3) + 1; // 1-3个子节点
  return {
    name: `branch-${prefix}`,
    children: Array(childCount).fill(null).map((_, index) => 
      generateLeafNode(`${prefix}-${index}`)
    )
  };
}

// 生成根节点数据
function generateMockData() {
  const branchCount = Math.floor(Math.random() * 2) + 2; // 2-3个分支
  return {
    name: 'root',
    children: Array(branchCount).fill(null).map((_, index) => 
      generateBranchNode(`${index}`)
    )
  };
}

// 模拟 API 响应
mock.onGet('/models').reply(() => {
  console.log('Mock intercepted /models request');
  return [200, generateMockData()];
});

export default mock;
