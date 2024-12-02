describe('手写API测试', () => {
  beforeEach(() => {
    jest.resetModules(); // 重置所有模块
    jest.clearAllMocks();
  });

  afterEach(() => {
    jest.clearAllMocks();
  });

  describe('fetchData1', () => {
    it('成功获取数据时应返回正确的响应', async () => {
        const mockData = { message: '测试数据1' };
        const mockResponse = {
          data: mockData,
          status: 200,
          statusText: 'OK'
        };
        // 包装模拟数据
        jest.mock('axios', () => ({
          create: () => ({
            get: () => Promise.resolve(mockResponse)
          })
        }));
        // 每次测试单独引入以更新mock缓存
        const { fetchData1 } = require('./api');
        const result = await fetchData1();
        expect(result).toEqual(mockData);
    });

    it('请求失败时应抛出错误', async () => {
      const mockError = new Error('Network Error');
      // 包装模拟数据
      jest.mock('axios', () => ({
        create: () => ({
          get: () => Promise.reject(mockError)
        })
      }));
      // 每次测试单独引入以更新mock缓存
      const { fetchData1 } = require('./api');
      await expect(fetchData1()).rejects.toThrow(mockError);
    });
  });

  describe('fetchModels', () => {
    it('成功获取模型数据时应返回正确的响应', async () => {
      const mockData = {
        name: 'root',
        children: [
          {
            name: 'branch-0',
            type: 'directory',
            children: [
              { 
                name: '0-0-leaf-42',
                type: 'file',
                children: []
              }
            ]
          }
        ]
      };

      const mockResponse = {
        data: mockData,
        status: 200,
        statusText: 'OK'
      };

      jest.mock('axios', () => ({
        create: () => ({
          post: () => Promise.resolve(mockResponse)
        })
      }));

      const { fetchModels } = require('./api');
      const result = await fetchModels();
      expect(result).toEqual(mockData);
    });

    it('请求失败时应抛出错误', async () => {
      const mockError = new Error('获取模型数据失败');
      
      jest.mock('axios', () => ({
        create: () => ({
          post: () => Promise.reject(mockError)
        })
      }));

      const { fetchModels } = require('./api');
      await expect(fetchModels()).rejects.toThrow(mockError);
    });
  });

  describe('fetchImg', () => {
    it('成功获取图像数据时应返回正确的响应', async () => {
      const mockImageData = {
        imageData: 'base64EncodedImage',
        message: ''
      };

      const mockResponse = {
        data: mockImageData,
        status: 200,
        statusText: 'OK'
      };

      jest.mock('axios', () => ({
        create: () => ({
          post: () => Promise.resolve(mockResponse)
        })
      }));

      const { fetchImg } = require('./api');
      const request = {
        files: [
          {
            path: 'test/file.txt',
            content: 'test content'
          }
        ],
        targetPath: 'test/file.txt',
        format: 'svg'
      };

      const result = await fetchImg(request);
      expect(result).toEqual(mockImageData);
    });

    it('请求失败时应抛出错误', async () => {
      const mockError = new Error('获取图像数据失败');
      
      jest.mock('axios', () => ({
        create: () => ({
          post: () => Promise.reject(mockError)
        })
      }));

      const { fetchImg } = require('./api');
      const request = {
        files: [],
        targetPath: 'test/file.txt',
        format: 'svg'
      };

      await expect(fetchImg(request)).rejects.toThrow(mockError);
    });
  });
}); 