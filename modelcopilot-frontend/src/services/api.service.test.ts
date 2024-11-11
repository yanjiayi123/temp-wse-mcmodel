describe('自动生成API测试', () => {
    beforeEach(() => {
      jest.resetModules();
      jest.clearAllMocks();
    });
  
    afterEach(() => {
      jest.clearAllMocks();
    });

    // 此处baseurl仅为保证测试请求完整性，并无实际作用
    const baseUrl = 'http://test.com'
  
    describe('getModels', () => {
      it('成功获取模型数据时应返回正确的响应', async () => {
        const mockData = {
          name: 'root',
          children: [
            {
              name: 'branch-0',
              children: [
                { name: '0-0-leaf-42' }
              ]
            },
            {
              name: 'branch-1',
              children: [
                { name: '1-0-leaf-89' }
              ]
            }
          ]
        };
  
        const mockResponse = {
          data: mockData,
          status: 200,
          statusText: 'OK'
        };
  
        const mockAxios = {
          create: () => ({
            get: () => Promise.resolve(mockResponse),
            defaults: {
              baseURL: baseUrl
            },
            request: jest.fn().mockResolvedValue(mockResponse)
          }),
          defaults: {
            baseURL: baseUrl
          },
          request: jest.fn().mockResolvedValue(mockResponse)
        };

        jest.mock('axios', () => mockAxios);

        const { apiService } = require('./api.service');
        const result = await apiService.getModels();
        expect(result).toEqual(mockData);
      });
  
      it('请求失败时应抛出错误', async () => {
        const mockError = new Error('获取模型数据失败');
        
        const mockAxios = {
          create: () => ({
            get: () => Promise.reject(mockError),
            defaults: {
              baseURL: baseUrl
            },
            request: jest.fn().mockRejectedValue(mockError)
          }),
          defaults: {
            baseURL: baseUrl
          },
          request: jest.fn().mockRejectedValue(mockError)
        };

        jest.mock('axios', () => mockAxios);

        const { apiService } = require('./api.service');
        await expect(apiService.getModels()).rejects.toThrow(mockError);
      });
    });
  }); 