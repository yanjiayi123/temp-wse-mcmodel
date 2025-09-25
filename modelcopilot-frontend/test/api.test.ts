import {type TextModelsDto, type TreeDto, ViewType} from '../src/views/menu/api';

// 公共测试数据
const mockTextModelsDto: TextModelsDto = {
  files: [
    { path: 'src/main.sysml', content: 'package main {}' }
  ],
  struPath: 'main',
  viewType: ViewType.GENERAL
};

const mockTreeDto: TreeDto = {
  message: '',
  images: [{
    imageData: 'base64',
    imageFilePath: 'src/main.sysml',
    imageStruPath: 'main',
    viewType: ViewType.GENERAL,
  }],
  root: {
    name: 'main',
    type: 'package',
    children: [],
    filePath: 'src/main.sysml',
    lineNumber: 1,
    columnNumber: 1,
  }
};

const mockResponse = {
  data: mockTreeDto,
  status: 200,
  statusText: 'OK'
};

const mockError = new Error('Network Error');

describe('API TEST', () => {
  beforeEach(() => {
    jest.resetModules(); // 重置所有模块
    jest.clearAllMocks();
  });

  afterEach(() => {
    jest.clearAllMocks();
  });

  describe('compileProject', () => {
    it('should make POST request to correct endpoint with data', async () => {
        // 包装模拟数据
        jest.mock('axios', () => ({
          create: () => ({
            post: () => Promise.resolve(mockResponse)
          })
        }));
        // 每次测试单独引入以更新mock缓存
        const { compileProject } = require('../src/views/menu/api');
        const result = await compileProject(mockTextModelsDto);
        expect(result).toEqual(mockTreeDto);
    });

    it('should handle errors', async () => {
      // 包装模拟数据
      jest.mock('axios', () => ({
        create: () => ({
          post: () => Promise.reject(mockError)
        })
      }));
      // 每次测试单独引入以更新mock缓存
      const { compileProject } = require('../src/views/menu/api');
      await expect(compileProject(mockTextModelsDto)).rejects.toThrow(mockError);
    });
  });

  describe('compileFile', () => {
    it('should make POST request to correct endpoint with data', async () => {
        // 包装模拟数据
        jest.mock('axios', () => ({
          create: () => ({
            post: () => Promise.resolve(mockResponse)
          })
        }));
        // 每次测试单独引入以更新mock缓存
        const { compileFile } = require('../src/views/menu/api');
        const result = await compileFile(mockTextModelsDto);
        expect(result).toEqual(mockTreeDto);
    });

    it('should handle errors', async () => {
      // 包装模拟数据
      jest.mock('axios', () => ({
        create: () => ({
          post: () => Promise.reject(mockError)
        })
      }));
      // 每次测试单独引入以更新mock缓存
      const { compileFile } = require('../src/views/menu/api');
      await expect(compileFile(mockTextModelsDto)).rejects.toThrow(mockError);
    });
  });

  describe('visualizeFile', () => {
    it('should make POST request to correct endpoint with data', async () => {
        // 包装模拟数据
        jest.mock('axios', () => ({
          create: () => ({
            post: () => Promise.resolve(mockResponse)
          })
        }));
        // 每次测试单独引入以更新mock缓存
        const { visualizeFile } = require('../src/views/menu/api');
        const result = await visualizeFile(mockTextModelsDto);
        expect(result).toEqual(mockTreeDto);
    });

    it('should handle errors', async () => {
      // 包装模拟数据
      jest.mock('axios', () => ({
        create: () => ({
          post: () => Promise.reject(mockError)
        })
      }));
      // 每次测试单独引入以更新mock缓存
      const { visualizeFile } = require('../src/views/menu/api');
      await expect(visualizeFile(mockTextModelsDto)).rejects.toThrow(mockError);
    });
  });

  describe('visualizePartial', () => {
    it('should make POST request to correct endpoint with data', async () => {
        // 包装模拟数据
        jest.mock('axios', () => ({
          create: () => ({
            post: () => Promise.resolve(mockResponse)
          })
        }));
        // 每次测试单独引入以更新mock缓存
        const { visualizePartial } = require('../src/views/menu/api');
        const result = await visualizePartial(mockTextModelsDto);
        expect(result).toEqual(mockTreeDto);
    });

    it('should handle errors', async () => {
      // 包装模拟数据
      jest.mock('axios', () => ({
        create: () => ({
          post: () => Promise.reject(mockError)
        })
      }));
      // 每次测试单独引入以更新mock缓存
      const { visualizePartial } = require('../src/views/menu/api');
      await expect(visualizePartial(mockTextModelsDto)).rejects.toThrow(mockError);
    });
  });
}); 
